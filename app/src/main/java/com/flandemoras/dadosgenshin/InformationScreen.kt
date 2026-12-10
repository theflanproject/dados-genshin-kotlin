package com.flandemoras.dadosgenshin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
internal fun InformationScreen() {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Dice for Invokations · 1.0.0",
            Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
            color = Gold
        )
        InformationBlock(R.string.info_fan_title, R.string.info_fan_body)
        InformationBlock(R.string.info_ip_title, R.string.info_ip_body)
        InformationBlock(R.string.info_credits_title, R.string.info_credits_body)
        InformationBlock(R.string.info_font_title, R.string.info_font_body)
    }
}

@Composable
private fun InformationBlock(title: Int, body: Int) {
    Column(
        Modifier.fillMaxWidth().framed(Panel, Rim, 16).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(stringResource(title), Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleMedium, color = Lavender)
        Text(stringResource(body), style = MaterialTheme.typography.bodyMedium, color = Cream)
    }
}
