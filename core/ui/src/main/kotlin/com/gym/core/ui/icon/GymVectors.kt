package com.gym.core.ui.icon

import androidx.compose.material.icons.materialIcon
import androidx.compose.material.icons.materialPath
import androidx.compose.ui.graphics.vector.ImageVector

// [START:TASK-025] Lightweight 24dp Vector icons eliminating 15MB material-icons-extended bloat
object GymVectors {
    val AutoAwesome: ImageVector by lazy {
        materialIcon(name = "Filled.AutoAwesome") {
                    materialPath {
                        moveTo(19.0f, 9.0f)
                        lineToRelative(1.25f, -2.75f)
                        lineTo(23.0f, 5.0f)
                        lineToRelative(-2.75f, -1.25f)
                        lineTo(19.0f, 1.0f)
                        lineToRelative(-1.25f, 2.75f)
                        lineTo(15.0f, 5.0f)
                        lineToRelative(2.75f, 1.25f)
                        lineTo(19.0f, 9.0f)
                        close()
                        moveTo(11.5f, 9.5f)
                        lineTo(9.0f, 4.0f)
                        lineTo(6.5f, 9.5f)
                        lineTo(1.0f, 12.0f)
                        lineToRelative(5.5f, 2.5f)
                        lineTo(9.0f, 20.0f)
                        lineToRelative(2.5f, -5.5f)
                        lineTo(17.0f, 12.0f)
                        lineToRelative(-5.5f, -2.5f)
                        close()
                        moveTo(19.0f, 15.0f)
                        lineToRelative(-1.25f, 2.75f)
                        lineTo(15.0f, 19.0f)
                        lineToRelative(2.75f, 1.25f)
                        lineTo(19.0f, 23.0f)
                        lineToRelative(1.25f, -2.75f)
                        lineTo(23.0f, 19.0f)
                        lineToRelative(-2.75f, -1.25f)
                        lineTo(19.0f, 15.0f)
                        close()
                    }
                }
    }

    val BarChart: ImageVector by lazy {
        materialIcon(name = "Filled.BarChart") {
                    materialPath {
                        moveTo(4.0f, 9.0f)
                        horizontalLineToRelative(4.0f)
                        verticalLineToRelative(11.0f)
                        horizontalLineToRelative(-4.0f)
                        close()
                    }
                    materialPath {
                        moveTo(16.0f, 13.0f)
                        horizontalLineToRelative(4.0f)
                        verticalLineToRelative(7.0f)
                        horizontalLineToRelative(-4.0f)
                        close()
                    }
                    materialPath {
                        moveTo(10.0f, 4.0f)
                        horizontalLineToRelative(4.0f)
                        verticalLineToRelative(16.0f)
                        horizontalLineToRelative(-4.0f)
                        close()
                    }
                }
    }

    val Block: ImageVector by lazy {
        materialIcon(name = "Filled.Block") {
                    materialPath {
                        moveTo(12.0f, 2.0f)
                        curveTo(6.48f, 2.0f, 2.0f, 6.48f, 2.0f, 12.0f)
                        reflectiveCurveToRelative(4.48f, 10.0f, 10.0f, 10.0f)
                        reflectiveCurveToRelative(10.0f, -4.48f, 10.0f, -10.0f)
                        reflectiveCurveTo(17.52f, 2.0f, 12.0f, 2.0f)
                        close()
                        moveTo(4.0f, 12.0f)
                        curveToRelative(0.0f, -4.42f, 3.58f, -8.0f, 8.0f, -8.0f)
                        curveToRelative(1.85f, 0.0f, 3.55f, 0.63f, 4.9f, 1.69f)
                        lineTo(5.69f, 16.9f)
                        curveTo(4.63f, 15.55f, 4.0f, 13.85f, 4.0f, 12.0f)
                        close()
                        moveTo(12.0f, 20.0f)
                        curveToRelative(-1.85f, 0.0f, -3.55f, -0.63f, -4.9f, -1.69f)
                        lineTo(18.31f, 7.1f)
                        curveTo(19.37f, 8.45f, 20.0f, 10.15f, 20.0f, 12.0f)
                        curveToRelative(0.0f, 4.42f, -3.58f, 8.0f, -8.0f, 8.0f)
                        close()
                    }
                }
    }

