package io.github.leroyjg.arabe.ui.badges

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.audio.SoundEffects
import io.github.leroyjg.arabe.badges.BadgeDef
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.theme.Brand
import java.io.File
import java.text.Collator
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** Nom d'un niveau (« Or »…). */
@Composable
private fun levelName(level: Int): String = stringResource(
    when (level) {
        1 -> R.string.badge_level_1
        2 -> R.string.badge_level_2
        3 -> R.string.badge_level_3
        4 -> R.string.badge_level_4
        5 -> R.string.badge_level_5
        else -> R.string.badge_level_6
    },
)

/** Bouton « Mes badges » de la barre du haut d'Apprendre : une petite pièce d'or. */
@Composable
fun BadgesButton(onClick: () -> Unit) {
    val badges = LocalAppContainer.current.badges
    val earned by badges.store.earned.collectAsStateWithLifecycle()
    val scheme = MaterialTheme.colorScheme
    val pill = RoundedCornerShape(50)
    val description = stringResource(R.string.badges_title)
    // Une pastille comme celle de la série : la médaille de Loura et le nombre de badges gagnés.
    Row(
        Modifier.padding(start = 8.dp)
            .clip(pill)
            .background(scheme.secondaryContainer.copy(alpha = 0.6f))
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = description }
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        MedalIcon(Modifier.size(width = 18.dp, height = 22.dp))
        Text(
            "${earned.size}",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = scheme.onSecondaryContainer,
        )
    }
}

/** Petite médaille dessinée : deux rubans verts en V et une pièce dorée cerclée, aux formes arrondies. */
@Composable
private fun MedalIcon(modifier: Modifier = Modifier) {
    val green = MaterialTheme.colorScheme.primary
    val gold = MaterialTheme.colorScheme.secondary
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val left = Path().apply {
            moveTo(w * 0.14f, 0f)
            lineTo(w * 0.44f, 0f)
            lineTo(w * 0.62f, h * 0.52f)
            lineTo(w * 0.34f, h * 0.52f)
            close()
        }
        val right = Path().apply {
            moveTo(w * 0.86f, 0f)
            lineTo(w * 0.56f, 0f)
            lineTo(w * 0.38f, h * 0.52f)
            lineTo(w * 0.66f, h * 0.52f)
            close()
        }
        drawPath(left, green.copy(alpha = 0.75f))
        drawPath(right, green)
        val center = Offset(w / 2, h * 0.64f)
        val radius = w * 0.42f
        drawCircle(gold, radius = radius, center = center)
        drawCircle(Color.White.copy(alpha = 0.55f), radius = radius * 0.58f, center = center, style = Stroke(width = w * 0.08f))
    }
}

/** L'écran « Mes badges » : les badges gagnés (du plus rare au moins rare), puis ceux à gagner (sans les secrets). */
@Composable
fun BadgesScreen(onBack: () -> Unit) {
    val badges = LocalAppContainer.current.badges
    val earned by badges.store.earned.collectAsStateWithLifecycle()
    val collator = remember { Collator.getInstance(Locale.FRENCH) }
    val catalog = badges.catalog.badges
    val won = remember(earned) {
        catalog.filter { it.id in earned }.sortedWith(compareByDescending<BadgeDef> { it.niveau }.thenComparator { a, b -> collator.compare(a.nom, b.nom) })
    }
    val toWin = remember(earned) {
        catalog.filter { it.id !in earned && !it.secret }.sortedWith(compareBy<BadgeDef> { it.niveau }.thenComparator { a, b -> collator.compare(a.nom, b.nom) })
    }
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back)) }
                Text(stringResource(R.string.badges_title), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                Text(
                    pluralStringResource(R.plurals.badges_count, won.size, won.size),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 16.dp),
                )
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (won.isNotEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "gagnes") { SectionTitle(stringResource(R.string.badges_earned)) }
                    items(won, key = { it.id }) { BadgeCell(it, locked = false, onClick = { open = it.id }) }
                }
                if (toWin.isNotEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "a-gagner") { SectionTitle(stringResource(R.string.badges_to_win)) }
                    items(toWin, key = { it.id }) { BadgeCell(it, locked = true, onClick = { open = it.id }) }
                }
            }
        }
    }
    val shown = open?.let { badges.badge(it) }
    if (shown != null) {
        BadgeDialog(shown, earnedDay = earned[shown.id], isNew = false, onDismiss = { open = null }, onSeeAll = null)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, top = 12.dp, bottom = 2.dp),
    )
}

