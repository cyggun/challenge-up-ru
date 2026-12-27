@file:OptIn(ExperimentalMaterial3Api::class)

package ru.challengeup.android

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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
fun ImpulseApp(vm: ChallengeViewModel = viewModel()) {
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
            vm = vm,
            onOpen = { id -> screen = Screen.Detail(id) },
            onCreate = { screen = Screen.Create }
        )
        is Screen.Create -> CreateChallengeScreen(
            vm = vm,
            onBack = { screen = Screen.Home },
            onDone = { screen = Screen.Home }
        )
        is Screen.Detail -> ChallengeDetailScreen(
            challengeId = s.challengeId,
            vm = vm,
            onBack = { screen = Screen.Home },
            onShare = { ch, done -> shareProgress(context, ch, done) }
        )
    }
}

@Composable
fun HomeScreen(
    vm: ChallengeViewModel,
    onOpen: (Int) -> Unit,
    onCreate: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    val active by vm.activeChallenges.collectAsStateWithLifecycle()
    val totalCompleted by vm.totalCompleted.collectAsStateWithLifecycle()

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
            MyChallengesTab(
                active = active,
                totalCompleted = totalCompleted,
                onOpen = onOpen,
                padding = padding,
                vm = vm
            )
        } else {
            CatalogTab(active = active, vm = vm, padding = padding)
        }
    }
}

@Composable
fun MyChallengesTab(
    active: List<Challenge>,
    totalCompleted: Int,
    onOpen: (Int) -> Unit,
    padding: PaddingValues,
    vm: ChallengeViewModel
) {
    val dateStr = remember {
        SimpleDateFormat("d MMMM, EEEE", Locale("ru")).format(Date())
    }
    val quote = remember {
        Motivation.quotes[((System.currentTimeMillis() / 86400000L) % Motivation.quotes.size).toInt()]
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
                ActiveChallengeCard(ch, vm, onOpen)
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
    vm: ChallengeViewModel,
    onOpen: (Int) -> Unit
) {
    val checkIns by vm.observeCheckIns(challenge.id)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val done = checkIns.count { it.completed }
    val progress = if (challenge.durationDays > 0)
        done.toFloat() / challenge.durationDays else 0f
    val animated by animateFloatAsState(targetValue = progress, label = "progress")

    val todayIndex = (((System.currentTimeMillis() - challenge.startDateMillis) / 86400000L))
        .toInt()
        .coerceIn(0, (challenge.durationDays - 1).coerceAtLeast(0))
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
                    Text("Серия: $done", style = MaterialTheme.typography.labelMedium)
                }
                FilledTonalButton(
                    onClick = {
                        vm.toggleDay(challenge.id, todayIndex, !todayDone)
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
    vm: ChallengeViewModel,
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
                if (!alreadyActive) vm.startFromPreset(preset)
            }
        }
    }
}

@Composable
fun LazyRowChips(cats: List<String>, selected: String, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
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
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "${preset.category} • ${preset.days} дней",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.first(),
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onStart,
                enabled = !alreadyActive,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(if (alreadyActive) "Идёт" else "Начать")
            }
        }
    }
}

