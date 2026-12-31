package com.eepiemi.materialbook.ui.components.update

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.eepiemi.materialbook.BuildConfig
import com.eepiemi.materialbook.data.local.SettingsDataStore
import com.eepiemi.materialbook.utils.Release
import com.eepiemi.materialbook.utils.fetchReleases
import com.eepiemi.materialbook.utils.isNewer
import kotlinx.coroutines.flow.first


@Composable
fun StartupUpdateCheck() {
    val context = LocalContext.current
    var checked by rememberSaveable { mutableStateOf(false) }
    var release by remember { mutableStateOf<Release?>(null) }

    LaunchedEffect(Unit) {
        if (checked) return@LaunchedEffect
        val store = SettingsDataStore(context.applicationContext)
        if (store.checkUpdatesOnStart.first()) {
            fetchReleases().onSuccess { releases ->
                store.setLatestSeenVersion(releases.first().version)
                val delay = store.updateDelayDays.first()
                release = releases.firstOrNull {
                    it.isOldEnough(delay) && isNewer(it.version, BuildConfig.VERSION_NAME)
                }
            }
        }
        checked = true
    }

    release?.let { UpdateDialog(it) { release = null } }
}