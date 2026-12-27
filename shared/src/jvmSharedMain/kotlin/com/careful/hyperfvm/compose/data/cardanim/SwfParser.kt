package com.careful.hyperfvm.compose.data.cardanim

import java.io.ByteArrayOutputStream
import java.nio.charset.Charset
import java.util.zip.Inflater

/**
 * SWF 资源提取器：
 *
 * 1. 解压文件体并扫描顶层标签，只记录角色定义与 SymbolClass；
 * 2. 从 SymbolClass 中挑出卡片本体动画对应的根精灵（排除背层、子弹、资源等其它 Movie）；
 *    若卡片把身体与头拆成两个 Movie（`HeadMovie` 后缀，如盘盘鸡 / 猫猫盘），再按主时间轴的
 *    摆放把两者合成为一个舞台根；护罩类卡片把护罩拆成前后两层 `ProtectorMovie` 与
 *    `ProtectorBacksideMovie`，按帧标签把背层同步到主体周期后垫在主体下方合成进舞台根；
 *    若把变身效果拆成独立的 EffectMovie（`ReplaceEffectMovie` 后缀，如百变蛇），按身体内嵌的
 *    占位时序与同原点坐标把效果合成进舞台根；
 * 3. 沿根精灵的放置引用做可达性遍历，只解析被用到的形状 / 变形形状 / 位图。
 *
 * 解析规则与 Flash 文件格式一致：位域按大端（MSB first）读取，RECT / MATRIX 等以字节对齐收尾。
 */
internal object SwfParser {

    /** 根精灵的优先后缀：越靠前越优先作为卡片本体。 */
    private val BodySuffixes = listOf(
        "AttackFighterMovie",
        "AuxiliaryFighterMovie",
        "DefenseMovie",
        "DefenceMovie",
        "FlowerMovie",
        "FighterMovie",
        // 护罩类卡片的主体 `...ProtectorMovie` 与背层 `...BacksideMovie`、爆炸 / 子弹等精灵都只命中
        // 末尾的 `Movie`，把主体排在前面，避免按 SymbolClass 顺序误选背层或独立效果精灵
        "ProtectorMovie",
        "Movie",
    )

    /**
     * 卡片把身体和头拆成两个 Movie 角色时的头部后缀（如 `DishChickenHeadMovie`、
     * `MeowTrayHeadMovie`）：主时间轴把身体与头叠在同一帧、不同深度上，渲染时要一起合成。
     * 盘盘鸡的主时间轴给头部摆的位置偏右，合成时头部沿用身体的舞台矩阵定位。
     */
    private const val HeadSymbolSuffix = "HeadMovie"

    /**
     * 卡片把变身效果拆成独立 Movie 角色时的效果后缀（如百变蛇的
     * `ShapeShiftingSnakeBaseReplaceEffectMovie`）：身体精灵内部只在尾部内嵌了一份 alpha=0 的
     * 同内容占位副本，真正可见的效果在独立精灵里，渲染时要按占位副本的时序与位置一起合成。
     */
    private const val EffectSymbolSuffix = "ReplaceEffectMovie"

    /**
     * 护罩类卡片把护罩前后两层拆成两个 Movie 时的背层后缀（如 `WatermelonGuardProtectorBacksideMovie`）：
     * 主体 `...ProtectorMovie` 在前、背层在后，主时间轴的部分摆放深度 / 位置并不统一可靠，
     * 渲染时以主体为根，按帧标签把背层同步到主体周期后叠在主体下方。
     */
    private const val BacksideSymbolSuffix = "BacksideMovie"

    /**
     * 背层与主体无法对齐、直接去掉背层的符号（目前只有处女座精灵不转形态
     * `VirgoGuardProtectorBacksideMovie`）：主时间轴给两层的相对微调无法让背层与主体对齐
     * （统一沿用主体矩阵或保留相对位移实测都偏），去掉背层后整体观感不受影响，
     * 解析时直接不合成背层、只留主体。其他护罩形态的背层照旧合成。
     */
    private val BacksideDropSymbols = setOf("VirgoGuardProtectorBacksideMovie")

    /** 合成舞台根允许的最大帧数：身体与头帧数互质时最小公倍数可能暴涨，超出就退回较长者的帧数。 */
    private const val MaxComposedFrames = 512

    private data class TagRef(val code: Int, val off: Int, val len: Int) {
        val end: Int get() = off + len
    }

