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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val FluentuiSystemIconsDocumentEdit: ImageVector
    get() {
        if (_FluentuiSystemIconsDocumentEdit != null) return _FluentuiSystemIconsDocumentEdit!!

        _FluentuiSystemIconsDocumentEdit = ImageVector.Builder(
            name = "document-edit",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(6.25f, 3.5f)
                curveTo(5.83579f, 3.5f, 5.5f, 3.83579f, 5.5f, 4.25f)
                verticalLineTo(19.75f)
                curveTo(5.5f, 20.1642f, 5.83579f, 20.5f, 6.25f, 20.5f)
                horizontalLineTo(10.0293f)
                curveTo(9.92216f, 21.0483f, 10.0375f, 21.5732f, 10.3007f, 22f)
                horizontalLineTo(6.25f)
                curveTo(5.00736f, 22f, 4f, 20.9926f, 4f, 19.75f)
                verticalLineTo(4.25f)
                curveTo(4f, 3.00736f, 5.00736f, 2f, 6.25f, 2f)
                horizontalLineTo(12.3358f)
                curveTo(12.7999f, 2f, 13.245f, 2.18437f, 13.5732f, 2.51256f)
                lineTo(19.4874f, 8.42678f)
                curveTo(19.8156f, 8.75497f, 20f, 9.20009f, 20f, 9.66421f)
                verticalLineTo(10f)
                horizontalLineTo(14f)
                curveTo(12.8954f, 10f, 12f, 9.10457f, 12f, 8f)
                verticalLineTo(3.5f)
                horizontalLineTo(6.25f)
                close()
                moveTo(13.5f, 4.56066f)
                verticalLineTo(8f)
                curveTo(13.5f, 8.27614f, 13.7239f, 8.5f, 14f, 8.5f)
                horizontalLineTo(17.4393f)
                lineTo(13.5f, 4.56066f)
                close()
                moveTo(19.7133f, 11f)
                horizontalLineTo(19.7154f)
                curveTo(20.3f, 11.0003f, 20.8845f, 11.2234f, 21.3305f, 11.6695f)
                curveTo(22.2231f, 12.5621f, 22.2231f, 14.0093f, 21.3305f, 14.9019f)
                lineTo(15.4281f, 20.8043f)
                curveTo(15.084f, 21.1485f, 14.6528f, 21.3926f, 14.1806f, 21.5106f)
                lineTo(12.3499f, 21.9683f)
                curveTo(11.5538f, 22.1674f, 10.8326f, 21.4462f, 11.0317f, 20.6501f)
                lineTo(11.4894f, 18.8194f)
                curveTo(11.6074f, 18.3472f, 11.8515f, 17.916f, 12.1957f, 17.5719f)
                lineTo(18.0981f, 11.6695f)
                curveTo(18.5441f, 11.2234f, 19.1287f, 11.0003f, 19.7133f, 11f)
                close()
            }
        }.build()

        return _FluentuiSystemIconsDocumentEdit!!
    }

private var _FluentuiSystemIconsDocumentEdit: ImageVector? = null