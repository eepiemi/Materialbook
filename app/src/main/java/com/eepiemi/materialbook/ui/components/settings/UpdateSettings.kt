package com.eepiemi.materialbook.ui.components.settings

import android.widget.Toast
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.eepiemi.materialbook.BuildConfig
import com.eepiemi.materialbook.R
import com.eepiemi.materialbook.ui.components.update.UpdateDialog
import com.eepiemi.materialbook.ui.viewmodel.SettingsViewModel
import com.eepiemi.materialbook.utils.Release
import com.eepiemi.materialbook.utils.fetchReleases
import com.eepiemi.materialbook.utils.isNewer
import kotlinx.coroutines.launch

@Composable
fun UpdateSettings(viewModel: SettingsViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val onStart by viewModel.checkUpdatesOnStart.collectAsState()
    val delayDays by viewModel.updateDelayDays.collectAsState()
    val latest by viewModel.latestSeenVersion.collectAsState()
    var checking by remember { mutableStateOf(false) }
    var release by remember { mutableStateOf<Release?>(null) }

    fun toast(message: Int) = Toast.makeText(context, message, Toast.LENGTH_SHORT).show()

    SettingsGroup(
        items = listOf(
            SettingsItem(
                icon = Icons.Outlined.Update,
                title = stringResource(R.string.check_on_start_title),
                isActive = onStart,
                onClick = { viewModel.setCheckUpdatesOnStart(!onStart) }
            ),
            SettingsItem(
                icon = Icons.Outlined.Refresh,
                title = stringResource(R.string.check_now_title),
                supportingText = if (checking) stringResource(R.string.update_checking)
                else listOfNotNull(
                    stringResource(R.string.current_version, BuildConfig.VERSION_NAME),
                    latest?.let { stringResource(R.string.newest_version, it) }
                ).joinToString("\n"),
                showChevron = false,
                onClick = {
                    if (!checking) {
                        checking = true
                        scope.launch {
                            fetchReleases()
                                .onSuccess { releases ->
                                    val newest = releases.first()
                                    viewModel.setLatestSeenVersion(newest.version)
                                    if (isNewer(newest.version, BuildConfig.VERSION_NAME)) release = newest
                                    else toast(R.string.update_none)
                                }
                                .onFailure { toast(R.string.update_check_failed) }
                            checking = false
                        }
                    }
                }
            )
        )
    )

    UpdateDelayPicker(delayDays, viewModel::setUpdateDelayDays)

    release?.let {
        val warning = if (it.isOldEnough(delayDays)) null else pluralStringResource(
            R.plurals.update_too_new, delayDays, delayDays
        )
        UpdateDialog(it, warning) { release = null }
    }
}

private val delayOptions = listOf(0, 1, 3, 7)

@Composable
private fun UpdateDelayPicker(selected: Int, onSelect: (Int) -> Unit) {
    val base = MaterialTheme.motionScheme
    val slowMorph = remember(base) {
        object : MotionScheme by base {
            override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> = spring(dampingRatio = 1f, stiffness = 300f)
        }
    }
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface
                )
                Column {
                    Text(
                        stringResource(R.string.update_delay_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        stringResource(R.string.update_delay_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            MaterialTheme(motionScheme = slowMorph) {
                Row(horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
                    delayOptions.forEachIndexed { index, days ->
                        ToggleButton(
                            checked = selected == days,
                            onCheckedChange = { onSelect(days) },
                            shapes = when (index) {
                                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                delayOptions.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                            },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .semantics { role = Role.RadioButton }
                        ) {
                            Text(
                                if (days == 0) stringResource(R.string.update_delay_none)
                                else pluralStringResource(R.plurals.update_delay_days, days, days),
                                maxLines = 2,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}