    /**
     * @param rootClassName 可选的 SymbolClass 根角色名（简单类名或全名）：指定时按名精确选中该角色
     *   作根，且不参与卡片专用的头部 / 效果 / 背层合成。子弹等 SWF 里塞着几十个 `...ShotMovie`
     *   角色，同一份 SWF 的不同星级子弹也并存其中，按后缀打分挑不出指定的那一颗；为 null 时
     *   按卡片本体的后缀打分自动挑根。
     */
    fun parse(bytes: ByteArray, rootClassName: String? = null): SwfMovie {
        if (bytes.size < 8) throw SwfFormatException("SWF 文件过短")
        val signature = String(bytes, 0, 3, Charsets.US_ASCII)
        val body = when (signature) {
            "CWS" -> inflateZlib(bytes, 8, bytes.size - 8)
            "FWS" -> bytes.copyOfRange(8, bytes.size)
            else -> throw SwfFormatException("不支持的 SWF 签名 $signature")
        }

        val header = BitReader(body, 0, body.size)
        readRect(header)
        val frameRateRaw = header.u16()
        val frameRate = (frameRateRaw shr 8) + (frameRateRaw and 0xFF) / 256f
        header.u16() // 主时间轴帧数，卡片动画以根精灵的帧数为准
        val tagsStart = header.pos

        val shapeTags = HashMap<Int, TagRef>()
        val morphTags = HashMap<Int, TagRef>()
        val spriteTags = HashMap<Int, TagRef>()
        val bitmapTags = HashMap<Int, TagRef>()
        val symbols = ArrayList<Pair<Int, String>>()
        val stageOps = ArrayList<SwfTimelineOp>()
        var stageFirstFrameDone = false
        var jpegTables: ByteArray? = null

        forEachTag(body, tagsStart, body.size) { tag ->
            when (tag.code) {
                1 -> stageFirstFrameDone = true
                2, 22, 32, 83 -> if (tag.len >= 2) shapeTags[u16le(body, tag.off)] = tag
                46, 84 -> if (tag.len >= 2) morphTags[u16le(body, tag.off)] = tag
                39 -> if (tag.len >= 4) spriteTags[u16le(body, tag.off)] = tag
                6, 21, 35, 36 -> if (tag.len >= 2) bitmapTags[u16le(body, tag.off)] = tag
                8 -> jpegTables = body.copyOfRange(tag.off, tag.end)
                76 -> parseSymbolClass(body, tag, symbols)
                // 主时间轴第一帧的摆放：身体 / 头拆分卡片靠它拿到两者的摆放位置与深度
                4, 26, 70 -> if (!stageFirstFrameDone) {
                    runCatching { parsePlace(body, tag) }.getOrNull()?.let { stageOps.add(it) }
                }
                5 -> if (!stageFirstFrameDone && tag.len >= 4) stageOps.add(SwfRemoveOp(u16le(body, tag.off + 2)))
                28 -> if (!stageFirstFrameDone && tag.len >= 2) stageOps.add(SwfRemoveOp(u16le(body, tag.off)))
            }
        }

        val explicitRootId = rootClassName?.let { target ->
            symbols.firstOrNull { (_, name) -> simpleSymbolName(name) == target || name == target }?.first
                ?: throw SwfFormatException("找不到指定的根角色 $target")
        }
        var rootId: Int? = explicitRootId
        var rootScore = Int.MAX_VALUE
        if (explicitRootId == null) {
            for ((id, name) in symbols) {
                val score = symbolScore(name) ?: continue
                if (score < rootScore) {
                    rootScore = score
                    rootId = id
                }
            }
        }
        val resolvedRoot = rootId
            ?: spriteTags.keys.firstOrNull()
            ?: shapeTags.keys.firstOrNull()
            ?: morphTags.keys.firstOrNull()
            ?: throw SwfFormatException("没有可用的角色定义")

        // 身体与头拆成两个 Movie 的卡片：SymbolClass 里除身体 Movie 外还有一个 HeadMovie 精灵
        // （显式指定根角色时跳过卡片专用的多精灵合成，只画指定的那一个角色）
        val headIds = if (explicitRootId != null) {
            emptyList()
        } else {
            symbols.mapNotNull { (id, name) ->
                if (id != resolvedRoot && id in spriteTags && simpleSymbolName(name).endsWith(HeadSymbolSuffix)) id else null
            }
        }
        // 身体与变身效果拆成两个 Movie 的卡片：SymbolClass 里除身体 Movie 外还有一个 ReplaceEffectMovie 精灵
        val effectIds = if (explicitRootId != null) {
            emptyList()
        } else {
            symbols.mapNotNull { (id, name) ->
                val suffixMatch = simpleSymbolName(name).endsWith(EffectSymbolSuffix)
                if (id != resolvedRoot && id !in headIds && id in spriteTags && suffixMatch) id else null
            }
        }
        // 护罩类卡片把护罩拆成主体与背层：SymbolClass 里除 ProtectorMovie 外还有一个 BacksideMovie 精灵
        val backsideIds = if (explicitRootId != null) {
            emptyList()
        } else {
            symbols.mapNotNull { (id, name) ->
                val suffixMatch = simpleSymbolName(name).endsWith(BacksideSymbolSuffix)
                if (id != resolvedRoot && id !in headIds && id !in effectIds && id in spriteTags && suffixMatch) {
                    id
                } else {
                    null
                }
            }
        }
        // 背层与主体无法对齐、直接去掉背层的符号：不参与合成，也不解析其内容
        val droppedBacksideIds = symbols.mapNotNullTo(HashSet()) { (id, name) ->
            if (id in backsideIds && simpleSymbolName(name) in BacksideDropSymbols) id else null
        }
        val composedBacksideIds = backsideIds.filter { it !in droppedBacksideIds }

        val sprites = HashMap<Int, SwfSprite>()
        val shapes = HashMap<Int, SwfShapeCharacter>()
        val morphs = HashMap<Int, SwfMorphCharacter>()
        val bitmaps = HashMap<Int, SwfBitmapDef>()
        val visited = HashSet<Int>()
        val queue = ArrayDeque<Int>()
        queue.add(resolvedRoot)
        for (id in headIds) queue.add(id)
        for (id in effectIds) queue.add(id)
        for (id in composedBacksideIds) queue.add(id)
        while (queue.isNotEmpty()) {
            val id = queue.removeFirst()
            if (!visited.add(id)) continue
            val shapeTag = shapeTags[id]
            if (shapeTag != null) {
                val shape = runCatching { parseShape(body, shapeTag) }.getOrNull()
                if (shape != null) {
                    shapes[id] = shape
                    for (fill in shape.fills) {
                        if (fill is SwfFill.Bitmap) queue.add(fill.bitmapId)
                    }
                }
                continue
            }
            val morphTag = morphTags[id]
            if (morphTag != null) {
                val morph = runCatching { parseMorph(body, morphTag) }.getOrNull()
                if (morph != null) {
                    morphs[id] = morph
                    for (fill in morph.fills) {
                        val start = fill.start
                        val end = fill.end
                        if (start is SwfFill.Bitmap) queue.add(start.bitmapId)
                        if (end is SwfFill.Bitmap) queue.add(end.bitmapId)
                    }
                }
                continue
            }
            val bitmapTag = bitmapTags[id]
            if (bitmapTag != null) {
                bitmaps[id] = SwfBitmapDef(id, bitmapTag.code, body.copyOfRange(bitmapTag.off, bitmapTag.end))
                continue
            }
            val spriteTag = spriteTags[id]
            if (spriteTag != null) {
                val sprite = runCatching { parseSprite(body, spriteTag) }.getOrNull() ?: continue
                sprites[id] = sprite
                for (frame in sprite.frames) {
                    for (op in frame) {
                        if (op is SwfPlaceOp) {
                            val cid = op.charId
                            if (cid != null && cid != 0) queue.add(cid)
                        }
                    }
                }
            }
        }

        var rootCharId = resolvedRoot
        var effectMovieComposed = false
        var backsideMovieComposed = false
        val backsideDropped = droppedBacksideIds.isNotEmpty()
        if (resolvedRoot in shapes || resolvedRoot in morphs) {
            val synthetic = SwfSprite(
                id = resolvedRoot,
                frames = listOf(
                    listOf(
                        SwfPlaceOp(
                            depth = 1,
                            move = false,
                            charId = resolvedRoot,
                            matrix = null,
                            colorTransform = null,
                            ratio = null,
                            clipDepth = null,
                        ),
                    ),
                ),
            )
            sprites[resolvedRoot] = synthetic
        } else if ((headIds.isNotEmpty() || effectIds.isNotEmpty() || composedBacksideIds.isNotEmpty()) && resolvedRoot in sprites) {
            val usedIds = HashSet<Int>().apply {
                addAll(shapeTags.keys)
                addAll(morphTags.keys)
                addAll(spriteTags.keys)
                addAll(bitmapTags.keys)
            }
            val effectSprites = effectIds.filter { it in sprites }
            val backsideSprites = composedBacksideIds.filter { it in sprites }
            val stage = composeStageRoot(
                bodyId = resolvedRoot,
                backsideIds = backsideSprites,
                headIds = headIds.filter { it in sprites },
                effectIds = effectSprites,
                sprites = sprites,
                stageOps = stageOps,
                usedIds = usedIds,
            )
            if (stage != null) {
                sprites[stage.id] = stage
                rootCharId = stage.id
                effectMovieComposed = effectSprites.isNotEmpty()
                backsideMovieComposed = backsideSprites.isNotEmpty()
            }
        }

        return SwfMovie(
            frameRate = frameRate,
            rootCharId = rootCharId,
            sprites = sprites,
            shapes = shapes,
            morphs = morphs,
            bitmaps = bitmaps,
            jpegTables = jpegTables,
            effectMovieComposed = effectMovieComposed,
            backsideMovieComposed = backsideMovieComposed,
            backsideDropped = backsideDropped,
        )
    }

    /** 合成舞台根里的一个摆放条目：指定它在舞台根的第几帧放入。 */
    private data class ComposedPart(val startFrame: Int, val place: SwfPlaceOp)

