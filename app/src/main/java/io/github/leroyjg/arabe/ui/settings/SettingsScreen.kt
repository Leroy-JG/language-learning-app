@file:OptIn(ExperimentalMaterial3Api::class)

package io.github.leroyjg.arabe.ui.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.leroyjg.arabe.BuildConfig
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.content.InstructionSetting
import io.github.leroyjg.arabe.data.BackupFile
import io.github.leroyjg.arabe.data.Settings
import io.github.leroyjg.arabe.data.ThemeMode
import io.github.leroyjg.arabe.data.studyTotals
import io.github.leroyjg.arabe.reminder.DailyReminder
import io.github.leroyjg.arabe.reminder.ReminderKind
import io.github.leroyjg.arabe.ui.AppIcons
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.backup.BackupActions
import io.github.leroyjg.arabe.ui.backup.rememberBackupActions
import io.github.leroyjg.arabe.ui.home.studyDuration
import io.github.leroyjg.arabe.ui.report.ReportProblemDialog
import io.github.leroyjg.arabe.ui.text.ArabicText
import io.github.leroyjg.arabe.ui.text.oneLineScale
import io.github.leroyjg.arabe.ui.text.scaled
import io.github.leroyjg.arabe.ui.theme.AppTheme
import io.github.leroyjg.arabe.ui.theme.appSwitchColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Onglet « Paramètres ». Chaque réglage s'applique tout de suite. */
@Composable
fun SettingsScreen() {
    val container = LocalAppContainer.current
    val repo = container.settings
    val settings by repo.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var pendingImport by remember { mutableStateOf<BackupFile?>(null) }
    var confirmReset by rememberSaveable { mutableStateOf(false) }
    var showReport by rememberSaveable { mutableStateOf(false) }

    val msgImported = stringResource(R.string.settings_imported)
    val msgImportFailed = stringResource(R.string.settings_import_failed)
    val msgImportInvalid = stringResource(R.string.settings_import_invalid)
    val msgReset = stringResource(R.string.settings_reset_done)
    val msgReminderDenied = stringResource(R.string.settings_reminder_denied)

    // Rappels (leçons, révisions) : Android 13 et plus demandent d'abord l'autorisation d'afficher des notifications.
    fun setReminder(kind: ReminderKind, enabled: Boolean, hour: Int? = null, minute: Int? = null) {
        repo.update { s ->
            when (kind) {
                ReminderKind.LESSONS -> s.copy(
                    reminderEnabled = enabled,
                    reminderHour = hour ?: s.reminderHour,
                    reminderMinute = minute ?: s.reminderMinute,
                )
                ReminderKind.REVIEWS -> s.copy(
                    reviewReminderEnabled = enabled,
                    reviewReminderHour = hour ?: s.reviewReminderHour,
                    reviewReminderMinute = minute ?: s.reviewReminderMinute,
                )
            }
        }
        DailyReminder.syncAll(context, repo.current)
    }
    // Le rappel que l'utilisateur vient d'allumer et qui attend l'autorisation d'Android.
    var pendingKind by remember { mutableStateOf<ReminderKind?>(null) }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val kind = pendingKind
        pendingKind = null
        if (granted && kind != null) {
            setReminder(kind, true)
        } else {
            scope.launch { snackbar.showSnackbar(msgReminderDenied) }
        }
    }
    fun toggleReminder(kind: ReminderKind, on: Boolean) {
        when {
            !on -> setReminder(kind, false)
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !DailyReminder.canNotify(context) -> {
                pendingKind = kind
                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            else -> setReminder(kind, true)
        }
    }

    val backupActions = rememberBackupActions { message -> scope.launch { snackbar.showSnackbar(message) } }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val file = withContext(Dispatchers.IO) {
                    runCatching { context.contentResolver.openInputStream(uri)?.use { container.backup.read(it) } }.getOrNull()
                }
                if (file == null) snackbar.showSnackbar(msgImportInvalid) else pendingImport = file
            }
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(Modifier.fillMaxSize()) {
            Column(
                Modifier.fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    stringResource(R.string.tab_settings),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
                )

                ReportCard(onClick = { showReport = true })

                Section(stringResource(R.string.settings_section_arabic)) {
                    Box(
                        Modifier.fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(14.dp))
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            ArabicText("هٰذَا كِتَابٌ.", size = 28.sp)
                            Text(
                                stringResource(R.string.settings_preview_translation),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 6.dp),
                            )
                        }
                    }
                    SwitchRow(
                        stringResource(R.string.settings_harakat),
                        stringResource(R.string.settings_harakat_hint),
                        settings.showHarakat,
                    ) { v -> repo.update { it.copy(showHarakat = v) } }
                    SwitchRow(
                        stringResource(R.string.settings_translit),
                        stringResource(R.string.settings_translit_hint),
                        settings.showTranslit,
                    ) { v -> repo.update { it.copy(showTranslit = v) } }
                    ChoiceRow(
                        title = stringResource(R.string.settings_arabic_size),
                        options = Settings.ARABIC_SCALES,
                        labels = listOf(
                            stringResource(R.string.settings_size_small),
                            stringResource(R.string.settings_size_normal),
                            stringResource(R.string.settings_size_large),
                            stringResource(R.string.settings_size_xlarge),
                        ),
                        selected = settings.arabicScale,
                    ) { v -> repo.update { it.copy(arabicScale = v) } }
                    ChoiceRow(
                        title = stringResource(R.string.settings_instructions),
                        options = InstructionSetting.entries.toList(),
                        labels = listOf(
                            stringResource(R.string.settings_instructions_auto),
                            stringResource(R.string.settings_instructions_french),
                            stringResource(R.string.settings_instructions_arabic),
                        ),
                        selected = settings.instructionSetting,
                    ) { v -> repo.update { it.copy(instructionSetting = v) } }
                    InfoRow(
                        stringResource(R.string.settings_instructions_title),
                        stringResource(R.string.settings_instructions_hint),
                    )
                }

                Section(stringResource(R.string.settings_section_audio)) {
                    SwitchRow(
                        stringResource(R.string.settings_autoplay),
                        stringResource(R.string.settings_autoplay_hint),
                        settings.autoPlay,
                    ) { v -> repo.update { it.copy(autoPlay = v) } }
                    ChoiceRow(
                        title = stringResource(R.string.settings_speech_rate),
                        options = Settings.SPEECH_RATES,
                        labels = listOf(
                            stringResource(R.string.settings_rate_slow),
                            stringResource(R.string.settings_rate_normal),
                            stringResource(R.string.settings_rate_fast),
                        ),
                        selected = settings.speechRate,
                    ) { v -> repo.update { it.copy(speechRate = v) } }
                    SwitchRow(
                        stringResource(R.string.settings_sounds),
                        stringResource(R.string.settings_sounds_hint),
                        settings.soundEffects,
                    ) { v -> repo.update { it.copy(soundEffects = v) } }
                    SwitchRow(
                        stringResource(R.string.settings_haptics),
                        stringResource(R.string.settings_haptics_hint),
                        settings.haptics,
                    ) { v -> repo.update { it.copy(haptics = v) } }
                }

                Section(stringResource(R.string.settings_section_review)) {
                    SwitchRow(
                        stringResource(R.string.settings_typing),
                        stringResource(R.string.settings_typing_hint),
                        settings.typingInReview,
                    ) { v -> repo.update { it.copy(typingInReview = v) } }
                    ChoiceRow(
                        title = stringResource(R.string.settings_review_size),
                        options = Settings.REVIEW_SIZES,
                        labels = Settings.REVIEW_SIZES.map { stringResource(R.string.settings_review_size_value, it) },
                        selected = settings.reviewSize,
                    ) { v -> repo.update { it.copy(reviewSize = v) } }
                }

                Section(stringResource(R.string.settings_section_goal)) {
                    // Temps d'étude (le « temps de jeu ») : le total ici, le détail dans « Ma régularité ».
                    val studyDays by container.studyTime.days.collectAsStateWithLifecycle()
                    val studyTotal = remember(studyDays) { studyTotals(studyDays).totalMillis }
                    InfoRow(
                        stringResource(R.string.study_time_title),
                        stringResource(R.string.settings_study_time, studyDuration(studyTotal)),
                    )
                    ReminderRows(
                        title = stringResource(R.string.settings_reminder),
                        hint = stringResource(R.string.settings_reminder_hint),
                        enabled = settings.reminderEnabled,
                        hour = settings.reminderHour,
                        minute = settings.reminderMinute,
                        onToggle = { on -> toggleReminder(ReminderKind.LESSONS, on) },
                        onTime = { h, m -> setReminder(ReminderKind.LESSONS, true, h, m) },
                    )
                    ReminderRows(
                        title = stringResource(R.string.settings_review_reminder),
                        hint = stringResource(R.string.settings_review_reminder_hint),
                        enabled = settings.reviewReminderEnabled,
                        hour = settings.reviewReminderHour,
                        minute = settings.reviewReminderMinute,
                        onToggle = { on -> toggleReminder(ReminderKind.REVIEWS, on) },
                        onTime = { h, m -> setReminder(ReminderKind.REVIEWS, true, h, m) },
                    )
                }

                Section(stringResource(R.string.settings_section_appearance)) {
                    ChoiceRow(
                        title = stringResource(R.string.settings_theme),
                        options = ThemeMode.entries.toList(),
                        labels = listOf(
                            stringResource(R.string.settings_theme_system),
                            stringResource(R.string.settings_theme_light),
                            stringResource(R.string.settings_theme_dark),
                        ),
                        selected = settings.theme,
                    ) { v -> repo.update { it.copy(theme = v) } }
                }

                Section(stringResource(R.string.settings_section_data)) {
                    ActionRow(stringResource(R.string.settings_export), stringResource(R.string.settings_export_hint)) {
                        backupActions.exportNow()
                    }
                    ActionRow(stringResource(R.string.settings_import), stringResource(R.string.settings_import_hint)) {
                        importLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream"))
                    }
                    ActionRow(
                        stringResource(R.string.settings_reset),
                        stringResource(R.string.settings_reset_hint),
                        color = AppTheme.colors.wrong,
                        last = true,
                    ) { confirmReset = true }
                }

                // Repliée par défaut : inutile de tout afficher d'un coup.
                CollapsibleSection(stringResource(R.string.settings_section_about)) {
                    InfoRow(stringResource(R.string.app_name), stringResource(R.string.settings_version, BuildConfig.VERSION_NAME))
                    InfoRow(stringResource(R.string.settings_about_offline), stringResource(R.string.settings_about_offline_text))
                    InfoRow(stringResource(R.string.settings_about_free), stringResource(R.string.settings_about_free_text))
                    val site = stringResource(R.string.settings_about_sources_site)
                    LinkInfoRow(
                        title = stringResource(R.string.settings_about_credits),
                        text = stringResource(R.string.settings_about_credits_text, site),
                        link = site,
                        url = stringResource(R.string.settings_about_sources_url),
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
            SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
        }
    }

    pendingImport?.let { file ->
        AlertDialog(
            onDismissRequest = { pendingImport = null },
            title = { Text(stringResource(R.string.settings_import_confirm_title)) },
            text = { Text(stringResource(R.string.settings_import_confirm_text, file.exportedAt.take(10), file.results.size, file.cards.size)) },
            confirmButton = {
                TextButton(onClick = {
                    pendingImport = null
                    scope.launch {
                        val ok = withContext(Dispatchers.IO) { runCatching { container.backup.restore(file) }.isSuccess }
                        container.badges.evaluate()
                        snackbar.showSnackbar(if (ok) msgImported else msgImportFailed)
                    }
                }) { Text(stringResource(R.string.settings_import_confirm)) }
            },
            dismissButton = { TextButton(onClick = { pendingImport = null }) { Text(stringResource(R.string.quit_cancel_generic)) } },
        )
    }
    if (showReport) {
        ReportProblemDialog(screenId = null, onDismiss = { showReport = false })
    }
    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text(stringResource(R.string.settings_reset_confirm_title)) },
            text = { Text(stringResource(R.string.settings_reset_confirm_text)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmReset = false
                    scope.launch {
                        withContext(Dispatchers.IO) { container.backup.reset() }
                        container.badges.evaluate()
                        snackbar.showSnackbar(msgReset)
                    }
                }) { Text(stringResource(R.string.settings_reset_confirm), color = AppTheme.colors.wrong) }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text(stringResource(R.string.quit_cancel_generic)) } },
        )
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column {
        Text(
            title.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 8.dp, bottom = 6.dp),
        )
        Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(vertical = 6.dp)) { content() }
        }
    }
}