    val ContentCopy: ImageVector by lazy {
        materialIcon(name = "Filled.ContentCopy") {
                    materialPath {
                        moveTo(16.0f, 1.0f)
                        lineTo(4.0f, 1.0f)
                        curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
                        verticalLineToRelative(14.0f)
                        horizontalLineToRelative(2.0f)
                        lineTo(4.0f, 3.0f)
                        horizontalLineToRelative(12.0f)
                        lineTo(16.0f, 1.0f)
                        close()
                        moveTo(19.0f, 5.0f)
                        lineTo(8.0f, 5.0f)
                        curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
                        verticalLineToRelative(14.0f)
                        curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                        horizontalLineToRelative(11.0f)
                        curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
                        lineTo(21.0f, 7.0f)
                        curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                        close()
                        moveTo(19.0f, 21.0f)
                        lineTo(8.0f, 21.0f)
                        lineTo(8.0f, 7.0f)
                        horizontalLineToRelative(11.0f)
                        verticalLineToRelative(14.0f)
                        close()
                    }
                }
    }

    val EmojiEvents: ImageVector by lazy {
        materialIcon(name = "Filled.EmojiEvents") {
                    materialPath {
                        moveTo(19.0f, 5.0f)
                        horizontalLineToRelative(-2.0f)
                        verticalLineTo(3.0f)
                        horizontalLineTo(7.0f)
                        verticalLineToRelative(2.0f)
                        horizontalLineTo(5.0f)
                        curveTo(3.9f, 5.0f, 3.0f, 5.9f, 3.0f, 7.0f)
                        verticalLineToRelative(1.0f)
                        curveToRelative(0.0f, 2.55f, 1.92f, 4.63f, 4.39f, 4.94f)
                        curveToRelative(0.63f, 1.5f, 1.98f, 2.63f, 3.61f, 2.96f)
                        verticalLineTo(19.0f)
                        horizontalLineTo(7.0f)
                        verticalLineToRelative(2.0f)
                        horizontalLineToRelative(10.0f)
                        verticalLineToRelative(-2.0f)
                        horizontalLineToRelative(-4.0f)
                        verticalLineToRelative(-3.1f)
                        curveToRelative(1.63f, -0.33f, 2.98f, -1.46f, 3.61f, -2.96f)
                        curveTo(19.08f, 12.63f, 21.0f, 10.55f, 21.0f, 8.0f)
                        verticalLineTo(7.0f)
                        curveTo(21.0f, 5.9f, 20.1f, 5.0f, 19.0f, 5.0f)
                        close()
                        moveTo(5.0f, 8.0f)
                        verticalLineTo(7.0f)
                        horizontalLineToRelative(2.0f)
                        verticalLineToRelative(3.82f)
                        curveTo(5.84f, 10.4f, 5.0f, 9.3f, 5.0f, 8.0f)
                        close()
                        moveTo(19.0f, 8.0f)
                        curveToRelative(0.0f, 1.3f, -0.84f, 2.4f, -2.0f, 2.82f)
                        verticalLineTo(7.0f)
                        horizontalLineToRelative(2.0f)
                        verticalLineTo(8.0f)
                        close()
                    }
                }
    }

