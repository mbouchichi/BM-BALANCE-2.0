package com.bm.balance.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.bm.balance.data.AdvanceEntity
import com.bm.balance.data.AppDatabase
import com.bm.balance.data.CategoryEntity
import com.bm.balance.data.ClientEntity
import com.bm.balance.data.ExpenseEntity
import com.bm.balance.data.PrefsStore
import com.bm.balance.data.SettlementTxEntity
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object BackupManager {

    private fun addFileToZip(zos: ZipOutputStream, filePath: String?, zipPrefix: String): String? {
        if (filePath.isNullOrBlank()) return null
        val f = File(filePath)
        if (!f.exists() || !f.isFile) return null
        val entryName = "$zipPrefix/${f.name}"
        zos.putNextEntry(ZipEntry(entryName))
        f.inputStream().use { it.copyTo(zos) }
        zos.closeEntry()
        return entryName
    }

    suspend fun exportToUri(context: Context, db: AppDatabase, prefsStore: PrefsStore, uri: Uri) {
        val prefs = prefsStore.prefsFlow.first()
        val outStream = context.contentResolver.openOutputStream(uri)
            ?: error("Impossible d'ouvrir le fichier de destination.")

        outStream.use { rawOut ->
            ZipOutputStream(rawOut).use { zos ->
                val logoRel = addFileToZip(zos, prefs.logoPath, "identity")
                val sigRel = addFileToZip(zos, prefs.signaturePath, "identity")
                val addedEntries = mutableSetOf<String>()
                if (logoRel != null) addedEntries.add(logoRel)
                if (sigRel != null) addedEntries.add(sigRel)

                val root = JSONObject().apply {
                    put("app", "BM-BALANCE")
                    put("version", "2.0.0")
                    put("fullName", prefs.fullName)
                    put("companyName", prefs.companyName)
                    if (logoRel != null) put("logoRel", logoRel)
                    if (sigRel != null) put("signatureRel", sigRel)

                    put("advances", JSONArray().apply {
                        db.advanceDao().getAll().forEach { a ->
                            val bonRel = a.bonPhotoPath?.let { path ->
                                val f = File(path)
                                val cand = "bons/${f.name}"
                                if (f.exists() && f.isFile && addedEntries.add(cand)) {
                                    zos.putNextEntry(ZipEntry(cand))
                                    f.inputStream().use { it.copyTo(zos) }
                                    zos.closeEntry()
                                    cand
                                } else if (cand in addedEntries) cand else null
                            }
                            put(JSONObject().apply {
                                put("id", a.id); put("ref", a.ref); put("amount", a.amount)
                                put("dateIso", a.dateIso); put("status", a.status); put("theme", a.theme)
                                if (bonRel != null) put("bonPhotoRel", bonRel)
                            })
                        }
                    })

                    put("expenses", JSONArray().apply {
                        db.expenseDao().getAll().forEach { e ->
                            val recRel = e.receiptPhotoPath?.let { path ->
                                val f = File(path)
                                val cand = "receipts/${f.name}"
                                if (f.exists() && f.isFile && addedEntries.add(cand)) {
                                    zos.putNextEntry(ZipEntry(cand))
                                    f.inputStream().use { it.copyTo(zos) }
                                    zos.closeEntry()
                                    cand
                                } else if (cand in addedEntries) cand else null
                            }
                            put(JSONObject().apply {
                                put("advanceId", e.advanceId); put("dateIso", e.dateIso)
                                put("categoryKey", e.categoryKey); put("amount", e.amount)
                                put("clientName", e.clientName); put("motif", e.motif)
                                put("hasTicket", e.hasTicket)
                                if (e.deletedAt != null) put("deletedAt", e.deletedAt)
                                if (recRel != null) put("receiptPhotoRel", recRel)
                            })
                        }
                    })

                    put("settlements", JSONArray().apply {
                        db.settlementDao().getAll().forEach { t ->
                            put(JSONObject().apply {
                                put("advanceId", t.advanceId); put("type", t.type)
                                put("amount", t.amount); put("dateIso", t.dateIso)
                                put("mode", t.mode); put("notes", t.notes)
                            })
                        }
                    })

                    put("categories", JSONArray().apply {
                        db.categoryDao().getAll().forEach { c ->
                            put(JSONObject().apply {
                                put("key", c.key); put("label", c.label)
                                put("icon", c.icon); put("sortOrder", c.sortOrder)
                            })
                        }
                    })

                    put("clients", JSONArray().apply {
                        db.clientDao().getAll().forEach { put(it.name) }
                    })
                }

                zos.putNextEntry(ZipEntry("backup.json"))
                zos.write(root.toString(2).toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }
        }
    }

    suspend fun importFromUri(context: Context, db: AppDatabase, prefsStore: PrefsStore, uri: Uri) {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: error("Impossible de lire le fichier.")
        if (bytes.isEmpty()) error("Fichier vide.")

        val isZip = bytes.size >= 2 && bytes[0] == 'P'.code.toByte() && bytes[1] == 'K'.code.toByte()
        var jsonText: String? = null
        val restoredFiles = mutableMapOf<String, String>()

        if (isZip) {
            ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    val name = entry.name
                    if (!entry.isDirectory && !name.contains("..")) {
                        if (name == "backup.json") {
                            val baos = ByteArrayOutputStream()
                            zis.copyTo(baos)
                            jsonText = baos.toString(Charsets.UTF_8.name())
                        } else if (name.startsWith("bons/") || name.startsWith("receipts/") || name.startsWith("identity/")) {
                            val target = File(context.filesDir, name)
                            target.parentFile?.mkdirs()
                            target.outputStream().use { out -> zis.copyTo(out) }
                            restoredFiles[name] = target.absolutePath
                        }
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
        } else {
            jsonText = bytes.toString(Charsets.UTF_8)
        }

        val root = JSONObject(jsonText ?: error("backup.json introuvable."))
        if (root.optString("app") != "BM-BALANCE" && !root.has("advances")) {
            error("Format de sauvegarde non reconnu.")
        }

        // Validate & parse all entities BEFORE touching DB or prefs
        val fullName = root.optString("fullName", "")
        val companyName = root.optString("companyName", "")
        val logoRel = root.optString("logoRel", "")
        val sigRel = root.optString("signatureRel", "")

        val cats = mutableListOf<CategoryEntity>()
        root.optJSONArray("categories")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                cats.add(CategoryEntity(o.getString("key"), o.getString("label"), o.getString("icon"), o.optInt("sortOrder", i)))
            }
        }

        val clientNames = mutableListOf<String>()
        root.optJSONArray("clients")?.let { arr ->
            for (i in 0 until arr.length()) clientNames.add(arr.getString(i))
        }

        data class RawAdv(val oldId: Long, val entity: AdvanceEntity)
        val rawAdvs = mutableListOf<RawAdv>()
        root.optJSONArray("advances")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val bonRel = o.optString("bonPhotoRel", "")
                rawAdvs.add(
                    RawAdv(
                        oldId = o.optLong("id", 0L),
                        entity = AdvanceEntity(
                            ref = o.getString("ref"),
                            amount = o.getDouble("amount"),
                            dateIso = o.getString("dateIso"),
                            status = o.optString("status", "open"),
                            theme = o.optString("theme", "sapphire"),
                            bonPhotoPath = restoredFiles[bonRel]
                        )
                    )
                )
            }
        }

        data class RawExp(val oldAdvId: Long, val entity: ExpenseEntity)
        val rawExps = mutableListOf<RawExp>()
        root.optJSONArray("expenses")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val recRel = o.optString("receiptPhotoRel", "")
                val delAt = if (o.has("deletedAt") && !o.isNull("deletedAt")) o.getLong("deletedAt") else null
                rawExps.add(
                    RawExp(
                        oldAdvId = o.getLong("advanceId"),
                        entity = ExpenseEntity(
                            advanceId = 0L,
                            dateIso = o.getString("dateIso"),
                            categoryKey = o.getString("categoryKey"),
                            amount = o.getDouble("amount"),
                            clientName = o.optString("clientName", ""),
                            motif = o.optString("motif", ""),
                            hasTicket = o.optBoolean("hasTicket", true),
                            receiptPhotoPath = restoredFiles[recRel],
                            deletedAt = delAt
                        )
                    )
                )
            }
        }

        data class RawTx(val oldAdvId: Long, val entity: SettlementTxEntity)
        val rawTxs = mutableListOf<RawTx>()
        root.optJSONArray("settlements")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                rawTxs.add(
                    RawTx(
                        oldAdvId = o.getLong("advanceId"),
                        entity = SettlementTxEntity(
                            advanceId = 0L,
                            type = o.getString("type"),
                            amount = o.getDouble("amount"),
                            dateIso = o.getString("dateIso"),
                            mode = o.optString("mode", "Espèces"),
                            notes = o.optString("notes", "")
                        )
                    )
                )
            }
        }

        // Atomic Room transaction: never leaves DB half-written
        db.withTransaction {
            db.clearAllTables()
            cats.forEach { db.categoryDao().upsert(it) }
            clientNames.forEach { db.clientDao().insert(ClientEntity(name = it)) }
            val idMap = mutableMapOf<Long, Long>()
            rawAdvs.forEach { ra ->
                val newId = db.advanceDao().insert(ra.entity)
                if (ra.oldId != 0L) idMap[ra.oldId] = newId
            }
            rawExps.forEach { re ->
                val mappedAdv = idMap[re.oldAdvId] ?: return@forEach
                db.expenseDao().insert(re.entity.copy(advanceId = mappedAdv))
            }
            rawTxs.forEach { rt ->
                val mappedAdv = idMap[rt.oldAdvId] ?: return@forEach
                db.settlementDao().insert(rt.entity.copy(advanceId = mappedAdv))
            }
        }

        prefsStore.saveIdentity(fullName = fullName, companyName = companyName, onboarded = true)
        restoredFiles[logoRel]?.let { prefsStore.setLogoPath(it) }
        restoredFiles[sigRel]?.let { prefsStore.setSignaturePath(it) }
    }
}
