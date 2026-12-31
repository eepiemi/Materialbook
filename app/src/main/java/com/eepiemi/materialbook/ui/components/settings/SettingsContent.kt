package com.eepiemi.materialbook.ui.components.settings

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BurstMode
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Diversity1
import androidx.compose.material.icons.filled.EmojiPeople
import androidx.compose.material.icons.filled.Padding
import androidx.compose.material.icons.filled.Try
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.PermMedia
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PanoramaWideAngle
import androidx.compose.material.icons.outlined.Pinch
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eepiemi.materialbook.BuildConfig
import com.eepiemi.materialbook.R
import com.eepiemi.materialbook.ui.viewmodel.SettingsViewModel
import com.eepiemi.materialbook.utils.rememberAutoDesktop

@Composable
fun SettingsContent(
    page: SettingsPage,
    onNavigate: (SettingsPage) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel()
) {
    val context = LocalContext.current

    val removeAds = viewModel.removeAds.collectAsState()
    val enableDownloadContent = viewModel.enableDownloadContent.collectAsState()
    val enableCopyToClipboard = viewModel.enableCopyToClipboard.collectAsState()
    val desktopLayout = viewModel.desktopLayout.collectAsState()
    val immersiveMode = viewModel.immersiveMode.collectAsState()
    val stickyNavbar = viewModel.stickyNavbar.collectAsState()
    val pinchToZoom = viewModel.pinchToZoom.collectAsState()
    val materialYou = viewModel.materialYou.collectAsState()
    val amoledBlack = viewModel.amoledBlack.collectAsState()

    val isAutoDesktop = rememberAutoDesktop()

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (page) {
            SettingsPage.Main -> {
                SettingsGroup(
                    items = listOf(
                        SettingsItem(
                            icon = Icons.Outlined.PermMedia,
                            title = stringResource(SettingsPage.ContentMedia.title),
                            supportingText = listOf(
                                stringResource(R.string.remove_ads_title),
                                stringResource(R.string.download_content_title),
                                stringResource(R.string.copy_to_clipboard_title),
                            ).joinToString(),
                            onClick = { onNavigate(SettingsPage.ContentMedia) }
                        ),
                        SettingsItem(
                            icon = Icons.Outlined.GridView,
                            title = stringResource(SettingsPage.CustomizeFeed.title),
                            supportingText = stringResource(R.string.customize_feed),
                            onClick = { onNavigate(SettingsPage.CustomizeFeed) }
                        ),
                        SettingsItem(
                            icon = Icons.Outlined.Devices,
                            title = stringResource(SettingsPage.LayoutDisplay.title),
                            supportingText = listOf(
                                stringResource(R.string.pinch_to_zoom_title),
                                stringResource(R.string.desktop_layout_title),
                                stringResource(R.string.immersive_mode_title),
                                stringResource(R.string.sticky_navbar_title),
                            ).joinToString(),
                            onClick = { onNavigate(SettingsPage.LayoutDisplay) }
                        ),
                        SettingsItem(
                            icon = Icons.Outlined.Palette,
                            title = stringResource(SettingsPage.Appearance.title),
                            supportingText = listOf(
                                stringResource(R.string.material_you_title),
                                stringResource(R.string.amoled_black_title),
                            ).joinToString(),
                            onClick = { onNavigate(SettingsPage.Appearance) }
                        ),
                        SettingsItem(
                            icon = Icons.Outlined.SystemUpdate,
                            title = stringResource(SettingsPage.Updates.title),
                            supportingText = stringResource(R.string.current_version, BuildConfig.VERSION_NAME),
                            onClick = { onNavigate(SettingsPage.Updates) }
                        )
                    )
                )

                if (BuildConfig.DEBUG) {
                    SettingsGroup(
                        items = listOf(
                            SettingsItem(
                                icon = Icons.Outlined.BugReport,
                                title = stringResource(SettingsPage.Debug.title),
                                onClick = { onNavigate(SettingsPage.Debug) }
                            )
                        )
                    )
                }

                Box(modifier = Modifier.fillMaxWidth()) {
                    TextButton(
                        modifier = Modifier.align(Alignment.Center),
                        onClick = {
                            val bmacUrl = "https://buymeacoffee.com/eepiemi"
                            val intent = Intent(Intent.ACTION_VIEW, bmacUrl.toUri())
                            context.startActivity(intent)
                        }
                    ) {
                        Text(
                            stringResource(R.string.support_my_work),
                            modifier = Modifier.padding(4.dp),
                            maxLines = 1
                        )
                    }
                }
            }

            SettingsPage.ContentMedia -> {
                SettingsGroup(
                    items = listOf(
                        SettingsItem(
                            icon = Icons.Outlined.Shield,
                            title = stringResource(R.string.remove_ads_title),
                            supportingText = stringResource(R.string.hide_sponsored_ads_from_your_feed),
                            isActive = removeAds.value,
                            onClick = { viewModel.setRemoveAds(!removeAds.value) },
                        ),
                        SettingsItem(
                            icon = Icons.Outlined.FileDownload,
                            title = stringResource(R.string.download_content_title),
                            supportingText = stringResource(R.string.enable_download_button_on_media_view),
                            isActive = enableDownloadContent.value,
                            onClick = { viewModel.setEnableDownloadContent(!enableDownloadContent.value) },
                        ),
                        SettingsItem(
                            icon = Icons.Outlined.ContentCopy,
                            title = stringResource(R.string.copy_to_clipboard_title),
                            supportingText = stringResource(R.string.enable_copy_to_clipboard_button_on_media_view),
                            isActive = enableCopyToClipboard.value,
                            onClick = { viewModel.setEnableCopyToClipboard(!enableCopyToClipboard.value) },
                        )
                    )
                )
            }

            SettingsPage.CustomizeFeed -> FeedSettings(viewModel)

            SettingsPage.Updates -> UpdateSettings(viewModel)

            SettingsPage.Debug -> if (BuildConfig.DEBUG) DebugSettings()

            SettingsPage.LayoutDisplay -> {
                SettingsGroup(
                    items = listOf(
                        SettingsItem(
                            icon = Icons.Outlined.Pinch,
                            title = stringResource(R.string.pinch_to_zoom_title),
                            supportingText = stringResource(R.string.use_two_fingers_to_zoom_in_or_out),
                            isActive = pinchToZoom.value,
                            onClick = { viewModel.setPinchToZoom(!pinchToZoom.value) }
                        ),
                        SettingsItem(
                            icon = Icons.Outlined.DesktopWindows,
                            title = stringResource(R.string.desktop_layout_title),
                            supportingText = stringResource(R.string.force_desktop_layout_may_not_be_suitable_for_smaller_display),
                            isActive = desktopLayout.value,
                            onClick = { if (!isAutoDesktop) viewModel.setDesktopLayout(!desktopLayout.value) }
                        ),
                        SettingsItem(
                            icon = Icons.Outlined.PanoramaWideAngle,
                            title = stringResource(R.string.immersive_mode_title),
                            supportingText = stringResource(R.string.hide_system_bars_for_a_fullscreen_experience),
                            isActive = immersiveMode.value,
                            onClick = { viewModel.setImmersiveMode(!immersiveMode.value) }
                        ),
                        SettingsItem(
                            icon = Icons.Default.Padding,
                            title = stringResource(R.string.sticky_navbar_title),
                            supportingText = stringResource(R.string.keep_the_navigation_bar_visible_while_scrolling),
                            isActive = stickyNavbar.value,
                            onClick = { viewModel.setStickyNavbar(!stickyNavbar.value) }
                        )
                    )
                )
            }

            SettingsPage.Appearance -> {
                SettingsGroup(
                    items = listOf(
                        SettingsItem(
                            icon = Icons.Outlined.Palette,
                            title = stringResource(R.string.material_you_title),
                            supportingText = stringResource(R.string.enable_material_you_theming_for_facebook),
                            isActive = materialYou.value,
                            onClick = { viewModel.setMaterialYou(!materialYou.value) }
                        ),
                        SettingsItem(
                            icon = Icons.Outlined.Circle,
                            title = stringResource(R.string.amoled_black_title),
                            supportingText = stringResource(R.string.enable_pure_black_theme_for_amoled_displays),
                            isActive = amoledBlack.value,
                            onClick = { viewModel.setAmoledBlack(!amoledBlack.value) }
                        )
                    )
                )
            }
        }
    }
}