    val EventNote: ImageVector by lazy {
        materialIcon(name = "AutoMirrored.Filled.EventNote", autoMirror = true) {
                    materialPath {
                        moveTo(17.0f, 10.0f)
                        lineTo(7.0f, 10.0f)
                        verticalLineToRelative(2.0f)
                        horizontalLineToRelative(10.0f)
                        verticalLineToRelative(-2.0f)
                        close()
                        moveTo(19.0f, 3.0f)
                        horizontalLineToRelative(-1.0f)
                        lineTo(18.0f, 1.0f)
                        horizontalLineToRelative(-2.0f)
                        verticalLineToRelative(2.0f)
                        lineTo(8.0f, 3.0f)
                        lineTo(8.0f, 1.0f)
                        lineTo(6.0f, 1.0f)
                        verticalLineToRelative(2.0f)
                        lineTo(5.0f, 3.0f)
                        curveToRelative(-1.11f, 0.0f, -1.99f, 0.9f, -1.99f, 2.0f)
                        lineTo(3.0f, 19.0f)
                        curveToRelative(0.0f, 1.1f, 0.89f, 2.0f, 2.0f, 2.0f)
                        horizontalLineToRelative(14.0f)
                        curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
                        lineTo(21.0f, 5.0f)
                        curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                        close()
                        moveTo(19.0f, 19.0f)
                        lineTo(5.0f, 19.0f)
                        lineTo(5.0f, 8.0f)
                        horizontalLineToRelative(14.0f)
                        verticalLineToRelative(11.0f)
                        close()
                        moveTo(14.0f, 14.0f)
                        lineTo(7.0f, 14.0f)
                        verticalLineToRelative(2.0f)
                        horizontalLineToRelative(7.0f)
                        verticalLineToRelative(-2.0f)
                        close()
                    }
                }
    }

    val FileDownload: ImageVector by lazy {
        materialIcon(name = "Filled.FileDownload") {
                    materialPath {
                        moveTo(19.0f, 9.0f)
                        horizontalLineToRelative(-4.0f)
                        verticalLineTo(3.0f)
                        horizontalLineTo(9.0f)
                        verticalLineToRelative(6.0f)
                        horizontalLineTo(5.0f)
                        lineToRelative(7.0f, 7.0f)
                        lineToRelative(7.0f, -7.0f)
                        close()
                        moveTo(5.0f, 18.0f)
                        verticalLineToRelative(2.0f)
                        horizontalLineToRelative(14.0f)
                        verticalLineToRelative(-2.0f)
                        horizontalLineTo(5.0f)
                        close()
                    }
                }
    }

    val FileUpload: ImageVector by lazy {
        materialIcon(name = "Filled.FileUpload") {
                    materialPath {
                        moveTo(9.0f, 16.0f)
                        horizontalLineToRelative(6.0f)
                        verticalLineToRelative(-6.0f)
                        horizontalLineToRelative(4.0f)
                        lineToRelative(-7.0f, -7.0f)
                        lineToRelative(-7.0f, 7.0f)
                        horizontalLineToRelative(4.0f)
                        close()
                        moveTo(5.0f, 18.0f)
                        horizontalLineToRelative(14.0f)
                        verticalLineToRelative(2.0f)
                        lineTo(5.0f, 20.0f)
                        close()
                    }
                }
    }

    val FitnessCenter: ImageVector by lazy {
        materialIcon(name = "Filled.FitnessCenter") {
                    materialPath {
                        moveTo(20.57f, 14.86f)
                        lineTo(22.0f, 13.43f)
                        lineTo(20.57f, 12.0f)
                        lineTo(17.0f, 15.57f)
                        lineTo(8.43f, 7.0f)
                        lineTo(12.0f, 3.43f)
                        lineTo(10.57f, 2.0f)
                        lineTo(9.14f, 3.43f)
                        lineTo(7.71f, 2.0f)
                        lineTo(5.57f, 4.14f)
                        lineTo(4.14f, 2.71f)
                        lineTo(2.71f, 4.14f)
                        lineToRelative(1.43f, 1.43f)
                        lineTo(2.0f, 7.71f)
                        lineToRelative(1.43f, 1.43f)
                        lineTo(2.0f, 10.57f)
                        lineTo(3.43f, 12.0f)
                        lineTo(7.0f, 8.43f)
                        lineTo(15.57f, 17.0f)
                        lineTo(12.0f, 20.57f)
                        lineTo(13.43f, 22.0f)
                        lineToRelative(1.43f, -1.43f)
                        lineTo(16.29f, 22.0f)
                        lineToRelative(2.14f, -2.14f)
                        lineToRelative(1.43f, 1.43f)
                        lineToRelative(1.43f, -1.43f)
                        lineToRelative(-1.43f, -1.43f)
                        lineTo(22.0f, 16.29f)
                        close()
                    }
                }
    }

