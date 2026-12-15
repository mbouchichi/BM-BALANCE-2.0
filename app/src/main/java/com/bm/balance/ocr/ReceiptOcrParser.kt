package com.bm.balance.ocr

import java.text.Normalizer
import java.util.Locale

data class ParsedReceipt(
    val amount: Double? = null,
    val dateIso: String? = null,
    val categoryKey: String = "autres",
    val motif: String = ""
)

object ReceiptOcrParser {
    private val PRIORITY_KEYWORDS = listOf(
        "NET A PAYER", "TOTAL TTC", "MONTANT TTC", "TOTAL GENERAL",
        "DINEIN TOTAL", "A PAYER", "TOTAL", "MONTANT"
    )
    private val IGNORE_KEYWORDS = listOf(
        "SOUS-TOTAL", "SOUS TOTAL", "MONTANT HT", "TOTAL HT",
        "TVA", "RENDU", "CHANGE", "REMISE"
    )
    private val AMOUNT_REGEX = Regex("(\\d{1,6}(?:[\\s.]\\d{3})*(?:[.,]\\d{1,2})|\\d+[.,]\\d{2})")
    private val DATE_REGEX = Regex("(\\d{2})[/.-](\\d{2})[/.-](\\d{2,4})")

    private fun normalize(input: String): String {
        val nfd = Normalizer.normalize(input, Normalizer.Form.NFD)
        return nfd.replace(Regex("\\p{M}+"), "").uppercase(Locale.ROOT)
    }

    private fun parseAmount(raw: String): Double? {
        var s = raw.replace(" ", "").trim()
        val lastDot = s.lastIndexOf('.')
        val lastComma = s.lastIndexOf(',')
        val decIdx = maxOf(lastDot, lastComma)
        s = if (decIdx >= 0 && s.length - decIdx - 1 in 1..2) {
            val intPart = s.substring(0, decIdx).replace(".", "").replace(",", "")
            val decPart = s.substring(decIdx + 1)
            "$intPart.$decPart"
        } else {
            s.replace(".", "").replace(",", "")
        }
        return s.toDoubleOrNull()
    }

    fun parse(rawText: String): ParsedReceipt {
        val lines = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        var detectedAmount: Double? = null

        outer@ for (kw in PRIORITY_KEYWORDS) {
            for (line in lines.asReversed()) {
                val norm = normalize(line)
                if (IGNORE_KEYWORDS.any { norm.contains(it) }) continue
                if (norm.contains(kw)) {
                    val matches = AMOUNT_REGEX.findAll(line).toList()
                    if (matches.isNotEmpty()) {
                        val parsed = parseAmount(matches.last().value)
                        if (parsed != null && parsed > 0.0 && parsed < 500_000.0) {
                            detectedAmount = parsed
                            break@outer
                        }
                    }
                }
            }
        }

        if (detectedAmount == null) {
            val all = lines.flatMap { line ->
                val norm = normalize(line)
                if (IGNORE_KEYWORDS.any { norm.contains(it) }) emptyList()
                else AMOUNT_REGEX.findAll(line).mapNotNull { parseAmount(it.value) }.toList()
            }.filter { it > 0.0 && it < 500_000.0 }
            detectedAmount = all.maxOrNull()
        }

        var detectedDate: String? = null
        for (line in lines) {
            val m = DATE_REGEX.find(line) ?: continue
            val dd = m.groupValues[1].toIntOrNull() ?: continue
            val mm = m.groupValues[2].toIntOrNull() ?: continue
            val yyRaw = m.groupValues[3]
            val yyyy = if (yyRaw.length == 2) 2000 + yyRaw.toInt() else yyRaw.toInt()
            if (dd in 1..31 && mm in 1..12 && yyyy in 2020..2035) {
                detectedDate = String.format(Locale.US, "%04d-%02d-%02d", yyyy, mm, dd)
                break
            }
        }

        // Strict Moroccan category order with word boundaries: Hôtel -> Péage/Parc -> Repas -> Carbu -> Autres
        val fullNorm = normalize(rawText)
        val categoryKey = when {
            Regex("\\b(HOTEL|IBIS|RIAD|NUIT|HEBERGEMENT|CHAMBRE|ROOM)\\b").containsMatchIn(fullNorm) -> "hotel"
            Regex("\\b(ADM|AUTOROUTE|PEAGE|PARKING|PARC)\\b").containsMatchIn(fullNorm) -> "peage"
            Regex("\\b(CAFE|RESTAURANT|RESTO|SNACK|BURGER|TACOS|PIZZA|REPAS|DEJEUNER|DINER|PAUL|POMME|BOISSON|SODA|JUS)\\b").containsMatchIn(fullNorm) -> "repas"
            Regex("\\b(AFRIQUIA|SHELL|TOTALENERGIES|WINXO|PETROM|OLA|GASOIL|ESSENCE|CARBURANT|DIESEL)\\b").containsMatchIn(fullNorm) -> "carbu"
            else -> "autres"
        }

        val firstTitle = lines.firstOrNull { it.length in 3..38 } ?: ""
        return ParsedReceipt(detectedAmount, detectedDate, categoryKey, firstTitle)
    }

