
package com.skillpocket.app.core.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.skillpocket.app.data.local.ProfileEntity
import com.skillpocket.app.data.local.ProjectEntity
import java.io.File
import java.io.FileOutputStream

object PortfolioPdfExporter {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val LEFT = 42f
    private const val RIGHT = 553f
    private const val CONTENT_WIDTH = 511
    private const val BOTTOM_LIMIT = 770f

    private val backgroundColor = Color.rgb(248, 250, 252)
    private val primaryColor = Color.rgb(24, 45, 75)
    private val accentColor = Color.rgb(38, 112, 170)
    private val textColor = Color.rgb(45, 55, 72)
    private val mutedColor = Color.rgb(105, 116, 130)

    private var regularTypeface = Typeface.create(
        "sans-serif",
        Typeface.NORMAL
    )

    private var boldTypeface = Typeface.create(
        "sans-serif",
        Typeface.BOLD
    )

    private data class PageState(
        val canvas: Canvas,
        val page: PdfDocument.Page,
        var y: Float
    )

    fun export(
        context: Context,
        profile: ProfileEntity,
        projects: List<ProjectEntity>
    ): File {

        val font = loadBengaliFont(context)
        regularTypeface = font
        boldTypeface = Typeface.create(font, Typeface.BOLD)

        val document = PdfDocument()
        var pageNumber = 0
        var state: PageState? = null

        fun createPage(): PageState {
            pageNumber++

            val info = PdfDocument.PageInfo.Builder(
                PAGE_WIDTH,
                PAGE_HEIGHT,
                pageNumber
            ).create()

            val page = document.startPage(info)
            val canvas = page.canvas

            canvas.drawColor(backgroundColor)

            return PageState(
                canvas = canvas,
                page = page,
                y = 45f
            )
        }

        fun finishPage() {
            state?.let {
                drawFooter(it.canvas, pageNumber)
                document.finishPage(it.page)
            }
            state = null
        }

        try {
            state = createPage()

            val firstPage = state!!
            drawProfileHeader(firstPage.canvas, profile)

            var y = 285f

            y = drawSectionTitle(
                firstPage.canvas,
                "Portfolio Projects",
                y
            )

            state!!.y = y

            if (projects.isEmpty()) {
                drawWrappedText(
                    firstPage.canvas,
                    "No projects have been added yet.",
                    LEFT,
                    state!!.y,
                    CONTENT_WIDTH,
                    14f,
                    mutedColor
                )
            } else {
                for ((index, project) in projects.withIndex()) {

                    var current = state!!

                    val estimatedHeight = estimateProjectHeight(project)

                    if (current.y + estimatedHeight > BOTTOM_LIMIT) {
                        finishPage()
                        state = createPage()

                        current = state!!

                        current.y = 55f
                        current.y = drawSectionTitle(
                            current.canvas,
                            "Portfolio Projects",
                            current.y
                        )
                    }

                    current.y = drawProjectCard(
                        context = context,
                        canvas = current.canvas,
                        project = project,
                        index = index + 1,
                        startY = current.y
                    )

                    current.y += 18f
                }
            }

            finishPage()

            val directory = File(
                context.filesDir,
                "exports"
            )

            if (!directory.exists() && !directory.mkdirs()) {
                throw IllegalStateException(
                    "Could not create export directory."
                )
            }

            val outputFile = File(
                directory,
                "SkillPocket_Portfolio.pdf"
            )

            val tempFile = File(
                directory,
                "SkillPocket_Portfolio.tmp"
            )

            FileOutputStream(tempFile).use { output ->
                document.writeTo(output)
                output.flush()
            }

            if (!isValidPdf(tempFile)) {
                tempFile.delete()
                throw IllegalStateException(
                    "Generated PDF is invalid."
                )
            }

            if (outputFile.exists() && !outputFile.delete()) {
                tempFile.delete()
                throw IllegalStateException(
                    "Could not replace previous PDF."
                )
            }

            if (!tempFile.renameTo(outputFile)) {
                tempFile.copyTo(outputFile, overwrite = true)
                tempFile.delete()
            }

            return outputFile

        } catch (exception: Exception) {
            throw IllegalStateException(
                "Portfolio PDF export failed: ${exception.message}",
                exception
            )
        } finally {
            document.close()
        }
    }

    private fun drawProfileHeader(
        canvas: Canvas,
        profile: ProfileEntity
    ) {
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryColor
        }

        canvas.drawRoundRect(
            RectF(25f, 25f, 570f, 260f),
            18f,
            18f,
            headerPaint
        )

        val whitePaint = TextPaint(
            Paint.ANTI_ALIAS_FLAG
        ).apply {
            color = Color.WHITE
            textSize = 23f
            typeface = boldTypeface
        }

        val normalWhitePaint = TextPaint(
            Paint.ANTI_ALIAS_FLAG
        ).apply {
            color = Color.rgb(225, 235, 245)
            textSize = 11f
            typeface = regularTypeface
        }

        val name = profile.fullName.ifBlank {
            "Your Name"
        }

