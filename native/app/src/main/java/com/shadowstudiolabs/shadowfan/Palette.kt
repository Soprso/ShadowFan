package com.shadowstudiolabs.shadowfan

import androidx.compose.ui.graphics.Color

data class Palette(val id: String, val label: String, val swatch: Color, val blade: Color,
    val rim: Color, val hub: Color, val stem: Color, val base: Color, val air: Color)

val palettes = listOf(
    Palette("ocean", "Ocean Blue", Color(0xff5AA9D6), Color(0xff62B4DE), Color(0xff78C1E5), Color(0xff398CB9), Color(0xff8CC9E5), Color(0xff78BBDF), Color(0xffDDF5FF)),
    Palette("mint", "Mint", Color(0xff71C8AE), Color(0xff71C8AE), Color(0xff8DD7C0), Color(0xff4CA98D), Color(0xffA7D8C8), Color(0xff8FCDB9), Color(0xffF1FFF8)),
    Palette("lavender", "Lavender", Color(0xffA995D7), Color(0xffA995D7), Color(0xffBDADE3), Color(0xff8167B6), Color(0xffC9BDE6), Color(0xffB8A9DF), Color(0xffF5F0FF)),
    Palette("coral", "Coral", Color(0xffE38B7B), Color(0xffE38B7B), Color(0xffEEAE9F), Color(0xffC86559), Color(0xffF0B5A9), Color(0xffEAA092), Color(0xffFFF3F0)),
    Palette("yellow", "Warm Yellow", Color(0xffD9B65A), Color(0xffD9B65A), Color(0xffE8CF81), Color(0xffB68B2F), Color(0xffECD898), Color(0xffE2C670), Color(0xffFFFBE9)),
    Palette("rose", "Rose", Color(0xffD78AA8), Color(0xffD78AA8), Color(0xffE5A8BE), Color(0xffB9587E), Color(0xffE8B5C8), Color(0xffDE9CB7), Color(0xffFFF2F7)),
    Palette("silver", "White Silver", Color(0xffB8C5C6), Color(0xffBDCACA), Color(0xffD6E0E0), Color(0xff8E9E9F), Color(0xffD9E2E1), Color(0xffC7D1D0), Color(0xffFFFFFF)),
)
