package com.careful.hyperfvm.compose.screen.cardDetail

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardanim.CardAnimState
import com.careful.hyperfvm.compose.data.cardanim.CardAnimation
import com.careful.hyperfvm.compose.data.cardanim.CardAnimations
import com.careful.hyperfvm.compose.data.cardanim.GifEncoder
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.DecomposePlaceholderImage
import com.careful.hyperfvm.compose.data.datapack.PackImages
import com.careful.hyperfvm.compose.platform.AppEnv
import com.careful.hyperfvm.compose.ui.markdownImageIds
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.util.zip.Deflater
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

private const val Tag = "CardAssetExport"

/** 导出 zip 的临时目录：与详情页大图共用缓存根下的同一块区域。 */
private const val AssetExportCacheDirName = "card_asset_exports"

/** GIF 画布宽高上限（GIF 规范用 16 位存尺寸）。 */
private const val MaxGifDimension = 0xFFFF

/** 写 GIF 时套在 zip 流外层的缓冲大小：LZW 逐字节写出，套一层缓冲减少调用次数。 */
private const val GifBufferSize = 64 * 1024

/** 技能书图 id 的固定顺序：与 [com.careful.hyperfvm.compose.data.cardDetail.CardSkill.costImages] 一一对应。 */
private val SkillBookNames = listOf("初级技能书", "高级技能书", "终极技能书", "究极技能书")

/** 导出 zip 里的一个条目。 */
internal sealed interface CardExportAsset {
    /** 条目文件名（不含扩展名；静态图沿用数据包里的实际格式，动图固定 `.gif`）。 */
    val fileName: String

    /** 数据包里的静态图片（形态小图 / 大图、技能书、凭证、结晶、食神谱等），原样拷进 zip。 */
    data class Image(override val fileName: String, val imageId: String) : CardExportAsset

    /** 形态动图：按公共画布尺寸把缓存帧合成为 GIF。 */
    data class Animation(override val fileName: String, val formId: String) : CardExportAsset
}

/** 导出压缩包的默认文件名：`卡名.zip`（非法文件名字符替换为下划线）。 */
internal fun cardAssetZipFileName(card: DefenseCard): String =
    "${sanitizeFileNamePart(card.primaryName) ?: card.id}.zip"

/**
 * 收集一张防御卡要打包的全部图片素材，按导出顺序排列、按文件名去重（先到先得）。
 *
 * 清单口径是 Java 版导出 + Compose 新增的动图：
 * 1. 本体各形态：小图、大图、动图（`形态名(阶段)` / `(阶段, 大)` / `(阶段, 动图)`）；
 * 2. 融合卡的合成材料：首条是主卡（`(主卡)`），参与深度融合 / 灵魂融合的再各出一张副卡，
 *    其余材料按文案里写明的参与阶段各出一张 `(阶段, 副卡)`；
 * 3. 金卡的进化用卡（`(进化用卡1)` 起）；
 * 4. 其它卡的相关卡片（普通卡反向列出的金卡 / 融合卡）：小图、大图、动图；
 * 5. 技能书与转职凭证：有分解兑换表的卡直接取表里本体行之后的行（金卡含三 / 四 / 终转
 *    凭证与进化凭证，生肖 / 星座卡含一 / 二转凭证），没有的卡用技能书的 costImages 与凭证图；
 * 6. 真爱结晶、食神谱；
 * 7. 承载卡（国王小笼包承载的小笼包）各形态小图 / 大图 / 动图；
 * 8. 附加说明 Markdown 里引用的图片（`(附加说明1)` 起）。
 *
 * 占位图（`card_data_x`）与空 id 不收集。
 */
