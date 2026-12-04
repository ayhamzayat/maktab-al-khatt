package com.maktab.alkhatt.ui.backup

import kotlinx.coroutines.flow.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maktab.alkhatt.model.BackupHistory
import com.maktab.alkhatt.repository.BackupRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.time.Instant
import java.time.temporal.ChronoUnit
import javax.inject.Inject

class BackupViewModel @Inject constructor(
    private val backupRepository: BackupRepository
) : ViewModel() {

    private val _exporting = MutableStateFlow(false)
    val exporting: Flow<Boolean> = _exporting.asStateFlow()

    private val _importing = MutableStateFlow(false)
    val importing: Flow<Boolean> = _importing.asStateFlow()

    private val _lastExportTime = MutableStateFlow<Instant?>(null)
    val lastExportTime: Flow<Instant?> = _lastExportTime.asStateFlow()

    private val _lastImportTime = MutableStateFlow<Instant?>(null)
    val lastImportTime: Flow<Instant?> = _lastImportTime.asStateFlow()

    private val _backupHistory = MutableStateFlow<List<BackupHistory>>(emptyList())
    val backupHistory: Flow<List<BackupHistory>> = _backupHistory.asStateFlow()

    private val _showReminder = MutableStateFlow(false)
    val showReminder: Flow<Boolean> = _showReminder.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _lastExportTime.value = backupRepository.getLastExportTime()
            _lastImportTime.value = backupRepository.getLastImportTime()
            _backupHistory.value = backupRepository.getRecentBackups(20)
            checkBackupReminder()
        }
    }

    private fun checkBackupReminder() {
        viewModelScope.launch {
            val lastExport = backupRepository.getLastExportTime()
            if (lastExport != null) {
                val daysSince = ChronoUnit.DAYS.between(lastExport, Instant.now())
                _showReminder.value = daysSince >= 7
            } else {
                _showReminder.value = true
            }
        }
    }

    fun exportDatabase(onResult: (kotlin.Result<File>) -> Unit = {}) {
        _exporting.value = true
        viewModelScope.launch {
            val result = backupRepository.exportDatabase()
            _exporting.value = false
            loadData()
            onResult(result)
        }
    }

    fun importDatabase(file: File, onResult: (kotlin.Result<Unit>) -> Unit = {}) {
        _importing.value = true
        viewModelScope.launch {
            val result = backupRepository.importDatabase(file)
            _importing.value = false
            loadData()
            onResult(result)
        }
    }

    fun getBackupDir(): File = backupRepository.getBackupDir()

    sealed class Result<T> {
        data class Success<T>(val value: T) : Result<T>()
        data class Failure<T>(val exception: Exception) : Result<T>()
    }
}