@Composable
private fun BadgeCell(badge: BadgeDef, locked: Boolean, onClick: () -> Unit) {
    val badges = LocalAppContainer.current.badges
    val description = if (locked) {
        stringResource(R.string.badge_description_locked, badge.nom)
    } else {
        stringResource(R.string.badge_description, badge.nom, levelName(badge.niveau))
    }
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(vertical = 6.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BadgeCoin(badges.icons[badge.icone], badge.niveau, locked, description, Modifier.size(84.dp))
        Spacer(Modifier.height(4.dp))
        Text(
            badge.nom,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            maxLines = 2,
            color = if (locked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
        )
    }
}

/**
 * La fenêtre d'un badge : grande pièce, nom, niveau, ce qu'il faut faire, date d'obtention, partage. Un badge secret
 * porte un ruban « Secret » dans le coin. Elle se ferme par la croix ou d'un appui à côté. [isNew] : fenêtre
 * « Nouveau badge ! » (avec « Voir tous mes badges »).
 */
@Composable
fun BadgeDialog(badge: BadgeDef, earnedDay: Long?, isNew: Boolean, onDismiss: () -> Unit, onSeeAll: (() -> Unit)?) {
    val container = LocalAppContainer.current
    val badges = container.badges
    val context = LocalContext.current
    val metal = Metals.of(badge.niveau)
    val locked = earnedDay == null
    val level = levelName(badge.niveau)
    val shareText = if (badge.secret) {
        stringResource(R.string.badge_share_text_secret, level, badge.nom, badge.condition)
    } else {
        stringResource(R.string.badge_share_text, level, badge.nom, badge.condition)
    }
    val shareTitle = stringResource(R.string.badge_share)
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
            Box(Modifier.clip(RoundedCornerShape(28.dp))) {
                Column(
                    Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (isNew) {
                        Text(
                            stringResource(R.string.badge_new).uppercase(),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.height(8.dp))
                    } else {
                        Spacer(Modifier.height(12.dp))
                    }
                    BadgeCoin(badges.icons[badge.icone], badge.niveau, locked, badge.nom, Modifier.size(140.dp))
                    Spacer(Modifier.height(12.dp))
                    Text(badge.nom, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.Center)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        level,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = androidx.compose.ui.graphics.Color.White,
                        modifier = Modifier.background(if (locked) Metals.LOCKED.label else metal.label, RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 2.dp),
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(badge.condition, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
                    if (earnedDay != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            stringResource(R.string.badge_obtained, formatDay(earnedDay)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (badge.horloge) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            stringResource(R.string.badge_clock_note),
                            style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center,
                        )
                    }
                    if (!locked) {
                        Spacer(Modifier.height(16.dp))
                        if (onSeeAll != null) {
                            Button(onClick = onSeeAll, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(50)) {
                                Text(stringResource(R.string.badge_see_all))
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                        OutlinedButton(
                            onClick = {
                                shareBadge(context, badge, badges.icons[badge.icone], shareText, shareTitle)
                                badges.mark { it.copy(shared = true) }
                            },
                            modifier = (if (onSeeAll != null) Modifier.fillMaxWidth() else Modifier).height(48.dp),
                            shape = RoundedCornerShape(50),
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(shareTitle)
                        }
                    }
                }
                if (badge.secret && !locked) {
                    // Ruban « Secret », le même pour tous les badges secrets, quel que soit leur niveau.
                    Text(
                        stringResource(R.string.badge_secret).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp),
                        color = Brand.Gold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .offset(x = (-34).dp, y = 18.dp)
                            .rotate(-45f)
                            .width(130.dp)
                            .background(Brand.EmeraldDeep)
                            .padding(vertical = 3.dp),
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.close), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

/** Les badges à annoncer, l'un après l'autre, par-dessus l'écran en cours. */
@Composable
fun NewBadgeHost(onSeeAll: () -> Unit) {
    val container = LocalAppContainer.current
    val badges = container.badges
    val pending by badges.store.pending.collectAsStateWithLifecycle()
    val earned by badges.store.earned.collectAsStateWithLifecycle()
    val id = pending.firstOrNull() ?: return
    val badge = badges.badge(id)
    if (badge == null) {
        LaunchedEffect(id) { badges.store.dismiss(id) }
        return
    }
    LaunchedEffect(id) { container.sounds.play(SoundEffects.Effect.COMPLETE) }
    BadgeDialog(
        badge,
        earnedDay = earned[id] ?: LocalDate.now().toEpochDay(),
        isNew = true,
        onDismiss = { badges.store.dismiss(id) },
        onSeeAll = {
            badges.store.dismiss(id)
            onSeeAll()
        },
    )
}

private fun formatDay(day: Long): String =
    LocalDate.ofEpochDay(day).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(Locale.FRENCH))

/**
 * Partage : l'app dessine la pièce seule, sur fond transparent, dans un petit fichier PNG de son dossier temporaire
 * (remplacé au partage suivant), puis ouvre l'écran de partage du téléphone avec la phrase du badge.
 */
private fun shareBadge(context: Context, badge: BadgeDef, icon: List<io.github.leroyjg.arabe.data.IconPart>?, text: String, title: String) {
    val dir = File(context.cacheDir, SHARE_DIR).apply { mkdirs() }
    val file = File(dir, "badge.png")
    file.outputStream().use { badgeBitmap(icon, badge.niveau, SHARE_SIZE).compress(Bitmap.CompressFormat.PNG, 100, it) }
    val uri = FileProvider.getUriForFile(context, context.packageName + ".partage", file)
    val send = Intent(Intent.ACTION_SEND)
        .setType("image/png")
        .putExtra(Intent.EXTRA_STREAM, uri)
        .putExtra(Intent.EXTRA_TEXT, text)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    send.clipData = ClipData.newRawUri(null, uri)
    context.startActivity(Intent.createChooser(send, title))
}

private const val SHARE_DIR = "partage"
private const val SHARE_SIZE = 1024