    /**
     * 把身体根精灵与拆出来的背层 / 头部 / 效果精灵合成一个舞台根。
     *
     * 盘盘鸡 / 猫猫盘及其进化形态把身体和头拆成 `XxxDefenseMovie` 与 `XxxHeadMovie` 两个角色，
     * 主时间轴同帧把两者叠在不同深度上，只取身体精灵作根会丢头。舞台根第一帧按主时间轴
     * 原深度摆放身体与头（颜色变换、滤镜一并沿用），其余帧留空让显示列表保持；帧数取各
     * 精灵帧数的最小公倍数，子精灵从第 0 帧起随根帧号各自循环，与 Flash 主时间轴停在一帧、
     * 子 Movie 各自播放的表现一致。
     *
     * 身体与头精灵共享同一角色坐标系（两者内部形状都画在角色原点附近，猫猫盘主时间轴也直接把二者
     * 摆在同一位置）；盘盘鸡三个形态的主时间轴把头部摆在身体右侧（x 偏移 1500~2000 twips），
     * 直接采信会让头与身体完全分离，因此头部矩阵统一沿用身体精灵的舞台矩阵。
     *
     * 护罩类九张卡的每个形态都把护罩拆成 `ProtectorMovie` 主体与 `ProtectorBacksideMovie` 背层：
     * 主时间轴的摆放深度 / 位置并不统一可靠（瓜皮不转、赫拉至尊、祥龙环不转的背层深度反而高于主体，
     * 部分卡片的背层坐标偏出上百像素），两者同样共享角色坐标系，背层统一沿用身体的舞台矩阵，
     * 叠在主体下方，并把背层帧对齐到主体周期（见 [resampleBacksideFrames]）。
     * 处女座精灵不转形态的背层与主体无法对齐，已在 [BacksideDropSymbols] 过滤掉、不参与合成。
     *
     * 百变蛇三个形态把变身光环拆成独立的 `ReplaceEffectMovie` 精灵：主时间轴把效果摆在身体左侧
     * 约 240px 处，但身体精灵尾部（第 21~46 帧）内嵌了一份与效果逐帧一致、alpha=0 的占位副本，
     * 两者使用同一角色坐标且从第 21 帧起对齐；因此效果同样沿用身体的舞台矩阵，并从身体周期
     * 的尾部起播，到周期结束时随根循环复位。
     */
    private fun composeStageRoot(
        bodyId: Int,
        backsideIds: List<Int>,
        headIds: List<Int>,
        effectIds: List<Int>,
        sprites: MutableMap<Int, SwfSprite>,
        stageOps: List<SwfTimelineOp>,
        usedIds: Set<Int>,
    ): SwfSprite? {
        if (backsideIds.isEmpty() && headIds.isEmpty() && effectIds.isEmpty()) return null
        val bodySprite = sprites[bodyId] ?: return null
        val placed = LinkedHashMap<Int, SwfPlaceOp>()
        for (op in stageOps) {
            when (op) {
                is SwfPlaceOp -> placed[op.depth] = op
                is SwfRemoveOp -> placed.remove(op.depth)
            }
        }
        val bodyPlacement = placed.values.firstOrNull { it.charId == bodyId }
        val bodyDepth = bodyPlacement?.depth ?: 1
        // 背层、头部、效果与身体同属一个角色坐标系，统一用身体的舞台矩阵定位
        val partMatrix = bodyPlacement?.matrix ?: SwfMatrix.Identity
        var nextId = (usedIds.maxOrNull() ?: 0) + 1
        fun allocId(): Int {
            while (nextId in usedIds || nextId in sprites) nextId++
            return nextId++
        }
        val parts = ArrayList<ComposedPart>()
        for (backsideId in backsideIds) {
            val backsideSprite = sprites[backsideId] ?: continue
            val backsidePlacement = placed.values.firstOrNull { it.charId == backsideId }
            val syncedId = if (backsideSprite.frames.size == bodySprite.frames.size &&
                backsideSprite.labels == bodySprite.labels
            ) {
                backsideId
            } else {
                val frames = resampleBacksideFrames(backsideSprite, bodySprite)
                val id = allocId()
                sprites[id] = SwfSprite(id, frames)
                id
            }
            // 背层垫在主体下方：先画背层再画主体，主时间轴深度不参与排序
            parts.add(
                ComposedPart(
                    startFrame = 0,
                    place = SwfPlaceOp(
                        depth = (bodyDepth - 1).coerceAtLeast(1),
                        move = false,
                        charId = syncedId,
                        matrix = partMatrix,
                        colorTransform = backsidePlacement?.colorTransform,
                        ratio = null,
                        clipDepth = null,
                        filters = backsidePlacement?.filters,
                        blendMode = backsidePlacement?.blendMode,
                    ),
                ),
            )
        }
        parts.add(
            ComposedPart(
                startFrame = 0,
                place = SwfPlaceOp(
                    depth = bodyDepth,
                    move = false,
                    charId = bodyId,
                    matrix = partMatrix,
                    colorTransform = bodyPlacement?.colorTransform,
                    ratio = null,
                    clipDepth = bodyPlacement?.clipDepth,
                    filters = bodyPlacement?.filters,
                    blendMode = bodyPlacement?.blendMode,
                ),
            ),
        )
        var insertDepth = (placed.values.maxOfOrNull { it.depth } ?: 1) + 1
        var frameCount = bodySprite.frames.size
        for (headId in headIds) {
            val headSprite = sprites[headId] ?: continue
            frameCount = lcmFrames(frameCount, headSprite.frames.size)
            val headPlacement = resolveHeadPlacement(headId, headSprite, placed)
            parts.add(
                ComposedPart(
                    startFrame = 0,
                    place = SwfPlaceOp(
                        depth = headPlacement?.depth ?: insertDepth++,
                        move = false,
                        charId = headId,
                        matrix = partMatrix,
                        colorTransform = headPlacement?.colorTransform,
                        ratio = null,
                        clipDepth = headPlacement?.clipDepth,
                        filters = headPlacement?.filters,
                        blendMode = headPlacement?.blendMode,
                    ),
                ),
            )
        }
        for (effectId in effectIds) {
            val effectSprite = sprites[effectId] ?: continue
            val activeFrames = effectActiveFrames(effectSprite)
            if (activeFrames <= 0) continue
            // 效果占身体周期的尾部：与身体内嵌的 alpha=0 占位副本对齐（如百变蛇 47 帧里从第 21 帧起）
            val startFrame = (frameCount - activeFrames).coerceAtLeast(0)
            parts.add(
                ComposedPart(
                    startFrame = startFrame,
                    place = SwfPlaceOp(
                        depth = insertDepth++,
                        move = false,
                        charId = effectId,
                        matrix = partMatrix,
                        colorTransform = null,
                        ratio = null,
                        clipDepth = null,
                    ),
                ),
            )
        }
        val ops = ArrayList<ComposedPart>(parts.size)
        var lastDepth = 0
        for (part in parts.sortedBy { it.place.depth }) {
            val depth = if (part.place.depth > lastDepth) part.place.depth else lastDepth + 1
            lastDepth = depth
            val place = if (depth == part.place.depth) part.place else part.place.copy(depth = depth)
            ops.add(ComposedPart(part.startFrame, place))
        }
        var stageId = allocId()
        val totalFrames = frameCount.coerceAtLeast(1)
        val frames = ArrayList<List<SwfTimelineOp>>(totalFrames)
        for (frame in 0 until totalFrames) {
            frames.add(ops.filter { it.startFrame == frame }.map { it.place })
        }
        return SwfSprite(stageId, frames)
    }

    /** 按帧标签切出的状态段：[start, end) 为帧下标范围，标签从 start 起生效到下一个标签前。 */
    private data class LabelSegment(val label: String, val start: Int, val end: Int)

    /**
     * 把背层精灵重采样到与主体相同的帧数和状态节奏（结果帧数等于主体帧数）。
     *
     * 护罩类卡片的主体与背层用同名帧标签划分状态段（如「正常 / 轻伤 / 重伤」、「正常待机 /
     * 破损待机 / 正常攻击 / 破损攻击 / 爆炸」），但两边帧数不一定相同：多数形态主体每状态
     * 10~12 帧而背层只有 1 帧（各状态对应一张背层图），彩虹蛇主体 72~75 帧而背层 69 帧
     * （仅末段爆炸短 3~6 帧）。若直接让背层按自身 3 帧循环，会每 3 帧在正常 / 轻伤 / 重伤间
     * 闪一次；这里按标签把主体的每一帧映射到背层同名状态段内的对应帧（段内按长度比例取帧），
     * 并生成与主体等长的时间轴：只有映射帧前进时才附上背层原帧操作，其余帧留空保持显示列表，
     * 渲染器按根帧号循环时两层自然同拍。缺少标签或映射回退时退回整周期比例映射。
     */
    private fun resampleBacksideFrames(backside: SwfSprite, body: SwfSprite): List<List<SwfTimelineOp>> {
        val targetCount = body.frames.size
        val sourceCount = backside.frames.size
        if (targetCount <= 0 || sourceCount <= 0) {
            return List(targetCount.coerceAtLeast(0)) { emptyList() }
        }
        val fallback = IntArray(targetCount) { target ->
            (target.toLong() * sourceCount / targetCount).toInt().coerceIn(0, sourceCount - 1)
        }
        val frontSegments = labelSegments(body)
        val backSegments = labelSegments(backside)
        if (frontSegments.isEmpty() || backSegments.isEmpty()) {
            return buildResampledFrames(backside, fallback)
        }
        val backByLabel = backSegments.groupBy { it.label }
        val occurrences = HashMap<String, Int>()
        val sources = fallback.copyOf()
        for (segment in frontSegments) {
            val occurrence = occurrences.getOrDefault(segment.label, 0)
            occurrences[segment.label] = occurrence + 1
            val candidates = backByLabel[segment.label] ?: continue
            val match = candidates.getOrNull(occurrence) ?: candidates.first()
            val frontLen = segment.end - segment.start
            val backLen = match.end - match.start
            if (frontLen <= 0 || backLen <= 0) continue
            for (offset in 0 until frontLen) {
                val frame = segment.start + offset
                if (frame !in 0 until targetCount) continue
                sources[frame] = match.start + (offset.toLong() * backLen / frontLen).toInt().coerceAtMost(backLen - 1)
            }
        }
        // 两层标签顺序不一致时映射可能回退，退回整周期比例映射（单调不减，保证时间轴只进不退）
        for (i in 1 until targetCount) {
            if (sources[i] < sources[i - 1]) return buildResampledFrames(backside, fallback)
        }
        return buildResampledFrames(backside, sources)
    }

