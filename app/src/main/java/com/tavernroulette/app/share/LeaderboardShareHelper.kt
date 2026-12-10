package com.tavernroulette.app.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.tavernroulette.app.domain.model.AppLanguage
import com.tavernroulette.app.domain.model.Player
import java.io.File
import java.io.FileOutputStream

object LeaderboardShareHelper {

    fun shareSessionResults(
        context: Context,
        players: List<Player>,
        roundCount: Int,
        lang: AppLanguage
    ) {
        val bitmap = renderLeaderboardBitmap(players, roundCount, lang)
        val dir = File(context.cacheDir, "shares").apply { mkdirs() }
        val file = File(dir, "tavern_roulette_results.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareText = if (lang == AppLanguage.HEBREW) {
            "רולטת הטברנה — סיכום המסיבה ($roundCount סיבובים)!"
        } else {
            "Tavern Roulette — Party Summary ($roundCount rounds)!"
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, shareText)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(
                intent,
                if (lang == AppLanguage.HEBREW) "שתף תוצאות" else "Share Results"
            )
        )
    }

    private fun renderLeaderboardBitmap(
        players: List<Player>,
        roundCount: Int,
        lang: AppLanguage
    ): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                intArrayOf(0xFF1A110B.toInt(), 0xFF2D1B10.toInt(), 0xFF120B07.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 8f
            color = 0xFFFFB300.toInt()
        }
        canvas.drawRoundRect(RectF(28f, 28f, width - 28f, height - 28f), 36f, 36f, borderPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFB300.toInt()
            textSize = 68f
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFCBBBA8.toInt()
            textSize = 36f
            textAlign = Paint.Align.CENTER
        }

        val title = if (lang == AppLanguage.HEBREW) "רולטת הטברנה" else "TAVERN ROULETTE"
        val subtitle = if (lang == AppLanguage.HEBREW) {
            "סיכום מסיבה • $roundCount סיבובים"
        } else {
            "PARTY SUMMARY • $roundCount ROUNDS"
        }
        canvas.drawText(title, width / 2f, 130f, titlePaint)
        canvas.drawText(subtitle, width / 2f, 190f, subtitlePaint)

        val sorted = players.sortedByDescending { it.shotsTaken }
        val unlucky = sorted.firstOrNull()

        if (unlucky != null) {
            val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0x33E53935
            }
            canvas.drawRoundRect(RectF(80f, 240f, width - 80f, 390f), 24f, 24f, badgePaint)
            val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFF5252.toInt()
                textSize = 36f
                typeface = Typeface.DEFAULT_BOLD
                textAlign = Paint.Align.CENTER
            }
            val label = if (lang == AppLanguage.HEBREW) {
                "הכי חסר מזל: ${unlucky.name} (${unlucky.shotsTaken} שוטים)"
            } else {
                "MOST UNLUCKY: ${unlucky.name} (${unlucky.shotsTaken} SHOTS)"
            }
            canvas.drawText(label, width / 2f, 328f, badgeTextPaint)
        }

        val rowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF231712.toInt()
        }
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 38f
            typeface = Typeface.DEFAULT_BOLD
        }
        val statsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFD54F.toInt()
            textSize = 34f
            textAlign = Paint.Align.RIGHT
        }

        sorted.take(8).forEachIndexed { idx, player ->
            val top = 440f + idx * 102f
            canvas.drawRoundRect(RectF(80f, top, width - 80f, top + 84f), 18f, 18f, rowPaint)
            canvas.drawText("${idx + 1}. ${player.name}", 115f, top + 54f, namePaint)
            val stats = if (lang == AppLanguage.HEBREW) {
                "${player.shotsTaken} שוטים • ${player.narrowEscapes} ניצולות"
            } else {
                "${player.shotsTaken} shots • ${player.narrowEscapes} escapes"
            }
            canvas.drawText(stats, width - 115f, top + 54f, statsPaint)
        }

        return bitmap
    }
}
