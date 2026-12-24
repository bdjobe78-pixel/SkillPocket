
package com.skillpocket.app.core.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.skillpocket.app.core.model.CvTemplate
import com.skillpocket.app.data.local.ProfileEntity
import com.skillpocket.app.data.local.SkillEntity
import com.skillpocket.app.data.local.ExperienceEntity
import com.skillpocket.app.data.local.EducationEntity
import com.skillpocket.app.data.local.CertificateEntity
import com.skillpocket.app.data.local.LanguageEntity
import com.skillpocket.app.data.local.AchievementEntity
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.Locale

object CvPdfExporter {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val PAGE_MARGIN = 42f
    private const val FOOTER_HEIGHT = 30f
    private const val MAX_PAGES_GUARD = 100

    private val COLOR_PRIMARY = Color.rgb(28, 48, 75)
    private val COLOR_ACCENT = Color.rgb(40, 116, 166)
    private val COLOR_TEXT = Color.rgb(45, 52, 60)
    private val COLOR_MUTED = Color.rgb(105, 115, 125)
    private val COLOR_LINE = Color.rgb(220, 226, 232)
    private val COLOR_WHITE = Color.WHITE

    @Volatile
    var lastExportError: String? = null
        private set

    private data class CvSection(
        val title: String,
        val entries: List<String>
    )

    private data class PdfPaints(
        val title: TextPaint,
        val heading: TextPaint,
        val body: TextPaint,
        val muted: TextPaint,
        val accent: Paint,
        val divider: Paint,
        val white: TextPaint
    )

    @Throws(IOException::class)
    fun export(
        context: Context,
        template: CvTemplate,
        profile: ProfileEntity?,
        skills: List<SkillEntity>,
        experiences: List<ExperienceEntity>,
        education: List<EducationEntity>,
        certificates: List<CertificateEntity>,
        languages: List<LanguageEntity>,
        achievements: List<AchievementEntity>
    ): File {

        lastExportError = null

        val exportDirectory = File(context.cacheDir, "exports")

        if (!exportDirectory.exists() && !exportDirectory.mkdirs()) {
            throw IOException("Could not create PDF export directory.")
        }

        val safeName = profile?.fullName
            ?.trim()
            ?.replace(Regex("[^A-Za-z0-9_-]"), "_")
            ?.take(35)
            ?.ifBlank { "CV" }
            ?: "CV"

        val finalFile = File(
            exportDirectory,
            "${safeName}_${System.currentTimeMillis()}.pdf"
        )

        val tempFile = File(exportDirectory, "${finalFile.name}.tmp")

        val allText = buildCombinedText(
            profile,
            skills,
            experiences,
            education,
            certificates,
            languages,
            achievements
        )

        val typeface = if (containsBengali(allText)) {
            resolveBengaliTypeface(context)
                ?: throw IOException(
                    "Bengali font missing. Add fonts/NotoSansBengali-Regular.ttf " +
                        "inside app/src/main/assets/."
                )
        } else {
            Typeface.create("sans-serif", Typeface.NORMAL)
        }

        val paints = createPaints(typeface)

        val sections = buildSections(
            profile,
            skills,
            experiences,
            education,
            certificates,
            languages,
            achievements
        )

        val document = PdfDocument()

        try {
            renderDocumentPages(
                document = document,
                template = template,
                profile = profile,
                sections = sections,
                paints = paints
            )

            FileOutputStream(tempFile).use { output ->
                document.writeTo(output)
                output.flush()
                output.fd.sync()
            }

            verifyPdfFile(tempFile)

            if (!tempFile.renameTo(finalFile)) {
                tempFile.copyTo(finalFile, overwrite = true)
                verifyPdfFile(finalFile)

                if (!tempFile.delete()) {
                    tempFile.deleteOnExit()
                }
            }

            verifyPdfFile(finalFile)

            return finalFile

        } catch (error: Exception) {

            lastExportError = error.message ?: "PDF export failed."

            tempFile.delete()
            finalFile.delete()

            if (error is IOException) throw error

            throw IOException("Could not export CV PDF.", error)

        } finally {
            document.close()
        }
    }

