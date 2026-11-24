package com.everyday.app.cores

data class NamedSwatch(
    val name: String,
    val hex: String,
)

enum class PaletteFamily(val title: String) {
    Tailwind("Tailwind"),
    Flat("Flat"),
    Material("Material"),
    WebSafe("Web Safe"),
}

fun swatchesFor(family: PaletteFamily): List<NamedSwatch> = when (family) {
    PaletteFamily.Tailwind -> TAILWIND_SWATCHES
    PaletteFamily.Flat -> FLAT_SWATCHES
    PaletteFamily.Material -> MATERIAL_SWATCHES
    PaletteFamily.WebSafe -> webSafeSwatches()
}

private fun shade(family: String, steps: List<Pair<String, String>>): List<NamedSwatch> =
    steps.map { (step, hex) -> NamedSwatch("$family-$step", hex) }

private val TAILWIND_SWATCHES: List<NamedSwatch> = buildList {
    addAll(
        shade(
            "slate",
            listOf(
                "50" to "#F8FAFC", "100" to "#F1F5F9", "200" to "#E2E8F0", "300" to "#CBD5E1",
                "400" to "#94A3B8", "500" to "#64748B", "600" to "#475569", "700" to "#334155",
                "800" to "#1E293B", "900" to "#0F172A", "950" to "#020617",
            ),
        ),
    )
    addAll(
        shade(
            "gray",
            listOf(
                "50" to "#F9FAFB", "100" to "#F3F4F6", "200" to "#E5E7EB", "300" to "#D1D5DB",
                "400" to "#9CA3AF", "500" to "#6B7280", "600" to "#4B5563", "700" to "#374151",
                "800" to "#1F2937", "900" to "#111827", "950" to "#030712",
            ),
        ),
    )
    addAll(
        shade(
            "zinc",
            listOf(
                "50" to "#FAFAFA", "100" to "#F4F4F5", "200" to "#E4E4E7", "300" to "#D4D4D8",
                "400" to "#A1A1AA", "500" to "#71717A", "600" to "#52525B", "700" to "#3F3F46",
                "800" to "#27272A", "900" to "#18181B", "950" to "#09090B",
            ),
        ),
    )
    addAll(
        shade(
            "neutral",
            listOf(
                "50" to "#FAFAFA", "100" to "#F5F5F5", "200" to "#E5E5E5", "300" to "#D4D4D4",
                "400" to "#A3A3A3", "500" to "#737373", "600" to "#525252", "700" to "#404040",
                "800" to "#262626", "900" to "#171717", "950" to "#0A0A0A",
            ),
        ),
    )
    addAll(
        shade(
            "stone",
            listOf(
                "50" to "#FAFAF9", "100" to "#F5F5F4", "200" to "#E7E5E4", "300" to "#D6D3D1",
                "400" to "#A8A29E", "500" to "#78716C", "600" to "#57534E", "700" to "#44403C",
                "800" to "#292524", "900" to "#1C1917", "950" to "#0C0A09",
            ),
        ),
    )
    addAll(
        shade(
            "red",
            listOf(
                "50" to "#FEF2F2", "100" to "#FEE2E2", "200" to "#FECACA", "300" to "#FCA5A5",
                "400" to "#F87171", "500" to "#EF4444", "600" to "#DC2626", "700" to "#B91C1C",
                "800" to "#991B1B", "900" to "#7F1D1D", "950" to "#450A0A",
            ),
        ),
    )
    addAll(
        shade(
            "orange",
            listOf(
                "50" to "#FFF7ED", "100" to "#FFEDD5", "200" to "#FED7AA", "300" to "#FDBA74",
                "400" to "#FB923C", "500" to "#F97316", "600" to "#EA580C", "700" to "#C2410C",
                "800" to "#9A3412", "900" to "#7C2D12", "950" to "#431407",
            ),
        ),
    )
    addAll(
        shade(
            "amber",
            listOf(
                "50" to "#FFFBEB", "100" to "#FEF3C7", "200" to "#FDE68A", "300" to "#FCD34D",
                "400" to "#FBBF24", "500" to "#F59E0B", "600" to "#D97706", "700" to "#B45309",
                "800" to "#92400E", "900" to "#78350F", "950" to "#451A03",
            ),
        ),
    )
    addAll(
        shade(
            "yellow",
            listOf(
                "50" to "#FEFCE8", "100" to "#FEF9C3", "200" to "#FEF08A", "300" to "#FDE047",
                "400" to "#FACC15", "500" to "#EAB308", "600" to "#CA8A04", "700" to "#A16207",
                "800" to "#854D0E", "900" to "#713F12", "950" to "#422006",
            ),
        ),
    )
    addAll(
        shade(
            "lime",
            listOf(
                "50" to "#F7FEE7", "100" to "#ECFCCB", "200" to "#D9F99D", "300" to "#BEF264",
                "400" to "#A3E635", "500" to "#84CC16", "600" to "#65A30D", "700" to "#4D7C0F",
                "800" to "#3F6212", "900" to "#365314", "950" to "#1A2E05",
            ),
        ),
    )
    addAll(
        shade(
            "green",
            listOf(
                "50" to "#F0FDF4", "100" to "#DCFCE7", "200" to "#BBF7D0", "300" to "#86EFAC",
                "400" to "#4ADE80", "500" to "#22C55E", "600" to "#16A34A", "700" to "#15803D",
                "800" to "#166534", "900" to "#14532D", "950" to "#052E16",
            ),
        ),
    )
    addAll(
        shade(
            "emerald",
            listOf(
                "50" to "#ECFDF5", "100" to "#D1FAE5", "200" to "#A7F3D0", "300" to "#6EE7B7",
                "400" to "#34D399", "500" to "#10B981", "600" to "#059669", "700" to "#047857",
                "800" to "#065F46", "900" to "#064E3B", "950" to "#022C22",
            ),
        ),
    )
    addAll(
        shade(
            "teal",
            listOf(
                "50" to "#F0FDFA", "100" to "#CCFBF1", "200" to "#99F6E4", "300" to "#5EEAD4",
                "400" to "#2DD4BF", "500" to "#14B8A6", "600" to "#0D9488", "700" to "#0F766E",
                "800" to "#115E59", "900" to "#134E4A", "950" to "#042F2E",
            ),
        ),
    )
    addAll(
        shade(
            "cyan",
            listOf(
                "50" to "#ECFEFF", "100" to "#CFFAFE", "200" to "#A5F3FC", "300" to "#67E8F9",
                "400" to "#22D3EE", "500" to "#06B6D4", "600" to "#0891B2", "700" to "#0E7490",
                "800" to "#155E75", "900" to "#164E63", "950" to "#083344",
            ),
        ),
    )
    addAll(
        shade(
            "sky",
            listOf(
                "50" to "#F0F9FF", "100" to "#E0F2FE", "200" to "#BAE6FD", "300" to "#7DD3FC",
                "400" to "#38BDF8", "500" to "#0EA5E9", "600" to "#0284C7", "700" to "#0369A1",
                "800" to "#075985", "900" to "#0C4A6E", "950" to "#082F49",
            ),
        ),
    )
    addAll(
        shade(
            "blue",
            listOf(
                "50" to "#EFF6FF", "100" to "#DBEAFE", "200" to "#BFDBFE", "300" to "#93C5FD",
                "400" to "#60A5FA", "500" to "#3B82F6", "600" to "#2563EB", "700" to "#1D4ED8",
                "800" to "#1E40AF", "900" to "#1E3A8A", "950" to "#172554",
            ),
        ),
    )
    addAll(
        shade(
            "indigo",
            listOf(
                "50" to "#EEF2FF", "100" to "#E0E7FF", "200" to "#C7D2FE", "300" to "#A5B4FC",
                "400" to "#818CF8", "500" to "#6366F1", "600" to "#4F46E5", "700" to "#4338CA",
                "800" to "#3730A3", "900" to "#312E81", "950" to "#1E1B4B",
            ),
        ),
    )
    addAll(
        shade(
            "violet",
            listOf(
                "50" to "#F5F3FF", "100" to "#EDE9FE", "200" to "#DDD6FE", "300" to "#C4B5FD",
                "400" to "#A78BFA", "500" to "#8B5CF6", "600" to "#7C3AED", "700" to "#6D28D9",
                "800" to "#5B21B6", "900" to "#4C1D95", "950" to "#2E1065",
            ),
        ),
    )
    addAll(
        shade(
            "purple",
            listOf(
                "50" to "#FAF5FF", "100" to "#F3E8FF", "200" to "#E9D5FF", "300" to "#D8B4FE",
                "400" to "#C084FC", "500" to "#A855F7", "600" to "#9333EA", "700" to "#7E22CE",
                "800" to "#6B21A8", "900" to "#581C87", "950" to "#3B0764",
            ),
        ),
    )
    addAll(
        shade(
            "fuchsia",
            listOf(
                "50" to "#FDF4FF", "100" to "#FAE8FF", "200" to "#F5D0FE", "300" to "#F0ABFC",
                "400" to "#E879F9", "500" to "#D946EF", "600" to "#C026D3", "700" to "#A21CAF",
                "800" to "#86198F", "900" to "#701A75", "950" to "#4A044E",
            ),
        ),
    )
    addAll(
        shade(
            "pink",
            listOf(
                "50" to "#FDF2F8", "100" to "#FCE7F3", "200" to "#FBCFE8", "300" to "#F9A8D4",
                "400" to "#F472B6", "500" to "#EC4899", "600" to "#DB2777", "700" to "#BE185D",
                "800" to "#9D174D", "900" to "#831843", "950" to "#500724",
            ),
        ),
    )
    addAll(
        shade(
            "rose",
            listOf(
                "50" to "#FFF1F2", "100" to "#FFE4E6", "200" to "#FECDD3", "300" to "#FDA4AF",
                "400" to "#FB7185", "500" to "#F43F5E", "600" to "#E11D48", "700" to "#BE123C",
                "800" to "#9F1239", "900" to "#881337", "950" to "#4C0519",
            ),
        ),
    )
}

