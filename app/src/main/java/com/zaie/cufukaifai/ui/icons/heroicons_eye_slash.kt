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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val HeroiconsEyeSlash: ImageVector
    get() {
        if (_HeroiconsEyeSlash != null) return _HeroiconsEyeSlash!!

        _HeroiconsEyeSlash = ImageVector.Builder(
            name = "eye-slash",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.5f,
                strokeLineJoin = StrokeJoin.Miter
            ) {
                moveTo(3.98f, 8.223f)
                arcTo(10.477f, 10.477f, 0f, false, false, 1.934f, 12f)
                curveTo(3.226f, 16.338f, 7.244f, 19.5f, 12f, 19.5f)
                curveToRelative(0.993f, 0f, 1.953f, -0.138f, 2.863f, -0.395f)
                moveTo(6.228f, 6.228f)
                arcTo(10.451f, 10.451f, 0f, false, true, 12f, 4.5f)
                curveToRelative(4.756f, 0f, 8.773f, 3.162f, 10.065f, 7.498f)
                arcToRelative(10.522f, 10.522f, 0f, false, true, -4.293f, 5.774f)
                moveTo(6.228f, 6.228f)
                lineTo(3f, 3f)
                moveToRelative(3.228f, 3.228f)
                lineToRelative(3.65f, 3.65f)
                moveToRelative(7.894f, 7.894f)
                lineTo(21f, 21f)
                moveToRelative(-3.228f, -3.228f)
                lineToRelative(-3.65f, -3.65f)
                moveToRelative(0f, 0f)
                arcToRelative(3f, 3f, 0f, true, false, -4.243f, -4.243f)
                moveToRelative(4.242f, 4.242f)
                lineTo(9.88f, 9.88f)
            }
        }.build()

        return _HeroiconsEyeSlash!!
    }

private var _HeroiconsEyeSlash: ImageVector? = null