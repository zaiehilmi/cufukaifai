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

val FluentuiSystemIconsPersonShield: ImageVector
    get() {
        if (_FluentuiSystemIconsPersonShield != null) return _FluentuiSystemIconsPersonShield!!

        _FluentuiSystemIconsPersonShield = ImageVector.Builder(
            name = "person-shield",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(17.0107f, 12.1943f)
                curveTo(17.2708f, 11.9354f, 17.7292f, 11.9353f, 17.9893f, 12.1943f)
                curveTo(18.642f, 12.8452f, 19.897f, 13.8804f, 21.4395f, 14.0928f)
                curveTo(21.7468f, 14.1353f, 21.9999f, 14.378f, 22f, 14.6816f)
                verticalLineTo(17.5205f)
                curveTo(21.9998f, 21.3364f, 18.4203f, 22.7208f, 17.6465f, 22.9756f)
                curveTo(17.5496f, 23.0075f, 17.4504f, 23.0075f, 17.3535f, 22.9756f)
                curveTo(16.5785f, 22.7203f, 13.0002f, 21.3355f, 13f, 17.5205f)
                verticalLineTo(14.6816f)
                curveTo(13.0001f, 14.378f, 13.2532f, 14.1353f, 13.5605f, 14.0928f)
                curveTo(15.1027f, 13.8804f, 16.3579f, 12.8452f, 17.0107f, 12.1943f)
                close()
                moveTo(12.1611f, 14f)
                curveTo(12.0607f, 14.2004f, 12f, 14.4297f, 12f, 14.6855f)
                verticalLineTo(15.5f)
                horizontalLineTo(4.25293f)
                curveTo(3.83934f, 15.5f, 3.50391f, 15.8354f, 3.50391f, 16.249f)
                verticalLineTo(16.8262f)
                curveTo(3.50391f, 17.3617f, 3.69524f, 17.8798f, 4.04297f, 18.2871f)
                curveTo(5.29622f, 19.7547f, 7.26189f, 20.5009f, 10f, 20.501f)
                curveTo(10.9587f, 20.501f, 11.8224f, 20.4064f, 12.5947f, 20.2246f)
                curveTo(12.8174f, 20.6943f, 13.1016f, 21.1372f, 13.4453f, 21.5498f)
                curveTo(12.4237f, 21.8485f, 11.2745f, 22.001f, 10f, 22.001f)
                curveTo(6.85438f, 22.0009f, 4.46859f, 21.0958f, 2.90234f, 19.2617f)
                curveTo(2.32258f, 18.5828f, 2.00391f, 17.719f, 2.00391f, 16.8262f)
                verticalLineTo(16.249f)
                curveTo(2.00391f, 15.007f, 3.01091f, 14f, 4.25293f, 14f)
                horizontalLineTo(12.1611f)
                close()
                moveTo(10f, 2.00488f)
                curveTo(12.7614f, 2.00488f, 15f, 4.24346f, 15f, 7.00488f)
                curveTo(14.9999f, 9.76619f, 12.7613f, 12.0049f, 10f, 12.0049f)
                curveTo(7.23883f, 12.0047f, 5.00013f, 9.76607f, 5f, 7.00488f)
                curveTo(5f, 4.24358f, 7.23874f, 2.00508f, 10f, 2.00488f)
                close()
                moveTo(10f, 3.50488f)
                curveTo(8.06717f, 3.50508f, 6.5f, 5.07201f, 6.5f, 7.00488f)
                curveTo(6.50013f, 8.93765f, 8.06725f, 10.5047f, 10f, 10.5049f)
                curveTo(11.9329f, 10.5049f, 13.4999f, 8.93777f, 13.5f, 7.00488f)
                curveTo(13.5f, 5.07189f, 11.933f, 3.50488f, 10f, 3.50488f)
                close()
            }
        }.build()

        return _FluentuiSystemIconsPersonShield!!
    }

private var _FluentuiSystemIconsPersonShield: ImageVector? = null