package com.example.mymusic.ui

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mymusic.R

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
fun AboutScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val versionName = remember(ctx) {
        runCatching {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ctx.packageManager.getPackageInfo(ctx.packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                ctx.packageManager.getPackageInfo(ctx.packageName, 0)
            }
            info.versionName ?: "1.0"
        }.getOrDefault("1.0")
    }
    val githubUrl = stringResource(R.string.about_github_url)
    val openGithubDesc = stringResource(R.string.about_open_github)

    Column(Modifier.fillMaxSize()) {
        TopBar(stringResource(R.string.about_title), onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(Dimens.Space8))

            // 1. Logo, "MyMusic", "Created by Hardik Nokam" (bold, first line under name), versionName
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
                    Spacer(Modifier.height(Dimens.Space6))
                    Text(
                        text = stringResource(R.string.created_by_credit),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(Dimens.Space4))
                    Text(
                        text = stringResource(R.string.about_version_format, versionName),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Spacer(Modifier.height(Dimens.Space12))

            // 2. Tappable GitHub row
            SettingsGroupCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            runCatching {
                                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(githubUrl)))
                            }
                        }
                        .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.SettingRowVertical)
                        .semantics { contentDescription = openGithubDesc },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GitHubMarkIcon(
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(Dimens.MediumIconSize),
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

            Spacer(Modifier.height(Dimens.Space12))

            // 3. Features section (grouped)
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

@Composable
private fun GitHubMarkIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val path = Path().apply {
            moveTo(12f * sx, 2f * sy)
            cubicTo(6.48f * sx, 2f * sy, 2f * sx, 6.59f * sy, 2f * sx, 12.25f * sy)
            cubicTo(2f * sx, 16.78f * sy, 4.87f * sx, 20.62f * sy, 8.84f * sx, 21.97f * sy)
            cubicTo(9.34f * sx, 22.07f * sy, 9.52f * sx, 21.75f * sy, 9.52f * sx, 21.49f * sy)
            lineTo(9.52f * sx, 19.8f * sy)
            cubicTo(6.73f * sx, 20.42f * sy, 6.14f * sx, 18.42f * sy, 6.14f * sx, 18.42f * sy)
            cubicTo(5.68f * sx, 17.24f * sy, 5.03f * sx, 16.92f * sy, 5.03f * sx, 16.92f * sy)
            cubicTo(4.12f * sx, 16.29f * sy, 5.1f * sx, 16.3f * sy, 5.1f * sx, 16.3f * sy)
            cubicTo(6.1f * sx, 16.37f * sy, 6.63f * sx, 17.35f * sy, 6.63f * sx, 17.35f * sy)
            cubicTo(7.52f * sx, 18.92f * sy, 8.97f * sx, 18.47f * sy, 9.54f * sx, 18.21f * sy)
            cubicTo(9.63f * sx, 17.55f * sy, 9.89f * sx, 17.1f * sy, 10.17f * sx, 16.84f * sy)
            cubicTo(7.95f * sx, 16.58f * sy, 5.62f * sx, 15.7f * sy, 5.62f * sx, 11.77f * sy)
            cubicTo(5.62f * sx, 10.65f * sy, 6.01f * sx, 9.73f * sy, 6.65f * sx, 9.02f * sy)
            cubicTo(6.55f * sx, 8.76f * sy, 6.2f * sx, 7.72f * sy, 6.75f * sx, 6.31f * sy)
            cubicTo(6.75f * sx, 6.31f * sx, 7.59f * sx, 6.04f * sx, 9.5f * sx, 7.36f * sy)
            cubicTo(10.3f * sx, 7.13f * sy, 11.15f * sx, 7.02f * sy, 12f * sx, 7.02f * sy)
            cubicTo(12.85f * sx, 7.02f * sy, 13.7f * sx, 7.13f * sy, 14.5f * sx, 7.36f * sy)
            cubicTo(16.41f * sx, 6.04f * sy, 17.25f * sx, 6.31f * sx, 17.25f * sx, 6.31f * sy)
            cubicTo(17.8f * sx, 7.72f * sy, 17.45f * sx, 8.76f * sx, 17.35f * sx, 9.02f * sy)
            cubicTo(17.99f * sx, 9.73f * sy, 18.38f * sx, 10.65f * sy, 18.38f * sx, 11.77f * sy)
            cubicTo(18.38f * sx, 15.71f * sy, 16.04f * sx, 16.58f * sy, 13.81f * sx, 16.83f * sy)
            cubicTo(14.17f * sx, 17.15f * sy, 14.49f * sx, 17.78f * sy, 14.49f * sx, 18.74f * sy)
            lineTo(14.49f * sx, 21.49f * sy)
            cubicTo(14.49f * sx, 21.75f * sy, 14.67f * sx, 22.07f * sy, 15.18f * sx, 21.97f * sy)
            cubicTo(19.14f * sx, 20.62f * sy, 22f * sx, 16.78f * sy, 22f * sx, 12.25f * sy)
            cubicTo(22f * sx, 6.59f * sy, 17.52f * sx, 2f * sy, 12f * sx, 2f * sy)
            close()
        }
        drawPath(path, color = tint)
    }
}
