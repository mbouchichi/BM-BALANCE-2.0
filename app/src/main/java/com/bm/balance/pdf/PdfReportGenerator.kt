package com.bm.balance.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.bm.balance.data.AdvanceEntity
import com.bm.balance.data.ExpenseEntity
import com.bm.balance.data.SettlementTxEntity
import com.bm.balance.data.UserPrefs
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

object PdfReportGenerator {
    private const val PAGE_W = 595
    private const val PAGE_H = 842
    private const val LEFT_X = 20f
    private const val TABLE_W = 555f
    private const val TABLE_BOTTOM_Y = 638f

    private fun fmtNum(v: Double): String =
        String.format(Locale.FRANCE, "%,.2f", v).replace('\u00A0', ' ')

    private fun fmtDmy(iso: String): String {
        val parts = iso.split("-")
        return if (parts.size == 3) "${parts[2]}/${parts[1]}/${parts[0]}" else iso
    }

    private fun outputFile(context: Context, name: String): File {
        val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        return File(dir, name)
    }

    private fun decodeSampledBitmap(path: String, reqW: Int, reqH: Int): Bitmap? {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, opts)
        if (opts.outWidth <= 0 || opts.outHeight <= 0) return null
        var inSample = 1
        while (opts.outHeight / inSample > reqH * 2 || opts.outWidth / inSample > reqW * 2) {
            inSample *= 2
        }
        val loadOpts = BitmapFactory.Options().apply { inSampleSize = inSample }
        return BitmapFactory.decodeFile(path, loadOpts)
    }

    private fun drawBitmapFit(canvas: Canvas, path: String?, x: Float, y: Float, maxW: Float, maxH: Float) {
        if (path.isNullOrBlank()) return
        val file = File(path)
        if (!file.exists()) return
        val bmp = decodeSampledBitmap(file.absolutePath, (maxW * 2).toInt().coerceAtLeast(120), (maxH * 2).toInt().coerceAtLeast(120)) ?: return
        val ratio = minOf(maxW / bmp.width.toFloat(), maxH / bmp.height.toFloat())
        val dw = bmp.width * ratio
        val dh = bmp.height * ratio
        val dx = x + (maxW - dw) / 2f
        val dy = y + (maxH - dh) / 2f
        canvas.drawBitmap(bmp, null, RectF(dx, dy, dx + dw, dy + dh), null)
        bmp.recycle()
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        if (text.isBlank()) return listOf("")
        val words = text.trim().split(Regex("\\s+"))
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        for (w in words) {
            val candidate = if (current.isEmpty()) w else "$current $w"
            if (paint.measureText(candidate) <= maxWidth) {
                current = StringBuilder(candidate)
            } else {
                if (current.isNotEmpty()) lines.add(current.toString())
                current = StringBuilder(w)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines.ifEmpty { listOf("") }
    }

    fun generateReleveDeFrais(
        context: Context,
        advance: AdvanceEntity,
        expenses: List<ExpenseEntity>,
        restitutions: List<SettlementTxEntity>,
        prefs: UserPrefs,
        categoryLabels: Map<String, String> = emptyMap()
    ): File {
        val activeExpenses = expenses.filter { it.deletedAt == null }.sortedBy { it.dateIso }
        val activeRestitutions = restitutions.filter { it.type == "restitution" }

        // Pre-compute ALL totals BEFORE drawing so multi-page reports never omit any expense from TOTAL
        var totHotel = 0.0
        var totRepas = 0.0
        var totPeage = 0.0
        var totCarbu = 0.0
        var totAutres = 0.0
        for (e in activeExpenses) {
            when (e.categoryKey) {
                "hotel" -> totHotel += e.amount
                "repas" -> totRepas += e.amount
                "peage" -> totPeage += e.amount
                "carbu" -> totCarbu += e.amount
                else -> totAutres += e.amount
            }
        }
        for (r in activeRestitutions) {
            totAutres += r.amount
        }
        val grandTotal = totHotel + totRepas + totPeage + totCarbu + totAutres

        val doc = PdfDocument()
        val stroke = Paint().apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 0.7f }
        val headerFill = Paint().apply { color = Color.rgb(185, 185, 185); style = Paint.Style.FILL }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK; textSize = 17f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK; textSize = 9f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val boldCenterPaint = Paint(boldPaint).apply { textAlign = Paint.Align.CENTER }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textSize = 8f }
        val textCenterPaint = Paint(textPaint).apply { textAlign = Paint.Align.CENTER }
        val pagePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY; textSize = 8f; textAlign = Paint.Align.RIGHT
        }

        val cols = listOf(
            "DATE" to 58f, "CLIENT" to 78f, "HOTEL" to 52f, "REPAS" to 52f,
            "PEAGE/PARC" to 65f, "CARBU." to 55f, "AUTRES" to 52f, "MOTIF" to 143f
        )

        fun drawTableHeader(canvas: Canvas, startY: Float): Float {
            var hx = LEFT_X
            for ((label, w) in cols) {
                canvas.drawRect(hx, startY, hx + w, startY + 17f, headerFill)
                canvas.drawRect(hx, startY, hx + w, startY + 17f, stroke)
                val lp = Paint(boldPaint).apply { textSize = 7.5f; textAlign = Paint.Align.CENTER }
                canvas.drawText(label, hx + w / 2f, startY + 11.5f, lp)
                hx += w
            }
            return startY + 17f
        }

        fun drawExtendedGridColumns(canvas: Canvas, fromY: Float, toY: Float) {
            if (toY <= fromY) return
            var vx = LEFT_X
            canvas.drawLine(vx, fromY, vx, toY, stroke)
            for ((_, w) in cols) {
                vx += w
                canvas.drawLine(vx, fromY, vx, toY, stroke)
            }
            canvas.drawLine(LEFT_X, toY, LEFT_X + TABLE_W, toY, stroke)
        }

        // Prepare all drawable rows (expenses + restitutions)
        val rows = mutableListOf<List<String>>()
        for (e in activeExpenses) {
            val stdCat = e.categoryKey in listOf("hotel", "repas", "peage", "carbu")
            val customLabel = if (!stdCat && e.categoryKey != "autres") categoryLabels[e.categoryKey] else null
            val motifText = when {
                e.motif.isNotBlank() && customLabel != null -> "[$customLabel] ${e.motif}"
                e.motif.isNotBlank() -> e.motif
                customLabel != null -> customLabel
                else -> ""
            }
            rows.add(
                listOf(
                    fmtDmy(e.dateIso),
                    e.clientName.take(15),
                    if (e.categoryKey == "hotel") fmtNum(e.amount) else "",
                    if (e.categoryKey == "repas") fmtNum(e.amount) else "",
                    if (e.categoryKey == "peage") fmtNum(e.amount) else "",
                    if (e.categoryKey == "carbu") fmtNum(e.amount) else "",
                    if (!stdCat) fmtNum(e.amount) else "",
                    motifText
                )
            )
        }
        for (r in activeRestitutions) {
            rows.add(listOf(fmtDmy(r.dateIso), "", "", "", "", "", fmtNum(r.amount), "Rendu (${r.mode})"))
        }

        // First pass: paginate rows so we know totalPages for "Page X / Y"
        data class PageData(val pageRows: List<List<String>>, val isFirst: Boolean, val isLast: Boolean)
        val pagesList = mutableListOf<List<List<String>>>()
        var currentRows = mutableListOf<List<String>>()
        var simY = 188f
        for (r in rows) {
            val motifLines = wrapText(r[7], textPaint, 135f)
            val rowH = maxOf(16f, 6f + motifLines.size * 10.5f)
            if (simY + rowH > TABLE_BOTTOM_Y) {
                pagesList.add(currentRows)
                currentRows = mutableListOf()
                simY = 57f
            }
            currentRows.add(r)
            simY += rowH
        }
        pagesList.add(currentRows)
        val totalPages = pagesList.size

        pagesList.forEachIndexed { pIdx, pageRows ->
            val pageNum = pIdx + 1
            val isFirst = pageNum == 1
            val isLast = pageNum == totalPages
            val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNum).create())
            val canvas = page.canvas

            var y: Float
            if (isFirst) {
                if (prefs.logoPath.isNotBlank() && File(prefs.logoPath).exists()) {
                    drawBitmapFit(canvas, prefs.logoPath, 24f, 26f, 120f, 76f)
                } else if (prefs.companyName.isNotBlank()) {
                    val compPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.rgb(16, 24, 32); textSize = 14f
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    }
                    canvas.drawText(prefs.companyName, 24f, 52f, compPaint)
                }

                canvas.drawText("RELEVE DE FRAIS", 370f, 62f, titlePaint)

                val bx = 274f
                var by = 112f
                for ((k, v) in listOf("NOM" to prefs.fullName, "AVANCE N°" to advance.ref, "MONTANT" to "${fmtNum(advance.amount)} DH")) {
                    canvas.drawRect(bx, by, bx + 68f, by + 16f, stroke)
                    canvas.drawRect(bx + 68f, by, bx + 192f, by + 16f, stroke)
                    canvas.drawText(k, bx + 4f, by + 11f, boldPaint)
                    canvas.drawText(v, bx + 130f, by + 11f, textCenterPaint)
                    by += 16f
                }
                y = drawTableHeader(canvas, 186f)
            } else {
                y = drawTableHeader(canvas, 40f)
            }

            for (values in pageRows) {
                val motifLines = wrapText(values[7], textPaint, 135f)
                val rowH = maxOf(16f, 6f + motifLines.size * 10.5f)
                var x = LEFT_X
                cols.forEachIndexed { idx, (_, w) ->
                    canvas.drawRect(x, y, x + w, y + rowH, stroke)
                    if (idx == 7) {
                        motifLines.forEachIndexed { lIdx, line ->
                            canvas.drawText(line, x + 4f, y + 11f + lIdx * 10.5f, textPaint)
                        }
                    } else if (values[idx].isNotEmpty()) {
                        canvas.drawText(values[idx], x + w / 2f, y + 11f, textCenterPaint)
                    }
                    x += w
                }
                y += rowH
            }

            val gridEndY = if (isLast) TABLE_BOTTOM_Y else 790f
            drawExtendedGridColumns(canvas, y, gridEndY)

            if (isLast) {
                val subY = TABLE_BOTTOM_Y
                val labelW = 136f // DATE + CLIENT
                canvas.drawRect(LEFT_X, subY, LEFT_X + labelW, subY + 18f, stroke)
                canvas.drawText("Sous- Total", LEFT_X + labelW / 2f, subY + 12f, boldCenterPaint)

                var tx = LEFT_X + labelW
                val subTotals = listOf(totHotel to 52f, totRepas to 52f, totPeage to 65f, totCarbu to 55f, totAutres to 52f)
                for ((v, w) in subTotals) {
                    canvas.drawRect(tx, subY, tx + w, subY + 18f, stroke)
                    canvas.drawText("${fmtNum(v)} DH", tx + w / 2f, subY + 12f, boldCenterPaint)
                    tx += w
                }

                val totY = subY + 18f
                val amountsW = 276f // HOTEL..AUTRES
                canvas.drawRect(LEFT_X, totY, LEFT_X + labelW, totY + 20f, stroke)
                canvas.drawText("TOTAL", LEFT_X + labelW / 2f, totY + 13.5f, boldCenterPaint)
                canvas.drawRect(LEFT_X + labelW, totY, LEFT_X + labelW + amountsW, totY + 20f, stroke)
                val grandPaint = Paint(boldCenterPaint).apply { textSize = 10.5f }
                canvas.drawText("${fmtNum(grandTotal)} DH", LEFT_X + labelW + amountsW / 2f, totY + 13.5f, grandPaint)

                // Centered single Signature only
                val sigY = totY + 34f
                val sigLabel = Paint(textPaint).apply { textSize = 9.5f; textAlign = Paint.Align.CENTER }
                canvas.drawText("Signature", PAGE_W / 2f, sigY, sigLabel)
                drawBitmapFit(canvas, prefs.signaturePath, (PAGE_W - 120f) / 2f, sigY + 6f, 120f, 52f)
            }

            canvas.drawText("Page $pageNum / $totalPages", 575f, 822f, pagePaint)
            doc.finishPage(page)
        }

        val out = outputFile(context, "Releve-de-frais-${advance.ref}.pdf")
        FileOutputStream(out).use { doc.writeTo(it) }
        doc.close()
        return out
    }

    fun generateBilanPdf(
        context: Context,
        title: String,
        rows: List<Pair<String, Double>>,
        total: Double,
        prefs: UserPrefs
    ): File {
        val doc = PdfDocument()
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNum).create())
        var canvas = page.canvas

        val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK; textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textSize = 10f }
        val boldPaint = Paint(textPaint).apply { typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        val stroke = Paint().apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 0.6f }

        if (prefs.logoPath.isNotBlank() && File(prefs.logoPath).exists()) {
            drawBitmapFit(canvas, prefs.logoPath, 24f, 24f, 100f, 60f)
        } else if (prefs.companyName.isNotBlank()) {
            canvas.drawText(prefs.companyName, 24f, 44f, boldPaint)
        }
        canvas.drawText(title, 200f, 54f, headPaint)
        canvas.drawText("Nom : ${prefs.fullName}", 200f, 74f, textPaint)

        var y = 110f
        for ((label, amount) in rows) {
            if (y + 20f > 790f) {
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNum).create())
                canvas = page.canvas
                y = 44f
            }
            canvas.drawRect(30f, y, 420f, y + 20f, stroke)
            canvas.drawRect(420f, y, 565f, y + 20f, stroke)
            canvas.drawText(label, 38f, y + 14f, textPaint)
            canvas.drawText("${fmtNum(amount)} DH", 428f, y + 14f, boldPaint)
            y += 20f
        }
        if (y + 26f > 790f) {
            doc.finishPage(page)
            pageNum++
            page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNum).create())
            canvas = page.canvas
            y = 44f
        }
        canvas.drawRect(30f, y, 420f, y + 24f, stroke)
        canvas.drawRect(420f, y, 565f, y + 24f, stroke)
        canvas.drawText("TOTAL NET", 38f, y + 16f, boldPaint)
        canvas.drawText("${fmtNum(total)} DH", 428f, y + 16f, boldPaint)

        doc.finishPage(page)
        val out = outputFile(context, "Bilan-BM-BALANCE.pdf")
        FileOutputStream(out).use { doc.writeTo(it) }
        doc.close()
        return out
    }

    fun generateJustificatifsPdf(
        context: Context,
        advance: AdvanceEntity,
        expenses: List<ExpenseEntity>,
        categoryLabels: Map<String, String> = emptyMap()
    ): File {
        val withPhotos = expenses.filter {
            it.deletedAt == null && it.hasTicket && !it.receiptPhotoPath.isNullOrBlank() && File(it.receiptPhotoPath).exists()
        }.sortedBy { it.dateIso }
        val doc = PdfDocument()
        val cellW = 260f; val cellH = 330f; val perPage = 4
        val pages = maxOf(1, (withPhotos.size + perPage - 1) / perPage)
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK; textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val captionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK; textSize = 9.5f; textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subCaptionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY; textSize = 8f; textAlign = Paint.Align.CENTER
        }
        val pagePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY; textSize = 8f; textAlign = Paint.Align.RIGHT
        }
        for (p in 0 until pages) {
            val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, p + 1).create())
            val canvas = page.canvas
            canvas.drawColor(Color.WHITE) // Pure white frameless A4 grid
            canvas.drawText("Justificatifs · Avance #${advance.ref}", 25f, 24f, titlePaint)
            withPhotos.drop(p * perPage).take(perPage).forEachIndexed { idx, e ->
                val cx = 25f + (idx % 2) * (cellW + 25f)
                val cy = 40f + (idx / 2) * (cellH + 26f)
                drawBitmapFit(canvas, e.receiptPhotoPath, cx, cy, cellW, cellH - 34f)
                val catLabel = categoryLabels[e.categoryKey] ?: e.categoryKey
                canvas.drawText("${fmtDmy(e.dateIso)} · $catLabel · ${fmtNum(e.amount)} DH", cx + cellW / 2f, cy + cellH - 18f, captionPaint)
                val extra = listOf(e.clientName, e.motif).filter { it.isNotBlank() }.joinToString(" · ")
                if (extra.isNotBlank()) {
                    canvas.drawText(extra.take(44), cx + cellW / 2f, cy + cellH - 6f, subCaptionPaint)
                }
            }
            canvas.drawText("Page ${p + 1} / $pages", 570f, 824f, pagePaint)
            doc.finishPage(page)
        }
        val out = outputFile(context, "Justificatifs-${advance.ref}.pdf")
        FileOutputStream(out).use { doc.writeTo(it) }
        doc.close()
        return out
    }

    private fun csvCell(raw: String): String {
        val cleaned = raw.replace('\r', ' ').replace('\n', ' ')
        val guarded = if (cleaned.isNotEmpty() && cleaned[0] in charArrayOf('=', '+', '-', '@')) "'$cleaned" else cleaned
        return "\"${guarded.replace("\"", "\"\"")}\""
    }

    fun exportCsv(
        context: Context,
        advances: List<AdvanceEntity>,
        expenses: List<ExpenseEntity>,
        categoryLabels: Map<String, String> = emptyMap(),
        settledOnly: Boolean = false
    ): File {
        val filteredAdvances = if (settledOnly) advances.filter { it.status == "closed" } else advances
        val advMap = filteredAdvances.associate { it.id to it.ref }
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "BM-BALANCE-depenses.csv")
        val sb = StringBuilder("\uFEFFDate;Avance;Catégorie;Client;Motif;Montant DH;Ticket\n")
        for (e in expenses.filter { it.deletedAt == null && advMap.containsKey(it.advanceId) }.sortedByDescending { it.dateIso }) {
            val catLabel = categoryLabels[e.categoryKey] ?: e.categoryKey
            sb.append(
                listOf(
                    csvCell(fmtDmy(e.dateIso)),
                    csvCell(advMap[e.advanceId] ?: ""),
                    csvCell(catLabel),
                    csvCell(e.clientName),
                    csvCell(e.motif),
                    csvCell(fmtNum(e.amount)),
                    csvCell(if (e.hasTicket) "OK" else "Manquant")
                ).joinToString(";")
            ).append('\n')
        }
        file.writeText(sb.toString(), Charsets.UTF_8)
        return file
    }
}
