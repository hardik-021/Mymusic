package com.example.mymusic.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mymusic.R

internal fun readAppVersionName(ctx: Context): String = runCatching {
    val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ctx.packageManager.getPackageInfo(ctx.packageName, PackageManager.PackageInfoFlags.of(0))
    } else {
        @Suppress("DEPRECATION")
        ctx.packageManager.getPackageInfo(ctx.packageName, 0)
    }
    info.versionName.orEmpty().ifBlank { "—" }
}.getOrDefault("—")

internal fun openUrlOrCopy(
    ctx: Context,
    clipboard: ClipboardManager,
    url: String,
    copiedMessage: String,
    onNotify: (String) -> Unit,
) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        if (ctx !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    val opened = runCatching {
        ctx.startActivity(intent)
        true
    }.getOrDefault(false)
    if (!opened) {
        clipboard.setText(AnnotatedString(url))
        onNotify(copiedMessage)
    }
}

@Composable
internal fun GitHubLinkRow(onClick: () -> Unit) {
    val openGithubDesc = stringResource(R.string.about_open_github)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.SettingRowVertical)
            .semantics { contentDescription = openGithubDesc },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Default.Link,
            contentDescription = null,
            modifier = Modifier.size(Dimens.MediumIconSize),
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.width(Dimens.Space14))
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.about_github_label),
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = stringResource(R.string.about_github_handle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private data class AboutFeatureGroup(
    val titleRes: Int,
    val itemsRes: List<Int>,
)

private val verifiedFeatureGroups = listOf(
    AboutFeatureGroup(
        titleRes = R.string.about_group_library,
        itemsRes = listOf(
            R.string.about_feat_tabs,
            R.string.about_feat_for_you,
            R.string.about_feat_search,
        ),
    ),
    AboutFeatureGroup(
        titleRes = R.string.about_group_player,
        itemsRes = listOf(
            R.string.about_feat_styles,
            R.string.about_feat_lyrics,
            R.string.about_feat_eq,
            R.string.about_feat_timer_speed,
            R.string.about_feat_boost,
        ),
    ),
    AboutFeatureGroup(
        titleRes = R.string.about_group_files,
        itemsRes = listOf(
            R.string.about_feat_tags,
            R.string.about_feat_cover,
            R.string.about_feat_ringtone,
            R.string.about_feat_hide,
            R.string.about_feat_backup,
        ),
    ),
    AboutFeatureGroup(
        titleRes = R.string.about_group_system,
        itemsRes = listOf(
            R.string.about_feat_notif,
            R.string.about_feat_widget,
            R.string.about_feat_recap,
            R.string.about_feat_badges,
            R.string.about_feat_transfer,
            R.string.about_feat_themes,
        ),
    ),
)

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    onNotify: (String) -> Unit = {},
) {
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val versionName = remember(ctx) { readAppVersionName(ctx) }
    val githubUrl = stringResource(R.string.about_github_url)
    val copiedMsg = stringResource(R.string.about_link_copied)

    Column(Modifier.fillMaxSize()) {
        TopBar(stringResource(R.string.about_title), onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(Dimens.Space8))

            SettingsGroupCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.Space20, vertical = Dimens.Space24),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(AppShapes.Pill)
                            .background(AppColors.LogoCircleBackground),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_brand_logo),
                            contentDescription = stringResource(R.string.app_name),
                            modifier = Modifier.size(54.dp),
                            contentScale = ContentScale.Fit,
                        )
                    }
                    Spacer(Modifier.height(Dimens.Space14))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(Dimens.Space4))
                    Text(
                        text = stringResource(R.string.about_version_format, versionName),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(Dimens.Space6))
                    Text(
                        text = stringResource(R.string.created_by_credit),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Spacer(Modifier.height(Dimens.Space12))

            SettingsGroupCard {
                GitHubLinkRow {
                    openUrlOrCopy(ctx, clipboard, githubUrl, copiedMsg, onNotify)
                }
            }

            Spacer(Modifier.height(Dimens.Space12))

            SectionHeader(stringResource(R.string.about_features_heading))
            verifiedFeatureGroups.forEachIndexed { idx, group ->
                if (idx > 0) Spacer(Modifier.height(Dimens.Space10))
                SettingsGroupCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.Space14),
                        verticalArrangement = Arrangement.spacedBy(Dimens.Space8),
                    ) {
                        Text(
                            text = stringResource(group.titleRes),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        group.itemsRes.forEach { itemRes ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(16.dp),
                                )
                                Spacer(Modifier.width(Dimens.Space10))
                                Text(
                                    text = stringResource(itemRes),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(LocalBottomContentPadding.current))
        }
    }
}