    private fun renderDocumentPages(
        document: PdfDocument,
        template: CvTemplate,
        profile: ProfileEntity?,
        sections: List<CvSection>,
        paints: PdfPaints
    ) {

        val contentWidth = PAGE_WIDTH - (PAGE_MARGIN * 2)
        val bottomLimit = PAGE_HEIGHT - PAGE_MARGIN - FOOTER_HEIGHT

        var pageNumber = 1
        var page = createPage(document, pageNumber)
        var canvas = page.canvas

        drawHeader(
            canvas,
            template,
            profile,
            paints,
            pageNumber
        )

        var cursorY = initialContentY(template)

        fun nextPage() {
            document.finishPage(page)

            pageNumber++

            if (pageNumber > MAX_PAGES_GUARD) {
                throw IOException("CV contains too many pages.")
            }

            page = createPage(document, pageNumber)
            canvas = page.canvas

            drawHeader(
                canvas,
                template,
                profile,
                paints,
                pageNumber
            )

            cursorY = 75f
        }

        for (section in sections) {

            val headingLayout = createLayout(
                section.title.uppercase(Locale.getDefault()),
                paints.heading,
                contentWidth
            )

            if (cursorY + headingLayout.height + 25f > bottomLimit) {
                nextPage()
            }

            cursorY = drawSectionHeading(
                canvas,
                section.title,
                cursorY,
                contentWidth,
                paints
            )

            for (entry in section.entries) {

                if (entry.isBlank()) continue

                val paragraphs = entry.split('\n')

                for (paragraph in paragraphs) {

                    if (paragraph.isBlank()) {
                        cursorY += 5f
                        continue
                    }

                    val layout = createLayout(
                        paragraph,
                        paints.body,
                        contentWidth
                    )

                    for (lineIndex in 0 until layout.lineCount) {

                        val start = layout.getLineStart(lineIndex)
                        val end = layout.getLineEnd(lineIndex)

                        val line = paragraph
                            .substring(start, end)
                            .trimEnd()

                        val lineLayout = createLayout(
                            line,
                            paints.body,
                            contentWidth
                        )

                        val lineHeight = lineLayout.height + 5f

                        if (cursorY + lineHeight > bottomLimit) {
                            nextPage()
                        }

                        canvas.save()
                        canvas.translate(PAGE_MARGIN, cursorY)
                        lineLayout.draw(canvas)
                        canvas.restore()

                        cursorY += lineHeight
                    }
                }

                cursorY += 5f
            }

            cursorY += 10f
        }

        drawFooter(canvas, pageNumber, paints)
        document.finishPage(page)
    }

    private fun createPage(
        document: PdfDocument,
        pageNumber: Int
    ): PdfDocument.Page {

        val info = PdfDocument.PageInfo.Builder(
            PAGE_WIDTH,
            PAGE_HEIGHT,
            pageNumber
        ).create()

        val page = document.startPage(info)

        page.canvas.drawColor(Color.WHITE)

        return page
    }