internal fun buildCardExportAssets(card: DefenseCard): List<CardExportAsset> {
    val assets = mutableListOf<CardExportAsset>()
    val seen = HashSet<String>()

    fun addImage(rawName: String, imageId: String) {
        if (imageId.isBlank() || imageId == DecomposePlaceholderImage) return
        val name = sanitizeFileNamePart(rawName) ?: return
        if (seen.add(name)) assets += CardExportAsset.Image(name, imageId)
    }

    fun addAnimation(rawName: String, formId: String) {
        if (formId.isBlank()) return
        val name = sanitizeFileNamePart(rawName) ?: return
        if (seen.add(name)) assets += CardExportAsset.Animation(name, formId)
    }

    fun addForm(form: CardForm) {
        val base = "${form.name}(${form.stage.label}"
        addImage("$base)", form.image)
        addImage("$base, 大)", form.bigImage)
        addAnimation("$base, 动图)", form.image)
    }

    // 1. 本体各形态。
    card.forms.forEach(::addForm)

    // 2~4. 相关卡片：金卡、融合卡按各自的关系命名，其它卡统一叫「相关卡片」。
    when (card.kind) {
        CardKind.Fusion -> {
            val laterStages = listOf(CardStage.FusionDeep, CardStage.FusionSoul)
            card.relatedCards.forEachIndexed { index, relation ->
                val form = relation.form
                if (index == 0) {
                    addImage("${form.name}(主卡)", form.image)
                    laterStages.forEach { stage ->
                        if (relation.summary.contains(stage.label)) {
                            addImage("${form.name}(${stage.label}, 副卡)", form.image)
                        }
                    }
                } else {
                    (listOf(CardStage.FusionInitial) + laterStages).forEach { stage ->
                        if (relation.summary.contains(stage.label)) {
                            addImage("${form.name}(${stage.label}, 副卡)", form.image)
                        }
                    }
                }
            }
        }
        CardKind.Golden -> {
            card.relatedCards.forEachIndexed { index, relation ->
                addImage("${relation.form.name}(进化用卡${index + 1})", relation.form.image)
            }
        }
        else -> {
            card.relatedCards.forEach { relation ->
                val form = relation.form
                val base = "${form.name}(相关卡片"
                addImage("$base)", form.image)
                addImage("$base, 大)", form.bigImage)
                addAnimation("$base, 动图)", form.image)
            }
        }
    }

    // 5. 技能书与转职凭证。
    val decompose = card.decompose
    if (decompose != null) {
        // 分解表前 forms.size 行是本体各形态（上面已按形态导出），其余行按模板标签命名。
        decompose.entries.zip(decompose.labels).drop(card.forms.size).forEach { (entry, label) ->
            addImage("${card.primaryName}($label)", entry.image)
        }
    } else {
        card.skill.costImages.forEachIndexed { index, imageId ->
            val label = SkillBookNames.getOrNull(index) ?: "技能书${index + 1}"
            addImage("${card.primaryName}($label)", imageId)
        }
        card.certificates.forEach { certificate ->
            certificate.pieces.forEachIndexed { index, piece ->
                addImage("${card.primaryName}(${certificate.pieceName(index)})", piece.image)
            }
        }
    }

    // 6. 真爱结晶与食神谱。
    card.crystal?.let { addImage("${card.primaryName}(真爱结晶)", it.image) }
    card.cookeries.forEach { cookery -> addImage("${cookery.name}(食神谱)", cookery.image) }

    // 7. 承载卡的各形态。
    card.carry?.let { carry -> carry.card.forms.forEach(::addForm) }

    // 8. 附加说明里引用的图片。
    markdownImageIds(card.notes).distinct().forEachIndexed { index, imageId ->
        addImage("${card.primaryName}(附加说明${index + 1})", imageId)
    }

    return assets
}

/**
 * 把 [card] 的全部图片素材打包成 zip 保存到系统「下载」目录的 HyperFVM 子目录。
 *
 * 静态图原样从数据包拷入；动图先确保 SWF 已渲染成帧缓存，再按公共画布原始尺寸逐帧贴回后
 * 编码成 GIF89a。缺失的图片或拿不到的动图跳过并记日志，不影响其余条目；
 * 一个条目都没写出来时按失败处理。
 *
 * @return 成功时返回给用户看的保存路径（Android `Download/HyperFVM/卡名.zip`，桌面完整路径）；
 * 失败或取消时返回 null（取消会原样抛出 [CancellationException]）。
 */
internal suspend fun exportCardAssets(env: AppEnv, card: DefenseCard): String? {
    val assets = buildCardExportAssets(card)
    val zipName = cardAssetZipFileName(card)
    return withContext(Dispatchers.IO) {
        val dir = File(env.cacheDir, AssetExportCacheDirName)
        if (!dir.isDirectory && !dir.mkdirs()) {
            env.log(Tag, "create export dir failed: ${dir.absolutePath}")
            return@withContext null
        }
        val zipFile = File(dir, "card_assets_${card.id}_${System.currentTimeMillis()}.zip")
        try {
            var written = 0
            ZipOutputStream(BufferedOutputStream(FileOutputStream(zipFile))).use { zip ->
                // 素材本身已是压缩格式（WebP / GIF），DEFLATED 用 0 级档位只做存储块，不再二次压缩。
                zip.setLevel(Deflater.NO_COMPRESSION)
                for (asset in assets) {
                    currentCoroutineContext().ensureActive()
                    val ok = when (asset) {
                        is CardExportAsset.Image -> writeImageEntry(env, zip, asset)
                        is CardExportAsset.Animation -> writeAnimationEntry(env, zip, asset)
                    }
                    if (ok) written++
                }
            }
            if (written == 0) {
                env.log(Tag, "no asset exported: card=${card.id}")
                return@withContext null
            }
            env.saveFileToDownloads(zipFile, zipName)
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            env.log(Tag, "export card assets failed: card=${card.id}, ${t.stackTraceToString()}")
            null
        } finally {
            zipFile.delete()
        }
    }
}

