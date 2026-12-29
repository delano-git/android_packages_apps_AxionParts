/*
 * Copyright (C) 2025 AxionOS Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.axion.axionparts.ui.screens

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.android.axion.axionparts.R
import com.android.axion.axionparts.ui.components.FeatureCard
import com.android.axion.compose.preferences.BasePreference
import com.android.axion.compose.preferences.PreferenceGroup
import com.android.axion.compose.preferences.rememberSecureSettingStringState
import com.android.axion.compose.scaffold.AxionScaffold

private const val WINDOW_MODE_KEY = "desktop_mode_on_keyboard"
private val WINDOW_MODES =
    linkedMapOf(
        "0" to R.string.open_apps_in_windows_off,
        "1" to R.string.open_apps_in_windows_keyboard,
        "2" to R.string.open_apps_in_windows_always,
    )

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MultitaskingScreen(onBackClick: (() -> Unit)? = null) {
    var currentSubScreen by rememberSaveable { mutableStateOf<String?>(null) }

    if (currentSubScreen != null) {
        BackHandler { currentSubScreen = null }
    }

    val motionScheme = MaterialTheme.motionScheme
    AnimatedContent(
        targetState = currentSubScreen,
        transitionSpec = {
            if (targetState != null) {
                (slideInHorizontally(motionScheme.defaultSpatialSpec()) { it } + fadeIn(motionScheme.defaultEffectsSpec())).togetherWith(
                    slideOutHorizontally(motionScheme.defaultSpatialSpec()) { -it / 3 } + fadeOut(motionScheme.defaultEffectsSpec())
                )
            } else {
                (slideInHorizontally(motionScheme.defaultSpatialSpec()) { -it / 3 } + fadeIn(motionScheme.defaultEffectsSpec())).togetherWith(
                    slideOutHorizontally(motionScheme.defaultSpatialSpec()) { it } + fadeOut(motionScheme.defaultEffectsSpec())
                )
            }
        },
        label = "multitaskingSubScreen",
    ) { subScreen ->
        when (subScreen) {
            null -> {
                AxionScaffold(
                    title = stringResource(R.string.multitasking),
                    onBackClick = { onBackClick?.invoke() },
                ) { innerPadding ->
                    MultitaskingContent(
                        modifier = Modifier.padding(innerPadding),
                        onNavigateToPcMode = { currentSubScreen = "pcmode" },
                        onNavigateToAppOrientation = { currentSubScreen = "app_orientation" },
                        onNavigateToAppWindows = { currentSubScreen = "app_windows" },
                    )
                }
            }
            "pcmode" -> {
                PcModeScreen(onBackClick = { currentSubScreen = null })
            }
            "app_orientation" -> {
                AppOrientationScreen(onBackClick = { currentSubScreen = null })
            }
            "app_windows" -> {
                AppWindowsScreen(onBackClick = { currentSubScreen = null })
            }
        }
    }
}

@Composable
private fun MultitaskingContent(
    modifier: Modifier = Modifier,
    onNavigateToPcMode: () -> Unit = {},
    onNavigateToAppOrientation: () -> Unit = {},
    onNavigateToAppWindows: () -> Unit = {},
) {
    val context = LocalContext.current

    Column(
        modifier =
            modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FeatureCard(
                title = stringResource(R.string.sidebar),
                subtitle = stringResource(R.string.sidebar_summary),
                icon = Icons.AutoMirrored.Filled.ViewSidebar,
                onClick = {
                    val intent =
                        Intent().apply {
                            component =
                                ComponentName(
                                    "com.android.edge.bar",
                                    "com.android.edge.bar.settings.SettingsActivity",
                                )
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                    context.startActivity(intent)
                },
                illustrationColor = MaterialTheme.colorScheme.primaryContainer,
                iconTint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            FeatureCard(
                title = stringResource(R.string.pc_mode_settings),
                subtitle = stringResource(R.string.pc_mode_summary),
                icon = Icons.Filled.DesktopWindows,
                onClick = onNavigateToPcMode,
                illustrationColor = MaterialTheme.colorScheme.tertiaryContainer,
                iconTint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FeatureCard(
                title = stringResource(R.string.app_orientation),
                subtitle = stringResource(R.string.app_orientation_summary),
                icon = Icons.Filled.ScreenRotation,
                onClick = onNavigateToAppOrientation,
                illustrationColor = MaterialTheme.colorScheme.secondaryContainer,
                iconTint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            if (canOpenAppsInWindows(context)) {
                val (windowMode) = rememberSecureSettingStringState(WINDOW_MODE_KEY, "0")
                FeatureCard(
                    title = stringResource(R.string.open_apps_in_windows),
                    subtitle =
                        stringResource(
                            WINDOW_MODES[windowMode] ?: R.string.open_apps_in_windows_off
                        ),
                    icon = Icons.Filled.PictureInPicture,
                    onClick = onNavigateToAppWindows,
                    illustrationColor = MaterialTheme.colorScheme.primaryContainer,
                    iconTint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun AppWindowsScreen(onBackClick: () -> Unit) {
    val (windowMode, setWindowMode) = rememberSecureSettingStringState(WINDOW_MODE_KEY, "0")

    AxionScaffold(
        title = stringResource(R.string.open_apps_in_windows),
        onBackClick = onBackClick,
    ) { innerPadding ->
        Column(
            modifier =
                Modifier.fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = stringResource(R.string.open_apps_in_windows_summary),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            PreferenceGroup(modifier = Modifier.selectableGroup()) {
                WINDOW_MODES.forEach { (mode, label) ->
                    item {
                        BasePreference(
                            title = stringResource(label),
                            modifier =
                                Modifier.selectable(
                                    selected = mode == windowMode,
                                    role = Role.RadioButton,
                                    onClick = { setWindowMode(mode) },
                                ),
                            widget = { RadioButton(selected = mode == windowMode, onClick = null) },
                        )
                    }
                }
            }
        }
    }
}

private fun canOpenAppsInWindows(context: Context) =
    context.resources.getBoolean(com.android.internal.R.bool.config_isDesktopModeSupported) &&
        context.resources.getBoolean(
            com.android.internal.R.bool.config_canInternalDisplayHostDesktops
        )