    private fun labelSegments(sprite: SwfSprite): List<LabelSegment> {
        val frameCount = sprite.frames.size
        val labels = sprite.labels
            .filter { it.first in 0 until frameCount }
            .sortedBy { it.first }
        if (labels.isEmpty()) return emptyList()
        val segments = ArrayList<LabelSegment>(labels.size)
        for (i in labels.indices) {
            val start = labels[i].first
            val end = labels.getOrNull(i + 1)?.first ?: frameCount
            if (end > start) segments.add(LabelSegment(labels[i].second, start, end))
        }
        return segments
    }

    /**
     * 按源帧下标序列生成重采样后的背层时间轴：下标前进时把跨过的原帧操作按顺序合并到当前帧，
     * 停在同一下标时输出空帧保持显示列表不变。调用方保证下标单调不减。
     */
    private fun buildResampledFrames(backside: SwfSprite, sources: IntArray): List<List<SwfTimelineOp>> {
        val frames = ArrayList<List<SwfTimelineOp>>(sources.size)
        var applied = -1
        for (source in sources) {
            if (source > applied) {
                val ops = ArrayList<SwfTimelineOp>()
                for (i in applied + 1..source) ops.addAll(backside.frames[i])
                frames.add(ops)
                applied = source
            } else {
                frames.add(emptyList())
            }
        }
        return frames
    }

    /**
     * 效果精灵的有效帧数：到最后一个仍带时间轴操作的帧（含末尾的移除帧）为止，
     * 忽略导出残留的尾部空帧，避免影响效果在身体周期里的起始帧对齐。
     */
    private fun effectActiveFrames(sprite: SwfSprite): Int =
        sprite.frames.indexOfLast { it.isNotEmpty() } + 1

    /**
     * 头部精灵在主时间轴上的摆放条目，只取深度与颜色变换 / 滤镜。通常主时间轴直接摆放头部精灵；
     * 超神盘盘鸡（x1137004f）的主时间轴改为把头部精灵第一帧里的遮罩 / 形状直接平铺到舞台上，
     * 此时用子节点在舞台上的摆放找到头部精灵对应的条目。矩阵不从这里取：头部与身体共享角色
     * 坐标系，位置统一由身体精灵的舞台矩阵决定。
     */
    private fun resolveHeadPlacement(
        headId: Int,
        headSprite: SwfSprite,
        placed: Map<Int, SwfPlaceOp>,
    ): SwfPlaceOp? {
        placed.values.firstOrNull { it.charId == headId }?.let { return it }
        val firstFrame = headSprite.frames.firstOrNull() ?: return null
        val children = firstFrame.filterIsInstance<SwfPlaceOp>()
            .filter { (it.charId ?: 0) != 0 }
            .sortedBy { if (it.clipDepth == null) 0 else 1 }
        for (child in children) {
            val childId = child.charId ?: continue
            val stageOp = placed.values.firstOrNull { it.charId == childId } ?: continue
            return SwfPlaceOp(
                depth = stageOp.depth,
                move = false,
                charId = headId,
                matrix = SwfMatrix.Identity,
                colorTransform = stageOp.colorTransform,
                ratio = null,
                clipDepth = null,
                filters = stageOp.filters,
                blendMode = stageOp.blendMode,
            )
        }
        return null
    }

    /** 合成舞台根的帧数：取各精灵帧数的最小公倍数，超过 [MaxComposedFrames] 时退回较长者。 */
    private fun lcmFrames(a: Int, b: Int): Int {
        if (a <= 0 || b <= 0) return maxOf(a, b, 1)
        var x = a
        var y = b
        while (y != 0) {
            val t = x % y
            x = y
            y = t
        }
        val lcm = a.toLong() / x * b
        return if (lcm in 1..MaxComposedFrames) lcm.toInt() else maxOf(a, b)
    }

    private fun simpleSymbolName(fullName: String): String =
        fullName.substringAfterLast('.').substringAfterLast('/')

    private fun symbolScore(fullName: String): Int? {
        val simple = simpleSymbolName(fullName)
        if (simple.endsWith("Resource") || simple.endsWith("Bitmapdata")) return null
        // 背层精灵只作为主体的附属部分合成，不参与根精灵竞争
        if (simple.endsWith(BacksideSymbolSuffix)) return null
        for (i in BodySuffixes.indices) {
            if (simple.endsWith(BodySuffixes[i])) return i
        }
        return null
    }

    private fun parseSymbolClass(body: ByteArray, tag: TagRef, out: MutableList<Pair<Int, String>>) {
        if (tag.len < 2) return
        val count = u16le(body, tag.off)
        var p = tag.off + 2
        val end = tag.end
        repeat(count) {
            if (p + 2 > end) return
            val id = u16le(body, p)
            p += 2
            var e = p
            while (e < end && body[e] != 0.toByte()) e++
            val name = String(body, p, e - p, Charsets.UTF_8)
            out.add(id to name)
            p = if (e < end) e + 1 else end
        }
    }

    private fun parseSprite(body: ByteArray, tag: TagRef): SwfSprite {
        if (tag.len < 4) throw SwfFormatException("DefineSprite 过短")
        val id = u16le(body, tag.off)
        val frames = ArrayList<List<SwfTimelineOp>>()
        val labels = ArrayList<Pair<Int, String>>()
        var current = ArrayList<SwfTimelineOp>()
        forEachTag(body, tag.off + 4, tag.end) { t ->
            when (t.code) {
                1 -> {
                    frames.add(current)
                    current = ArrayList()
                }
                4, 26, 70 -> runCatching { parsePlace(body, t) }.getOrNull()?.let { current.add(it) }
                5 -> if (t.len >= 4) current.add(SwfRemoveOp(u16le(body, t.off + 2)))
                28 -> if (t.len >= 2) current.add(SwfRemoveOp(u16le(body, t.off)))
                // 帧标签（tag 43）位于它标记的那一帧的帧块里，此时已结束的帧数就是标签起始帧
                43 -> if (t.len >= 1) {
                    var e = t.off
                    while (e < t.end && body[e] != 0.toByte()) e++
                    if (e > t.off) {
                        labels.add(frames.size to repairGarbledLabel(String(body, t.off, e - t.off, Charsets.UTF_8)))
                    }
                }
            }
        }
        if (current.isNotEmpty()) frames.add(current)
        if (frames.isEmpty()) frames.add(emptyList())
        return SwfSprite(id, frames, labels)
    }

    /**
     * 修正个别 SWF 里被二次编码的帧标签：原始 GBK 中文标签先被错当成 UTF-8 解成乱码、又以
     * UTF-8 存回（如死神镰刀 `AvatarSuperDeathGodShotMovie` 的「出现 / 待机 / 攻击」变成
     * 「鍑虹幇 / 寰呮満 / 鏀诲嚮」），导致按标签选段、挑导出海报帧时匹配不上。
     * 把乱码按 GBK 编回字节再按 UTF-8 解码即可还原原文；正常标签经这趟往返解不出文本，
     * 原样返回。个别正常标签（如星杖的「炸」）的 GBK 字节恰好也是合法 UTF-8，会解成
     * 亚美尼亚字母之类的异种字符，所以还原结果必须全部是常用的中文汉字或 ASCII 可打印
     * 字符才采信。
     */
    private fun repairGarbledLabel(label: String): String {
        if (label.all { it.code < 0x80 } || label.any { it == '\uFFFD' }) return label
        val gbk = runCatching { Charset.forName("GBK") }.getOrNull() ?: return label
        val bytes = runCatching { label.toByteArray(gbk) }.getOrNull() ?: return label
        val restored = String(bytes, Charsets.UTF_8)
        if (restored.isEmpty() || restored == label || restored.any { it == '\uFFFD' }) return label
        if (restored.any { it !in '\u4E00'..'\u9FFF' && it.code !in 0x20..0x7E }) return label
        return restored
    }

