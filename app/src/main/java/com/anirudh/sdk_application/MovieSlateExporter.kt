package com.anirudh.sdk_application

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Exports a high-resolution, printable snapshot of the current slate. */
object MovieSlateExporter {
    private const val WIDTH = 1600
    private const val HEIGHT = 1400

    fun exportPdf(context: Context, state: MovieSlateEditorState) {
        var document: PdfDocument? = null
        runCatching {
            val name = "MovieSlate_${timestamp()}.pdf"
            document = PdfDocument()
            val page = document!!.startPage(
                PdfDocument.PageInfo.Builder(WIDTH, HEIGHT, 1).create()
            )
            drawSlate(page.canvas, state)
            document!!.finishPage(page)
            writeExport(context, name, "application/pdf") { output ->
                document!!.writeTo(output)
            }
            Toast.makeText(context, "Saved to Downloads/$name", Toast.LENGTH_LONG).show()
        }.onFailure {
            Toast.makeText(
                context,
                "PDF export failed: ${it.localizedMessage ?: "Unknown error"}",
                Toast.LENGTH_LONG
            ).show()
        }
        document?.close()
    }

    fun exportPng(context: Context, state: MovieSlateEditorState) {
        var bitmap: Bitmap? = null
        runCatching {
            val name = "MovieSlate_${timestamp()}.png"
            bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
            drawSlate(Canvas(bitmap!!), state)
            writeExport(context, name, "image/png") { output ->
                check(bitmap!!.compress(Bitmap.CompressFormat.PNG, 100, output)) {
                    "PNG encoding failed"
                }
            }
            Toast.makeText(context, "Saved to Downloads/$name", Toast.LENGTH_LONG).show()
        }.onFailure {
            Toast.makeText(
                context,
                "Image export failed: ${it.localizedMessage ?: "Unknown error"}",
                Toast.LENGTH_LONG
            ).show()
        }
        bitmap?.recycle()
    }

    /** Writes fully before marking a MediaStore item as visible to other apps. */
    private fun writeExport(
        context: Context,
        name: String,
        mimeType: String,
        writer: (OutputStream) -> Unit
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val uri = context.contentResolver.insert(
                MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
            ) ?: error("Unable to create the export file")

            try {
                val stream = context.contentResolver.openOutputStream(uri)
                    ?: error("Unable to open the export destination")
                stream.use(writer)
                context.contentResolver.update(
                    uri,
                    ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) },
                    null,
                    null
                )
            } catch (error: Throwable) {
                context.contentResolver.delete(uri, null, null)
                throw error
            }
        } else {
            val directory = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                ?: context.filesDir
            if (!directory.exists()) check(directory.mkdirs()) { "Unable to create export directory" }
            FileOutputStream(File(directory, name)).use(writer)
        }
    }

    private fun drawSlate(canvas: Canvas, state: MovieSlateEditorState) {
        canvas.drawColor(Color.BLACK)
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(174, 181, 196)
            strokeWidth = 3f
            style = Paint.Style.STROKE
        }
        val label = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(216, 220, 230)
            textSize = 30f
            typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        }
        val value = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(244, 245, 248)
            textSize = 48f
            typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        }

        canvas.drawRect(4f, 4f, WIDTH - 4f, HEIGHT - 4f, line)
        canvas.drawLine(0f, 400f, WIDTH.toFloat(), 400f, line)
        canvas.drawLine(0f, 820f, WIDTH.toFloat(), 820f, line)
        canvas.drawLine(0f, 1000f, WIDTH.toFloat(), 1000f, line)
        canvas.drawLine(800f, 0f, 800f, 400f, line)
        canvas.drawLine(400f, 820f, 400f, 1000f, line)
        canvas.drawLine(800f, 820f, 800f, 1000f, line)
        canvas.drawLine(1200f, 820f, 1200f, 1000f, line)

        fun field(title: String, text: String, x: Float, y: Float, maxWidth: Float, textSize: Float = 48f) {
            label.textSize = 28f
            label.textAlign = Paint.Align.LEFT
            canvas.drawText(title, x, y, label)
            value.textAlign = Paint.Align.LEFT
            value.textSize = textSize
            drawWrapped(canvas, text, x, y + 58f, maxWidth, value)
        }

        field("COMPANY", state.company, 28f, 55f, 730f, 54f)
        field("CLEANROOM NAME", state.cleanroomName, 28f, 180f, 730f, 52f)
        field("INTERVENTION", state.interventionName, 28f, 300f, 730f, 48f)
        field(
            "DATE / TIME",
            SimpleDateFormat("dd MMM yyyy  HH:mm", Locale.getDefault()).format(Date()),
            830f, 70f, 730f, 44f
        )
        field("ISOLATOR GRADE", state.isolatorGrade, 830f, 180f, 330f, 100f)
        field("CLEANROOM GRADE", state.cleanroomGrade, 1180f, 180f, 380f, 100f)

        val timecodePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(242, 29, 49)
            textSize = 130f
            typeface = android.graphics.Typeface.create("monospace", android.graphics.Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(244, 245, 248)
            textSize = 42f
            textAlign = Paint.Align.CENTER
            typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        }
        canvas.drawText("MOVIE SLATE", WIDTH / 2f, 630f, titlePaint)
        canvas.drawText(SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()), WIDTH / 2f, 750f, timecodePaint)

        field("OPERATORS", state.operatorCount, 28f, 860f, 340f, 70f)
        field("TEST PERSONNEL", state.testPersonnelCount, 428f, 860f, 340f, 70f)
        field("CONDITION", state.staticDynamic, 828f, 860f, 340f, 58f)
        field("TEST NUMBER", state.testNumber, 1228f, 860f, 340f, 70f)
        field("NOTES", state.notes, 28f, 1040f, 1540f, 36f)
        field("INTERVENTION ID", state.interventionId, 28f, 1160f, 500f, 28f)
        field("PROTOCOL NO.", state.protocolNumber, 580f, 1160f, 500f, 28f)
    }

    private fun drawWrapped(canvas: Canvas, text: String, x: Float, baseline: Float, maxWidth: Float, paint: Paint) {
        var y = baseline
        for (sourceLine in text.split('\n')) {
            var current = ""
            for (word in sourceLine.split(' ')) {
                val candidate = if (current.isEmpty()) word else "$current $word"
                if (paint.measureText(candidate) > maxWidth && current.isNotEmpty()) {
                    canvas.drawText(current, x, y, paint)
                    y += paint.textSize * 1.18f
                    current = word
                } else {
                    current = candidate
                }
            }
            canvas.drawText(current, x, y, paint)
            y += paint.textSize * 1.18f
        }
    }

    private fun timestamp(): String =
        SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(Date())
}
