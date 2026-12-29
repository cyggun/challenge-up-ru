package ru.challengeup.android

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import nl.dionsegijn.konfetti.core.models.Shape
import nl.dionsegijn.konfetti.core.models.Size
import java.util.concurrent.TimeUnit

@Composable
fun CelebrationConfetti() {
    val party = remember {
        Party(
            speed = 0f,
            maxSpeed = 30f,
            damping = 0.9f,
            spread = 360,
            colors = listOf(
                0xFFFFD166.toInt(),
                0xFFFF6B6B.toInt(),
                0xFF00B894.toInt(),
                0xFF6C5CE7.toInt(),
                0xFF0984E3.toInt()
            ),
            shapes = listOf(Shape.Square, Shape.Circle),
            size = listOf(Size(12), Size(8), Size(16)),
            position = Position.Relative(0.5, 0.3),
            emitter = Emitter(duration = 3, TimeUnit.SECONDS).perSecond(100)
        )
    }

    KonfettiView(
        modifier = Modifier.fillMaxSize(),
        parties = listOf(party)
    )
}
