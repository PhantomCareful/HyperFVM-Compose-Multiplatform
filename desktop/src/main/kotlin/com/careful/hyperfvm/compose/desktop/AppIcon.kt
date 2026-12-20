package com.careful.hyperfvm.compose.desktop

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.PathParser

/**
 * 托盘与任务栏用的应用图标：品牌色圆角方块 + 白色字标。
 *
 * 直接画出来而不是加载图片：托盘图标要交给 AWT，而 shared 的 composeResources 里
 * 只有 Android 用的 24dp 单色矢量（白字标在浅色任务栏上会看不见）。这里补一个
 * 带底色的版本，顺带把 `gradlew run` 时的咖啡杯图标换掉。
 *
 * 字标路径与 `shared/src/commonMain/composeResources/drawable/ic_rodent.xml` 保持一致（24 视口）。
 */
internal object AppIcon : Painter() {

    /** 与 `@color/ic_launcher_background` 同一个值。 */
    private val Background = Color(0xFF3482FF)

    /** 图标外框相对边长的比例：0.22 接近 Android 自适应图标的圆角观感。 */
    private const val CornerPercent = 0.22f

    /** 字标在 24 视口里宽约 20、高约 18，留一点内边距避免贴边。 */
    private const val GlyphScale = 0.86f

    private val glyph: Path = PathParser().parsePathString(GlyphPathData).toPath()

    override val intrinsicSize: Size = Size(64f, 64f)

    override fun DrawScope.onDraw() {
        val side = size.minDimension
        drawRoundRect(
            color = Background,
            size = Size(side, side),
            cornerRadius = CornerRadius(side * CornerPercent),
        )
        // 先按边长把 24 视口缩放到整块画布，再乘 GlyphScale 留出内边距，最后居中。
        val scale = side / Viewport * GlyphScale
        val offset = (side - Viewport * scale) / 2f
        withTransform({
            translate(offset, offset)
            scale(scale, scale, pivot = Offset.Zero)
        }) {
            drawPath(path = glyph, color = Color.White)
        }
    }

    private const val Viewport = 24f

    private const val GlyphPathData =
        "M21.33,17.39C22.73,18.66 21.8,21 19.92,21H11.06C8.25,21 6,18.75 6,15.94V15.89C3.7," +
            "15.42 2,13.41 2,11C2,8.25 4.22,6 7,6H9.5C9.8,6 10,5.77 10,5.5S9.8,5 9.5,5H7V3H9.5C10.88," +
            "3 12,4.13 12,5.5C12,6.89 10.88,8 9.5,8H7C5.34,8 4,9.33 4,11C4,12.37 4.92,13.5 6.14," +
            "13.87C6.7,11.67 8.67,10 11.06,10C11.86,10 12.66,10.22 13.36,10.55C11.95,11.34 11,12.8 " +
            "11,14.5C11,15.75 11.5,16.87 12.33,17.67L13.03,16.97C12.38,16.36 12,15.47 12,14.5C12," +
            "11.91 14.34,11 15.5,11C17.58,11 19.45,12.89 18.94,15.23L21.33,17.39M18,19C18.56,19 " +
            "19,18.56 19,18S18.56,17 18,17 17,17.44 17,18 17.44,19 18,19Z"
}