    private fun parsePlace(body: ByteArray, tag: TagRef): SwfPlaceOp {
        val off = tag.off
        val end = tag.end
        if (tag.code == 4) {
            if (tag.len < 4) throw SwfFormatException("PlaceObject 过短")
            val charId = u16le(body, off)
            val depth = u16le(body, off + 2)
            val r = BitReader(body, off + 4, end)
            val matrix = readMatrix(r)
            r.align()
            val cx = if (r.pos < end) runCatching { readCxform(r) }.getOrNull() else null
            return SwfPlaceOp(
                depth = depth,
                move = false,
                charId = charId,
                matrix = matrix,
                colorTransform = cx,
                ratio = null,
                clipDepth = null,
            )
        }
        if (tag.len < 3) throw SwfFormatException("PlaceObject2 过短")
        val flags = body[off].toInt() and 0xFF
        val flags2 = if (tag.code == 70) body[off + 1].toInt() and 0xFF else 0
        var p = off + if (tag.code == 70) 2 else 1
        if (p + 2 > end) throw SwfFormatException("PlaceObject 缺少 depth")
        val depth = u16le(body, p)
        p += 2
        val charId: Int?
        if (flags and 0x02 != 0) {
            if (p + 2 > end) throw SwfFormatException("PlaceObject 缺少 characterId")
            charId = u16le(body, p)
            p += 2
        } else {
            charId = null
        }
        val hasMatrix = flags and 0x04 != 0
        val hasCx = flags and 0x08 != 0
        val hasRatio = flags and 0x10 != 0
        val hasName = flags and 0x20 != 0
        val hasClip = flags and 0x40 != 0
        val r = BitReader(body, p, end)
        val matrix = if (hasMatrix) readMatrix(r) else null
        // MATRIX 与 CXFORMWITHALPHA 各自以字节边界收尾，但两者不共享位流：MATRIX 后必须对齐再读 CXFORM。
        r.align()
        val cx = if (hasCx) readCxform(r) else null
        r.align()
        var q = r.pos
        val ratio = if (hasRatio) {
            if (q + 2 > end) throw SwfFormatException("PlaceObject 缺少 ratio")
            val raw = u16le(body, q)
            q += 2
            raw / 65535f
        } else {
            null
        }
        if (hasName) {
            while (q < end && body[q] != 0.toByte()) q++
            if (q < end) q++
        }
        val clip = if (hasClip) {
            if (q + 2 > end) throw SwfFormatException("PlaceObject 缺少 clipDepth")
            val v = u16le(body, q)
            q += 2
            v
        } else {
            null
        }
        var filters: List<SwfFilter>? = null
        var blendMode: Int? = null
        if (tag.code == 70) {
            if (flags2 and 0x01 != 0) {
                val parsed = readFilterList(body, q, end)
                filters = parsed.first
                q = parsed.second
            }
            if (flags2 and 0x02 != 0) {
                if (q >= end) throw SwfFormatException("PlaceObject3 缺少 blendMode")
                blendMode = body[q].toInt() and 0xFF
                q += 1
            }
            if (flags2 and 0x04 != 0) q += 1 // cacheAsBitmap
            if (flags2 and 0x08 != 0) q += 3 // backgroundColor
            if (flags2 and 0x10 != 0) q += 1 // visible
        }
        return SwfPlaceOp(
            depth = depth,
            move = flags and 0x01 != 0,
            charId = charId,
            matrix = matrix,
            colorTransform = cx,
            ratio = ratio,
            clipDepth = clip,
            filters = filters,
            blendMode = blendMode,
        )
    }

    // ---- 滤镜（PlaceObject3 FilterList） ----

    private fun readFilterList(body: ByteArray, start: Int, end: Int): Pair<List<SwfFilter>, Int> {
        var p = start
        if (p >= end) throw SwfFormatException("FilterList 为空")
        var count = body[p].toInt() and 0xFF
        p++
        if (count == 0xFF) {
            if (p + 2 > end) throw SwfFormatException("FilterList 缺少数量")
            count = u16le(body, p)
            p += 2
        }
        val filters = ArrayList<SwfFilter>(count)
        repeat(count) {
            if (p >= end) throw SwfFormatException("FilterList 截断")
            val id = body[p].toInt() and 0xFF
            p++
            when (id) {
                0 -> { // DropShadow
                    requireBytes(p, 23, end)
                    val argb = readRgbaArgb(body, p); p += 4
                    val blurX = fixed16(body, p); p += 4
                    val blurY = fixed16(body, p); p += 4
                    val angle = fixed16(body, p); p += 4
                    val distance = fixed16(body, p); p += 4
                    val strength = u16le(body, p) / 256f; p += 2
                    val flags = body[p].toInt() and 0xFF; p += 1
                    filters.add(
                        SwfFilter.DropShadow(
                            argb = argb,
                            blurX = blurX,
                            blurY = blurY,
                            angle = angle,
                            distance = distance,
                            strength = strength,
                            inner = flags and 0x80 != 0,
                            knockout = flags and 0x40 != 0,
                            compositeSource = flags and 0x20 != 0,
                            passes = flags and 0x1F,
                        ),
                    )
                }
                1 -> { // Blur
                    requireBytes(p, 9, end)
                    val blurX = fixed16(body, p); p += 4
                    val blurY = fixed16(body, p); p += 4
                    val flags = body[p].toInt() and 0xFF; p += 1
                    // 规范：Blur 的 flags 高 5 位为 passes，低 3 位保留（与阴影/发光类滤镜相反）。
                    filters.add(SwfFilter.Blur(blurX = blurX, blurY = blurY, passes = (flags ushr 3) and 0x1F))
                }
                2 -> { // Glow
                    requireBytes(p, 15, end)
                    val argb = readRgbaArgb(body, p); p += 4
                    val blurX = fixed16(body, p); p += 4
                    val blurY = fixed16(body, p); p += 4
                    val strength = u16le(body, p) / 256f; p += 2
                    val flags = body[p].toInt() and 0xFF; p += 1
                    filters.add(
                        SwfFilter.Glow(
                            argb = argb,
                            blurX = blurX,
                            blurY = blurY,
                            strength = strength,
                            inner = flags and 0x80 != 0,
                            knockout = flags and 0x40 != 0,
                            compositeSource = flags and 0x20 != 0,
                            passes = flags and 0x1F,
                        ),
                    )
                }
                3 -> { // Bevel
                    requireBytes(p, 27, end)
                    val shadow = readRgbaArgb(body, p); p += 4
                    val highlight = readRgbaArgb(body, p); p += 4
                    val blurX = fixed16(body, p); p += 4
                    val blurY = fixed16(body, p); p += 4
                    val angle = fixed16(body, p); p += 4
                    val distance = fixed16(body, p); p += 4
                    val strength = u16le(body, p) / 256f; p += 2
                    val flags = body[p].toInt() and 0xFF; p += 1
                    filters.add(
                        SwfFilter.Bevel(
                            shadowArgb = shadow,
                            highlightArgb = highlight,
                            blurX = blurX,
                            blurY = blurY,
                            angle = angle,
                            distance = distance,
                            strength = strength,
                            inner = flags and 0x80 != 0,
                            knockout = flags and 0x40 != 0,
                            compositeSource = flags and 0x20 != 0,
                            onTop = flags and 0x10 != 0,
                            passes = flags and 0x0F,
                        ),
                    )
                }
                4, 7 -> { // GradientGlow / GradientBevel
                    if (p >= end) throw SwfFormatException("梯度滤镜截断")
                    val n = body[p].toInt() and 0xFF
                    p++
                    requireBytes(p, n * 5 + 19, end)
                    val colors = ArrayList<Int>(n)
                    repeat(n) {
                        colors.add(readRgbaArgb(body, p))
                        p += 4
                    }
                    val ratios = ArrayList<Float>(n)
                    repeat(n) {
                        ratios.add((body[p].toInt() and 0xFF) / 255f)
                        p++
                    }
                    val blurX = fixed16(body, p); p += 4
                    val blurY = fixed16(body, p); p += 4
                    val angle = fixed16(body, p); p += 4
                    val distance = fixed16(body, p); p += 4
                    val strength = u16le(body, p) / 256f; p += 2
                    val flags = body[p].toInt() and 0xFF; p += 1
                    if (id == 4) {
                        filters.add(
                            SwfFilter.GradientGlow(
                                colors = colors,
                                ratios = ratios,
                                blurX = blurX,
                                blurY = blurY,
                                angle = angle,
                                distance = distance,
                                strength = strength,
                                inner = flags and 0x80 != 0,
                                knockout = flags and 0x40 != 0,
                                compositeSource = flags and 0x20 != 0,
                                onTop = flags and 0x10 != 0,
                                passes = flags and 0x0F,
                            ),
                        )
                    } else {
                        filters.add(
                            SwfFilter.GradientBevel(
                                colors = colors,
                                ratios = ratios,
                                blurX = blurX,
                                blurY = blurY,
                                angle = angle,
                                distance = distance,
                                strength = strength,
                                inner = flags and 0x80 != 0,
                                knockout = flags and 0x40 != 0,
                                compositeSource = flags and 0x20 != 0,
                                onTop = flags and 0x10 != 0,
                                passes = flags and 0x0F,
                            ),
                        )
                    }
                }
                5 -> { // Convolution：按规范消耗字节，渲染层暂不支持
                    if (p + 2 > end) throw SwfFormatException("Convolution 滤镜截断")
                    val mx = body[p].toInt() and 0xFF
                    val my = body[p + 1].toInt() and 0xFF
                    p += 2
                    val rest = 8 + mx * my * 4 + 4 + 1
                    requireBytes(p, rest, end)
                    p += rest
                }
                6 -> { // ColorMatrix
                    requireBytes(p, 80, end)
                    val values = ArrayList<Float>(20)
                    repeat(20) {
                        values.add(f32le(body, p))
                        p += 4
                    }
                    filters.add(SwfFilter.ColorMatrix(values))
                }
                else -> throw SwfFormatException("未知滤镜 $id")
            }
        }
        return filters to p
    }

