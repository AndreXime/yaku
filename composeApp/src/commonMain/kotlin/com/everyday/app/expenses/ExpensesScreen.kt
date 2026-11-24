package com.everyday.app.expenses

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.everyday.app.data.EverydayDatabase

@Composable
fun ExpensesScreen(
    database: EverydayDatabase,
    modifier: Modifier = Modifier,
) {
    Text(text = "Em breve", modifier = modifier)
}
