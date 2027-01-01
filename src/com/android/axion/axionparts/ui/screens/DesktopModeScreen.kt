/*
 * Copyright (C) 2025-2026 AxionOS Project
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

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.android.axion.axionparts.R
import com.android.axion.compose.preferences.ClickablePreference
import com.android.axion.compose.preferences.PreferenceGroup
import com.android.axion.compose.preferences.SecureListPreference
import com.android.axion.compose.preferences.SecureSettingSlider
import com.android.axion.compose.scaffold.AxionScaffold

private const val MAX_TASKBAR_RECENT_APPS = 10

fun supportsDesktopMode(context: Context) =
    context.resources.getBoolean(com.android.internal.R.bool.config_isDesktopModeSupported) &&
        context.resources.getBoolean(
            com.android.internal.R.bool.config_canInternalDisplayHostDesktops
        )

@Composable
fun DesktopModeScreen(onBackClick: () -> Unit) {
    var showPcMode by rememberSaveable { mutableStateOf(false) }

    if (showPcMode) {
        BackHandler { showPcMode = false }
        PcModeScreen(onBackClick = { showPcMode = false })
        return
    }

    val off = stringResource(R.string.desktop_mode_off)

    AxionScaffold(title = stringResource(R.string.desktop_mode), onBackClick = onBackClick) {
        paddingValues ->
        Column(
            modifier =
                Modifier.fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PreferenceGroup(title = stringResource(R.string.desktop_mode_windows)) {
                item {
                    SecureListPreference(
                        key = "desktop_mode_on_keyboard",
                        title = stringResource(R.string.open_apps_in_windows),
                        summary = stringResource(R.string.open_apps_in_windows_summary),
                        options =
                            listOf(
                                "0" to off,
                                "1" to stringResource(R.string.open_apps_in_windows_keyboard),
                                "2" to stringResource(R.string.open_apps_in_windows_always),
                            ),
                        defaultValue = "0",
                    )
                }
                item {
                    SecureListPreference(
                        key = "desktop_mode_app_handle_style",
                        title = stringResource(R.string.app_handle_style),
                        summary = stringResource(R.string.app_handle_style_summary),
                        options =
                            listOf(
                                "0" to stringResource(R.string.app_handle_style_pill),
                                "1" to stringResource(R.string.app_handle_style_hidden),
                                "2" to stringResource(R.string.app_handle_style_dots),
                            ),
                        defaultValue = "1",
                    )
                }
            }
            PreferenceGroup(title = stringResource(R.string.desktop_mode_taskbar)) {
                item {
                    SecureSettingSlider(
                        settingKey = "pref_taskbar_recent_apps",
                        title = stringResource(R.string.taskbar_recent_apps),
                        summary = stringResource(R.string.taskbar_recent_apps_summary),
                        min = 0,
                        max = MAX_TASKBAR_RECENT_APPS,
                        defaultValue = 0,
                        formatValue = { if (it == 0) off else it.toString() },
                    )
                }
            }
            PreferenceGroup(title = stringResource(R.string.pc_mode_title)) {
                item {
                    ClickablePreference(
                        title = stringResource(R.string.pc_mode_settings),
                        summary = stringResource(R.string.pc_mode_summary),
                        onClick = { showPcMode = true },
                    )
                }
            }
        }
    }
}
