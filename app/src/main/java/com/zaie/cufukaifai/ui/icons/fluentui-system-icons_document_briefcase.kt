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

val FluentuiSystemIconsDocumentBriefcase: ImageVector
    get() {
        if (_FluentuiSystemIconsDocumentBriefcase != null) return _FluentuiSystemIconsDocumentBriefcase!!

        _FluentuiSystemIconsDocumentBriefcase = ImageVector.Builder(
            name = "document-briefcase",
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
                horizontalLineTo(13f)
                verticalLineTo(21.5f)
                curveTo(13f, 21.6712f, 12.9828f, 21.8384f, 12.95f, 22f)
                horizontalLineTo(18f)
                curveTo(19.104f, 22f, 20f, 21.104f, 20f, 20f)
                verticalLineTo(9.828f)
                curveTo(20f, 9.298f, 19.789f, 8.789f, 19.414f, 8.414f)
                lineTo(13.585f, 2.586f)
                curveTo(13.2194f, 2.22035f, 12.6865f, 2f, 12.172f, 2f)
                horizontalLineTo(6f)
                curveTo(4.896f, 2f, 4f, 2.896f, 4f, 4f)
                verticalLineTo(11.1035f)
                curveTo(4.23842f, 11.0361f, 4.48999f, 11f, 4.75f, 11f)
                horizontalLineTo(5.5f)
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
                moveTo(3f, 15.0001f)
                horizontalLineTo(2.5f)
                curveTo(1.67157f, 15.0001f, 1f, 15.6716f, 1f, 16.5001f)
                verticalLineTo(21.5f)
                curveTo(1f, 22.3284f, 1.67157f, 23f, 2.5f, 23f)
                horizontalLineTo(10.5f)
                curveTo(11.3284f, 23f, 12f, 22.3284f, 12f, 21.5f)
                verticalLineTo(16.5001f)
                curveTo(12f, 15.6716f, 11.3284f, 15.0001f, 10.5f, 15.0001f)
                horizontalLineTo(10f)
                verticalLineTo(13.75f)
                curveTo(10f, 12.7835f, 9.21653f, 12f, 8.25003f, 12f)
                horizontalLineTo(4.75f)
                curveTo(3.7835f, 12f, 3f, 12.7835f, 3f, 13.75f)
                verticalLineTo(15.0001f)
                close()
                moveTo(4.5f, 13.75f)
                curveTo(4.5f, 13.6119f, 4.61193f, 13.5f, 4.75f, 13.5f)
                horizontalLineTo(8.25003f)
                curveTo(8.3881f, 13.5f, 8.50002f, 13.6119f, 8.50002f, 13.75f)
                verticalLineTo(15.0001f)
                horizontalLineTo(4.5f)
                verticalLineTo(13.75f)
                close()
            }
        }.build()

        return _FluentuiSystemIconsDocumentBriefcase!!
    }

private var _FluentuiSystemIconsDocumentBriefcase: ImageVector? = null