@Composable
private fun FeedSettings(viewModel: SettingsViewModel) {
    val desktopLayout = viewModel.desktopLayout.collectAsState()
    val hideSuggested = viewModel.hideSuggested.collectAsState()
    val hideReels = viewModel.hideReels.collectAsState()
    val hideStories = viewModel.hideStories.collectAsState()
    val hidePeopleYouMayKnow = viewModel.hidePeopleYouMayKnow.collectAsState()
    val hideGroups = viewModel.hideGroups.collectAsState()

    val items = mutableListOf(
        SettingsItem(
            icon = Icons.Filled.Try,
            title = stringResource(R.string.suggested_posts),
            isActive = hideSuggested.value,
            onClick = { viewModel.setHideSuggested(!hideSuggested.value) }
        ),
        SettingsItem(
            icon = Icons.Filled.Camera,
            title = stringResource(R.string.reels),
            isActive = hideReels.value,
            onClick = { viewModel.setHideReels(!hideReels.value) }
        ),
        SettingsItem(
            icon = Icons.Filled.BurstMode,
            title = stringResource(R.string.stories),
            isActive = hideStories.value,
            onClick = { viewModel.setHideStories(!hideStories.value) }
        )
    )

    if (!desktopLayout.value) {
        items += SettingsItem(
            icon = Icons.Filled.EmojiPeople,
            title = stringResource(R.string.people_you_may_know),
            isActive = hidePeopleYouMayKnow.value,
            onClick = { viewModel.setHidePeopleYouMayKnow(!hidePeopleYouMayKnow.value) }
        )
        items += SettingsItem(
            icon = Icons.Filled.Diversity1,
            title = stringResource(R.string.groups),
            isActive = hideGroups.value,
            onClick = { viewModel.setHideGroups(!hideGroups.value) }
        )
    }

    SettingsGroup(items = items)
}