/** 把一个数据包静态图原样写进 zip 条目，沿用它自己的扩展名（数据包可能是 webp 或 png）。 */
private fun writeImageEntry(env: AppEnv, zip: ZipOutputStream, asset: CardExportAsset.Image): Boolean {
    val source = PackImages.file(asset.imageId)
    if (source == null || !source.isFile) {
        env.log(Tag, "skip missing image: ${asset.imageId}")
        return false
    }
    val extension = source.extension.ifEmpty { "webp" }
    zip.putNextEntry(ZipEntry("${asset.fileName}.$extension"))
    source.inputStream().use { input -> input.copyTo(zip) }
    zip.closeEntry()
    return true
}

/** 确保动图就绪并把整段动画编码成 GIF 写进 zip 条目；动图不可用或画布尺寸异常时跳过。 */
private suspend fun writeAnimationEntry(env: AppEnv, zip: ZipOutputStream, asset: CardExportAsset.Animation): Boolean {
    val formId = asset.formId
    if (!CardAnimations.ensureAndAwait(env, formId)) {
        env.log(Tag, "skip unavailable animation: $formId")
        return false
    }
    val animation = (CardAnimations.stateFlow(formId).value as? CardAnimState.Ready)?.animation
    if (animation == null || animation.frameCount <= 0 ||
        animation.canvasWidth !in 1..MaxGifDimension || animation.canvasHeight !in 1..MaxGifDimension
    ) {
        env.log(Tag, "skip animation without usable frames: $formId")
        return false
    }
    zip.putNextEntry(ZipEntry("${asset.fileName}.gif"))
    val buffered = BufferedOutputStream(zip, GifBufferSize)
    writeAnimationGif(animation, buffered)
    // 只 flush 不 close：BufferedOutputStream.close 会把整个 zip 流一起关掉。
    buffered.flush()
    zip.closeEntry()
    return true
}

/**
 * 把一段动图按公共画布原始尺寸合成 GIF 写到 [out]。
 *
 * 每帧解码出的是按可见范围裁剪过的帧图（non-premultiplied ARGB），这里按 [CardAnimation.boxes]
 * 里的归一化位置贴回整幅画布，其余区域保持透明；空帧或解码失败的帧写一整帧透明占位，
 * 保证 GIF 帧数与时长跟原动画一致。
 */
private suspend fun writeAnimationGif(animation: CardAnimation, out: OutputStream) {
    val canvasWidth = animation.canvasWidth
    val canvasHeight = animation.canvasHeight
    val canvasPixels = IntArray(canvasWidth * canvasHeight)
    var framePixels = IntArray(0)
    val encoder = GifEncoder(out, canvasWidth, canvasHeight, animation.frameRate)
    for (index in 0 until animation.frameCount) {
        currentCoroutineContext().ensureActive()
        val box = animation.boxes.getOrNull(index)
        val frame = if (box == null || box.isEmpty || !box.isFinite()) {
            null
        } else {
            CardAnimations.loadFrame(animation, index)
        }
        if (box == null || frame == null) {
            encoder.writeFrame(null)
            continue
        }
        val needed = frame.width * frame.height
        if (framePixels.size < needed) framePixels = IntArray(needed)
        frame.readPixels(framePixels)
        canvasPixels.fill(0)
        val dstLeft = (box.left * canvasWidth).roundToInt().coerceIn(0, canvasWidth - 1)
        val dstTop = (box.top * canvasHeight).roundToInt().coerceIn(0, canvasHeight - 1)
        val copyWidth = minOf(frame.width, canvasWidth - dstLeft)
        val copyHeight = minOf(frame.height, canvasHeight - dstTop)
        if (copyWidth <= 0 || copyHeight <= 0) {
            encoder.writeFrame(null)
            continue
        }
        for (row in 0 until copyHeight) {
            System.arraycopy(
                framePixels,
                row * frame.width,
                canvasPixels,
                (dstTop + row) * canvasWidth + dstLeft,
                copyWidth,
            )
        }
        encoder.writeFrame(canvasPixels)
    }
    encoder.finish()
}

/** 文件名清洗：把 Windows / Android 文件系统不允许的字符与控制字符换成下划线，去掉首尾空白与结尾的点。 */
private fun sanitizeFileNamePart(name: String): String? {
    val safe = buildString {
        for (char in name) {
            val illegal = char in "\\/:*?\"<>|" || char.isISOControl()
            append(if (illegal) '_' else char)
        }
    }.trim().trimEnd('.', ' ')
    return safe.takeIf { it.isNotEmpty() }
}
