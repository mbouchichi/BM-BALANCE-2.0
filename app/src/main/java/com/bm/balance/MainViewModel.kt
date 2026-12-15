package com.bm.balance

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bm.balance.backup.BackupManager
import com.bm.balance.data.AdvanceEntity
import com.bm.balance.data.AppDatabase
import com.bm.balance.data.CategoryEntity
import com.bm.balance.data.ClientEntity
import com.bm.balance.data.ExpenseEntity
import com.bm.balance.data.PrefsStore
import com.bm.balance.data.SettlementTxEntity
import com.bm.balance.data.UserPrefs
import com.bm.balance.drive.GoogleDriveManager
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.TimeUnit

data class AdvanceStats(
    val spent: Double,
    val restituted: Double,
    val reimbursed: Double,
    val rest: Double,
    val missingTickets: Int,
    val count: Int,
    val pctSpent: Float
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    val db = AppDatabase.getInstance(application)
    val prefsStore = PrefsStore(application)

    val advances: StateFlow<List<AdvanceEntity>> = db.advanceDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val expenses: StateFlow<List<ExpenseEntity>> = db.expenseDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val settlements: StateFlow<List<SettlementTxEntity>> = db.settlementDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val categories: StateFlow<List<CategoryEntity>> = db.categoryDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppDatabase.DEFAULT_CATEGORIES)

    val clients: StateFlow<List<ClientEntity>> = db.clientDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Single source of truth: null until DataStore emits real persisted prefs (eliminates welcome popup race!)
    val prefsState: StateFlow<UserPrefs?> = prefsStore.prefsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _dataReady = MutableStateFlow(false)
    val dataReady: StateFlow<Boolean> = _dataReady.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    companion object {
        val CARD_THEMES = listOf("sapphire", "titanium", "amethyst", "bronze")
    }

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val cutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(15)
            // Delete orphaned photo files before purging old trash rows
            db.expenseDao().getAll()
                .filter { it.deletedAt != null && it.deletedAt < cutoff }
                .forEach { deleteFileQuietly(it.receiptPhotoPath) }
            db.expenseDao().purgeOldTrash(cutoff)

            // Clean stale temporary cache files (>24h)
            val cacheCutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(1)
            val ctx = getApplication<Application>()
            listOf("pdfs", "exports", "camera").forEach { sub ->
                File(ctx.cacheDir, sub).listFiles()?.forEach { f ->
                    if (f.lastModified() < cacheCutoff) f.delete()
                }
            }

            if (db.categoryDao().getAll().isEmpty()) {
                db.categoryDao().insertAll(AppDatabase.DEFAULT_CATEGORIES)
            }
            // Preload initial snapshot so UI never flashes an empty screen on launch
            db.advanceDao().getAll()
            db.expenseDao().getAll()
            db.settlementDao().getAll()
            _dataReady.value = true
        }
    }

    private fun deleteFileQuietly(path: String?) {
        if (!path.isNullOrBlank()) {
            runCatching { File(path).takeIf { it.exists() }?.delete() }
        }
    }

    fun showToast(msg: String) { _toastMessage.value = msg }
    fun clearToast() { _toastMessage.value = null }

    fun todayIso(): String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

    fun nextCardTheme(): String = CARD_THEMES[advances.value.size % CARD_THEMES.size]

    fun refFromDateIso(iso: String): String {
        val parts = iso.split("-")
        return if (parts.size == 3) "${parts[2]}${parts[1]}${parts[0].takeLast(2)}"
        else refFromDateIso(todayIso())
    }

    fun isRefTaken(ref: String, excludeId: Long = -1L): Boolean {
        val norm = ref.trim().uppercase(Locale.ROOT)
        if (norm.isEmpty()) return false
        return advances.value.any { it.id != excludeId && it.ref.trim().uppercase(Locale.ROOT) == norm }
    }

    fun suggestUniqueRef(dateIso: String, excludeId: Long = -1L): String {
        val base = refFromDateIso(dateIso)
        if (!isRefTaken(base, excludeId)) return base
        var i = 2
        while (isRefTaken("$base-$i", excludeId)) i++
        return "$base-$i"
    }

    fun statsFor(advance: AdvanceEntity): AdvanceStats {
        val exps = expenses.value.filter { it.advanceId == advance.id && it.deletedAt == null }
        val txs = settlements.value.filter { it.advanceId == advance.id }
        val spent = exps.sumOf { it.amount }
        val restituted = txs.filter { it.type == "restitution" }.sumOf { it.amount }
        val reimbursed = txs.filter { it.type == "reimbursement" }.sumOf { it.amount }
        val rest = advance.amount - spent - restituted + reimbursed
        val missing = exps.count { !it.hasTicket }
        val pct = if (advance.amount > 0) ((spent / advance.amount).coerceIn(0.0, 1.0)).toFloat() else 0f
        return AdvanceStats(spent, restituted, reimbursed, rest, missing, exps.size, pct)
    }

    fun saveAdvance(advance: AdvanceEntity, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val duplicate = db.advanceDao().findByRefExcluding(advance.ref, advance.id)
                if (duplicate != null) {
                    showToast("Le numéro ${advance.ref} existe déjà.")
                    onDone(false)
                    return@launch
                }
                if (advance.id == 0L) db.advanceDao().insert(advance)
                else db.advanceDao().update(advance)
                showToast(if (advance.id == 0L) "Avance #${advance.ref} ajoutée." else "Avance #${advance.ref} mise à jour.")
                onDone(true)
            }.onFailure {
                showToast("Erreur lors de l'enregistrement de l'avance.")
                onDone(false)
            }
        }
    }

    fun toggleAdvanceStatus(advance: AdvanceEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val next = if (advance.status == "open") "closed" else "open"
            db.advanceDao().update(advance.copy(status = next))
            showToast(if (next == "closed") "Avance #${advance.ref} soldée." else "Avance #${advance.ref} rouverte.")
        }
    }

    fun saveExpense(expense: ExpenseEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            if (expense.clientName.isNotBlank()) {
                db.clientDao().insert(ClientEntity(name = expense.clientName.trim()))
            }
            if (expense.id == 0L) db.expenseDao().insert(expense)
            else db.expenseDao().update(expense)
            showToast(if (expense.id == 0L) "Dépense ajoutée." else "Dépense mise à jour.")
        }
    }

    fun moveToTrash(expense: ExpenseEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            db.expenseDao().update(expense.copy(deletedAt = System.currentTimeMillis()))
            showToast("Mise à la corbeille (15 jours).")
        }
    }

    fun restoreFromTrash(expense: ExpenseEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            db.expenseDao().update(expense.copy(deletedAt = null))
            showToast("Dépense restaurée.")
        }
    }

    fun deletePermanently(expense: ExpenseEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            deleteFileQuietly(expense.receiptPhotoPath)
            db.expenseDao().delete(expense)
            showToast("Supprimée définitivement.")
        }
    }

    fun addSettlement(tx: SettlementTxEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            db.settlementDao().insert(tx)
            showToast("Règlement enregistré.")
        }
    }

    fun deleteSettlement(tx: SettlementTxEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            db.settlementDao().delete(tx)
            showToast("Règlement supprimé.")
        }
    }

    fun upsertCategory(cat: CategoryEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            db.categoryDao().upsert(cat)
            showToast("Catégorie enregistrée.")
        }
    }

    fun deleteCategory(cat: CategoryEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            if (cat.key == "autres") {
                showToast("La catégorie « Autres » ne peut pas être supprimée.")
                return@launch
            }
            val all = db.categoryDao().getAll()
            if (all.none { it.key == "autres" }) {
                db.categoryDao().upsert(CategoryEntity("autres", "Autres", "🏷️", all.size))
            }
            db.expenseDao().reassignCategory(cat.key, "autres")
            db.categoryDao().delete(cat)
            showToast("Catégorie supprimée (dépenses déplacées vers Autres).")
        }
    }

    fun addClient(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            db.clientDao().insert(ClientEntity(name = clean))
            showToast("Client ajouté.")
        }
    }

    fun updateClient(client: ClientEntity, newName: String) {
        val clean = newName.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            db.clientDao().update(client.copy(name = clean))
            showToast("Client mis à jour.")
        }
    }

    fun deleteClient(client: ClientEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            db.clientDao().delete(client)
            showToast("Client supprimé.")
        }
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                BackupManager.exportToUri(getApplication(), db, prefsStore, uri)
            }.onSuccess {
                showToast("Sauvegarde enregistrée sur le téléphone.")
            }.onFailure {
                showToast(it.message ?: "Échec de l'enregistrement.")
            }
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                BackupManager.importFromUri(getApplication(), db, prefsStore, uri)
            }.onSuccess {
                showToast("Sauvegarde restaurée.")
            }.onFailure {
                showToast(it.message ?: "Fichier de sauvegarde invalide.")
            }
        }
    }

    fun uploadBackupToDrive(account: GoogleSignInAccount) {
        viewModelScope.launch(Dispatchers.IO) {
            val ctx = getApplication<Application>()
            val tmp = File(ctx.cacheDir, "drive_backup_tmp.zip")
            runCatching {
                BackupManager.exportToUri(ctx, db, prefsStore, Uri.fromFile(tmp))
                val bytes = tmp.readBytes()
                // Keep Drive payload JSON-compatible if Drive endpoint expects JSON, or upload JSON snapshot
                GoogleDriveManager.uploadBackupJson(ctx, account, String(bytes, Charsets.ISO_8859_1))
            }.onSuccess { res ->
                tmp.delete()
                showToast(res.getOrElse { it.message ?: "Échec sauvegarde Drive." })
            }.onFailure {
                tmp.delete()
                showToast(it.message ?: "Échec sauvegarde Drive.")
            }
        }
    }

    fun restoreBackupFromDrive(account: GoogleSignInAccount) {
        viewModelScope.launch(Dispatchers.IO) {
            val ctx = getApplication<Application>()
            val res = GoogleDriveManager.downloadBackupJson(ctx, account)
            res.onSuccess { raw ->
                val tmp = File(ctx.cacheDir, "drive_restore_tmp.bin")
                runCatching {
                    val bytes = if (raw.trimStart().startsWith("{")) raw.toByteArray(Charsets.UTF_8) else raw.toByteArray(Charsets.ISO_8859_1)
                    tmp.writeBytes(bytes)
                    BackupManager.importFromUri(ctx, db, prefsStore, Uri.fromFile(tmp))
                }.onSuccess {
                    tmp.delete()
                    showToast("Sauvegarde Drive restaurée.")
                }.onFailure {
                    tmp.delete()
                    showToast("Fichier Drive invalide.")
                }
            }.onFailure {
                showToast(it.message ?: "Échec restauration Drive.")
            }
        }
    }
}
