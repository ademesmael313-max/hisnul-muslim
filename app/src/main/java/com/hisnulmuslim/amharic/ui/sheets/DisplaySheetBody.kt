package com.hisnulmuslim.amharic.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.hisnulmuslim.amharic.R
import com.hisnulmuslim.amharic.data.AppSettings
import com.hisnulmuslim.amharic.data.Dua
import com.hisnulmuslim.amharic.ui.components.DuaCard

/**
 * Reading settings, live. Every control writes straight back to the settings
 * store, and the preview below renders the same [DuaCard] the reader uses, so
 * what you feel here is what the page will look like.
 */
@Composable
fun DisplaySheetBody(
    settings: AppSettings,
    sample: Dua?,
    onArabicSize: (Float) -> Unit,
    onAmharicSize: (Float) -> Unit,
    onToggleTransliteration: (Boolean) -> Unit,
    onToggleTranslation: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 22.dp)) {
            SizeRow(
                label = stringResource(R.string.arabic_size),
                value = settings.arabicSize,
                range = 20f..40f,
                onChange = onArabicSize,
            )
            SizeRow(
                label = stringResource(R.string.amharic_size),
                value = settings.amharicSize,
                range = 13f..24f,
                onChange = onAmharicSize,
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TogglePill(
                    label = stringResource(R.string.transliteration),
                    selected = settings.showTransliteration,
                    onSelected = onToggleTransliteration,
                )
                TogglePill(
                    label = stringResource(R.string.translation),
                    selected = settings.showTranslation,
                    onSelected = onToggleTranslation,
                )
            }
            Spacer(Modifier.height(18.dp))
        }
        if (sample != null) {
            // The preview is the real card, so a size change is felt, not read.
            DuaCard(
                dua = sample,
                settings = settings,
                isFavorite = false,
                count = 0,
                onToggleFavorite = {},
                onCount = {},
                onResetCount = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 2.dp),
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SizeRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
) {
    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 12.dp),
        )
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            steps = 0,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant,
            ),
        )
    }
}

@Composable
private fun TogglePill(
    label: String,
    selected: Boolean,
    onSelected: (Boolean) -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = { onSelected(!selected) },
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        shape = MaterialTheme.shapes.small,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    )
}
