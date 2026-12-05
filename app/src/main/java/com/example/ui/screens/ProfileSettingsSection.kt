package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.AppLanguage
import com.example.data.AppPreferences
import com.example.localization.ArenaLocalization
import com.example.localization.appStringsFor
import com.example.ui.theme.ArenaTheme
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ProfileSettingsSection(
    onRequestSignOut: () -> Unit,
    isActionDisabled: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val extended = ArenaTheme.extended
    val strings = ArenaLocalization.strings
    val selectedLanguage by AppPreferences.observeLanguage(context).collectAsStateWithLifecycle()

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showRulesDialog by remember { mutableStateOf(false) }
    var showLogoutConfirmDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("profile_settings_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = strings.settingsSectionHeader,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = strings.settingsSectionHeader,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, extended.cardBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                SettingsMenuRow(
                    icon = Icons.Filled.Language,
                    iconTint = MaterialTheme.colorScheme.primary,
                    iconContainer = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    title = strings.languageTitle,
                    subtitle = selectedLanguage.formattedLabel,
                    showTrailingArrow = true,
                    enabled = !isActionDisabled,
                    onClick = { showLanguageDialog = true },
                    modifier = Modifier.testTag("settings_language_row"),
                )

                HorizontalDivider(
                    color = extended.cardBorder.copy(alpha = 0.65f),
                    modifier = Modifier.padding(horizontal = 14.dp),
                )

                SettingsMenuRow(
                    icon = Icons.AutoMirrored.Filled.HelpOutline,
                    iconTint = extended.emeraldSuccess,
                    iconContainer = extended.emeraldSuccess.copy(alpha = 0.14f),
                    title = strings.helpAndSupportTitle,
                    subtitle = strings.helpAndSupportSubtitle,
                    showTrailingArrow = true,
                    enabled = !isActionDisabled,
                    onClick = { showHelpDialog = true },
                    modifier = Modifier.testTag("settings_help_row"),
                )

                HorizontalDivider(
                    color = extended.cardBorder.copy(alpha = 0.65f),
                    modifier = Modifier.padding(horizontal = 14.dp),
                )

                SettingsMenuRow(
                    icon = Icons.Filled.Gavel,
                    iconTint = extended.victoryGold,
                    iconContainer = extended.victoryGold.copy(alpha = 0.14f),
                    title = strings.rulesAndFairPlayTitle,
                    subtitle = strings.rulesAndFairPlaySubtitle,
                    showTrailingArrow = true,
                    enabled = !isActionDisabled,
                    onClick = { showRulesDialog = true },
                    modifier = Modifier.testTag("settings_rules_row"),
                )

                HorizontalDivider(
                    color = extended.cardBorder.copy(alpha = 0.65f),
                    modifier = Modifier.padding(horizontal = 14.dp),
                )

                SettingsVersionRow(
                    versionLabel = "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                    modifier = Modifier.testTag("settings_version_row"),
                )
            }
        }

        Surface(
            onClick = { showLogoutConfirmDialog = true },
            enabled = !isActionDisabled,
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("settings_logout_button"),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.error.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = strings.logoutTitle,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column {
                        Text(
                            text = strings.logoutTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.error,
                        )
                        Text(
                            text = strings.logoutSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = strings.logoutTitle,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }

    if (showLanguageDialog) {
        LanguageSelectionDialog(
            currentLanguage = selectedLanguage,
            onSelectLanguage = { language ->
                AppPreferences.setSelectedLanguage(context, language)
                showLanguageDialog = false
                Toast.makeText(
                    context,
                    appStringsFor(language).languageUpdatedToastFormat(language.formattedLabel),
                    Toast.LENGTH_SHORT,
                ).show()
            },
            onDismiss = { showLanguageDialog = false },
        )
    }

    if (showHelpDialog) {
        HelpAndSupportDialog(
            onDismiss = { showHelpDialog = false },
        )
    }

    if (showRulesDialog) {
        RulesAndFairPlayDialog(
            onDismiss = { showRulesDialog = false },
        )
    }

    if (showLogoutConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = strings.logoutConfirmTitle,
                    tint = MaterialTheme.colorScheme.error,
                )
            },
            title = {
                Text(
                    text = strings.logoutConfirmTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            },
            text = {
                Text(
                    text = strings.logoutConfirmBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirmDialog = false
                        onRequestSignOut()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    modifier = Modifier.testTag("confirm_logout_button"),
                ) {
                    Text(strings.confirmLogoutButton)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutConfirmDialog = false },
                    modifier = Modifier.testTag("cancel_logout_button"),
                ) {
                    Text(strings.cancel)
                }
            },
            modifier = Modifier.testTag("confirm_logout_dialog"),
        )
    }
}

