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

val FluentuiSystemIconsDocumentLock: ImageVector
    get() {
        if (_FluentuiSystemIconsDocumentLock != null) return _FluentuiSystemIconsDocumentLock!!

        _FluentuiSystemIconsDocumentLock = ImageVector.Builder(
            name = "document-lock",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(18.5f, 20f)
                curveTo(18.5f, 20.275f, 18.276f, 20.5f, 18f, 20.5f)
                horizontalLineTo(12f)
                verticalLineTo(21.5f)
                curveTo(12f, 21.6712f, 11.9828f, 21.8384f, 11.95f, 22f)
                horizontalLineTo(18f)
                curveTo(19.104f, 22f, 20f, 21.104f, 20f, 20f)
                verticalLineTo(9.828f)
                curveTo(20f, 9.298f, 19.789f, 8.789f, 19.414f, 8.414f)
                lineTo(13.585f, 2.586f)
                curveTo(13.2194f, 2.22035f, 12.6865f, 2f, 12.172f, 2f)
                horizontalLineTo(6f)
                curveTo(4.896f, 2f, 4f, 2.896f, 4f, 4f)
                verticalLineTo(11.5505f)
                curveTo(4.40986f, 11.1323f, 4.92384f, 10.8164f, 5.5f, 10.6449f)
                verticalLineTo(4f)
                curveTo(5.5f, 3.725f, 5.724f, 3.5f, 6f, 3.5f)
                horizontalLineTo(12f)
                verticalLineTo(8f)
                curveTo(12f, 9.104f, 12.896f, 10f, 14f, 10f)
                horizontalLineTo(18.5f)
                verticalLineTo(20f)
                close()
                moveTo(13.5f, 4.621f)
                lineTo(17.378f, 8.5f)
                horizontalLineTo(14f)
                curveTo(13.724f, 8.5f, 13.5f, 8.275f, 13.5f, 8f)
                verticalLineTo(4.621f)
                close()
                moveTo(4f, 15f)
                horizontalLineTo(3.5f)
                curveTo(2.67157f, 15f, 2f, 15.6716f, 2f, 16.5f)
                verticalLineTo(21.5f)
                curveTo(2f, 22.3284f, 2.67157f, 23f, 3.5f, 23f)
                horizontalLineTo(9.5f)
                curveTo(10.3284f, 23f, 11f, 22.3284f, 11f, 21.5f)
                verticalLineTo(16.5f)
                curveTo(11f, 15.6716f, 10.3284f, 15f, 9.5f, 15f)
                horizontalLineTo(9f)
                verticalLineTo(14f)
                curveTo(9f, 12.6193f, 7.88071f, 11.5f, 6.5f, 11.5f)
                curveTo(5.11929f, 11.5f, 4f, 12.6193f, 4f, 14f)
                verticalLineTo(15f)
                close()
                moveTo(5.5f, 14f)
                curveTo(5.5f, 13.4477f, 5.94772f, 13f, 6.5f, 13f)
                curveTo(7.05228f, 13f, 7.5f, 13.4477f, 7.5f, 14f)
                verticalLineTo(15f)
                horizontalLineTo(5.5f)
                verticalLineTo(14f)
                close()
                moveTo(7.5f, 19f)
                curveTo(7.5f, 19.5523f, 7.05228f, 20f, 6.5f, 20f)
                curveTo(5.94772f, 20f, 5.5f, 19.5523f, 5.5f, 19f)
                curveTo(5.5f, 18.4477f, 5.94772f, 18f, 6.5f, 18f)
                curveTo(7.05228f, 18f, 7.5f, 18.4477f, 7.5f, 19f)
                close()
            }
        }.build()

        return _FluentuiSystemIconsDocumentLock!!
    }

private var _FluentuiSystemIconsDocumentLock: ImageVector? = null