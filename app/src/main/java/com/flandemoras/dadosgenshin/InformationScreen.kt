package com.flandemoras.dadosgenshin

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun InformationScreen() {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Dice for Invokations · ${BuildConfig.VERSION_NAME}",
            Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
            color = Gold
        )
        InformationBlock(R.string.info_fan_title, R.string.info_fan_body)
        InformationBlock(R.string.info_ip_title, R.string.info_ip_body)
        InformationBlock(R.string.info_credits_title, R.string.info_credits_body)
        InformationBlock(R.string.info_font_title, R.string.info_font_body)
        Column {
            InformationLink(R.string.info_privacy, R.string.info_privacy_url)
            HorizontalDivider(color = Rim)
            InformationLink(R.string.info_support, R.string.info_support_url) { FlanSupportArtwork() }
        }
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

@Composable
private fun InformationLink(
    @StringRes text: Int,
    @StringRes destination: Int,
    artwork: @Composable RowScope.() -> Unit = {}
) {
    val context = LocalContext.current
    val url = stringResource(destination)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .clickable(role = Role.Button, onClickLabel = stringResource(R.string.info_open_browser)) {
                openInBrowser(context, url)
            }.padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            stringResource(text),
            Modifier.weight(1f),
            color = Lavender,
            style = MaterialTheme.typography.bodyMedium,
            textDecoration = TextDecoration.Underline
        )
        artwork()
    }
}

@Composable
private fun FlanSupportArtwork() {
    val resources = LocalContext.current.resources
    val avatar by produceState<ImageBitmap?>(null, resources) {
        value = withContext(Dispatchers.IO) {
            val options = BitmapFactory.Options().apply { inSampleSize = 8 }
            BitmapFactory.decodeResource(resources, R.drawable.flan_profile, options)?.asImageBitmap()
        }
    }
    Box(Modifier.size(34.dp).clip(CircleShape)) {
        avatar?.let { Image(it, null, Modifier.fillMaxSize()) }
    }
    Image(
        painterResource(R.drawable.flan_support), null,
        Modifier.size(28.dp).background(Cream, CircleShape).padding(3.dp)
    )
}

private fun openInBrowser(context: Context, url: String) {
    val request = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        selector = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_BROWSER)
    }
    try {
        context.startActivity(request)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, R.string.info_browser_unavailable, Toast.LENGTH_SHORT).show()
    }
}
