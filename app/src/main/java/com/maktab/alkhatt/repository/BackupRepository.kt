package com.maktab.alkhatt.repository

import kotlinx.coroutines.flow.*
import android.content.Context
import com.maktab.alkhatt.db.MaktabDatabase
import com.maktab.alkhatt.db.dao.BackupHistoryDao
import com.maktab.alkhatt.model.BackupHistory
import com.maktab.alkhatt.utils.FileUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupRepository @Inject constructor(
    private val context: Context,
    private val db: MaktabDatabase,
    private val backupHistoryDao: BackupHistoryDao
) {

    suspend fun exportDatabase(): Result<File> = withContext(Dispatchers.IO) {
        try {
            val sourceFile = File(context.getDatabasePath("maktab_database.db").absolutePath)
            val destDir = File(context.getExternalFilesDir(null), "backups")
            if (!destDir.exists()) destDir.mkdirs()

            val fileName = "maktab_backup_${Instant.now().toEpochMilli()}.db"
            val destFile = File(destDir, fileName)

            FileUtils.copyFile(sourceFile, destFile)

            val backup = BackupHistory(
                filePath = destFile.absolutePath,
                fileSize = destFile.length(),
                type = "export"
            )
            backupHistoryDao.insert(backup)

            Result.success(destFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun importDatabase(file: File): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val destFile = File(context.getDatabasePath("maktab_database.db").absolutePath)
            FileUtils.copyFile(file, destFile)

            val backup = BackupHistory(
                filePath = file.absolutePath,
                fileSize = file.length(),
                type = "import"
            )
            backupHistoryDao.insert(backup)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getRecentBackups(limit: Int = 10): List<BackupHistory> = withContext(Dispatchers.IO) {
        backupHistoryDao.getRecent(limit)
    }

    suspend fun getLastExportTime(): Instant? = withContext(Dispatchers.IO) {
        backupHistoryDao.getLastBackupTime("export")
    }

    suspend fun getLastImportTime(): Instant? = withContext(Dispatchers.IO) {
        backupHistoryDao.getLastBackupTime("import")
    }

    fun getBackupDir(): File = File(context.getExternalFilesDir(null), "backups").apply {
        if (!exists()) mkdirs()
    }
}