    fun suggestCategoryIcon(name: String): String {
        val s = Normalizer.normalize(name, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .lowercase(Locale.ROOT)
        if (s.isBlank()) return "🏷️"
        return when {
            Regex("\\b(piece|detache|rechange|pignon|roulement|moteur|mecani|compresseur|filtre|joint|courroie|valve)\\b").containsMatchIn(s) -> "⚙️"
            Regex("\\b(carbu|gasoil|essence|diesel|station|shell|afriquia|totalenergies|plein)\\b").containsMatchIn(s) -> "⛽"
            Regex("\\b(peage|parc|parking|autoroute|adm|vignette)\\b").containsMatchIn(s) -> "🅿️"
            Regex("\\b(hotel|nuit|heberg|riad|appart|logement|ibis)\\b").containsMatchIn(s) -> "🏨"
            Regex("\\b(repas|dejeuner|diner|resto|restaurant|snack|sandwich|food)\\b").containsMatchIn(s) -> "🍽️"
            Regex("\\b(cafe|the|petit dej|boulanger|patiss|boisson|eau)\\b").containsMatchIn(s) -> "☕"
            Regex("\\b(avion|vol|billet|aeroport|ram)\\b").containsMatchIn(s) -> "✈️"
            Regex("\\b(train|oncf|tgv|boraq)\\b").containsMatchIn(s) -> "🚄"
            Regex("\\b(transport|voiture|auto|location|trajet|route|kilom|deplac)\\b").containsMatchIn(s) -> "🚗"
            Regex("\\b(lavage|vidange|entretien|repar|pneu|garage)\\b").containsMatchIn(s) -> "🧼"
            Regex("\\b(outil|materiel|brico|quincail|chantier|equip|fournitur)\\b").containsMatchIn(s) -> "🔧"
            Regex("\\b(tel|telephone|recharge|sim|internet|wifi|forfait|data|orange|inwi|iam)\\b").containsMatchIn(s) -> "📱"
            Regex("\\b(colis|envoi|livrais|courrier|poste|amana|fret)\\b").containsMatchIn(s) -> "📦"
            Regex("\\b(sante|pharma|medecin|medic|clinique|soin)\\b").containsMatchIn(s) -> "💊"
            Regex("\\b(bureau|papier|imprim|copie|stylo|admin|banque|frais|taxe|timbre)\\b").containsMatchIn(s) -> "🧾"
            else -> "🏷️"
        }
    }

    val QUICK_ICONS = listOf(
        "🚗", "⚙️", "✈️", "⛽", "🅿️", "🏨", "🍽️",
        "☕", "🔧", "📱", "🧾", "📦", "💊", "🧼"
    )
}
