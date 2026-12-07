package com.hisnulmuslim.amharic.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.hisnulmuslim.amharic.R
import com.hisnulmuslim.amharic.ui.components.ScreenHeader
import com.hisnulmuslim.amharic.ui.components.contentSidePadding
import com.hisnulmuslim.amharic.ui.components.entrance
import com.hisnulmuslim.amharic.ui.components.glass
import com.hisnulmuslim.amharic.ui.components.glassBackdrop

@Composable
fun AboutScreen(
    appVersion: String,
    onBack: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ScreenHeader(
                title = stringResource(R.string.about_title),
                kicker = stringResource(R.string.version_label, appVersion),
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .glassBackdrop()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = contentSidePadding(), vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AboutBlock(
                title = stringResource(R.string.about_book),
                body = stringResource(R.string.about_book_body),
                modifier = Modifier.entrance(delayMillis = 40, distance = 22f),
            )
            AboutBlock(
                title = stringResource(R.string.about_content),
                body = stringResource(R.string.about_content_body),
                modifier = Modifier.entrance(delayMillis = 90, distance = 22f),
            )
            AboutBlock(
                title = stringResource(R.string.about_privacy),
                body = stringResource(R.string.about_privacy_body),
                modifier = Modifier.entrance(delayMillis = 140, distance = 22f),
            )
            AboutBlock(
                title = stringResource(R.string.about_credits),
                body = stringResource(R.string.about_credits_body),
                modifier = Modifier.entrance(delayMillis = 190, distance = 22f),
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.version_label, appVersion),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun AboutBlock(title: String, body: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .glass(RoundedCornerShape(22.dp)),
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
