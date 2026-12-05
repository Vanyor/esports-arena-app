package com.example.ui.components

import android.os.CountDownTimer
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localization.ArenaLocalization
import com.example.model.TournamentMatch
import com.example.model.formatCountdownRemaining
import com.example.ui.theme.ArenaTheme

@Composable
fun rememberMatchCountdownMillis(
    match: TournamentMatch,
    onZeroReached: () -> Unit = {},
): Long? {
    val targetMillis = match.matchStartTimeMillis
    if (match.isCompleted || targetMillis == null) return null

    var remainingMillis by remember(match.id, targetMillis) {
        mutableLongStateOf((targetMillis - System.currentTimeMillis()).coerceAtLeast(0L))
    }

    LaunchedEffect(match.id, targetMillis, remainingMillis <= 0L) {
        if (remainingMillis <= 0L) {
            onZeroReached()
        }
    }

    DisposableEffect(match.id, targetMillis, match.isCompleted) {
        val initial = (targetMillis - System.currentTimeMillis()).coerceAtLeast(0L)
        remainingMillis = initial
        if (initial <= 0L) {
            return@DisposableEffect onDispose {}
        }

        val timer = object : CountDownTimer(initial, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                remainingMillis = millisUntilFinished.coerceAtLeast(0L)
            }

            override fun onFinish() {
                remainingMillis = 0L
                onZeroReached()
            }
        }
        timer.start()
        onDispose { timer.cancel() }
    }

    return remainingMillis
}

@Composable
fun MatchCountdownBanner(
    match: TournamentMatch,
    remainingMillis: Long?,
    modifier: Modifier = Modifier,
) {
    if (match.isCompleted) return
    val hasCountdown = remainingMillis != null
    if (!hasCountdown && !match.isLive) return

    val extended = ArenaTheme.extended
    val strings = ArenaLocalization.strings
    val isLiveOrZero = match.isLive || (remainingMillis != null && remainingMillis <= 0L)

    val containerColor = if (isLiveOrZero) {
        extended.emeraldSuccess.copy(alpha = 0.14f)
    } else {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    }
    val borderColor = if (isLiveOrZero) {
        extended.emeraldSuccess.copy(alpha = 0.6f)
    } else {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
    }
    val contentColor = if (isLiveOrZero) {
        extended.emeraldSuccess
    } else {
        MaterialTheme.colorScheme.primary
    }

    val icon = when {
        isLiveOrZero && match.isJoined -> Icons.Filled.LockOpen
        isLiveOrZero -> Icons.Filled.Sensors
        else -> Icons.Filled.Timer
    }

    val leftLabel = when {
        isLiveOrZero && match.isJoined -> strings.countdownRoomInviteActive
        isLiveOrZero -> strings.countdownMatchLive
        else -> strings.countdownStartsIn
    }

    val rightLabel = when {
        isLiveOrZero && match.isJoined -> strings.statusLive
        isLiveOrZero -> strings.countdownLiveNow
        else -> formatCountdownRemaining(remainingMillis ?: 0L)
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .testTag("match_countdown_${match.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = leftLabel,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = leftLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = contentColor,
                )
            }
            Text(
                text = rightLabel,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (isLiveOrZero) extended.emeraldSuccess else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("match_countdown_value_${match.id}"),
            )
        }
    }
}
