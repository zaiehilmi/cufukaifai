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

val HeroiconsCalendarDateRangeOutlined: ImageVector
    get() {
        if (_HeroiconsCalendarDateRange != null) return _HeroiconsCalendarDateRange!!

        _HeroiconsCalendarDateRange = ImageVector.Builder(
            name = "calendar-date-range",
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
                moveTo(6.75f, 2.994f)
                verticalLineToRelative(2.25f)
                moveToRelative(10.5f, -2.25f)
                verticalLineToRelative(2.25f)
                moveToRelative(-14.252f, 13.5f)
                verticalLineTo(7.491f)
                arcToRelative(2.25f, 2.25f, 0f, false, true, 2.25f, -2.25f)
                horizontalLineToRelative(13.5f)
                arcToRelative(2.25f, 2.25f, 0f, false, true, 2.25f, 2.25f)
                verticalLineToRelative(11.251f)
                moveToRelative(-18f, 0f)
                arcToRelative(2.25f, 2.25f, 0f, false, false, 2.25f, 2.25f)
                horizontalLineToRelative(13.5f)
                arcToRelative(2.25f, 2.25f, 0f, false, false, 2.25f, -2.25f)
                moveToRelative(-18f, 0f)
                verticalLineToRelative(-7.5f)
                arcToRelative(2.25f, 2.25f, 0f, false, true, 2.25f, -2.25f)
                horizontalLineToRelative(13.5f)
                arcToRelative(2.25f, 2.25f, 0f, false, true, 2.25f, 2.25f)
                verticalLineToRelative(7.5f)
                moveToRelative(-6.75f, -6f)
                horizontalLineToRelative(2.25f)
                moveToRelative(-9f, 2.25f)
                horizontalLineToRelative(4.5f)
                moveToRelative(0.002f, -2.25f)
                horizontalLineToRelative(0.005f)
                verticalLineToRelative(0.006f)
                horizontalLineTo(12f)
                verticalLineToRelative(-0.006f)
                close()
                moveToRelative(-0.001f, 4.5f)
                horizontalLineToRelative(0.006f)
                verticalLineToRelative(0.006f)
                horizontalLineToRelative(-0.006f)
                verticalLineToRelative(-0.005f)
                close()
                moveToRelative(-2.25f, 0.001f)
                horizontalLineToRelative(0.005f)
                verticalLineToRelative(0.006f)
                horizontalLineTo(9.75f)
                verticalLineToRelative(-0.006f)
                close()
                moveToRelative(-2.25f, 0f)
                horizontalLineToRelative(0.005f)
                verticalLineToRelative(0.005f)
                horizontalLineToRelative(-0.006f)
                verticalLineToRelative(-0.005f)
                close()
                moveToRelative(6.75f, -2.247f)
                horizontalLineToRelative(0.005f)
                verticalLineToRelative(0.005f)
                horizontalLineToRelative(-0.005f)
                verticalLineToRelative(-0.005f)
                close()
                moveToRelative(0f, 2.247f)
                horizontalLineToRelative(0.006f)
                verticalLineToRelative(0.006f)
                horizontalLineToRelative(-0.006f)
                verticalLineToRelative(-0.006f)
                close()
                moveToRelative(2.25f, -2.248f)
                horizontalLineToRelative(0.006f)
                verticalLineTo(15f)
                horizontalLineTo(16.5f)
                verticalLineToRelative(-0.005f)
                close()
            }
        }.build()

        return _HeroiconsCalendarDateRange!!
    }

private var _HeroiconsCalendarDateRange: ImageVector? = null