    val LinkOff: ImageVector by lazy {
        materialIcon(name = "Filled.LinkOff") {
                    materialPath {
                        moveTo(17.0f, 7.0f)
                        horizontalLineToRelative(-4.0f)
                        verticalLineToRelative(1.9f)
                        horizontalLineToRelative(4.0f)
                        curveToRelative(1.71f, 0.0f, 3.1f, 1.39f, 3.1f, 3.1f)
                        curveToRelative(0.0f, 1.43f, -0.98f, 2.63f, -2.31f, 2.98f)
                        lineToRelative(1.46f, 1.46f)
                        curveTo(20.88f, 15.61f, 22.0f, 13.95f, 22.0f, 12.0f)
                        curveToRelative(0.0f, -2.76f, -2.24f, -5.0f, -5.0f, -5.0f)
                        close()
                        moveTo(16.0f, 11.0f)
                        horizontalLineToRelative(-2.19f)
                        lineToRelative(2.0f, 2.0f)
                        lineTo(16.0f, 13.0f)
                        close()
                        moveTo(2.0f, 4.27f)
                        lineToRelative(3.11f, 3.11f)
                        curveTo(3.29f, 8.12f, 2.0f, 9.91f, 2.0f, 12.0f)
                        curveToRelative(0.0f, 2.76f, 2.24f, 5.0f, 5.0f, 5.0f)
                        horizontalLineToRelative(4.0f)
                        verticalLineToRelative(-1.9f)
                        lineTo(7.0f, 15.1f)
                        curveToRelative(-1.71f, 0.0f, -3.1f, -1.39f, -3.1f, -3.1f)
                        curveToRelative(0.0f, -1.59f, 1.21f, -2.9f, 2.76f, -3.07f)
                        lineTo(8.73f, 11.0f)
                        lineTo(8.0f, 11.0f)
                        verticalLineToRelative(2.0f)
                        horizontalLineToRelative(2.73f)
                        lineTo(13.0f, 15.27f)
                        lineTo(13.0f, 17.0f)
                        horizontalLineToRelative(1.73f)
                        lineToRelative(4.01f, 4.0f)
                        lineTo(20.0f, 19.74f)
                        lineTo(3.27f, 3.0f)
                        lineTo(2.0f, 4.27f)
                        close()
                    }
                }
    }

    val MilitaryTech: ImageVector by lazy {
        materialIcon(name = "Filled.MilitaryTech") {
                    materialPath {
                        moveTo(17.0f, 10.43f)
                        verticalLineTo(2.0f)
                        horizontalLineTo(7.0f)
                        verticalLineToRelative(8.43f)
                        curveToRelative(0.0f, 0.35f, 0.18f, 0.68f, 0.49f, 0.86f)
                        lineToRelative(4.18f, 2.51f)
                        lineToRelative(-0.99f, 2.34f)
                        lineToRelative(-3.41f, 0.29f)
                        lineToRelative(2.59f, 2.24f)
                        lineTo(9.07f, 22.0f)
                        lineTo(12.0f, 20.23f)
                        lineTo(14.93f, 22.0f)
                        lineToRelative(-0.78f, -3.33f)
                        lineToRelative(2.59f, -2.24f)
                        lineToRelative(-3.41f, -0.29f)
                        lineToRelative(-0.99f, -2.34f)
                        lineToRelative(4.18f, -2.51f)
                        curveTo(16.82f, 11.11f, 17.0f, 10.79f, 17.0f, 10.43f)
                        close()
                        moveTo(13.0f, 12.23f)
                        lineToRelative(-1.0f, 0.6f)
                        lineToRelative(-1.0f, -0.6f)
                        verticalLineTo(3.0f)
                        horizontalLineToRelative(2.0f)
                        verticalLineTo(12.23f)
                        close()
                    }
                }
    }

