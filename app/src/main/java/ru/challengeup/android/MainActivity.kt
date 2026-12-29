@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, ExperimentalAnimationApi::class)

package ru.challengeup.android

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Build
import android.net.Uri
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
import androidx.compose.foundation.border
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

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }
    val pages = listOf(
        Triple("🚀", "Добро пожаловать в Againly", "Твой личный трекер коротких челленджей и полезных привычек. Выбирай готовую программу или создавай свою."),
        Triple("✅", "Честная отметка каждый день", "Отмечай сегодняшний день после выполнения действия. Можно догнать вчера, а пропуск закрывается заморозкой — будущие дни недоступны."),
        Triple("🏆", "Серии, XP и награды", "Следи за огнём серии, собирай достижения, повышай уровень и отмечай прогресс прямо с виджета на рабочем столе.")
    )

    Scaffold(
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onFinish) {
                    Text("Пропустить")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pages.indices.forEach { i ->
                        val dotSize by animateDpAsState(
                            targetValue = if (i == page) 10.dp else 8.dp,
                            animationSpec = spring(dampingRatio = 0.5f, stiffness = 500f),
                            label = "dotSize"
                        )
                        val dotColor by animateColorAsState(
                            targetValue = if (i == page) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant,
                            label = "dotColor"
                        )
                        Box(
                            modifier = Modifier
                                .size(dotSize)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }
                Button(onClick = {
                    if (page < pages.lastIndex) page++ else onFinish()
                }) {
                    Text(if (page < pages.lastIndex) "Далее" else "Начать 🚀")
                }
            }
        }
    ) { padding ->
        AnimatedContent(
            targetState = page,
            transitionSpec = {
                (slideInHorizontally(tween(280)) { it } + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(tween(240)) { -it } + fadeOut(tween(180)))
            },
            label = "onboardingPage",
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) { p ->
            val current = pages[p]
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(current.first, fontSize = 96.sp)
                Spacer(Modifier.height(24.dp))
                Text(
                    current.second,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    current.third,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun ReminderConfigSection(
    enabled: Boolean,
    hour: Int,
    minute: Int,
    frequency: String,
    onToggle: (Boolean) -> Unit,
    onTimeChange: (Int, Int) -> Unit,
    onFrequencyChange: (String) -> Unit
) {
    val context = LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Notifications, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("Напоминать о вызове", fontWeight = FontWeight.Bold)
                    Text(
                        "Отдельное уведомление для этого вызова",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Switch(checked = enabled, onCheckedChange = onToggle)
        }

        AnimatedVisibility(
            visible = enabled,
            enter = expandVertically(tween(260)) + fadeIn(tween(220)),
            exit = shrinkVertically(tween(220)) + fadeOut(tween(160))
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = {
                        TimePickerDialog(
                            context,
                            { _, h, m -> onTimeChange(h, m) },
                            hour,
                            minute,
                            true
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Время напоминания: ${String.format(Locale.US, "%02d:%02d", hour, minute)}",
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Text(
                    "Периодичность",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReminderFrequency.options.forEach { (code, label) ->
                        FilterChip(
                            selected = frequency == code,
                            onClick = { onFrequencyChange(code) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    vm: ChallengeViewModel,
    onBack: () -> Unit,
    onResetOnboarding: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { visible = true }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = vm.exportData()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                    Toast.makeText(context, "Резервная копия Againly сохранена", Toast.LENGTH_LONG).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "Ошибка экспорта: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pendingImportUri = uri
        }
    }

    if (pendingImportUri != null) {
        AlertDialog(
            onDismissRequest = { pendingImportUri = null },
            title = { Text("Восстановить из копии?") },
            text = { Text("Все текущие вызовы и отметки будут заменены данными из файла. Это действие нельзя отменить.") },
            confirmButton = {
                TextButton(onClick = {
                    val uri = pendingImportUri
                    pendingImportUri = null
                    if (uri != null) {
                        scope.launch {
                            try {
                                val text = context.contentResolver.openInputStream(uri)
                                    ?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
                                val result = vm.importData(text)
                                result.onSuccess { count ->
                                    Toast.makeText(context, "Импортировано вызовов: $count", Toast.LENGTH_LONG).show()
                                }.onFailure { err ->
                                    Toast.makeText(context, "Ошибка импорта: ${err.message}", Toast.LENGTH_LONG).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Ошибка чтения файла: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }) {
                    Text("Заменить всё", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingImportUri = null }) {
                    Text("Отмена")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Настройки Againly") },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(350, delayMillis = 0)) +
                    slideInVertically(tween(350, delayMillis = 0)) { it / 6 }
            ) {
                Card(shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Notifications, contentDescription = null)
                            Spacer(Modifier.width(10.dp))
                            Text("Напоминания по вызовам", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            "Каждый вызов настраивается отдельно: откройте вызов, включите тумблер «Напоминать о вызове», выберите время и периодичность.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = {
                                ReminderScheduler.triggerTestNow(context)
                                Toast.makeText(context, "Тестовое уведомление отправлено", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Отправить тестовое уведомление")
                        }

                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Последний шанс", fontWeight = FontWeight.Bold)
                                Text(
                                    "Напоминание в 21:00, если нет отметки за сегодня",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = ReminderScheduler.isLastChanceEnabled(context),
                                onCheckedChange = { enabled ->
                                    ReminderScheduler.setLastChanceEnabled(context, enabled)
                                    Toast.makeText(
                                        context,
                                        if (enabled) "Напоминание включено" else "Напоминание выключено",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(350, delayMillis = 100)) +
                    slideInVertically(tween(350, delayMillis = 100)) { it / 6 }
            ) {
                Card(shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FileDownload, contentDescription = null)
                            Spacer(Modifier.width(10.dp))
                            Text("Резервная копия", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            "Сохраните все вызовы и отметки Againly в JSON-файл или восстановите из копии.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { exportLauncher.launch("againly_backup.json") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Экспорт")
                            }
                            OutlinedButton(
                                onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Импорт")
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(350, delayMillis = 200)) +
                    slideInVertically(tween(350, delayMillis = 200)) { it / 6 }
            ) {
                Card(shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.School, contentDescription = null)
                            Spacer(Modifier.width(10.dp))
                            Text("Обучение и прочее", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        }
                        OutlinedButton(
                            onClick = onResetOnboarding,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Показать онбординг Againly снова")
                        }
                        Text(
                            "Againly • версия 4.6",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    vm: ChallengeViewModel,
    onOpen: (Int) -> Unit,
    onCreate: () -> Unit,
    onSettings: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    var lastBackPress by remember { mutableLongStateOf(0L) }
    val context = LocalContext.current

    var predictiveTabScale by remember { mutableFloatStateOf(1f) }
    var predictiveTabOffsetX by remember { mutableFloatStateOf(0f) }

    val activeStats by vm.activeStats.collectAsStateWithLifecycle()
    val archivedStats by vm.archivedStats.collectAsStateWithLifecycle()
    val totalCompleted by vm.totalCompleted.collectAsStateWithLifecycle()
    val level by vm.userLevel.collectAsStateWithLifecycle()
    val achievements by vm.achievements.collectAsStateWithLifecycle()

    PredictiveBackHandler(enabled = tab != 0) { progressFlow ->
        try {
            progressFlow.collect { backEvent ->
                predictiveTabScale = 1f - backEvent.progress * 0.08f
                predictiveTabOffsetX = backEvent.progress * 80f
            }
            predictiveTabScale = 1f
            predictiveTabOffsetX = 0f
            tab = 0
        } catch (e: CancellationException) {
            predictiveTabScale = 1f
            predictiveTabOffsetX = 0f
        }
    }

    BackHandler {
        if (tab != 0) {
            tab = 0
        } else {
            val now = System.currentTimeMillis()
            if (now - lastBackPress < 2000L) {
                (context as? ComponentActivity)?.finish()
            } else {
                lastBackPress = now
                Toast.makeText(
                    context,
                    "Нажмите «Назад» ещё раз, чтобы выйти",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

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
                NavigationBarItem(
                    selected = tab == 2,
                    onClick = { tab = 2 },
                    icon = { Icon(Icons.Default.EmojiEvents, contentDescription = null) },
                    label = { Text("Награды") }
                )
            }
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = tab != 2,
                enter = scaleIn(tween(220)) + fadeIn(tween(220)),
                exit = scaleOut(tween(180)) + fadeOut(tween(160))
            ) {
                ExtendedFloatingActionButton(
                    onClick = onCreate,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Свой вызов") }
                )
            }
        }
    ) { padding ->
        AnimatedContent(
            targetState = tab,
            transitionSpec = {
                val forward = targetState > initialState
                (fadeIn(tween(240)) + slideInHorizontally(tween(240)) { if (forward) it / 5 else -it / 5 }) togetherWith
                    (fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { if (forward) -it / 5 else it / 5 })
            },
            label = "tabs",
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = predictiveTabScale
                    scaleY = predictiveTabScale
                    translationX = predictiveTabOffsetX
                }
        ) { t ->
            when (t) {
                0 -> MyChallengesTab(
                    activeStats = activeStats,
                    archivedStats = archivedStats,
                    totalCompleted = totalCompleted,
                    level = level,
                    onOpen = onOpen,
                    onSettings = onSettings,
                    padding = padding
                )
                1 -> CatalogTab(activeStats = activeStats, vm = vm, padding = padding)
                else -> AchievementsTab(
                    level = level,
                    achievements = achievements,
                    onSettings = onSettings,
                    padding = padding
                )
            }
        }
    }
}

@Composable
fun MyChallengesTab(
    activeStats: List<ChallengeWithStats>,
    archivedStats: List<ChallengeWithStats>,
    totalCompleted: Int,
    level: UserLevel,
    onOpen: (Int) -> Unit,
    onSettings: () -> Unit,
    padding: PaddingValues
) {
    var filter by remember { mutableStateOf("Активные") }
    val filters = listOf("Активные", "Завершённые", "Архив")

    val running = activeStats.filter { !it.isFinished }
    val finished = activeStats.filter { it.isFinished }

    val shown = when (filter) {
        "Активные" -> running
        "Завершённые" -> finished
        else -> archivedStats
    }

    val dateStr = remember {
        SimpleDateFormat("d MMMM, EEEE", Locale("ru")).format(Date())
    }
    val quote = remember {
        Motivation.quotes[((System.currentTimeMillis() / 86400000L) % Motivation.quotes.size).toInt()]
    }
    val animatedLevelProgress by animateFloatAsState(
        targetValue = level.progress,
        animationSpec = tween(700),
        label = "levelProgress"
    )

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Againly",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        dateStr.replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onSettings) {
                    Icon(Icons.Default.Settings, contentDescription = "Настройки")
                }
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Уровень ${level.level}",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            "${level.xp} XP",
                            color = Color(0xFFFFD166),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { animatedLevelProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = Color(0xFFFFD166),
                        trackColor = Color.White.copy(alpha = 0.25f)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${level.xpInLevel} / ${level.xpNeeded} XP до следующего уровня",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 11.sp
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatBadge(running.size, "активных")
                        StatBadge(totalCompleted, "отметок")
                        StatBadge(running.maxOfOrNull { it.currentStreak } ?: 0, "макс. серия")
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

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { f ->
                    val count = when (f) {
                        "Активные" -> running.size
                        "Завершённые" -> finished.size
                        else -> archivedStats.size
                    }
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = { Text("$f ($count)") }
                    )
                }
            }
        }

        if (shown.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            when (filter) {
                                "Активные" -> "🚀"
                                "Завершённые" -> "🏆"
                                else -> "🗂"
                            },
                            fontSize = 42.sp
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            when (filter) {
                                "Активные" -> "Нет активных вызовов"
                                "Завершённые" -> "Пока нет завершённых вызовов"
                                else -> "Архив пуст"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            when (filter) {
                                "Активные" -> "Открой «Каталог» и выбери челлендж или создай свой."
                                "Завершённые" -> "Когда ты отметишь все дни вызова, он появится здесь."
                                else -> "Сюда попадают вызовы, которые ты отправил в архив."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(shown, key = { it.challenge.id }) { stat ->
                ActiveChallengeCard(
                    stat = stat,
                    onOpen = onOpen,
                    modifier = Modifier.animateItem()
                )
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun StatBadge(value: Int, label: String) {
    val animated by animateIntAsState(
        targetValue = value,
        animationSpec = tween(500),
        label = "statValue"
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$animated", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        Text(label, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
    }
}

@Composable
fun ActiveChallengeCard(
    stat: ChallengeWithStats,
    onOpen: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val ch = stat.challenge
    val progress = if (ch.durationDays > 0)
        stat.completedDays.toFloat() / ch.durationDays else 0f
    val animated by animateFloatAsState(targetValue = progress, label = "progress")
    val defaultColors = categoryColors(ch.category)
    val primaryColor = getColorFromHex(ch.iconColorHex, defaultColors)

    Card(
        onClick = { onOpen(ch.id) },
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(primaryColor, defaultColors.last()))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(ch.emoji, fontSize = 24.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        ch.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${ch.category} • ${stat.completedDays} из ${ch.durationDays} дн.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = primaryColor
                )
            }

            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { animated },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = primaryColor,
                trackColor = primaryColor.copy(alpha = 0.18f)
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
                    Text(
                        "Серия: ${stat.currentStreak}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (stat.bestStreak > 0) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "рекорд ${stat.bestStreak}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (stat.isFinished || !ch.isActive) {
                    Text(
                        if (stat.isFinished) "🏆 Пройден" else "В архиве",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = primaryColor
                    )
                } else {
                    Text(
                        when {
                            stat.todayDone -> "Сегодня ✓"
                            stat.todaySkipped -> "Пауза ❄️"
                            stat.yesterdayMissed -> "Вчера не отмечено"
                            else -> "День ${stat.todayIndex + 1}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            stat.todayDone -> primaryColor
                            stat.todaySkipped -> SkippedColor
                            stat.yesterdayMissed -> YesterdayColor
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CatalogTab(
    activeStats: List<ChallengeWithStats>,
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
        items(filtered, key = { it.title }) { preset ->
            val alreadyActive = activeStats.any { it.challenge.title == preset.title && it.challenge.isActive }
            PresetCard(
                preset = preset,
                alreadyActive = alreadyActive,
                onStart = { if (!alreadyActive) vm.startFromPreset(preset) },
                modifier = Modifier.animateItem()
            )
        }
    }
}

@Composable
fun AchievementsTab(
    level: UserLevel,
    achievements: List<Achievement>,
    onSettings: () -> Unit,
    padding: PaddingValues
) {
    val unlockedCount = achievements.count { it.unlocked }
    val animatedLevelProgress by animateFloatAsState(
        targetValue = level.progress,
        animationSpec = tween(700),
        label = "achLevelProgress"
    )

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Награды",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Открыто $unlockedCount из ${achievements.size} достижений",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onSettings) {
                    Icon(Icons.Default.Settings, contentDescription = "Настройки")
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🏅", fontSize = 32.sp)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    "Уровень ${level.level}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    "${level.xp} XP всего",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            "+${XP_PER_DAY} XP/день",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { animatedLevelProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "${level.xpInLevel} из ${level.xpNeeded} XP до уровня ${level.level + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(achievements, key = { it.id }) { ach ->
            AchievementCard(
                ach = ach,
                modifier = Modifier.animateItem()
            )
        }
    }
}

@Composable
fun AchievementCard(
    ach: Achievement,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = ach.progressFraction,
        animationSpec = tween(600),
        label = "achievementProgress"
    )
    val bgColor by animateColorAsState(
        targetValue = if (ach.unlocked)
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        label = "achievementBg"
    )

    Card(
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (ach.unlocked) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(ach.emoji, fontSize = 24.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        ach.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (ach.unlocked) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        if (ach.unlocked) "Получено ✓" else ach.progressText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (ach.unlocked) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    ach.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!ach.unlocked) {
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                }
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
    onStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = categoryColors(preset.category)
    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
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
    val colors = listOf(primaryColor, defaultColors.last())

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

    Box(modifier = Modifier.fillMaxSize()) {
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

        if (showFinishDialog) {
            CelebrationConfetti()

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
}
