package com.eepiemi.materialbook.ui.components.settings

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.rememberTransition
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.eepiemi.materialbook.R
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalTransitionApi::class)
@Composable
fun SettingsDialog(
    onDismiss: () -> Unit,
    onReload: () -> Unit
) {
    var page by rememberSaveable { mutableStateOf(SettingsPage.Main) }
    val scrollStates = SettingsPage.entries.associateWith { rememberScrollState() }
    val scrollState = scrollStates.getValue(page)

    val transitionState = remember { SeekableTransitionState(page) }
    val transition = rememberTransition(transitionState, label = "settings page")
    val scope = rememberCoroutineScope()
    var returnJob by remember { mutableStateOf<Job?>(null) }

    LaunchedEffect(page) {
        transitionState.animateTo(page)
    }

    Dialog(
        properties = DialogProperties(usePlatformDefaultWidth = false),
        onDismissRequest = onDismiss,
    ) {
        val dialogWindowProvider = LocalView.current.parent as? DialogWindowProvider
        dialogWindowProvider?.window?.setDimAmount(0f)

        PredictiveBackHandler(enabled = page != SettingsPage.Main) { backEvents ->
            returnJob?.cancel()
            try {
                backEvents.collect { event ->
                    transitionState.seekTo(event.progress, targetState = page.parent)
                }
                page = page.parent
            } catch (e: CancellationException) {
                returnJob = scope.launch {
                    animate(transitionState.fraction, 0f) { value, _ ->
                        launch {
                            if (value > 0f) transitionState.seekTo(value)
                            else transitionState.snapTo(page)
                        }
                    }
                }
                throw e
            }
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

                    transition.AnimatedContent(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth()
                            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                            .drawWithContent {
                                drawContent()
                                val arrow = 14.dp.toPx() / size.width
                                val edge = 50.dp.toPx() / size.width

                                val stops = if (layoutDirection == LayoutDirection.Ltr) {
                                    arrayOf(0f to Color.Transparent, arrow to Color.Transparent, arrow + edge to Color.Black, 1f - edge to Color.Black, 1f to Color.Transparent)
                                } else {
                                    arrayOf(0f to Color.Transparent, edge to Color.Black, 1f - arrow - edge to Color.Black, 1f - arrow to Color.Transparent, 1f to Color.Transparent)
                                }
                                drawRect(Brush.horizontalGradient(*stops), blendMode = BlendMode.DstIn)
                            },
                        transitionSpec = {
                            val direction = if (targetState == SettingsPage.Main) -1 else 1
                            slideInHorizontally { fullWidth -> direction * fullWidth } togetherWith
                                    slideOutHorizontally { fullWidth -> -direction * fullWidth }
                        }
                    ) { target ->
                        Text(
                            stringResource(target.title),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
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
            transition.AnimatedContent(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                transitionSpec = {
                    val direction = if (targetState == SettingsPage.Main) -1 else 1
                    slideInHorizontally { fullWidth -> direction * fullWidth } togetherWith
                            slideOutHorizontally { fullWidth -> -direction * fullWidth }
                }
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