    val PlayCircleOutline: ImageVector by lazy {
        materialIcon(name = "Filled.PlayCircleOutline") {
                    materialPath {
                        moveTo(10.0f, 16.5f)
                        lineToRelative(6.0f, -4.5f)
                        lineToRelative(-6.0f, -4.5f)
                        verticalLineToRelative(9.0f)
                        close()
                        moveTo(12.0f, 2.0f)
                        curveTo(6.48f, 2.0f, 2.0f, 6.48f, 2.0f, 12.0f)
                        reflectiveCurveToRelative(4.48f, 10.0f, 10.0f, 10.0f)
                        reflectiveCurveToRelative(10.0f, -4.48f, 10.0f, -10.0f)
                        reflectiveCurveTo(17.52f, 2.0f, 12.0f, 2.0f)
                        close()
                        moveTo(12.0f, 20.0f)
                        curveToRelative(-4.41f, 0.0f, -8.0f, -3.59f, -8.0f, -8.0f)
                        reflectiveCurveToRelative(3.59f, -8.0f, 8.0f, -8.0f)
                        reflectiveCurveToRelative(8.0f, 3.59f, 8.0f, 8.0f)
                        reflectiveCurveToRelative(-3.59f, 8.0f, -8.0f, 8.0f)
                        close()
                    }
                }
    }

    val Remove: ImageVector by lazy {
        materialIcon(name = "Filled.Remove") {
                    materialPath {
                        moveTo(19.0f, 13.0f)
                        horizontalLineTo(5.0f)
                        verticalLineToRelative(-2.0f)
                        horizontalLineToRelative(14.0f)
                        verticalLineToRelative(2.0f)
                        close()
                    }
                }
    }

    val Repeat: ImageVector by lazy {
        materialIcon(name = "Filled.Repeat") {
                    materialPath {
                        moveTo(7.0f, 7.0f)
                        horizontalLineToRelative(10.0f)
                        verticalLineToRelative(3.0f)
                        lineToRelative(4.0f, -4.0f)
                        lineToRelative(-4.0f, -4.0f)
                        verticalLineToRelative(3.0f)
                        lineTo(5.0f, 5.0f)
                        verticalLineToRelative(6.0f)
                        horizontalLineToRelative(2.0f)
                        lineTo(7.0f, 7.0f)
                        close()
                        moveTo(17.0f, 17.0f)
                        lineTo(7.0f, 17.0f)
                        verticalLineToRelative(-3.0f)
                        lineToRelative(-4.0f, 4.0f)
                        lineToRelative(4.0f, 4.0f)
                        verticalLineToRelative(-3.0f)
                        horizontalLineToRelative(12.0f)
                        verticalLineToRelative(-6.0f)
                        horizontalLineToRelative(-2.0f)
                        verticalLineToRelative(4.0f)
                        close()
                    }
                }
    }

    val RestartAlt: ImageVector by lazy {
        materialIcon(name = "Filled.RestartAlt") {
                    materialPath {
                        moveTo(12.0f, 5.0f)
                        verticalLineTo(2.0f)
                        lineTo(8.0f, 6.0f)
                        lineToRelative(4.0f, 4.0f)
                        verticalLineTo(7.0f)
                        curveToRelative(3.31f, 0.0f, 6.0f, 2.69f, 6.0f, 6.0f)
                        curveToRelative(0.0f, 2.97f, -2.17f, 5.43f, -5.0f, 5.91f)
                        verticalLineToRelative(2.02f)
                        curveToRelative(3.95f, -0.49f, 7.0f, -3.85f, 7.0f, -7.93f)
                        curveTo(20.0f, 8.58f, 16.42f, 5.0f, 12.0f, 5.0f)
                        close()
                    }
                    materialPath {
                        moveTo(6.0f, 13.0f)
                        curveToRelative(0.0f, -1.65f, 0.67f, -3.15f, 1.76f, -4.24f)
                        lineTo(6.34f, 7.34f)
                        curveTo(4.9f, 8.79f, 4.0f, 10.79f, 4.0f, 13.0f)
                        curveToRelative(0.0f, 4.08f, 3.05f, 7.44f, 7.0f, 7.93f)
                        verticalLineToRelative(-2.02f)
                        curveTo(8.17f, 18.43f, 6.0f, 15.97f, 6.0f, 13.0f)
                        close()
                    }
                }
    }