@Composable
fun CreateChallengeScreen(
    vm: ChallengeViewModel,
    onBack: () -> Unit,
    onDone: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var days by remember { mutableIntStateOf(21) }
    var category by remember { mutableStateOf("Привычка") }
    var emoji by remember { mutableStateOf("🎯") }

    val emojis = listOf("🎯", "🔥", "💪", "🧠", "📚", "💧", "🏃", "🧘", "🌙", "✍️")
    val cats = listOf("Привычка", "Здоровье", "Фокус", "Дисциплина", "Мышление")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Новый вызов") },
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
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Иконка вызова", fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                emojis.forEach { e ->
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(
                                if (emoji == e) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable { emoji = e },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(e, fontSize = 22.sp)
                    }
                }
            }

            Text("Категория", fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                cats.forEach { c ->
                    FilterChip(
                        selected = category == c,
                        onClick = { category = c },
                        label = { Text(c) }
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Название вызова") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Что и зачем делать") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                shape = RoundedCornerShape(14.dp)
            )

            Text("Длительность: $days дней", fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(7, 14, 21, 30, 60, 90).forEach { d ->
                    FilterChip(
                        selected = days == d,
                        onClick = { days = d },
                        label = { Text("$d") }
                    )
                }
            }
            Slider(
                value = days.toFloat(),
                onValueChange = { days = it.toInt() },
                valueRange = 7f..90f
            )

            Button(
                onClick = {
                    vm.createChallenge(title, description, days, category, emoji)
                    onDone()
                },
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Запустить вызов 🚀", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ChallengeDetailScreen(
    challengeId: Int,
    vm: ChallengeViewModel,
    onBack: () -> Unit,
    onShare: (Challenge, Int) -> Unit
) {
    val challenge by vm.observeChallenge(challengeId)
        .collectAsStateWithLifecycle(initialValue = null)
    val checkIns by vm.observeCheckIns(challengeId)
        .collectAsStateWithLifecycle(initialValue = emptyList())

    val ch = challenge ?: return
    val completedDays = checkIns.count { it.completed }
    val totalDays = ch.durationDays
    val progress = if (totalDays > 0) completedDays.toFloat() / totalDays else 0f
    val animated by animateFloatAsState(targetValue = progress, label = "ring")
    val colors = categoryColors(ch.category)

    val todayIndex = (((System.currentTimeMillis() - ch.startDateMillis) / 86400000L))
        .toInt()
        .coerceIn(0, (totalDays - 1).coerceAtLeast(0))
    val todayDone = checkIns.firstOrNull { it.dayIndex == todayIndex }?.completed == true

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(ch.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = { onShare(ch, completedDays) }) {
                        Icon(Icons.Default.Share, contentDescription = "Поделиться")
                    }
                    if (ch.isActive) {
                        IconButton(onClick = {
                            vm.setActive(ch.id, false)
                            onBack()
                        }) {
                            Icon(Icons.Default.Archive, contentDescription = "В архив")
                        }
                    } else {
                        IconButton(onClick = { vm.setActive(ch.id, true) }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Возобновить")
                        }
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
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(colors))
                    .padding(20.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(ch.emoji, fontSize = 34.sp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                ch.title,
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                "${ch.category} • $totalDays дней",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 13.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        ch.description,
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 14.sp
                    )
                }
            }

            Card(shape = RoundedCornerShape(22.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(110.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                            val inset = stroke.width / 2
                            val arcSize = Size(size.width - stroke.width, size.height - stroke.width)
                            drawArc(
                                color = colors.first().copy(alpha = 0.2f),
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = stroke
                            )
                            drawArc(
                                color = colors.first(),
                                startAngle = -90f,
                                sweepAngle = 360f * animated,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = stroke
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "${(progress * 100).toInt()}%",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 22.sp
                            )
                            Text("$completedDays/$totalDays", fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.width(20.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        InfoRow("🔥 Серия", "$completedDays дн.")
                        InfoRow("✅ Выполнено", "$completedDays")
                        InfoRow("⏳ Осталось", "${(totalDays - completedDays).coerceAtLeast(0)}")
                    }
                }
            }

            if (ch.isActive) {
                Button(
                    onClick = { vm.toggleDay(ch.id, todayIndex, !todayDone) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (todayDone) colors.first().copy(alpha = 0.75f)
                        else colors.first()
                    )
                ) {
                    Icon(
                        if (todayDone) Icons.Default.CheckCircle else Icons.Default.Check,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (todayDone) "Сегодня отмечено ✓ (День ${todayIndex + 1})"
                        else "Отметить сегодня (День ${todayIndex + 1})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (completedDays >= totalDays) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("🏆", fontSize = 28.sp)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Вызов полностью пройден! Ты молодец.",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF7A5A00)
                        )
                    }
                }
            }

            Text(
                "Календарь дней",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                (0 until totalDays).toList().chunked(7).forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        week.forEach { dayIndex ->
                            val done = checkIns.firstOrNull { it.dayIndex == dayIndex }?.completed == true
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        when {
                                            done -> colors.first()
                                            dayIndex == todayIndex -> colors.first().copy(alpha = 0.22f)
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    )
                                    .clickable(enabled = ch.isActive) {
                                        vm.toggleDay(ch.id, dayIndex, !done)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (done) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Text(
                                        "${dayIndex + 1}",
                                        fontSize = 12.sp,
                                        fontWeight = if (dayIndex == todayIndex) FontWeight.Bold else FontWeight.Normal,
                                        color = if (dayIndex == todayIndex) colors.first()
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        repeat(7 - week.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = {
                    vm.deleteChallenge(ch.id)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Удалить вызов")
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(8.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}