    private fun readRgbaArgb(data: ByteArray, off: Int): Int {
        val r = data[off].toInt() and 0xFF
        val g = data[off + 1].toInt() and 0xFF
        val b = data[off + 2].toInt() and 0xFF
        val a = data[off + 3].toInt() and 0xFF
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }

    private fun fixed16(data: ByteArray, off: Int): Float = i32le(data, off) / 65536f

    private fun f32le(data: ByteArray, off: Int): Float = Float.fromBits(i32le(data, off))

    private fun i32le(data: ByteArray, off: Int): Int =
        (data[off].toInt() and 0xFF) or
            ((data[off + 1].toInt() and 0xFF) shl 8) or
            ((data[off + 2].toInt() and 0xFF) shl 16) or
            ((data[off + 3].toInt() and 0xFF) shl 24)

    private fun requireBytes(pos: Int, count: Int, end: Int) {
        if (pos < 0 || count < 0 || pos + count > end) throw SwfFormatException("滤镜数据截断")
    }

    // ---- 形状 ----

    private fun parseShape(body: ByteArray, tag: TagRef): SwfShapeCharacter {
        val id = u16le(body, tag.off)
        val r = BitReader(body, tag.off + 2, tag.end)
        val bounds = readRect(r)
        var evenOdd = true
        if (tag.code == 83) {
            readRect(r) // EdgeBounds
            val flags = r.u8()
            evenOdd = (flags and 0x04) == 0
        }
        r.align()
        val fills = readFillStyles(r, tag.code)
        val lines = readLineStyles(r, tag.code)
        val allFills = fills.toMutableList()
        val allLines = lines.toMutableList()
        var fillBits = r.ub(4)
        var lineBits = r.ub(4)
        var fillBase = 0
        var lineBase = 0
        var curFill0 = 0
        var curFill1 = 0
        var curLine = 0
        var curX = 0f
        var curY = 0f
        val edges = ArrayList<SwfShapeEdge>()
        while (r.pos < tag.end) {
            val typeFlag = r.ub(1)
            if (typeFlag == 0) {
                val newStyles = r.ub(1) == 1
                val lineStyle = r.ub(1) == 1
                val fill1 = r.ub(1) == 1
                val fill0 = r.ub(1) == 1
                val move = r.ub(1) == 1
                if (!newStyles && !lineStyle && !fill1 && !fill0 && !move) break
                if (move) {
                    val mb = r.ub(5)
                    curX = if (mb > 0) r.sb(mb).toFloat() else 0f
                    curY = if (mb > 0) r.sb(mb).toFloat() else 0f
                }
                if (fill0) curFill0 = r.ub(fillBits)
                if (fill1) curFill1 = r.ub(fillBits)
                if (lineStyle) curLine = r.ub(lineBits)
                if (newStyles) {
                    r.align()
                    val nf = readFillStyles(r, tag.code)
                    val nl = readLineStyles(r, tag.code)
                    fillBase = allFills.size
                    allFills.addAll(nf)
                    lineBase = allLines.size
                    allLines.addAll(nl)
                    fillBits = r.ub(4)
                    lineBits = r.ub(4)
                }
            } else {
                val straight = r.ub(1) == 1
                val nb = r.ub(4) + 2
                val sx = curX
                val sy = curY
                val segment: SwfSegment
                if (straight) {
                    if (r.ub(1) == 1) {
                        curX += r.sb(nb)
                        curY += r.sb(nb)
                    } else if (r.ub(1) == 1) {
                        curY += r.sb(nb)
                    } else {
                        curX += r.sb(nb)
                    }
                    segment = SwfSegment.Line(curX, curY)
                } else {
                    val cx = curX + r.sb(nb)
                    val cy = curY + r.sb(nb)
                    val ax = cx + r.sb(nb)
                    val ay = cy + r.sb(nb)
                    curX = ax
                    curY = ay
                    segment = SwfSegment.Quad(cx, cy, ax, ay)
                }
                edges.add(
                    SwfShapeEdge(
                        startX = sx,
                        startY = sy,
                        segment = segment,
                        fill0 = resolveStyleRef(curFill0, fillBase),
                        fill1 = resolveStyleRef(curFill1, fillBase),
                        line = resolveStyleRef(curLine, lineBase),
                    ),
                )
            }
        }
        return SwfShapeCharacter(id, bounds, evenOdd, allFills, allLines, edges)
    }

    /** 形状记录里的 1-based 参考值 → 累计数组里的 1-based 下标；0 表示无。 */
    private fun resolveStyleRef(value: Int, base: Int): Int = if (value == 0) 0 else base + value

    private fun parseMorph(body: ByteArray, tag: TagRef): SwfMorphCharacter {
        val id = u16le(body, tag.off)
        val r = BitReader(body, tag.off + 2, tag.end)
        val startBounds = readRect(r)
        val endBounds = readRect(r)
        var evenOdd = true
        if (tag.code == 84) {
            readRect(r) // StartEdgeBounds
            readRect(r) // EndEdgeBounds
            val flags = r.u8()
            evenOdd = (flags and 0x04) == 0
        }
        r.align()
        val offset = r.u32()
        val stylesStart = r.pos
        val morphFills = readMorphFillStyles(r, tag.code)
        val morphLines = readMorphLineStyles(r, tag.code)
        val startFillBits = r.ub(4)
        val startLineBits = r.ub(4)
        val startRaw = parseMorphEdges(r, startFillBits, startLineBits, withRefs = true)
        val startEdges = startRaw.map {
            SwfShapeEdge(it.startX, it.startY, it.segment, it.fill0, it.fill1, it.line)
        }

        var morphEdges: List<SwfMorphEdge>? = null
        val endPos = stylesStart.toLong() + offset
        if (endPos in stylesStart.toLong()..tag.end.toLong()) {
            runCatching {
                val er = BitReader(body, endPos.toInt(), tag.end)
                val endFillBits = er.ub(4)
                val endLineBits = er.ub(4)
                val endRaw = parseMorphEdges(er, endFillBits, endLineBits, withRefs = false)
                val matched = endRaw.size == startRaw.size && startRaw.indices.all { i ->
                    val a = startRaw[i].segment
                    val b = endRaw[i].segment
                    (a is SwfSegment.Line && b is SwfSegment.Line) ||
                        (a is SwfSegment.Quad && b is SwfSegment.Quad)
                }
                if (matched) {
                    morphEdges = startRaw.mapIndexed { i, s ->
                        val e = endRaw[i]
                        SwfMorphEdge(
                            startX = s.startX,
                            startY = s.startY,
                            startSegment = s.segment,
                            endX = e.startX,
                            endY = e.startY,
                            endSegment = e.segment,
                            fill0 = s.fill0,
                            fill1 = s.fill1,
                            line = s.line,
                        )
                    }
                }
            }
        }

        val fallback = SwfShapeCharacter(
            id = id,
            bounds = startBounds,
            evenOdd = evenOdd,
            fills = morphFills.map { it.start },
            lines = morphLines.map {
                SwfLineStyle(it.startWidth, it.startFill, it.startCap, it.endCap, it.join, it.miterLimit)
            },
            edges = startEdges,
        )
        return SwfMorphCharacter(
            id = id,
            startBounds = startBounds,
            endBounds = endBounds,
            evenOdd = evenOdd,
            fills = morphFills,
            lines = morphLines,
            edges = morphEdges,
            fallbackShape = fallback,
        )
    }