    val Shield: ImageVector by lazy {
        materialIcon(name = "Filled.Shield") {
                    materialPath {
                        moveTo(12.0f, 1.0f)
                        lineTo(3.0f, 5.0f)
                        verticalLineToRelative(6.0f)
                        curveToRelative(0.0f, 5.55f, 3.84f, 10.74f, 9.0f, 12.0f)
                        curveToRelative(5.16f, -1.26f, 9.0f, -6.45f, 9.0f, -12.0f)
                        verticalLineTo(5.0f)
                        lineToRelative(-9.0f, -4.0f)
                        close()
                    }
                }
    }

    val StarBorder: ImageVector by lazy {
        materialIcon(name = "Filled.StarBorder") {
                    materialPath {
                        moveTo(22.0f, 9.24f)
                        lineToRelative(-7.19f, -0.62f)
                        lineTo(12.0f, 2.0f)
                        lineTo(9.19f, 8.63f)
                        lineTo(2.0f, 9.24f)
                        lineToRelative(5.46f, 4.73f)
                        lineTo(5.82f, 21.0f)
                        lineTo(12.0f, 17.27f)
                        lineTo(18.18f, 21.0f)
                        lineToRelative(-1.63f, -7.03f)
                        lineTo(22.0f, 9.24f)
                        close()
                        moveTo(12.0f, 15.4f)
                        lineToRelative(-3.76f, 2.27f)
                        lineToRelative(1.0f, -4.28f)
                        lineToRelative(-3.32f, -2.88f)
                        lineToRelative(4.38f, -0.38f)
                        lineTo(12.0f, 6.1f)
                        lineToRelative(1.71f, 4.04f)
                        lineToRelative(4.38f, 0.38f)
                        lineToRelative(-3.32f, 2.88f)
                        lineToRelative(1.0f, 4.28f)
                        lineTo(12.0f, 15.4f)
                        close()
                    }
                }
    }

    val SwapHoriz: ImageVector by lazy {
        materialIcon(name = "Filled.SwapHoriz") {
                    materialPath {
                        moveTo(6.99f, 11.0f)
                        lineTo(3.0f, 15.0f)
                        lineToRelative(3.99f, 4.0f)
                        verticalLineToRelative(-3.0f)
                        horizontalLineTo(14.0f)
                        verticalLineToRelative(-2.0f)
                        horizontalLineTo(6.99f)
                        verticalLineToRelative(-3.0f)
                        close()
                        moveTo(21.0f, 9.0f)
                        lineToRelative(-3.99f, -4.0f)
                        verticalLineToRelative(3.0f)
                        horizontalLineTo(10.0f)
                        verticalLineToRelative(2.0f)
                        horizontalLineToRelative(7.01f)
                        verticalLineToRelative(3.0f)
                        lineTo(21.0f, 9.0f)
                        close()
                    }
                }
    }

    val Timer: ImageVector by lazy {
        materialIcon(name = "Filled.Timer") {
                    materialPath {
                        moveTo(9.0f, 1.0f)
                        horizontalLineToRelative(6.0f)
                        verticalLineToRelative(2.0f)
                        horizontalLineToRelative(-6.0f)
                        close()
                    }
                    materialPath {
                        moveTo(19.03f, 7.39f)
                        lineToRelative(1.42f, -1.42f)
                        curveToRelative(-0.43f, -0.51f, -0.9f, -0.99f, -1.41f, -1.41f)
                        lineToRelative(-1.42f, 1.42f)
                        curveTo(16.07f, 4.74f, 14.12f, 4.0f, 12.0f, 4.0f)
                        curveToRelative(-4.97f, 0.0f, -9.0f, 4.03f, -9.0f, 9.0f)
                        curveToRelative(0.0f, 4.97f, 4.02f, 9.0f, 9.0f, 9.0f)
                        reflectiveCurveToRelative(9.0f, -4.03f, 9.0f, -9.0f)
                        curveTo(21.0f, 10.88f, 20.26f, 8.93f, 19.03f, 7.39f)
                        close()
                        moveTo(13.0f, 14.0f)
                        horizontalLineToRelative(-2.0f)
                        verticalLineTo(8.0f)
                        horizontalLineToRelative(2.0f)
                        verticalLineTo(14.0f)
                        close()
                    }
                }
    }

