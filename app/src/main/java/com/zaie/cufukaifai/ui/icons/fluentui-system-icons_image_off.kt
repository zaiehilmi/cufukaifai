package com.zaie.cufukaifai.ui.icons/*
MIT License

Copyright (c) 2020 Microsoft Corporation

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
*/
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val FluentuiSystemIconsImageOff: ImageVector
    get() {
        if (_FluentuiSystemIconsImageOff != null) return _FluentuiSystemIconsImageOff!!

        _FluentuiSystemIconsImageOff = ImageVector.Builder(
            name = "image-off",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // Background Square - Medium Grey
            path(
                fill = SolidColor(Color(0xFF9E9E9E))
            ) {
                moveTo(17.75f, 3f)
                curveTo(19.5449f, 3f, 21f, 4.45507f, 21f, 6.25f)
                verticalLineTo(17.75f)
                curveTo(21f, 19.5449f, 19.5449f, 21f, 17.75f, 21f)
                horizontalLineTo(6.25f)
                curveTo(4.45507f, 21f, 3f, 19.5449f, 3f, 17.75f)
                verticalLineTo(6.25f)
                curveTo(3f, 4.45507f, 4.45507f, 3f, 6.25f, 3f)
                horizontalLineTo(17.75f)
                close()
            }
            // Circle (Sun/Moon) - White/Light Grey
            path(
                fill = Brush.linearGradient(
                    colors = listOf(Color(0xFFFDFDFD), Color(0xFFE4E4E4)),
                    start = Offset(15.2f, 5.55556f),
                    end = Offset(16.6613f, 10.8163f),
                    tileMode = TileMode.Clamp
                )
            ) {
                moveTo(16f, 6f)
                curveTo(17.1046f, 6f, 18f, 6.89543f, 18f, 8f)
                curveTo(18f, 9.10457f, 17.1046f, 10f, 16f, 10f)
                curveTo(14.8954f, 10f, 14f, 9.10457f, 14f, 8f)
                curveTo(14f, 6.89543f, 14.8954f, 6f, 16f, 6f)
                close()
            }
            // Mountain - Light Grey Gradient
            path(
                fill = Brush.linearGradient(
                    colors = listOf(Color(0xFFE7DEDE), Color(0xFFD3D3D3)),
                    start = Offset(9.56733f, 12.0032f),
                    end = Offset(11.5942f, 21.4772f),
                    tileMode = TileMode.Clamp
                )
            ) {
                moveTo(20.5149f, 19.4593f)
                curveTo(19.9419f, 20.3841f, 18.918f, 21f, 17.7502f, 21f)
                horizontalLineTo(6.25018f)
                curveTo(5.08229f, 21f, 4.05828f, 20.384f, 3.48535f, 19.4591f)
                lineTo(10.4239f, 12.6475f)
                lineTo(10.5593f, 12.5248f)
                curveTo(11.3942f, 11.8274f, 12.615f, 11.8293f, 13.4478f, 12.5306f)
                lineTo(13.5763f, 12.6475f)
                lineTo(20.5149f, 19.4593f)
                close()
            }
            // Red Slash - Diagonal Line
            path(
                fill = Brush.linearGradient(
                    colors = listOf(Color(0xFFE82C41), Color(0xFFAA1D2D)),
                    start = Offset(2f, -1.75f),
                    end = Offset(18.25f, 22.625f),
                    tileMode = TileMode.Clamp
                )
            ) {
                moveTo(2.29289f, 2.29289f)
                curveTo(2.68342f, 1.90237f, 3.31658f, 1.90237f, 3.70711f, 2.29289f)
                lineTo(21.7071f, 20.2929f)
                curveTo(22.0976f, 20.6834f, 22.0976f, 21.3166f, 21.7071f, 21.7071f)
                curveTo(21.3166f, 22.0976f, 20.6834f, 22.0976f, 20.2929f, 21.7071f)
                lineTo(2.29289f, 3.70711f)
                curveTo(1.90237f, 3.31658f, 1.90237f, 2.68342f, 2.29289f, 2.29289f)
                close()
            }
        }.build()

        return _FluentuiSystemIconsImageOff!!
    }

private var _FluentuiSystemIconsImageOff: ImageVector? = null
