package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Subset of official Material Rounded/Outlined vectors used by SonicWave,
 * replacing the full 84 MB material-icons-extended dependency.
 */
object AppIcons {

    private fun vector(
        name: String,
        autoMirror: Boolean = false,
        block: ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = autoMirror
    ).apply(block).build()

    private fun ImageVector.Builder.fillPath(
        fillAlpha: Float = 1f,
        evenOdd: Boolean = false,
        block: PathBuilder.() -> Unit
    ) {
        path(
            fill = SolidColor(Color.Black),
            fillAlpha = fillAlpha,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = if (evenOdd) PathFillType.EvenOdd else PathFillType.NonZero,
            pathBuilder = block
        )
    }

    object Outlined {
        private var _addBox: ImageVector? = null
        val AddBox: ImageVector
            get() = _addBox ?: vector(
                name = "Outlined.AddBox",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(19f, 3f)
                    lineTo(5f, 3f)
                    curveToRelative(-1.11f, 0f, -2f, 0.9f, -2f, 2f)
                    verticalLineToRelative(14f)
                    curveToRelative(0f, 1.1f, 0.89f, 2f, 2f, 2f)
                    horizontalLineToRelative(14f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
                    lineTo(21f, 5f)
                    curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
                    close()
                    moveTo(19f, 19f)
                    lineTo(5f, 19f)
                    lineTo(5f, 5f)
                    horizontalLineToRelative(14f)
                    verticalLineToRelative(14f)
                    close()
                    moveTo(11f, 17f)
                    horizontalLineToRelative(2f)
                    verticalLineToRelative(-4f)
                    horizontalLineToRelative(4f)
                    verticalLineToRelative(-2f)
                    horizontalLineToRelative(-4f)
                    lineTo(13f, 7f)
                    horizontalLineToRelative(-2f)
                    verticalLineToRelative(4f)
                    lineTo(7f, 11f)
                    verticalLineToRelative(2f)
                    horizontalLineToRelative(4f)
                    close()
                }
            }.also { _addBox = it }
        private var _alarm: ImageVector? = null
        val Alarm: ImageVector
            get() = _alarm ?: vector(
                name = "Outlined.Alarm",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(12.5f, 8f)
                    lineTo(11f, 8f)
                    verticalLineToRelative(6f)
                    lineToRelative(4.75f, 2.85f)
                    lineToRelative(0.75f, -1.23f)
                    lineToRelative(-4f, -2.37f)
                    close()
                    moveTo(17.337f, 1.81f)
                    lineToRelative(4.607f, 3.845f)
                    lineToRelative(-1.28f, 1.535f)
                    lineToRelative(-4.61f, -3.843f)
                    close()
                    moveTo(6.663f, 1.81f)
                    lineToRelative(1.282f, 1.536f)
                    lineTo(3.337f, 7.19f)
                    lineToRelative(-1.28f, -1.536f)
                    close()
                    moveTo(12f, 4f)
                    curveToRelative(-4.97f, 0f, -9f, 4.03f, -9f, 9f)
                    reflectiveCurveToRelative(4.03f, 9f, 9f, 9f)
                    reflectiveCurveToRelative(9f, -4.03f, 9f, -9f)
                    reflectiveCurveToRelative(-4.03f, -9f, -9f, -9f)
                    close()
                    moveTo(12f, 20f)
                    curveToRelative(-3.86f, 0f, -7f, -3.14f, -7f, -7f)
                    reflectiveCurveToRelative(3.14f, -7f, 7f, -7f)
                    reflectiveCurveToRelative(7f, 3.14f, 7f, 7f)
                    reflectiveCurveToRelative(-3.14f, 7f, -7f, 7f)
                    close()
                }
            }.also { _alarm = it }
        private var _album: ImageVector? = null
        val Album: ImageVector
            get() = _album ?: vector(
                name = "Outlined.Album",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(12f, 2f)
                    curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                    reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
                    reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
                    reflectiveCurveTo(17.52f, 2f, 12f, 2f)
                    close()
                    moveTo(12f, 20f)
                    curveToRelative(-4.41f, 0f, -8f, -3.59f, -8f, -8f)
                    reflectiveCurveToRelative(3.59f, -8f, 8f, -8f)
                    reflectiveCurveToRelative(8f, 3.59f, 8f, 8f)
                    reflectiveCurveToRelative(-3.59f, 8f, -8f, 8f)
                    close()
                    moveTo(12f, 7.5f)
                    curveToRelative(-2.49f, 0f, -4.5f, 2.01f, -4.5f, 4.5f)
                    reflectiveCurveToRelative(2.01f, 4.5f, 4.5f, 4.5f)
                    reflectiveCurveToRelative(4.5f, -2.01f, 4.5f, -4.5f)
                    reflectiveCurveToRelative(-2.01f, -4.5f, -4.5f, -4.5f)
                    close()
                    moveTo(12f, 13f)
                    curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
                    reflectiveCurveToRelative(0.45f, -1f, 1f, -1f)
                    reflectiveCurveToRelative(1f, 0.45f, 1f, 1f)
                    reflectiveCurveToRelative(-0.45f, 1f, -1f, 1f)
                    close()
                }
            }.also { _album = it }
        private var _folder: ImageVector? = null
        val Folder: ImageVector
            get() = _folder ?: vector(
                name = "Outlined.Folder",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(9.17f, 6f)
                    lineToRelative(2f, 2f)
                    horizontalLineTo(20f)
                    verticalLineToRelative(10f)
                    horizontalLineTo(4f)
                    verticalLineTo(6f)
                    horizontalLineToRelative(5.17f)
                    moveTo(10f, 4f)
                    horizontalLineTo(4f)
                    curveToRelative(-1.1f, 0f, -1.99f, 0.9f, -1.99f, 2f)
                    lineTo(2f, 18f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    horizontalLineToRelative(16f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
                    verticalLineTo(8f)
                    curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
                    horizontalLineToRelative(-8f)
                    lineToRelative(-2f, -2f)
                    close()
                }
            }.also { _folder = it }
        private var _image: ImageVector? = null
        val Image: ImageVector
            get() = _image ?: vector(
                name = "Outlined.Image",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(19f, 5f)
                    verticalLineToRelative(14f)
                    lineTo(5f, 19f)
                    lineTo(5f, 5f)
                    horizontalLineToRelative(14f)
                    moveToRelative(0f, -2f)
                    lineTo(5f, 3f)
                    curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
                    verticalLineToRelative(14f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    horizontalLineToRelative(14f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
                    lineTo(21f, 5f)
                    curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
                    close()
                    moveTo(14.14f, 11.86f)
                    lineToRelative(-3f, 3.87f)
                    lineTo(9f, 13.14f)
                    lineTo(6f, 17f)
                    horizontalLineToRelative(12f)
                    lineToRelative(-3.86f, -5.14f)
                    close()
                }
            }.also { _image = it }
        private var _micNone: ImageVector? = null
        val MicNone: ImageVector
            get() = _micNone ?: vector(
                name = "Outlined.MicNone",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(12f, 14f)
                    curveToRelative(1.66f, 0f, 3f, -1.34f, 3f, -3f)
                    lineTo(15f, 5f)
                    curveToRelative(0f, -1.66f, -1.34f, -3f, -3f, -3f)
                    reflectiveCurveTo(9f, 3.34f, 9f, 5f)
                    verticalLineToRelative(6f)
                    curveToRelative(0f, 1.66f, 1.34f, 3f, 3f, 3f)
                    close()
                    moveTo(11f, 5f)
                    curveToRelative(0f, -0.55f, 0.45f, -1f, 1f, -1f)
                    reflectiveCurveToRelative(1f, 0.45f, 1f, 1f)
                    verticalLineToRelative(6f)
                    curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
                    reflectiveCurveToRelative(-1f, -0.45f, -1f, -1f)
                    lineTo(11f, 5f)
                    close()
                    moveTo(17f, 11f)
                    curveToRelative(0f, 2.76f, -2.24f, 5f, -5f, 5f)
                    reflectiveCurveToRelative(-5f, -2.24f, -5f, -5f)
                    lineTo(5f, 11f)
                    curveToRelative(0f, 3.53f, 2.61f, 6.43f, 6f, 6.92f)
                    lineTo(11f, 21f)
                    horizontalLineToRelative(2f)
                    verticalLineToRelative(-3.08f)
                    curveToRelative(3.39f, -0.49f, 6f, -3.39f, 6f, -6.92f)
                    horizontalLineToRelative(-2f)
                    close()
                }
            }.also { _micNone = it }
        private var _musicNote: ImageVector? = null
        val MusicNote: ImageVector
            get() = _musicNote ?: vector(
                name = "Outlined.MusicNote",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(12f, 3f)
                    lineToRelative(0.01f, 10.55f)
                    curveToRelative(-0.59f, -0.34f, -1.27f, -0.55f, -2f, -0.55f)
                    curveTo(7.79f, 13f, 6f, 14.79f, 6f, 17f)
                    reflectiveCurveToRelative(1.79f, 4f, 4.01f, 4f)
                    reflectiveCurveTo(14f, 19.21f, 14f, 17f)
                    lineTo(14f, 7f)
                    horizontalLineToRelative(4f)
                    lineTo(18f, 3f)
                    horizontalLineToRelative(-6f)
                    close()
                    moveTo(10.01f, 19f)
                    curveToRelative(-1.1f, 0f, -2f, -0.9f, -2f, -2f)
                    reflectiveCurveToRelative(0.9f, -2f, 2f, -2f)
                    reflectiveCurveToRelative(2f, 0.9f, 2f, 2f)
                    reflectiveCurveToRelative(-0.9f, 2f, -2f, 2f)
                    close()
                }
            }.also { _musicNote = it }
        private var _musicOff: ImageVector? = null
        val MusicOff: ImageVector
            get() = _musicOff ?: vector(
                name = "Outlined.MusicOff",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(14f, 7f)
                    horizontalLineToRelative(4f)
                    lineTo(18f, 3f)
                    horizontalLineToRelative(-6f)
                    verticalLineToRelative(4.61f)
                    lineToRelative(2f, 2f)
                    close()
                    moveTo(12f, 10.44f)
                    lineTo(4.41f, 2.86f)
                    lineTo(3f, 4.27f)
                    lineToRelative(9f, 9f)
                    verticalLineToRelative(0.28f)
                    curveToRelative(-0.94f, -0.54f, -2.1f, -0.75f, -3.33f, -0.32f)
                    curveToRelative(-1.34f, 0.48f, -2.37f, 1.67f, -2.61f, 3.07f)
                    curveToRelative(-0.46f, 2.74f, 1.86f, 5.08f, 4.59f, 4.65f)
                    curveToRelative(1.96f, -0.31f, 3.35f, -2.11f, 3.35f, -4.1f)
                    verticalLineToRelative(-1.58f)
                    lineTo(19.73f, 21f)
                    lineToRelative(1.41f, -1.41f)
                    lineTo(12f, 10.44f)
                    close()
                    moveTo(10f, 19f)
                    curveToRelative(-1.1f, 0f, -2f, -0.9f, -2f, -2f)
                    reflectiveCurveToRelative(0.9f, -2f, 2f, -2f)
                    reflectiveCurveToRelative(2f, 0.9f, 2f, 2f)
                    reflectiveCurveToRelative(-0.9f, 2f, -2f, 2f)
                    close()
                }
            }.also { _musicOff = it }
        private var _save: ImageVector? = null
        val Save: ImageVector
            get() = _save ?: vector(
                name = "Outlined.Save",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(17f, 3f)
                    lineTo(5f, 3f)
                    curveToRelative(-1.11f, 0f, -2f, 0.9f, -2f, 2f)
                    verticalLineToRelative(14f)
                    curveToRelative(0f, 1.1f, 0.89f, 2f, 2f, 2f)
                    horizontalLineToRelative(14f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
                    lineTo(21f, 7f)
                    lineToRelative(-4f, -4f)
                    close()
                    moveTo(19f, 19f)
                    lineTo(5f, 19f)
                    lineTo(5f, 5f)
                    horizontalLineToRelative(11.17f)
                    lineTo(19f, 7.83f)
                    lineTo(19f, 19f)
                    close()
                    moveTo(12f, 12f)
                    curveToRelative(-1.66f, 0f, -3f, 1.34f, -3f, 3f)
                    reflectiveCurveToRelative(1.34f, 3f, 3f, 3f)
                    reflectiveCurveToRelative(3f, -1.34f, 3f, -3f)
                    reflectiveCurveToRelative(-1.34f, -3f, -3f, -3f)
                    close()
                    moveTo(6f, 6f)
                    horizontalLineToRelative(9f)
                    verticalLineToRelative(4f)
                    lineTo(6f, 10f)
                    close()
                }
            }.also { _save = it }
    }

    object Rounded {
        private var _album: ImageVector? = null
        val Album: ImageVector
            get() = _album ?: vector(
                name = "Rounded.Album",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(12f, 2f)
                    curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                    reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
                    reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
                    reflectiveCurveTo(17.52f, 2f, 12f, 2f)
                    close()
                    moveTo(12f, 16.5f)
                    curveToRelative(-2.49f, 0f, -4.5f, -2.01f, -4.5f, -4.5f)
                    reflectiveCurveTo(9.51f, 7.5f, 12f, 7.5f)
                    reflectiveCurveToRelative(4.5f, 2.01f, 4.5f, 4.5f)
                    reflectiveCurveToRelative(-2.01f, 4.5f, -4.5f, 4.5f)
                    close()
                    moveTo(12f, 11f)
                    curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
                    reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
                    reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
                    reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
                    close()
                }
            }.also { _album = it }
        private var _arrowDownward: ImageVector? = null
        val ArrowDownward: ImageVector
            get() = _arrowDownward ?: vector(
                name = "Rounded.ArrowDownward",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(11f, 5f)
                    verticalLineToRelative(11.17f)
                    lineToRelative(-4.88f, -4.88f)
                    curveToRelative(-0.39f, -0.39f, -1.03f, -0.39f, -1.42f, 0f)
                    curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0f, 1.41f)
                    lineToRelative(6.59f, 6.59f)
                    curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0f)
                    lineToRelative(6.59f, -6.59f)
                    curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0f, -1.41f)
                    curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0f)
                    lineTo(13f, 16.17f)
                    verticalLineTo(5f)
                    curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
                    reflectiveCurveToRelative(-1f, 0.45f, -1f, 1f)
                    close()
                }
            }.also { _arrowDownward = it }
        private var _arrowUpward: ImageVector? = null
        val ArrowUpward: ImageVector
            get() = _arrowUpward ?: vector(
                name = "Rounded.ArrowUpward",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(13f, 19f)
                    verticalLineTo(7.83f)
                    lineToRelative(4.88f, 4.88f)
                    curveToRelative(0.39f, 0.39f, 1.03f, 0.39f, 1.42f, 0f)
                    curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0f, -1.41f)
                    lineToRelative(-6.59f, -6.59f)
                    curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0f)
                    lineToRelative(-6.6f, 6.58f)
                    curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0f, 1.41f)
                    curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0f)
                    lineTo(11f, 7.83f)
                    verticalLineTo(19f)
                    curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
                    reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
                    close()
                }
            }.also { _arrowUpward = it }
        private var _bluetoothAudio: ImageVector? = null
        val BluetoothAudio: ImageVector
            get() = _bluetoothAudio ?: vector(
                name = "Rounded.BluetoothAudio",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(15.98f, 10.28f)
                    lineToRelative(-1.38f, 1.38f)
                    curveToRelative(-0.2f, 0.2f, -0.2f, 0.51f, 0f, 0.71f)
                    lineToRelative(1.38f, 1.38f)
                    curveToRelative(0.28f, 0.28f, 0.75f, 0.15f, 0.85f, -0.23f)
                    curveToRelative(0.11f, -0.5f, 0.17f, -1f, 0.17f, -1.52f)
                    curveToRelative(0f, -0.51f, -0.06f, -1.01f, -0.18f, -1.48f)
                    curveToRelative(-0.09f, -0.38f, -0.56f, -0.52f, -0.84f, -0.24f)
                    close()
                    moveTo(20.1f, 7.78f)
                    curveToRelative(-0.25f, -0.55f, -0.98f, -0.67f, -1.4f, -0.24f)
                    curveToRelative(-0.26f, 0.26f, -0.31f, 0.64f, -0.17f, 0.98f)
                    curveToRelative(0.46f, 1.07f, 0.72f, 2.24f, 0.72f, 3.47f)
                    curveToRelative(0f, 1.24f, -0.26f, 2.42f, -0.73f, 3.49f)
                    curveToRelative(-0.14f, 0.32f, -0.09f, 0.69f, 0.16f, 0.94f)
                    curveToRelative(0.41f, 0.41f, 1.1f, 0.29f, 1.35f, -0.23f)
                    curveToRelative(0.63f, -1.3f, 0.98f, -2.76f, 0.98f, -4.3f)
                    curveToRelative(-0.01f, -1.45f, -0.33f, -2.85f, -0.91f, -4.11f)
                    close()
                    moveTo(11.39f, 12f)
                    lineToRelative(3.59f, -3.58f)
                    curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0f, -1.42f)
                    lineToRelative(-4.29f, -4.29f)
                    curveToRelative(-0.63f, -0.63f, -1.71f, -0.18f, -1.71f, 0.71f)
                    lineTo(8.98f, 9.6f)
                    lineTo(5.09f, 5.7f)
                    curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0f)
                    curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0f, 1.41f)
                    lineTo(8.57f, 12f)
                    lineToRelative(-4.89f, 4.89f)
                    curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0f, 1.41f)
                    curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0f)
                    lineToRelative(3.89f, -3.89f)
                    verticalLineToRelative(6.18f)
                    curveToRelative(0f, 0.89f, 1.08f, 1.34f, 1.71f, 0.71f)
                    lineToRelative(4.3f, -4.3f)
                    curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0f, -1.42f)
                    lineTo(11.39f, 12f)
                    close()
                    moveTo(10.98f, 5.83f)
                    lineToRelative(1.88f, 1.88f)
                    lineToRelative(-1.88f, 1.88f)
                    lineTo(10.98f, 5.83f)
                    close()
                    moveTo(10.98f, 18.17f)
                    verticalLineToRelative(-3.76f)
                    lineToRelative(1.88f, 1.88f)
                    lineToRelative(-1.88f, 1.88f)
                    close()
                }
            }.also { _bluetoothAudio = it }
        private var _deleteOutline: ImageVector? = null
        val DeleteOutline: ImageVector
            get() = _deleteOutline ?: vector(
                name = "Rounded.DeleteOutline",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(6f, 19f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    horizontalLineToRelative(8f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
                    lineTo(18f, 9f)
                    curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
                    lineTo(8f, 7f)
                    curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
                    verticalLineToRelative(10f)
                    close()
                    moveTo(9f, 9f)
                    horizontalLineToRelative(6f)
                    curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
                    verticalLineToRelative(8f)
                    curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
                    lineTo(9f, 19f)
                    curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
                    verticalLineToRelative(-8f)
                    curveToRelative(0f, -0.55f, 0.45f, -1f, 1f, -1f)
                    close()
                    moveTo(15.5f, 4f)
                    lineToRelative(-0.71f, -0.71f)
                    curveToRelative(-0.18f, -0.18f, -0.44f, -0.29f, -0.7f, -0.29f)
                    lineTo(9.91f, 3f)
                    curveToRelative(-0.26f, 0f, -0.52f, 0.11f, -0.7f, 0.29f)
                    lineTo(8.5f, 4f)
                    lineTo(6f, 4f)
                    curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
                    reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
                    horizontalLineToRelative(12f)
                    curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
                    reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
                    horizontalLineToRelative(-2.5f)
                    close()
                }
            }.also { _deleteOutline = it }
        private var _equalizer: ImageVector? = null
        val Equalizer: ImageVector
            get() = _equalizer ?: vector(
                name = "Rounded.Equalizer",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(12f, 20f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
                    lineTo(14f, 6f)
                    curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
                    reflectiveCurveToRelative(-2f, 0.9f, -2f, 2f)
                    verticalLineToRelative(12f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    close()
                    moveTo(6f, 20f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
                    verticalLineToRelative(-4f)
                    curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
                    reflectiveCurveToRelative(-2f, 0.9f, -2f, 2f)
                    verticalLineToRelative(4f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    close()
                    moveTo(16f, 11f)
                    verticalLineToRelative(7f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    reflectiveCurveToRelative(2f, -0.9f, 2f, -2f)
                    verticalLineToRelative(-7f)
                    curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
                    reflectiveCurveToRelative(-2f, 0.9f, -2f, 2f)
                    close()
                }
            }.also { _equalizer = it }
        private var _folder: ImageVector? = null
        val Folder: ImageVector
            get() = _folder ?: vector(
                name = "Rounded.Folder",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(10.59f, 4.59f)
                    curveTo(10.21f, 4.21f, 9.7f, 4f, 9.17f, 4f)
                    horizontalLineTo(4f)
                    curveToRelative(-1.1f, 0f, -1.99f, 0.9f, -1.99f, 2f)
                    lineTo(2f, 18f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    horizontalLineToRelative(16f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
                    verticalLineTo(8f)
                    curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
                    horizontalLineToRelative(-8f)
                    lineToRelative(-1.41f, -1.41f)
                    close()
                }
            }.also { _folder = it }
        private var _forward5: ImageVector? = null
        val Forward5: ImageVector
            get() = _forward5 ?: vector(
                name = "Rounded.Forward5",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(18.87f, 13f)
                    curveToRelative(-0.5f, 0f, -0.91f, 0.37f, -0.98f, 0.86f)
                    curveToRelative(-0.48f, 3.37f, -3.77f, 5.84f, -7.42f, 4.96f)
                    curveToRelative(-2.25f, -0.54f, -3.91f, -2.27f, -4.39f, -4.53f)
                    curveTo(5.27f, 10.42f, 8.22f, 7f, 11.95f, 7f)
                    verticalLineToRelative(2.79f)
                    curveToRelative(0f, 0.45f, 0.54f, 0.67f, 0.85f, 0.35f)
                    lineToRelative(3.79f, -3.79f)
                    curveToRelative(0.2f, -0.2f, 0.2f, -0.51f, 0f, -0.71f)
                    lineTo(12.8f, 1.85f)
                    curveToRelative(-0.31f, -0.31f, -0.85f, -0.09f, -0.85f, 0.35f)
                    lineTo(11.95f, 5f)
                    curveToRelative(-4.94f, 0f, -8.84f, 4.48f, -7.84f, 9.6f)
                    curveToRelative(0.6f, 3.11f, 2.9f, 5.5f, 5.99f, 6.19f)
                    curveToRelative(4.83f, 1.08f, 9.15f, -2.2f, 9.77f, -6.67f)
                    curveToRelative(0.09f, -0.59f, -0.4f, -1.12f, -1f, -1.12f)
                    close()
                    moveTo(12.43f, 15.15f)
                    curveToRelative(-0.05f, 0.07f, -0.11f, 0.13f, -0.18f, 0.17f)
                    reflectiveCurveToRelative(-0.17f, 0.06f, -0.27f, 0.06f)
                    curveToRelative(-0.17f, 0f, -0.31f, -0.05f, -0.42f, -0.15f)
                    reflectiveCurveToRelative(-0.17f, -0.24f, -0.19f, -0.41f)
                    horizontalLineToRelative(-0.84f)
                    curveToRelative(0.01f, 0.2f, 0.05f, 0.37f, 0.13f, 0.53f)
                    reflectiveCurveToRelative(0.19f, 0.28f, 0.32f, 0.39f)
                    reflectiveCurveToRelative(0.29f, 0.19f, 0.46f, 0.24f)
                    reflectiveCurveToRelative(0.35f, 0.08f, 0.53f, 0.08f)
                    curveToRelative(0.24f, 0f, 0.46f, -0.04f, 0.64f, -0.12f)
                    reflectiveCurveToRelative(0.33f, -0.18f, 0.45f, -0.31f)
                    reflectiveCurveToRelative(0.21f, -0.28f, 0.27f, -0.45f)
                    reflectiveCurveToRelative(0.09f, -0.35f, 0.09f, -0.54f)
                    curveToRelative(0f, -0.22f, -0.03f, -0.43f, -0.09f, -0.6f)
                    reflectiveCurveToRelative(-0.14f, -0.33f, -0.25f, -0.45f)
                    reflectiveCurveToRelative(-0.25f, -0.22f, -0.41f, -0.28f)
                    reflectiveCurveToRelative(-0.34f, -0.1f, -0.55f, -0.1f)
                    curveToRelative(-0.07f, 0f, -0.14f, 0.01f, -0.2f, 0.02f)
                    reflectiveCurveToRelative(-0.13f, 0.02f, -0.18f, 0.04f)
                    reflectiveCurveToRelative(-0.1f, 0.03f, -0.15f, 0.05f)
                    reflectiveCurveToRelative(-0.08f, 0.04f, -0.11f, 0.05f)
                    lineToRelative(0.11f, -0.92f)
                    horizontalLineToRelative(1.7f)
                    verticalLineToRelative(-0.71f)
                    lineTo(10.9f, 11.74f)
                    lineToRelative(-0.25f, 2.17f)
                    lineToRelative(0.67f, 0.17f)
                    curveToRelative(0.03f, -0.03f, 0.06f, -0.06f, 0.1f, -0.09f)
                    reflectiveCurveToRelative(0.07f, -0.05f, 0.12f, -0.07f)
                    reflectiveCurveToRelative(0.1f, -0.04f, 0.15f, -0.05f)
                    reflectiveCurveToRelative(0.13f, -0.02f, 0.2f, -0.02f)
                    curveToRelative(0.12f, 0f, 0.22f, 0.02f, 0.3f, 0.05f)
                    reflectiveCurveToRelative(0.16f, 0.09f, 0.21f, 0.15f)
                    reflectiveCurveToRelative(0.1f, 0.14f, 0.13f, 0.24f)
                    reflectiveCurveToRelative(0.04f, 0.19f, 0.04f, 0.31f)
                    reflectiveCurveToRelative(-0.01f, 0.22f, -0.03f, 0.31f)
                    reflectiveCurveToRelative(-0.06f, 0.17f, -0.11f, 0.24f)
                    close()
                }
            }.also { _forward5 = it }
        private var _graphicEq: ImageVector? = null
        val GraphicEq: ImageVector
            get() = _graphicEq ?: vector(
                name = "Rounded.GraphicEq",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(8f, 18f)
                    curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
                    lineTo(9f, 7f)
                    curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
                    reflectiveCurveToRelative(-1f, 0.45f, -1f, 1f)
                    verticalLineToRelative(10f)
                    curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
                    close()
                    moveTo(12f, 22f)
                    curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
                    lineTo(13f, 3f)
                    curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
                    reflectiveCurveToRelative(-1f, 0.45f, -1f, 1f)
                    verticalLineToRelative(18f)
                    curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
                    close()
                    moveTo(4f, 14f)
                    curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
                    verticalLineToRelative(-2f)
                    curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
                    reflectiveCurveToRelative(-1f, 0.45f, -1f, 1f)
                    verticalLineToRelative(2f)
                    curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
                    close()
                    moveTo(16f, 18f)
                    curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
                    lineTo(17f, 7f)
                    curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
                    reflectiveCurveToRelative(-1f, 0.45f, -1f, 1f)
                    verticalLineToRelative(10f)
                    curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
                    close()
                    moveTo(19f, 11f)
                    verticalLineToRelative(2f)
                    curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
                    reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
                    verticalLineToRelative(-2f)
                    curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
                    reflectiveCurveToRelative(-1f, 0.45f, -1f, 1f)
                    close()
                }
            }.also { _graphicEq = it }
        private var _headset: ImageVector? = null
        val Headset: ImageVector
            get() = _headset ?: vector(
                name = "Rounded.Headset",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(11.4f, 1.02f)
                    curveTo(6.62f, 1.33f, 3f, 5.52f, 3f, 10.31f)
                    verticalLineTo(17f)
                    curveToRelative(0f, 1.66f, 1.34f, 3f, 3f, 3f)
                    horizontalLineToRelative(1f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
                    verticalLineToRelative(-4f)
                    curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
                    horizontalLineTo(5f)
                    verticalLineToRelative(-1.71f)
                    curveTo(5f, 6.45f, 7.96f, 3.11f, 11.79f, 3f)
                    curveTo(15.76f, 2.89f, 19f, 6.06f, 19f, 10f)
                    verticalLineToRelative(2f)
                    horizontalLineToRelative(-2f)
                    curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
                    verticalLineToRelative(4f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    horizontalLineToRelative(1f)
                    curveToRelative(1.66f, 0f, 3f, -1.34f, 3f, -3f)
                    verticalLineToRelative(-7f)
                    curveToRelative(0f, -5.17f, -4.36f, -9.32f, -9.6f, -8.98f)
                    close()
                }
            }.also { _headset = it }
        private var _mic: ImageVector? = null
        val Mic: ImageVector
            get() = _mic ?: vector(
                name = "Rounded.Mic",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(12f, 14f)
                    curveToRelative(1.66f, 0f, 3f, -1.34f, 3f, -3f)
                    lineTo(15f, 5f)
                    curveToRelative(0f, -1.66f, -1.34f, -3f, -3f, -3f)
                    reflectiveCurveTo(9f, 3.34f, 9f, 5f)
                    verticalLineToRelative(6f)
                    curveToRelative(0f, 1.66f, 1.34f, 3f, 3f, 3f)
                    close()
                    moveTo(17.91f, 11f)
                    curveToRelative(-0.49f, 0f, -0.9f, 0.36f, -0.98f, 0.85f)
                    curveTo(16.52f, 14.2f, 14.47f, 16f, 12f, 16f)
                    reflectiveCurveToRelative(-4.52f, -1.8f, -4.93f, -4.15f)
                    curveToRelative(-0.08f, -0.49f, -0.49f, -0.85f, -0.98f, -0.85f)
                    curveToRelative(-0.61f, 0f, -1.09f, 0.54f, -1f, 1.14f)
                    curveToRelative(0.49f, 3f, 2.89f, 5.35f, 5.91f, 5.78f)
                    lineTo(11f, 20f)
                    curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
                    reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
                    verticalLineToRelative(-2.08f)
                    curveToRelative(3.02f, -0.43f, 5.42f, -2.78f, 5.91f, -5.78f)
                    curveToRelative(0.1f, -0.6f, -0.39f, -1.14f, -1f, -1.14f)
                    close()
                }
            }.also { _mic = it }
        private var _musicNote: ImageVector? = null
        val MusicNote: ImageVector
            get() = _musicNote ?: vector(
                name = "Rounded.MusicNote",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(12f, 5f)
                    verticalLineToRelative(8.55f)
                    curveToRelative(-0.94f, -0.54f, -2.1f, -0.75f, -3.33f, -0.32f)
                    curveToRelative(-1.34f, 0.48f, -2.37f, 1.67f, -2.61f, 3.07f)
                    curveToRelative(-0.46f, 2.74f, 1.86f, 5.08f, 4.59f, 4.65f)
                    curveToRelative(1.96f, -0.31f, 3.35f, -2.11f, 3.35f, -4.1f)
                    verticalLineTo(7f)
                    horizontalLineToRelative(2f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
                    reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f)
                    horizontalLineToRelative(-2f)
                    curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
                    close()
                }
            }.also { _musicNote = it }
        private var _pause: ImageVector? = null
        val Pause: ImageVector
            get() = _pause ?: vector(
                name = "Rounded.Pause",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(8f, 19f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
                    lineTo(10f, 7f)
                    curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
                    reflectiveCurveToRelative(-2f, 0.9f, -2f, 2f)
                    verticalLineToRelative(10f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    close()
                    moveTo(14f, 7f)
                    verticalLineToRelative(10f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    reflectiveCurveToRelative(2f, -0.9f, 2f, -2f)
                    lineTo(18f, 7f)
                    curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
                    reflectiveCurveToRelative(-2f, 0.9f, -2f, 2f)
                    close()
                }
            }.also { _pause = it }
        private var _remove: ImageVector? = null
        val Remove: ImageVector
            get() = _remove ?: vector(
                name = "Rounded.Remove",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(18f, 13f)
                    horizontalLineTo(6f)
                    curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
                    reflectiveCurveToRelative(0.45f, -1f, 1f, -1f)
                    horizontalLineToRelative(12f)
                    curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
                    reflectiveCurveToRelative(-0.45f, 1f, -1f, 1f)
                    close()
                }
            }.also { _remove = it }
        private var _replay5: ImageVector? = null
        val Replay5: ImageVector
            get() = _replay5 ?: vector(
                name = "Rounded.Replay5",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(12f, 5f)
                    lineTo(12f, 2.21f)
                    curveToRelative(0f, -0.45f, -0.54f, -0.67f, -0.85f, -0.35f)
                    lineToRelative(-3.8f, 3.79f)
                    curveToRelative(-0.2f, 0.2f, -0.2f, 0.51f, 0f, 0.71f)
                    lineToRelative(3.79f, 3.79f)
                    curveToRelative(0.32f, 0.31f, 0.86f, 0.09f, 0.86f, -0.36f)
                    lineTo(12f, 7f)
                    curveToRelative(3.73f, 0f, 6.68f, 3.42f, 5.86f, 7.29f)
                    curveToRelative(-0.47f, 2.26f, -2.14f, 3.99f, -4.39f, 4.53f)
                    curveToRelative(-3.64f, 0.88f, -6.93f, -1.6f, -7.42f, -4.96f)
                    curveToRelative(-0.06f, -0.49f, -0.48f, -0.86f, -0.97f, -0.86f)
                    curveToRelative(-0.6f, 0f, -1.08f, 0.53f, -1f, 1.13f)
                    curveToRelative(0.63f, 4.47f, 4.94f, 7.75f, 9.77f, 6.67f)
                    curveToRelative(3.09f, -0.69f, 5.39f, -3.08f, 5.99f, -6.19f)
                    curveTo(20.84f, 9.48f, 16.94f, 5f, 12f, 5f)
                    close()
                    moveTo(10.69f, 13.9f)
                    lineToRelative(0.25f, -2.17f)
                    horizontalLineToRelative(2.39f)
                    verticalLineToRelative(0.71f)
                    horizontalLineToRelative(-1.7f)
                    lineToRelative(-0.11f, 0.92f)
                    curveToRelative(0.03f, -0.02f, 0.07f, -0.03f, 0.11f, -0.05f)
                    reflectiveCurveToRelative(0.09f, -0.04f, 0.15f, -0.05f)
                    reflectiveCurveToRelative(0.12f, -0.03f, 0.18f, -0.04f)
                    reflectiveCurveToRelative(0.13f, -0.02f, 0.2f, -0.02f)
                    curveToRelative(0.21f, 0f, 0.39f, 0.03f, 0.55f, 0.1f)
                    reflectiveCurveToRelative(0.3f, 0.16f, 0.41f, 0.28f)
                    reflectiveCurveToRelative(0.2f, 0.27f, 0.25f, 0.45f)
                    reflectiveCurveToRelative(0.09f, 0.38f, 0.09f, 0.6f)
                    curveToRelative(0f, 0.19f, -0.03f, 0.37f, -0.09f, 0.54f)
                    reflectiveCurveToRelative(-0.15f, 0.32f, -0.27f, 0.45f)
                    reflectiveCurveToRelative(-0.27f, 0.24f, -0.45f, 0.31f)
                    reflectiveCurveToRelative(-0.39f, 0.12f, -0.64f, 0.12f)
                    curveToRelative(-0.18f, 0f, -0.36f, -0.03f, -0.53f, -0.08f)
                    reflectiveCurveToRelative(-0.32f, -0.14f, -0.46f, -0.24f)
                    reflectiveCurveToRelative(-0.24f, -0.24f, -0.32f, -0.39f)
                    reflectiveCurveToRelative(-0.13f, -0.33f, -0.13f, -0.53f)
                    horizontalLineToRelative(0.84f)
                    curveToRelative(0.02f, 0.18f, 0.08f, 0.32f, 0.19f, 0.41f)
                    reflectiveCurveToRelative(0.25f, 0.15f, 0.42f, 0.15f)
                    curveToRelative(0.11f, 0f, 0.2f, -0.02f, 0.27f, -0.06f)
                    reflectiveCurveToRelative(0.14f, -0.1f, 0.18f, -0.17f)
                    reflectiveCurveToRelative(0.08f, -0.15f, 0.11f, -0.25f)
                    reflectiveCurveToRelative(0.03f, -0.2f, 0.03f, -0.31f)
                    reflectiveCurveToRelative(-0.01f, -0.21f, -0.04f, -0.31f)
                    reflectiveCurveToRelative(-0.07f, -0.17f, -0.13f, -0.24f)
                    reflectiveCurveToRelative(-0.13f, -0.12f, -0.21f, -0.15f)
                    reflectiveCurveToRelative(-0.19f, -0.05f, -0.3f, -0.05f)
                    curveToRelative(-0.08f, 0f, -0.15f, 0.01f, -0.2f, 0.02f)
                    reflectiveCurveToRelative(-0.11f, 0.03f, -0.15f, 0.05f)
                    reflectiveCurveToRelative(-0.08f, 0.05f, -0.12f, 0.07f)
                    reflectiveCurveToRelative(-0.07f, 0.06f, -0.1f, 0.09f)
                    lineToRelative(-0.67f, -0.16f)
                    close()
                }
            }.also { _replay5 = it }
        private var _restartAlt: ImageVector? = null
        val RestartAlt: ImageVector
            get() = _restartAlt ?: vector(
                name = "Rounded.RestartAlt",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(12f, 5f)
                    verticalLineTo(3.21f)
                    curveToRelative(0f, -0.45f, -0.54f, -0.67f, -0.85f, -0.35f)
                    lineTo(8.35f, 5.65f)
                    curveToRelative(-0.2f, 0.2f, -0.2f, 0.51f, 0f, 0.71f)
                    lineToRelative(2.79f, 2.79f)
                    curveTo(11.46f, 9.46f, 12f, 9.24f, 12f, 8.79f)
                    verticalLineTo(7f)
                    curveToRelative(3.31f, 0f, 6f, 2.69f, 6f, 6f)
                    curveToRelative(0f, 2.72f, -1.83f, 5.02f, -4.31f, 5.75f)
                    curveTo(13.27f, 18.87f, 13f, 19.27f, 13f, 19.7f)
                    verticalLineToRelative(0f)
                    curveToRelative(0f, 0.65f, 0.62f, 1.16f, 1.25f, 0.97f)
                    curveTo(17.57f, 19.7f, 20f, 16.64f, 20f, 13f)
                    curveTo(20f, 8.58f, 16.42f, 5f, 12f, 5f)
                    close()
                }
                fillPath() {
                    moveTo(6f, 13f)
                    curveToRelative(0f, -1.34f, 0.44f, -2.58f, 1.19f, -3.59f)
                    curveToRelative(0.3f, -0.4f, 0.26f, -0.95f, -0.09f, -1.31f)
                    lineToRelative(0f, 0f)
                    curveTo(6.68f, 7.68f, 5.96f, 7.72f, 5.6f, 8.2f)
                    curveTo(4.6f, 9.54f, 4f, 11.2f, 4f, 13f)
                    curveToRelative(0f, 3.64f, 2.43f, 6.7f, 5.75f, 7.67f)
                    curveTo(10.38f, 20.86f, 11f, 20.35f, 11f, 19.7f)
                    verticalLineToRelative(0f)
                    curveToRelative(0f, -0.43f, -0.27f, -0.83f, -0.69f, -0.95f)
                    curveTo(7.83f, 18.02f, 6f, 15.72f, 6f, 13f)
                    close()
                }
            }.also { _restartAlt = it }
        private var _shuffle: ImageVector? = null
        val Shuffle: ImageVector
            get() = _shuffle ?: vector(
                name = "Rounded.Shuffle",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(10.59f, 9.17f)
                    lineTo(6.12f, 4.7f)
                    curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0f)
                    curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0f, 1.41f)
                    lineToRelative(4.46f, 4.46f)
                    lineToRelative(1.42f, -1.4f)
                    close()
                    moveTo(15.35f, 4.85f)
                    lineToRelative(1.19f, 1.19f)
                    lineTo(4.7f, 17.88f)
                    curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0f, 1.41f)
                    curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0f)
                    lineTo(17.96f, 7.46f)
                    lineToRelative(1.19f, 1.19f)
                    curveToRelative(0.31f, 0.31f, 0.85f, 0.09f, 0.85f, -0.36f)
                    lineTo(20f, 4.5f)
                    curveToRelative(0f, -0.28f, -0.22f, -0.5f, -0.5f, -0.5f)
                    horizontalLineToRelative(-3.79f)
                    curveToRelative(-0.45f, 0f, -0.67f, 0.54f, -0.36f, 0.85f)
                    close()
                    moveTo(14.83f, 13.41f)
                    lineToRelative(-1.41f, 1.41f)
                    lineToRelative(3.13f, 3.13f)
                    lineToRelative(-1.2f, 1.2f)
                    curveToRelative(-0.31f, 0.31f, -0.09f, 0.85f, 0.36f, 0.85f)
                    horizontalLineToRelative(3.79f)
                    curveToRelative(0.28f, 0f, 0.5f, -0.22f, 0.5f, -0.5f)
                    verticalLineToRelative(-3.79f)
                    curveToRelative(0f, -0.45f, -0.54f, -0.67f, -0.85f, -0.35f)
                    lineToRelative(-1.19f, 1.19f)
                    lineToRelative(-3.13f, -3.14f)
                    close()
                }
            }.also { _shuffle = it }
        private var _skipNext: ImageVector? = null
        val SkipNext: ImageVector
            get() = _skipNext ?: vector(
                name = "Rounded.SkipNext",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(7.58f, 16.89f)
                    lineToRelative(5.77f, -4.07f)
                    curveToRelative(0.56f, -0.4f, 0.56f, -1.24f, 0f, -1.63f)
                    lineTo(7.58f, 7.11f)
                    curveTo(6.91f, 6.65f, 6f, 7.12f, 6f, 7.93f)
                    verticalLineToRelative(8.14f)
                    curveToRelative(0f, 0.81f, 0.91f, 1.28f, 1.58f, 0.82f)
                    close()
                    moveTo(16f, 7f)
                    verticalLineToRelative(10f)
                    curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
                    reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
                    verticalLineTo(7f)
                    curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
                    reflectiveCurveToRelative(-1f, 0.45f, -1f, 1f)
                    close()
                }
            }.also { _skipNext = it }
        private var _skipPrevious: ImageVector? = null
        val SkipPrevious: ImageVector
            get() = _skipPrevious ?: vector(
                name = "Rounded.SkipPrevious",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(7f, 6f)
                    curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
                    verticalLineToRelative(10f)
                    curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
                    reflectiveCurveToRelative(-1f, -0.45f, -1f, -1f)
                    lineTo(6f, 7f)
                    curveToRelative(0f, -0.55f, 0.45f, -1f, 1f, -1f)
                    close()
                    moveTo(10.66f, 12.82f)
                    lineToRelative(5.77f, 4.07f)
                    curveToRelative(0.66f, 0.47f, 1.58f, -0.01f, 1.58f, -0.82f)
                    lineTo(18.01f, 7.93f)
                    curveToRelative(0f, -0.81f, -0.91f, -1.28f, -1.58f, -0.82f)
                    lineToRelative(-5.77f, 4.07f)
                    curveToRelative(-0.57f, 0.4f, -0.57f, 1.24f, 0f, 1.64f)
                    close()
                }
            }.also { _skipPrevious = it }
        private var _slowMotionVideo: ImageVector? = null
        val SlowMotionVideo: ImageVector
            get() = _slowMotionVideo ?: vector(
                name = "Rounded.SlowMotionVideo",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(10f, 8.5f)
                    verticalLineToRelative(7f)
                    curveToRelative(0f, 0.41f, 0.47f, 0.65f, 0.8f, 0.4f)
                    lineToRelative(4.67f, -3.5f)
                    curveToRelative(0.27f, -0.2f, 0.27f, -0.6f, 0f, -0.8f)
                    lineTo(10.8f, 8.1f)
                    curveToRelative(-0.33f, -0.25f, -0.8f, -0.01f, -0.8f, 0.4f)
                    close()
                    moveTo(11f, 3.23f)
                    curveToRelative(0f, -0.64f, -0.59f, -1.13f, -1.21f, -0.99f)
                    curveToRelative(-1.12f, 0.26f, -2.18f, 0.7f, -3.12f, 1.3f)
                    curveToRelative(-0.53f, 0.34f, -0.61f, 1.1f, -0.16f, 1.55f)
                    curveToRelative(0.32f, 0.32f, 0.83f, 0.4f, 1.21f, 0.16f)
                    curveToRelative(0.77f, -0.49f, 1.62f, -0.85f, 2.54f, -1.05f)
                    curveToRelative(0.44f, -0.1f, 0.74f, -0.51f, 0.74f, -0.97f)
                    close()
                    moveTo(5.1f, 6.51f)
                    curveToRelative(-0.46f, -0.45f, -1.21f, -0.38f, -1.55f, 0.16f)
                    curveToRelative(-0.6f, 0.94f, -1.04f, 2f, -1.3f, 3.12f)
                    curveToRelative(-0.14f, 0.62f, 0.34f, 1.21f, 0.98f, 1.21f)
                    curveToRelative(0.45f, 0f, 0.87f, -0.3f, 0.96f, -0.74f)
                    curveToRelative(0.2f, -0.91f, 0.57f, -1.77f, 1.05f, -2.53f)
                    curveToRelative(0.26f, -0.39f, 0.18f, -0.9f, -0.14f, -1.22f)
                    close()
                    moveTo(3.23f, 13f)
                    curveToRelative(-0.64f, 0f, -1.13f, 0.59f, -0.99f, 1.21f)
                    curveToRelative(0.26f, 1.12f, 0.7f, 2.17f, 1.3f, 3.12f)
                    curveToRelative(0.34f, 0.54f, 1.1f, 0.61f, 1.55f, 0.16f)
                    curveToRelative(0.32f, -0.32f, 0.4f, -0.83f, 0.15f, -1.21f)
                    curveToRelative(-0.49f, -0.76f, -0.85f, -1.61f, -1.05f, -2.53f)
                    curveToRelative(-0.09f, -0.45f, -0.5f, -0.75f, -0.96f, -0.75f)
                    close()
                    moveTo(6.67f, 20.45f)
                    curveToRelative(0.95f, 0.6f, 2f, 1.04f, 3.12f, 1.3f)
                    curveToRelative(0.62f, 0.14f, 1.21f, -0.35f, 1.21f, -0.98f)
                    curveToRelative(0f, -0.45f, -0.3f, -0.87f, -0.74f, -0.96f)
                    curveToRelative(-0.91f, -0.2f, -1.77f, -0.57f, -2.53f, -1.05f)
                    curveToRelative(-0.39f, -0.24f, -0.89f, -0.17f, -1.21f, 0.16f)
                    curveToRelative(-0.46f, 0.44f, -0.39f, 1.19f, 0.15f, 1.53f)
                    close()
                    moveTo(22f, 12f)
                    curveToRelative(0f, 4.73f, -3.3f, 8.71f, -7.73f, 9.74f)
                    curveToRelative(-0.62f, 0.15f, -1.22f, -0.34f, -1.22f, -0.98f)
                    curveToRelative(0f, -0.46f, 0.31f, -0.86f, 0.75f, -0.97f)
                    curveToRelative(3.55f, -0.82f, 6.2f, -4f, 6.2f, -7.79f)
                    reflectiveCurveToRelative(-2.65f, -6.97f, -6.2f, -7.79f)
                    curveToRelative(-0.44f, -0.1f, -0.75f, -0.51f, -0.75f, -0.97f)
                    curveToRelative(0f, -0.64f, 0.6f, -1.13f, 1.22f, -0.98f)
                    curveTo(18.7f, 3.29f, 22f, 7.27f, 22f, 12f)
                    close()
                }
            }.also { _slowMotionVideo = it }
        private var _speaker: ImageVector? = null
        val Speaker: ImageVector
            get() = _speaker ?: vector(
                name = "Rounded.Speaker",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(17f, 2f)
                    lineTo(7f, 2f)
                    curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
                    verticalLineToRelative(16f)
                    curveToRelative(0f, 1.1f, 0.9f, 1.99f, 2f, 1.99f)
                    lineTo(17f, 22f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
                    lineTo(19f, 4f)
                    curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
                    close()
                    moveTo(12f, 4f)
                    curveToRelative(1.1f, 0f, 2f, 0.9f, 2f, 2f)
                    reflectiveCurveToRelative(-0.9f, 2f, -2f, 2f)
                    curveToRelative(-1.11f, 0f, -2f, -0.9f, -2f, -2f)
                    reflectiveCurveToRelative(0.89f, -2f, 2f, -2f)
                    close()
                    moveTo(12f, 20f)
                    curveToRelative(-2.76f, 0f, -5f, -2.24f, -5f, -5f)
                    reflectiveCurveToRelative(2.24f, -5f, 5f, -5f)
                    reflectiveCurveToRelative(5f, 2.24f, 5f, 5f)
                    reflectiveCurveToRelative(-2.24f, 5f, -5f, 5f)
                    close()
                    moveTo(12f, 12f)
                    curveToRelative(-1.66f, 0f, -3f, 1.34f, -3f, 3f)
                    reflectiveCurveToRelative(1.34f, 3f, 3f, 3f)
                    reflectiveCurveToRelative(3f, -1.34f, 3f, -3f)
                    reflectiveCurveToRelative(-1.34f, -3f, -3f, -3f)
                    close()
                }
            }.also { _speaker = it }
        private var _speed: ImageVector? = null
        val Speed: ImageVector
            get() = _speed ?: vector(
                name = "Rounded.Speed",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(19.46f, 10f)
                    arcToRelative(1f, 1f, 0f, false, false, -0.07f, 1f)
                    arcToRelative(7.55f, 7.55f, 0f, false, true, 0.52f, 1.81f)
                    arcToRelative(8f, 8f, 0f, false, true, -0.69f, 4.73f)
                    arcToRelative(1f, 1f, 0f, false, true, -0.89f, 0.53f)
                    horizontalLineTo(5.68f)
                    arcToRelative(1f, 1f, 0f, false, true, -0.89f, -0.54f)
                    arcTo(8f, 8f, 0f, false, true, 13f, 6.06f)
                    arcToRelative(7.69f, 7.69f, 0f, false, true, 2.11f, 0.56f)
                    arcToRelative(1f, 1f, 0f, false, false, 1f, -0.07f)
                    arcToRelative(1f, 1f, 0f, false, false, -0.17f, -1.76f)
                    arcTo(10f, 10f, 0f, false, false, 3.35f, 19f)
                    arcToRelative(2f, 2f, 0f, false, false, 1.72f, 1f)
                    horizontalLineToRelative(13.85f)
                    arcToRelative(2f, 2f, 0f, false, false, 1.74f, -1f)
                    arcToRelative(10f, 10f, 0f, false, false, 0.55f, -8.89f)
                    arcToRelative(1f, 1f, 0f, false, false, -1.75f, -0.11f)
                    close()
                }
                fillPath() {
                    moveTo(10.59f, 12.59f)
                    arcToRelative(2f, 2f, 0f, false, false, 2.83f, 2.83f)
                    lineToRelative(5.66f, -8.49f)
                    close()
                }
            }.also { _speed = it }
        private var _usb: ImageVector? = null
        val Usb: ImageVector
            get() = _usb ?: vector(
                name = "Rounded.Usb",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(18f, 7f)
                    horizontalLineToRelative(-2f)
                    curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
                    verticalLineToRelative(2f)
                    curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
                    verticalLineToRelative(2f)
                    horizontalLineToRelative(-3f)
                    verticalLineTo(5f)
                    horizontalLineToRelative(1f)
                    curveToRelative(0.41f, 0f, 0.65f, -0.47f, 0.4f, -0.8f)
                    lineToRelative(-2f, -2.67f)
                    curveToRelative(-0.2f, -0.27f, -0.6f, -0.27f, -0.8f, 0f)
                    lineToRelative(-2f, 2.67f)
                    curveToRelative(-0.25f, 0.33f, -0.01f, 0.8f, 0.4f, 0.8f)
                    horizontalLineToRelative(1f)
                    verticalLineToRelative(8f)
                    horizontalLineTo(8f)
                    verticalLineToRelative(-2.07f)
                    curveToRelative(0.83f, -0.44f, 1.38f, -1.36f, 1.14f, -2.43f)
                    curveToRelative(-0.17f, -0.77f, -0.77f, -1.4f, -1.52f, -1.61f)
                    curveTo(6.15f, 6.48f, 4.8f, 7.59f, 4.8f, 9f)
                    curveToRelative(0f, 0.85f, 0.5f, 1.56f, 1.2f, 1.93f)
                    verticalLineTo(13f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    horizontalLineToRelative(3f)
                    verticalLineToRelative(3.05f)
                    curveToRelative(-0.86f, 0.45f, -1.39f, 1.42f, -1.13f, 2.49f)
                    curveToRelative(0.18f, 0.75f, 0.79f, 1.38f, 1.54f, 1.58f)
                    curveToRelative(1.46f, 0.39f, 2.8f, -0.7f, 2.8f, -2.12f)
                    curveToRelative(0f, -0.85f, -0.49f, -1.58f, -1.2f, -1.95f)
                    verticalLineTo(15f)
                    horizontalLineToRelative(3f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
                    verticalLineToRelative(-2f)
                    curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
                    verticalLineTo(8f)
                    curveTo(19f, 7.45f, 18.55f, 7f, 18f, 7f)
                    close()
                }
            }.also { _usb = it }
        private var _visibility: ImageVector? = null
        val Visibility: ImageVector
            get() = _visibility ?: vector(
                name = "Rounded.Visibility",
                autoMirror = false
            ) {
                fillPath() {
                    moveTo(12f, 4f)
                    curveTo(7f, 4f, 2.73f, 7.11f, 1f, 11.5f)
                    curveTo(2.73f, 15.89f, 7f, 19f, 12f, 19f)
                    reflectiveCurveToRelative(9.27f, -3.11f, 11f, -7.5f)
                    curveTo(21.27f, 7.11f, 17f, 4f, 12f, 4f)
                    close()
                    moveTo(12f, 16.5f)
                    curveToRelative(-2.76f, 0f, -5f, -2.24f, -5f, -5f)
                    reflectiveCurveToRelative(2.24f, -5f, 5f, -5f)
                    reflectiveCurveToRelative(5f, 2.24f, 5f, 5f)
                    reflectiveCurveToRelative(-2.24f, 5f, -5f, 5f)
                    close()
                    moveTo(12f, 8.5f)
                    curveToRelative(-1.66f, 0f, -3f, 1.34f, -3f, 3f)
                    reflectiveCurveToRelative(1.34f, 3f, 3f, 3f)
                    reflectiveCurveToRelative(3f, -1.34f, 3f, -3f)
                    reflectiveCurveToRelative(-1.34f, -3f, -3f, -3f)
                    close()
                }
            }.also { _visibility = it }
    }

    object AutoMirrored {
        object Rounded {
            private var _playlistPlay: ImageVector? = null
            val PlaylistPlay: ImageVector
                get() = _playlistPlay ?: vector(
                    name = "Rounded.PlaylistPlay",
                    autoMirror = true
                ) {
                    fillPath() {
                        moveTo(5f, 10f)
                        horizontalLineToRelative(10f)
                        curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
                        reflectiveCurveToRelative(-0.45f, 1f, -1f, 1f)
                        lineTo(5f, 12f)
                        curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
                        reflectiveCurveToRelative(0.45f, -1f, 1f, -1f)
                        close()
                        moveTo(5f, 6f)
                        horizontalLineToRelative(10f)
                        curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
                        reflectiveCurveToRelative(-0.45f, 1f, -1f, 1f)
                        lineTo(5f, 8f)
                        curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
                        reflectiveCurveToRelative(0.45f, -1f, 1f, -1f)
                        close()
                        moveTo(5f, 14f)
                        horizontalLineToRelative(6f)
                        curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
                        reflectiveCurveToRelative(-0.45f, 1f, -1f, 1f)
                        lineTo(5f, 16f)
                        curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
                        reflectiveCurveToRelative(0.45f, -1f, 1f, -1f)
                        close()
                        moveTo(14f, 14.88f)
                        verticalLineToRelative(4.23f)
                        curveToRelative(0f, 0.39f, 0.42f, 0.63f, 0.76f, 0.43f)
                        lineToRelative(3.53f, -2.12f)
                        curveToRelative(0.32f, -0.19f, 0.32f, -0.66f, 0f, -0.86f)
                        lineToRelative(-3.53f, -2.12f)
                        curveToRelative(-0.34f, -0.19f, -0.76f, 0.05f, -0.76f, 0.44f)
                        close()
                    }
                }.also { _playlistPlay = it }
            private var _queueMusic: ImageVector? = null
            val QueueMusic: ImageVector
                get() = _queueMusic ?: vector(
                    name = "Rounded.QueueMusic",
                    autoMirror = true
                ) {
                    fillPath() {
                        moveTo(14f, 6f)
                        lineTo(4f, 6f)
                        curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
                        reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
                        horizontalLineToRelative(10f)
                        curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
                        reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
                        close()
                        moveTo(14f, 10f)
                        lineTo(4f, 10f)
                        curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
                        reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
                        horizontalLineToRelative(10f)
                        curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
                        reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
                        close()
                        moveTo(4f, 16f)
                        horizontalLineToRelative(6f)
                        curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
                        reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
                        lineTo(4f, 14f)
                        curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
                        reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
                        close()
                        moveTo(19f, 6f)
                        curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
                        verticalLineToRelative(6.18f)
                        curveToRelative(-0.31f, -0.11f, -0.65f, -0.18f, -1f, -0.18f)
                        curveToRelative(-1.84f, 0f, -3.28f, 1.64f, -2.95f, 3.54f)
                        curveToRelative(0.21f, 1.21f, 1.2f, 2.2f, 2.41f, 2.41f)
                        curveToRelative(1.9f, 0.33f, 3.54f, -1.11f, 3.54f, -2.95f)
                        lineTo(19f, 8f)
                        horizontalLineToRelative(2f)
                        curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
                        reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
                        horizontalLineToRelative(-2f)
                        close()
                    }
                }.also { _queueMusic = it }
            private var _volumeOff: ImageVector? = null
            val VolumeOff: ImageVector
                get() = _volumeOff ?: vector(
                    name = "Rounded.VolumeOff",
                    autoMirror = true
                ) {
                    fillPath() {
                        moveTo(3.63f, 3.63f)
                        curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0f, 1.41f)
                        lineTo(7.29f, 8.7f)
                        lineTo(7f, 9f)
                        lineTo(4f, 9f)
                        curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
                        verticalLineToRelative(4f)
                        curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
                        horizontalLineToRelative(3f)
                        lineToRelative(3.29f, 3.29f)
                        curveToRelative(0.63f, 0.63f, 1.71f, 0.18f, 1.71f, -0.71f)
                        verticalLineToRelative(-4.17f)
                        lineToRelative(4.18f, 4.18f)
                        curveToRelative(-0.49f, 0.37f, -1.02f, 0.68f, -1.6f, 0.91f)
                        curveToRelative(-0.36f, 0.15f, -0.58f, 0.53f, -0.58f, 0.92f)
                        curveToRelative(0f, 0.72f, 0.73f, 1.18f, 1.39f, 0.91f)
                        curveToRelative(0.8f, -0.33f, 1.55f, -0.77f, 2.22f, -1.31f)
                        lineToRelative(1.34f, 1.34f)
                        curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0f)
                        curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0f, -1.41f)
                        lineTo(5.05f, 3.63f)
                        curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.42f, 0f)
                        close()
                        moveTo(19f, 12f)
                        curveToRelative(0f, 0.82f, -0.15f, 1.61f, -0.41f, 2.34f)
                        lineToRelative(1.53f, 1.53f)
                        curveToRelative(0.56f, -1.17f, 0.88f, -2.48f, 0.88f, -3.87f)
                        curveToRelative(0f, -3.83f, -2.4f, -7.11f, -5.78f, -8.4f)
                        curveToRelative(-0.59f, -0.23f, -1.22f, 0.23f, -1.22f, 0.86f)
                        verticalLineToRelative(0.19f)
                        curveToRelative(0f, 0.38f, 0.25f, 0.71f, 0.61f, 0.85f)
                        curveTo(17.18f, 6.54f, 19f, 9.06f, 19f, 12f)
                        close()
                        moveTo(10.29f, 5.71f)
                        lineToRelative(-0.17f, 0.17f)
                        lineTo(12f, 7.76f)
                        lineTo(12f, 6.41f)
                        curveToRelative(0f, -0.89f, -1.08f, -1.33f, -1.71f, -0.7f)
                        close()
                        moveTo(16.5f, 12f)
                        curveToRelative(0f, -1.77f, -1.02f, -3.29f, -2.5f, -4.03f)
                        verticalLineToRelative(1.79f)
                        lineToRelative(2.48f, 2.48f)
                        curveToRelative(0.01f, -0.08f, 0.02f, -0.16f, 0.02f, -0.24f)
                        close()
                    }
                }.also { _volumeOff = it }
            private var _volumeUp: ImageVector? = null
            val VolumeUp: ImageVector
                get() = _volumeUp ?: vector(
                    name = "Rounded.VolumeUp",
                    autoMirror = true
                ) {
                    fillPath() {
                        moveTo(3f, 10f)
                        verticalLineToRelative(4f)
                        curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
                        horizontalLineToRelative(3f)
                        lineToRelative(3.29f, 3.29f)
                        curveToRelative(0.63f, 0.63f, 1.71f, 0.18f, 1.71f, -0.71f)
                        lineTo(12f, 6.41f)
                        curveToRelative(0f, -0.89f, -1.08f, -1.34f, -1.71f, -0.71f)
                        lineTo(7f, 9f)
                        lineTo(4f, 9f)
                        curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
                        close()
                        moveTo(16.5f, 12f)
                        curveToRelative(0f, -1.77f, -1.02f, -3.29f, -2.5f, -4.03f)
                        verticalLineToRelative(8.05f)
                        curveToRelative(1.48f, -0.73f, 2.5f, -2.25f, 2.5f, -4.02f)
                        close()
                        moveTo(14f, 4.45f)
                        verticalLineToRelative(0.2f)
                        curveToRelative(0f, 0.38f, 0.25f, 0.71f, 0.6f, 0.85f)
                        curveTo(17.18f, 6.53f, 19f, 9.06f, 19f, 12f)
                        reflectiveCurveToRelative(-1.82f, 5.47f, -4.4f, 6.5f)
                        curveToRelative(-0.36f, 0.14f, -0.6f, 0.47f, -0.6f, 0.85f)
                        verticalLineToRelative(0.2f)
                        curveToRelative(0f, 0.63f, 0.63f, 1.07f, 1.21f, 0.85f)
                        curveTo(18.6f, 19.11f, 21f, 15.84f, 21f, 12f)
                        reflectiveCurveToRelative(-2.4f, -7.11f, -5.79f, -8.4f)
                        curveToRelative(-0.58f, -0.23f, -1.21f, 0.22f, -1.21f, 0.85f)
                        close()
                    }
                }.also { _volumeUp = it }
        }

    }
}