private val FLAT_SWATCHES: List<NamedSwatch> = listOf(
    NamedSwatch("Turquoise", "#1ABC9C"), NamedSwatch("Green Sea", "#16A085"),
    NamedSwatch("Emerald", "#2ECC71"), NamedSwatch("Nephritis", "#27AE60"),
    NamedSwatch("Peter River", "#3498DB"), NamedSwatch("Belize Hole", "#2980B9"),
    NamedSwatch("Amethyst", "#9B59B6"), NamedSwatch("Wisteria", "#8E44AD"),
    NamedSwatch("Wet Asphalt", "#34495E"), NamedSwatch("Midnight Blue", "#2C3E50"),
    NamedSwatch("Sun Flower", "#F1C40F"), NamedSwatch("Orange", "#F39C12"),
    NamedSwatch("Carrot", "#E67E22"), NamedSwatch("Pumpkin", "#D35400"),
    NamedSwatch("Alizarin", "#E74C3C"), NamedSwatch("Pomegranate", "#C0392B"),
    NamedSwatch("Clouds", "#ECF0F1"), NamedSwatch("Silver", "#BDC3C7"),
    NamedSwatch("Concrete", "#95A5A6"), NamedSwatch("Asbestos", "#7F8C8D"),
    NamedSwatch("Flat Red", "#FF6B6B"), NamedSwatch("Flat Pink", "#FF8E8E"),
    NamedSwatch("Flat Coral", "#FF9F43"), NamedSwatch("Flat Gold", "#FECA57"),
    NamedSwatch("Flat Lime", "#A3CB38"), NamedSwatch("Flat Mint", "#26DE81"),
    NamedSwatch("Flat Aqua", "#2BCBBA"), NamedSwatch("Flat Sky", "#45AAF2"),
    NamedSwatch("Flat Indigo", "#4B7BEC"), NamedSwatch("Flat Violet", "#A55EEA"),
    NamedSwatch("Flat Grape", "#82589F"), NamedSwatch("Flat Navy", "#2C2C54"),
    NamedSwatch("Flat Charcoal", "#2F3542"), NamedSwatch("Flat Steel", "#57606F"),
    NamedSwatch("Flat Fog", "#DFE4EA"), NamedSwatch("Flat Snow", "#F1F2F6"),
    NamedSwatch("Soft Peach", "#FFCCCC"), NamedSwatch("Soft Sand", "#FFEAA7"),
    NamedSwatch("Soft Sage", "#C8E6C9"), NamedSwatch("Soft Sky", "#BBDEFB"),
    NamedSwatch("Soft Lilac", "#E1BEE7"), NamedSwatch("Soft Rose", "#F8BBD0"),
)

