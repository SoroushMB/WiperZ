package com.wiperz.app.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Inlined subset of the 32 Material Rounded vector icons actually used by WiperZ,
 * replacing the 11,398-class material-icons-extended artifact (40.4 MB debug DEX).
 */
object WiperZIcons {
    private var _Apps: ImageVector? = null
    val Apps: ImageVector
        get() {
            if (_Apps != null) return _Apps!!
            _Apps = ImageVector.Builder(
                name = "Rounded.Apps",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(4.0f, 8.0f)
                    horizontalLineToRelative(4.0f)
                    lineTo(8.0f, 4.0f)
                    lineTo(4.0f, 4.0f)
                    verticalLineToRelative(4.0f)
                    close()
                    moveTo(10.0f, 20.0f)
                    horizontalLineToRelative(4.0f)
                    verticalLineToRelative(-4.0f)
                    horizontalLineToRelative(-4.0f)
                    verticalLineToRelative(4.0f)
                    close()
                    moveTo(4.0f, 20.0f)
                    horizontalLineToRelative(4.0f)
                    verticalLineToRelative(-4.0f)
                    lineTo(4.0f, 16.0f)
                    verticalLineToRelative(4.0f)
                    close()
                    moveTo(4.0f, 14.0f)
                    horizontalLineToRelative(4.0f)
                    verticalLineToRelative(-4.0f)
                    lineTo(4.0f, 10.0f)
                    verticalLineToRelative(4.0f)
                    close()
                    moveTo(10.0f, 14.0f)
                    horizontalLineToRelative(4.0f)
                    verticalLineToRelative(-4.0f)
                    horizontalLineToRelative(-4.0f)
                    verticalLineToRelative(4.0f)
                    close()
                    moveTo(16.0f, 4.0f)
                    verticalLineToRelative(4.0f)
                    horizontalLineToRelative(4.0f)
                    lineTo(20.0f, 4.0f)
                    horizontalLineToRelative(-4.0f)
                    close()
                    moveTo(10.0f, 8.0f)
                    horizontalLineToRelative(4.0f)
                    lineTo(14.0f, 4.0f)
                    horizontalLineToRelative(-4.0f)
                    verticalLineToRelative(4.0f)
                    close()
                    moveTo(16.0f, 14.0f)
                    horizontalLineToRelative(4.0f)
                    verticalLineToRelative(-4.0f)
                    horizontalLineToRelative(-4.0f)
                    verticalLineToRelative(4.0f)
                    close()
                    moveTo(16.0f, 20.0f)
                    horizontalLineToRelative(4.0f)
                    verticalLineToRelative(-4.0f)
                    horizontalLineToRelative(-4.0f)
                    verticalLineToRelative(4.0f)
                    close()
                }
            }.build()
            return _Apps!!
        }

    private var _ArrowBack: ImageVector? = null
    val ArrowBack: ImageVector
        get() {
            if (_ArrowBack != null) return _ArrowBack!!
            _ArrowBack = ImageVector.Builder(
                name = "Rounded.ArrowBack",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = true,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(19.0f, 11.0f)
                    horizontalLineTo(7.83f)
                    lineToRelative(4.88f, -4.88f)
                    curveToRelative(0.39f, -0.39f, 0.39f, -1.03f, 0.0f, -1.42f)
                    curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0.0f)
                    lineToRelative(-6.59f, 6.59f)
                    curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0.0f, 1.41f)
                    lineToRelative(6.59f, 6.59f)
                    curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0.0f)
                    curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0.0f, -1.41f)
                    lineTo(7.83f, 13.0f)
                    horizontalLineTo(19.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                    reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
                    close()
                }
            }.build()
            return _ArrowBack!!
        }

    private var _ArrowUpward: ImageVector? = null
    val ArrowUpward: ImageVector
        get() {
            if (_ArrowUpward != null) return _ArrowUpward!!
            _ArrowUpward = ImageVector.Builder(
                name = "Rounded.ArrowUpward",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(13.0f, 19.0f)
                    verticalLineTo(7.83f)
                    lineToRelative(4.88f, 4.88f)
                    curveToRelative(0.39f, 0.39f, 1.03f, 0.39f, 1.42f, 0.0f)
                    curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0.0f, -1.41f)
                    lineToRelative(-6.59f, -6.59f)
                    curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0.0f)
                    lineToRelative(-6.6f, 6.58f)
                    curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0.0f, 1.41f)
                    curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0.0f)
                    lineTo(11.0f, 7.83f)
                    verticalLineTo(19.0f)
                    curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                    reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
                    close()
                }
            }.build()
            return _ArrowUpward!!
        }

    private var _AutoFixHigh: ImageVector? = null
    val AutoFixHigh: ImageVector
        get() {
            if (_AutoFixHigh != null) return _AutoFixHigh!!
            _AutoFixHigh = ImageVector.Builder(
                name = "Rounded.AutoFixHigh",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(20.45f, 6.0f)
                    lineToRelative(0.49f, -1.06f)
                    lineTo(22.0f, 4.45f)
                    curveToRelative(0.39f, -0.18f, 0.39f, -0.73f, 0.0f, -0.91f)
                    lineToRelative(-1.06f, -0.49f)
                    lineTo(20.45f, 2.0f)
                    curveToRelative(-0.18f, -0.39f, -0.73f, -0.39f, -0.91f, 0.0f)
                    lineToRelative(-0.49f, 1.06f)
                    lineTo(18.0f, 3.55f)
                    curveToRelative(-0.39f, 0.18f, -0.39f, 0.73f, 0.0f, 0.91f)
                    lineToRelative(1.06f, 0.49f)
                    lineTo(19.55f, 6.0f)
                    curveTo(19.72f, 6.39f, 20.28f, 6.39f, 20.45f, 6.0f)
                    close()
                }
                path(fill = SolidColor(Color.Black)) {
                    moveTo(8.95f, 6.0f)
                    lineToRelative(0.49f, -1.06f)
                    lineToRelative(1.06f, -0.49f)
                    curveToRelative(0.39f, -0.18f, 0.39f, -0.73f, 0.0f, -0.91f)
                    lineTo(9.44f, 3.06f)
                    lineTo(8.95f, 2.0f)
                    curveTo(8.78f, 1.61f, 8.22f, 1.61f, 8.05f, 2.0f)
                    lineTo(7.56f, 3.06f)
                    lineTo(6.5f, 3.55f)
                    curveToRelative(-0.39f, 0.18f, -0.39f, 0.73f, 0.0f, 0.91f)
                    lineToRelative(1.06f, 0.49f)
                    lineTo(8.05f, 6.0f)
                    curveTo(8.22f, 6.39f, 8.78f, 6.39f, 8.95f, 6.0f)
                    close()
                }
                path(fill = SolidColor(Color.Black)) {
                    moveTo(19.55f, 13.5f)
                    lineToRelative(-0.49f, 1.06f)
                    lineTo(18.0f, 15.05f)
                    curveToRelative(-0.39f, 0.18f, -0.39f, 0.73f, 0.0f, 0.91f)
                    lineToRelative(1.06f, 0.49f)
                    lineToRelative(0.49f, 1.06f)
                    curveToRelative(0.18f, 0.39f, 0.73f, 0.39f, 0.91f, 0.0f)
                    lineToRelative(0.49f, -1.06f)
                    lineTo(22.0f, 15.95f)
                    curveToRelative(0.39f, -0.18f, 0.39f, -0.73f, 0.0f, -0.91f)
                    lineToRelative(-1.06f, -0.49f)
                    lineToRelative(-0.49f, -1.06f)
                    curveTo(20.28f, 13.11f, 19.72f, 13.11f, 19.55f, 13.5f)
                    close()
                }
                path(fill = SolidColor(Color.Black)) {
                    moveTo(17.71f, 9.12f)
                    lineToRelative(-2.83f, -2.83f)
                    curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0.0f)
                    lineTo(2.29f, 17.46f)
                    curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0.0f, 1.41f)
                    lineToRelative(2.83f, 2.83f)
                    curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0.0f)
                    lineToRelative(11.17f, -11.17f)
                    curveTo(18.1f, 10.15f, 18.1f, 9.51f, 17.71f, 9.12f)
                    close()
                    moveTo(14.21f, 11.21f)
                    lineToRelative(-1.41f, -1.41f)
                    lineToRelative(1.38f, -1.38f)
                    lineToRelative(1.41f, 1.41f)
                    lineTo(14.21f, 11.21f)
                    close()
                }
            }.build()
            return _AutoFixHigh!!
        }

    private var _BatteryChargingFull: ImageVector? = null
    val BatteryChargingFull: ImageVector
        get() {
            if (_BatteryChargingFull != null) return _BatteryChargingFull!!
            _BatteryChargingFull = ImageVector.Builder(
                name = "Rounded.BatteryChargingFull",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(15.67f, 4.0f)
                    lineTo(14.0f, 4.0f)
                    lineTo(14.0f, 3.0f)
                    curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                    horizontalLineToRelative(-2.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                    verticalLineToRelative(1.0f)
                    lineTo(8.33f, 4.0f)
                    curveTo(7.6f, 4.0f, 7.0f, 4.6f, 7.0f, 5.33f)
                    verticalLineToRelative(15.33f)
                    curveTo(7.0f, 21.4f, 7.6f, 22.0f, 8.34f, 22.0f)
                    horizontalLineToRelative(7.32f)
                    curveToRelative(0.74f, 0.0f, 1.34f, -0.6f, 1.34f, -1.33f)
                    lineTo(17.0f, 5.33f)
                    curveTo(17.0f, 4.6f, 16.4f, 4.0f, 15.67f, 4.0f)
                    close()
                    moveTo(14.61f, 13.24f)
                    lineToRelative(-2.67f, 5.0f)
                    curveToRelative(-0.24f, 0.45f, -0.94f, 0.28f, -0.94f, -0.24f)
                    verticalLineToRelative(-3.5f)
                    lineTo(9.83f, 14.5f)
                    curveToRelative(-0.38f, 0.0f, -0.62f, -0.4f, -0.44f, -0.74f)
                    lineToRelative(2.67f, -5.0f)
                    curveToRelative(0.24f, -0.45f, 0.94f, -0.28f, 0.94f, 0.24f)
                    verticalLineToRelative(3.5f)
                    horizontalLineToRelative(1.17f)
                    curveToRelative(0.37f, 0.0f, 0.62f, 0.4f, 0.44f, 0.74f)
                    close()
                }
            }.build()
            return _BatteryChargingFull!!
        }

    private var _Bolt: ImageVector? = null
    val Bolt: ImageVector
        get() {
            if (_Bolt != null) return _Bolt!!
            _Bolt = ImageVector.Builder(
                name = "Rounded.Bolt",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(10.67f, 21.0f)
                    lineTo(10.67f, 21.0f)
                    curveToRelative(-0.35f, 0.0f, -0.62f, -0.31f, -0.57f, -0.66f)
                    lineTo(11.0f, 14.0f)
                    horizontalLineTo(7.5f)
                    curveToRelative(-0.88f, 0.0f, -0.33f, -0.75f, -0.31f, -0.78f)
                    curveToRelative(1.26f, -2.23f, 3.15f, -5.53f, 5.65f, -9.93f)
                    curveToRelative(0.1f, -0.18f, 0.3f, -0.29f, 0.5f, -0.29f)
                    horizontalLineToRelative(0.0f)
                    curveToRelative(0.35f, 0.0f, 0.62f, 0.31f, 0.57f, 0.66f)
                    lineTo(13.01f, 10.0f)
                    horizontalLineToRelative(3.51f)
                    curveToRelative(0.4f, 0.0f, 0.62f, 0.19f, 0.4f, 0.66f)
                    curveToRelative(-3.29f, 5.74f, -5.2f, 9.09f, -5.75f, 10.05f)
                    curveTo(11.07f, 20.89f, 10.88f, 21.0f, 10.67f, 21.0f)
                    close()
                }
            }.build()
            return _Bolt!!
        }

    private var _CheckCircle: ImageVector? = null
    val CheckCircle: ImageVector
        get() {
            if (_CheckCircle != null) return _CheckCircle!!
            _CheckCircle = ImageVector.Builder(
                name = "Rounded.CheckCircle",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(12.0f, 2.0f)
                    curveTo(6.48f, 2.0f, 2.0f, 6.48f, 2.0f, 12.0f)
                    reflectiveCurveToRelative(4.48f, 10.0f, 10.0f, 10.0f)
                    reflectiveCurveToRelative(10.0f, -4.48f, 10.0f, -10.0f)
                    reflectiveCurveTo(17.52f, 2.0f, 12.0f, 2.0f)
                    close()
                    moveTo(9.29f, 16.29f)
                    lineTo(5.7f, 12.7f)
                    curveToRelative(-0.39f, -0.39f, -0.39f, -1.02f, 0.0f, -1.41f)
                    curveToRelative(0.39f, -0.39f, 1.02f, -0.39f, 1.41f, 0.0f)
                    lineTo(10.0f, 14.17f)
                    lineToRelative(6.88f, -6.88f)
                    curveToRelative(0.39f, -0.39f, 1.02f, -0.39f, 1.41f, 0.0f)
                    curveToRelative(0.39f, 0.39f, 0.39f, 1.02f, 0.0f, 1.41f)
                    lineToRelative(-7.59f, 7.59f)
                    curveToRelative(-0.38f, 0.39f, -1.02f, 0.39f, -1.41f, 0.0f)
                    close()
                }
            }.build()
            return _CheckCircle!!
        }

    private var _CleaningServices: ImageVector? = null
    val CleaningServices: ImageVector
        get() {
            if (_CleaningServices != null) return _CleaningServices!!
            _CleaningServices = ImageVector.Builder(
                name = "Rounded.CleaningServices",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(16.0f, 11.0f)
                    horizontalLineToRelative(-1.0f)
                    verticalLineTo(4.0f)
                    curveToRelative(0.0f, -1.66f, -1.34f, -3.0f, -3.0f, -3.0f)
                    horizontalLineToRelative(0.0f)
                    curveToRelative(-1.66f, 0.0f, -3.0f, 1.34f, -3.0f, 3.0f)
                    verticalLineToRelative(7.0f)
                    horizontalLineTo(8.0f)
                    curveToRelative(-2.76f, 0.0f, -5.0f, 2.24f, -5.0f, 5.0f)
                    verticalLineToRelative(5.0f)
                    curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                    horizontalLineToRelative(14.0f)
                    curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
                    verticalLineToRelative(-5.0f)
                    curveTo(21.0f, 13.24f, 18.76f, 11.0f, 16.0f, 11.0f)
                    close()
                    moveTo(19.0f, 21.0f)
                    horizontalLineToRelative(-2.0f)
                    verticalLineToRelative(-3.0f)
                    curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                    reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1.0f)
                    verticalLineToRelative(3.0f)
                    horizontalLineToRelative(-2.0f)
                    verticalLineToRelative(-3.0f)
                    curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                    reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1.0f)
                    verticalLineToRelative(3.0f)
                    horizontalLineTo(9.0f)
                    verticalLineToRelative(-3.0f)
                    curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                    reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1.0f)
                    verticalLineToRelative(3.0f)
                    horizontalLineTo(5.0f)
                    verticalLineToRelative(-5.0f)
                    curveToRelative(0.0f, -1.65f, 1.35f, -3.0f, 3.0f, -3.0f)
                    horizontalLineToRelative(8.0f)
                    curveToRelative(1.65f, 0.0f, 3.0f, 1.35f, 3.0f, 3.0f)
                    verticalLineTo(21.0f)
                    close()
                }
            }.build()
            return _CleaningServices!!
        }

    private var _Dashboard: ImageVector? = null
    val Dashboard: ImageVector
        get() {
            if (_Dashboard != null) return _Dashboard!!
            _Dashboard = ImageVector.Builder(
                name = "Rounded.Dashboard",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(4.0f, 13.0f)
                    horizontalLineToRelative(6.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                    lineTo(11.0f, 4.0f)
                    curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                    lineTo(4.0f, 3.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                    verticalLineToRelative(8.0f)
                    curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                    close()
                    moveTo(4.0f, 21.0f)
                    horizontalLineToRelative(6.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                    verticalLineToRelative(-4.0f)
                    curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                    lineTo(4.0f, 15.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                    verticalLineToRelative(4.0f)
                    curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                    close()
                    moveTo(14.0f, 21.0f)
                    horizontalLineToRelative(6.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                    verticalLineToRelative(-8.0f)
                    curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                    horizontalLineToRelative(-6.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                    verticalLineToRelative(8.0f)
                    curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                    close()
                    moveTo(13.0f, 4.0f)
                    verticalLineToRelative(4.0f)
                    curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                    horizontalLineToRelative(6.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                    lineTo(21.0f, 4.0f)
                    curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                    horizontalLineToRelative(-6.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                    close()
                }
            }.build()
            return _Dashboard!!
        }

    private var _Delete: ImageVector? = null
    val Delete: ImageVector
        get() {
            if (_Delete != null) return _Delete!!
            _Delete = ImageVector.Builder(
                name = "Rounded.Delete",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(6.0f, 19.0f)
                    curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                    horizontalLineToRelative(8.0f)
                    curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
                    verticalLineTo(9.0f)
                    curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                    horizontalLineTo(8.0f)
                    curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
                    verticalLineToRelative(10.0f)
                    close()
                    moveTo(18.0f, 4.0f)
                    horizontalLineToRelative(-2.5f)
                    lineToRelative(-0.71f, -0.71f)
                    curveToRelative(-0.18f, -0.18f, -0.44f, -0.29f, -0.7f, -0.29f)
                    horizontalLineTo(9.91f)
                    curveToRelative(-0.26f, 0.0f, -0.52f, 0.11f, -0.7f, 0.29f)
                    lineTo(8.5f, 4.0f)
                    horizontalLineTo(6.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                    reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
                    horizontalLineToRelative(12.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                    reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
                    close()
                }
            }.build()
            return _Delete!!
        }

    private var _DeleteForever: ImageVector? = null
    val DeleteForever: ImageVector
        get() {
            if (_DeleteForever != null) return _DeleteForever!!
            _DeleteForever = ImageVector.Builder(
                name = "Rounded.DeleteForever",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(6.0f, 19.0f)
                    curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                    horizontalLineToRelative(8.0f)
                    curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
                    verticalLineTo(7.0f)
                    horizontalLineTo(6.0f)
                    verticalLineTo(19.0f)
                    close()
                    moveTo(9.17f, 12.59f)
                    curveToRelative(-0.39f, -0.39f, -0.39f, -1.02f, 0.0f, -1.41f)
                    curveToRelative(0.39f, -0.39f, 1.02f, -0.39f, 1.41f, 0.0f)
                    lineTo(12.0f, 12.59f)
                    lineToRelative(1.41f, -1.41f)
                    curveToRelative(0.39f, -0.39f, 1.02f, -0.39f, 1.41f, 0.0f)
                    reflectiveCurveToRelative(0.39f, 1.02f, 0.0f, 1.41f)
                    lineTo(13.41f, 14.0f)
                    lineToRelative(1.41f, 1.41f)
                    curveToRelative(0.39f, 0.39f, 0.39f, 1.02f, 0.0f, 1.41f)
                    reflectiveCurveToRelative(-1.02f, 0.39f, -1.41f, 0.0f)
                    lineTo(12.0f, 15.41f)
                    lineToRelative(-1.41f, 1.41f)
                    curveToRelative(-0.39f, 0.39f, -1.02f, 0.39f, -1.41f, 0.0f)
                    curveToRelative(-0.39f, -0.39f, -0.39f, -1.02f, 0.0f, -1.41f)
                    lineTo(10.59f, 14.0f)
                    lineTo(9.17f, 12.59f)
                    close()
                    moveTo(18.0f, 4.0f)
                    horizontalLineToRelative(-2.5f)
                    lineToRelative(-0.71f, -0.71f)
                    curveTo(14.61f, 3.11f, 14.35f, 3.0f, 14.09f, 3.0f)
                    horizontalLineTo(9.91f)
                    curveToRelative(-0.26f, 0.0f, -0.52f, 0.11f, -0.7f, 0.29f)
                    lineTo(8.5f, 4.0f)
                    horizontalLineTo(6.0f)
                    curveTo(5.45f, 4.0f, 5.0f, 4.45f, 5.0f, 5.0f)
                    reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
                    horizontalLineToRelative(12.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                    reflectiveCurveTo(18.55f, 4.0f, 18.0f, 4.0f)
                    close()
                }
            }.build()
            return _DeleteForever!!
        }

    private var _DeleteSweep: ImageVector? = null
    val DeleteSweep: ImageVector
        get() {
            if (_DeleteSweep != null) return _DeleteSweep!!
            _DeleteSweep = ImageVector.Builder(
                name = "Rounded.DeleteSweep",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(16.0f, 16.0f)
                    horizontalLineToRelative(2.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
                    reflectiveCurveToRelative(-0.45f, 1.0f, -1.0f, 1.0f)
                    horizontalLineToRelative(-2.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
                    reflectiveCurveToRelative(0.45f, -1.0f, 1.0f, -1.0f)
                    close()
                    moveTo(16.0f, 8.0f)
                    horizontalLineToRelative(5.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
                    reflectiveCurveToRelative(-0.45f, 1.0f, -1.0f, 1.0f)
                    horizontalLineToRelative(-5.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
                    reflectiveCurveToRelative(0.45f, -1.0f, 1.0f, -1.0f)
                    close()
                    moveTo(16.0f, 12.0f)
                    horizontalLineToRelative(4.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
                    reflectiveCurveToRelative(-0.45f, 1.0f, -1.0f, 1.0f)
                    horizontalLineToRelative(-4.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
                    reflectiveCurveToRelative(0.45f, -1.0f, 1.0f, -1.0f)
                    close()
                    moveTo(3.0f, 18.0f)
                    curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                    horizontalLineToRelative(6.0f)
                    curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
                    lineTo(13.0f, 8.0f)
                    lineTo(3.0f, 8.0f)
                    verticalLineToRelative(10.0f)
                    close()
                    moveTo(13.0f, 5.0f)
                    horizontalLineToRelative(-2.0f)
                    lineToRelative(-0.71f, -0.71f)
                    curveToRelative(-0.18f, -0.18f, -0.44f, -0.29f, -0.7f, -0.29f)
                    lineTo(6.41f, 4.0f)
                    curveToRelative(-0.26f, 0.0f, -0.52f, 0.11f, -0.7f, 0.29f)
                    lineTo(5.0f, 5.0f)
                    lineTo(3.0f, 5.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                    reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
                    horizontalLineToRelative(10.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                    reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
                    close()
                }
            }.build()
            return _DeleteSweep!!
        }

    private var _Description: ImageVector? = null
    val Description: ImageVector
        get() {
            if (_Description != null) return _Description!!
            _Description = ImageVector.Builder(
                name = "Rounded.Description",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(14.59f, 2.59f)
                    curveToRelative(-0.38f, -0.38f, -0.89f, -0.59f, -1.42f, -0.59f)
                    lineTo(6.0f, 2.0f)
                    curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
                    verticalLineToRelative(16.0f)
                    curveToRelative(0.0f, 1.1f, 0.89f, 2.0f, 1.99f, 2.0f)
                    lineTo(18.0f, 22.0f)
                    curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
                    lineTo(20.0f, 8.83f)
                    curveToRelative(0.0f, -0.53f, -0.21f, -1.04f, -0.59f, -1.41f)
                    lineToRelative(-4.82f, -4.83f)
                    close()
                    moveTo(15.0f, 18.0f)
                    lineTo(9.0f, 18.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
                    reflectiveCurveToRelative(0.45f, -1.0f, 1.0f, -1.0f)
                    horizontalLineToRelative(6.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
                    reflectiveCurveToRelative(-0.45f, 1.0f, -1.0f, 1.0f)
                    close()
                    moveTo(15.0f, 14.0f)
                    lineTo(9.0f, 14.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
                    reflectiveCurveToRelative(0.45f, -1.0f, 1.0f, -1.0f)
                    horizontalLineToRelative(6.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
                    reflectiveCurveToRelative(-0.45f, 1.0f, -1.0f, 1.0f)
                    close()
                    moveTo(13.0f, 8.0f)
                    lineTo(13.0f, 3.5f)
                    lineTo(18.5f, 9.0f)
                    lineTo(14.0f, 9.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
                    close()
                }
            }.build()
            return _Description!!
        }

    private var _Download: ImageVector? = null
    val Download: ImageVector
        get() {
            if (_Download != null) return _Download!!
            _Download = ImageVector.Builder(
                name = "Rounded.Download",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(16.59f, 9.0f)
                    horizontalLineTo(15.0f)
                    verticalLineTo(4.0f)
                    curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                    horizontalLineToRelative(-4.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                    verticalLineToRelative(5.0f)
                    horizontalLineTo(7.41f)
                    curveToRelative(-0.89f, 0.0f, -1.34f, 1.08f, -0.71f, 1.71f)
                    lineToRelative(4.59f, 4.59f)
                    curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0.0f)
                    lineToRelative(4.59f, -4.59f)
                    curveToRelative(0.63f, -0.63f, 0.19f, -1.71f, -0.7f, -1.71f)
                    close()
                    moveTo(5.0f, 19.0f)
                    curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                    horizontalLineToRelative(12.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                    reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
                    horizontalLineTo(6.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                    close()
                }
            }.build()
            return _Download!!
        }

    private var _ErrorOutline: ImageVector? = null
    val ErrorOutline: ImageVector
        get() {
            if (_ErrorOutline != null) return _ErrorOutline!!
            _ErrorOutline = ImageVector.Builder(
                name = "Rounded.ErrorOutline",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(12.0f, 7.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
                    verticalLineToRelative(4.0f)
                    curveToRelative(0.0f, 0.55f, -0.45f, 1.0f, -1.0f, 1.0f)
                    reflectiveCurveToRelative(-1.0f, -0.45f, -1.0f, -1.0f)
                    lineTo(11.0f, 8.0f)
                    curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
                    close()
                    moveTo(11.99f, 2.0f)
                    curveTo(6.47f, 2.0f, 2.0f, 6.48f, 2.0f, 12.0f)
                    reflectiveCurveToRelative(4.47f, 10.0f, 9.99f, 10.0f)
                    curveTo(17.52f, 22.0f, 22.0f, 17.52f, 22.0f, 12.0f)
                    reflectiveCurveTo(17.52f, 2.0f, 11.99f, 2.0f)
                    close()
                    moveTo(12.0f, 20.0f)
                    curveToRelative(-4.42f, 0.0f, -8.0f, -3.58f, -8.0f, -8.0f)
                    reflectiveCurveToRelative(3.58f, -8.0f, 8.0f, -8.0f)
                    reflectiveCurveToRelative(8.0f, 3.58f, 8.0f, 8.0f)
                    reflectiveCurveToRelative(-3.58f, 8.0f, -8.0f, 8.0f)
                    close()
                    moveTo(13.0f, 17.0f)
                    horizontalLineToRelative(-2.0f)
                    verticalLineToRelative(-2.0f)
                    horizontalLineToRelative(2.0f)
                    verticalLineToRelative(2.0f)
                    close()
                }
            }.build()
            return _ErrorOutline!!
        }

    private var _Folder: ImageVector? = null
    val Folder: ImageVector
        get() {
            if (_Folder != null) return _Folder!!
            _Folder = ImageVector.Builder(
                name = "Rounded.Folder",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(10.59f, 4.59f)
                    curveTo(10.21f, 4.21f, 9.7f, 4.0f, 9.17f, 4.0f)
                    horizontalLineTo(4.0f)
                    curveToRelative(-1.1f, 0.0f, -1.99f, 0.9f, -1.99f, 2.0f)
                    lineTo(2.0f, 18.0f)
                    curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                    horizontalLineToRelative(16.0f)
                    curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
                    verticalLineTo(8.0f)
                    curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                    horizontalLineToRelative(-8.0f)
                    lineToRelative(-1.41f, -1.41f)
                    close()
                }
            }.build()
            return _Folder!!
        }

    private var _FolderOpen: ImageVector? = null
    val FolderOpen: ImageVector
        get() {
            if (_FolderOpen != null) return _FolderOpen!!
            _FolderOpen = ImageVector.Builder(
                name = "Rounded.FolderOpen",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(20.0f, 6.0f)
                    horizontalLineToRelative(-8.0f)
                    lineToRelative(-1.41f, -1.41f)
                    curveTo(10.21f, 4.21f, 9.7f, 4.0f, 9.17f, 4.0f)
                    lineTo(4.0f, 4.0f)
                    curveToRelative(-1.1f, 0.0f, -1.99f, 0.9f, -1.99f, 2.0f)
                    lineTo(2.0f, 18.0f)
                    curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                    horizontalLineToRelative(16.0f)
                    curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
                    lineTo(22.0f, 8.0f)
                    curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                    close()
                    moveTo(19.0f, 18.0f)
                    lineTo(5.0f, 18.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
                    lineTo(4.0f, 9.0f)
                    curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
                    horizontalLineToRelative(14.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
                    verticalLineToRelative(8.0f)
                    curveToRelative(0.0f, 0.55f, -0.45f, 1.0f, -1.0f, 1.0f)
                    close()
                }
            }.build()
            return _FolderOpen!!
        }

    private var _History: ImageVector? = null
    val History: ImageVector
        get() {
            if (_History != null) return _History!!
            _History = ImageVector.Builder(
                name = "Rounded.History",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(13.26f, 3.0f)
                    curveTo(8.17f, 2.86f, 4.0f, 6.95f, 4.0f, 12.0f)
                    lineTo(2.21f, 12.0f)
                    curveToRelative(-0.45f, 0.0f, -0.67f, 0.54f, -0.35f, 0.85f)
                    lineToRelative(2.79f, 2.8f)
                    curveToRelative(0.2f, 0.2f, 0.51f, 0.2f, 0.71f, 0.0f)
                    lineToRelative(2.79f, -2.8f)
                    curveToRelative(0.31f, -0.31f, 0.09f, -0.85f, -0.36f, -0.85f)
                    lineTo(6.0f, 12.0f)
                    curveToRelative(0.0f, -3.9f, 3.18f, -7.05f, 7.1f, -7.0f)
                    curveToRelative(3.72f, 0.05f, 6.85f, 3.18f, 6.9f, 6.9f)
                    curveToRelative(0.05f, 3.91f, -3.1f, 7.1f, -7.0f, 7.1f)
                    curveToRelative(-1.61f, 0.0f, -3.1f, -0.55f, -4.28f, -1.48f)
                    curveToRelative(-0.4f, -0.31f, -0.96f, -0.28f, -1.32f, 0.08f)
                    curveToRelative(-0.42f, 0.42f, -0.39f, 1.13f, 0.08f, 1.49f)
                    curveTo(9.0f, 20.29f, 10.91f, 21.0f, 13.0f, 21.0f)
                    curveToRelative(5.05f, 0.0f, 9.14f, -4.17f, 9.0f, -9.26f)
                    curveToRelative(-0.13f, -4.69f, -4.05f, -8.61f, -8.74f, -8.74f)
                    close()
                    moveTo(12.75f, 8.0f)
                    curveToRelative(-0.41f, 0.0f, -0.75f, 0.34f, -0.75f, 0.75f)
                    verticalLineToRelative(3.68f)
                    curveToRelative(0.0f, 0.35f, 0.19f, 0.68f, 0.49f, 0.86f)
                    lineToRelative(3.12f, 1.85f)
                    curveToRelative(0.36f, 0.21f, 0.82f, 0.09f, 1.03f, -0.26f)
                    curveToRelative(0.21f, -0.36f, 0.09f, -0.82f, -0.26f, -1.03f)
                    lineToRelative(-2.88f, -1.71f)
                    verticalLineToRelative(-3.4f)
                    curveToRelative(0.0f, -0.4f, -0.34f, -0.74f, -0.75f, -0.74f)
                    close()
                }
            }.build()
            return _History!!
        }

    private var _InstallMobile: ImageVector? = null
    val InstallMobile: ImageVector
        get() {
            if (_InstallMobile != null) return _InstallMobile!!
            _InstallMobile = ImageVector.Builder(
                name = "Rounded.InstallMobile",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(18.71f, 13.29f)
                    lineToRelative(3.59f, -3.59f)
                    curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0.0f, -1.41f)
                    lineToRelative(0.0f, 0.0f)
                    curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0.0f)
                    lineTo(19.0f, 10.17f)
                    verticalLineTo(4.0f)
                    curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                    horizontalLineToRelative(0.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                    verticalLineToRelative(6.17f)
                    lineToRelative(-1.89f, -1.88f)
                    curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0.0f)
                    lineToRelative(0.0f, 0.0f)
                    curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0.0f, 1.41f)
                    lineToRelative(3.59f, 3.59f)
                    curveTo(17.69f, 13.68f, 18.32f, 13.68f, 18.71f, 13.29f)
                    close()
                }
                path(fill = SolidColor(Color.Black)) {
                    moveTo(17.0f, 18.0f)
                    horizontalLineTo(7.0f)
                    verticalLineTo(6.0f)
                    horizontalLineToRelative(7.0f)
                    verticalLineTo(1.0f)
                    horizontalLineTo(7.0f)
                    curveTo(5.9f, 1.0f, 5.0f, 1.9f, 5.0f, 3.0f)
                    verticalLineToRelative(18.0f)
                    curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                    horizontalLineToRelative(10.0f)
                    curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
                    verticalLineToRelative(-5.0f)
                    horizontalLineToRelative(-2.0f)
                    verticalLineTo(18.0f)
                    close()
                }
            }.build()
            return _InstallMobile!!
        }

    private var _KeyboardArrowDown: ImageVector? = null
    val KeyboardArrowDown: ImageVector
        get() {
            if (_KeyboardArrowDown != null) return _KeyboardArrowDown!!
            _KeyboardArrowDown = ImageVector.Builder(
                name = "Rounded.KeyboardArrowDown",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(8.12f, 9.29f)
                    lineTo(12.0f, 13.17f)
                    lineToRelative(3.88f, -3.88f)
                    curveToRelative(0.39f, -0.39f, 1.02f, -0.39f, 1.41f, 0.0f)
                    curveToRelative(0.39f, 0.39f, 0.39f, 1.02f, 0.0f, 1.41f)
                    lineToRelative(-4.59f, 4.59f)
                    curveToRelative(-0.39f, 0.39f, -1.02f, 0.39f, -1.41f, 0.0f)
                    lineTo(6.7f, 10.7f)
                    curveToRelative(-0.39f, -0.39f, -0.39f, -1.02f, 0.0f, -1.41f)
                    curveToRelative(0.39f, -0.38f, 1.03f, -0.39f, 1.42f, 0.0f)
                    close()
                }
            }.build()
            return _KeyboardArrowDown!!
        }

    private var _Lock: ImageVector? = null
    val Lock: ImageVector
        get() {
            if (_Lock != null) return _Lock!!
            _Lock = ImageVector.Builder(
                name = "Rounded.Lock",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(18.0f, 8.0f)
                    horizontalLineToRelative(-1.0f)
                    lineTo(17.0f, 6.0f)
                    curveToRelative(0.0f, -2.76f, -2.24f, -5.0f, -5.0f, -5.0f)
                    reflectiveCurveTo(7.0f, 3.24f, 7.0f, 6.0f)
                    verticalLineToRelative(2.0f)
                    lineTo(6.0f, 8.0f)
                    curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
                    verticalLineToRelative(10.0f)
                    curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                    horizontalLineToRelative(12.0f)
                    curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
                    lineTo(20.0f, 10.0f)
                    curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                    close()
                    moveTo(12.0f, 17.0f)
                    curveToRelative(-1.1f, 0.0f, -2.0f, -0.9f, -2.0f, -2.0f)
                    reflectiveCurveToRelative(0.9f, -2.0f, 2.0f, -2.0f)
                    reflectiveCurveToRelative(2.0f, 0.9f, 2.0f, 2.0f)
                    reflectiveCurveToRelative(-0.9f, 2.0f, -2.0f, 2.0f)
                    close()
                    moveTo(9.0f, 8.0f)
                    lineTo(9.0f, 6.0f)
                    curveToRelative(0.0f, -1.66f, 1.34f, -3.0f, 3.0f, -3.0f)
                    reflectiveCurveToRelative(3.0f, 1.34f, 3.0f, 3.0f)
                    verticalLineToRelative(2.0f)
                    lineTo(9.0f, 8.0f)
                    close()
                }
            }.build()
            return _Lock!!
        }

    private var _LockOpen: ImageVector? = null
    val LockOpen: ImageVector
        get() {
            if (_LockOpen != null) return _LockOpen!!
            _LockOpen = ImageVector.Builder(
                name = "Rounded.LockOpen",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(12.0f, 13.0f)
                    curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
                    reflectiveCurveToRelative(0.9f, 2.0f, 2.0f, 2.0f)
                    reflectiveCurveToRelative(2.0f, -0.9f, 2.0f, -2.0f)
                    reflectiveCurveToRelative(-0.9f, -2.0f, -2.0f, -2.0f)
                    close()
                    moveTo(18.0f, 8.0f)
                    horizontalLineToRelative(-1.0f)
                    lineTo(17.0f, 6.0f)
                    curveToRelative(0.0f, -2.76f, -2.24f, -5.0f, -5.0f, -5.0f)
                    curveToRelative(-2.28f, 0.0f, -4.27f, 1.54f, -4.84f, 3.75f)
                    curveToRelative(-0.14f, 0.54f, 0.18f, 1.08f, 0.72f, 1.22f)
                    curveToRelative(0.53f, 0.14f, 1.08f, -0.18f, 1.22f, -0.72f)
                    curveTo(9.44f, 3.93f, 10.63f, 3.0f, 12.0f, 3.0f)
                    curveToRelative(1.65f, 0.0f, 3.0f, 1.35f, 3.0f, 3.0f)
                    verticalLineToRelative(2.0f)
                    lineTo(6.0f, 8.0f)
                    curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
                    verticalLineToRelative(10.0f)
                    curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                    horizontalLineToRelative(12.0f)
                    curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
                    lineTo(20.0f, 10.0f)
                    curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                    close()
                    moveTo(18.0f, 19.0f)
                    curveToRelative(0.0f, 0.55f, -0.45f, 1.0f, -1.0f, 1.0f)
                    lineTo(7.0f, 20.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
                    verticalLineToRelative(-8.0f)
                    curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
                    horizontalLineToRelative(10.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
                    verticalLineToRelative(8.0f)
                    close()
                }
            }.build()
            return _LockOpen!!
        }

    private var _Memory: ImageVector? = null
    val Memory: ImageVector
        get() {
            if (_Memory != null) return _Memory!!
            _Memory = ImageVector.Builder(
                name = "Rounded.Memory",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(14.0f, 9.0f)
                    horizontalLineToRelative(-4.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                    verticalLineToRelative(4.0f)
                    curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                    horizontalLineToRelative(4.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                    verticalLineToRelative(-4.0f)
                    curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                    close()
                    moveTo(13.0f, 13.0f)
                    horizontalLineToRelative(-2.0f)
                    verticalLineToRelative(-2.0f)
                    horizontalLineToRelative(2.0f)
                    verticalLineToRelative(2.0f)
                    close()
                    moveTo(21.0f, 10.0f)
                    curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                    horizontalLineToRelative(-1.0f)
                    lineTo(19.0f, 7.0f)
                    curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                    horizontalLineToRelative(-2.0f)
                    lineTo(15.0f, 4.0f)
                    curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                    reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1.0f)
                    verticalLineToRelative(1.0f)
                    horizontalLineToRelative(-2.0f)
                    lineTo(11.0f, 4.0f)
                    curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                    reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1.0f)
                    verticalLineToRelative(1.0f)
                    lineTo(7.0f, 5.0f)
                    curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
                    verticalLineToRelative(2.0f)
                    lineTo(4.0f, 9.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                    reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
                    horizontalLineToRelative(1.0f)
                    verticalLineToRelative(2.0f)
                    lineTo(4.0f, 13.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                    reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
                    horizontalLineToRelative(1.0f)
                    verticalLineToRelative(2.0f)
                    curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                    horizontalLineToRelative(2.0f)
                    verticalLineToRelative(1.0f)
                    curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                    reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
                    verticalLineToRelative(-1.0f)
                    horizontalLineToRelative(2.0f)
                    verticalLineToRelative(1.0f)
                    curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                    reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
                    verticalLineToRelative(-1.0f)
                    horizontalLineToRelative(2.0f)
                    curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
                    verticalLineToRelative(-2.0f)
                    horizontalLineToRelative(1.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                    reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
                    horizontalLineToRelative(-1.0f)
                    verticalLineToRelative(-2.0f)
                    horizontalLineToRelative(1.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                    close()
                    moveTo(16.0f, 17.0f)
                    lineTo(8.0f, 17.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
                    lineTo(7.0f, 8.0f)
                    curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
                    horizontalLineToRelative(8.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
                    verticalLineToRelative(8.0f)
                    curveToRelative(0.0f, 0.55f, -0.45f, 1.0f, -1.0f, 1.0f)
                    close()
                }
            }.build()
            return _Memory!!
        }

    private var _PieChart: ImageVector? = null
    val PieChart: ImageVector
        get() {
            if (_PieChart != null) return _PieChart!!
            _PieChart = ImageVector.Builder(
                name = "Rounded.PieChart",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(11.0f, 3.18f)
                    verticalLineToRelative(17.64f)
                    curveToRelative(0.0f, 0.64f, -0.59f, 1.12f, -1.21f, 0.98f)
                    curveTo(5.32f, 20.8f, 2.0f, 16.79f, 2.0f, 12.0f)
                    reflectiveCurveToRelative(3.32f, -8.8f, 7.79f, -9.8f)
                    curveToRelative(0.62f, -0.14f, 1.21f, 0.34f, 1.21f, 0.98f)
                    close()
                    moveTo(13.03f, 3.18f)
                    verticalLineToRelative(6.81f)
                    curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                    horizontalLineToRelative(6.79f)
                    curveToRelative(0.64f, 0.0f, 1.12f, -0.59f, 0.98f, -1.22f)
                    curveToRelative(-0.85f, -3.76f, -3.8f, -6.72f, -7.55f, -7.57f)
                    curveToRelative(-0.63f, -0.14f, -1.22f, 0.34f, -1.22f, 0.98f)
                    close()
                    moveTo(13.03f, 14.01f)
                    verticalLineToRelative(6.81f)
                    curveToRelative(0.0f, 0.64f, 0.59f, 1.12f, 1.22f, 0.98f)
                    curveToRelative(3.76f, -0.85f, 6.71f, -3.82f, 7.56f, -7.58f)
                    curveToRelative(0.14f, -0.62f, -0.35f, -1.22f, -0.98f, -1.22f)
                    horizontalLineToRelative(-6.79f)
                    curveToRelative(-0.56f, 0.01f, -1.01f, 0.46f, -1.01f, 1.01f)
                    close()
                }
            }.build()
            return _PieChart!!
        }

    private var _Refresh: ImageVector? = null
    val Refresh: ImageVector
        get() {
            if (_Refresh != null) return _Refresh!!
            _Refresh = ImageVector.Builder(
                name = "Rounded.Refresh",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(17.65f, 6.35f)
                    curveToRelative(-1.63f, -1.63f, -3.94f, -2.57f, -6.48f, -2.31f)
                    curveToRelative(-3.67f, 0.37f, -6.69f, 3.35f, -7.1f, 7.02f)
                    curveTo(3.52f, 15.91f, 7.27f, 20.0f, 12.0f, 20.0f)
                    curveToRelative(3.19f, 0.0f, 5.93f, -1.87f, 7.21f, -4.56f)
                    curveToRelative(0.32f, -0.67f, -0.16f, -1.44f, -0.9f, -1.44f)
                    curveToRelative(-0.37f, 0.0f, -0.72f, 0.2f, -0.88f, 0.53f)
                    curveToRelative(-1.13f, 2.43f, -3.84f, 3.97f, -6.8f, 3.31f)
                    curveToRelative(-2.22f, -0.49f, -4.01f, -2.3f, -4.48f, -4.52f)
                    curveTo(5.31f, 9.44f, 8.26f, 6.0f, 12.0f, 6.0f)
                    curveToRelative(1.66f, 0.0f, 3.14f, 0.69f, 4.22f, 1.78f)
                    lineToRelative(-1.51f, 1.51f)
                    curveToRelative(-0.63f, 0.63f, -0.19f, 1.71f, 0.7f, 1.71f)
                    horizontalLineTo(19.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                    verticalLineTo(6.41f)
                    curveToRelative(0.0f, -0.89f, -1.08f, -1.34f, -1.71f, -0.71f)
                    lineToRelative(-0.64f, 0.65f)
                    close()
                }
            }.build()
            return _Refresh!!
        }

    private var _Restore: ImageVector? = null
    val Restore: ImageVector
        get() {
            if (_Restore != null) return _Restore!!
            _Restore = ImageVector.Builder(
                name = "Rounded.Restore",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(13.25f, 3.0f)
                    curveToRelative(-5.09f, -0.14f, -9.26f, 3.94f, -9.26f, 9.0f)
                    lineTo(2.2f, 12.0f)
                    curveToRelative(-0.45f, 0.0f, -0.67f, 0.54f, -0.35f, 0.85f)
                    lineToRelative(2.79f, 2.8f)
                    curveToRelative(0.2f, 0.2f, 0.51f, 0.2f, 0.71f, 0.0f)
                    lineToRelative(2.79f, -2.8f)
                    curveToRelative(0.32f, -0.31f, 0.09f, -0.85f, -0.35f, -0.85f)
                    horizontalLineToRelative(-1.8f)
                    curveToRelative(0.0f, -3.9f, 3.18f, -7.05f, 7.1f, -7.0f)
                    curveToRelative(3.72f, 0.05f, 6.85f, 3.18f, 6.9f, 6.9f)
                    curveToRelative(0.05f, 3.91f, -3.1f, 7.1f, -7.0f, 7.1f)
                    curveToRelative(-1.61f, 0.0f, -3.1f, -0.55f, -4.28f, -1.48f)
                    curveToRelative(-0.4f, -0.31f, -0.96f, -0.28f, -1.32f, 0.08f)
                    curveToRelative(-0.42f, 0.43f, -0.39f, 1.13f, 0.08f, 1.5f)
                    curveToRelative(1.52f, 1.19f, 3.44f, 1.9f, 5.52f, 1.9f)
                    curveToRelative(5.05f, 0.0f, 9.14f, -4.17f, 9.0f, -9.26f)
                    curveToRelative(-0.13f, -4.69f, -4.05f, -8.61f, -8.74f, -8.74f)
                    close()
                    moveTo(12.74f, 8.0f)
                    curveToRelative(-0.41f, 0.0f, -0.75f, 0.34f, -0.75f, 0.75f)
                    verticalLineToRelative(3.68f)
                    curveToRelative(0.0f, 0.35f, 0.19f, 0.68f, 0.49f, 0.86f)
                    lineToRelative(3.12f, 1.85f)
                    curveToRelative(0.36f, 0.21f, 0.82f, 0.09f, 1.03f, -0.26f)
                    curveToRelative(0.21f, -0.36f, 0.09f, -0.82f, -0.26f, -1.03f)
                    lineToRelative(-2.88f, -1.71f)
                    verticalLineToRelative(-3.4f)
                    curveToRelative(0.0f, -0.4f, -0.33f, -0.74f, -0.75f, -0.74f)
                    close()
                }
            }.build()
            return _Restore!!
        }

    private var _Schedule: ImageVector? = null
    val Schedule: ImageVector
        get() {
            if (_Schedule != null) return _Schedule!!
            _Schedule = ImageVector.Builder(
                name = "Rounded.Schedule",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(11.99f, 2.0f)
                    curveTo(6.47f, 2.0f, 2.0f, 6.48f, 2.0f, 12.0f)
                    reflectiveCurveToRelative(4.47f, 10.0f, 9.99f, 10.0f)
                    curveTo(17.52f, 22.0f, 22.0f, 17.52f, 22.0f, 12.0f)
                    reflectiveCurveTo(17.52f, 2.0f, 11.99f, 2.0f)
                    close()
                    moveTo(12.0f, 20.0f)
                    curveToRelative(-4.42f, 0.0f, -8.0f, -3.58f, -8.0f, -8.0f)
                    reflectiveCurveToRelative(3.58f, -8.0f, 8.0f, -8.0f)
                    reflectiveCurveToRelative(8.0f, 3.58f, 8.0f, 8.0f)
                    reflectiveCurveToRelative(-3.58f, 8.0f, -8.0f, 8.0f)
                    close()
                    moveTo(11.78f, 7.0f)
                    horizontalLineToRelative(-0.06f)
                    curveToRelative(-0.4f, 0.0f, -0.72f, 0.32f, -0.72f, 0.72f)
                    verticalLineToRelative(4.72f)
                    curveToRelative(0.0f, 0.35f, 0.18f, 0.68f, 0.49f, 0.86f)
                    lineToRelative(4.15f, 2.49f)
                    curveToRelative(0.34f, 0.2f, 0.78f, 0.1f, 0.98f, -0.24f)
                    curveToRelative(0.21f, -0.34f, 0.1f, -0.79f, -0.25f, -0.99f)
                    lineToRelative(-3.87f, -2.3f)
                    lineTo(12.5f, 7.72f)
                    curveToRelative(0.0f, -0.4f, -0.32f, -0.72f, -0.72f, -0.72f)
                    close()
                }
            }.build()
            return _Schedule!!
        }

    private var _Settings: ImageVector? = null
    val Settings: ImageVector
        get() {
            if (_Settings != null) return _Settings!!
            _Settings = ImageVector.Builder(
                name = "Rounded.Settings",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(19.5f, 12.0f)
                    curveToRelative(0.0f, -0.23f, -0.01f, -0.45f, -0.03f, -0.68f)
                    lineToRelative(1.86f, -1.41f)
                    curveToRelative(0.4f, -0.3f, 0.51f, -0.86f, 0.26f, -1.3f)
                    lineToRelative(-1.87f, -3.23f)
                    curveToRelative(-0.25f, -0.44f, -0.79f, -0.62f, -1.25f, -0.42f)
                    lineToRelative(-2.15f, 0.91f)
                    curveToRelative(-0.37f, -0.26f, -0.76f, -0.49f, -1.17f, -0.68f)
                    lineToRelative(-0.29f, -2.31f)
                    curveTo(14.8f, 2.38f, 14.37f, 2.0f, 13.87f, 2.0f)
                    horizontalLineToRelative(-3.73f)
                    curveTo(9.63f, 2.0f, 9.2f, 2.38f, 9.14f, 2.88f)
                    lineTo(8.85f, 5.19f)
                    curveToRelative(-0.41f, 0.19f, -0.8f, 0.42f, -1.17f, 0.68f)
                    lineTo(5.53f, 4.96f)
                    curveToRelative(-0.46f, -0.2f, -1.0f, -0.02f, -1.25f, 0.42f)
                    lineTo(2.41f, 8.62f)
                    curveToRelative(-0.25f, 0.44f, -0.14f, 0.99f, 0.26f, 1.3f)
                    lineToRelative(1.86f, 1.41f)
                    curveTo(4.51f, 11.55f, 4.5f, 11.77f, 4.5f, 12.0f)
                    reflectiveCurveToRelative(0.01f, 0.45f, 0.03f, 0.68f)
                    lineToRelative(-1.86f, 1.41f)
                    curveToRelative(-0.4f, 0.3f, -0.51f, 0.86f, -0.26f, 1.3f)
                    lineToRelative(1.87f, 3.23f)
                    curveToRelative(0.25f, 0.44f, 0.79f, 0.62f, 1.25f, 0.42f)
                    lineToRelative(2.15f, -0.91f)
                    curveToRelative(0.37f, 0.26f, 0.76f, 0.49f, 1.17f, 0.68f)
                    lineToRelative(0.29f, 2.31f)
                    curveTo(9.2f, 21.62f, 9.63f, 22.0f, 10.13f, 22.0f)
                    horizontalLineToRelative(3.73f)
                    curveToRelative(0.5f, 0.0f, 0.93f, -0.38f, 0.99f, -0.88f)
                    lineToRelative(0.29f, -2.31f)
                    curveToRelative(0.41f, -0.19f, 0.8f, -0.42f, 1.17f, -0.68f)
                    lineToRelative(2.15f, 0.91f)
                    curveToRelative(0.46f, 0.2f, 1.0f, 0.02f, 1.25f, -0.42f)
                    lineToRelative(1.87f, -3.23f)
                    curveToRelative(0.25f, -0.44f, 0.14f, -0.99f, -0.26f, -1.3f)
                    lineToRelative(-1.86f, -1.41f)
                    curveTo(19.49f, 12.45f, 19.5f, 12.23f, 19.5f, 12.0f)
                    close()
                    moveTo(12.04f, 15.5f)
                    curveToRelative(-1.93f, 0.0f, -3.5f, -1.57f, -3.5f, -3.5f)
                    reflectiveCurveToRelative(1.57f, -3.5f, 3.5f, -3.5f)
                    reflectiveCurveToRelative(3.5f, 1.57f, 3.5f, 3.5f)
                    reflectiveCurveTo(13.97f, 15.5f, 12.04f, 15.5f)
                    close()
                }
            }.build()
            return _Settings!!
        }

    private var _Shield: ImageVector? = null
    val Shield: ImageVector
        get() {
            if (_Shield != null) return _Shield!!
            _Shield = ImageVector.Builder(
                name = "Rounded.Shield",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(11.3f, 2.26f)
                    lineToRelative(-6.0f, 2.25f)
                    curveTo(4.52f, 4.81f, 4.0f, 5.55f, 4.0f, 6.39f)
                    verticalLineToRelative(4.7f)
                    curveToRelative(0.0f, 4.83f, 3.13f, 9.37f, 7.43f, 10.75f)
                    curveToRelative(0.37f, 0.12f, 0.77f, 0.12f, 1.14f, 0.0f)
                    curveToRelative(4.3f, -1.38f, 7.43f, -5.91f, 7.43f, -10.75f)
                    verticalLineToRelative(-4.7f)
                    curveToRelative(0.0f, -0.83f, -0.52f, -1.58f, -1.3f, -1.87f)
                    lineToRelative(-6.0f, -2.25f)
                    curveTo(12.25f, 2.09f, 11.75f, 2.09f, 11.3f, 2.26f)
                    close()
                }
            }.build()
            return _Shield!!
        }

    private var _Thermostat: ImageVector? = null
    val Thermostat: ImageVector
        get() {
            if (_Thermostat != null) return _Thermostat!!
            _Thermostat = ImageVector.Builder(
                name = "Rounded.Thermostat",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(15.0f, 13.0f)
                    lineTo(15.0f, 5.0f)
                    curveToRelative(0.0f, -1.66f, -1.34f, -3.0f, -3.0f, -3.0f)
                    reflectiveCurveTo(9.0f, 3.34f, 9.0f, 5.0f)
                    verticalLineToRelative(8.0f)
                    curveToRelative(-1.21f, 0.91f, -2.0f, 2.37f, -2.0f, 4.0f)
                    curveToRelative(0.0f, 2.76f, 2.24f, 5.0f, 5.0f, 5.0f)
                    reflectiveCurveToRelative(5.0f, -2.24f, 5.0f, -5.0f)
                    curveToRelative(0.0f, -1.63f, -0.79f, -3.09f, -2.0f, -4.0f)
                    close()
                    moveTo(13.0f, 11.0f)
                    horizontalLineToRelative(-2.0f)
                    lineTo(11.0f, 5.0f)
                    curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
                    reflectiveCurveToRelative(1.0f, 0.45f, 1.0f, 1.0f)
                    horizontalLineToRelative(-0.5f)
                    curveToRelative(-0.28f, 0.0f, -0.5f, 0.22f, -0.5f, 0.5f)
                    reflectiveCurveToRelative(0.22f, 0.5f, 0.5f, 0.5f)
                    horizontalLineToRelative(0.5f)
                    verticalLineToRelative(2.0f)
                    horizontalLineToRelative(-0.5f)
                    curveToRelative(-0.28f, 0.0f, -0.5f, 0.22f, -0.5f, 0.5f)
                    reflectiveCurveToRelative(0.22f, 0.5f, 0.5f, 0.5f)
                    horizontalLineToRelative(0.5f)
                    verticalLineToRelative(2.0f)
                    close()
                }
            }.build()
            return _Thermostat!!
        }

    private var _WarningAmber: ImageVector? = null
    val WarningAmber: ImageVector
        get() {
            if (_WarningAmber != null) return _WarningAmber!!
            _WarningAmber = ImageVector.Builder(
                name = "Rounded.WarningAmber",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(12.0f, 5.99f)
                    lineTo(19.53f, 19.0f)
                    lineTo(4.47f, 19.0f)
                    lineTo(12.0f, 5.99f)
                    moveTo(2.74f, 18.0f)
                    curveToRelative(-0.77f, 1.33f, 0.19f, 3.0f, 1.73f, 3.0f)
                    horizontalLineToRelative(15.06f)
                    curveToRelative(1.54f, 0.0f, 2.5f, -1.67f, 1.73f, -3.0f)
                    lineTo(13.73f, 4.99f)
                    curveToRelative(-0.77f, -1.33f, -2.69f, -1.33f, -3.46f, 0.0f)
                    lineTo(2.74f, 18.0f)
                    close()
                    moveTo(11.0f, 11.0f)
                    verticalLineToRelative(2.0f)
                    curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                    reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
                    verticalLineToRelative(-2.0f)
                    curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                    reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1.0f)
                    close()
                    moveTo(11.0f, 16.0f)
                    horizontalLineToRelative(2.0f)
                    verticalLineToRelative(2.0f)
                    horizontalLineToRelative(-2.0f)
                    close()
                }
            }.build()
            return _WarningAmber!!
        }

    private var _Wifi: ImageVector? = null
    val Wifi: ImageVector
        get() {
            if (_Wifi != null) return _Wifi!!
            _Wifi = ImageVector.Builder(
                name = "Rounded.Wifi",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(2.06f, 10.06f)
                    curveToRelative(0.51f, 0.51f, 1.32f, 0.56f, 1.87f, 0.1f)
                    curveToRelative(4.67f, -3.84f, 11.45f, -3.84f, 16.13f, -0.01f)
                    curveToRelative(0.56f, 0.46f, 1.38f, 0.42f, 1.89f, -0.09f)
                    curveToRelative(0.59f, -0.59f, 0.55f, -1.57f, -0.1f, -2.1f)
                    curveToRelative(-5.71f, -4.67f, -13.97f, -4.67f, -19.69f, 0.0f)
                    curveToRelative(-0.65f, 0.52f, -0.7f, 1.5f, -0.1f, 2.1f)
                    close()
                    moveTo(9.82f, 17.82f)
                    lineToRelative(1.47f, 1.47f)
                    curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0.0f)
                    lineToRelative(1.47f, -1.47f)
                    curveToRelative(0.47f, -0.47f, 0.37f, -1.28f, -0.23f, -1.59f)
                    curveToRelative(-1.22f, -0.63f, -2.68f, -0.63f, -3.91f, 0.0f)
                    curveToRelative(-0.57f, 0.31f, -0.68f, 1.12f, -0.21f, 1.59f)
                    close()
                    moveTo(6.09f, 14.09f)
                    curveToRelative(0.49f, 0.49f, 1.26f, 0.54f, 1.83f, 0.13f)
                    curveToRelative(2.44f, -1.73f, 5.72f, -1.73f, 8.16f, 0.0f)
                    curveToRelative(0.57f, 0.4f, 1.34f, 0.36f, 1.83f, -0.13f)
                    lineToRelative(0.01f, -0.01f)
                    curveToRelative(0.6f, -0.6f, 0.56f, -1.62f, -0.13f, -2.11f)
                    curveToRelative(-3.44f, -2.49f, -8.13f, -2.49f, -11.58f, 0.0f)
                    curveToRelative(-0.69f, 0.5f, -0.73f, 1.51f, -0.12f, 2.12f)
                    close()
                }
            }.build()
            return _Wifi!!
        }

    private var _Add: ImageVector? = null
    val Add: ImageVector
        get() {
            if (_Add != null) return _Add!!
            _Add = ImageVector.Builder(
                name = "Rounded.Add",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(18.0f, 13.0f)
                    horizontalLineToRelative(-5.0f)
                    verticalLineToRelative(5.0f)
                    curveToRelative(0.0f, 0.55f, -0.45f, 1.0f, -1.0f, 1.0f)
                    reflectiveCurveToRelative(-1.0f, -0.45f, -1.0f, -1.0f)
                    verticalLineToRelative(-5.0f)
                    horizontalLineTo(6.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
                    reflectiveCurveToRelative(0.45f, -1.0f, 1.0f, -1.0f)
                    horizontalLineToRelative(5.0f)
                    verticalLineTo(6.0f)
                    curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
                    reflectiveCurveToRelative(1.0f, 0.45f, 1.0f, 1.0f)
                    verticalLineToRelative(5.0f)
                    horizontalLineToRelative(5.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
                    reflectiveCurveToRelative(-0.45f, 1.0f, -1.0f, 1.0f)
                    close()
                }
            }.build()
            return _Add!!
        }

    private var _Code: ImageVector? = null
    val Code: ImageVector
        get() {
            if (_Code != null) return _Code!!
            _Code = ImageVector.Builder(
                name = "Rounded.Code",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(8.7f, 15.9f)
                    lineTo(4.8f, 12.0f)
                    lineToRelative(3.9f, -3.9f)
                    curveToRelative(0.39f, -0.39f, 0.39f, -1.01f, 0.0f, -1.4f)
                    curveToRelative(-0.39f, -0.39f, -1.01f, -0.39f, -1.4f, 0.0f)
                    lineToRelative(-4.59f, 4.59f)
                    curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0.0f, 1.41f)
                    lineToRelative(4.59f, 4.6f)
                    curveToRelative(0.39f, 0.39f, 1.01f, 0.39f, 1.4f, 0.0f)
                    curveToRelative(0.39f, -0.39f, 0.39f, -1.01f, 0.0f, -1.4f)
                    close()
                    moveTo(15.3f, 15.9f)
                    lineToRelative(3.9f, -3.9f)
                    lineToRelative(-3.9f, -3.9f)
                    curveToRelative(-0.39f, -0.39f, -0.39f, -1.01f, 0.0f, -1.4f)
                    curveToRelative(0.39f, -0.39f, 1.01f, -0.39f, 1.4f, 0.0f)
                    lineToRelative(4.59f, 4.59f)
                    curveToRelative(0.39f, 0.39f, 0.39f, 1.02f, 0.0f, 1.41f)
                    lineToRelative(-4.59f, 4.6f)
                    curveToRelative(-0.39f, 0.39f, -1.01f, 0.39f, -1.4f, 0.0f)
                    curveToRelative(-0.39f, -0.39f, -0.39f, -1.01f, 0.0f, -1.4f)
                    close()
                }
            }.build()
            return _Code!!
        }

    private var _Info: ImageVector? = null
    val Info: ImageVector
        get() {
            if (_Info != null) return _Info!!
            _Info = ImageVector.Builder(
                name = "Rounded.Info",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(12.0f, 2.0f)
                    curveTo(6.48f, 2.0f, 2.0f, 6.48f, 2.0f, 12.0f)
                    reflectiveCurveToRelative(4.48f, 10.0f, 10.0f, 10.0f)
                    reflectiveCurveToRelative(10.0f, -4.48f, 10.0f, -10.0f)
                    reflectiveCurveTo(17.52f, 2.0f, 12.0f, 2.0f)
                    close()
                    moveTo(12.0f, 17.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
                    verticalLineToRelative(-4.0f)
                    curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
                    reflectiveCurveToRelative(1.0f, 0.45f, 1.0f, 1.0f)
                    verticalLineToRelative(4.0f)
                    curveToRelative(0.0f, 0.55f, -0.45f, 1.0f, -1.0f, 1.0f)
                    close()
                    moveTo(13.0f, 9.0f)
                    horizontalLineToRelative(-2.0f)
                    lineTo(11.0f, 7.0f)
                    horizontalLineToRelative(2.0f)
                    verticalLineToRelative(2.0f)
                    close()
                }
            }.build()
            return _Info!!
        }

    private var _Link: ImageVector? = null
    val Link: ImageVector
        get() {
            if (_Link != null) return _Link!!
            _Link = ImageVector.Builder(
                name = "Rounded.Link",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(17.0f, 7.0f)
                    horizontalLineToRelative(-3.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                    reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
                    horizontalLineToRelative(3.0f)
                    curveToRelative(1.65f, 0.0f, 3.0f, 1.35f, 3.0f, 3.0f)
                    reflectiveCurveToRelative(-1.35f, 3.0f, -3.0f, 3.0f)
                    horizontalLineToRelative(-3.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                    curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                    horizontalLineToRelative(3.0f)
                    curveToRelative(2.76f, 0.0f, 5.0f, -2.24f, 5.0f, -5.0f)
                    reflectiveCurveTo(19.76f, 7.0f, 17.0f, 7.0f)
                    close()
                    moveTo(8.0f, 12.0f)
                    curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                    horizontalLineToRelative(6.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                    reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
                    horizontalLineTo(9.0f)
                    curveTo(8.45f, 11.0f, 8.0f, 11.45f, 8.0f, 12.0f)
                    close()
                    moveTo(10.0f, 15.0f)
                    horizontalLineTo(7.0f)
                    curveToRelative(-1.65f, 0.0f, -3.0f, -1.35f, -3.0f, -3.0f)
                    reflectiveCurveToRelative(1.35f, -3.0f, 3.0f, -3.0f)
                    horizontalLineToRelative(3.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                    reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
                    horizontalLineTo(7.0f)
                    curveToRelative(-2.76f, 0.0f, -5.0f, 2.24f, -5.0f, 5.0f)
                    reflectiveCurveToRelative(2.24f, 5.0f, 5.0f, 5.0f)
                    horizontalLineToRelative(3.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                    curveTo(11.0f, 15.45f, 10.55f, 15.0f, 10.0f, 15.0f)
                    close()
                }
            }.build()
            return _Link!!
        }

    private var _LinkOff: ImageVector? = null
    val LinkOff: ImageVector
        get() {
            if (_LinkOff != null) return _LinkOff!!
            _LinkOff = ImageVector.Builder(
                name = "Rounded.LinkOff",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(14.0f, 9.0f)
                    horizontalLineToRelative(2.87f)
                    curveToRelative(1.46f, 0.0f, 2.8f, 0.98f, 3.08f, 2.42f)
                    curveToRelative(0.31f, 1.64f, -0.74f, 3.11f, -2.22f, 3.48f)
                    lineToRelative(1.53f, 1.53f)
                    curveToRelative(1.77f, -0.91f, 2.95f, -2.82f, 2.7f, -5.01f)
                    curveTo(21.68f, 8.86f, 19.37f, 7.0f, 16.79f, 7.0f)
                    horizontalLineTo(14.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                    curveTo(13.0f, 8.55f, 13.45f, 9.0f, 14.0f, 9.0f)
                    close()
                    moveTo(3.51f, 3.51f)
                    curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0.0f)
                    curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0.0f, 1.41f)
                    lineToRelative(2.64f, 2.64f)
                    curveToRelative(-1.77f, 0.91f, -2.95f, 2.82f, -2.7f, 5.01f)
                    curveTo(2.32f, 15.14f, 4.63f, 17.0f, 7.21f, 17.0f)
                    horizontalLineTo(10.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                    curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                    horizontalLineTo(7.13f)
                    curveToRelative(-1.46f, 0.0f, -2.8f, -0.98f, -3.08f, -2.42f)
                    curveTo(3.74f, 10.94f, 4.8f, 9.47f, 6.27f, 9.1f)
                    lineToRelative(2.12f, 2.12f)
                    curveTo(8.16f, 11.41f, 8.0f, 11.68f, 8.0f, 12.0f)
                    curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                    horizontalLineToRelative(1.17f)
                    lineToRelative(8.9f, 8.9f)
                    curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0.0f)
                    curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0.0f, -1.41f)
                    lineTo(3.51f, 3.51f)
                    close()
                    moveTo(14.0f, 11.0f)
                    lineToRelative(1.71f, 1.71f)
                    curveTo(15.89f, 12.53f, 16.0f, 12.28f, 16.0f, 12.0f)
                    curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                    horizontalLineTo(14.0f)
                    close()
                }
            }.build()
            return _LinkOff!!
        }

    private var _NotificationsActive: ImageVector? = null
    val NotificationsActive: ImageVector
        get() {
            if (_NotificationsActive != null) return _NotificationsActive!!
            _NotificationsActive = ImageVector.Builder(
                name = "Rounded.NotificationsActive",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(18.0f, 16.0f)
                    verticalLineToRelative(-5.0f)
                    curveToRelative(0.0f, -3.07f, -1.64f, -5.64f, -4.5f, -6.32f)
                    lineTo(13.5f, 4.0f)
                    curveToRelative(0.0f, -0.83f, -0.68f, -1.5f, -1.51f, -1.5f)
                    reflectiveCurveTo(10.5f, 3.17f, 10.5f, 4.0f)
                    verticalLineToRelative(0.68f)
                    curveTo(7.63f, 5.36f, 6.0f, 7.92f, 6.0f, 11.0f)
                    verticalLineToRelative(5.0f)
                    lineToRelative(-1.3f, 1.29f)
                    curveToRelative(-0.63f, 0.63f, -0.19f, 1.71f, 0.7f, 1.71f)
                    horizontalLineToRelative(13.17f)
                    curveToRelative(0.89f, 0.0f, 1.34f, -1.08f, 0.71f, -1.71f)
                    lineTo(18.0f, 16.0f)
                    close()
                    moveTo(11.99f, 22.0f)
                    curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
                    horizontalLineToRelative(-4.0f)
                    curveToRelative(0.0f, 1.1f, 0.89f, 2.0f, 2.0f, 2.0f)
                    close()
                    moveTo(6.77f, 4.73f)
                    curveToRelative(0.42f, -0.38f, 0.43f, -1.03f, 0.03f, -1.43f)
                    curveToRelative(-0.38f, -0.38f, -1.0f, -0.39f, -1.39f, -0.02f)
                    curveTo(3.7f, 4.84f, 2.52f, 6.96f, 2.14f, 9.34f)
                    curveToRelative(-0.09f, 0.61f, 0.38f, 1.16f, 1.0f, 1.16f)
                    curveToRelative(0.48f, 0.0f, 0.9f, -0.35f, 0.98f, -0.83f)
                    curveToRelative(0.3f, -1.94f, 1.26f, -3.67f, 2.65f, -4.94f)
                    close()
                    moveTo(18.6f, 3.28f)
                    curveToRelative(-0.4f, -0.37f, -1.02f, -0.36f, -1.4f, 0.02f)
                    curveToRelative(-0.4f, 0.4f, -0.38f, 1.04f, 0.03f, 1.42f)
                    curveToRelative(1.38f, 1.27f, 2.35f, 3.0f, 2.65f, 4.94f)
                    curveToRelative(0.07f, 0.48f, 0.49f, 0.83f, 0.98f, 0.83f)
                    curveToRelative(0.61f, 0.0f, 1.09f, -0.55f, 0.99f, -1.16f)
                    curveToRelative(-0.38f, -2.37f, -1.55f, -4.48f, -3.25f, -6.05f)
                    close()
                }
            }.build()
            return _NotificationsActive!!
        }

    private var _Speed: ImageVector? = null
    val Speed: ImageVector
        get() {
            if (_Speed != null) return _Speed!!
            _Speed = ImageVector.Builder(
                name = "Rounded.Speed",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(19.46f, 10.0f)
                    arcToRelative(1.0f, 1.0f, 0.0f, false, false, -0.07f, 1.0f)
                    arcToRelative(7.55f, 7.55f, 0.0f, false, true, 0.52f, 1.81f)
                    arcToRelative(8.0f, 8.0f, 0.0f, false, true, -0.69f, 4.73f)
                    arcToRelative(1.0f, 1.0f, 0.0f, false, true, -0.89f, 0.53f)
                    horizontalLineTo(5.68f)
                    arcToRelative(1.0f, 1.0f, 0.0f, false, true, -0.89f, -0.54f)
                    arcTo(8.0f, 8.0f, 0.0f, false, true, 13.0f, 6.06f)
                    arcToRelative(7.69f, 7.69f, 0.0f, false, true, 2.11f, 0.56f)
                    arcToRelative(1.0f, 1.0f, 0.0f, false, false, 1.0f, -0.07f)
                    arcToRelative(1.0f, 1.0f, 0.0f, false, false, -0.17f, -1.76f)
                    arcTo(10.0f, 10.0f, 0.0f, false, false, 3.35f, 19.0f)
                    arcToRelative(2.0f, 2.0f, 0.0f, false, false, 1.72f, 1.0f)
                    horizontalLineToRelative(13.85f)
                    arcToRelative(2.0f, 2.0f, 0.0f, false, false, 1.74f, -1.0f)
                    arcToRelative(10.0f, 10.0f, 0.0f, false, false, 0.55f, -8.89f)
                    arcToRelative(1.0f, 1.0f, 0.0f, false, false, -1.75f, -0.11f)
                    close()
                }
                path(fill = SolidColor(Color.Black)) {
                    moveTo(10.59f, 12.59f)
                    arcToRelative(2.0f, 2.0f, 0.0f, false, false, 2.83f, 2.83f)
                    lineToRelative(5.66f, -8.49f)
                    close()
                }
            }.build()
            return _Speed!!
        }

    private var _StopCircle: ImageVector? = null
    val StopCircle: ImageVector
        get() {
            if (_StopCircle != null) return _StopCircle!!
            _StopCircle = ImageVector.Builder(
                name = "Rounded.StopCircle",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = false,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(12.0f, 2.0f)
                    curveTo(6.48f, 2.0f, 2.0f, 6.48f, 2.0f, 12.0f)
                    curveToRelative(0.0f, 5.52f, 4.48f, 10.0f, 10.0f, 10.0f)
                    reflectiveCurveToRelative(10.0f, -4.48f, 10.0f, -10.0f)
                    curveTo(22.0f, 6.48f, 17.52f, 2.0f, 12.0f, 2.0f)
                    close()
                    moveTo(15.0f, 16.0f)
                    horizontalLineTo(9.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
                    verticalLineTo(9.0f)
                    curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
                    horizontalLineToRelative(6.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
                    verticalLineToRelative(6.0f)
                    curveTo(16.0f, 15.55f, 15.55f, 16.0f, 15.0f, 16.0f)
                    close()
                }
            }.build()
            return _StopCircle!!
        }
}
