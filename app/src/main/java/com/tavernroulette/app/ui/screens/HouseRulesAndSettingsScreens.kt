package com.tavernroulette.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tavernroulette.app.BuildConfig
import com.tavernroulette.app.data.local.CustomDareEntity
import com.tavernroulette.app.data.local.UserSettings
import com.tavernroulette.app.domain.model.AppLanguage
import com.tavernroulette.app.domain.model.DrinkIntensity
import com.tavernroulette.app.domain.model.HouseRules
import com.tavernroulette.app.ui.strings.TavernStrings
import com.tavernroulette.app.ui.theme.TavernColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HouseRulesScreen(
    strings: TavernStrings,
    houseRules: HouseRules,
    customDares: List<CustomDareEntity>,
    onBack: () -> Unit,
    onUpdateRules: (chamberCount: Int, loadedCount: Int, chaosEnabled: Boolean) -> Unit,
    onAddDare: (title: String, text: String, shots: Int, DrinkIntensity) -> Unit,
    onDeleteDare: (CustomDareEntity) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var text by remember { mutableStateOf("") }
    var shots by remember { mutableIntStateOf(1) }

    Scaffold(
        containerColor = TavernColors.DeepMahogany,
        topBar = {
            TopAppBar(
                title = { Text(strings.houseRules, color = TavernColors.NeonAmber) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = TavernColors.TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TavernColors.TableWoodDark)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(strings.chambersCountLabel, color = TavernColors.NeonAmberGlow, fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(6, 8, 12).forEach { count ->
                    FilterChip(
                        selected = houseRules.chamberCount == count,
                        onClick = { onUpdateRules(count, houseRules.loadedCount.coerceAtMost(count - 1), houseRules.chaosCardsEnabled) },
                        label = { Text("$count") }
                    )
                }
            }

            Text(strings.loadedCountLabel, color = TavernColors.NeonAmberGlow, fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..(houseRules.chamberCount / 2)).forEach { loaded ->
                    FilterChip(
                        selected = houseRules.loadedCount == loaded,
                        onClick = { onUpdateRules(houseRules.chamberCount, loaded, houseRules.chaosCardsEnabled) },
                        label = { Text("$loaded") }
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(strings.customDaresTitle, style = MaterialTheme.typography.titleMedium, color = TavernColors.NeonAmber)

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(strings.dareTitleHint) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(strings.dareTextHint) },
                modifier = Modifier.fillMaxWidth()
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 2, 3).forEach { s ->
                    FilterChip(
                        selected = shots == s,
                        onClick = { shots = s },
                        label = { Text("$s ${strings.shotsLabel}") }
                    )
                }
            }
            Button(
                onClick = {
                    onAddDare(title, text, shots, DrinkIntensity.PARTY)
                    title = ""
                    text = ""
                },
                enabled = title.isNotBlank() && text.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = TavernColors.NeonAmber, contentColor = TavernColors.DeepMahogany)
            ) {
                Text(strings.addDare, fontWeight = FontWeight.Bold)
            }

            customDares.forEach { dare ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = TavernColors.CardSurface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(dare.title, fontWeight = FontWeight.Bold, color = TavernColors.TextPrimary)
                            Text(dare.text, style = MaterialTheme.typography.bodySmall, color = TavernColors.TextSecondary)
                        }
                        IconButton(onClick = { onDeleteDare(dare) }) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = TavernColors.NeonCrimsonBright)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    strings: TavernStrings,
    settings: UserSettings,
    onBack: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onAutoUpdateChange: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit
) {
    Scaffold(
        containerColor = TavernColors.DeepMahogany,
        topBar = {
            TopAppBar(
                title = { Text(strings.settings, color = TavernColors.NeonAmber) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = TavernColors.TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TavernColors.TableWoodDark)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(strings.languageLabel, color = TavernColors.NeonAmberGlow, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = settings.language == AppLanguage.HEBREW,
                    onClick = { onLanguageChange(AppLanguage.HEBREW) },
                    label = { Text("עברית (RTL)") }
                )
                FilterChip(
                    selected = settings.language == AppLanguage.ENGLISH,
                    onClick = { onLanguageChange(AppLanguage.ENGLISH) },
                    label = { Text("English (LTR)") }
                )
            }

            SettingToggleRow(strings.soundLabel, settings.soundEnabled, onSoundChange)
            SettingToggleRow(strings.hapticsLabel, settings.hapticsEnabled, onHapticsChange)
            SettingToggleRow(strings.autoUpdateLabel, settings.autoCheckUpdatesOnLaunch, onAutoUpdateChange)

            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onCheckUpdates,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("${strings.checkUpdates} (v${BuildConfig.VERSION_NAME})", color = TavernColors.NeonAmberGlow)
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = TavernColors.TextPrimary, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
