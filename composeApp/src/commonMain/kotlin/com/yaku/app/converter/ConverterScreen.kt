package com.yaku.app.converter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yaku.app.data.YakuDatabase
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiBackLink
import com.yaku.app.ui.WashiIndexRow
import com.yaku.app.ui.WashiSheetHeader
import com.yaku.app.ui.YakuBackHandler

@Composable
fun ConverterScreen(
    database: YakuDatabase,
    modifier: Modifier = Modifier,
) {
    var selected by remember { mutableStateOf<ConverterCategory?>(null) }
    val exchangeClient = remember { ExchangeRateClient() }
    val repository = remember(database, exchangeClient) {
        ExchangeRateRepository(database, exchangeClient)
    }
    DisposableEffect(Unit) {
        onDispose { exchangeClient.close() }
    }
    YakuBackHandler(enabled = selected != null) {
        selected = null
    }

    when (val category = selected) {
        null -> ConverterHub(
            onOpen = { selected = it },
            modifier = modifier,
        )
        else -> ConverterDetail(
            category = category,
            repository = repository,
            onBack = { selected = null },
            modifier = modifier,
        )
    }
}

@Composable
private fun ConverterHub(
    onOpen: (ConverterCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useGrid = maxWidth >= 840.dp
        val categories = ConverterCategory.entries
        VerticalScrollContainer(
            modifier = Modifier.fillMaxSize(),
            contentPadding = if (useGrid) {
                PaddingValues(horizontal = 28.dp, vertical = 24.dp)
            } else {
                PaddingValues(24.dp)
            },
            verticalArrangement = Arrangement.Top,
        ) {
            if (useGrid) {
                WashiBackLink()
            } else {
                WashiSheetHeader(
                    title = "Conversor",
                    subtitle = "Unidades, moeda e bases",
                )
            }
            if (useGrid) {
                categories.chunked(2).forEach { rowCategories ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(40.dp),
                    ) {
                        rowCategories.forEach { category ->
                            WashiIndexRow(
                                title = category.title,
                                subtitle = category.description,
                                icon = category.icon,
                                onClick = { onOpen(category) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (rowCategories.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                categories.forEach { category ->
                    WashiIndexRow(
                        title = category.title,
                        subtitle = category.description,
                        icon = category.icon,
                        onClick = { onOpen(category) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ConverterDetail(
    category: ConverterCategory,
    repository: ExchangeRateRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    VerticalScrollContainer(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        WashiSheetHeader(
            title = category.title,
            subtitle = category.description,
            backLabel = "Voltar para conversor",
            onBack = onBack,
        )
        when (category) {
            ConverterCategory.Currency -> CurrencySection(repository = repository)
            ConverterCategory.NumberSystem -> NumberSystemSection()
            ConverterCategory.Temperature -> TemperatureSection()
            else -> MeasureSection(category = category)
        }
    }
}
