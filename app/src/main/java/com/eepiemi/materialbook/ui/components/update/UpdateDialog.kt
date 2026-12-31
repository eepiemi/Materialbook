package com.eepiemi.materialbook.ui.components.update

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.eepiemi.materialbook.BuildConfig
import com.eepiemi.materialbook.R
import com.eepiemi.materialbook.utils.Release
import com.eepiemi.materialbook.utils.downloadAndInstall
import kotlinx.coroutines.launch

@Suppress("RETURN_VALUE_NOT_USED")
private fun open(context: Context, intent: Intent) {
    runCatching { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}

@Composable
fun UpdateDialog(release: Release, warning: String? = null, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var downloading by remember { mutableStateOf(false) }

    fun install() {
        val apkUrl = release.apkUrl
        if (apkUrl == null) {
            open(context, Intent(Intent.ACTION_VIEW, (apkUrl ?: release.pageUrl).toUri()))
            onDismiss()
            return
        }

        if (!context.packageManager.canRequestPackageInstalls()) {
            open(
                context,
                Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    "package:${context.packageName}".toUri()
                )
            )
            Toast.makeText(context, R.string.update_allow_install, Toast.LENGTH_LONG).show()
            return
        }
        downloading = true
        scope.launch {
            if (!downloadAndInstall(context, apkUrl)) {
                Toast.makeText(context, R.string.update_failed, Toast.LENGTH_LONG).show()
                open(context, Intent(Intent.ACTION_VIEW, apkUrl.toUri()))
            }
            onDismiss()
        }
    }

    AlertDialog(
        onDismissRequest = { if (!downloading) onDismiss() },
        icon = { Icon(Icons.Outlined.SystemUpdate, contentDescription = null) },
        title = { Text(stringResource(R.string.update_available_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.update_versions, release.version, BuildConfig.VERSION_NAME))
                warning?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                if (downloading) {
                    Text(stringResource(R.string.update_downloading))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                } else if (release.notes.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ) {
                        ReleaseNotes(
                            markdown = release.notes,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 360.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = !downloading, onClick = ::install) {
                Text(stringResource(R.string.update_install))
            }
        },
        dismissButton = {
            TextButton(enabled = !downloading, onClick = onDismiss) {
                Text(stringResource(R.string.update_later))
            }
        }
    )
}