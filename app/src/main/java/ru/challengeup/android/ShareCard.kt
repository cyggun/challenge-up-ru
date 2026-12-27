package ru.challengeup.android

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.core.content.FileProvider
import java.io.File

fun shareProgress(context: Context, challenge: Challenge, completed: Int) {
    val size = 1080
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    canvas.drawColor(Color.parseColor("#1B1B1F"))

    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 72f
        isFakeBoldText = true
    }
    canvas.drawText(challenge.title, 80f, 160f, paint)

    paint.textSize = 44f
    paint.isFakeBoldText = false
    canvas.drawText(challenge.description.take(60), 80f, 260f, paint)

    paint.textSize = 150f
    paint.isFakeBoldText = true
    canvas.drawText("$completed/${challenge.durationDays}", 80f, 620f, paint)

    paint.textSize = 44f
    paint.isFakeBoldText = false
    canvas.drawText("дней пройдено в Challenge Up", 80f, 700f, paint)

    val progress = if (challenge.durationDays > 0)
        completed.toFloat() / challenge.durationDays else 0f

    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#3A3A40")
    }
    canvas.drawRoundRect(80f, 820f, size - 80f, 860f, 20f, 20f, bgPaint)

    val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6750A4")
    }
    val barRight = 80f + (size - 160f) * progress.coerceIn(0f, 1f)
    canvas.drawRoundRect(80f, 820f, barRight, 860f, 20f, 20f, barPaint)

    val file = File(context.cacheDir, "challenge_share.png")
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
