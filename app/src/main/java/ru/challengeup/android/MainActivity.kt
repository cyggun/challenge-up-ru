@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, ExperimentalAnimationApi::class)

package ru.challengeup.android

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Хелпер для получения цвета из HEX строки
fun getColorFromHex(hex: String, defaultColors: List<Color>): Color {
    if (hex.isBlank()) return defaultColors.first()
    return try {
        Color(AndroidColor.parseColor(hex))
    } catch (e: Exception) {
        defaultColors.first()
    }
}

class MainActivity : ComponentActivity() {
    private val pendingChallengeId = mutableStateOf<Int?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        TimeGuard.refresh(applicationContext)
        pendingChallengeId.value = intent?.getIntExtra("open_challenge_id", -1)?.takeIf { it > 0 }

        setContent {
            AgainlyTheme {
                AgainlyApp(pendingChallengeId = pendingChallengeId)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getIntExtra("open_challenge_id", -1).takeIf { it > 0 }?.let {
            pendingChallengeId.value = it
        }
    }

    override fun onResume() {
        super.onResume()
        TimeGuard.refresh(applicationContext)
        ProgressWidgetProvider.updateAll(applicationContext)
    }
}

@Composable
fun AgainlyTheme(content: @Composable () -> Unit) {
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
    data object Settings : Screen()
    data class Edit(val challengeId: Int) : Screen()
    data class Detail(val challengeId: Int) : Screen()
}

fun categoryColors(category: String): List<Color> = when (category) {
    "Здоровье" -> listOf(Color(0xFF00B894), Color(0xFF00CEC9))
    "Фокус" -> listOf(Color(0xFF6C5CE7), Color(0xFF8E7CFF))
    "Дисциплина" -> listOf(Color(0xFFFF7675), Color(0xFFFF9F43))
    "Мышление" -> listOf(Color(0xFF0984E3), Color(0xFF74B9FF))
    else -> listOf(Color(0xFF5B4BFF), Color(0xFF9B8CFF))
}

private val SkippedColor = Color(0xFF4FC3F7)
private val YesterdayColor = Color(0xFFFFB74D)

@Composable
fun AgainlyApp(
    vm: ChallengeViewModel = viewModel(),
    pendingChallengeId: MutableState<Int?>? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var onboardingDone by remember { mutableStateOf(ReminderScheduler.isOnboardingDone(context)) }
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }

