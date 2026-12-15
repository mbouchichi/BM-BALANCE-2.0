package com.bm.balance.drive

import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.GoogleAuthUtil
import com.google.android.gms.auth.UserRecoverableAuthException
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

object GoogleDriveManager {
    private const val DRIVE_FILE_SCOPE = "https://www.googleapis.com/auth/drive.file"
    private const val BACKUP_FILE_NAME = "BM-BALANCE-sauvegarde.json"
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 30_000

    fun buildSignInClient(context: Context): GoogleSignInClient {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestScopes(Scope(DRIVE_FILE_SCOPE))
            .build()
        return GoogleSignIn.getClient(context, gso)
    }

    fun getLastSignedInAccount(context: Context): GoogleSignInAccount? =
        GoogleSignIn.getLastSignedInAccount(context)

    fun extractAccountFromIntent(data: Intent?): GoogleSignInAccount? =
        runCatching { GoogleSignIn.getSignedInAccountFromIntent(data).result }.getOrNull()

    private fun getAccessToken(context: Context, account: GoogleSignInAccount): String {
        val androidAccount = account.account ?: error("Compte Google introuvable.")
        return try {
            GoogleAuthUtil.getToken(context, androidAccount, "oauth2:$DRIVE_FILE_SCOPE")
        } catch (e: UserRecoverableAuthException) {
            error("Autorisation Google Drive expirée. Reconnecte ton compte.")
        } catch (e: Exception) {
            error("Jeton Google Drive indisponible (${e.localizedMessage ?: "erreur OAuth"}). ")
        }
    }

    suspend fun uploadBackupJson(context: Context, account: GoogleSignInAccount, jsonContent: String): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                var token = getAccessToken(context, account)
                var existingId = findBackupFileId(token)
                var code = performUpload(token, existingId, jsonContent)
                if (code == 401) {
                    runCatching { GoogleAuthUtil.clearToken(context, token) }
                    token = getAccessToken(context, account)
                    existingId = findBackupFileId(token)
                    code = performUpload(token, existingId, jsonContent)
                }
                if (code !in 200..299) {
                    error("Erreur Google Drive ($code).")
                }
                "Sauvegarde envoyée sur Google Drive."
            }
        }

    private fun performUpload(token: String, existingId: String?, jsonContent: String): Int {
        val endpoint = if (existingId != null) {
            "https://www.googleapis.com/upload/drive/v3/files/$existingId?uploadType=multipart"
        } else {
            "https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart"
        }
        val boundary = "bm_balance_${System.currentTimeMillis()}"
        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = if (existingId != null) "PATCH" else "POST"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            doOutput = true
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("Content-Type", "multipart/related; boundary=$boundary")
        }
        return try {
            val metadata = JSONObject().apply {
                put("name", BACKUP_FILE_NAME)
                put("mimeType", "application/json")
            }.toString()
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { out ->
                out.write("--$boundary\r\n")
                out.write("Content-Type: application/json; charset=UTF-8\r\n\r\n")
                out.write(metadata)
                out.write("\r\n--$boundary\r\n")
                out.write("Content-Type: application/json; charset=UTF-8\r\n\r\n")
                out.write(jsonContent)
                out.write("\r\n--$boundary--\r\n")
            }
            conn.responseCode
        } finally {
            conn.disconnect()
        }
    }

    suspend fun downloadBackupJson(context: Context, account: GoogleSignInAccount): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                var token = getAccessToken(context, account)
                var fileId = findBackupFileId(token)
                if (fileId == null) {
                    error("Aucune sauvegarde BM-BALANCE trouvée sur Drive.")
                }
                var conn = (URL("https://www.googleapis.com/drive/v3/files/$fileId?alt=media").openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = READ_TIMEOUT_MS
                    setRequestProperty("Authorization", "Bearer $token")
                }
                try {
                    if (conn.responseCode == 401) {
                        conn.disconnect()
                        runCatching { GoogleAuthUtil.clearToken(context, token) }
                        token = getAccessToken(context, account)
                        fileId = findBackupFileId(token) ?: error("Aucune sauvegarde BM-BALANCE trouvée sur Drive.")
                        conn = (URL("https://www.googleapis.com/drive/v3/files/$fileId?alt=media").openConnection() as HttpURLConnection).apply {
                            requestMethod = "GET"
                            connectTimeout = CONNECT_TIMEOUT_MS
                            readTimeout = READ_TIMEOUT_MS
                            setRequestProperty("Authorization", "Bearer $token")
                        }
                    }
                    val code = conn.responseCode
                    if (code !in 200..299) error("Erreur téléchargement Drive ($code)")
                    conn.inputStream.bufferedReader(Charsets.UTF_8).readText()
                } finally {
                    conn.disconnect()
                }
            }
        }

    private fun findBackupFileId(token: String): String? {
        val query = "name='$BACKUP_FILE_NAME' and trashed=false"
        val url = "https://www.googleapis.com/drive/v3/files?q=${java.net.URLEncoder.encode(query, "UTF-8")}&fields=files(id,name)"
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("Authorization", "Bearer $token")
        }
        return try {
            if (conn.responseCode !in 200..299) return null
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).readText()
            val files = JSONObject(body).optJSONArray("files") ?: return null
            if (files.length() > 0) files.getJSONObject(0).optString("id").ifBlank { null } else null
        } finally {
            conn.disconnect()
        }
    }
}
