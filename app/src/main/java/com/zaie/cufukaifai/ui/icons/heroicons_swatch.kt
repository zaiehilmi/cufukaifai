package com.zaie.cufukaifai.ui.icons

/*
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

val HeroiconsSwatch: ImageVector
    get() {
        if (_HeroiconsSwatch != null) return _HeroiconsSwatch!!

        _HeroiconsSwatch = ImageVector.Builder(
            name = "swatch",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            addPath(
                pathData = addPathNodes(
                    "M4.098 19.902a3.75 3.75 0 0 0 5.304 0l6.401-6.402" +
                        "M6.75 21A3.75 3.75 0 0 1 3 17.25V4.125C3 3.504 3.504 3 4.125 3h5.25" +
                        "c.621 0 1.125.504 1.125 1.125v4.072" +
                        "M6.75 21a3.75 3.75 0 0 0 3.75-3.75V8.197" +
                        "M6.75 21h13.125c.621 0 1.125-.504 1.125-1.125v-5.25" +
                        "c0-.621-.504-1.125-1.125-1.125h-4.072" +
                        "M10.5 8.197l2.88-2.88c.438-.439 1.15-.439 1.59 0l3.712 3.713" +
                        "c.44.44.44 1.152 0 1.59l-2.879 2.88" +
                        "M6.75 17.25h.008v.008H6.75v-.008Z"
                ),
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }.build()

        return _HeroiconsSwatch!!
    }

private var _HeroiconsSwatch: ImageVector? = null
