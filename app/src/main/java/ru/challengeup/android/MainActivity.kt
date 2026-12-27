package ru.challengeup.android

import androidx.compose.foundation.isSystemInDarkTheme
import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val workRequest = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS).build()
        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            "daily_reminder",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )

        setContent {
            ChallengeUpTheme {
                ChallengeUpApp()
            }
        }
    }
}

@Composable
fun ChallengeUpTheme(content: @Composable () -> Unit) {
    val darkTheme = isSystemInDarkTheme()
    val dynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colorScheme = when {
        dynamicColor && darkTheme -> dynamicDarkColorScheme(LocalContext.current)
        dynamicColor && !darkTheme -> dynamicLightColorScheme(LocalContext.current)
        darkTheme -> darkColorScheme()
        else -> lightColorScheme()
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}

sealed class Screen {
    data object Home : Screen()
    data object Create : Screen()
    data class Detail(val challengeId: Int) : Screen()
}

@Composable
fun ChallengeUpApp(viewModel: ChallengeViewModel = viewModel()) {
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    val context = LocalContext.current

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    when (val s = screen) {
        is Screen.Home -> MainScreen(
            viewModel = viewModel,
            onOpen = { id -> screen = Screen.Detail(id) },
            onCreate = { screen = Screen.Create }
        )
        is Screen.Create -> CreateChallengeScreen(
            viewModel = viewModel,
            onBack = { screen = Screen.Home },
            onDone = { screen = Screen.Home }
        )
        is Screen.Detail -> ChallengeDetailScreen(
            challengeId = s.challengeId,
            viewModel = viewModel,
            onBack = { screen = Screen.Home },
            onShare = { challenge, completed ->
                shareProgress(context, challenge, completed)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: ChallengeViewModel,
    onOpen: (Int) -> Unit,
    onCreate: () -> Unit
) {
    val challenges by viewModel.activeChallenges.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Челленджи") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreate) {
                Icon(Icons.Default.Add, contentDescription = "Создать")
            }
        }
    ) { padding ->
        if (challenges.isEmpty()) {
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Нет активных челленджей.\nНажмите +, чтобы создать.", textAlign = TextAlign.Center)
            }
        } else {
            LazyColumn(
                contentPadding = padding,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                items(challenges) { challenge ->
                    Card(
                        onClick = { onOpen(challenge.id) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(challenge.title, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(challenge.description, style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Длительность: ${challenge.durationDays} дн.",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateChallengeScreen(
    viewModel: ChallengeViewModel,
    onBack: () -> Unit,
    onDone: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var days by remember { mutableIntStateOf(30) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Новый челлендж") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Название челленджа") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Описание") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            Text("Длительность: $days дней")
            Slider(
                value = days.toFloat(),
                onValueChange = { days = it.toInt() },
                valueRange = 7f..90f
            )
            Button(
                onClick = {
                    viewModel.createChallenge(title, description, days)
                    onDone()
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Начать челлендж")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengeDetailScreen(
    challengeId: Int,
    viewModel: ChallengeViewModel,
    onBack: () -> Unit,
    onShare: (Challenge, Int) -> Unit
) {
    val challenge by viewModel.observeChallenge(challengeId)
        .collectAsStateWithLifecycle(initialValue = null)
    val checkIns by viewModel.observeCheckIns(challengeId)
        .collectAsStateWithLifecycle(initialValue = emptyList())

    val ch = challenge ?: return
    val completedDays = checkIns.count { it.completed }
    val totalDays = ch.durationDays
    val progress = if (totalDays > 0) completedDays.toFloat() / totalDays else 0f

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(ch.title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            Text(ch.description, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(16.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Text("$completedDays из $totalDays дней", style = MaterialTheme.typography.titleMedium)
            if (completedDays >= totalDays) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "🎉 Челлендж пройден полностью!",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { onShare(ch, completedDays) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Поделиться")
                }
                OutlinedButton(
                    onClick = {
                        viewModel.archiveChallenge(ch.id)
                        onBack()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Завершить")
                }
            }
            Spacer(Modifier.height(16.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                gridItems((0 until totalDays).toList()) { dayIndex ->
                    val done = checkIns.firstOrNull { it.dayIndex == dayIndex }?.completed == true
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (done) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable {
                                viewModel.toggleDay(challengeId, dayIndex, !done)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${dayIndex + 1}",
                            color = if (done) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
