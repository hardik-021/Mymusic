package com.example.mymusic.ui

import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

private inline fun materialIconVector(
    name: String,
    autoMirror: Boolean = false,
    block: ImageVector.Builder.() -> Unit,
): ImageVector = ImageVector.Builder(
    name = name,
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
    autoMirror = autoMirror,
).apply(block).build()

private var _am_AddToHomeScreen: ImageVector? = null
val Icons.AutoMirrored.Filled.AddToHomeScreen: ImageVector
    get() = _am_AddToHomeScreen ?: materialIconVector(
        name = "AutoMirrored.Filled.AddToHomeScreen", autoMirror = true,
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(18f, 1.01f)
            lineTo(8f, 1f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(2f)
            verticalLineTo(5f)
            horizontalLineToRelative(10f)
            verticalLineToRelative(14f)
            horizontalLineTo(8f)
            verticalLineToRelative(-1f)
            horizontalLineTo(6f)
            verticalLineToRelative(3f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(10f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(3f)
            curveToRelative(0f, -1.1f, -0.9f, -1.99f, -2f, -1.99f)
            close()
            moveTo(10f, 15f)
            horizontalLineToRelative(2f)
            verticalLineTo(8f)
            horizontalLineTo(5f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(3.59f)
            lineTo(3f, 15.59f)
            lineTo(4.41f, 17f)
            lineTo(10f, 11.41f)
            close()
        }
    }.also { _am_AddToHomeScreen = it }

private var _am_PlaylistAdd: ImageVector? = null
val Icons.AutoMirrored.Filled.PlaylistAdd: ImageVector
    get() = _am_PlaylistAdd ?: materialIconVector(
        name = "AutoMirrored.Filled.PlaylistAdd", autoMirror = true,
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(14f, 10f)
            horizontalLineTo(3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(11f)
            verticalLineTo(10f)
            close()
            moveTo(14f, 6f)
            horizontalLineTo(3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(11f)
            verticalLineTo(6f)
            close()
            moveTo(18f, 14f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(4f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(4f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-2f)
            horizontalLineTo(18f)
            close()
            moveTo(3f, 16f)
            horizontalLineToRelative(7f)
            verticalLineToRelative(-2f)
            horizontalLineTo(3f)
            verticalLineTo(16f)
            close()
        }
    }.also { _am_PlaylistAdd = it }

private var _am_PlaylistPlay: ImageVector? = null
val Icons.AutoMirrored.Filled.PlaylistPlay: ImageVector
    get() = _am_PlaylistPlay ?: materialIconVector(
        name = "AutoMirrored.Filled.PlaylistPlay", autoMirror = true,
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(3f, 10f)
            horizontalLineToRelative(11f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-11f)
            close()
        }
        path(fill = SolidColor(Color.Black)) {
            moveTo(3f, 6f)
            horizontalLineToRelative(11f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-11f)
            close()
        }
        path(fill = SolidColor(Color.Black)) {
            moveTo(3f, 14f)
            horizontalLineToRelative(7f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-7f)
            close()
        }
        path(fill = SolidColor(Color.Black)) {
            moveTo(16f, 13f)
            lineToRelative(0f, 8f)
            lineToRelative(6f, -4f)
            close()
        }
    }.also { _am_PlaylistPlay = it }

private var _am_QueueMusic: ImageVector? = null
val Icons.AutoMirrored.Filled.QueueMusic: ImageVector
    get() = _am_QueueMusic ?: materialIconVector(
        name = "AutoMirrored.Filled.QueueMusic", autoMirror = true,
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(15f, 6f)
            horizontalLineTo(3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(12f)
            verticalLineTo(6f)
            close()
            moveTo(15f, 10f)
            horizontalLineTo(3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(12f)
            verticalLineTo(10f)
            close()
            moveTo(3f, 16f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(-2f)
            horizontalLineTo(3f)
            verticalLineTo(16f)
            close()
            moveTo(17f, 6f)
            verticalLineToRelative(8.18f)
            curveTo(16.69f, 14.07f, 16.35f, 14f, 16f, 14f)
            curveToRelative(-1.66f, 0f, -3f, 1.34f, -3f, 3f)
            reflectiveCurveToRelative(1.34f, 3f, 3f, 3f)
            reflectiveCurveToRelative(3f, -1.34f, 3f, -3f)
            verticalLineTo(8f)
            horizontalLineToRelative(3f)
            verticalLineTo(6f)
            horizontalLineTo(17f)
            close()
        }
    }.also { _am_QueueMusic = it }

private var _am_RotateRight: ImageVector? = null
val Icons.AutoMirrored.Filled.RotateRight: ImageVector
    get() = _am_RotateRight ?: materialIconVector(
        name = "AutoMirrored.Filled.RotateRight", autoMirror = true,
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(15.55f, 5.55f)
            lineTo(11f, 1f)
            verticalLineToRelative(3.07f)
            curveTo(7.06f, 4.56f, 4f, 7.92f, 4f, 12f)
            reflectiveCurveToRelative(3.05f, 7.44f, 7f, 7.93f)
            verticalLineToRelative(-2.02f)
            curveToRelative(-2.84f, -0.48f, -5f, -2.94f, -5f, -5.91f)
            reflectiveCurveToRelative(2.16f, -5.43f, 5f, -5.91f)
            lineTo(11f, 10f)
            lineToRelative(4.55f, -4.45f)
            close()
            moveTo(19.93f, 11f)
            curveToRelative(-0.17f, -1.39f, -0.72f, -2.73f, -1.62f, -3.89f)
            lineToRelative(-1.42f, 1.42f)
            curveToRelative(0.54f, 0.75f, 0.88f, 1.6f, 1.02f, 2.47f)
            horizontalLineToRelative(2.02f)
            close()
            moveTo(13f, 17.9f)
            verticalLineToRelative(2.02f)
            curveToRelative(1.39f, -0.17f, 2.74f, -0.71f, 3.9f, -1.61f)
            lineToRelative(-1.44f, -1.44f)
            curveToRelative(-0.75f, 0.54f, -1.59f, 0.89f, -2.46f, 1.03f)
            close()
            moveTo(16.89f, 15.48f)
            lineToRelative(1.42f, 1.41f)
            curveToRelative(0.9f, -1.16f, 1.45f, -2.5f, 1.62f, -3.89f)
            horizontalLineToRelative(-2.02f)
            curveToRelative(-0.14f, 0.87f, -0.48f, 1.72f, -1.02f, 2.48f)
            close()
        }
    }.also { _am_RotateRight = it }

private var _am_VolumeOff: ImageVector? = null
val Icons.AutoMirrored.Filled.VolumeOff: ImageVector
    get() = _am_VolumeOff ?: materialIconVector(
        name = "AutoMirrored.Filled.VolumeOff", autoMirror = true,
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(16.5f, 12f)
            curveToRelative(0f, -1.77f, -1.02f, -3.29f, -2.5f, -4.03f)
            verticalLineToRelative(2.21f)
            lineToRelative(2.45f, 2.45f)
            curveToRelative(0.03f, -0.2f, 0.05f, -0.41f, 0.05f, -0.63f)
            close()
            moveTo(19f, 12f)
            curveToRelative(0f, 0.94f, -0.2f, 1.82f, -0.54f, 2.64f)
            lineToRelative(1.51f, 1.51f)
            curveTo(20.63f, 14.91f, 21f, 13.5f, 21f, 12f)
            curveToRelative(0f, -4.28f, -2.99f, -7.86f, -7f, -8.77f)
            verticalLineToRelative(2.06f)
            curveToRelative(2.89f, 0.86f, 5f, 3.54f, 5f, 6.71f)
            close()
            moveTo(4.27f, 3f)
            lineTo(3f, 4.27f)
            lineTo(7.73f, 9f)
            lineTo(3f, 9f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(4f)
            lineToRelative(5f, 5f)
            verticalLineToRelative(-6.73f)
            lineToRelative(4.25f, 4.25f)
            curveToRelative(-0.67f, 0.52f, -1.42f, 0.93f, -2.25f, 1.18f)
            verticalLineToRelative(2.06f)
            curveToRelative(1.38f, -0.31f, 2.63f, -0.95f, 3.69f, -1.81f)
            lineTo(19.73f, 21f)
            lineTo(21f, 19.73f)
            lineToRelative(-9f, -9f)
            lineTo(4.27f, 3f)
            close()
            moveTo(12f, 4f)
            lineTo(9.91f, 6.09f)
            lineTo(12f, 8.18f)
            lineTo(12f, 4f)
            close()
        }
    }.also { _am_VolumeOff = it }

private var _am_VolumeUp: ImageVector? = null
val Icons.AutoMirrored.Filled.VolumeUp: ImageVector
    get() = _am_VolumeUp ?: materialIconVector(
        name = "AutoMirrored.Filled.VolumeUp", autoMirror = true,
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(3f, 9f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(4f)
            lineToRelative(5f, 5f)
            lineTo(12f, 4f)
            lineTo(7f, 9f)
            lineTo(3f, 9f)
            close()
            moveTo(16.5f, 12f)
            curveToRelative(0f, -1.77f, -1.02f, -3.29f, -2.5f, -4.03f)
            verticalLineToRelative(8.05f)
            curveToRelative(1.48f, -0.73f, 2.5f, -2.25f, 2.5f, -4.02f)
            close()
            moveTo(14f, 3.23f)
            verticalLineToRelative(2.06f)
            curveToRelative(2.89f, 0.86f, 5f, 3.54f, 5f, 6.71f)
            reflectiveCurveToRelative(-2.11f, 5.85f, -5f, 6.71f)
            verticalLineToRelative(2.06f)
            curveToRelative(4.01f, -0.91f, 7f, -4.49f, 7f, -8.77f)
            reflectiveCurveToRelative(-2.99f, -7.86f, -7f, -8.77f)
            close()
        }
    }.also { _am_VolumeUp = it }

private var _f_Alarm: ImageVector? = null
val Icons.Filled.Alarm: ImageVector
    get() = _f_Alarm ?: materialIconVector(
        name = "Filled.Alarm",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(22f, 5.72f)
            lineToRelative(-4.6f, -3.86f)
            lineToRelative(-1.29f, 1.53f)
            lineToRelative(4.6f, 3.86f)
            lineTo(22f, 5.72f)
            close()
            moveTo(7.88f, 3.39f)
            lineTo(6.6f, 1.86f)
            lineTo(2f, 5.71f)
            lineToRelative(1.29f, 1.53f)
            lineToRelative(4.59f, -3.85f)
            close()
            moveTo(12.5f, 8f)
            lineTo(11f, 8f)
            verticalLineToRelative(6f)
            lineToRelative(4.75f, 2.85f)
            lineToRelative(0.75f, -1.23f)
            lineToRelative(-4f, -2.37f)
            lineTo(12.5f, 8f)
            close()
            moveTo(12f, 4f)
            curveToRelative(-4.97f, 0f, -9f, 4.03f, -9f, 9f)
            reflectiveCurveToRelative(4.02f, 9f, 9f, 9f)
            curveToRelative(4.97f, 0f, 9f, -4.03f, 9f, -9f)
            reflectiveCurveToRelative(-4.03f, -9f, -9f, -9f)
            close()
            moveTo(12f, 20f)
            curveToRelative(-3.87f, 0f, -7f, -3.13f, -7f, -7f)
            reflectiveCurveToRelative(3.13f, -7f, 7f, -7f)
            reflectiveCurveToRelative(7f, 3.13f, 7f, 7f)
            reflectiveCurveToRelative(-3.13f, 7f, -7f, 7f)
            close()
        }
    }.also { _f_Alarm = it }

private var _f_Album: ImageVector? = null
val Icons.Filled.Album: ImageVector
    get() = _f_Album ?: materialIconVector(
        name = "Filled.Album",
    ) {
        path(fill = SolidColor(Color.Black)) {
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
    }.also { _f_Album = it }

private var _f_ArrowDownward: ImageVector? = null
val Icons.Filled.ArrowDownward: ImageVector
    get() = _f_ArrowDownward ?: materialIconVector(
        name = "Filled.ArrowDownward",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(20f, 12f)
            lineToRelative(-1.41f, -1.41f)
            lineTo(13f, 16.17f)
            verticalLineTo(4f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(12.17f)
            lineToRelative(-5.58f, -5.59f)
            lineTo(4f, 12f)
            lineToRelative(8f, 8f)
            lineToRelative(8f, -8f)
            close()
        }
    }.also { _f_ArrowDownward = it }

private var _f_ArrowUpward: ImageVector? = null
val Icons.Filled.ArrowUpward: ImageVector
    get() = _f_ArrowUpward ?: materialIconVector(
        name = "Filled.ArrowUpward",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(4f, 12f)
            lineToRelative(1.41f, 1.41f)
            lineTo(11f, 7.83f)
            verticalLineTo(20f)
            horizontalLineToRelative(2f)
            verticalLineTo(7.83f)
            lineToRelative(5.58f, 5.59f)
            lineTo(20f, 12f)
            lineToRelative(-8f, -8f)
            lineToRelative(-8f, 8f)
            close()
        }
    }.also { _f_ArrowUpward = it }

private var _f_Backup: ImageVector? = null
val Icons.Filled.Backup: ImageVector
    get() = _f_Backup ?: materialIconVector(
        name = "Filled.Backup",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(19.35f, 10.04f)
            curveTo(18.67f, 6.59f, 15.64f, 4f, 12f, 4f)
            curveTo(9.11f, 4f, 6.6f, 5.64f, 5.35f, 8.04f)
            curveTo(2.34f, 8.36f, 0f, 10.91f, 0f, 14f)
            curveToRelative(0f, 3.31f, 2.69f, 6f, 6f, 6f)
            horizontalLineToRelative(13f)
            curveToRelative(2.76f, 0f, 5f, -2.24f, 5f, -5f)
            curveToRelative(0f, -2.64f, -2.05f, -4.78f, -4.65f, -4.96f)
            close()
            moveTo(14f, 13f)
            verticalLineToRelative(4f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(-4f)
            horizontalLineTo(7f)
            lineToRelative(5f, -5f)
            lineToRelative(5f, 5f)
            horizontalLineToRelative(-3f)
            close()
        }
    }.also { _f_Backup = it }

private var _f_BarChart: ImageVector? = null
val Icons.Filled.BarChart: ImageVector
    get() = _f_BarChart ?: materialIconVector(
        name = "Filled.BarChart",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(4f, 9f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(11f)
            horizontalLineToRelative(-4f)
            close()
        }
        path(fill = SolidColor(Color.Black)) {
            moveTo(16f, 13f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(7f)
            horizontalLineToRelative(-4f)
            close()
        }
        path(fill = SolidColor(Color.Black)) {
            moveTo(10f, 4f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(16f)
            horizontalLineToRelative(-4f)
            close()
        }
    }.also { _f_BarChart = it }

private var _f_BatteryChargingFull: ImageVector? = null
val Icons.Filled.BatteryChargingFull: ImageVector
    get() = _f_BatteryChargingFull ?: materialIconVector(
        name = "Filled.BatteryChargingFull",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(15.67f, 4f)
            horizontalLineTo(14f)
            verticalLineTo(2f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(2f)
            horizontalLineTo(8.33f)
            curveTo(7.6f, 4f, 7f, 4.6f, 7f, 5.33f)
            verticalLineToRelative(15.33f)
            curveTo(7f, 21.4f, 7.6f, 22f, 8.33f, 22f)
            horizontalLineToRelative(7.33f)
            curveToRelative(0.74f, 0f, 1.34f, -0.6f, 1.34f, -1.33f)
            verticalLineTo(5.33f)
            curveTo(17f, 4.6f, 16.4f, 4f, 15.67f, 4f)
            close()
            moveTo(11f, 20f)
            verticalLineToRelative(-5.5f)
            horizontalLineTo(9f)
            lineTo(13f, 7f)
            verticalLineToRelative(5.5f)
            horizontalLineToRelative(2f)
            lineTo(11f, 20f)
            close()
        }
    }.also { _f_BatteryChargingFull = it }

private var _f_Bedtime: ImageVector? = null
val Icons.Filled.Bedtime: ImageVector
    get() = _f_Bedtime ?: materialIconVector(
        name = "Filled.Bedtime",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12.34f, 2.02f)
            curveTo(6.59f, 1.82f, 2f, 6.42f, 2f, 12f)
            curveToRelative(0f, 5.52f, 4.48f, 10f, 10f, 10f)
            curveToRelative(3.71f, 0f, 6.93f, -2.02f, 8.66f, -5.02f)
            curveTo(13.15f, 16.73f, 8.57f, 8.55f, 12.34f, 2.02f)
            close()
        }
    }.also { _f_Bedtime = it }

private var _f_CalendarMonth: ImageVector? = null
val Icons.Filled.CalendarMonth: ImageVector
    get() = _f_CalendarMonth ?: materialIconVector(
        name = "Filled.CalendarMonth",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(19f, 4f)
            horizontalLineToRelative(-1f)
            verticalLineTo(2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            horizontalLineTo(8f)
            verticalLineTo(2f)
            horizontalLineTo(6f)
            verticalLineToRelative(2f)
            horizontalLineTo(5f)
            curveTo(3.89f, 4f, 3.01f, 4.9f, 3.01f, 6f)
            lineTo(3f, 20f)
            curveToRelative(0f, 1.1f, 0.89f, 2f, 2f, 2f)
            horizontalLineToRelative(14f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(6f)
            curveTo(21f, 4.9f, 20.1f, 4f, 19f, 4f)
            close()
            moveTo(19f, 20f)
            horizontalLineTo(5f)
            verticalLineTo(10f)
            horizontalLineToRelative(14f)
            verticalLineTo(20f)
            close()
            moveTo(9f, 14f)
            horizontalLineTo(7f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            verticalLineTo(14f)
            close()
            moveTo(13f, 14f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            verticalLineTo(14f)
            close()
            moveTo(17f, 14f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            verticalLineTo(14f)
            close()
            moveTo(9f, 18f)
            horizontalLineTo(7f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            verticalLineTo(18f)
            close()
            moveTo(13f, 18f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            verticalLineTo(18f)
            close()
            moveTo(17f, 18f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            verticalLineTo(18f)
            close()
        }
    }.also { _f_CalendarMonth = it }

private var _f_Checklist: ImageVector? = null
val Icons.Filled.Checklist: ImageVector
    get() = _f_Checklist ?: materialIconVector(
        name = "Filled.Checklist",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(22f, 7f)
            horizontalLineToRelative(-9f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(9f)
            verticalLineTo(7f)
            close()
            moveTo(22f, 15f)
            horizontalLineToRelative(-9f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(9f)
            verticalLineTo(15f)
            close()
            moveTo(5.54f, 11f)
            lineTo(2f, 7.46f)
            lineToRelative(1.41f, -1.41f)
            lineToRelative(2.12f, 2.12f)
            lineToRelative(4.24f, -4.24f)
            lineToRelative(1.41f, 1.41f)
            lineTo(5.54f, 11f)
            close()
            moveTo(5.54f, 19f)
            lineTo(2f, 15.46f)
            lineToRelative(1.41f, -1.41f)
            lineToRelative(2.12f, 2.12f)
            lineToRelative(4.24f, -4.24f)
            lineToRelative(1.41f, 1.41f)
            lineTo(5.54f, 19f)
            close()
        }
    }.also { _f_Checklist = it }

private var _f_Checkroom: ImageVector? = null
val Icons.Filled.Checkroom: ImageVector
    get() = _f_Checkroom ?: materialIconVector(
        name = "Filled.Checkroom",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(21.6f, 18.2f)
            lineTo(13f, 11.75f)
            verticalLineToRelative(-0.91f)
            curveToRelative(1.65f, -0.49f, 2.8f, -2.17f, 2.43f, -4.05f)
            curveToRelative(-0.26f, -1.31f, -1.3f, -2.4f, -2.61f, -2.7f)
            curveTo(10.54f, 3.57f, 8.5f, 5.3f, 8.5f, 7.5f)
            horizontalLineToRelative(2f)
            curveTo(10.5f, 6.67f, 11.17f, 6f, 12f, 6f)
            reflectiveCurveToRelative(1.5f, 0.67f, 1.5f, 1.5f)
            curveToRelative(0f, 0.84f, -0.69f, 1.52f, -1.53f, 1.5f)
            curveTo(11.43f, 8.99f, 11f, 9.45f, 11f, 9.99f)
            verticalLineToRelative(1.76f)
            lineTo(2.4f, 18.2f)
            curveTo(1.63f, 18.78f, 2.04f, 20f, 3f, 20f)
            horizontalLineToRelative(9f)
            horizontalLineToRelative(9f)
            curveTo(21.96f, 20f, 22.37f, 18.78f, 21.6f, 18.2f)
            close()
            moveTo(6f, 18f)
            lineToRelative(6f, -4.5f)
            lineToRelative(6f, 4.5f)
            horizontalLineTo(6f)
            close()
        }
    }.also { _f_Checkroom = it }

private var _f_DarkMode: ImageVector? = null
val Icons.Filled.DarkMode: ImageVector
    get() = _f_DarkMode ?: materialIconVector(
        name = "Filled.DarkMode",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 3f)
            curveToRelative(-4.97f, 0f, -9f, 4.03f, -9f, 9f)
            reflectiveCurveToRelative(4.03f, 9f, 9f, 9f)
            reflectiveCurveToRelative(9f, -4.03f, 9f, -9f)
            curveToRelative(0f, -0.46f, -0.04f, -0.92f, -0.1f, -1.36f)
            curveToRelative(-0.98f, 1.37f, -2.58f, 2.26f, -4.4f, 2.26f)
            curveToRelative(-2.98f, 0f, -5.4f, -2.42f, -5.4f, -5.4f)
            curveToRelative(0f, -1.81f, 0.89f, -3.42f, 2.26f, -4.4f)
            curveTo(12.92f, 3.04f, 12.46f, 3f, 12f, 3f)
            lineTo(12f, 3f)
            close()
        }
    }.also { _f_DarkMode = it }

private var _f_DragHandle: ImageVector? = null
val Icons.Filled.DragHandle: ImageVector
    get() = _f_DragHandle ?: materialIconVector(
        name = "Filled.DragHandle",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(20f, 9f)
            horizontalLineTo(4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(16f)
            verticalLineTo(9f)
            close()
            moveTo(4f, 15f)
            horizontalLineToRelative(16f)
            verticalLineToRelative(-2f)
            horizontalLineTo(4f)
            verticalLineTo(15f)
            close()
        }
    }.also { _f_DragHandle = it }

private var _f_EmojiEvents: ImageVector? = null
val Icons.Filled.EmojiEvents: ImageVector
    get() = _f_EmojiEvents ?: materialIconVector(
        name = "Filled.EmojiEvents",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(19f, 5f)
            horizontalLineToRelative(-2f)
            verticalLineTo(3f)
            horizontalLineTo(7f)
            verticalLineToRelative(2f)
            horizontalLineTo(5f)
            curveTo(3.9f, 5f, 3f, 5.9f, 3f, 7f)
            verticalLineToRelative(1f)
            curveToRelative(0f, 2.55f, 1.92f, 4.63f, 4.39f, 4.94f)
            curveToRelative(0.63f, 1.5f, 1.98f, 2.63f, 3.61f, 2.96f)
            verticalLineTo(19f)
            horizontalLineTo(7f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(10f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(-3.1f)
            curveToRelative(1.63f, -0.33f, 2.98f, -1.46f, 3.61f, -2.96f)
            curveTo(19.08f, 12.63f, 21f, 10.55f, 21f, 8f)
            verticalLineTo(7f)
            curveTo(21f, 5.9f, 20.1f, 5f, 19f, 5f)
            close()
            moveTo(5f, 8f)
            verticalLineTo(7f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(3.82f)
            curveTo(5.84f, 10.4f, 5f, 9.3f, 5f, 8f)
            close()
            moveTo(19f, 8f)
            curveToRelative(0f, 1.3f, -0.84f, 2.4f, -2f, 2.82f)
            verticalLineTo(7f)
            horizontalLineToRelative(2f)
            verticalLineTo(8f)
            close()
        }
    }.also { _f_EmojiEvents = it }

private var _f_Equalizer: ImageVector? = null
val Icons.Filled.Equalizer: ImageVector
    get() = _f_Equalizer ?: materialIconVector(
        name = "Filled.Equalizer",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(10f, 20f)
            horizontalLineToRelative(4f)
            lineTo(14f, 4f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(16f)
            close()
            moveTo(4f, 20f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-8f)
            lineTo(4f, 12f)
            verticalLineToRelative(8f)
            close()
            moveTo(16f, 9f)
            verticalLineToRelative(11f)
            horizontalLineToRelative(4f)
            lineTo(20f, 9f)
            horizontalLineToRelative(-4f)
            close()
        }
    }.also { _f_Equalizer = it }

private var _f_ErrorOutline: ImageVector? = null
val Icons.Filled.ErrorOutline: ImageVector
    get() = _f_ErrorOutline ?: materialIconVector(
        name = "Filled.ErrorOutline",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(11f, 15f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-2f)
            close()
            moveTo(11f, 7f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(-2f)
            close()
            moveTo(11.99f, 2f)
            curveTo(6.47f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.47f, 10f, 9.99f, 10f)
            curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
            reflectiveCurveTo(17.52f, 2f, 11.99f, 2f)
            close()
            moveTo(12f, 20f)
            curveToRelative(-4.42f, 0f, -8f, -3.58f, -8f, -8f)
            reflectiveCurveToRelative(3.58f, -8f, 8f, -8f)
            reflectiveCurveToRelative(8f, 3.58f, 8f, 8f)
            reflectiveCurveToRelative(-3.58f, 8f, -8f, 8f)
            close()
        }
    }.also { _f_ErrorOutline = it }

private var _f_Explore: ImageVector? = null
val Icons.Filled.Explore: ImageVector
    get() = _f_Explore ?: materialIconVector(
        name = "Filled.Explore",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 10.9f)
            curveToRelative(-0.61f, 0f, -1.1f, 0.49f, -1.1f, 1.1f)
            reflectiveCurveToRelative(0.49f, 1.1f, 1.1f, 1.1f)
            curveToRelative(0.61f, 0f, 1.1f, -0.49f, 1.1f, -1.1f)
            reflectiveCurveToRelative(-0.49f, -1.1f, -1.1f, -1.1f)
            close()
            moveTo(12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
            reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
            reflectiveCurveTo(17.52f, 2f, 12f, 2f)
            close()
            moveTo(14.19f, 14.19f)
            lineTo(6f, 18f)
            lineToRelative(3.81f, -8.19f)
            lineTo(18f, 6f)
            lineToRelative(-3.81f, 8.19f)
            close()
        }
    }.also { _f_Explore = it }

private var _f_Folder: ImageVector? = null
val Icons.Filled.Folder: ImageVector
    get() = _f_Folder ?: materialIconVector(
        name = "Filled.Folder",
    ) {
        path(fill = SolidColor(Color.Black)) {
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
    }.also { _f_Folder = it }

private var _f_FolderOff: ImageVector? = null
val Icons.Filled.FolderOff: ImageVector
    get() = _f_FolderOff ?: materialIconVector(
        name = "Filled.FolderOff",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(20f, 6f)
            horizontalLineToRelative(-8f)
            lineToRelative(-2f, -2f)
            horizontalLineTo(6.83f)
            lineToRelative(14.93f, 14.93f)
            curveTo(21.91f, 18.65f, 22f, 18.34f, 22f, 18f)
            verticalLineTo(8f)
            curveTo(22f, 6.9f, 21.1f, 6f, 20f, 6f)
            close()
        }
        path(fill = SolidColor(Color.Black)) {
            moveTo(2.1f, 2.1f)
            lineTo(0.69f, 3.51f)
            lineToRelative(1.56f, 1.56f)
            curveTo(2.1f, 5.35f, 2.01f, 5.66f, 2.01f, 6f)
            lineTo(2f, 18f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(13.17f)
            lineToRelative(3.31f, 3.31f)
            lineToRelative(1.41f, -1.41f)
            lineTo(2.1f, 2.1f)
            close()
        }
    }.also { _f_FolderOff = it }

private var _f_Forward10: ImageVector? = null
val Icons.Filled.Forward10: ImageVector
    get() = _f_Forward10 ?: materialIconVector(
        name = "Filled.Forward10",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(18f, 13f)
            curveToRelative(0f, 3.31f, -2.69f, 6f, -6f, 6f)
            reflectiveCurveToRelative(-6f, -2.69f, -6f, -6f)
            reflectiveCurveToRelative(2.69f, -6f, 6f, -6f)
            verticalLineToRelative(4f)
            lineToRelative(5f, -5f)
            lineToRelative(-5f, -5f)
            verticalLineToRelative(4f)
            curveToRelative(-4.42f, 0f, -8f, 3.58f, -8f, 8f)
            curveToRelative(0f, 4.42f, 3.58f, 8f, 8f, 8f)
            reflectiveCurveToRelative(8f, -3.58f, 8f, -8f)
            horizontalLineTo(18f)
            close()
        }
        path(fill = SolidColor(Color.Black)) {
            moveTo(10.86f, 15.94f)
            lineToRelative(0f, -4.27f)
            lineToRelative(-0.09f, 0f)
            lineToRelative(-1.77f, 0.63f)
            lineToRelative(0f, 0.69f)
            lineToRelative(1.01f, -0.31f)
            lineToRelative(0f, 3.26f)
            close()
        }
        path(fill = SolidColor(Color.Black)) {
            moveTo(12.25f, 13.44f)
            verticalLineToRelative(0.74f)
            curveToRelative(0f, 1.9f, 1.31f, 1.82f, 1.44f, 1.82f)
            curveToRelative(0.14f, 0f, 1.44f, 0.09f, 1.44f, -1.82f)
            verticalLineToRelative(-0.74f)
            curveToRelative(0f, -1.9f, -1.31f, -1.82f, -1.44f, -1.82f)
            curveTo(13.55f, 11.62f, 12.25f, 11.53f, 12.25f, 13.44f)
            close()
            moveTo(14.29f, 13.32f)
            verticalLineToRelative(0.97f)
            curveToRelative(0f, 0.77f, -0.21f, 1.03f, -0.59f, 1.03f)
            curveToRelative(-0.38f, 0f, -0.6f, -0.26f, -0.6f, -1.03f)
            verticalLineToRelative(-0.97f)
            curveToRelative(0f, -0.75f, 0.22f, -1.01f, 0.59f, -1.01f)
            curveTo(14.07f, 12.3f, 14.29f, 12.57f, 14.29f, 13.32f)
            close()
        }
    }.also { _f_Forward10 = it }

private var _f_History: ImageVector? = null
val Icons.Filled.History: ImageVector
    get() = _f_History ?: materialIconVector(
        name = "Filled.History",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(13f, 3f)
            curveToRelative(-4.97f, 0f, -9f, 4.03f, -9f, 9f)
            lineTo(1f, 12f)
            lineToRelative(3.89f, 3.89f)
            lineToRelative(0.07f, 0.14f)
            lineTo(9f, 12f)
            lineTo(6f, 12f)
            curveToRelative(0f, -3.87f, 3.13f, -7f, 7f, -7f)
            reflectiveCurveToRelative(7f, 3.13f, 7f, 7f)
            reflectiveCurveToRelative(-3.13f, 7f, -7f, 7f)
            curveToRelative(-1.93f, 0f, -3.68f, -0.79f, -4.94f, -2.06f)
            lineToRelative(-1.42f, 1.42f)
            curveTo(8.27f, 19.99f, 10.51f, 21f, 13f, 21f)
            curveToRelative(4.97f, 0f, 9f, -4.03f, 9f, -9f)
            reflectiveCurveToRelative(-4.03f, -9f, -9f, -9f)
            close()
            moveTo(12f, 8f)
            verticalLineToRelative(5f)
            lineToRelative(4.28f, 2.54f)
            lineToRelative(0.72f, -1.21f)
            lineToRelative(-3.5f, -2.08f)
            lineTo(13.5f, 8f)
            lineTo(12f, 8f)
            close()
        }
    }.also { _f_History = it }

private var _f_Image: ImageVector? = null
val Icons.Filled.Image: ImageVector
    get() = _f_Image ?: materialIconVector(
        name = "Filled.Image",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(21f, 19f)
            verticalLineTo(5f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            horizontalLineTo(5f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(14f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(14f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            close()
            moveTo(8.5f, 13.5f)
            lineToRelative(2.5f, 3.01f)
            lineTo(14.5f, 12f)
            lineToRelative(4.5f, 6f)
            horizontalLineTo(5f)
            lineToRelative(3.5f, -4.5f)
            close()
        }
    }.also { _f_Image = it }

private var _f_LibraryMusic: ImageVector? = null
val Icons.Filled.LibraryMusic: ImageVector
    get() = _f_LibraryMusic ?: materialIconVector(
        name = "Filled.LibraryMusic",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(20f, 2f)
            lineTo(8f, 2f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(12f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(12f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(22f, 4f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(18f, 7f)
            horizontalLineToRelative(-3f)
            verticalLineToRelative(5.5f)
            curveToRelative(0f, 1.38f, -1.12f, 2.5f, -2.5f, 2.5f)
            reflectiveCurveTo(10f, 13.88f, 10f, 12.5f)
            reflectiveCurveToRelative(1.12f, -2.5f, 2.5f, -2.5f)
            curveToRelative(0.57f, 0f, 1.08f, 0.19f, 1.5f, 0.51f)
            lineTo(14f, 5f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(2f)
            close()
            moveTo(4f, 6f)
            lineTo(2f, 6f)
            verticalLineToRelative(14f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(-2f)
            lineTo(4f, 20f)
            lineTo(4f, 6f)
            close()
        }
    }.also { _f_LibraryMusic = it }

private var _f_LightMode: ImageVector? = null
val Icons.Filled.LightMode: ImageVector
    get() = _f_LightMode ?: materialIconVector(
        name = "Filled.LightMode",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 7f)
            curveToRelative(-2.76f, 0f, -5f, 2.24f, -5f, 5f)
            reflectiveCurveToRelative(2.24f, 5f, 5f, 5f)
            reflectiveCurveToRelative(5f, -2.24f, 5f, -5f)
            reflectiveCurveTo(14.76f, 7f, 12f, 7f)
            lineTo(12f, 7f)
            close()
            moveTo(2f, 13f)
            lineToRelative(2f, 0f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            lineToRelative(-2f, 0f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            reflectiveCurveTo(1.45f, 13f, 2f, 13f)
            close()
            moveTo(20f, 13f)
            lineToRelative(2f, 0f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            lineToRelative(-2f, 0f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            reflectiveCurveTo(19.45f, 13f, 20f, 13f)
            close()
            moveTo(11f, 2f)
            verticalLineToRelative(2f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
            verticalLineTo(2f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            reflectiveCurveTo(11f, 1.45f, 11f, 2f)
            close()
            moveTo(11f, 20f)
            verticalLineToRelative(2f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
            verticalLineToRelative(-2f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            curveTo(11.45f, 19f, 11f, 19.45f, 11f, 20f)
            close()
            moveTo(5.99f, 4.58f)
            curveToRelative(-0.39f, -0.39f, -1.03f, -0.39f, -1.41f, 0f)
            curveToRelative(-0.39f, 0.39f, -0.39f, 1.03f, 0f, 1.41f)
            lineToRelative(1.06f, 1.06f)
            curveToRelative(0.39f, 0.39f, 1.03f, 0.39f, 1.41f, 0f)
            reflectiveCurveToRelative(0.39f, -1.03f, 0f, -1.41f)
            lineTo(5.99f, 4.58f)
            close()
            moveTo(18.36f, 16.95f)
            curveToRelative(-0.39f, -0.39f, -1.03f, -0.39f, -1.41f, 0f)
            curveToRelative(-0.39f, 0.39f, -0.39f, 1.03f, 0f, 1.41f)
            lineToRelative(1.06f, 1.06f)
            curveToRelative(0.39f, 0.39f, 1.03f, 0.39f, 1.41f, 0f)
            curveToRelative(0.39f, -0.39f, 0.39f, -1.03f, 0f, -1.41f)
            lineTo(18.36f, 16.95f)
            close()
            moveTo(19.42f, 5.99f)
            curveToRelative(0.39f, -0.39f, 0.39f, -1.03f, 0f, -1.41f)
            curveToRelative(-0.39f, -0.39f, -1.03f, -0.39f, -1.41f, 0f)
            lineToRelative(-1.06f, 1.06f)
            curveToRelative(-0.39f, 0.39f, -0.39f, 1.03f, 0f, 1.41f)
            reflectiveCurveToRelative(1.03f, 0.39f, 1.41f, 0f)
            lineTo(19.42f, 5.99f)
            close()
            moveTo(7.05f, 18.36f)
            curveToRelative(0.39f, -0.39f, 0.39f, -1.03f, 0f, -1.41f)
            curveToRelative(-0.39f, -0.39f, -1.03f, -0.39f, -1.41f, 0f)
            lineToRelative(-1.06f, 1.06f)
            curveToRelative(-0.39f, 0.39f, -0.39f, 1.03f, 0f, 1.41f)
            reflectiveCurveToRelative(1.03f, 0.39f, 1.41f, 0f)
            lineTo(7.05f, 18.36f)
            close()
        }
    }.also { _f_LightMode = it }

private var _f_Link: ImageVector? = null
val Icons.Filled.Link: ImageVector
    get() = _f_Link ?: materialIconVector(
        name = "Filled.Link",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(3.9f, 12f)
            curveToRelative(0f, -1.71f, 1.39f, -3.1f, 3.1f, -3.1f)
            horizontalLineToRelative(4f)
            lineTo(11f, 7f)
            lineTo(7f, 7f)
            curveToRelative(-2.76f, 0f, -5f, 2.24f, -5f, 5f)
            reflectiveCurveToRelative(2.24f, 5f, 5f, 5f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-1.9f)
            lineTo(7f, 15.1f)
            curveToRelative(-1.71f, 0f, -3.1f, -1.39f, -3.1f, -3.1f)
            close()
            moveTo(8f, 13f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(-2f)
            lineTo(8f, 11f)
            verticalLineToRelative(2f)
            close()
            moveTo(17f, 7f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(1.9f)
            horizontalLineToRelative(4f)
            curveToRelative(1.71f, 0f, 3.1f, 1.39f, 3.1f, 3.1f)
            reflectiveCurveToRelative(-1.39f, 3.1f, -3.1f, 3.1f)
            horizontalLineToRelative(-4f)
            lineTo(13f, 17f)
            horizontalLineToRelative(4f)
            curveToRelative(2.76f, 0f, 5f, -2.24f, 5f, -5f)
            reflectiveCurveToRelative(-2.24f, -5f, -5f, -5f)
            close()
        }
    }.also { _f_Link = it }

private var _f_Lyrics: ImageVector? = null
val Icons.Filled.Lyrics: ImageVector
    get() = _f_Lyrics ?: materialIconVector(
        name = "Filled.Lyrics",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(14f, 9f)
            curveToRelative(0f, -2.04f, 1.24f, -3.79f, 3f, -4.57f)
            verticalLineTo(4f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            horizontalLineTo(4f)
            curveTo(2.9f, 2f, 2.01f, 2.9f, 2.01f, 4f)
            lineTo(2f, 22f)
            lineToRelative(4f, -4f)
            horizontalLineToRelative(9f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineToRelative(-2.42f)
            curveTo(15.24f, 12.8f, 14f, 11.05f, 14f, 9f)
            close()
            moveTo(10f, 14f)
            horizontalLineTo(6f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(4f)
            verticalLineTo(14f)
            close()
            moveTo(13f, 11f)
            horizontalLineTo(6f)
            verticalLineTo(9f)
            horizontalLineToRelative(7f)
            verticalLineTo(11f)
            close()
            moveTo(13f, 8f)
            horizontalLineTo(6f)
            verticalLineTo(6f)
            horizontalLineToRelative(7f)
            verticalLineTo(8f)
            close()
        }
        path(fill = SolidColor(Color.Black)) {
            moveTo(20f, 6.18f)
            curveTo(19.69f, 6.07f, 19.35f, 6f, 19f, 6f)
            curveToRelative(-1.66f, 0f, -3f, 1.34f, -3f, 3f)
            curveToRelative(0f, 1.66f, 1.34f, 3f, 3f, 3f)
            reflectiveCurveToRelative(3f, -1.34f, 3f, -3f)
            verticalLineTo(3f)
            horizontalLineToRelative(2f)
            verticalLineTo(1f)
            horizontalLineToRelative(-4f)
            verticalLineTo(6.18f)
            close()
        }
    }.also { _f_Lyrics = it }

private var _f_MusicNote: ImageVector? = null
val Icons.Filled.MusicNote: ImageVector
    get() = _f_MusicNote ?: materialIconVector(
        name = "Filled.MusicNote",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 3f)
            verticalLineToRelative(10.55f)
            curveToRelative(-0.59f, -0.34f, -1.27f, -0.55f, -2f, -0.55f)
            curveToRelative(-2.21f, 0f, -4f, 1.79f, -4f, 4f)
            reflectiveCurveToRelative(1.79f, 4f, 4f, 4f)
            reflectiveCurveToRelative(4f, -1.79f, 4f, -4f)
            verticalLineTo(7f)
            horizontalLineToRelative(4f)
            verticalLineTo(3f)
            horizontalLineToRelative(-6f)
            close()
        }
    }.also { _f_MusicNote = it }

private var _f_NewReleases: ImageVector? = null
val Icons.Filled.NewReleases: ImageVector
    get() = _f_NewReleases ?: materialIconVector(
        name = "Filled.NewReleases",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(23f, 12f)
            lineToRelative(-2.44f, -2.78f)
            lineToRelative(0.34f, -3.68f)
            lineToRelative(-3.61f, -0.82f)
            lineToRelative(-1.89f, -3.18f)
            lineTo(12f, 3f)
            lineTo(8.6f, 1.54f)
            lineTo(6.71f, 4.72f)
            lineToRelative(-3.61f, 0.81f)
            lineToRelative(0.34f, 3.68f)
            lineTo(1f, 12f)
            lineToRelative(2.44f, 2.78f)
            lineToRelative(-0.34f, 3.69f)
            lineToRelative(3.61f, 0.82f)
            lineToRelative(1.89f, 3.18f)
            lineTo(12f, 21f)
            lineToRelative(3.4f, 1.46f)
            lineToRelative(1.89f, -3.18f)
            lineToRelative(3.61f, -0.82f)
            lineToRelative(-0.34f, -3.68f)
            lineTo(23f, 12f)
            close()
            moveTo(13f, 17f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            close()
            moveTo(13f, 13f)
            horizontalLineToRelative(-2f)
            lineTo(11f, 7f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(6f)
            close()
        }
    }.also { _f_NewReleases = it }

private var _f_NightsStay: ImageVector? = null
val Icons.Filled.NightsStay: ImageVector
    get() = _f_NightsStay ?: materialIconVector(
        name = "Filled.NightsStay",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(11.1f, 12.08f)
            curveTo(8.77f, 7.57f, 10.6f, 3.6f, 11.63f, 2.01f)
            curveTo(6.27f, 2.2f, 1.98f, 6.59f, 1.98f, 12f)
            curveToRelative(0f, 0.14f, 0.02f, 0.28f, 0.02f, 0.42f)
            curveTo(2.62f, 12.15f, 3.29f, 12f, 4f, 12f)
            curveToRelative(1.66f, 0f, 3.18f, 0.83f, 4.1f, 2.15f)
            curveTo(9.77f, 14.63f, 11f, 16.17f, 11f, 18f)
            curveToRelative(0f, 1.52f, -0.87f, 2.83f, -2.12f, 3.51f)
            curveToRelative(0.98f, 0.32f, 2.03f, 0.5f, 3.11f, 0.5f)
            curveToRelative(3.5f, 0f, 6.58f, -1.8f, 8.37f, -4.52f)
            curveTo(18f, 17.72f, 13.38f, 16.52f, 11.1f, 12.08f)
            close()
        }
        path(fill = SolidColor(Color.Black)) {
            moveTo(7f, 16f)
            lineToRelative(-0.18f, 0f)
            curveTo(6.4f, 14.84f, 5.3f, 14f, 4f, 14f)
            curveToRelative(-1.66f, 0f, -3f, 1.34f, -3f, 3f)
            reflectiveCurveToRelative(1.34f, 3f, 3f, 3f)
            curveToRelative(0.62f, 0f, 2.49f, 0f, 3f, 0f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            curveTo(9f, 16.9f, 8.1f, 16f, 7f, 16f)
            close()
        }
    }.also { _f_NightsStay = it }

private var _f_NotificationsActive: ImageVector? = null
val Icons.Filled.NotificationsActive: ImageVector
    get() = _f_NotificationsActive ?: materialIconVector(
        name = "Filled.NotificationsActive",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(7.58f, 4.08f)
            lineTo(6.15f, 2.65f)
            curveTo(3.75f, 4.48f, 2.17f, 7.3f, 2.03f, 10.5f)
            horizontalLineToRelative(2f)
            curveToRelative(0.15f, -2.65f, 1.51f, -4.97f, 3.55f, -6.42f)
            close()
            moveTo(19.97f, 10.5f)
            horizontalLineToRelative(2f)
            curveToRelative(-0.15f, -3.2f, -1.73f, -6.02f, -4.12f, -7.85f)
            lineToRelative(-1.42f, 1.43f)
            curveToRelative(2.02f, 1.45f, 3.39f, 3.77f, 3.54f, 6.42f)
            close()
            moveTo(18f, 11f)
            curveToRelative(0f, -3.07f, -1.64f, -5.64f, -4.5f, -6.32f)
            lineTo(13.5f, 4f)
            curveToRelative(0f, -0.83f, -0.67f, -1.5f, -1.5f, -1.5f)
            reflectiveCurveToRelative(-1.5f, 0.67f, -1.5f, 1.5f)
            verticalLineToRelative(0.68f)
            curveTo(7.63f, 5.36f, 6f, 7.92f, 6f, 11f)
            verticalLineToRelative(5f)
            lineToRelative(-2f, 2f)
            verticalLineToRelative(1f)
            horizontalLineToRelative(16f)
            verticalLineToRelative(-1f)
            lineToRelative(-2f, -2f)
            verticalLineToRelative(-5f)
            close()
            moveTo(12f, 22f)
            curveToRelative(0.14f, 0f, 0.27f, -0.01f, 0.4f, -0.04f)
            curveToRelative(0.65f, -0.14f, 1.18f, -0.58f, 1.44f, -1.18f)
            curveToRelative(0.1f, -0.24f, 0.15f, -0.5f, 0.15f, -0.78f)
            horizontalLineToRelative(-4f)
            curveToRelative(0.01f, 1.1f, 0.9f, 2f, 2.01f, 2f)
            close()
        }
    }.also { _f_NotificationsActive = it }

private var _f_Palette: ImageVector? = null
val Icons.Filled.Palette: ImageVector
    get() = _f_Palette ?: materialIconVector(
        name = "Filled.Palette",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 2f)
            curveTo(6.49f, 2f, 2f, 6.49f, 2f, 12f)
            reflectiveCurveToRelative(4.49f, 10f, 10f, 10f)
            curveToRelative(1.38f, 0f, 2.5f, -1.12f, 2.5f, -2.5f)
            curveToRelative(0f, -0.61f, -0.23f, -1.2f, -0.64f, -1.67f)
            curveToRelative(-0.08f, -0.1f, -0.13f, -0.21f, -0.13f, -0.33f)
            curveToRelative(0f, -0.28f, 0.22f, -0.5f, 0.5f, -0.5f)
            horizontalLineTo(16f)
            curveToRelative(3.31f, 0f, 6f, -2.69f, 6f, -6f)
            curveTo(22f, 6.04f, 17.51f, 2f, 12f, 2f)
            close()
            moveTo(17.5f, 13f)
            curveToRelative(-0.83f, 0f, -1.5f, -0.67f, -1.5f, -1.5f)
            curveToRelative(0f, -0.83f, 0.67f, -1.5f, 1.5f, -1.5f)
            reflectiveCurveToRelative(1.5f, 0.67f, 1.5f, 1.5f)
            curveTo(19f, 12.33f, 18.33f, 13f, 17.5f, 13f)
            close()
            moveTo(14.5f, 9f)
            curveTo(13.67f, 9f, 13f, 8.33f, 13f, 7.5f)
            curveTo(13f, 6.67f, 13.67f, 6f, 14.5f, 6f)
            reflectiveCurveTo(16f, 6.67f, 16f, 7.5f)
            curveTo(16f, 8.33f, 15.33f, 9f, 14.5f, 9f)
            close()
            moveTo(5f, 11.5f)
            curveTo(5f, 10.67f, 5.67f, 10f, 6.5f, 10f)
            reflectiveCurveTo(8f, 10.67f, 8f, 11.5f)
            curveTo(8f, 12.33f, 7.33f, 13f, 6.5f, 13f)
            reflectiveCurveTo(5f, 12.33f, 5f, 11.5f)
            close()
            moveTo(11f, 7.5f)
            curveTo(11f, 8.33f, 10.33f, 9f, 9.5f, 9f)
            reflectiveCurveTo(8f, 8.33f, 8f, 7.5f)
            curveTo(8f, 6.67f, 8.67f, 6f, 9.5f, 6f)
            reflectiveCurveTo(11f, 6.67f, 11f, 7.5f)
            close()
        }
    }.also { _f_Palette = it }

private var _f_Pause: ImageVector? = null
val Icons.Filled.Pause: ImageVector
    get() = _f_Pause ?: materialIconVector(
        name = "Filled.Pause",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(6f, 19f)
            horizontalLineToRelative(4f)
            lineTo(10f, 5f)
            lineTo(6f, 5f)
            verticalLineToRelative(14f)
            close()
            moveTo(14f, 5f)
            verticalLineToRelative(14f)
            horizontalLineToRelative(4f)
            lineTo(18f, 5f)
            horizontalLineToRelative(-4f)
            close()
        }
    }.also { _f_Pause = it }

private var _f_QrCode2: ImageVector? = null
val Icons.Filled.QrCode2: ImageVector
    get() = _f_QrCode2 ?: materialIconVector(
        name = "Filled.QrCode2",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(15f, 21f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            verticalLineTo(21f)
            close()
            moveTo(13f, 14f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(5f)
            horizontalLineToRelative(2f)
            verticalLineTo(14f)
            close()
            moveTo(21f, 12f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(4f)
            horizontalLineToRelative(2f)
            verticalLineTo(12f)
            close()
            moveTo(19f, 10f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            verticalLineTo(10f)
            close()
            moveTo(7f, 12f)
            horizontalLineTo(5f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            verticalLineTo(12f)
            close()
            moveTo(5f, 10f)
            horizontalLineTo(3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            verticalLineTo(10f)
            close()
            moveTo(12f, 5f)
            horizontalLineToRelative(2f)
            verticalLineTo(3f)
            horizontalLineToRelative(-2f)
            verticalLineTo(5f)
            close()
            moveTo(4.5f, 4.5f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(-3f)
            horizontalLineTo(4.5f)
            close()
            moveTo(9f, 9f)
            horizontalLineTo(3f)
            verticalLineTo(3f)
            horizontalLineToRelative(6f)
            verticalLineTo(9f)
            close()
            moveTo(4.5f, 16.5f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(-3f)
            horizontalLineTo(4.5f)
            close()
            moveTo(9f, 21f)
            horizontalLineTo(3f)
            verticalLineToRelative(-6f)
            horizontalLineToRelative(6f)
            verticalLineTo(21f)
            close()
            moveTo(16.5f, 4.5f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(-3f)
            horizontalLineTo(16.5f)
            close()
            moveTo(21f, 9f)
            horizontalLineToRelative(-6f)
            verticalLineTo(3f)
            horizontalLineToRelative(6f)
            verticalLineTo(9f)
            close()
            moveTo(19f, 19f)
            verticalLineToRelative(-3f)
            lineToRelative(-4f, 0f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-2f)
            horizontalLineTo(19f)
            close()
            moveTo(17f, 12f)
            lineToRelative(-4f, 0f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(4f)
            verticalLineTo(12f)
            close()
            moveTo(13f, 10f)
            horizontalLineTo(7f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            verticalLineTo(10f)
            close()
            moveTo(14f, 9f)
            verticalLineTo(7f)
            horizontalLineToRelative(-2f)
            verticalLineTo(5f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(4f)
            lineTo(14f, 9f)
            close()
            moveTo(6.75f, 5.25f)
            horizontalLineToRelative(-1.5f)
            verticalLineToRelative(1.5f)
            horizontalLineToRelative(1.5f)
            verticalLineTo(5.25f)
            close()
            moveTo(6.75f, 17.25f)
            horizontalLineToRelative(-1.5f)
            verticalLineToRelative(1.5f)
            horizontalLineToRelative(1.5f)
            verticalLineTo(17.25f)
            close()
            moveTo(18.75f, 5.25f)
            horizontalLineToRelative(-1.5f)
            verticalLineToRelative(1.5f)
            horizontalLineToRelative(1.5f)
            verticalLineTo(5.25f)
            close()
        }
    }.also { _f_QrCode2 = it }

private var _f_QrCodeScanner: ImageVector? = null
val Icons.Filled.QrCodeScanner: ImageVector
    get() = _f_QrCodeScanner ?: materialIconVector(
        name = "Filled.QrCodeScanner",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(9.5f, 6.5f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(-3f)
            verticalLineToRelative(-3f)
            horizontalLineTo(9.5f)
            moveTo(11f, 5f)
            horizontalLineTo(5f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(6f)
            verticalLineTo(5f)
            lineTo(11f, 5f)
            close()
            moveTo(9.5f, 14.5f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(-3f)
            verticalLineToRelative(-3f)
            horizontalLineTo(9.5f)
            moveTo(11f, 13f)
            horizontalLineTo(5f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(6f)
            verticalLineTo(13f)
            lineTo(11f, 13f)
            close()
            moveTo(17.5f, 6.5f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(-3f)
            verticalLineToRelative(-3f)
            horizontalLineTo(17.5f)
            moveTo(19f, 5f)
            horizontalLineToRelative(-6f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(6f)
            verticalLineTo(5f)
            lineTo(19f, 5f)
            close()
            moveTo(13f, 13f)
            horizontalLineToRelative(1.5f)
            verticalLineToRelative(1.5f)
            horizontalLineTo(13f)
            verticalLineTo(13f)
            close()
            moveTo(14.5f, 14.5f)
            horizontalLineTo(16f)
            verticalLineTo(16f)
            horizontalLineToRelative(-1.5f)
            verticalLineTo(14.5f)
            close()
            moveTo(16f, 13f)
            horizontalLineToRelative(1.5f)
            verticalLineToRelative(1.5f)
            horizontalLineTo(16f)
            verticalLineTo(13f)
            close()
            moveTo(13f, 16f)
            horizontalLineToRelative(1.5f)
            verticalLineToRelative(1.5f)
            horizontalLineTo(13f)
            verticalLineTo(16f)
            close()
            moveTo(14.5f, 17.5f)
            horizontalLineTo(16f)
            verticalLineTo(19f)
            horizontalLineToRelative(-1.5f)
            verticalLineTo(17.5f)
            close()
            moveTo(16f, 16f)
            horizontalLineToRelative(1.5f)
            verticalLineToRelative(1.5f)
            horizontalLineTo(16f)
            verticalLineTo(16f)
            close()
            moveTo(17.5f, 14.5f)
            horizontalLineTo(19f)
            verticalLineTo(16f)
            horizontalLineToRelative(-1.5f)
            verticalLineTo(14.5f)
            close()
            moveTo(17.5f, 17.5f)
            horizontalLineTo(19f)
            verticalLineTo(19f)
            horizontalLineToRelative(-1.5f)
            verticalLineTo(17.5f)
            close()
            moveTo(22f, 7f)
            horizontalLineToRelative(-2f)
            verticalLineTo(4f)
            horizontalLineToRelative(-3f)
            verticalLineTo(2f)
            horizontalLineToRelative(5f)
            verticalLineTo(7f)
            close()
            moveTo(22f, 22f)
            verticalLineToRelative(-5f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(-3f)
            verticalLineToRelative(2f)
            horizontalLineTo(22f)
            close()
            moveTo(2f, 22f)
            horizontalLineToRelative(5f)
            verticalLineToRelative(-2f)
            horizontalLineTo(4f)
            verticalLineToRelative(-3f)
            horizontalLineTo(2f)
            verticalLineTo(22f)
            close()
            moveTo(2f, 2f)
            verticalLineToRelative(5f)
            horizontalLineToRelative(2f)
            verticalLineTo(4f)
            horizontalLineToRelative(3f)
            verticalLineTo(2f)
            horizontalLineTo(2f)
            close()
        }
    }.also { _f_QrCodeScanner = it }

private var _f_RadioButtonUnchecked: ImageVector? = null
val Icons.Filled.RadioButtonUnchecked: ImageVector
    get() = _f_RadioButtonUnchecked ?: materialIconVector(
        name = "Filled.RadioButtonUnchecked",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
            reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
            reflectiveCurveTo(17.52f, 2f, 12f, 2f)
            close()
            moveTo(12f, 20f)
            curveToRelative(-4.42f, 0f, -8f, -3.58f, -8f, -8f)
            reflectiveCurveToRelative(3.58f, -8f, 8f, -8f)
            reflectiveCurveToRelative(8f, 3.58f, 8f, 8f)
            reflectiveCurveToRelative(-3.58f, 8f, -8f, 8f)
            close()
        }
    }.also { _f_RadioButtonUnchecked = it }

private var _f_RemoveCircleOutline: ImageVector? = null
val Icons.Filled.RemoveCircleOutline: ImageVector
    get() = _f_RemoveCircleOutline ?: materialIconVector(
        name = "Filled.RemoveCircleOutline",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(7f, 11f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(10f)
            verticalLineToRelative(-2f)
            lineTo(7f, 11f)
            close()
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
        }
    }.also { _f_RemoveCircleOutline = it }

private var _f_Repeat: ImageVector? = null
val Icons.Filled.Repeat: ImageVector
    get() = _f_Repeat ?: materialIconVector(
        name = "Filled.Repeat",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(7f, 7f)
            horizontalLineToRelative(10f)
            verticalLineToRelative(3f)
            lineToRelative(4f, -4f)
            lineToRelative(-4f, -4f)
            verticalLineToRelative(3f)
            lineTo(5f, 5f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(2f)
            lineTo(7f, 7f)
            close()
            moveTo(17f, 17f)
            lineTo(7f, 17f)
            verticalLineToRelative(-3f)
            lineToRelative(-4f, 4f)
            lineToRelative(4f, 4f)
            verticalLineToRelative(-3f)
            horizontalLineToRelative(12f)
            verticalLineToRelative(-6f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(4f)
            close()
        }
    }.also { _f_Repeat = it }

private var _f_RepeatOne: ImageVector? = null
val Icons.Filled.RepeatOne: ImageVector
    get() = _f_RepeatOne ?: materialIconVector(
        name = "Filled.RepeatOne",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(7f, 7f)
            horizontalLineToRelative(10f)
            verticalLineToRelative(3f)
            lineToRelative(4f, -4f)
            lineToRelative(-4f, -4f)
            verticalLineToRelative(3f)
            lineTo(5f, 5f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(2f)
            lineTo(7f, 7f)
            close()
            moveTo(17f, 17f)
            lineTo(7f, 17f)
            verticalLineToRelative(-3f)
            lineToRelative(-4f, 4f)
            lineToRelative(4f, 4f)
            verticalLineToRelative(-3f)
            horizontalLineToRelative(12f)
            verticalLineToRelative(-6f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(4f)
            close()
            moveTo(13f, 15f)
            lineTo(13f, 9f)
            horizontalLineToRelative(-1f)
            lineToRelative(-2f, 1f)
            verticalLineToRelative(1f)
            horizontalLineToRelative(1.5f)
            verticalLineToRelative(4f)
            lineTo(13f, 15f)
            close()
        }
    }.also { _f_RepeatOne = it }

private var _f_Replay: ImageVector? = null
val Icons.Filled.Replay: ImageVector
    get() = _f_Replay ?: materialIconVector(
        name = "Filled.Replay",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 5f)
            verticalLineTo(1f)
            lineTo(7f, 6f)
            lineToRelative(5f, 5f)
            verticalLineTo(7f)
            curveToRelative(3.31f, 0f, 6f, 2.69f, 6f, 6f)
            reflectiveCurveToRelative(-2.69f, 6f, -6f, 6f)
            reflectiveCurveToRelative(-6f, -2.69f, -6f, -6f)
            horizontalLineTo(4f)
            curveToRelative(0f, 4.42f, 3.58f, 8f, 8f, 8f)
            reflectiveCurveToRelative(8f, -3.58f, 8f, -8f)
            reflectiveCurveToRelative(-3.58f, -8f, -8f, -8f)
            close()
        }
    }.also { _f_Replay = it }

private var _f_Replay10: ImageVector? = null
val Icons.Filled.Replay10: ImageVector
    get() = _f_Replay10 ?: materialIconVector(
        name = "Filled.Replay10",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(11.99f, 5f)
            verticalLineTo(1f)
            lineToRelative(-5f, 5f)
            lineToRelative(5f, 5f)
            verticalLineTo(7f)
            curveToRelative(3.31f, 0f, 6f, 2.69f, 6f, 6f)
            reflectiveCurveToRelative(-2.69f, 6f, -6f, 6f)
            reflectiveCurveToRelative(-6f, -2.69f, -6f, -6f)
            horizontalLineToRelative(-2f)
            curveToRelative(0f, 4.42f, 3.58f, 8f, 8f, 8f)
            reflectiveCurveToRelative(8f, -3.58f, 8f, -8f)
            reflectiveCurveTo(16.41f, 5f, 11.99f, 5f)
            close()
        }
        path(fill = SolidColor(Color.Black)) {
            moveTo(10.89f, 16f)
            horizontalLineToRelative(-0.85f)
            verticalLineToRelative(-3.26f)
            lineToRelative(-1.01f, 0.31f)
            verticalLineToRelative(-0.69f)
            lineToRelative(1.77f, -0.63f)
            horizontalLineToRelative(0.09f)
            verticalLineTo(16f)
            close()
        }
        path(fill = SolidColor(Color.Black)) {
            moveTo(15.17f, 14.24f)
            curveToRelative(0f, 0.32f, -0.03f, 0.6f, -0.1f, 0.82f)
            reflectiveCurveToRelative(-0.17f, 0.42f, -0.29f, 0.57f)
            reflectiveCurveToRelative(-0.28f, 0.26f, -0.45f, 0.33f)
            reflectiveCurveToRelative(-0.37f, 0.1f, -0.59f, 0.1f)
            reflectiveCurveToRelative(-0.41f, -0.03f, -0.59f, -0.1f)
            reflectiveCurveToRelative(-0.33f, -0.18f, -0.46f, -0.33f)
            reflectiveCurveToRelative(-0.23f, -0.34f, -0.3f, -0.57f)
            reflectiveCurveToRelative(-0.11f, -0.5f, -0.11f, -0.82f)
            verticalLineTo(13.5f)
            curveToRelative(0f, -0.32f, 0.03f, -0.6f, 0.1f, -0.82f)
            reflectiveCurveToRelative(0.17f, -0.42f, 0.29f, -0.57f)
            reflectiveCurveToRelative(0.28f, -0.26f, 0.45f, -0.33f)
            reflectiveCurveToRelative(0.37f, -0.1f, 0.59f, -0.1f)
            reflectiveCurveToRelative(0.41f, 0.03f, 0.59f, 0.1f)
            curveToRelative(0.18f, 0.07f, 0.33f, 0.18f, 0.46f, 0.33f)
            reflectiveCurveToRelative(0.23f, 0.34f, 0.3f, 0.57f)
            reflectiveCurveToRelative(0.11f, 0.5f, 0.11f, 0.82f)
            verticalLineTo(14.24f)
            close()
            moveTo(14.32f, 13.38f)
            curveToRelative(0f, -0.19f, -0.01f, -0.35f, -0.04f, -0.48f)
            reflectiveCurveToRelative(-0.07f, -0.23f, -0.12f, -0.31f)
            reflectiveCurveToRelative(-0.11f, -0.14f, -0.19f, -0.17f)
            reflectiveCurveToRelative(-0.16f, -0.05f, -0.25f, -0.05f)
            reflectiveCurveToRelative(-0.18f, 0.02f, -0.25f, 0.05f)
            reflectiveCurveToRelative(-0.14f, 0.09f, -0.19f, 0.17f)
            reflectiveCurveToRelative(-0.09f, 0.18f, -0.12f, 0.31f)
            reflectiveCurveToRelative(-0.04f, 0.29f, -0.04f, 0.48f)
            verticalLineToRelative(0.97f)
            curveToRelative(0f, 0.19f, 0.01f, 0.35f, 0.04f, 0.48f)
            reflectiveCurveToRelative(0.07f, 0.24f, 0.12f, 0.32f)
            reflectiveCurveToRelative(0.11f, 0.14f, 0.19f, 0.17f)
            reflectiveCurveToRelative(0.16f, 0.05f, 0.25f, 0.05f)
            reflectiveCurveToRelative(0.18f, -0.02f, 0.25f, -0.05f)
            reflectiveCurveToRelative(0.14f, -0.09f, 0.19f, -0.17f)
            reflectiveCurveToRelative(0.09f, -0.19f, 0.11f, -0.32f)
            reflectiveCurveToRelative(0.04f, -0.29f, 0.04f, -0.48f)
            verticalLineTo(13.38f)
            close()
        }
    }.also { _f_Replay10 = it }

private var _f_Restore: ImageVector? = null
val Icons.Filled.Restore: ImageVector
    get() = _f_Restore ?: materialIconVector(
        name = "Filled.Restore",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(13f, 3f)
            curveToRelative(-4.97f, 0f, -9f, 4.03f, -9f, 9f)
            lineTo(1f, 12f)
            lineToRelative(3.89f, 3.89f)
            lineToRelative(0.07f, 0.14f)
            lineTo(9f, 12f)
            lineTo(6f, 12f)
            curveToRelative(0f, -3.87f, 3.13f, -7f, 7f, -7f)
            reflectiveCurveToRelative(7f, 3.13f, 7f, 7f)
            reflectiveCurveToRelative(-3.13f, 7f, -7f, 7f)
            curveToRelative(-1.93f, 0f, -3.68f, -0.79f, -4.94f, -2.06f)
            lineToRelative(-1.42f, 1.42f)
            curveTo(8.27f, 19.99f, 10.51f, 21f, 13f, 21f)
            curveToRelative(4.97f, 0f, 9f, -4.03f, 9f, -9f)
            reflectiveCurveToRelative(-4.03f, -9f, -9f, -9f)
            close()
            moveTo(12f, 8f)
            verticalLineToRelative(5f)
            lineToRelative(4.28f, 2.54f)
            lineToRelative(0.72f, -1.21f)
            lineToRelative(-3.5f, -2.08f)
            lineTo(13.5f, 8f)
            lineTo(12f, 8f)
            close()
        }
    }.also { _f_Restore = it }

private var _f_SearchOff: ImageVector? = null
val Icons.Filled.SearchOff: ImageVector
    get() = _f_SearchOff ?: materialIconVector(
        name = "Filled.SearchOff",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(15.5f, 14f)
            horizontalLineToRelative(-0.79f)
            lineToRelative(-0.28f, -0.27f)
            curveTo(15.41f, 12.59f, 16f, 11.11f, 16f, 9.5f)
            curveTo(16f, 5.91f, 13.09f, 3f, 9.5f, 3f)
            curveTo(6.08f, 3f, 3.28f, 5.64f, 3.03f, 9f)
            horizontalLineToRelative(2.02f)
            curveTo(5.3f, 6.75f, 7.18f, 5f, 9.5f, 5f)
            curveTo(11.99f, 5f, 14f, 7.01f, 14f, 9.5f)
            reflectiveCurveTo(11.99f, 14f, 9.5f, 14f)
            curveToRelative(-0.17f, 0f, -0.33f, -0.03f, -0.5f, -0.05f)
            verticalLineToRelative(2.02f)
            curveTo(9.17f, 15.99f, 9.33f, 16f, 9.5f, 16f)
            curveToRelative(1.61f, 0f, 3.09f, -0.59f, 4.23f, -1.57f)
            lineTo(14f, 14.71f)
            verticalLineToRelative(0.79f)
            lineToRelative(5f, 4.99f)
            lineTo(20.49f, 19f)
            lineTo(15.5f, 14f)
            close()
        }
        path(fill = SolidColor(Color.Black)) {
            moveTo(6.47f, 10.82f)
            lineToRelative(-2.47f, 2.47f)
            lineToRelative(-2.47f, -2.47f)
            lineToRelative(-0.71f, 0.71f)
            lineToRelative(2.47f, 2.47f)
            lineToRelative(-2.47f, 2.47f)
            lineToRelative(0.71f, 0.71f)
            lineToRelative(2.47f, -2.47f)
            lineToRelative(2.47f, 2.47f)
            lineToRelative(0.71f, -0.71f)
            lineToRelative(-2.47f, -2.47f)
            lineToRelative(2.47f, -2.47f)
            close()
        }
    }.also { _f_SearchOff = it }

private var _f_SelectAll: ImageVector? = null
val Icons.Filled.SelectAll: ImageVector
    get() = _f_SelectAll ?: materialIconVector(
        name = "Filled.SelectAll",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(3f, 5f)
            horizontalLineToRelative(2f)
            lineTo(5f, 3f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            close()
            moveTo(3f, 13f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            lineTo(3f, 11f)
            verticalLineToRelative(2f)
            close()
            moveTo(7f, 21f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            lineTo(7f, 19f)
            verticalLineToRelative(2f)
            close()
            moveTo(3f, 9f)
            horizontalLineToRelative(2f)
            lineTo(5f, 7f)
            lineTo(3f, 7f)
            verticalLineToRelative(2f)
            close()
            moveTo(13f, 3f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            lineTo(13f, 3f)
            close()
            moveTo(19f, 3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(5f, 21f)
            verticalLineToRelative(-2f)
            lineTo(3f, 19f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            close()
            moveTo(3f, 17f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            lineTo(3f, 15f)
            verticalLineToRelative(2f)
            close()
            moveTo(9f, 3f)
            lineTo(7f, 3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            lineTo(9f, 3f)
            close()
            moveTo(11f, 21f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            close()
            moveTo(19f, 13f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            close()
            moveTo(19f, 21f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            close()
            moveTo(19f, 9f)
            horizontalLineToRelative(2f)
            lineTo(21f, 7f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            close()
            moveTo(19f, 17f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            close()
            moveTo(15f, 21f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            close()
            moveTo(15f, 5f)
            horizontalLineToRelative(2f)
            lineTo(17f, 3f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            close()
            moveTo(7f, 17f)
            horizontalLineToRelative(10f)
            lineTo(17f, 7f)
            lineTo(7f, 7f)
            verticalLineToRelative(10f)
            close()
            moveTo(9f, 9f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(6f)
            lineTo(9f, 15f)
            lineTo(9f, 9f)
            close()
        }
    }.also { _f_SelectAll = it }

private var _f_Shield: ImageVector? = null
val Icons.Filled.Shield: ImageVector
    get() = _f_Shield ?: materialIconVector(
        name = "Filled.Shield",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 1f)
            lineTo(3f, 5f)
            verticalLineToRelative(6f)
            curveToRelative(0f, 5.55f, 3.84f, 10.74f, 9f, 12f)
            curveToRelative(5.16f, -1.26f, 9f, -6.45f, 9f, -12f)
            verticalLineTo(5f)
            lineToRelative(-9f, -4f)
            close()
        }
    }.also { _f_Shield = it }

private var _f_Shuffle: ImageVector? = null
val Icons.Filled.Shuffle: ImageVector
    get() = _f_Shuffle ?: materialIconVector(
        name = "Filled.Shuffle",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(10.59f, 9.17f)
            lineTo(5.41f, 4f)
            lineTo(4f, 5.41f)
            lineToRelative(5.17f, 5.17f)
            lineToRelative(1.42f, -1.41f)
            close()
            moveTo(14.5f, 4f)
            lineToRelative(2.04f, 2.04f)
            lineTo(4f, 18.59f)
            lineTo(5.41f, 20f)
            lineTo(17.96f, 7.46f)
            lineTo(20f, 9.5f)
            lineTo(20f, 4f)
            horizontalLineToRelative(-5.5f)
            close()
            moveTo(14.83f, 13.41f)
            lineToRelative(-1.41f, 1.41f)
            lineToRelative(3.13f, 3.13f)
            lineTo(14.5f, 20f)
            lineTo(20f, 20f)
            verticalLineToRelative(-5.5f)
            lineToRelative(-2.04f, 2.04f)
            lineToRelative(-3.13f, -3.13f)
            close()
        }
    }.also { _f_Shuffle = it }

private var _f_SkipNext: ImageVector? = null
val Icons.Filled.SkipNext: ImageVector
    get() = _f_SkipNext ?: materialIconVector(
        name = "Filled.SkipNext",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(6f, 18f)
            lineToRelative(8.5f, -6f)
            lineTo(6f, 6f)
            verticalLineToRelative(12f)
            close()
            moveTo(16f, 6f)
            verticalLineToRelative(12f)
            horizontalLineToRelative(2f)
            verticalLineTo(6f)
            horizontalLineToRelative(-2f)
            close()
        }
    }.also { _f_SkipNext = it }

private var _f_SkipPrevious: ImageVector? = null
val Icons.Filled.SkipPrevious: ImageVector
    get() = _f_SkipPrevious ?: materialIconVector(
        name = "Filled.SkipPrevious",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(6f, 6f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(12f)
            lineTo(6f, 18f)
            close()
            moveTo(9.5f, 12f)
            lineToRelative(8.5f, 6f)
            lineTo(18f, 6f)
            close()
        }
    }.also { _f_SkipPrevious = it }

private var _f_Speed: ImageVector? = null
val Icons.Filled.Speed: ImageVector
    get() = _f_Speed ?: materialIconVector(
        name = "Filled.Speed",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(20.38f, 8.57f)
            lineToRelative(-1.23f, 1.85f)
            arcToRelative(8f, 8f, 0f, false, true, -0.22f, 7.58f)
            lineTo(5.07f, 18f)
            arcTo(8f, 8f, 0f, false, true, 15.58f, 6.85f)
            lineToRelative(1.85f, -1.23f)
            arcTo(10f, 10f, 0f, false, false, 3.35f, 19f)
            arcToRelative(2f, 2f, 0f, false, false, 1.72f, 1f)
            horizontalLineToRelative(13.85f)
            arcToRelative(2f, 2f, 0f, false, false, 1.74f, -1f)
            arcToRelative(10f, 10f, 0f, false, false, -0.27f, -10.44f)
            close()
            moveTo(10.59f, 15.41f)
            arcToRelative(2f, 2f, 0f, false, false, 2.83f, 0f)
            lineToRelative(5.66f, -8.49f)
            lineToRelative(-8.49f, 5.66f)
            arcToRelative(2f, 2f, 0f, false, false, 0f, 2.83f)
            close()
        }
    }.also { _f_Speed = it }

private var _f_Stop: ImageVector? = null
val Icons.Filled.Stop: ImageVector
    get() = _f_Stop ?: materialIconVector(
        name = "Filled.Stop",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(6f, 6f)
            horizontalLineToRelative(12f)
            verticalLineToRelative(12f)
            horizontalLineTo(6f)
            close()
        }
    }.also { _f_Stop = it }

private var _f_SwapHoriz: ImageVector? = null
val Icons.Filled.SwapHoriz: ImageVector
    get() = _f_SwapHoriz ?: materialIconVector(
        name = "Filled.SwapHoriz",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(6.99f, 11f)
            lineTo(3f, 15f)
            lineToRelative(3.99f, 4f)
            verticalLineToRelative(-3f)
            horizontalLineTo(14f)
            verticalLineToRelative(-2f)
            horizontalLineTo(6.99f)
            verticalLineToRelative(-3f)
            close()
            moveTo(21f, 9f)
            lineToRelative(-3.99f, -4f)
            verticalLineToRelative(3f)
            horizontalLineTo(10f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(7.01f)
            verticalLineToRelative(3f)
            lineTo(21f, 9f)
            close()
        }
    }.also { _f_SwapHoriz = it }

private var _f_SwapVert: ImageVector? = null
val Icons.Filled.SwapVert: ImageVector
    get() = _f_SwapVert ?: materialIconVector(
        name = "Filled.SwapVert",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(16f, 17.01f)
            verticalLineTo(10f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(7.01f)
            horizontalLineToRelative(-3f)
            lineTo(15f, 21f)
            lineToRelative(4f, -3.99f)
            horizontalLineToRelative(-3f)
            close()
            moveTo(9f, 3f)
            lineTo(5f, 6.99f)
            horizontalLineToRelative(3f)
            verticalLineTo(14f)
            horizontalLineToRelative(2f)
            verticalLineTo(6.99f)
            horizontalLineToRelative(3f)
            lineTo(9f, 3f)
            close()
        }
    }.also { _f_SwapVert = it }

private var _f_Timer: ImageVector? = null
val Icons.Filled.Timer: ImageVector
    get() = _f_Timer ?: materialIconVector(
        name = "Filled.Timer",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(9f, 1f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-6f)
            close()
        }
        path(fill = SolidColor(Color.Black)) {
            moveTo(19.03f, 7.39f)
            lineToRelative(1.42f, -1.42f)
            curveToRelative(-0.43f, -0.51f, -0.9f, -0.99f, -1.41f, -1.41f)
            lineToRelative(-1.42f, 1.42f)
            curveTo(16.07f, 4.74f, 14.12f, 4f, 12f, 4f)
            curveToRelative(-4.97f, 0f, -9f, 4.03f, -9f, 9f)
            curveToRelative(0f, 4.97f, 4.02f, 9f, 9f, 9f)
            reflectiveCurveToRelative(9f, -4.03f, 9f, -9f)
            curveTo(21f, 10.88f, 20.26f, 8.93f, 19.03f, 7.39f)
            close()
            moveTo(13f, 14f)
            horizontalLineToRelative(-2f)
            verticalLineTo(8f)
            horizontalLineToRelative(2f)
            verticalLineTo(14f)
            close()
        }
    }.also { _f_Timer = it }

private var _f_UploadFile: ImageVector? = null
val Icons.Filled.UploadFile: ImageVector
    get() = _f_UploadFile ?: materialIconVector(
        name = "Filled.UploadFile",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(14f, 2f)
            lineTo(6f, 2f)
            curveToRelative(-1.1f, 0f, -1.99f, 0.9f, -1.99f, 2f)
            lineTo(4f, 20f)
            curveToRelative(0f, 1.1f, 0.89f, 2f, 1.99f, 2f)
            lineTo(18f, 22f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(20f, 8f)
            lineToRelative(-6f, -6f)
            close()
            moveTo(18f, 20f)
            lineTo(6f, 20f)
            lineTo(6f, 4f)
            horizontalLineToRelative(7f)
            verticalLineToRelative(5f)
            horizontalLineToRelative(5f)
            verticalLineToRelative(11f)
            close()
            moveTo(8f, 15.01f)
            lineToRelative(1.41f, 1.41f)
            lineTo(11f, 14.84f)
            lineTo(11f, 19f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-4.16f)
            lineToRelative(1.59f, 1.59f)
            lineTo(16f, 15.01f)
            lineTo(12.01f, 11f)
            close()
        }
    }.also { _f_UploadFile = it }

private var _f_VisibilityOff: ImageVector? = null
val Icons.Filled.VisibilityOff: ImageVector
    get() = _f_VisibilityOff ?: materialIconVector(
        name = "Filled.VisibilityOff",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 7f)
            curveToRelative(2.76f, 0f, 5f, 2.24f, 5f, 5f)
            curveToRelative(0f, 0.65f, -0.13f, 1.26f, -0.36f, 1.83f)
            lineToRelative(2.92f, 2.92f)
            curveToRelative(1.51f, -1.26f, 2.7f, -2.89f, 3.43f, -4.75f)
            curveToRelative(-1.73f, -4.39f, -6f, -7.5f, -11f, -7.5f)
            curveToRelative(-1.4f, 0f, -2.74f, 0.25f, -3.98f, 0.7f)
            lineToRelative(2.16f, 2.16f)
            curveTo(10.74f, 7.13f, 11.35f, 7f, 12f, 7f)
            close()
            moveTo(2f, 4.27f)
            lineToRelative(2.28f, 2.28f)
            lineToRelative(0.46f, 0.46f)
            curveTo(3.08f, 8.3f, 1.78f, 10.02f, 1f, 12f)
            curveToRelative(1.73f, 4.39f, 6f, 7.5f, 11f, 7.5f)
            curveToRelative(1.55f, 0f, 3.03f, -0.3f, 4.38f, -0.84f)
            lineToRelative(0.42f, 0.42f)
            lineTo(19.73f, 22f)
            lineTo(21f, 20.73f)
            lineTo(3.27f, 3f)
            lineTo(2f, 4.27f)
            close()
            moveTo(7.53f, 9.8f)
            lineToRelative(1.55f, 1.55f)
            curveToRelative(-0.05f, 0.21f, -0.08f, 0.43f, -0.08f, 0.65f)
            curveToRelative(0f, 1.66f, 1.34f, 3f, 3f, 3f)
            curveToRelative(0.22f, 0f, 0.44f, -0.03f, 0.65f, -0.08f)
            lineToRelative(1.55f, 1.55f)
            curveToRelative(-0.67f, 0.33f, -1.41f, 0.53f, -2.2f, 0.53f)
            curveToRelative(-2.76f, 0f, -5f, -2.24f, -5f, -5f)
            curveToRelative(0f, -0.79f, 0.2f, -1.53f, 0.53f, -2.2f)
            close()
            moveTo(11.84f, 9.02f)
            lineToRelative(3.15f, 3.15f)
            lineToRelative(0.02f, -0.16f)
            curveToRelative(0f, -1.66f, -1.34f, -3f, -3f, -3f)
            lineToRelative(-0.17f, 0.01f)
            close()
        }
    }.also { _f_VisibilityOff = it }

private var _f_Widgets: ImageVector? = null
val Icons.Filled.Widgets: ImageVector
    get() = _f_Widgets ?: materialIconVector(
        name = "Filled.Widgets",
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(13f, 13f)
            verticalLineToRelative(8f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(-8f)
            horizontalLineToRelative(-8f)
            close()
            moveTo(3f, 21f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(-8f)
            lineTo(3f, 13f)
            verticalLineToRelative(8f)
            close()
            moveTo(3f, 3f)
            verticalLineToRelative(8f)
            horizontalLineToRelative(8f)
            lineTo(11f, 3f)
            lineTo(3f, 3f)
            close()
            moveTo(16.66f, 1.69f)
            lineTo(11f, 7.34f)
            lineTo(16.66f, 13f)
            lineToRelative(5.66f, -5.66f)
            lineToRelative(-5.66f, -5.65f)
            close()
        }
    }.also { _f_Widgets = it }