    private data class RawMorphEdge(
        val startX: Float,
        val startY: Float,
        val segment: SwfSegment,
        val fill0: Int,
        val fill1: Int,
        val line: Int,
    )

    private fun parseMorphEdges(
        r: BitReader,
        fillBitsIn: Int,
        lineBitsIn: Int,
        withRefs: Boolean,
    ): List<RawMorphEdge> {
        val fillBits = fillBitsIn
        val lineBits = lineBitsIn
        var curFill0 = 0
        var curFill1 = 0
        var curLine = 0
        var curX = 0f
        var curY = 0f
        val result = ArrayList<RawMorphEdge>()
        while (r.pos < r.end) {
            val typeFlag = r.ub(1)
            if (typeFlag == 0) {
                val newStyles = r.ub(1) == 1
                val lineStyle = r.ub(1) == 1
                val fill1 = r.ub(1) == 1
                val fill0 = r.ub(1) == 1
                val move = r.ub(1) == 1
                if (!newStyles && !lineStyle && !fill1 && !fill0 && !move) break
                if (move) {
                    val mb = r.ub(5)
                    curX = if (mb > 0) r.sb(mb).toFloat() else 0f
                    curY = if (mb > 0) r.sb(mb).toFloat() else 0f
                }
                if (fill0) curFill0 = r.ub(fillBits)
                if (fill1) curFill1 = r.ub(fillBits)
                if (lineStyle) curLine = r.ub(lineBits)
                if (newStyles) throw SwfFormatException("变形形状不支持中途追加风格")
            } else {
                val straight = r.ub(1) == 1
                val nb = r.ub(4) + 2
                val sx = curX
                val sy = curY
                val segment: SwfSegment
                if (straight) {
                    if (r.ub(1) == 1) {
                        curX += r.sb(nb)
                        curY += r.sb(nb)
                    } else if (r.ub(1) == 1) {
                        curY += r.sb(nb)
                    } else {
                        curX += r.sb(nb)
                    }
                    segment = SwfSegment.Line(curX, curY)
                } else {
                    val cx = curX + r.sb(nb)
                    val cy = curY + r.sb(nb)
                    val ax = cx + r.sb(nb)
                    val ay = cy + r.sb(nb)
                    curX = ax
                    curY = ay
                    segment = SwfSegment.Quad(cx, cy, ax, ay)
                }
                result.add(
                    RawMorphEdge(
                        startX = sx,
                        startY = sy,
                        segment = segment,
                        fill0 = if (withRefs) curFill0 else 0,
                        fill1 = if (withRefs) curFill1 else 0,
                        line = if (withRefs) curLine else 0,
                    ),
                )
            }
        }
        return result
    }

    // ---- 填充 / 线型 ----

    private fun readFillStyles(r: BitReader, code: Int): List<SwfFill> {
        r.align()
        var count = r.ub(8)
        if (count == 0xFF && code != 2) {
            r.align()
            count = r.u16()
        }
        val list = ArrayList<SwfFill>(count)
        repeat(count) {
            r.align()
            list.add(readFillStyle(r, code))
        }
        r.align()
        return list
    }

    private fun readFillStyle(r: BitReader, code: Int): SwfFill {
        val type = r.u8()
        val alpha = code == 32 || code == 83
        return when {
            type == 0x00 -> SwfFill.Solid(readColor(r, alpha))
            type == 0x10 || type == 0x12 || type == 0x13 -> {
                val matrix = readMatrix(r)
                r.align()
                val spread = r.ub(2)
                r.ub(2) // interpolation mode
                val stopCount = r.ub(4)
                r.align()
                val stops = ArrayList<SwfGradientStop>(stopCount)
                repeat(stopCount) {
                    val ratio = r.u8() / 255f
                    val argb = readColor(r, alpha)
                    stops.add(SwfGradientStop(ratio, argb))
                }
                val focal = if (type == 0x13) readFocalPoint(r) else 0f
                SwfFill.Gradient(
                    linear = type == 0x10,
                    focal = type == 0x13,
                    spread = spread,
                    matrix = matrix,
                    stops = stops,
                    focalPoint = focal,
                )
            }
            type in 0x40..0x43 -> {
                val bitmapId = r.u16()
                val matrix = readMatrix(r)
                r.align()
                SwfFill.Bitmap(
                    bitmapId = bitmapId,
                    matrix = matrix,
                    repeat = (type and 1) == 0,
                    smoothed = (type and 2) == 0,
                )
            }
            else -> throw SwfFormatException("未知填充类型 ${type.toString(16)}")
        }
    }

    private fun readMorphFillStyles(r: BitReader, code: Int): List<SwfMorphFill> {
        r.align()
        var count = r.ub(8)
        if (count == 0xFF) {
            r.align()
            count = r.u16()
        }
        val list = ArrayList<SwfMorphFill>(count)
        repeat(count) {
            r.align()
            list.add(readMorphFillStyle(r))
        }
        r.align()
        return list
    }

    private fun readMorphFillStyle(r: BitReader): SwfMorphFill {
        val type = r.u8()
        return when {
            type == 0x00 -> {
                val start = readColor(r, true)
                val end = readColor(r, true)
                SwfMorphFill(SwfFill.Solid(start), SwfFill.Solid(end))
            }
            type == 0x10 || type == 0x12 || type == 0x13 -> {
                val matrix1 = readMatrix(r)
                r.align()
                val matrix2 = readMatrix(r)
                r.align()
                val spread = r.ub(2)
                r.ub(2)
                val stopCount = r.ub(4)
                r.align()
                val stops1 = ArrayList<SwfGradientStop>(stopCount)
                val stops2 = ArrayList<SwfGradientStop>(stopCount)
                repeat(stopCount) {
                    val ratio1 = r.u8() / 255f
                    val ratio2 = r.u8() / 255f
                    val c1 = readColor(r, true)
                    val c2 = readColor(r, true)
                    stops1.add(SwfGradientStop(ratio1, c1))
                    stops2.add(SwfGradientStop(ratio2, c2))
                }
                val focal = if (type == 0x13) readFocalPoint(r) else 0f
                SwfMorphFill(
                    SwfFill.Gradient(type == 0x10, type == 0x13, spread, matrix1, stops1, focal),
                    SwfFill.Gradient(type == 0x10, type == 0x13, spread, matrix2, stops2, focal),
                )
            }
            type in 0x40..0x43 -> {
                val bitmapId = r.u16()
                val matrix1 = readMatrix(r)
                r.align()
                val matrix2 = readMatrix(r)
                r.align()
                val repeat = (type and 1) == 0
                val smoothed = (type and 2) == 0
                SwfMorphFill(
                    SwfFill.Bitmap(bitmapId, matrix1, repeat, smoothed),
                    SwfFill.Bitmap(bitmapId, matrix2, repeat, smoothed),
                )
            }
            else -> throw SwfFormatException("未知变形填充类型 ${type.toString(16)}")
        }
    }

