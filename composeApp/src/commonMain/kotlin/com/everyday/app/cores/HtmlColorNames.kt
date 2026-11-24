package com.everyday.app.cores

data class ColorNameGroup(
    val title: String,
    val colors: List<NamedSwatch>,
)

val htmlColorGroups: List<ColorNameGroup> = listOf(
    ColorNameGroup(
        "Vermelhos",
        listOf(
            NamedSwatch("IndianRed", "#CD5C5C"), NamedSwatch("LightCoral", "#F08080"),
            NamedSwatch("Salmon", "#FA8072"), NamedSwatch("DarkSalmon", "#E9967A"),
            NamedSwatch("LightSalmon", "#FFA07A"), NamedSwatch("Crimson", "#DC143C"),
            NamedSwatch("Red", "#FF0000"), NamedSwatch("FireBrick", "#B22222"),
            NamedSwatch("DarkRed", "#8B0000"),
        ),
    ),
    ColorNameGroup(
        "Rosas",
        listOf(
            NamedSwatch("Pink", "#FFC0CB"), NamedSwatch("LightPink", "#FFB6C1"),
            NamedSwatch("HotPink", "#FF69B4"), NamedSwatch("DeepPink", "#FF1493"),
            NamedSwatch("MediumVioletRed", "#C71585"), NamedSwatch("PaleVioletRed", "#DB7093"),
        ),
    ),
    ColorNameGroup(
        "Laranjas",
        listOf(
            NamedSwatch("LightSalmon", "#FFA07A"), NamedSwatch("Coral", "#FF7F50"),
            NamedSwatch("Tomato", "#FF6347"), NamedSwatch("OrangeRed", "#FF4500"),
            NamedSwatch("DarkOrange", "#FF8C00"), NamedSwatch("Orange", "#FFA500"),
        ),
    ),
    ColorNameGroup(
        "Amarelos",
        listOf(
            NamedSwatch("Gold", "#FFD700"), NamedSwatch("Yellow", "#FFFF00"),
            NamedSwatch("LightYellow", "#FFFFE0"), NamedSwatch("LemonChiffon", "#FFFACD"),
            NamedSwatch("LightGoldenrodYellow", "#FAFAD2"), NamedSwatch("PapayaWhip", "#FFEFD5"),
            NamedSwatch("Moccasin", "#FFE4B5"), NamedSwatch("PeachPuff", "#FFDAB9"),
            NamedSwatch("PaleGoldenrod", "#EEE8AA"), NamedSwatch("Khaki", "#F0E68C"),
            NamedSwatch("DarkKhaki", "#BDB76B"),
        ),
    ),
    ColorNameGroup(
        "Roxos",
        listOf(
            NamedSwatch("Lavender", "#E6E6FA"), NamedSwatch("Thistle", "#D8BFD8"),
            NamedSwatch("Plum", "#DDA0DD"), NamedSwatch("Violet", "#EE82EE"),
            NamedSwatch("Orchid", "#DA70D6"), NamedSwatch("Fuchsia", "#FF00FF"),
            NamedSwatch("Magenta", "#FF00FF"), NamedSwatch("MediumOrchid", "#BA55D3"),
            NamedSwatch("MediumPurple", "#9370DB"), NamedSwatch("RebeccaPurple", "#663399"),
            NamedSwatch("BlueViolet", "#8A2BE2"), NamedSwatch("DarkViolet", "#9400D3"),
            NamedSwatch("DarkOrchid", "#9932CC"), NamedSwatch("DarkMagenta", "#8B008B"),
            NamedSwatch("Purple", "#800080"), NamedSwatch("Indigo", "#4B0082"),
            NamedSwatch("SlateBlue", "#6A5ACD"), NamedSwatch("DarkSlateBlue", "#483D8B"),
            NamedSwatch("MediumSlateBlue", "#7B68EE"),
        ),
    ),
    ColorNameGroup(
        "Verdes",
        listOf(
            NamedSwatch("GreenYellow", "#ADFF2F"), NamedSwatch("Chartreuse", "#7FFF00"),
            NamedSwatch("LawnGreen", "#7CFC00"), NamedSwatch("Lime", "#00FF00"),
            NamedSwatch("LimeGreen", "#32CD32"), NamedSwatch("PaleGreen", "#98FB98"),
            NamedSwatch("LightGreen", "#90EE90"), NamedSwatch("MediumSpringGreen", "#00FA9A"),
            NamedSwatch("SpringGreen", "#00FF7F"), NamedSwatch("MediumSeaGreen", "#3CB371"),
            NamedSwatch("SeaGreen", "#2E8B57"), NamedSwatch("ForestGreen", "#228B22"),
            NamedSwatch("Green", "#008000"), NamedSwatch("DarkGreen", "#006400"),
            NamedSwatch("YellowGreen", "#9ACD32"), NamedSwatch("OliveDrab", "#6B8E23"),
            NamedSwatch("Olive", "#808000"), NamedSwatch("DarkOliveGreen", "#556B2F"),
            NamedSwatch("MediumAquamarine", "#66CDAA"), NamedSwatch("DarkSeaGreen", "#8FBC8F"),
            NamedSwatch("LightSeaGreen", "#20B2AA"), NamedSwatch("DarkCyan", "#008B8B"),
            NamedSwatch("Teal", "#008080"),
        ),
    ),
    ColorNameGroup(
        "Azuis",
        listOf(
            NamedSwatch("Aqua", "#00FFFF"), NamedSwatch("Cyan", "#00FFFF"),
            NamedSwatch("LightCyan", "#E0FFFF"), NamedSwatch("PaleTurquoise", "#AFEEEE"),
            NamedSwatch("Aquamarine", "#7FFFD4"), NamedSwatch("Turquoise", "#40E0D0"),
            NamedSwatch("MediumTurquoise", "#48D1CC"), NamedSwatch("DarkTurquoise", "#00CED1"),
            NamedSwatch("CadetBlue", "#5F9EA0"), NamedSwatch("SteelBlue", "#4682B4"),
            NamedSwatch("LightSteelBlue", "#B0C4DE"), NamedSwatch("PowderBlue", "#B0E0E6"),
            NamedSwatch("LightBlue", "#ADD8E6"), NamedSwatch("SkyBlue", "#87CEEB"),
            NamedSwatch("LightSkyBlue", "#87CEFA"), NamedSwatch("DeepSkyBlue", "#00BFFF"),
            NamedSwatch("DodgerBlue", "#1E90FF"), NamedSwatch("CornflowerBlue", "#6495ED"),
            NamedSwatch("MediumSlateBlue", "#7B68EE"), NamedSwatch("RoyalBlue", "#4169E1"),
            NamedSwatch("Blue", "#0000FF"), NamedSwatch("MediumBlue", "#0000CD"),
            NamedSwatch("DarkBlue", "#00008B"), NamedSwatch("Navy", "#000080"),
            NamedSwatch("MidnightBlue", "#191970"),
        ),
    ),
    ColorNameGroup(
        "Marrons",
        listOf(
            NamedSwatch("Cornsilk", "#FFF8DC"), NamedSwatch("BlanchedAlmond", "#FFEBCD"),
            NamedSwatch("Bisque", "#FFE4C4"), NamedSwatch("NavajoWhite", "#FFDEAD"),
            NamedSwatch("Wheat", "#F5DEB3"), NamedSwatch("BurlyWood", "#DEB887"),
            NamedSwatch("Tan", "#D2B48C"), NamedSwatch("RosyBrown", "#BC8F8F"),
            NamedSwatch("SandyBrown", "#F4A460"), NamedSwatch("Goldenrod", "#DAA520"),
            NamedSwatch("DarkGoldenrod", "#B8860B"), NamedSwatch("Peru", "#CD853F"),
            NamedSwatch("Chocolate", "#D2691E"), NamedSwatch("SaddleBrown", "#8B4513"),
            NamedSwatch("Sienna", "#A0522D"), NamedSwatch("Brown", "#A52A2A"),
            NamedSwatch("Maroon", "#800000"),
        ),
    ),
    ColorNameGroup(
        "Brancos",
        listOf(
            NamedSwatch("White", "#FFFFFF"), NamedSwatch("Snow", "#FFFAFA"),
            NamedSwatch("Honeydew", "#F0FFF0"), NamedSwatch("MintCream", "#F5FFFA"),
            NamedSwatch("Azure", "#F0FFFF"), NamedSwatch("AliceBlue", "#F0F8FF"),
            NamedSwatch("GhostWhite", "#F8F8FF"), NamedSwatch("WhiteSmoke", "#F5F5F5"),
            NamedSwatch("Seashell", "#FFF5EE"), NamedSwatch("Beige", "#F5F5DC"),
            NamedSwatch("OldLace", "#FDF5E6"), NamedSwatch("FloralWhite", "#FFFAF0"),
            NamedSwatch("Ivory", "#FFFFF0"), NamedSwatch("AntiqueWhite", "#FAEBD7"),
            NamedSwatch("Linen", "#FAF0E6"), NamedSwatch("LavenderBlush", "#FFF0F5"),
            NamedSwatch("MistyRose", "#FFE4E1"),
        ),
    ),
    ColorNameGroup(
        "Cinzas",
        listOf(
            NamedSwatch("Gainsboro", "#DCDCDC"), NamedSwatch("LightGray", "#D3D3D3"),
            NamedSwatch("Silver", "#C0C0C0"), NamedSwatch("DarkGray", "#A9A9A9"),
            NamedSwatch("Gray", "#808080"), NamedSwatch("DimGray", "#696969"),
            NamedSwatch("LightSlateGray", "#778899"), NamedSwatch("SlateGray", "#708090"),
            NamedSwatch("DarkSlateGray", "#2F4F4F"), NamedSwatch("Black", "#000000"),
        ),
    ),
)

fun filterHtmlColorGroups(query: String): List<ColorNameGroup> {
    val q = query.trim()
    if (q.isEmpty()) return htmlColorGroups
    return htmlColorGroups.mapNotNull { group ->
        val matched = group.colors.filter {
            it.name.contains(q, ignoreCase = true) || it.hex.contains(q, ignoreCase = true)
        }
        if (matched.isEmpty()) null else group.copy(colors = matched)
    }
}
