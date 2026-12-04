package com.example.export

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.data.ResumeData
import java.io.File
import java.io.FileOutputStream

object ResumePdfExporter {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 44f
    private const val CONTENT_WIDTH = PAGE_WIDTH - 88f

    fun generateResumePdfFile(context: Context, resume: ResumeData): File {
        val dir = File(context.cacheDir, "resumes").apply { mkdirs() }
        val file = File(dir, "M_Vikram_Naik_Resume.pdf")
        val document = buildPdfDocument(resume)
        try {
            FileOutputStream(file).use { out ->
                document.writeTo(out)
            }
        } finally {
            document.close()
        }
        return file
    }

    fun shareResumePdf(context: Context, resume: ResumeData) {
        val pdfFile = generateResumePdfFile(context, resume)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "${resume.fullName} — Resume")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "Export or Share Resume PDF")
        if (context !is Activity) {
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun printResume(activity: Activity, resume: ResumeData) {
        val printManager = activity.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("M_Vikram_Naik_Resume.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onWriteCancelled()
                    return
                }
                val document = buildPdfDocument(resume)
                try {
                    FileOutputStream(destination.fileDescriptor).use { out ->
                        document.writeTo(out)
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                } finally {
                    document.close()
                }
            }
        }
        printManager.print("M_Vikram_Naik_Resume", adapter, PrintAttributes.Builder().build())
    }

    private fun buildPdfDocument(resume: ResumeData): PdfDocument {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        val headerBgPaint = Paint().apply { color = Color.rgb(11, 17, 32) }
        val accentPaint = Paint().apply {
            color = Color.rgb(37, 99, 235)
            strokeWidth = 2f
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(56, 189, 248)
            textSize = 11.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(203, 213, 225)
            textSize = 10f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 23, 42)
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val itemTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 23, 42)
            textSize = 11f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(51, 65, 85)
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        // Top dark-slate header band
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 116f, headerBgPaint)
        canvas.drawText(resume.fullName, MARGIN_X, 46f, titlePaint)
        canvas.drawText(resume.headline, MARGIN_X, 66f, subtitlePaint)
        canvas.drawText("${resume.email}  |  ${resume.githubUrl}", MARGIN_X, 88f, metaPaint)

        var y = 148f

        fun drawSectionHeader(title: String) {
            canvas.drawText(title.uppercase(), MARGIN_X, y, sectionPaint)
            y += 6f
            canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, accentPaint)
            y += 18f
        }

        fun drawWrappedText(text: String, paint: Paint, indent: Float = 0f, lineHeight: Float = 15f) {
            val words = text.split(" ")
            var line = StringBuilder()
            val maxW = CONTENT_WIDTH - indent
            for (word in words) {
                val candidate = if (line.isEmpty()) word else "$line $word"
                if (paint.measureText(candidate) > maxW && line.isNotEmpty()) {
                    canvas.drawText(line.toString(), MARGIN_X + indent, y, paint)
                    y += lineHeight
                    line = StringBuilder(word)
                } else {
                    line = StringBuilder(candidate)
                }
            }
            if (line.isNotEmpty()) {
                canvas.drawText(line.toString(), MARGIN_X + indent, y, paint)
                y += lineHeight
            }
        }

        // Education
        drawSectionHeader("Education")
        drawWrappedText(resume.educationLine, itemTitlePaint)
        drawWrappedText(resume.educationDetails, bodyPaint)
        y += 14f

        // Technical Skills
        drawSectionHeader("Technical Skills")
        resume.coreSkillLines.forEach { (category, list) ->
            drawWrappedText("$category:", itemTitlePaint)
            drawWrappedText(list, bodyPaint, indent = 10f)
            y += 4f
        }
        y += 10f

        // Projects & Explorations
        drawSectionHeader("Projects & Technical Explorations")
        resume.projectHighlights.forEach { (title, desc) ->
            drawWrappedText("• $title", itemTitlePaint)
            drawWrappedText(desc, bodyPaint, indent = 12f)
            y += 6f
        }

        document.finishPage(page)
        return document
    }
}