    val TrendingUp: ImageVector by lazy {
        materialIcon(name = "AutoMirrored.Filled.TrendingUp", autoMirror = true) {
                    materialPath {
                        moveTo(16.0f, 6.0f)
                        lineToRelative(2.29f, 2.29f)
                        lineToRelative(-4.88f, 4.88f)
                        lineToRelative(-4.0f, -4.0f)
                        lineTo(2.0f, 16.59f)
                        lineTo(3.41f, 18.0f)
                        lineToRelative(6.0f, -6.0f)
                        lineToRelative(4.0f, 4.0f)
                        lineToRelative(6.3f, -6.29f)
                        lineTo(22.0f, 12.0f)
                        verticalLineTo(6.0f)
                        close()
                    }
                }
    }

    val Tune: ImageVector by lazy {
        materialIcon(name = "Filled.Tune") {
                    materialPath {
                        moveTo(3.0f, 17.0f)
                        verticalLineToRelative(2.0f)
                        horizontalLineToRelative(6.0f)
                        verticalLineToRelative(-2.0f)
                        lineTo(3.0f, 17.0f)
                        close()
                        moveTo(3.0f, 5.0f)
                        verticalLineToRelative(2.0f)
                        horizontalLineToRelative(10.0f)
                        lineTo(13.0f, 5.0f)
                        lineTo(3.0f, 5.0f)
                        close()
                        moveTo(13.0f, 21.0f)
                        verticalLineToRelative(-2.0f)
                        horizontalLineToRelative(8.0f)
                        verticalLineToRelative(-2.0f)
                        horizontalLineToRelative(-8.0f)
                        verticalLineToRelative(-2.0f)
                        horizontalLineToRelative(-2.0f)
                        verticalLineToRelative(6.0f)
                        horizontalLineToRelative(2.0f)
                        close()
                        moveTo(7.0f, 9.0f)
                        verticalLineToRelative(2.0f)
                        lineTo(3.0f, 11.0f)
                        verticalLineToRelative(2.0f)
                        horizontalLineToRelative(4.0f)
                        verticalLineToRelative(2.0f)
                        horizontalLineToRelative(2.0f)
                        lineTo(9.0f, 9.0f)
                        lineTo(7.0f, 9.0f)
                        close()
                        moveTo(21.0f, 13.0f)
                        verticalLineToRelative(-2.0f)
                        lineTo(11.0f, 11.0f)
                        verticalLineToRelative(2.0f)
                        horizontalLineToRelative(10.0f)
                        close()
                        moveTo(15.0f, 9.0f)
                        horizontalLineToRelative(2.0f)
                        lineTo(17.0f, 7.0f)
                        horizontalLineToRelative(4.0f)
                        lineTo(21.0f, 5.0f)
                        horizontalLineToRelative(-4.0f)
                        lineTo(17.0f, 3.0f)
                        horizontalLineToRelative(-2.0f)
                        verticalLineToRelative(6.0f)
                        close()
                    }
                }
    }

    val Videocam: ImageVector by lazy {
        materialIcon(name = "Filled.Videocam") {
                    materialPath {
                        moveTo(17.0f, 10.5f)
                        verticalLineTo(7.0f)
                        curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                        horizontalLineTo(4.0f)
                        curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                        verticalLineToRelative(10.0f)
                        curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                        horizontalLineToRelative(12.0f)
                        curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                        verticalLineToRelative(-3.5f)
                        lineToRelative(4.0f, 4.0f)
                        verticalLineToRelative(-11.0f)
                        lineToRelative(-4.0f, 4.0f)
                        close()
                    }
                }
    }

