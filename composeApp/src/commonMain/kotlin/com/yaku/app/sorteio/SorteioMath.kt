package com.yaku.app.sorteio

import kotlin.random.Random

fun parseSorteioNames(text: String): List<String> =
    text.lines()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()

fun drawSorteio(names: List<String>, count: Int, random: Random = Random.Default): List<String> =
    if (names.isEmpty()) {
        emptyList()
    } else {
        names.shuffled(random).take(count.coerceIn(1, names.size))
    }
