package com.example.woundmanagement.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.woundmanagement.domain.scoring.BarthelScale
import com.example.woundmanagement.ui.strings.AppLanguage
import com.example.woundmanagement.ui.strings.LocalLanguage
import com.example.woundmanagement.ui.strings.S

/**
 * Indice di Barthel: l'operatore sceglie una riga per ognuna delle 10 attività, l'app
 * mostra e salva la somma. Nessuna fascia, colore o commento sul risultato (vincolo
 * non-DM). I testi delle voci sono quelli del modulo originale: vedi [BarthelScale].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarthelAssessmentScreen(
    patientId: Long,
    onSave: (BarthelScale.BarthelScore) -> Unit,
    onBack: () -> Unit
) {
    // Testo originale inglese per tutte le lingue tranne l'italiano (versione validata).
    val english = LocalLanguage.current != AppLanguage.IT
    val items = remember(english) { BarthelScale.items(english) }
    // -1 = voce non ancora scelta (0 è un punteggio valido).
    val values = remember { mutableStateListOf(*Array(10) { -1 }) }

    val allFilled = values.all { it >= 0 }
    val hasAnswers = values.any { it >= 0 }
    val total = values.filter { it >= 0 }.sum()

    // Guardia back: con voci già scelte chiede conferma prima di perdere l'inserimento
    var showExitDialog by remember { mutableStateOf(false) }
    val requestBack = { if (hasAnswers) showExitDialog = true else onBack() }
    androidx.activity.compose.BackHandler(enabled = hasAnswers) { showExitDialog = true }
    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text(S.unsavedExitTitle) },
            text = { Text(S.unsavedExitMessage) },
            confirmButton = {
                TextButton(onClick = { showExitDialog = false; onBack() }) { Text(S.unsavedExitConfirm) }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) { Text(S.cancel) }
            }
        )
    }

    val patientLabel = com.example.woundmanagement.ui.components.rememberPatientLabel(patientId)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(S.barthelScale)
                        com.example.woundmanagement.ui.components.PatientSubtitle(patientLabel)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = requestBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = S.back)
                    }
                },
                actions = {
                    com.example.woundmanagement.ui.components.InfoIconButton(text = S.infoBarthel)
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        if (allFilled) "${S.score}: $total/${BarthelScale.MAX_TOTAL}" else S.fillAllFields,
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            items.forEachIndexed { index, item ->
                ScaleChoiceItem(
                    title = item.title,
                    selectedKey = values[index],
                    options = item.options,
                    onSelect = { values[index] = it }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                if (english) BarthelScale.CITATION else BarthelScale.CITATION + "\n" + BarthelScale.CITATION_IT,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Guardia anti doppio-tap: l'insert è asincrono e la schermata si chiude solo
            // a salvataggio riuscito, quindi due tocchi rapidi creerebbero due rilevazioni.
            var saving by remember { mutableStateOf(false) }
            Button(
                onClick = {
                    if (!saving && allFilled) {
                        saving = true
                        onSave(BarthelScale.scoreOf(values.toList()))
                    }
                },
                enabled = allFilled && !saving,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (allFilled) S.saveAssessment else S.fillAllFields)
            }
        }
    }
}

/**
 * Voce a scelta singola con tutte le righe visibili prima della scelta: l'operatore
 * vede ogni descrizione e i suoi punti, non solo il numero.
 */
@Composable
private fun ScaleChoiceItem(
    title: String,
    selectedKey: Int,
    options: List<Pair<Int, String>>,
    onSelect: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        for ((points, text) in options) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(points) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = selectedKey == points, onClick = { onSelect(points) })
                Column(modifier = Modifier.weight(1f)) {
                    Text(text, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "$points",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
