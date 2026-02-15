package com.ezberkolay

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ezberkolay.data.ContentRepository
import com.ezberkolay.data.Hadith
import com.ezberkolay.data.ProgressState
import com.ezberkolay.data.ProgressStore
import com.ezberkolay.data.Verse
import com.ezberkolay.reminder.ReminderScheduler
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val progressStore = ProgressStore(this)
        val contentRepository = ContentRepository(this)
        ReminderScheduler(this).scheduleDailyReminder()

        setContent {
            MaterialTheme {
                EzberApp(
                    verses = contentRepository.loadVerses(),
                    hadiths = contentRepository.loadHadiths(),
                    progressStore = progressStore
                )
            }
        }
    }
}

@Composable
fun EzberApp(verses: List<Verse>, hadiths: List<Hadith>, progressStore: ProgressStore) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var progressState by remember { mutableStateOf(ProgressState()) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        progressStore.progress.collectLatest { progressState = it }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            TabRow(selectedTabIndex = selectedTab) {
                listOf("Ayetler", "Hadisler", "İlerleme").forEachIndexed { index, title ->
                    Tab(selected = selectedTab == index, onClick = { selectedTab = index }, text = { Text(title) })
                }
            }

            when (selectedTab) {
                0 -> StudyCard(
                    title = "Ayet Ezberi",
                    items = verses.map { "${it.surah} ${it.ayah}" to "${it.arabic}\n${it.turkish}" },
                    onComplete = {
                        scope.launch { progressStore.markCompleted(LocalDate.now().toEpochDay()) }
                    }
                )

                1 -> StudyCard(
                    title = "Tac Hadis Ezberi",
                    items = hadiths.map { "${it.source} - ${it.chapter}" to "${it.textArabic}\n${it.textTurkish}" },
                    onComplete = {
                        scope.launch { progressStore.markCompleted(LocalDate.now().toEpochDay()) }
                    }
                )

                else -> ProgressCard(progressState = progressState, onGoalChanged = { goal ->
                    scope.launch { progressStore.updateGoal(goal) }
                })
            }
        }
    }
}

@Composable
fun StudyCard(
    title: String,
    items: List<Pair<String, String>>,
    onComplete: () -> Unit
) {
    var index by remember { mutableIntStateOf(0) }
    var hidden by remember { mutableStateOf(false) }
    val safeItems = if (items.isEmpty()) listOf("İçerik" to "Veri bulunamadı") else items
    val (header, text) = safeItems[index % safeItems.size]

    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(header, style = MaterialTheme.typography.titleMedium)
                Text(if (hidden) "••••••••••" else text)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { hidden = !hidden }) { Text(if (hidden) "Göster" else "Gizle") }
            Button(onClick = {
                onComplete()
                index = (index + 1) % safeItems.size
            }) { Text("Ezberledim") }
        }
    }
}

@Composable
fun ProgressCard(progressState: ProgressState, onGoalChanged: (Int) -> Unit) {
    var value by remember(progressState.dailyGoal) { mutableStateOf(progressState.dailyGoal.toString()) }
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Bugünkü İlerleme", style = MaterialTheme.typography.headlineSmall)
        Text("Tamamlanan tekrar: ${progressState.completedToday}")
        Text("Günlük hedef: ${progressState.dailyGoal}")
        OutlinedTextField(
            value = value,
            onValueChange = { value = it.filter(Char::isDigit) },
            label = { Text("Yeni günlük hedef") }
        )
        Button(onClick = { onGoalChanged(value.toIntOrNull() ?: progressState.dailyGoal) }) {
            Text("Hedefi Güncelle")
        }
    }
}