    private fun drawHeader(
        canvas: Canvas,
        template: CvTemplate,
        profile: ProfileEntity?,
        paints: PdfPaints,
        pageNumber: Int
    ) {

        if (pageNumber > 1) {

            val name = profile?.fullName
                ?.takeIf { it.isNotBlank() }
                ?: "Curriculum Vitae"

            drawTextLayout(
                canvas,
                name,
                paints.muted,
                PAGE_MARGIN,
                22f,
                PAGE_WIDTH - PAGE_MARGIN * 2
            )

            canvas.drawLine(
                PAGE_MARGIN,
                48f,
                PAGE_WIDTH - PAGE_MARGIN,
                48f,
                paints.divider
            )

            return
        }

        when (template) {

            CvTemplate.MODERN -> {

                canvas.drawRect(
                    0f,
                    0f,
                    PAGE_WIDTH.toFloat(),
                    155f,
                    paints.accent
                )

                drawTextLayout(
                    profile?.fullName ?: "Your Name",
                    paints.white,
                    PAGE_MARGIN,
                    35f,
                    PAGE_WIDTH - PAGE_MARGIN * 2
                )

                drawTextLayout(
                    profile?.headline.orEmpty(),
                    paints.white,
                    PAGE_MARGIN,
                    75f,
                    PAGE_WIDTH - PAGE_MARGIN * 2
                )

                drawContactLines(
                    canvas,
                    profile,
                    paints.white,
                    112f
                )
            }

            CvTemplate.EXECUTIVE -> {

                canvas.drawRect(
                    0f,
                    0f,
                    PAGE_WIDTH.toFloat(),
                    190f,
                    paints.accent
                )

                drawTextLayout(
                    profile?.fullName ?: "Your Name",
                    paints.white,
                    PAGE_MARGIN,
                    45f,
                    PAGE_WIDTH - PAGE_MARGIN * 2
                )

                drawTextLayout(
                    profile?.headline.orEmpty(),
                    paints.white,
                    PAGE_MARGIN,
                    88f,
                    PAGE_WIDTH - PAGE_MARGIN * 2
                )

                drawContactLines(
                    canvas,
                    profile,
                    paints.white,
                    135f
                )
            }

            CvTemplate.MINIMAL -> {

                drawTextLayout(
                    profile?.fullName ?: "Your Name",
                    paints.title,
                    PAGE_MARGIN,
                    35f,
                    PAGE_WIDTH - PAGE_MARGIN * 2
                )

                drawTextLayout(
                    profile?.headline.orEmpty(),
                    paints.muted,
                    PAGE_MARGIN,
                    75f,
                    PAGE_WIDTH - PAGE_MARGIN * 2
                )

                drawContactLines(
                    canvas,
                    profile,
                    paints.muted,
                    112f
                )

                canvas.drawLine(
                    PAGE_MARGIN,
                    145f,
                    PAGE_WIDTH - PAGE_MARGIN,
                    145f,
                    paints.divider
                )
            }
        }
    }

    private fun initialContentY(template: CvTemplate): Float {
        return when (template) {
            CvTemplate.MODERN -> 180f
            CvTemplate.EXECUTIVE -> 215f
            CvTemplate.MINIMAL -> 170f
        }
    }

    private fun drawContactLines(
        canvas: Canvas,
        profile: ProfileEntity?,
        paint: TextPaint,
        startY: Float
    ) {

        if (profile == null) return

        val contacts = listOf(
            profile.email,
            profile.phone,
            profile.location,
            profile.website
        ).filter { it.isNotBlank() }

        if (contacts.isEmpty()) return

        val firstLine = contacts.take(2).joinToString("  •  ")
        val secondLine = contacts.drop(2).take(2).joinToString("  •  ")

        drawTextLayout(
            canvas,
            firstLine,
            paint,
            PAGE_MARGIN,
            startY,
            PAGE_WIDTH - PAGE_MARGIN * 2
        )

        if (secondLine.isNotBlank()) {
            drawTextLayout(
                canvas,
                secondLine,
                paint,
                PAGE_MARGIN,
                startY + 20f,
                PAGE_WIDTH - PAGE_MARGIN * 2
            )
        }
    }

    private fun drawSectionHeading(
        canvas: Canvas,
        title: String,
        y: Float,
        width: Float,
        paints: PdfPaints
    ): Float {

        val layout = createLayout(
            title.uppercase(Locale.getDefault()),
            paints.heading,
            width
        )

        canvas.save()
        canvas.translate(PAGE_MARGIN, y)
        layout.draw(canvas)
        canvas.restore()

        val lineY = y + layout.height + 5f

        canvas.drawLine(
            PAGE_MARGIN,
            lineY,
            PAGE_WIDTH - PAGE_MARGIN,
            lineY,
            paints.divider
        )

        return lineY + 12f
    }

    private fun createPaints(typeface: Typeface): PdfPaints {

        val title = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_PRIMARY
            textSize = 25f
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }

        val heading = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_PRIMARY
            textSize = 12f
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }

        val body = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TEXT
            textSize = 10.5f
            this.typeface = typeface
        }

        val muted = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MUTED
            textSize = 9f
            this.typeface = typeface
        }

        val white = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_WHITE
            textSize = 10f
            this.typeface = typeface
        }

        val accent = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_ACCENT
            style = Paint.Style.FILL
        }

        val divider = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_LINE
            strokeWidth = 0.8f
            style = Paint.Style.STROKE
        }

        return PdfPaints(
            title,
            heading,
            body,
            muted,
            accent,
            divider,
            white
        )
    }

    private fun createLayout(
        text: String,
        paint: TextPaint,
        width: Float
    ): StaticLayout {

        val safeWidth = width.toInt().coerceAtLeast(1)

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

            StaticLayout.Builder
                .obtain(text, 0, text.length, paint, safeWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setIncludePad(false)
                .setLineSpacing(2f, 1f)
                .build()

        } else {

            @Suppress("DEPRECATION")
            StaticLayout(
                text,
                paint,
                safeWidth,
                Layout.Alignment.ALIGN_NORMAL,
                1f,
                2f,
                false
            )
        }
    }

    private fun drawTextLayout(
        canvas: Canvas,
        text: String,
        paint: TextPaint,
        x: Float,
        y: Float,
        width: Float
    ) {

        if (text.isBlank()) return

        val layout = createLayout(text, paint, width)

        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun drawFooter(
        canvas: Canvas,
        pageNumber: Int,
        paints: PdfPaints
    ) {

        val footerPaint = TextPaint(paints.muted).apply {
            textSize = 8f
        }

        val y = PAGE_HEIGHT - 19f

        canvas.drawLine(
            PAGE_MARGIN,
            y - 13f,
            PAGE_WIDTH - PAGE_MARGIN,
            y - 13f,
            paints.divider
        )

        canvas.drawText(
            "Created with SkillPocket",
            PAGE_MARGIN,
            y,
            footerPaint
        )

        val pageText = "Page $pageNumber"

        canvas.drawText(
            pageText,
            PAGE_WIDTH - PAGE_MARGIN - footerPaint.measureText(pageText),
            y,
            footerPaint
        )
    }

    private fun buildSections(
        profile: ProfileEntity?,
        skills: List<SkillEntity>,
        experiences: List<ExperienceEntity>,
        education: List<EducationEntity>,
        certificates: List<CertificateEntity>,
        languages: List<LanguageEntity>,
        achievements: List<AchievementEntity>
    ): List<CvSection> {

        val sections = mutableListOf<CvSection>()

        profile?.summary
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?.let {
                sections.add(
                    CvSection("Professional Summary", listOf(it))
                )
            }

        if (skills.isNotEmpty()) {
            sections.add(
                CvSection(
                    "Skills",
                    skills.map {
                        "${it.name} — ${it.levelPercent}%"
                    }
                )
            )
        }

        if (experiences.isNotEmpty()) {
            sections.add(
                CvSection(
                    "Work Experience",
                    experiences.map {
                        buildString {
                            append(it.role)

                            if (it.company.isNotBlank()) {
                                append(" | ")
                                append(it.company)
                            }

                            if (it.period.isNotBlank()) {
                                append("\n")
                                append(it.period)
                            }

                            if (it.description.isNotBlank()) {
                                append("\n")
                                append(it.description)
                            }
                        }
                    }
                )
            )
        }

        if (education.isNotEmpty()) {
            sections.add(
                CvSection(
                    "Education",
                    education.map {
                        buildString {
                            append(it.degree)

                            if (it.institution.isNotBlank()) {
                                append(" | ")
                                append(it.institution)
                            }

                            if (it.period.isNotBlank()) {
                                append("\n")
                                append(it.period)
                            }

                            if (it.grade.isNotBlank()) {
                                append("\nGrade: ")
                                append(it.grade)
                            }
                        }
                    }
                )
            )
        }

        if (certificates.isNotEmpty()) {
            sections.add(
                CvSection(
                    "Certificates",
                    certificates.map {
                        buildString {
                            append(it.title)

                            if (it.issuer.isNotBlank()) {
                                append(" | ")
                                append(it.issuer)
                            }

                            if (it.year.isNotBlank()) {
                                append(" | ")
                                append(it.year)
                            }

                            if (it.credentialId.isNotBlank()) {
                                append("\nCredential ID: ")
                                append(it.credentialId)
                            }
                        }
                    }
                )
            )
        }

        if (languages.isNotEmpty()) {
            sections.add(
                CvSection(
                    "Languages",
                    languages.map {
                        "${it.language} — ${it.proficiency}"
                    }
                )
            )
        }

        if (achievements.isNotEmpty()) {
            sections.add(
                CvSection(
                    "Achievements",
                    achievements.map {
                        buildString {
                            append(it.title)

                            if (it.year.isNotBlank()) {
                                append(" | ")
                                append(it.year)
                            }

                            if (it.details.isNotBlank()) {
                                append("\n")
                                append(it.details)
                            }
                        }
                    }
                )
            )
        }

        return sections
    }

    private fun buildCombinedText(
        profile: ProfileEntity?,
        skills: List<SkillEntity>,
        experiences: List<ExperienceEntity>,
        education: List<EducationEntity>,
        certificates: List<CertificateEntity>,
        languages: List<LanguageEntity>,
        achievements: List<AchievementEntity>
    ): String {

        return buildString {

            profile?.let {
                append(it.fullName)
                append(it.headline)
                append(it.summary)
                append(it.location)
                append(it.website)
            }

            skills.forEach {
                append(it.name)
                append(it.category)
            }

            experiences.forEach {
                append(it.role)
                append(it.company)
                append(it.period)
                append(it.description)
            }

            education.forEach {
                append(it.degree)
                append(it.institution)
                append(it.period)
                append(it.grade)
            }

            certificates.forEach {
                append(it.title)
                append(it.issuer)
                append(it.year)
                append(it.credentialId)
            }

            languages.forEach {
                append(it.language)
                append(it.proficiency)
            }

            achievements.forEach {
                append(it.title)
                append(it.year)
                append(it.details)
            }
        }
    }

    private fun containsBengali(text: String): Boolean {
        return text.any {
            it.code in 0x0980..0x09FF
        }
    }

    private fun resolveBengaliTypeface(
        context: Context
    ): Typeface? {

        val fontFiles = listOf(
            "fonts/NotoSansBengali-Regular.ttf",
            "fonts/HindSiliguri-Regular.ttf"
        )

        for (font in fontFiles) {
            try {
                return Typeface.createFromAsset(
                    context.assets,
                    font
                )
            } catch (_: Exception) {
                // Try the next font.
            }
        }

        return null
    }

    private fun verifyPdfFile(file: File) {

        if (!file.exists() || file.length() < 20L) {
            throw IOException("Generated PDF file is empty or missing.")
        }

        val bytes = file.readBytes()

        val header = bytes
            .take(5)
            .toByteArray()
            .toString(Charsets.US_ASCII)

        if (header != "%PDF-") {
            throw IOException("Generated file is not a valid PDF.")
        }

        var endIndex = bytes.lastIndex

        while (
            endIndex >= 0 &&
            (
                bytes[endIndex] == 0x09.toByte() ||
                bytes[endIndex] == 0x0A.toByte() ||
                bytes[endIndex] == 0x0C.toByte() ||
                bytes[endIndex] == 0x0D.toByte() ||
                bytes[endIndex] == 0x20.toByte()
            )
        ) {
            endIndex--
        }

        val eof = "%%EOF".toByteArray(Charsets.US_ASCII)

        if (endIndex < eof.size - 1) {
            throw IOException("PDF file is incomplete.")
        }

        val actualEnd = bytes.copyOfRange(
            endIndex - eof.size + 1,
            endIndex + 1
        )

        if (!actualEnd.contentEquals(eof)) {
            throw IOException("PDF file is incomplete or corrupted.")
        }
    }
}
