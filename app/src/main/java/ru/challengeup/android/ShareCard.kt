package ru.challengeup.android

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import androidx.core.content.FileProvider
import java.io.File

fun shareProgress(context: Context, challenge: Challenge, completed: Int) {
    val size = 1080
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)

    // Градиентный фон
    val bgPaint = Paint().apply {
        shader = LinearGradient(
            0f, 0f, size.toFloat(), size.toFloat(),
            intArrayOf(
                Color.parseColor("#5B4BFF"),
                Color.parseColor("#7C4DFF"),
                Color.parseColor("#FF6B6B")
            ),
            null,
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)

    // Тёмная полупрозрачная карточка
    val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(210, 20, 18, 32)
    }
    canvas.drawRoundRect(RectF(60f, 60f, size - 60f, size - 60f), 56f, 56f, cardPaint)

    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 78f
        isFakeBoldText = true
    }
    canvas.drawText("${challenge.emoji} ${challenge.title}", 120f, 200f, titlePaint)

    val descPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D0CCE8")
        textSize = 40f
    }
    canvas.drawText(challenge.description.take(44), 120f, 275f, descPaint)

    val bigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 170f
        isFakeBoldText = true
    }
    canvas.drawText("$completed/${challenge.durationDays}", 120f, 560f, bigPaint)

    val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#B8B2DC")
        textSize = 44f
    }
    canvas.drawText("дней пройдено", 120f, 630f, subPaint)

    val progress = if (challenge.durationDays > 0)
        completed.toFloat() / challenge.durationDays else 0f

    val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#3A3558")
    }
    canvas.drawRoundRect(RectF(120f, 720f, size - 120f, 780f), 30f, 30f, trackPaint)

    val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFD166")
    }
    val right = 120f + (size - 240f) * progress.coerceIn(0f, 1f)
    if (right > 130f) {
        canvas.drawRoundRect(RectF(120f, 720f, right, 780f), 30f, 30f, barPaint)
    }

    val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#9E97C4")
        textSize = 34f
    }
    canvas.drawText("ИМПУЛЬС • Трекер личных вызовов", 120f, 920f, footerPaint)

    val file = File(context.cacheDir, "impulse_share.png")
    file.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }

    val uri = FileProvider.getUriForFile(
        context, "${context.packageName}.fileprovider", file
    )
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Поделиться прогрессом"))
}