    var predictiveScale by remember { mutableFloatStateOf(1f) }
    var predictiveOffsetX by remember { mutableFloatStateOf(0f) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                vm.refreshTime(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(pendingChallengeId?.value, onboardingDone) {
        val id = pendingChallengeId?.value
        if (id != null && onboardingDone) {
            screen = Screen.Detail(id)
            pendingChallengeId.value = null
        }
    }

    if (!onboardingDone) {
        OnboardingScreen(
            onFinish = {
                ReminderScheduler.setOnboardingDone(context)
                onboardingDone = true
            }
        )
        return
    }

    PredictiveBackHandler(enabled = screen != Screen.Home) { progressFlow ->
        try {
            progressFlow.collect { backEvent ->
                predictiveScale = 1f - backEvent.progress * 0.12f
                predictiveOffsetX = backEvent.progress * 120f
            }
            predictiveScale = 1f
            predictiveOffsetX = 0f
            screen = when (val s = screen) {
                is Screen.Edit -> Screen.Detail(s.challengeId)
                else -> Screen.Home
            }
        } catch (e: CancellationException) {
            predictiveScale = 1f
            predictiveOffsetX = 0f
        }
    }

    BackHandler(enabled = screen != Screen.Home) {
        screen = when (val s = screen) {
            is Screen.Edit -> Screen.Detail(s.challengeId)
            else -> Screen.Home
        }
    }

    AnimatedContent(
        targetState = screen,
        transitionSpec = {
            val goingHome = targetState is Screen.Home
            if (goingHome) {
                (slideInHorizontally(tween(260)) { -it / 3 } + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(tween(220)) { it / 3 } + fadeOut(tween(180)))
            } else {
                (slideInHorizontally(tween(260)) { it / 3 } + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(tween(220)) { -it / 3 } + fadeOut(tween(180)))
            }
        },
        label = "screen",
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = predictiveScale
                scaleY = predictiveScale
                translationX = predictiveOffsetX
            }
    ) { s ->
        when (s) {
            is Screen.Home -> HomeScreen(
                vm = vm,
                onOpen = { id -> screen = Screen.Detail(id) },
                onCreate = { screen = Screen.Create },
                onSettings = { screen = Screen.Settings }
            )
            is Screen.Create -> CreateChallengeScreen(
                vm = vm,
                onBack = { screen = Screen.Home },
                onDone = { screen = Screen.Home },
                editId = null
            )
            is Screen.Edit -> CreateChallengeScreen(
                vm = vm,
                onBack = { screen = Screen.Detail(s.challengeId) },
                onDone = { screen = Screen.Detail(s.challengeId) },
                editId = s.challengeId
            )
            is Screen.Detail -> ChallengeDetailScreen(
                challengeId = s.challengeId,
                vm = vm,
                onBack = { screen = Screen.Home },
                onEdit = { screen = Screen.Edit(s.challengeId) },
                onShare = { ch, done, stories ->
                    if (stories) shareProgressStories(context, ch, done)
                    else shareProgress(context, ch, done)
                }
            )
            is Screen.Settings -> SettingsScreen(
                vm = vm,
                onBack = { screen = Screen.Home },
                onResetOnboarding = {
                    ReminderScheduler.resetOnboarding(context)
                    onboardingDone = false
                    screen = Screen.Home
                }
            )
        }
    }
}

// ... [OnboardingScreen, ReminderConfigSection, SettingsScreen, HomeScreen, MyChallengesTab, StatBadge, ActiveChallengeCard, CatalogTab, AchievementsTab, AchievementCard, LazyRowChips, PresetCard остаются без изменений для экономии места, но ниже полная версия CreateChallengeScreen и ChallengeDetailScreen с правками]

@Composable
fun CreateChallengeScreen(
    vm: ChallengeViewModel,
    onBack: () -> Unit,
    onDone: () -> Unit,
    editId: Int? = null
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var days by remember { mutableIntStateOf(21) }
    var category by remember { mutableStateOf("Привычка") }
    var emoji by remember { mutableStateOf("🎯") }
    var iconColorHex by remember { mutableStateOf("") }
    var reminderEnabled by remember { mutableStateOf(false) }
    var reminderHour by remember { mutableIntStateOf(20) }
    var reminderMinute by remember { mutableIntStateOf(0) }
    var reminderFrequency by remember { mutableStateOf(ReminderFrequency.DAILY) }
    var initialized by remember { mutableStateOf(editId == null) }

    val existingFlow = remember(editId) {
        if (editId != null) vm.observeChallenge(editId) else flowOf(null)
    }
    val existing by existingFlow.collectAsStateWithLifecycle(initialValue = null)

    LaunchedEffect(existing) {
        val ex = existing
        if (ex != null && !initialized) {
            title = ex.title
            description = ex.description
            days = ex.durationDays
            category = ex.category
            emoji = ex.emoji
            iconColorHex = ex.iconColorHex
            reminderEnabled = ex.reminderEnabled
            reminderHour = ex.reminderHour
            reminderMinute = ex.reminderMinute
            reminderFrequency = ex.reminderFrequency
            initialized = true
        }
    }

    val emojis = listOf("🎯", "🔥", "💪", "🧠", "📚", "💧", "🏃", "🧘", "🌙", "✍️", "🇬🇧", "💻", "🚿", "🌅", "🧹")
    val cats = listOf("Привычка", "Здоровье", "Фокус", "Дисциплина", "Мышление")
    val presetColors = listOf("", "#FF00B894", "#FF6C5CE7", "#FFFF7675", "#FF0984E3", "#FFFFD166", "#FF00CEC9", "#FFFF9F43")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (editId == null) "Новый вызов" else "Редактировать") },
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
            // ИСПРАВЛЕНИЕ: Используем LazyRow с contentPadding, чтобы первый элемент не обрезался
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(emojis) { e ->
                    val selected = emoji == e
                    val scale by animateFloatAsState(
                        targetValue = if (selected) 1.12f else 1f,
                        animationSpec = spring(dampingRatio = 0.5f, stiffness = 500f),
                        label = "emojiScale"
                    )
                    val bg by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant,
                        label = "emojiBg"
                    )
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                            .clip(CircleShape)
                            .background(bg)
                            .clickable { emoji = e },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(e, fontSize = 22.sp)
                    }
                }
            }

            OutlinedTextField(
                value = emoji,
                onValueChange = { if (it.length <= 4) emoji = it },
                label = { Text("Или вставь свой смайлик (например, 🚀)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            Text("Цвет фона иконки", fontWeight = FontWeight.Bold)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(presetColors) { colorHex ->
                    val isSelected = iconColorHex == colorHex
                    val defaultColors = categoryColors(category)
                    val displayColor = if (colorHex.isBlank()) defaultColors.first() else getColorFromHex(colorHex, defaultColors)
                    
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(displayColor)
                            .then(
                                if (isSelected) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                else Modifier
                            )
                            .clickable { iconColorHex = colorHex },
                        contentAlignment = Alignment.Center
                    ) {
                        if (colorHex.isBlank()) {
                            Text("Aa", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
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

            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Box(Modifier.padding(14.dp)) {
                    ReminderConfigSection(
                        enabled = reminderEnabled,
                        hour = reminderHour,
                        minute = reminderMinute,
                        frequency = reminderFrequency,
                        onToggle = { reminderEnabled = it },
                        onTimeChange = { h, m ->
                            reminderHour = h
                            reminderMinute = m
                        },
                        onFrequencyChange = { reminderFrequency = it }
                    )
                }
            }

            Button(
                onClick = {
                    if (editId == null) {
                        vm.createChallenge(
                            title = title,
                            description = description,
                            days = days,
                            category = category,
                            emoji = emoji,
                            iconColorHex = iconColorHex,
                            reminderEnabled = reminderEnabled,
                            reminderHour = reminderHour,
                            reminderMinute = reminderMinute,
                            reminderFrequency = reminderFrequency
                        )
                    } else {
                        vm.updateChallenge(
                            id = editId,
                            title = title,
                            description = description,
                            days = days,
                            category = category,
                            emoji = emoji,
                            iconColorHex = iconColorHex,
                            reminderEnabled = reminderEnabled,
                            reminderHour = reminderHour,
                            reminderMinute = reminderMinute,
                            reminderFrequency = reminderFrequency
                        )
                    }
                    onDone()
                },
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    if (editId == null) "Запустить вызов 🚀" else "Сохранить изменения",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun ChallengeDetailScreen(
    challengeId: Int,
    vm: ChallengeViewModel,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onShare: (Challenge, Int, Boolean) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current
    val challenge by vm.observeChallenge(challengeId)
        .collectAsStateWithLifecycle(initialValue = null)
    val checkIns by vm.observeCheckIns(challengeId)
        .collectAsStateWithLifecycle(initialValue = emptyList())

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showFinishDialog by remember { mutableStateOf(false) }
    var showShareChooser by remember { mutableStateOf(false) }
    var wasFinished by remember { mutableStateOf<Boolean?>(null) }

    val ch = challenge ?: return
    val stats = remember(ch, checkIns) { DateHelper.buildStats(ch, checkIns) }
    val progress = if (ch.durationDays > 0)
        stats.completedDays.toFloat() / ch.durationDays else 0f
    val animated by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(700),
        label = "ring"
    )
    val buttonScale by animateFloatAsState(
        targetValue = if (stats.todayDone) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.4f, stiffness = 600f),
        label = "btnScale"
    )
    
    val defaultColors = categoryColors(ch.category)
    val primaryColor = getColorFromHex(ch.iconColorHex, defaultColors)
    val colors = listOf(primaryColor, defaultColors.last()) // Градиент из выбранного или дефолтного цвета

    val buttonColor by animateColorAsState(
        targetValue = if (stats.todayDone) primaryColor.copy(alpha = 0.75f) else primaryColor,
        label = "btnColor"
    )

    LaunchedEffect(stats.isFinished) {
        if (wasFinished == false && stats.isFinished && ch.isActive) {
            showFinishDialog = true
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        wasFinished = stats.isFinished
    }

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
                    if (ch.isActive) {
                        IconButton(onClick = onEdit) {
                            Icon(Icons.Default.Edit, contentDescription = "Редактировать")
                        }
                    }
                    IconButton(onClick = { showShareChooser = true }) {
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
                                "${ch.category} • ${ch.durationDays} дней",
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
                                color = primaryColor.copy(alpha = 0.2f),
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = stroke
                            )
                            drawArc(
                                color = primaryColor,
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
                            Text("${stats.completedDays}/${ch.durationDays}", fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.width(20.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        InfoRow("🔥 Серия", "${stats.currentStreak} дн.")
                        InfoRow("🏅 Рекорд", "${stats.bestStreak} дн.")
                        InfoRow("✅ Выполнено", "${stats.completedDays}")
                        InfoRow("❄️ Заморозки", "${stats.freezesLeft} из $MAX_FREEZES_PER_CHALLENGE")
                    }
                }
            }

            if (ch.isActive) {
                Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Box(Modifier.padding(16.dp)) {
                        ReminderConfigSection(
                            enabled = ch.reminderEnabled,
                            hour = ch.reminderHour,
                            minute = ch.reminderMinute,
                            frequency = ch.reminderFrequency,
                            onToggle = { enabled ->
                                vm.updateReminder(
                                    ch.id,
                                    enabled,
                                    ch.reminderHour,
                                    ch.reminderMinute,
                                    ch.reminderFrequency
                                )
                            },
                            onTimeChange = { h, m ->
                                vm.updateReminder(
                                    ch.id,
                                    true,
                                    h,
                                    m,
                                    ch.reminderFrequency
                                )
                            },
                            onFrequencyChange = { freq ->
                                vm.updateReminder(
                                    ch.id,
                                    true,
                                    ch.reminderHour,
                                    ch.reminderMinute,
                                    freq
                                )
                            }
                        )
                    }
                }
            }

            if (ch.isActive) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            vm.toggleDay(ch.id, stats.todayIndex, !stats.todayDone, stats.todayIndex)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .graphicsLayer {
                                scaleX = buttonScale
                                scaleY = buttonScale
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = buttonColor)
                    ) {
                        Crossfade(targetState = stats.todayDone, label = "todayIcon") { done ->
                            Icon(
                                if (done) Icons.Default.CheckCircle else Icons.Default.Check,
                                contentDescription = null
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Crossfade(targetState = stats.todayDone, label = "todayText") { done ->
                            Text(
                                if (done) "Сегодня отмечено ✓ (нажмите, чтобы снять)"
                                else "Отметить сегодня (День ${stats.todayIndex + 1})",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = stats.yesterdayMissed,
                        enter = expandVertically(tween(260)) + fadeIn(tween(220)),
                        exit = shrinkVertically(tween(200)) + fadeOut(tween(160))
                    ) {
                        OutlinedButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                vm.toggleDay(ch.id, stats.yesterdayIndex, true, stats.todayIndex)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = YesterdayColor)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Догнать вчера (День ${stats.yesterdayIndex + 1}) — поздняя отметка",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    val canSkipToday = stats.freezesLeft > 0 || stats.todaySkipped
                    OutlinedButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            vm.toggleSkip(ch.id, stats.todayIndex, !stats.todaySkipped, stats.todayIndex)
                        },
                        enabled = canSkipToday,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SkippedColor)
                    ) {
                        Icon(Icons.Default.AcUnit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (stats.todaySkipped) "Отменить заморозку сегодня"
                            else "Заморозить сегодня (осталось ${stats.freezesLeft})",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (stats.isFinished) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("🏆", fontSize = 28.sp)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Вызов полностью пройден! Ты молодец. +$XP_PER_FINISHED_CHALLENGE XP",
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

            Text(
                "Нажмите: сегодня или вчера — отметка. Долгое нажатие на пропущенный прошлый день — заморозка ❄️. Будущие дни закрыты.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                (0 until ch.durationDays).toList().chunked(7).forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        week.forEach { dayIndex ->
                            val dayCheck = checkIns.firstOrNull { it.dayIndex == dayIndex }
                            val dayDone = dayCheck?.completed == true
                            val daySkipped = dayCheck?.skipped == true && !dayDone

                            val isFuture = dayIndex > stats.todayIndex
                            val isToday = dayIndex == stats.todayIndex
                            val isYesterday = dayIndex == stats.yesterdayIndex

                            val targetBg = when {
                                dayDone -> primaryColor
                                daySkipped -> SkippedColor.copy(alpha = 0.85f)
                                isFuture -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                isToday -> primaryColor.copy(alpha = 0.22f)
                                isYesterday && !dayDone && !daySkipped -> YesterdayColor.copy(alpha = 0.18f)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }

                            val targetBorder = when {
                                isToday && !dayDone && !daySkipped -> primaryColor
                                isYesterday && !dayDone && !daySkipped -> YesterdayColor
                                else -> Color.Transparent
                            }

                            val animatedBg by animateColorAsState(
                                targetValue = targetBg,
                                animationSpec = tween(280),
                                label = "dayBg"
                            )
                            val animatedBorder by animateColorAsState(
                                targetValue = targetBorder,
                                animationSpec = tween(280),
                                label = "dayBorder"
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (animatedBorder != Color.Transparent) animatedBorder
                                        else animatedBg
                                    )
                                    .padding(if (animatedBorder != Color.Transparent) 2.dp else 0.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(animatedBg)
                                    .combinedClickable(
                                        enabled = ch.isActive,
                                        onClick = {
                                            when {
                                                isFuture -> {
                                                    Toast.makeText(context, "Будущие дни отметить нельзя", Toast.LENGTH_SHORT).show()
                                                }
                                                dayDone -> {
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    vm.toggleDay(ch.id, dayIndex, false, stats.todayIndex)
                                                }
                                                daySkipped -> {
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    vm.toggleSkip(ch.id, dayIndex, false, stats.todayIndex)
                                                }
                                                isToday || isYesterday -> {
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    vm.toggleDay(ch.id, dayIndex, true, stats.todayIndex)
                                                }
                                                else -> {
                                                    Toast.makeText(context, "Прошлый день: удерживайте для заморозки ❄️", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        },
                                        onLongClick = {
                                            when {
                                                isFuture -> {
                                                    Toast.makeText(context, "Будущие дни закрыты", Toast.LENGTH_SHORT).show()
                                                }
                                                dayDone -> {
                                                    Toast.makeText(context, "День уже выполнен", Toast.LENGTH_SHORT).show()
                                                }
                                                daySkipped -> {
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    vm.toggleSkip(ch.id, dayIndex, false, stats.todayIndex)
                                                }
                                                else -> {
                                                    if (stats.freezesLeft > 0) {
                                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        vm.toggleSkip(ch.id, dayIndex, true, stats.todayIndex)
                                                    } else {
                                                        Toast.makeText(context, "Заморозки закончились", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            }
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    dayDone -> Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    daySkipped -> Icon(
                                        Icons.Default.AcUnit,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    isFuture -> Icon(
                                        Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                        modifier = Modifier.size(12.dp)
                                    )
                                    else -> Text(
                                        "${dayIndex + 1}",
                                        fontSize = 12.sp,
                                        fontWeight = if (isToday || isYesterday) FontWeight.Bold else FontWeight.Normal,
                                        color = when {
                                            isToday -> primaryColor
                                            isYesterday && !dayDone && !daySkipped -> YesterdayColor
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        }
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
                onClick = { showDeleteConfirm = true },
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

    if (showShareChooser) {
        AlertDialog(
            onDismissRequest = { showShareChooser = false },
            title = { Text("Формат карточки") },
            text = { Text("Выберите, какую карточку прогресса сгенерировать для отправки:") },
            confirmButton = {
                TextButton(onClick = {
                    showShareChooser = false
                    onShare(ch, stats.completedDays, false)
                }) {
                    Text("Квадрат 1:1")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showShareChooser = false
                    onShare(ch, stats.completedDays, true)
                }) {
                    Text("Сторис 9:16")
                }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Удалить вызов?") },
            text = { Text("Весь прогресс по этому вызову будет удалён безвозвратно.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        vm.deleteChallenge(ch.id)
                        onBack()
                    }
                ) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Отмена")
                }
            }
        )
    }

    if (showFinishDialog) {
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            icon = { Text("🎉🏆🎉", fontSize = 34.sp) },
            title = { Text("Вызов пройден!", fontWeight = FontWeight.ExtraBold) },
            text = {
                Text(
                    "Ты дошёл до конца «${ch.title}»!\n" +
                        "Отметок: ${stats.completedDays} из ${ch.durationDays}\n" +
                        "Лучшая серия: ${stats.bestStreak} дн.\n" +
                        "Бонус: +$XP_PER_FINISHED_CHALLENGE XP"
                )
            },
            confirmButton = {
                TextButton(onClick = { showFinishDialog = false }) {
                    Text("Супер! 🚀")
                }
            }
        )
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
