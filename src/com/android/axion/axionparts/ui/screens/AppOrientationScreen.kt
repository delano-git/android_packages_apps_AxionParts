/*
 * Copyright (C) 2026 AxionOS Project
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

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.android.axion.axionparts.R
import com.android.axion.compose.applist.AppFilter
import com.android.axion.compose.applist.rememberFilteredAppList
import com.android.axion.compose.preferences.BasePreference
import com.android.axion.compose.preferences.PreferencePosition
import com.android.axion.compose.scaffold.AxionScaffold

private const val APP_ALLOWED_ROTATIONS_KEY = "app_allowed_rotations"
private const val FOLLOW_APP = 0
private const val ALL_ANGLES = 1 or 2 or 4 or 8

private val ANGLES =
    listOf(
        1 to R.string.app_orientation_0,
        2 to R.string.app_orientation_90,
        4 to R.string.app_orientation_180,
        8 to R.string.app_orientation_270,
    )

private fun loadAppRotations(context: Context): Map<String, Int> =
    Settings.Secure.getString(context.contentResolver, APP_ALLOWED_ROTATIONS_KEY)
        .orEmpty()
        .split(",")
        .mapNotNull { entry ->
            val angles = entry.substringAfter("=", "").toIntOrNull()?.and(ALL_ANGLES) ?: FOLLOW_APP
            if (angles == FOLLOW_APP) null else entry.substringBefore("=") to angles
        }
        .toMap()

private fun saveAppRotation(context: Context, packageName: String, angles: Int): Map<String, Int> {
    val rotations = loadAppRotations(context).toMutableMap()
    if (angles == FOLLOW_APP) rotations.remove(packageName) else rotations[packageName] = angles
    Settings.Secure.putString(
        context.contentResolver,
        APP_ALLOWED_ROTATIONS_KEY,
        rotations.entries.joinToString(",") { "${it.key}=${it.value}" },
    )
    return rotations
}

private fun takeRequestedPackage(context: Context): String? {
    val intent = (context as? Activity)?.intent ?: return null
    val packageName = intent.getStringExtra(Intent.EXTRA_PACKAGE_NAME)
    intent.removeExtra(Intent.EXTRA_PACKAGE_NAME)
    return packageName
}

private fun loadLabel(context: Context, packageName: String): String =
    try {
        val pm = context.packageManager
        pm.getApplicationInfo(packageName, 0).loadLabel(pm).toString()
    } catch (e: PackageManager.NameNotFoundException) {
        packageName
    }

@Composable
fun AppOrientationScreen(onBackClick: (() -> Unit)? = null) {
    val context = LocalContext.current
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var editedPackage by rememberSaveable { mutableStateOf(takeRequestedPackage(context)) }
    val initialRotations = remember { loadAppRotations(context) }
    var rotations by remember { mutableStateOf(initialRotations) }
    val filteredApps by
        rememberFilteredAppList(searchQuery, AppFilter.LAUNCHABLE_ONLY, AppFilter.NO_OVERLAYS)
    val apps =
        remember(filteredApps) { filteredApps.sortedBy { it.packageName !in initialRotations } }

    AxionScaffold(
        title = stringResource(R.string.app_orientation),
        onBackClick = { onBackClick?.invoke() },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            item {
                Column(
                    modifier = Modifier.padding(bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = stringResource(R.string.app_orientation_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text(stringResource(R.string.search_apps)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    )
                }
            }
            itemsIndexed(apps, key = { _, app -> app.packageName }) { index, app ->
                BasePreference(
                    title = app.label,
                    summary = rotationSummary(rotations[app.packageName] ?: FOLLOW_APP),
                    iconDrawable = app.icon,
                    position =
                        when {
                            apps.size == 1 -> PreferencePosition.Single
                            index == 0 -> PreferencePosition.Top
                            index == apps.lastIndex -> PreferencePosition.Bottom
                            else -> PreferencePosition.Middle
                        },
                    modifier = Modifier.clickable { editedPackage = app.packageName },
                )
            }
        }
    }

    editedPackage?.let { packageName ->
        AppOrientationDialog(
            title = remember(packageName) { loadLabel(context, packageName) },
            initialAngles = rotations[packageName] ?: FOLLOW_APP,
            onDismiss = { editedPackage = null },
            onSave = { angles ->
                rotations = saveAppRotation(context, packageName, angles)
                editedPackage = null
            },
        )
    }
}

@Composable
private fun rotationSummary(angles: Int): String {
    if (angles == FOLLOW_APP) return stringResource(R.string.app_orientation_follow_app)
    val labels = ANGLES.filter { (bit, _) -> angles and bit != 0 }.map { stringResource(it.second) }
    return labels.joinToString(", ")
}

@Composable
private fun AppOrientationDialog(
    title: String,
    initialAngles: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit,
) {
    var custom by rememberSaveable { mutableStateOf(initialAngles != FOLLOW_APP) }
    var angles by rememberSaveable {
        mutableIntStateOf(if (initialAngles == FOLLOW_APP) ALL_ANGLES else initialAngles)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                ModeRow(R.string.app_orientation_follow_app, selected = !custom) { custom = false }
                ModeRow(R.string.app_orientation_custom, selected = custom) { custom = true }
                ANGLES.forEach { (bit, label) ->
                    Row(
                        modifier =
                            Modifier.fillMaxWidth()
                                .toggleable(
                                    value = angles and bit != 0,
                                    enabled = custom,
                                    role = Role.Checkbox,
                                    onValueChange = { angles = angles xor bit },
                                )
                                .padding(start = 32.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = angles and bit != 0,
                            onCheckedChange = null,
                            enabled = custom,
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(stringResource(label))
                    }
                }
                Text(
                    text = stringResource(R.string.app_orientation_warning),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(if (custom) angles else FOLLOW_APP) },
                enabled = !custom || angles != FOLLOW_APP,
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}

@Composable
private fun ModeRow(label: Int, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
                .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(modifier = Modifier.width(16.dp))
        Text(stringResource(label), style = MaterialTheme.typography.bodyLarge)
    }
}