/** Comme [Section], mais repliée au départ : un appui sur le titre la déplie ou la replie. */
@Composable
private fun CollapsibleSection(title: String, content: @Composable () -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    val rotation by animateFloatAsState(if (open) 180f else 0f, label = "flèche")
    Column {
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { open = !open }.padding(start = 8.dp, top = 4.dp, bottom = 6.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                title.uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.rotate(rotation))
        }
        AnimatedVisibility(visible = open, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
            Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(vertical = 6.dp)) { content() }
            }
        }
    }
}

/** « Signaler un problème », bien en vue en haut des Paramètres. */
@Composable
private fun ReportCard(onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(AppIcons.Flag, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.report_title), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text(
                    stringResource(R.string.report_card_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

@Composable
private fun SwitchRow(title: String, subtitle: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        Switch(checked = checked, onCheckedChange = onChange, colors = appSwitchColors())
    }
}

/** Un rappel : l'interrupteur, puis (quand il est allumé) l'heure, qu'on règle à la minute près. */
@Composable
private fun ReminderRows(
    title: String,
    hint: String,
    enabled: Boolean,
    hour: Int,
    minute: Int,
    onToggle: (Boolean) -> Unit,
    onTime: (Int, Int) -> Unit,
) {
    var picking by rememberSaveable { mutableStateOf(false) }
    SwitchRow(title, hint, enabled, onToggle)
    if (enabled) {
        ActionRow(stringResource(R.string.settings_reminder_time), stringResource(R.string.settings_reminder_time_value, hour, minute), last = true) {
            picking = true
        }
    }
    if (picking) {
        val state = rememberTimePickerState(initialHour = hour, initialMinute = minute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { picking = false },
            title = { Text(stringResource(R.string.settings_reminder_time)) },
            text = { TimeInput(state = state) },
            confirmButton = {
                TextButton(onClick = {
                    picking = false
                    onTime(state.hour, state.minute)
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = { TextButton(onClick = { picking = false }) { Text(stringResource(R.string.quit_cancel_generic)) } },
        )
    }
}

@Composable
private fun <T> ChoiceRow(title: String, options: List<T>, labels: List<String>, selected: T, onSelect: (T) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            // Tous les choix à la même taille : la plus grande où aucun n'est coupé (« Normale » sur un petit téléphone).
            val style = MaterialTheme.typography.labelLarge
            val room = with(LocalDensity.current) { (maxWidth / options.size - SEGMENT_MARGIN).roundToPx() }
            val measurer = rememberTextMeasurer()
            val scale = remember(labels, style, room, measurer) { measurer.oneLineScale(labels, style, room) }
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                options.forEachIndexed { i, option ->
                    SegmentedButton(
                        selected = option == selected,
                        onClick = { onSelect(option) },
                        shape = SegmentedButtonDefaults.itemShape(index = i, count = options.size),
                        icon = {},
                        label = { Text(labels[i], style = style.scaled(scale), maxLines = 1, softWrap = false, textAlign = TextAlign.Center) },
                    )
                }
            }
        }
    }
}

/** Ce qu'un bouton segmenté garde autour de son texte (marges et bord). */
private val SEGMENT_MARGIN = 28.dp

@Composable
private fun ActionRow(title: String, subtitle: String, color: Color = Color.Unspecified, last: Boolean = false, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = if (color == Color.Unspecified) MaterialTheme.colorScheme.onSurface else color)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    // Un trait sépare deux lignes : pas après la dernière.
    if (!last) HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
}

/** Comme [InfoRow], mais [link] (dans [text]) est un lien qui ouvre [url] dans le navigateur du téléphone. */
@Composable
private fun LinkInfoRow(title: String, text: String, link: String, url: String) {
    val uriHandler = LocalUriHandler.current
    val linkColor = MaterialTheme.colorScheme.primary
    val annotated = buildAnnotatedString {
        val at = text.indexOf(link)
        if (at < 0) {
            append(text)
        } else {
            append(text.substring(0, at))
            val style = TextLinkStyles(SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline))
            // Sans navigateur sur le téléphone, le lien ne fait rien (au lieu de fermer l'app).
            withLink(LinkAnnotation.Url(url, style) { runCatching { uriHandler.openUri(url) } }) { append(link) }
            append(text.substring(at + link.length))
        }
    }
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Text(annotated, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun InfoRow(title: String, text: String) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
