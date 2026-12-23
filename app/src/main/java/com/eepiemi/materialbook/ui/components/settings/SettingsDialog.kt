package com.eepiemi.materialbook.ui.components.settings

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.eepiemi.materialbook.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsDialog(
    onDismiss: () -> Unit,
    onReload: () -> Unit
) {
    var page by rememberSaveable { mutableStateOf(SettingsPage.Main) }
    val scrollStates = SettingsPage.entries.associateWith { rememberScrollState() }
    val scrollState = scrollStates.getValue(page)

    Dialog(
        properties = DialogProperties(usePlatformDefaultWidth = false),
        onDismissRequest = onDismiss,
    ) {
        val dialogWindowProvider = LocalView.current.parent as? DialogWindowProvider
        dialogWindowProvider?.window?.setDimAmount(0f)

        BackHandler(enabled = page != SettingsPage.Main) {
            page = page.parent
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        modifier = Modifier.align(Alignment.TopStart).size(22.dp),
                        onClick = {
                            if (page == SettingsPage.Main) onDismiss() else page = page.parent
                        }
                    ) { Icon(Icons.AutoMirrored.Default.ArrowBackIos, "back button") }

                    Text(
                        stringResource(page.title),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            },
            floatingActionButton = {
                val isVisible by remember(scrollState) {
                    derivedStateOf {
                        scrollState.maxValue == 0 || scrollState.value < scrollState.maxValue
                    }
                }
                AnimatedVisibility(
                    isVisible,
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut() + scaleOut()
                ) {
                    ExtendedFloatingActionButton(
                        onClick = {
                            onReload()
                            onDismiss()
                        },
                        text = {
                            Text(
                                stringResource(R.string.apply_immediately)
                            )
                        },
                        icon = {
                            Icon(Icons.Default.Bolt, null)
                        }
                    )
                }
            }
        ) { paddingValues ->
            AnimatedContent(
                targetState = page,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                transitionSpec = {
                    val direction = if (targetState == SettingsPage.Main) -1 else 1
                    (slideInHorizontally { direction * it / 4 } + fadeIn()) togetherWith
                            (slideOutHorizontally { -direction * it / 4 } + fadeOut())
                },
                label = "settings page"
            ) { target ->
                SettingsContent(
                    page = target,
                    onNavigate = { page = it },
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollStates.getValue(target))
                        .padding(16.dp)
                )
            }
        }

    }
}


