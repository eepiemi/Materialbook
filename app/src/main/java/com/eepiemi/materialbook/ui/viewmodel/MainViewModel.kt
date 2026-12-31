package com.eepiemi.materialbook.ui.viewmodel

import android.content.res.Resources
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eepiemi.materialbook.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class MainViewModel(
    resources: Resources,
    settings: SettingsViewModel
): ViewModel() {

    private val _themeColor = mutableStateOf(Color.Transparent)
    val themeColor: State<Color> = _themeColor

    private val _scripts = mutableStateOf<String?>(null)
    val scripts: State<String?> = _scripts

    init {
        loadScripts(
            resources,
            settings
        )
    }

    fun setThemeColor(color: Color) {
        _themeColor.value = color
    }

    private fun loadScripts(
        resources: Resources,
        settings: SettingsViewModel
    ) {
        val scripts = listOf(
            true to R.raw.scripts,
            settings.removeAds.value to R.raw.adblock,
            settings.enableDownloadContent.value to R.raw.download_content,
            settings.enableCopyToClipboard.value to R.raw.copy_to_clipboard,
            settings.stickyNavbar.value to R.raw.sticky_navbar,
            !settings.pinchToZoom.value to R.raw.pinch_to_zoom,
            settings.materialYou.value to R.raw.material_you,
            settings.amoledBlack.value to R.raw.amoled_black,
            settings.hideSuggested.value to R.raw.hide_suggested,
            settings.hideReels.value to R.raw.hide_reels,
            settings.hideStories.value to R.raw.hide_stories,
            settings.hidePeopleYouMayKnow.value to R.raw.hide_pymk,
            settings.hideGroups.value to R.raw.hide_groups
        )

        viewModelScope.launch {
            _scripts.value = withContext(Dispatchers.IO) {
                scripts.filter { it.first }.joinToString("\n") { [_, id] ->
                    resources.openRawResource(id).bufferedReader().use { it.readText() }
                }
            }
        }
    }

    fun refresh(
        resources: Resources,
        settings: SettingsViewModel
    ) {
        clearScripts()
        loadScripts(resources, settings)
    }

    private fun clearScripts() {
        _scripts.value = null
    }
}