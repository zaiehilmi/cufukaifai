package com.zaie.cufukaifai.ui.icons/*
MIT License

Copyright (c) Tailwind Labs, Inc.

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

val HeroiconsPhoto: ImageVector
    get() {
        if (_HeroiconsPhoto != null) return _HeroiconsPhoto!!

        _HeroiconsPhoto = ImageVector.Builder(
            name = "photo",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(1.5f, 6f)
                arcToRelative(2.25f, 2.25f, 0f, false, true, 2.25f, -2.25f)
                horizontalLineToRelative(16.5f)
                arcTo(2.25f, 2.25f, 0f, false, true, 22.5f, 6f)
                verticalLineToRelative(12f)
                arcToRelative(2.25f, 2.25f, 0f, false, true, -2.25f, 2.25f)
                horizontalLineTo(3.75f)
                arcTo(2.25f, 2.25f, 0f, false, true, 1.5f, 18f)
                verticalLineTo(6f)
                close()
                moveTo(3f, 16.06f)
                verticalLineTo(18f)
                curveToRelative(0f, 0.414f, 0.336f, 0.75f, 0.75f, 0.75f)
                horizontalLineToRelative(16.5f)
                arcTo(0.75f, 0.75f, 0f, false, false, 21f, 18f)
                verticalLineToRelative(-1.94f)
                lineToRelative(-2.69f, -2.689f)
                arcToRelative(1.5f, 1.5f, 0f, false, false, -2.12f, 0f)
                lineToRelative(-0.88f, 0.879f)
                lineToRelative(0.97f, 0.97f)
                arcToRelative(0.75f, 0.75f, 0f, true, true, -1.06f, 1.06f)
                lineToRelative(-5.16f, -5.159f)
                arcToRelative(1.5f, 1.5f, 0f, false, false, -2.12f, 0f)
                lineTo(3f, 16.061f)
                close()
                moveToRelative(10.125f, -7.81f)
                arcToRelative(1.125f, 1.125f, 0f, true, true, 2.25f, 0f)
                arcToRelative(1.125f, 1.125f, 0f, false, true, -2.25f, 0f)
                close()
            }
        }.build()

        return _HeroiconsPhoto!!
    }

private var _HeroiconsPhoto: ImageVector? = null