private fun materialShade(name: String, colors: Map<String, String>): List<NamedSwatch> =
    colors.map { (step, hex) -> NamedSwatch("$name $step", hex) }

private val MATERIAL_SWATCHES: List<NamedSwatch> = buildList {
    addAll(
        materialShade(
            "Red",
            mapOf(
                "50" to "#FFEBEE", "100" to "#FFCDD2", "200" to "#EF9A9A", "300" to "#E57373",
                "400" to "#EF5350", "500" to "#F44336", "600" to "#E53935", "700" to "#D32F2F",
                "800" to "#C62828", "900" to "#B71C1C", "A100" to "#FF8A80", "A200" to "#FF5252",
                "A400" to "#FF1744", "A700" to "#D50000",
            ),
        ),
    )
    addAll(
        materialShade(
            "Pink",
            mapOf(
                "50" to "#FCE4EC", "100" to "#F8BBD0", "200" to "#F48FB1", "300" to "#F06292",
                "400" to "#EC407A", "500" to "#E91E63", "600" to "#D81B60", "700" to "#C2185B",
                "800" to "#AD1457", "900" to "#880E4F", "A100" to "#FF80AB", "A200" to "#FF4081",
                "A400" to "#F50057", "A700" to "#C51162",
            ),
        ),
    )
    addAll(
        materialShade(
            "Purple",
            mapOf(
                "50" to "#F3E5F5", "100" to "#E1BEE7", "200" to "#CE93D8", "300" to "#BA68C8",
                "400" to "#AB47BC", "500" to "#9C27B0", "600" to "#8E24AA", "700" to "#7B1FA2",
                "800" to "#6A1B9A", "900" to "#4A148C", "A100" to "#EA80FC", "A200" to "#E040FB",
                "A400" to "#D500F9", "A700" to "#AA00FF",
            ),
        ),
    )
    addAll(
        materialShade(
            "Deep Purple",
            mapOf(
                "50" to "#EDE7F6", "100" to "#D1C4E9", "200" to "#B39DDB", "300" to "#9575CD",
                "400" to "#7E57C2", "500" to "#673AB7", "600" to "#5E35B1", "700" to "#512DA8",
                "800" to "#4527A0", "900" to "#311B92", "A100" to "#B388FF", "A200" to "#7C4DFF",
                "A400" to "#651FFF", "A700" to "#6200EA",
            ),
        ),
    )
    addAll(
        materialShade(
            "Indigo",
            mapOf(
                "50" to "#E8EAF6", "100" to "#C5CAE9", "200" to "#9FA8DA", "300" to "#7986CB",
                "400" to "#5C6BC0", "500" to "#3F51B5", "600" to "#3949AB", "700" to "#303F9F",
                "800" to "#283593", "900" to "#1A237E", "A100" to "#8C9EFF", "A200" to "#536DFE",
                "A400" to "#3D5AFE", "A700" to "#304FFE",
            ),
        ),
    )
    addAll(
        materialShade(
            "Blue",
            mapOf(
                "50" to "#E3F2FD", "100" to "#BBDEFB", "200" to "#90CAF9", "300" to "#64B5F6",
                "400" to "#42A5F5", "500" to "#2196F3", "600" to "#1E88E5", "700" to "#1976D2",
                "800" to "#1565C0", "900" to "#0D47A1", "A100" to "#82B1FF", "A200" to "#448AFF",
                "A400" to "#2979FF", "A700" to "#2962FF",
            ),
        ),
    )
    addAll(
        materialShade(
            "Light Blue",
            mapOf(
                "50" to "#E1F5FE", "100" to "#B3E5FC", "200" to "#81D4FA", "300" to "#4FC3F7",
                "400" to "#29B6F6", "500" to "#03A9F4", "600" to "#039BE5", "700" to "#0288D1",
                "800" to "#0277BD", "900" to "#01579B", "A100" to "#80D8FF", "A200" to "#40C4FF",
                "A400" to "#00B0FF", "A700" to "#0091EA",
            ),
        ),
    )
    addAll(
        materialShade(
            "Cyan",
            mapOf(
                "50" to "#E0F7FA", "100" to "#B2EBF2", "200" to "#80DEEA", "300" to "#4DD0E1",
                "400" to "#26C6DA", "500" to "#00BCD4", "600" to "#00ACC1", "700" to "#0097A7",
                "800" to "#00838F", "900" to "#006064", "A100" to "#84FFFF", "A200" to "#18FFFF",
                "A400" to "#00E5FF", "A700" to "#00B8D4",
            ),
        ),
    )
    addAll(
        materialShade(
            "Teal",
            mapOf(
                "50" to "#E0F2F1", "100" to "#B2DFDB", "200" to "#80CBC4", "300" to "#4DB6AC",
                "400" to "#26A69A", "500" to "#009688", "600" to "#00897B", "700" to "#00796B",
                "800" to "#00695C", "900" to "#004D40", "A100" to "#A7FFEB", "A200" to "#64FFDA",
                "A400" to "#1DE9B6", "A700" to "#00BFA5",
            ),
        ),
    )
    addAll(
        materialShade(
            "Green",
            mapOf(
                "50" to "#E8F5E9", "100" to "#C8E6C9", "200" to "#A5D6A7", "300" to "#81C784",
                "400" to "#66BB6A", "500" to "#4CAF50", "600" to "#43A047", "700" to "#388E3C",
                "800" to "#2E7D32", "900" to "#1B5E20", "A100" to "#B9F6CA", "A200" to "#69F0AE",
                "A400" to "#00E676", "A700" to "#00C853",
            ),
        ),
    )
    addAll(
        materialShade(
            "Light Green",
            mapOf(
                "50" to "#F1F8E9", "100" to "#DCEDC8", "200" to "#C5E1A5", "300" to "#AED581",
                "400" to "#9CCC65", "500" to "#8BC34A", "600" to "#7CB342", "700" to "#689F38",
                "800" to "#558B2F", "900" to "#33691E", "A100" to "#CCFF90", "A200" to "#B2FF59",
                "A400" to "#76FF03", "A700" to "#64DD17",
            ),
        ),
    )
    addAll(
        materialShade(
            "Lime",
            mapOf(
                "50" to "#F9FBE7", "100" to "#F0F4C3", "200" to "#E6EE9C", "300" to "#DCE775",
                "400" to "#D4E157", "500" to "#CDDC39", "600" to "#C0CA33", "700" to "#AFB42B",
                "800" to "#9E9D24", "900" to "#827717", "A100" to "#F4FF81", "A200" to "#EEFF41",
                "A400" to "#C6FF00", "A700" to "#AEEA00",
            ),
        ),
    )
    addAll(
        materialShade(
            "Yellow",
            mapOf(
                "50" to "#FFFDE7", "100" to "#FFF9C4", "200" to "#FFF59D", "300" to "#FFF176",
                "400" to "#FFEE58", "500" to "#FFEB3B", "600" to "#FDD835", "700" to "#FBC02D",
                "800" to "#F9A825", "900" to "#F57F17", "A100" to "#FFFF8D", "A200" to "#FFFF00",
                "A400" to "#FFEA00", "A700" to "#FFD600",
            ),
        ),
    )
    addAll(
        materialShade(
            "Amber",
            mapOf(
                "50" to "#FFF8E1", "100" to "#FFECB3", "200" to "#FFE082", "300" to "#FFD54F",
                "400" to "#FFCA28", "500" to "#FFC107", "600" to "#FFB300", "700" to "#FFA000",
                "800" to "#FF8F00", "900" to "#FF6F00", "A100" to "#FFE57F", "A200" to "#FFD740",
                "A400" to "#FFC400", "A700" to "#FFAB00",
            ),
        ),
    )
    addAll(
        materialShade(
            "Orange",
            mapOf(
                "50" to "#FFF3E0", "100" to "#FFE0B2", "200" to "#FFCC80", "300" to "#FFB74D",
                "400" to "#FFA726", "500" to "#FF9800", "600" to "#FB8C00", "700" to "#F57C00",
                "800" to "#EF6C00", "900" to "#E65100", "A100" to "#FFD180", "A200" to "#FFAB40",
                "A400" to "#FF9100", "A700" to "#FF6D00",
            ),
        ),
    )
    addAll(
        materialShade(
            "Deep Orange",
            mapOf(
                "50" to "#FBE9E7", "100" to "#FFCCBC", "200" to "#FFAB91", "300" to "#FF8A65",
                "400" to "#FF7043", "500" to "#FF5722", "600" to "#F4511E", "700" to "#E64A19",
                "800" to "#D84315", "900" to "#BF360C", "A100" to "#FF9E80", "A200" to "#FF6E40",
                "A400" to "#FF3D00", "A700" to "#DD2C00",
            ),
        ),
    )
    addAll(
        materialShade(
            "Brown",
            mapOf(
                "50" to "#EFEBE9", "100" to "#D7CCC8", "200" to "#BCAAA4", "300" to "#A1887F",
                "400" to "#8D6E63", "500" to "#795548", "600" to "#6D4C41", "700" to "#5D4037",
                "800" to "#4E342E", "900" to "#3E2723",
            ),
        ),
    )
    addAll(
        materialShade(
            "Grey",
            mapOf(
                "50" to "#FAFAFA", "100" to "#F5F5F5", "200" to "#EEEEEE", "300" to "#E0E0E0",
                "400" to "#BDBDBD", "500" to "#9E9E9E", "600" to "#757575", "700" to "#616161",
                "800" to "#424242", "900" to "#212121",
            ),
        ),
    )
    addAll(
        materialShade(
            "Blue Grey",
            mapOf(
                "50" to "#ECEFF1", "100" to "#CFD8DC", "200" to "#B0BEC5", "300" to "#90A4AE",
                "400" to "#78909C", "500" to "#607D8B", "600" to "#546E7A", "700" to "#455A64",
                "800" to "#37474F", "900" to "#263238",
            ),
        ),
    )
}

private fun webSafeSwatches(): List<NamedSwatch> {
    val steps = listOf(0, 51, 102, 153, 204, 255)
    return buildList {
        for (r in steps) {
            for (g in steps) {
                for (b in steps) {
                    val hex = rgbToHex(RgbColor(r, g, b))
                    add(NamedSwatch(hex, hex))
                }
            }
        }
    }
}
