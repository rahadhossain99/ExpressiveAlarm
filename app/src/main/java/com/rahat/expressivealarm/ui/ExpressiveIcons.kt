package com.rahat.expressivealarm.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Crisp, optically balanced Material rounded vector icons. */
object ExpressiveIcons {
    val Alarm: ImageVector by lazy {
        ImageVector.Builder("Alarm", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 21f); arcTo(7.5f, 7.5f, 0f, true, true, 12f, 6f)
                arcTo(7.5f, 7.5f, 0f, true, true, 12f, 21f)
                moveTo(12f, 9.5f); lineTo(12f, 13.5f); lineTo(14.8f, 15.2f)
                moveTo(5.2f, 3.2f); lineTo(2.4f, 5.8f)
                moveTo(18.8f, 3.2f); lineTo(21.6f, 5.8f)
            }
        }.build()
    }

    val AlarmFilled: ImageVector by lazy {
        ImageVector.Builder("AlarmFilled", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                moveTo(12f, 5.5f); arcTo(8f, 8f, 0f, true, true, 12f, 21.5f)
                arcTo(8f, 8f, 0f, true, true, 12f, 5.5f); close()
                moveTo(11f, 9.5f); lineTo(13f, 9.5f); lineTo(13f, 13.1f)
                lineTo(15.6f, 14.7f); lineTo(14.5f, 16.4f); lineTo(11f, 14.2f); close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(5.4f, 3.1f); lineTo(2.4f, 5.8f)
                moveTo(18.6f, 3.1f); lineTo(21.6f, 5.8f)
            }
        }.build()
    }

    val MusicNote: ImageVector by lazy {
        ImageVector.Builder("MusicNote", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 17.5f); lineTo(9f, 5.5f); lineTo(20f, 3.5f); lineTo(20f, 15.5f)
                moveTo(9f, 17.5f); arcTo(3f, 2.5f, 0f, true, true, 3f, 17.5f); arcTo(3f, 2.5f, 0f, true, true, 9f, 17.5f)
                moveTo(20f, 15.5f); arcTo(3f, 2.5f, 0f, true, true, 14f, 15.5f); arcTo(3f, 2.5f, 0f, true, true, 20f, 15.5f)
            }
        }.build()
    }

    val MusicNoteFilled: ImageVector by lazy {
        ImageVector.Builder("MusicNoteFilled", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 3f); lineTo(12f, 13.55f)
                curveTo(11.41f, 13.21f, 10.73f, 13f, 10f, 13f)
                curveTo(7.79f, 13f, 6f, 14.79f, 6f, 17f)
                curveTo(6f, 19.21f, 7.79f, 21f, 10f, 21f)
                curveTo(12.21f, 21f, 14f, 19.21f, 14f, 17f)
                lineTo(14f, 7f); lineTo(18f, 7f); lineTo(18f, 3f); close()
            }
        }.build()
    }

    val Settings: ImageVector by lazy {
        ImageVector.Builder("Settings", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 15f); arcTo(3f, 3f, 0f, true, true, 12f, 9f); arcTo(3f, 3f, 0f, true, true, 12f, 15f)
                moveTo(19.4f, 15f); lineTo(21f, 16f); lineTo(19f, 19.5f); lineTo(17.2f, 18.8f)
                lineTo(15.2f, 20f); lineTo(14.8f, 22f); lineTo(9.2f, 22f); lineTo(8.8f, 20f)
                lineTo(6.8f, 18.8f); lineTo(5f, 19.5f); lineTo(3f, 16f); lineTo(4.6f, 15f)
                lineTo(4.6f, 9f); lineTo(3f, 8f); lineTo(5f, 4.5f); lineTo(6.8f, 5.2f)
                lineTo(8.8f, 4f); lineTo(9.2f, 2f); lineTo(14.8f, 2f); lineTo(15.2f, 4f)
                lineTo(17.2f, 5.2f); lineTo(19f, 4.5f); lineTo(21f, 8f); lineTo(19.4f, 9f); close()
            }
        }.build()
    }

    val Add: ImageVector by lazy {
        ImageVector.Builder("Add", 24.dp, 24.dp, 24f, 24f).apply {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2.4f, strokeLineCap = StrokeCap.Round) {
                moveTo(12f, 5f); lineTo(12f, 19f)
                moveTo(5f, 12f); lineTo(19f, 12f)
            }
        }.build()
    }

    val Check: ImageVector by lazy {
        ImageVector.Builder("Check", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.6f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 12.5f); lineTo(9.8f, 17.2f); lineTo(19f, 7.2f)
            }
        }.build()
    }

    val Close: ImageVector by lazy {
        ImageVector.Builder("Close", 24.dp, 24.dp, 24f, 24f).apply {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2.3f, strokeLineCap = StrokeCap.Round) {
                moveTo(6.5f, 6.5f); lineTo(17.5f, 17.5f)
                moveTo(17.5f, 6.5f); lineTo(6.5f, 17.5f)
            }
        }.build()
    }

    val Play: ImageVector by lazy {
        ImageVector.Builder("Play", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(8f, 5.5f); lineTo(19f, 12f); lineTo(8f, 18.5f); close()
            }
        }.build()
    }

    val Stop: ImageVector by lazy {
        ImageVector.Builder("Stop", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(6.5f, 6.5f); lineTo(17.5f, 6.5f); lineTo(17.5f, 17.5f); lineTo(6.5f, 17.5f); close()
            }
        }.build()
    }

    val Delete: ImageVector by lazy {
        ImageVector.Builder("Delete", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3.5f, 6.5f); lineTo(20.5f, 6.5f)
                moveTo(8.5f, 6.5f); lineTo(8.5f, 4f); lineTo(15.5f, 4f); lineTo(15.5f, 6.5f)
                moveTo(6.5f, 6.5f); lineTo(7.4f, 20f); lineTo(16.6f, 20f); lineTo(17.5f, 6.5f)
            }
        }.build()
    }

    val Bell: ImageVector by lazy {
        ImageVector.Builder("Bell", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18f, 8.5f); arcTo(6f, 6f, 0f, false, false, 6f, 8.5f)
                curveTo(6f, 15f, 3f, 17f, 3f, 17f); lineTo(21f, 17f); curveTo(21f, 17f, 18f, 15f, 18f, 8.5f)
                moveTo(13.73f, 20.5f); arcTo(2f, 2f, 0f, false, true, 10.27f, 20.5f)
            }
        }.build()
    }

    val Bedtime: ImageVector by lazy {
        ImageVector.Builder("Bedtime", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20.5f, 13.2f); arcTo(8.5f, 8.5f, 0f, true, true, 10.8f, 3.5f)
                arcTo(6.8f, 6.8f, 0f, false, false, 20.5f, 13.2f); close()
            }
        }.build()
    }

    val ChevronRight: ImageVector by lazy {
        ImageVector.Builder("ChevronRight", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 6f); lineTo(15.5f, 12f); lineTo(9f, 18f)
            }
        }.build()
    }
}
