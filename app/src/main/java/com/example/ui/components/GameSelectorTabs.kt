package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localization.ArenaLocalization
import com.example.model.EsportsGame
import com.example.model.MatchMode
import com.example.ui.theme.ArenaTheme

@Composable
fun GameSelectorTabs(
    selectedGame: EsportsGame,
    freeFireCount: Int,
    bgmiCount: Int,
    selectedModeFilter: MatchMode?,
    onSelectGame: (EsportsGame) -> Unit,
    onSelectModeFilter: (MatchMode?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = ArenaTheme.extended
    val strings = ArenaLocalization.strings

    Column(modifier = modifier.fillMaxWidth()) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, extended.cardBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                GameTabButton(
                    title = EsportsGame.FREE_FIRE.displayName,
                    count = freeFireCount,
                    selected = selectedGame == EsportsGame.FREE_FIRE,
                    accentColor = extended.freeFireAccent,
                    containerColor = extended.freeFireContainer,
                    icon = Icons.Filled.LocalFireDepartment,
                    testTag = "tab_free_fire",
                    onClick = { onSelectGame(EsportsGame.FREE_FIRE) },
                    modifier = Modifier.weight(1f),
                )
                GameTabButton(
                    title = EsportsGame.BGMI.displayName,
                    count = bgmiCount,
                    selected = selectedGame == EsportsGame.BGMI,
                    accentColor = extended.bgmiAccent,
                    containerColor = extended.bgmiContainer,
                    icon = Icons.Filled.MilitaryTech,
                    testTag = "tab_bgmi",
                    onClick = { onSelectGame(EsportsGame.BGMI) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val activeAccent = if (selectedGame == EsportsGame.FREE_FIRE) {
                extended.freeFireAccent
            } else {
                extended.bgmiAccent
            }

            ModeFilterPill(
                label = strings.allModes,
                selected = selectedModeFilter == null,
                accentColor = activeAccent,
                testTag = "filter_mode_all",
                onClick = { onSelectModeFilter(null) },
            )
            MatchMode.entries.forEach { mode ->
                ModeFilterPill(
                    label = strings.modeLabel(mode),
                    selected = selectedModeFilter == mode,
                    accentColor = activeAccent,
                    testTag = "filter_mode_${mode.name.lowercase()}",
                    onClick = {
                        onSelectModeFilter(if (selectedModeFilter == mode) null else mode)
                    },
                )
            }
        }
    }
}

@Composable
private fun GameTabButton(
    title: String,
    count: Int,
    selected: Boolean,
    accentColor: Color,
    containerColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) containerColor else Color.Transparent,
        animationSpec = spring(),
        label = "tabBg",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = spring(),
        label = "tabContent",
    )
    val borderStroke = if (selected) BorderStroke(1.5.dp, accentColor.copy(alpha = 0.85f)) else null

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = backgroundColor,
        border = borderStroke,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "$title tab icon",
                tint = contentColor,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                ),
                color = if (selected) MaterialTheme.colorScheme.onSurface else contentColor,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (selected) accentColor.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeFilterPill(
    label: String,
    selected: Boolean,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
            )
        },
        shape = RoundedCornerShape(10.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = accentColor.copy(alpha = 0.24f),
            selectedLabelColor = accentColor,
            containerColor = MaterialTheme.colorScheme.surface,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = ArenaTheme.extended.cardBorder,
            selectedBorderColor = accentColor,
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag),
    )
}
