package com.careful.hyperfvm.compose.data.cardanim

/**
 * 动图渲染修复位：每个位对应一类只影响部分 SWF 的渲染 / 解码修复。
 *
 * 缓存 state 里记录两样东西：该 SWF 涉及哪些修复位（features，由 [swfRenderFixes] 从解析结果
 * 判定），以及生成缓存时渲染器已包含哪些修复位（appliedFixes）。读缓存时只有「涉及了尚未应用
 * 的修复位」才失效重建，其余形态继续复用，不再因为新增修复全量重建。
 *
 * 新增修复位时：如果旧版本解析器在生成缓存时已能判定该特性（例如新的位图格式 / 滤镜类型），
 * 检测加进 [swfRenderFixes] 即可让历史缓存自动按位失效；若是全新的检测口径，旧缓存没有
 * 特征位可查，需要像 [LegacyPaletteHexIds] 一样给旧 schema 配一份一次性迁移清单。
 */
internal object RenderFix {
    /** DefineBitsLossless2 format 3（8-bit 调色板）位图解码修复。 */
    const val Lossless2Palette = 1 shl 0

    /** 把独立的 `ReplaceEffectMovie` 效果精灵合并进舞台根的修复（如百变蛇三个形态）。 */
    const val EffectMovie = 1 shl 1

    /** 把独立的 `BacksideMovie` 背层精灵按帧标签同步后合并进舞台根的修复（护罩类除处女座精灵不转形态外的全部形态）。 */
    const val BacksideMovie = 1 shl 2

    /**
     * 去掉无法对齐的背层的修复：处女座精灵不转形态的背层与主体无法对齐，改为只画主体、
     * 不合成背层。位 3 曾用于已撤回的背层相对位移修复，不再复用，避免命中保留旧位的历史缓存。
     */
    const val DropBackside = 1 shl 4

    /** 当前渲染器已包含的全部修复位。 */
    const val Current = Lossless2Palette or EffectMovie or BacksideMovie or DropBackside
}

/** 该 SWF 的渲染内容涉及哪些修复位；只看解析后可达、实际会被绘制的位图。 */
internal fun swfRenderFixes(movie: SwfMovie): Int {
    var fixes = 0
    if (movie.effectMovieComposed) fixes = fixes or RenderFix.EffectMovie
    if (movie.backsideMovieComposed) fixes = fixes or RenderFix.BacksideMovie
    if (movie.backsideDropped) fixes = fixes or RenderFix.DropBackside
    for (def in movie.bitmaps.values) {
        if (def.code == 36 && def.payload.size > 2 && (def.payload[2].toInt() and 0xFF) == 3) {
            fixes = fixes or RenderFix.Lossless2Palette
            break
        }
    }
    return fixes
}

/**
 * schema 6 时代旧缓存里使用了 format 3 调色板位图的形态（SWF hex id 的小写裸串）。
 *
 * 这些形态在旧版本渲染时缺层（例如神农氏神使 / 圣神 / 四转的后背火焰），升到 schema 7
 * 必须重新渲染；不在清单里的形态没有受这次修复影响，旧缓存读取时直接迁移沿用，避免全量
 * 重建。清单由 2026-12 全量扫描 CDN 上 CardLibrary 登记的 707 个 SWF 得到（36 个含
 * DefineBitsLossless2 format 3 位图）。
 */
internal val LegacyPaletteHexIds: Set<String> = setOf(
    "11120780",
    "1112078e",
    "1112078f",
    "1112085d",
    "1112206d",
    "11122100",
    "1112210e",
    "1112210f",
    "1112236a",
    "1112236b",
    "1112236c",
    "1112236d",
    "11122660",
    "1112266e",
    "1112266f",
    "1112280a",
    "1112280b",
    "1112280c",
    "1112280d",
    "11122860",
    "1112286e",
    "1112286f",
    "1112298a",
    "1112298b",
    "1112298c",
    "1112298d",
    "11131090",
    "1113109e",
    "1113109f",
    "1139068a",
    "1139068b",
    "1139068c",
    "1139068d",
    "11120210",
    "1112021e",
    "1112021f",
)

/**
 * schema 7 早期缓存里由身体与 `ReplaceEffectMovie` 两个精灵组成、但只提取了第一段身体
 * 精灵（缺少第二段变身光环）的形态（SWF hex id 的小写裸串）。
 *
 * 旧解析器没有产出效果精灵，state 里的 features 不会带 [RenderFix.EffectMovie] 位，
 * 无法按位失效；这三个百变蛇形态在旧缓存里结尾大段空白且缺效果，读取时直接判定失效重建。
 */
internal val LegacyEffectMovieHexIds: Set<String> = setOf(
    "11390730",
    "1139073e",
    "1139073f",
)

/**
 * schema 7 早期缓存里只提取了 `ProtectorMovie` 与 `ProtectorBacksideMovie` 两个精灵中的一层
 * （缺少另一层）的形态（SWF hex id 的小写裸串）。
 *
 * 旧解析器把两层都当成普通 `...Movie`，按 SymbolClass 顺序只取先出现的一个作根，且不会合成
 * 背层；state 里的 features 不会带 [RenderFix.BacksideMovie] 位，无法按位失效。这 25 个形态
 * 是护罩类 9 张卡除处女座精灵不转形态（已改为去掉背层，见 [LegacyDropBacksideHexIds]）之外的
 * 全部形态，由 2026-12 扫描全部护罩类 SWF 得到，读取时直接判定失效重建。
 */
internal val LegacyBacksideMovieHexIds: Set<String> = setOf(
    "11210024",
    "1121002e",
    "1121002f",
    "11220024",
    "11230024",
    "1123002e",
    "1123002f",
    "11240010",
    "1124001e",
    "1124001f",
    "1124002a",
    "1124002b",
    "1124002c",
    "1124002d",
    "1124002e",
    "1124002f",
    "11240030",
    "1124003e",
    "1124003f",
    "11240040",
    "1124004e",
    "1124004f",
    "11250010",
    "1125001e",
    "1125001f",
)

/**
 * schema 7 早期缓存里带背层渲染的处女座精灵不转形态（SWF hex id 的小写裸串）。
 *
 * 该形态背层与主体无法对齐（沿用主体矩阵或保留主时间轴微调实测都偏），新版改为去掉背层
 * 只画主体；旧缓存 state 里的 features 不会带 [RenderFix.DropBackside] 位，无法按位失效，
 * 只有一个形态，读取时直接判定失效重建。
 */
internal val LegacyDropBacksideHexIds: Set<String> = setOf(
    "11240014",
)
