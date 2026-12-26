package com.skillpocket.app.core.export

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.text.StaticLayout
import android.text.TextPaint
import com.skillpocket.app.core.model.CvTemplate
import com.skillpocket.app.data.local.*
import java.io.File

object ProCvExporter {

    private const val W = 595
    private const val H = 842
    private const val M = 40f
    private const val CONTENT = W - 2 * M

    fun export(
        context: Context,
        template: CvTemplate,
        profile: ProfileEntity?,
        skills: List<SkillEntity>,
        experiences: List<ExperienceEntity>,
        education: List<EducationEntity>,
        certificates: List<CertificateEntity>
    ): File {
        val p = profile ?: ProfileEntity()
        val accent = Color.parseColor(
            when (template) {
                CvTemplate.MODERN -> "#1F3A5F"
                CvTemplate.EXECUTIVE -> "#8A6D2F"
                CvTemplate.MINIMAL -> "#222222"
            }
        )
        val band = template == CvTemplate.MODERN
        val dark = Color.parseColor("#2B2B2B")
        val grey = Color.parseColor("#666666")

        val document = PdfDocument()
        var number = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(W, H, number).create())
        var y = M

        fun room(height: Float) {
            if (y + height > H - M) {
                document.finishPage(page)
                number++
                page = document.startPage(PdfDocument.PageInfo.Builder(W, H, number).create())
                y = M
            }
        }

        fun paint(size: Float, color: Int, bold: Boolean = false) =
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = size
                this.color = color
                typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
            }

        // Draws wrapped text line by line so it can continue on the next page
        fun text(value: String, style: TextPaint, width: Float = CONTENT, gap: Float = 3f) {
            if (value.isBlank()) return
            val layout = StaticLayout.Builder
                .obtain(value, 0, value.length, style, width.toInt())
                .setLineSpacing(1f, 1.05f)
                .build()
            for (i in 0 until layout.lineCount) {
                val top = layout.getLineTop(i).toFloat()
                val height = layout.getLineBottom(i) - top
                room(height)
                val canvas = page.canvas
                canvas.save()
                canvas.translate(M, y - top)
                canvas.clipRect(0f, top, width, top + height)
                layout.draw(canvas)
                canvas.restore()
                y += height
            }
            y += gap
        }

        fun section(title: String) {
            y += 10f
            room(60f)
            text(title, paint(12.5f, accent, true), gap = 3f)
            page.canvas.drawRect(M, y, W - M, y + 1.2f, Paint().apply { color = accent })
            y += 8f
        }

        // Header
        val headerText = if (band) Color.WHITE else dark
        if (band) {
            page.canvas.drawRect(0f, 0f, W.toFloat(), 170f, Paint().apply { color = accent })
        }
        val photo = BitmapFactory.decodeFile(File(context.filesDir, "profile_photo.jpg").path)
        val headerWidth = if (photo != null) CONTENT - 115f else CONTENT
        if (photo != null) {
            val box = RectF(W - M - 92f, 26f, W - M, 144f)
            page.canvas.drawBitmap(photo, null, box, Paint(Paint.FILTER_BITMAP_FLAG))
            page.canvas.drawRect(box, Paint().apply {
                style = Paint.Style.STROKE
                strokeWidth = 2f
                color = if (band) Color.WHITE else accent
            })
        }

        y = 30f
        text(p.fullName.ifBlank { "Your Name" }, paint(26f, headerText, true), headerWidth)
        text(p.headline, paint(13f, if (band) Color.WHITE else accent), headerWidth, 8f)
        val contact = paint(9.5f, headerText)
        text(listOf(p.phone, p.email).filter { it.isNotBlank() }.joinToString("  |  "), contact, headerWidth)
        text(listOf(p.location, p.website).filter { it.isNotBlank() }.joinToString("  |  "), contact, headerWidth)
        y = maxOf(y, if (band) 176f else 152f)
        if (!band) {
            page.canvas.drawRect(M, y, W - M, y + 2.5f, Paint().apply { color = accent })
            y += 6f
        }

        val title = paint(11.5f, dark, true)
        val sub = paint(10f, grey)
        val body = paint(10.5f, dark)

        if (p.summary.isNotBlank()) {
            section("PROFESSIONAL SUMMARY")
            text(p.summary, body)
        }

        if (experiences.isNotEmpty()) {
            section("WORK EXPERIENCE")
            experiences.forEach {
                room(45f)
                text(it.role, title)
                text(listOf(it.company, it.period).filter { s -> s.isNotBlank() }.joinToString("  |  "), sub)
                text(it.description, body)
                y += 6f
            }
        }

        if (education.isNotEmpty()) {
            section("EDUCATION")
            education.forEach {
                room(45f)
                text(it.degree, title)
                text(listOf(it.institution, it.period).filter { s -> s.isNotBlank() }.joinToString("  |  "), sub)
                if (it.grade.isNotBlank()) text("Result: ${it.grade}", body)
                y += 6f
            }
        }

        if (skills.isNotEmpty()) {
            section("SKILLS")
            skills.forEach {
                room(22f)
                val top = y
                text(it.name, body, 260f, 6f)
                val level = it.levelPercent.coerceIn(0, 100) / 100f
                val bar = RectF(M + 300f, top + 4f, W - M, top + 10f)
                page.canvas.drawRoundRect(bar, 3f, 3f, Paint().apply { color = Color.parseColor("#E4E4E4") })
                bar.right = bar.left + bar.width() * level
                page.canvas.drawRoundRect(bar, 3f, 3f, Paint().apply { color = accent })
            }
        }

        if (certificates.isNotEmpty()) {
            section("CERTIFICATES")
            certificates.forEach {
                text(listOf(it.title, it.issuer, it.year).filter { s -> s.isNotBlank() }.joinToString("  |  "), body)
            }
        }

        document.finishPage(page)

        val safeName = p.fullName.ifBlank { "CV" }.replace(Regex("[\\\\/:*?\"<>|\\s]+"), "_")
        val file = File(context.cacheDir, "${safeName}_CV_${System.currentTimeMillis()}.pdf")
        try {
            file.outputStream().use { document.writeTo(it) }
        } finally {
            document.close()
        }
        return file
    }
}