        drawWrappedText(
            canvas,
            name,
            48f,
            65f,
            455,
            23f,
            Color.WHITE,
            bold = true,
            maxLines = 2
        )

        drawWrappedText(
            canvas,
            profile.headline,
            48f,
            120f,
            455,
            14f,
            Color.rgb(190, 220, 245),
            maxLines = 2
        )

        var y = 166f

        val contactDetails = listOf(
            profile.email,
            profile.phone,
            profile.location,
            profile.website
        ).filter { it.isNotBlank() }

        for (detail in contactDetails) {
            y = drawWrappedText(
                canvas,
                detail,
                48f,
                y,
                455,
                11f,
                Color.WHITE,
                maxLines = 1
            )
            y += 5f
        }

        if (profile.summary.isNotBlank()) {
            drawWrappedText(
                canvas,
                profile.summary,
                48f,
                215f,
                455,
                10f,
                Color.rgb(225, 235, 245),
                maxLines = 3
            )
        }

        // Keep unused paint creation out of drawing logic.
        normalWhitePaint.color = Color.WHITE
    }

    private fun drawSectionTitle(
        canvas: Canvas,
        title: String,
        y: Float
    ): Float {

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryColor
            strokeWidth = 2f
        }

        val textPaint = TextPaint(
            Paint.ANTI_ALIAS_FLAG
        ).apply {
            color = primaryColor
            textSize = 19f
            typeface = boldTypeface
        }

        canvas.drawText(title, LEFT, y + 20f, textPaint)

        canvas.drawRoundRect(
            RectF(LEFT, y + 32f, LEFT + 55f, y + 36f),
            3f,
            3f,
            paint.apply { color = accentColor }
        )

        return y + 58f
    }

    private fun drawProjectCard(
        context: Context,
        canvas: Canvas,
        project: ProjectEntity,
        index: Int,
        startY: Float
    ): Float {

        var y = startY + 15f

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            setShadowLayer(
                3f,
                0f,
                1f,
                Color.argb(25, 0, 0, 0)
            )
        }

        val cardTop = startY
        val cardBottom = startY + estimateProjectHeight(project)

        canvas.drawRoundRect(
            RectF(LEFT, cardTop, RIGHT, cardBottom),
            12f,
            12f,
            cardPaint
        )

        cardPaint.clearShadowLayer()

        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
        }

        canvas.drawRoundRect(
            RectF(LEFT, cardTop, LEFT + 5f, cardBottom),
            3f,
            3f,
            accentPaint
        )

        val title = if (project.title.isBlank()) {
            "Project $index"
        } else {
            project.title
        }

        y = drawWrappedText(
            canvas,
            title,
            LEFT + 18f,
            y,
            CONTENT_WIDTH - 36,
            16f,
            primaryColor,
            bold = true,
            maxLines = 2
        )

        if (project.role.isNotBlank()) {
            y += 5f
            y = drawWrappedText(
                canvas,
                project.role,
                LEFT + 18f,
                y,
                CONTENT_WIDTH - 36,
                11f,
                accentColor,
                maxLines = 2
            )
        }

        if (project.summary.isNotBlank()) {
            y += 9f
            y = drawWrappedText(
                canvas,
                project.summary,
                LEFT + 18f,
                y,
                CONTENT_WIDTH - 36,
                11f,
                textColor,
                maxLines = 5
            )
        }

        if (project.techStack.isNotBlank()) {
            y += 9f
            y = drawLabelAndValue(
                canvas,
                "Technologies",
                project.techStack,
                y
            )
        }

        if (project.highlights.isNotBlank()) {
            y += 9f
            y = drawLabelAndValue(
                canvas,
                "Highlights",
                project.highlights,
                y
            )
        }

        if (project.link.isNotBlank()) {
            y += 9f
            y = drawLabelAndValue(
                canvas,
                "Project Link",
                project.link,
                y
            )
        }

        project.imagePath?.let { path ->
            val bitmap = loadBitmap(path)

            if (bitmap != null) {
                y += 12f
                drawProjectImage(
                    canvas,
                    bitmap,
                    LEFT + 18f,
                    y,
                    CONTENT_WIDTH - 36f,
                    135f
                )
                y += 145f
                bitmap.recycle()
            }
        }

        return maxOf(y + 12f, cardBottom)
    }

    private fun drawLabelAndValue(
        canvas: Canvas,
        label: String,
        value: String,
        y: Float
    ): Float {

        val labelPaint = TextPaint(
            Paint.ANTI_ALIAS_FLAG
        ).apply {
            color = primaryColor
            textSize = 10f
            typeface = boldTypeface
        }

        canvas.drawText(
            "$label:",
            LEFT + 18f,
            y + 10f,
            labelPaint
        )

        return drawWrappedText(
            canvas,
            value,
            LEFT + 18f,
            y + 17f,
            CONTENT_WIDTH - 36,
            10f,
            textColor,
            maxLines = 4
        )
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        width: Int,
        textSize: Float,
        color: Int,
        bold: Boolean = false,
        maxLines: Int = Int.MAX_VALUE
    ): Float {

        if (text.isBlank()) return y

        val paint = TextPaint(
            Paint.ANTI_ALIAS_FLAG
        ).apply {
            this.color = color
            this.textSize = textSize
            this.typeface = if (bold) {
                boldTypeface
            } else {
                regularTypeface
            }
        }

        val layout = StaticLayout.Builder.obtain(
            text,
            0,
            text.length,
            paint,
            width
        )
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setIncludePad(false)
            .setLineSpacing(2f, 1f)
            .setMaxLines(maxLines)
            .build()

        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()

        return y + layout.height
    }

    private fun drawProjectImage(
        canvas: Canvas,
        bitmap: Bitmap,
        x: Float,
        y: Float,
        width: Float,
        height: Float
    ) {

        val destination = RectF(
            x,
            y,
            x + width,
            y + height
        )

        val source = calculateCenterCrop(
            bitmap.width,
            bitmap.height,
            width,
            height
        )

        val paint = Paint(
            Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG
        )

        canvas.save()

        canvas.clipRoundRect(
            destination,
            8f,
            8f
        )

        canvas.drawBitmap(
            bitmap,
            source,
            destination,
            paint
        )

        canvas.restore()
    }

    private fun calculateCenterCrop(
        bitmapWidth: Int,
        bitmapHeight: Int,
        targetWidth: Float,
        targetHeight: Float
    ): Rect {

        val bitmapRatio =
            bitmapWidth.toFloat() / bitmapHeight.toFloat()

        val targetRatio = targetWidth / targetHeight

        return if (bitmapRatio > targetRatio) {
            val cropWidth =
                (bitmapHeight * targetRatio).toInt()

            val left = (bitmapWidth - cropWidth) / 2

            Rect(
                left,
                0,
                left + cropWidth,
                bitmapHeight
            )
        } else {
            val cropHeight =
                (bitmapWidth / targetRatio).toInt()

            val top = (bitmapHeight - cropHeight) / 2

            Rect(
                0,
                top,
                bitmapWidth,
                top + cropHeight
            )
        }
    }

    private fun estimateProjectHeight(
        project: ProjectEntity
    ): Float {

        var height = 75f

        if (project.role.isNotBlank()) height += 35f
        if (project.summary.isNotBlank()) height += 85f
        if (project.techStack.isNotBlank()) height += 45f
        if (project.highlights.isNotBlank()) height += 65f
        if (project.link.isNotBlank()) height += 35f
        if (!project.imagePath.isNullOrBlank()) height += 160f

        return height.coerceAtMost(620f)
    }

    private fun loadBitmap(path: String): Bitmap? {
        return try {
            val file = File(path)

            if (!file.exists() || !file.isFile) {
                null
            } else {
                BitmapFactory.decodeFile(file.absolutePath)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun loadBengaliFont(
        context: Context
    ): Typeface {

        val fontPaths = listOf(
            "fonts/NotoSansBengali-Regular.ttf",
            "fonts/HindSiliguri-Regular.ttf"
        )

        for (path in fontPaths) {
            try {
                context.assets.open(path).use { input ->
                    val tempFile = File(
                        context.cacheDir,
                        "skillpocket_font.ttf"
                    )

                    tempFile.outputStream().use {
                        input.copyTo(it)
                    }

                    return Typeface.createFromFile(tempFile)
                }
            } catch (_: Exception) {
                // Try the next font.
            }
        }

        return Typeface.create(
            "sans-serif",
            Typeface.NORMAL
        )
    }

    private fun drawFooter(
        canvas: Canvas,
        pageNumber: Int
    ) {

        val linePaint = Paint(
            Paint.ANTI_ALIAS_FLAG
        ).apply {
            color = Color.rgb(220, 226, 233)
            strokeWidth = 1f
        }

        canvas.drawLine(
            LEFT,
            805f,
            RIGHT,
            805f,
            linePaint
        )

        val footerPaint = TextPaint(
            Paint.ANTI_ALIAS_FLAG
        ).apply {
            color = mutedColor
            textSize = 9f
            typeface = regularTypeface
        }

        canvas.drawText(
            "Created with SkillPocket",
            LEFT,
            823f,
            footerPaint
        )

        val pageText = "Page $pageNumber"

        canvas.drawText(
            pageText,
            RIGHT - footerPaint.measureText(pageText),
            823f,
            footerPaint
        )
    }

    private fun isValidPdf(file: File): Boolean {

        if (!file.exists() || file.length() < 100L) {
            return false
        }

        return try {
            val bytes = file.readBytes()

            val header = String(
                bytes,
                0,
                minOf(5, bytes.size),
                Charsets.US_ASCII
            )

            val tailStart = maxOf(
                0,
                bytes.size - 2048
            )

            val tail = String(
                bytes,
                tailStart,
                bytes.size - tailStart,
                Charsets.US_ASCII
            )

            header.startsWith("%PDF-") &&
                tail.contains("%%EOF")
        } catch (_: Exception) {
            false
        }
    }
}