    private fun readLineStyles(r: BitReader, code: Int): List<SwfLineStyle> {
        r.align()
        var count = r.ub(8)
        if (count == 0xFF && code != 2) {
            r.align()
            count = r.u16()
        }
        val list = ArrayList<SwfLineStyle>(count)
        repeat(count) {
            r.align()
            if (code == 83) {
                val width = r.u16().toFloat()
                val startCap = r.ub(2)
                val join = r.ub(2)
                val hasFill = r.ub(1) == 1
                r.ub(1) // noHScale
                r.ub(1) // noVScale
                r.ub(1) // pixelHinting
                r.ub(5) // reserved
                r.ub(1) // noClose
                val endCap = r.ub(2)
                r.align()
                var miter = 1f
                if (join == 2) miter = (r.u16() / 256f).coerceAtLeast(1f)
                val fill = if (hasFill) readFillStyle(r, code) else SwfFill.Solid(readColor(r, true))
                list.add(SwfLineStyle(width, fill, startCap, endCap, join, miter))
            } else {
                val width = r.u16().toFloat()
                val argb = readColor(r, alpha = code == 32)
                list.add(SwfLineStyle(width, SwfFill.Solid(argb)))
            }
            r.align()
        }
        r.align()
        return list
    }

    private fun readMorphLineStyles(r: BitReader, code: Int): List<SwfMorphLine> {
        r.align()
        var count = r.ub(8)
        if (count == 0xFF) {
            r.align()
            count = r.u16()
        }
        val list = ArrayList<SwfMorphLine>(count)
        repeat(count) {
            r.align()
            val width1 = r.u16().toFloat()
            val width2 = r.u16().toFloat()
            if (code == 46) {
                val c1 = readColor(r, true)
                val c2 = readColor(r, true)
                list.add(SwfMorphLine(width1, width2, SwfFill.Solid(c1), SwfFill.Solid(c2)))
            } else {
                val startCap = r.ub(2)
                val join = r.ub(2)
                val hasFill = r.ub(1) == 1
                r.ub(1)
                r.ub(1)
                r.ub(1)
                r.ub(5)
                r.ub(1)
                val endCap = r.ub(2)
                r.align()
                var miter = 1f
                if (join == 2) miter = (r.u16() / 256f).coerceAtLeast(1f)
                val fill = if (hasFill) readMorphFillStyle(r) else {
                    val c1 = readColor(r, true)
                    val c2 = readColor(r, true)
                    SwfMorphFill(SwfFill.Solid(c1), SwfFill.Solid(c2))
                }
                list.add(SwfMorphLine(width1, width2, fill.start, fill.end, startCap, endCap, join, miter))
            }
            r.align()
        }
        r.align()
        return list
    }

    private fun readColor(r: BitReader, alpha: Boolean): Int {
        val red = r.u8()
        val green = r.u8()
        val blue = r.u8()
        val a = if (alpha) r.u8() else 0xFF
        return (a shl 24) or (red shl 16) or (green shl 8) or blue
    }

    private fun readFocalPoint(r: BitReader): Float {
        r.align()
        val raw = r.u16()
        return raw.toShort().toInt() / 256f
    }

    // ---- 基础结构 ----

    private fun readRect(r: BitReader): SwfRect {
        val nbits = r.ub(5)
        val xMin = r.sb(nbits).toFloat()
        val xMax = r.sb(nbits).toFloat()
        val yMin = r.sb(nbits).toFloat()
        val yMax = r.sb(nbits).toFloat()
        r.align()
        return SwfRect(xMin, xMax, yMin, yMax)
    }

    private fun readMatrix(r: BitReader): SwfMatrix {
        var scaleX = 1f
        var scaleY = 1f
        var rotateSkew0 = 0f
        var rotateSkew1 = 0f
        var tx = 0f
        var ty = 0f
        if (r.ub(1) == 1) {
            val n = r.ub(5)
            if (n > 0) {
                scaleX = r.sb(n) / 65536f
                scaleY = r.sb(n) / 65536f
            }
        }
        if (r.ub(1) == 1) {
            val n = r.ub(5)
            if (n > 0) {
                rotateSkew0 = r.sb(n) / 65536f
                rotateSkew1 = r.sb(n) / 65536f
            }
        }
        val n = r.ub(5)
        if (n > 0) {
            tx = r.sb(n).toFloat()
            ty = r.sb(n).toFloat()
        }
        // MATRIX 按 ScaleX、ScaleY、RotateSkew0、RotateSkew1 顺序存储；对应 x' = x * ScaleX + y * RotateSkew1 + tx、
        // y' = x * RotateSkew0 + y * ScaleY + ty，先读到的 RotateSkew0 是 c，后读到的 RotateSkew1 是 b。
        return SwfMatrix(a = scaleX, b = rotateSkew1, c = rotateSkew0, d = scaleY, tx = tx, ty = ty)
    }

    private fun readCxform(r: BitReader): SwfColorTransform {
        val hasAdd = r.ub(1) == 1
        val hasMul = r.ub(1) == 1
        val nbits = r.ub(4)
        val mul = floatArrayOf(1f, 1f, 1f, 1f)
        val add = floatArrayOf(0f, 0f, 0f, 0f)
        if (hasMul) {
            for (i in 0 until 4) mul[i] = r.sb(nbits) / 256f
        }
        if (hasAdd) {
            for (i in 0 until 4) add[i] = r.sb(nbits) / 255f
        }
        return SwfColorTransform(
            mulR = mul[0],
            mulG = mul[1],
            mulB = mul[2],
            mulA = mul[3],
            addR = add[0],
            addG = add[1],
            addB = add[2],
            addA = add[3],
        )
    }

    // ---- 字节层 ----

    private inline fun forEachTag(
        body: ByteArray,
        start: Int,
        end: Int,
        onTag: (TagRef) -> Unit,
    ) {
        var p = start
        while (p + 2 <= end) {
            val hdr = u16le(body, p)
            p += 2
            val code = hdr ushr 6
            var len = hdr and 0x3F
            if (len == 0x3F) {
                if (p + 4 > end) return
                val ext = u32le(body, p)
                p += 4
                if (ext > Int.MAX_VALUE) return
                len = ext.toInt()
            }
            if (len < 0 || p + len > end) return
            onTag(TagRef(code, p, len))
            p += len
            if (code == 0) return
        }
    }

    private fun u16le(data: ByteArray, off: Int): Int =
        (data[off].toInt() and 0xFF) or ((data[off + 1].toInt() and 0xFF) shl 8)

    private fun u32le(data: ByteArray, off: Int): Long =
        (data[off].toLong() and 0xFF) or
            ((data[off + 1].toLong() and 0xFF) shl 8) or
            ((data[off + 2].toLong() and 0xFF) shl 16) or
            ((data[off + 3].toLong() and 0xFF) shl 24)

    private fun inflateZlib(data: ByteArray, offset: Int, length: Int): ByteArray {
        val inflater = Inflater()
        val out = ByteArrayOutputStream(length * 4)
        try {
            inflater.setInput(data, offset, length)
            val buf = ByteArray(16 * 1024)
            while (!inflater.finished()) {
                val n = inflater.inflate(buf)
                if (n > 0) {
                    out.write(buf, 0, n)
                } else if (inflater.needsInput() || inflater.needsDictionary()) {
                    break
                }
            }
        } finally {
            inflater.end()
        }
        return out.toByteArray()
    }

    private class BitReader(private val data: ByteArray, var pos: Int, val end: Int) {
        private var bit = 0

        fun align() {
            if (bit != 0) {
                bit = 0
                pos++
            }
        }

        fun ub(nBits: Int): Int {
            if (nBits <= 0) return 0
            var v = 0
            for (i in 0 until nBits) {
                if (pos >= end) throw SwfFormatException("位流越界")
                val b = data[pos].toInt() and 0xFF
                v = (v shl 1) or ((b ushr (7 - bit)) and 1)
                bit++
                if (bit == 8) {
                    bit = 0
                    pos++
                }
            }
            return v
        }

        fun sb(nBits: Int): Int {
            if (nBits <= 0) return 0
            val v = ub(nBits).toLong()
            val sign = 1L shl (nBits - 1)
            return if (v and sign != 0L) (v - (1L shl nBits)).toInt() else v.toInt()
        }

        fun u8(): Int {
            align()
            if (pos >= end) throw SwfFormatException("字节流越界")
            return data[pos++].toInt() and 0xFF
        }

        fun u16(): Int {
            align()
            if (pos + 2 > end) throw SwfFormatException("字节流越界")
            val v = u16le(data, pos)
            pos += 2
            return v
        }

        fun u32(): Long {
            align()
            if (pos + 4 > end) throw SwfFormatException("字节流越界")
            val v = u32le(data, pos)
            pos += 4
            return v
        }
    }
}
