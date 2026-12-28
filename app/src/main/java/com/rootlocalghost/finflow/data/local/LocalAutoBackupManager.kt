package com.rootlocalghost.finflow.data.local

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Creates automatic local-only SQLite backups inside app-private storage.
 * Old backups are removed automatically to save disk space.
 */
object LocalAutoBackupManager {

    private const val BACKUP_DIR_NAME = "auto_backups"
    private const val BACKUP_PREFIX = "finflow_auto_"
    private const val BACKUP_SUFFIX = ".db"
    private const val MAX_BACKUPS_TO_KEEP = 7
    private const val MIN_BACKUP_INTERVAL_MS = 5 * 60 * 1000L

    private val mutex = Mutex()

    @Volatile
    private var lastBackupAtMs: Long = 0L

    fun getBackupDirectory(context: Context): File {
        return File(context.applicationContext.filesDir, BACKUP_DIR_NAME).apply {
            if (!exists()) mkdirs()
        }
    }

    /**
     * Writes a checkpointed SQLite snapshot if the cooldown window has elapsed.
     * Deletes older snapshots beyond [MAX_BACKUPS_TO_KEEP].
     */
    suspend fun createAutoBackupIfDue(
        context: Context,
        force: Boolean = false
    ): Result<File?> = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                val now = System.currentTimeMillis()
                if (!force && lastBackupAtMs > 0L && (now - lastBackupAtMs) < MIN_BACKUP_INTERVAL_MS) {
                    return@runCatching null
                }

                val appContext = context.applicationContext
                val dbFile = FinFlowDatabase.getDatabaseFile(appContext)
                if (!dbFile.exists() || dbFile.length() == 0L) {
                    return@runCatching null
                }

                // Flush WAL frames so the copied database file is consistent.
                FinFlowDatabase.getInstance(appContext).checkpointWal()

                val backupDir = getBackupDirectory(appContext)
                val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date(now))
                val targetFile = File(backupDir, "$BACKUP_PREFIX$stamp$BACKUP_SUFFIX")
                val tempFile = File(backupDir, "$BACKUP_PREFIX$stamp.tmp")

                dbFile.copyTo(tempFile, overwrite = true)
                if (tempFile.exists()) {
                    if (targetFile.exists()) targetFile.delete()
                    val renamed = tempFile.renameTo(targetFile)
                    if (!renamed) {
                        tempFile.copyTo(targetFile, overwrite = true)
                        tempFile.delete()
                    }
                }

                lastBackupAtMs = now
                pruneOldBackups(backupDir)
                targetFile
            }
        }
    }

    fun listBackups(context: Context): List<File> {
        val dir = getBackupDirectory(context)
        return dir.listFiles { file ->
            file.isFile && file.name.startsWith(BACKUP_PREFIX) && file.name.endsWith(BACKUP_SUFFIX)
        }?.sortedByDescending { it.lastModified() } ?: emptyList()
    }

    fun getTotalBackupSizeBytes(context: Context): Long {
        return listBackups(context).sumOf { it.length() }
    }

    private fun pruneOldBackups(backupDir: File) {
        // Delete stale temporary files left by interrupted writes.
        backupDir.listFiles { file ->
            file.isFile && file.name.endsWith(".tmp")
        }?.forEach { it.delete() }

        val backups = backupDir.listFiles { file ->
            file.isFile && file.name.startsWith(BACKUP_PREFIX) && file.name.endsWith(BACKUP_SUFFIX)
        }?.sortedByDescending { it.lastModified() } ?: return

        if (backups.size > MAX_BACKUPS_TO_KEEP) {
            backups.drop(MAX_BACKUPS_TO_KEEP).forEach { oldFile ->
                oldFile.delete()
            }
        }
    }
}
