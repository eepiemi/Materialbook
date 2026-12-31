package com.eepiemi.materialbook.ui.components.settings

import android.widget.Toast

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.eepiemi.materialbook.R
import com.eepiemi.materialbook.ui.components.update.UpdateDialog
import com.eepiemi.materialbook.utils.Release
import com.eepiemi.materialbook.utils.fetchReleases
import com.eepiemi.materialbook.utils.parseRelease
import kotlinx.coroutines.launch

private enum class UpdateSource(val label: Int) {
    Current(R.string.debug_current_update),
    ParsingTest(R.string.debug_parsing_test)
}

@Composable
fun DebugSettings() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var source by rememberSaveable { mutableStateOf(UpdateSource.Current) }
    var expanded by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var release by remember { mutableStateOf<Release?>(null) }

    fun trigger() {
        loading = true
        scope.launch {
            val result = when (source) {
                UpdateSource.Current -> fetchReleases().map { it.first() }
                UpdateSource.ParsingTest -> runCatching {
                    parseRelease(context.assets.open("update_test.json").bufferedReader().use { it.readText() })
                }
            }
            result
                .onSuccess { release = it }
                .onFailure { Toast.makeText(context, it.message, Toast.LENGTH_LONG).show() }
            loading = false
        }
    }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    Icons.Outlined.SystemUpdate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    stringResource(R.string.debug_emulate_update),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = stringResource(source.label),
                        onValueChange = {},
                        readOnly = true,
                        singleLine = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        UpdateSource.entries.forEach {
                            DropdownMenuItem(
                                text = { Text(stringResource(it.label)) },
                                onClick = {
                                    source = it
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                Button(onClick = ::trigger, enabled = !loading) {
                    Text(stringResource(R.string.debug_trigger))
                }
            }
        }
    }

    release?.let { UpdateDialog(it) { release = null } }
}