@Composable
private fun SettingsMenuRow(
    icon: ImageVector,
    iconTint: Color,
    iconContainer: Color,
    title: String,
    subtitle: String,
    showTrailingArrow: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (showTrailingArrow) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Open $title",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun SettingsVersionRow(
    versionLabel: String,
    modifier: Modifier = Modifier,
) {
    val extended = ArenaTheme.extended
    val strings = ArenaLocalization.strings
    Row(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(extended.cardSurfaceElevated),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = strings.appVersionInfoTitle,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column {
                Text(
                    text = strings.appVersionInfoTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = strings.appVersionInfoSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = extended.cardSurfaceElevated,
            border = BorderStroke(1.dp, extended.cardBorder),
        ) {
            Text(
                text = versionLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun LanguageSelectionDialog(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onDismiss: () -> Unit,
) {
    var pendingSelection by remember(currentLanguage) { mutableStateOf(currentLanguage) }
    val extended = ArenaTheme.extended
    val strings = ArenaLocalization.strings

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        icon = {
            Icon(
                imageVector = Icons.Filled.Language,
                contentDescription = strings.appLanguageDialogTitle,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        title = {
            Text(
                text = strings.appLanguageDialogTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.appLanguageDialogSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                AppLanguage.entries.forEach { language ->
                    val selected = language == pendingSelection
                    Surface(
                        onClick = { pendingSelection = language },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else extended.cardBorder,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("language_option_${language.code}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = { pendingSelection = language },
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = language.formattedLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = if (language == AppLanguage.ENGLISH) {
                                        strings.englishLangHint
                                    } else {
                                        strings.hindiLangHint
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSelectLanguage(pendingSelection) },
                modifier = Modifier.testTag("save_language_button"),
            ) {
                Text(strings.apply)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        },
        modifier = Modifier.testTag("language_selection_dialog"),
    )
}

@Composable
private fun HelpAndSupportDialog(
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val supportEmail = stringResource(R.string.support_email)
    val extended = ArenaTheme.extended
    val strings = ArenaLocalization.strings

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        icon = {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                contentDescription = strings.helpAndSupportTitle,
                tint = extended.emeraldSuccess,
            )
        },
        title = {
            Text(
                text = strings.helpAndSupportTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FaqItemCard(
                    question = strings.faq1Question,
                    answer = strings.faq1Answer,
                )
                FaqItemCard(
                    question = strings.faq2Question,
                    answer = strings.faq2Answer,
                )
                FaqItemCard(
                    question = strings.faq3Question,
                    answer = strings.faq3Answer,
                )

                Text(
                    text = strings.supportEmailLabelFormat(supportEmail),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )

                Button(
                    onClick = {
                        launchSupportContact(
                            context = context,
                            supportEmail = supportEmail,
                            fallbackToastMessage = strings.noEmailAppToastFormat(supportEmail),
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("contact_support_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Email,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.contactSupport,
                        maxLines = 1,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.close)
            }
        },
        modifier = Modifier.testTag("help_support_dialog"),
    )
}

@Composable
private fun RulesAndFairPlayDialog(
    onDismiss: () -> Unit,
) {
    val extended = ArenaTheme.extended
    val strings = ArenaLocalization.strings

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        icon = {
            Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = strings.rulesAndFairPlayTitle,
                tint = extended.victoryGold,
            )
        },
        title = {
            Text(
                text = strings.rulesAndFairPlayTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FaqItemCard(
                    question = strings.rule1Title,
                    answer = strings.rule1Body,
                )
                FaqItemCard(
                    question = strings.rule2Title,
                    answer = strings.rule2Body,
                )
                FaqItemCard(
                    question = strings.rule3Title,
                    answer = strings.rule3Body,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.iUnderstand)
            }
        },
        modifier = Modifier.testTag("rules_policy_dialog"),
    )
}

@Composable
private fun FaqItemCard(
    question: String,
    answer: String,
) {
    val extended = ArenaTheme.extended
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, extended.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = question,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = answer,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun launchSupportContact(
    context: Context,
    supportEmail: String,
    fallbackToastMessage: String,
) {
    val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse(
            "mailto:$supportEmail?subject=${Uri.encode("Esports Arena Support Request")}"
        )
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(emailIntent)
    } catch (_: ActivityNotFoundException) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Support Email", supportEmail))
        Toast.makeText(
            context,
            fallbackToastMessage,
            Toast.LENGTH_LONG,
        ).show()
    }
}
