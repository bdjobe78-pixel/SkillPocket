package com.skillpocket.app.core.export

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.text.StaticLayout
import android.text.TextPaint
import com.skillpocket.app.core.model.CvTemplate
import com.skillpocket.app.data.local.*
import com.skillpocket.app.ui.screens.tr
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
                CvTemplate.MODERN -> "#5B9AB0"
                CvTemplate.EXECUTIVE -> "#A8853B"
                CvTemplate.MINIMAL -> "#555555"
            }
        )
        val pale = Color.rgb(
            (Color.red(accent) + 255 * 3) / 4,
            (Color.green(accent) + 255 * 3) / 4,
            (Color.blue(accent) + 255 * 3) / 4
        )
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

        fun fill(color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }

        fun paint(size: Float, color: Int, bold: Boolean = false) =
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = size
                this.color = color
                typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
            }

        // Draws wrapped text line by line so it can continue on the next page
        fun text(value: String, style: TextPaint, x: Float = M, width: Float = CONTENT, gap: Float = 3f) {
            if (value.isBlank()) return
            val layout = StaticLayout.Builder
                .obtain(value, 0, value.length, style, width.toInt())
                .build()
            for (i in 0 until layout.lineCount) {
                val top = layout.getLineTop(i).toFloat()
                val height = layout.getLineBottom(i) - top
                room(height)
                val canvas = page.canvas
                canvas.save()
                canvas.translate(x, y - top)
                canvas.clipRect(0f, top, width, top + height)
                layout.draw(canvas)
                canvas.restore()
                y += height
            }
            y += gap
        }

        // Header: tinted corner block, photo, name and contact rows
        page.canvas.drawRect(0f, 0f, 135f, 165f, fill(pale))
        val photo = BitmapFactory.decodeFile(File(context.filesDir, "profile_photo.jpg").path)
        val left = if (photo != null) 195f else M
        if (photo != null) {
            page.canvas.drawBitmap(photo, null, RectF(34f, 28f, 164f, 195f), Paint(Paint.FILTER_BITMAP_FLAG))
        }
        y = 32f
        text(p.fullName.ifBlank { "Your Name" }, paint(27f, dark, true), left, W - M - left)
        text(p.headline, paint(14f, accent), left, W - M - left, 12f)
        listOf(
            "Address" to p.location,
            "Phone" to p.phone,
            "Email" to p.email,
            "Website" to p.website
        ).filter { it.second.isNotBlank() }.forEach { (label, value) ->
            page.canvas.drawCircle(left + 4f, y + 7f, 3.5f, fill(accent))
            val top = y
            text(label, paint(10f, dark, true), left + 14f, 60f, 0f)
            y = top
            text(value, paint(10f, grey), left + 80f, W - M - left - 80f, 5f)
        }
        y = maxOf(y, if (photo != null) 208f else y)

        fun section(title: String) {
            y += 12f
            room(70f)
            text(title, paint(14f, dark, true), gap = 3f)
            page.canvas.drawRect(M, y, M + 60f, y + 3f, fill(accent))
            y += 14f
        }

        // One row of the timeline: date on the left, dot and line, details on the right
        fun entry(date: String, title: String, subtitle: String, details: String, last: Boolean) {
            room(52f)
            val startPage = number
            val start = y
            text(date, paint(10f, grey), M, 105f, 0f)
            val dateEnd = y
            y = start
            text(title, paint(11.5f, dark, true), 200f, W - M - 200f)
            text(subtitle, paint(10.5f, dark), 200f, W - M - 200f)
            details.lines().filter { it.isNotBlank() }.forEach {
                text("•  " + it.trim(), paint(10f, grey), 206f, W - M - 206f, 1f)
            }
            y = maxOf(y, dateEnd) + 10f
            if (number == startPage) {
                if (!last) {
                    page.canvas.drawRect(174f, start + 8f, 176f, y + 7f, fill(accent))
                }
                page.canvas.drawCircle(175f, start + 8f, 6f, fill(accent))
                page.canvas.drawCircle(175f, start + 8f, 4f, fill(pale))
            }
        }

        if (p.summary.isNotBlank()) {
            section(tr("Profile"))
            text(p.summary, paint(10.5f, dark))
        }

        if (experiences.isNotEmpty()) {
            section(tr("Work Experience"))
            experiences.forEachIndexed { i, it ->
                entry(it.period, it.company.ifBlank { it.role },
                    if (it.company.isBlank()) "" else it.role,
                    it.description, i == experiences.lastIndex)
            }
        }

        if (education.isNotEmpty()) {
            section(tr("Education"))
            education.forEachIndexed { i, it ->
                entry(it.period, it.institution.ifBlank { it.degree },
                    if (it.institution.isBlank()) "" else it.degree,
                    if (it.grade.isBlank()) "" else "Result: ${it.grade}",
                    i == education.lastIndex)
            }
        }

        if (skills.isNotEmpty()) {
            section(tr("Skills"))
            skills.groupBy { it.category.trim() }.forEach { (category, list) ->
                list.forEachIndexed { i, skill ->
                    room(24f)
                    val top = y
                    if (i == 0) text(category, paint(10.5f, grey), M, 140f, 0f)
                    val categoryEnd = y
                    y = top
                    text(skill.name, paint(10.5f, dark), 200f, 165f, 7f)
                    val bar = RectF(385f, top + 3f, W - M, top + 12f)
                    page.canvas.drawRoundRect(bar, 5f, 5f, fill(pale))
                    bar.right = bar.left + bar.width() * skill.levelPercent.coerceIn(0, 100) / 100f
                    page.canvas.drawRoundRect(bar, 5f, 5f, fill(accent))
                    y = maxOf(y, categoryEnd)
                }
                y += 4f
            }
        }

        if (certificates.isNotEmpty()) {
            section(tr("Certificates"))
            certificates.forEachIndexed { i, it ->
                entry(it.year, it.title, it.issuer, "", i == certificates.lastIndex)
            }
        }

        // Date and signature line
        y += 20f
        room(55f)
        val date = java.text.SimpleDateFormat("d MMMM yyyy", java.util.Locale.ENGLISH)
            .format(java.util.Date())
        text("Date: $date", paint(10f, dark), gap = 28f)
        page.canvas.drawRect(M, y, M + 150f, y + 1f, fill(grey))
        y += 4f
        text(tr("Signature"), paint(9.5f, grey))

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
