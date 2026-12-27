package ru.challengeup.android

import androidx.compose.foundation.horizontalScroll
import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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
            ImpulseTheme {
                ImpulseApp()
            }
        }
    }
}

@Composable
fun ImpulseTheme(content: @Composable () -> Unit) {
    val darkTheme = isSystemInDarkTheme()
    val dynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colorScheme = when {
        dynamicColor && darkTheme -> dynamicDarkColorScheme(LocalContext.current)
        dynamicColor && !darkTheme -> dynamicLightColorScheme(LocalContext.current)
        darkTheme -> darkColorScheme(
            primary = Color(0xFF9B8CFF),
            secondary = Color(0xFFFFD166),
            background = Color(0xFF121118),
            surface = Color(0xFF1D1B2A)
        )
        else -> lightColorScheme(
            primary = Color(0xFF5B4BFF),
            secondary = Color(0xFFFF8A65)
        )
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}

sealed class Screen {
    data object Home : Screen()
    data object Create : Screen()
    data class Detail(val challengeId: Int) : Screen()
}

fun categoryColors(category: String): List<Color> = when (category) {
    "Здоровье" -> listOf(Color(0xFF00B894), Color(0xFF00CEC9))
    "Фокус" -> listOf(Color(0xFF6C5CE7), Color(0xFF8E7CFF))
    "Дисциплина" -> listOf(Color(0xFFFF7675), Color(0xFFFF9F43))
    "Мышление" -> listOf(Color(0xFF0984E3), Color(0xFF74B9FF))
    else -> listOf(Color(0xFF5B4BFF), Color(0xFF9B8CFF))
}

@Composable
fun ImpulseApp(viewModel: ChallengeViewModel = viewModel()) {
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
        is Screen.Home -> HomeScreen(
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
            onShare = { ch, done -> shareProgress(context, ch, done) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: ChallengeViewModel,
    onOpen: (Int) -> Unit,
    onCreate: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    val active by viewModel.activeChallenges.collectAsStateWithLifecycle()
    val totalCompleted by viewModel.totalCompleted.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("Мои") }
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Icon(Icons.Default.Explore, contentDescription = null) },
                    label = { Text("Каталог") }
                )
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreate,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Свой вызов") }
            )
        }
    ) { padding ->
        if (tab == 0) {
            MyChallengesTab(active, totalCompleted, onOpen, padding)
        } else {
            CatalogTab(active, viewModel, padding)
        }
    }
}

@Composable
fun MyChallengesTab(
    active: List<Challenge>,
    totalCompleted: Int,
    onOpen: (Int) -> Unit,
    padding: PaddingValues
) {
    val dateStr = remember {
        SimpleDateFormat("d MMMM, EEEE", Locale("ru")).format(Date())
    }
    val quote = remember {
        Motivation.quotes[(System.currentTimeMillis() / 86400000L).toInt() % Motivation.quotes.size]
    }

    LazyColumn(
        contentPadding = PaddingValues(
            top = padding.calculateTopPadding() + 16.dp,
            bottom = padding.calculateBottomPadding() + 96.dp,
            start = 16.dp,
            end = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Column {
                Text(
                    "Привет! 👋",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    dateStr.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF5B4BFF), Color(0xFF8E7CFF), Color(0xFFFF6B6B))
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Text("Твой прогресс", color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatBadge("${active.size}", "активных")
                        StatBadge("$totalCompleted", "отметок")
                        StatBadge("${active.count { it.durationDays >= 21 }}", "длинных")
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("💡", fontSize = 26.sp)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        quote,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        if (active.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🚀", fontSize = 42.sp)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "Пока нет активных вызовов",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Открой «Каталог» и выбери первый челлендж на 7–30 дней или создай свой.",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            item {
                Text(
                    "Активные вызовы",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(active) { ch ->
                ActiveChallengeCard(ch, viewModel, onOpen)
            }
        }
    }
}

@Composable
fun StatBadge(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        Text(label, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
    }
}

@Composable
fun ActiveChallengeCard(
    challenge: Challenge,
    viewModel: ChallengeViewModel,
    onOpen: (Int) -> Unit
) {
    val checkIns by viewModel.observeCheckIns(challenge.id)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val done = checkIns.count { it.completed }
    val progress = if (challenge.durationDays > 0)
        done.toFloat() / challenge.durationDays else 0f
    val animated by animateFloatAsState(targetValue = progress, label = "progress")

    val todayIndex = (((System.currentTimeMillis() - challenge.startDateMillis) / 86400000L))
        .toInt()
        .coerceIn(0, challenge.durationDays - 1)
    val todayDone = checkIns.firstOrNull { it.dayIndex == todayIndex }?.completed == true
    val colors = categoryColors(challenge.category)

    Card(
        onClick = { onOpen(challenge.id) },
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(colors)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(challenge.emoji, fontSize = 24.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        challenge.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${challenge.category} • $done из ${challenge.durationDays} дн.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.first()
                )
            }

            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { animated },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = colors.first(),
                trackColor = colors.first().copy(alpha = 0.18f)
            )
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = Color(0xFFFF6B35),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Серия: ${done}", style = MaterialTheme.typography.labelMedium)
                }
                FilledTonalButton(
                    onClick = {
                        viewModel.toggleDay(challenge.id, todayIndex, !todayDone)
                    },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Icon(
                        if (todayDone) Icons.Default.CheckCircle else Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (todayDone) "Сегодня ✓" else "Отметить")
                }
            }
        }
    }
}

@Composable
fun CatalogTab(
    active: List<Challenge>,
    viewModel: ChallengeViewModel,
    padding: PaddingValues
) {
    var selectedCat by remember { mutableStateOf("Все") }
    val cats = listOf("Все") + PresetCatalog.categories
    val filtered = remember(selectedCat) {
        if (selectedCat == "Все") PresetCatalog.list
        else PresetCatalog.list.filter { it.category == selectedCat }
    }

    LazyColumn(
        contentPadding = PaddingValues(
            top = padding.calculateTopPadding() + 16.dp,
            bottom = padding.calculateBottomPadding() + 96.dp,
            start = 16.dp,
            end = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Column {
                Text(
                    "Каталог вызовов",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Выбери готовую программу и начни сегодня",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            LazyRowChips(cats, selectedCat) { selectedCat = it }
        }
        items(filtered) { preset ->
            val alreadyActive = active.any { it.title == preset.title }
            PresetCard(preset, alreadyActive) {
                if (!alreadyActive) viewModel.startFromPreset(preset)
            }
        }
    }
}

@Composable
fun LazyRowChips(cats: List<String>, selected: String, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScrollCompat(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        cats.forEach { cat ->
            FilterChip(
                selected = cat == selected,
                onClick = { onSelect(cat) },
                label = { Text(cat) }
            )
        }
    }
}

@Composable
private fun Modifier.horizontalScrollCompat(): Modifier {
    return this.then(
        Modifier.horizontalScroll(rememberScrollState())
    )
}

@Composable
fun PresetCard(
    preset: PresetChallenge,
    alreadyActive: Boolean,
    onStart: () -> Unit
) {
    val colors = categoryColors(preset.category)
    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(colors)),
                contentAlignment = Alignment.Center
            ) {
                Text(preset.emoji, fontSize = 26.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(preset.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text(
                    preset.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVar
