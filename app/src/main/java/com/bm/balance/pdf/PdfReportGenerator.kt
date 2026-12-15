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

    fun generateReleveDeFrais(
        context: Context,
        advance: AdvanceEntity,
        expenses: List<ExpenseEntity>,
        restitutions: List<SettlementTxEntity>,
        prefs: UserPrefs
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
        val headerFill = Paint().apply { color = Color.rgb(178, 178, 178); style = Paint.Style.FILL }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK; textSize = 17f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK; textSize = 9f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textSize = 8f }

        val cols = listOf(
            "DATE" to 58f, "CLIENT" to 78f, "HOTEL" to 52f, "REPAS" to 52f,
            "PEAGE/PARC" to 65f, "CARBU." to 55f, "AUTRES" to 52f, "MOTIF" to 143f
        )

        fun drawTableHeader(canvas: Canvas, startY: Float): Float {
            var hx = LEFT_X
            for ((label, w) in cols) {
                canvas.drawRect(hx, startY, hx + w, startY + 16f, headerFill)
                canvas.drawRect(hx, startY, hx + w, startY + 16f, stroke)
                val lp = Paint(boldPaint).apply { textSize = 7.5f; textAlign = Paint.Align.CENTER }
                canvas.drawText(label, hx + w / 2f, startY + 11f, lp)
                hx += w
            }
            return startY + 16f
        }

        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNum).create())
        var canvas = page.canvas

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
            canvas.drawText(v, bx + 72f, by + 11f, textPaint)
            by += 16f
        }

        var y = drawTableHeader(canvas, 186f)
        val rowH = 15f

        fun ensureSpace(needed: Float) {
            if (y + needed > 790f) {
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNum).create())
                canvas = page.canvas
                y = drawTableHeader(canvas, 40f)
            }
        }

        for (e in activeExpenses) {
            ensureSpace(rowH)
            val values = listOf(
                fmtDmy(e.dateIso),
                e.clientName.take(15),
                if (e.categoryKey == "hotel") fmtNum(e.amount) else "",
                if (e.categoryKey == "repas") fmtNum(e.amount) else "",
                if (e.categoryKey == "peage") fmtNum(e.amount) else "",
                if (e.categoryKey == "carbu") fmtNum(e.amount) else "",
                if (e.categoryKey !in listOf("hotel", "repas", "peage", "carbu")) fmtNum(e.amount) else "",
                e.motif.take(30)
            )
            var x = LEFT_X
            cols.forEachIndexed { idx, (_, w) ->
                canvas.drawRect(x, y, x + w, y + rowH, stroke)
                canvas.drawText(values[idx], x + 3f, y + 10.5f, textPaint)
                x += w
            }
            y += rowH
        }

        for (r in activeRestitutions) {
            ensureSpace(rowH)
            val values = listOf(fmtDmy(r.dateIso), "", "", "", "", "", fmtNum(r.amount), "Rendu (${r.mode})".take(30))
            var x = LEFT_X
            cols.forEachIndexed { idx, (_, w) ->
                canvas.drawRect(x, y, x + w, y + rowH, stroke)
                canvas.drawText(values[idx], x + 3f, y + 10.5f, textPaint)
                x += w
            }
            y += rowH
        }

        // Ensure enough room for Sous-Total + TOTAL + centered Signature
        if (y + 150f > 810f) {
            doc.finishPage(page)
            pageNum++
            page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNum).create())
            canvas = page.canvas
            y = 48f
        }

        canvas.drawRect(LEFT_X, y, LEFT_X + 136f, y + 16f, stroke)
        canvas.drawText("Sous-Total", LEFT_X + 6f, y + 11f, boldPaint)
        var tx = LEFT_X + 136f
        for ((v, w) in listOf(totHotel to 52f, totRepas to 52f, totPeage to 65f, totCarbu to 55f, totAutres to 52f)) {
            canvas.drawRect(tx, y, tx + w, y + 16f, stroke)
            canvas.drawText("${fmtNum(v)} DH", tx + 3f, y + 11f, textPaint)
            tx += w
        }
        canvas.drawRect(tx, y, tx + 143f, y + 16f, stroke)
        y += 16f

        canvas.drawRect(LEFT_X, y, LEFT_X + 136f, y + 18f, stroke)
        canvas.drawText("TOTAL", LEFT_X + 6f, y + 12f, boldPaint)
        canvas.drawRect(LEFT_X + 136f, y, LEFT_X + TABLE_W, y + 18f, stroke)
        canvas.drawText("${fmtNum(grandTotal)} DH", LEFT_X + 144f, y + 12f, boldPaint)

        // Centered single Signature only
        val sigY = y + 48f
        val sigLabel = Paint(textPaint).apply { textSize = 9.5f; textAlign = Paint.Align.CENTER }
        canvas.drawText("Signature", PAGE_W / 2f, sigY, sigLabel)
        drawBitmapFit(canvas, prefs.signaturePath, (PAGE_W - 120f) / 2f, sigY + 8f, 120f, 56f)

        doc.finishPage(page)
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

        canvas.drawText(title, 24f, 108f, headPaint)
        if (prefs.fullName.isNotBlank()) canvas.drawText("Nom : ${prefs.fullName}", 24f, 126f, textPaint)

        var y = 152f
        val amtPaint = Paint(boldPaint).apply { textAlign = Paint.Align.RIGHT }
        for ((label, amount) in rows) {
            if (y + 22f > 790f) {
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNum).create())
                canvas = page.canvas
                y = 44f
            }
            canvas.drawRect(24f, y, 571f, y + 22f, stroke)
            canvas.drawText(label, 32f, y + 15f, textPaint)
            canvas.drawText("${fmtNum(amount)} DH", 563f, y + 15f, amtPaint)
            y += 22f
        }

        if (y + 140f > 810f) {
            doc.finishPage(page)
            pageNum++
            page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNum).create())
            canvas = page.canvas
            y = 48f
        }

        y += 8f
        canvas.drawText("TOTAL : ${fmtNum(total)} DH", 24f, y + 16f, headPaint)

        // Centered single Signature only
        val sigY = y + 54f
        val sigLabel = Paint(textPaint).apply { textSize = 9.5f; textAlign = Paint.Align.CENTER }
        canvas.drawText("Signature", PAGE_W / 2f, sigY, sigLabel)
        drawBitmapFit(canvas, prefs.signaturePath, (PAGE_W - 120f) / 2f, sigY + 8f, 120f, 56f)

        doc.finishPage(page)
        val out = outputFile(context, "BM-BALANCE-bilan.pdf")
        FileOutputStream(out).use { doc.writeTo(it) }
        doc.close()
        return out
    }

    fun generateJustificatifsPdf(context: Context, advance: AdvanceEntity, expenses: List<ExpenseEntity>): File {
        val withPhotos = expenses.filter {
            it.deletedAt == null && it.hasTicket && !it.receiptPhotoPath.isNullOrBlank() && File(it.receiptPhotoPath).exists()
        }
        val doc = PdfDocument()
        val cellW = 260f; val cellH = 340f; val perPage = 4
        val pages = maxOf(1, (withPhotos.size + perPage - 1) / perPage)
        val captionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK; textSize = 10f; textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        for (p in 0 until pages) {
            val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, p + 1).create())
            val canvas = page.canvas
            canvas.drawColor(Color.WHITE) // Pure white frameless A4 grid
            withPhotos.drop(p * perPage).take(perPage).forEachIndexed { idx, e ->
                val cx = 25f + (idx % 2) * (cellW + 25f)
                val cy = 36f + (idx / 2) * (cellH + 30f)
                drawBitmapFit(canvas, e.receiptPhotoPath, cx, cy, cellW, cellH - 22f)
                canvas.drawText("${fmtDmy(e.dateIso)} · ${fmtNum(e.amount)} DH", cx + cellW / 2f, cy + cellH - 6f, captionPaint)
            }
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
