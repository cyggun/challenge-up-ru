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

private fun buildSquareCard(challenge: Challenge, completed: Int): Bitmap {
    val size = 1080
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)

    val bgPaint = Paint().apply {
        shader = LinearGradient(
            0f, 0f, size.toFloat(), size.toFloat(),
            intArrayOf(Color.parseColor("#5B4BFF"), Color.parseColor("#7C4DFF"), Color.parseColor("#FF6B6B")),
            null,
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)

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

    val progress = if (challenge.durationDays > 0) completed.toFloat() / challenge.durationDays else 0f
    val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#3A3558") }
    canvas.drawRoundRect(RectF(120f, 720f, size - 120f, 780f), 30f, 30f, trackPaint)

    val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFD166") }
    val right = 120f + (size - 240f) * progress.coerceIn(0f, 1f)
    if (right > 130f) canvas.drawRoundRect(RectF(120f, 720f, right, 780f), 30f, 30f, barPaint)

    val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#9E97C4")
        textSize = 34f
    }
    canvas.drawText("AGAINLY • Трекер личных вызовов", 120f, 920f, footerPaint)
    return bmp
}

private fun buildStoriesCard(challenge: Challenge, completed: Int): Bitmap {
    val w = 1080
    val h = 1920
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)

    val bgPaint = Paint().apply {
        shader = LinearGradient(
            0f, 0f, 0f, h.toFloat(),
            intArrayOf(Color.parseColor("#5B4BFF"), Color.parseColor("#7C4DFF"), Color.parseColor("#FF6B6B")),
            null,
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

    val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(210, 20, 18, 32) }
    canvas.drawRoundRect(RectF(70f, 260f, w - 70f, h - 260f), 64f, 64f, cardPaint)

    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 84f
        isFakeBoldText = true
    }
    canvas.drawText("${challenge.emoji} ${challenge.title}", 140f, 460f, titlePaint)

    val descPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D0CCE8")
        textSize = 44f
    }
    canvas.drawText(challenge.description.take(40), 140f, 550f, descPaint)

    val bigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 220f
        isFakeBoldText = true
    }
    canvas.drawText("$completed/${challenge.durationDays}", 140f, 980f, bigPaint)

    val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#B8B2DC")
        textSize = 52f
    }
    canvas.drawText("дней пройдено", 140f, 1070f, subPaint)

    val progress = if (challenge.durationDays > 0) completed.toFloat() / challenge.durationDays else 0f
    val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#3A3558") }
    canvas.drawRoundRect(RectF(140f, 1220f, w - 140f, 1300f), 40f, 40f, trackPaint)

    val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFD166") }
    val right = 140f + (w - 280f) * progress.coerceIn(0f, 1f)
    if (right > 150f) canvas.drawRoundRect(RectF(140f, 1220f, right, 1300f), 40f, 40f, barPaint)

    val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CFC8F0")
        textSize = 48f
        isFakeBoldText = true
    }
    canvas.drawText("AGAINLY", 140f, 1560f, footerPaint)

    val footerSub = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#9E97C4")
        textSize = 38f
    }
    canvas.drawText("Трекер личных вызовов", 140f, 1620f, footerSub)
    return bmp
}

private fun shareBitmap(context: Context, bmp: Bitmap, fileName: String) {
    val file = File(context.cacheDir, fileName)
    file.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }

    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Поделиться прогрессом"))
}

fun shareProgress(context: Context, challenge: Challenge, completed: Int) {
    shareBitmap(context, buildSquareCard(challenge, completed), "againly_share_square.png")
}

fun shareProgressStories(context: Context, challenge: Challenge, completed: Int) {
    shareBitmap(context, buildStoriesCard(challenge, completed), "againly_share_stories.png")
}