    val Visibility: ImageVector by lazy {
        materialIcon(name = "Filled.Visibility") {
                    materialPath {
                        moveTo(12.0f, 4.5f)
                        curveTo(7.0f, 4.5f, 2.73f, 7.61f, 1.0f, 12.0f)
                        curveToRelative(1.73f, 4.39f, 6.0f, 7.5f, 11.0f, 7.5f)
                        reflectiveCurveToRelative(9.27f, -3.11f, 11.0f, -7.5f)
                        curveToRelative(-1.73f, -4.39f, -6.0f, -7.5f, -11.0f, -7.5f)
                        close()
                        moveTo(12.0f, 17.0f)
                        curveToRelative(-2.76f, 0.0f, -5.0f, -2.24f, -5.0f, -5.0f)
                        reflectiveCurveToRelative(2.24f, -5.0f, 5.0f, -5.0f)
                        reflectiveCurveToRelative(5.0f, 2.24f, 5.0f, 5.0f)
                        reflectiveCurveToRelative(-2.24f, 5.0f, -5.0f, 5.0f)
                        close()
                        moveTo(12.0f, 9.0f)
                        curveToRelative(-1.66f, 0.0f, -3.0f, 1.34f, -3.0f, 3.0f)
                        reflectiveCurveToRelative(1.34f, 3.0f, 3.0f, 3.0f)
                        reflectiveCurveToRelative(3.0f, -1.34f, 3.0f, -3.0f)
                        reflectiveCurveToRelative(-1.34f, -3.0f, -3.0f, -3.0f)
                        close()
                    }
                }
    }

    val VisibilityOff: ImageVector by lazy {
        materialIcon(name = "Filled.VisibilityOff") {
                    materialPath {
                        moveTo(12.0f, 7.0f)
                        curveToRelative(2.76f, 0.0f, 5.0f, 2.24f, 5.0f, 5.0f)
                        curveToRelative(0.0f, 0.65f, -0.13f, 1.26f, -0.36f, 1.83f)
                        lineToRelative(2.92f, 2.92f)
                        curveToRelative(1.51f, -1.26f, 2.7f, -2.89f, 3.43f, -4.75f)
                        curveToRelative(-1.73f, -4.39f, -6.0f, -7.5f, -11.0f, -7.5f)
                        curveToRelative(-1.4f, 0.0f, -2.74f, 0.25f, -3.98f, 0.7f)
                        lineToRelative(2.16f, 2.16f)
                        curveTo(10.74f, 7.13f, 11.35f, 7.0f, 12.0f, 7.0f)
                        close()
                        moveTo(2.0f, 4.27f)
                        lineToRelative(2.28f, 2.28f)
                        lineToRelative(0.46f, 0.46f)
                        curveTo(3.08f, 8.3f, 1.78f, 10.02f, 1.0f, 12.0f)
                        curveToRelative(1.73f, 4.39f, 6.0f, 7.5f, 11.0f, 7.5f)
                        curveToRelative(1.55f, 0.0f, 3.03f, -0.3f, 4.38f, -0.84f)
                        lineToRelative(0.42f, 0.42f)
                        lineTo(19.73f, 22.0f)
                        lineTo(21.0f, 20.73f)
                        lineTo(3.27f, 3.0f)
                        lineTo(2.0f, 4.27f)
                        close()
                        moveTo(7.53f, 9.8f)
                        lineToRelative(1.55f, 1.55f)
                        curveToRelative(-0.05f, 0.21f, -0.08f, 0.43f, -0.08f, 0.65f)
                        curveToRelative(0.0f, 1.66f, 1.34f, 3.0f, 3.0f, 3.0f)
                        curveToRelative(0.22f, 0.0f, 0.44f, -0.03f, 0.65f, -0.08f)
                        lineToRelative(1.55f, 1.55f)
                        curveToRelative(-0.67f, 0.33f, -1.41f, 0.53f, -2.2f, 0.53f)
                        curveToRelative(-2.76f, 0.0f, -5.0f, -2.24f, -5.0f, -5.0f)
                        curveToRelative(0.0f, -0.79f, 0.2f, -1.53f, 0.53f, -2.2f)
                        close()
                        moveTo(11.84f, 9.02f)
                        lineToRelative(3.15f, 3.15f)
                        lineToRelative(0.02f, -0.16f)
                        curveToRelative(0.0f, -1.66f, -1.34f, -3.0f, -3.0f, -3.0f)
                        lineToRelative(-0.17f, 0.01f)
                        close()
                    }
                }
    }

}
// [END:TASK-025]
