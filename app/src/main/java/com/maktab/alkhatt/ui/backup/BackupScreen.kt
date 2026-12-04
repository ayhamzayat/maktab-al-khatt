package com.maktab.alkhatt.ui.backup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.spacer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filed.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Info
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maktab.alkhatt.R
import com.maktab.alkhatt.model.BackupHistory
import com.maktab.alkhatt.ui.backup.BackupViewModel.Result
import com.maktab.alkhatt.ui.theme.MaktabTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupScreen(onBack: () -> Unit) {
    val viewModel: BackupViewModel = androidx.lifecycle.viewmodel.compose.viewModel()

    val exporting by viewModel.exporting.observeAsState(initial = false)
    val importing by viewModel.importing.observeAsState(initial = false)
    val showReminder by viewModel.showReminder.observeAsState(initial = false)
    val backupHistory by viewModel.backupHistory.observeAsState(initial = emptyList())

    var showingImportPicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        TopAppBar(
            title = { Text("نسخ احتياطي", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "رجوع")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaktabTheme.colorScheme.primary,
                titleContentColor = MaktabTheme.colorScheme.onPrimary
            )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (showReminder) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = androidx.compose.material3.CardDefaults.cardColors(
                        containerColor = MaktabTheme.colorScheme.warning.copy(alpha = 0.1f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, contentDescription = "", tint = MaktabTheme.colorScheme.warning, modifier = Modifier.size(24.dp))
                        spacer(Modifier.size(12.dp))
                        Text(
                            "تذكير: مرّ 7 أيام منذ آخر نسخة احتياطية. يرجى تصدير نسخة احتياطية لحماية بياناتك.",
                            fontSize = 14.sp,
                            color = MaktabTheme.colorScheme.warning
                        )
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = MaktabTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("تصدير نسخة احتياطية", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    spacer(Modifier.size(8.dp))
                    Text("إنشاء ملف نسخة احتياطية يحتوي على جميع بيانات التطبيق (قاعدة البيانات، الإعدادات، العمليات).", fontSize = 14.sp, color = MaktabTheme.colorScheme.onSurfaceVariant)
                    spacer(Modifier.size(16.dp))
                    Button(
                        onClick = {
                            viewModel.exportDatabase().collect { result ->
                                when (result) {
                                    is Result.Success -> {
                                        // Show success
                                    }
                                    is Result.Failure -> {
                                        // Show error
                                    }
                                }
                            }
                        },
                        enabled = !exporting,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = MaktabTheme.colorScheme.primary)
                    ) {
                        if (exporting) {
                            androidx.compose.material.icons.filled.ProgressIndicator.Default
                        } else {
                            Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.FileDownload, contentDescription = "", tint = MaktabTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp))
                                spacer(Modifier.size(8.dp))
                                Text("تصدير نسخة احتياطية", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = MaktabTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("استيراد نسخة احتياطية", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    spacer(Modifier.size(8.dp))
                    Text("تحذير: الاستيراد سيستبدل جميع البيانات الحالية ولا يمكن التراجع.", fontSize = 14.sp, color = MaktabTheme.colorScheme.error)
                    spacer(Modifier.size(16.dp))
                    OutlinedButton(
                        onClick = { showingImportPicker = true },
                        enabled = !importing,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FileUpload, contentDescription = "", modifier = Modifier.size(20.dp))
                            spacer(Modifier.size(8.dp))
                            Text("اختيار ملف واستيراد", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(1f),
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = MaktabTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("سجل النسخ الاحتياطي", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    spacer(Modifier.size(8.dp))
                    if (backupHistory.isEmpty()) {
                        Text("لا يوجد سجل نسخ احتياطي", fontSize = 14.sp, color = MaktabTheme.colorScheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth().fillMaxHeight(1f).wrapContentSize(Alignment.Center))
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(backupHistory) { backup ->
                                BackupHistoryItem(backup = backup)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BackupHistoryItem(backup: BackupHistory) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaktabTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (backup.type == "export") Icons.Default.FileDownload else Icons.Default.FileUpload,
                contentDescription = "",
                tint = if (backup.type == "export") MaktabTheme.colorScheme.primary else MaktabTheme.colorScheme.secondary,
                modifier = Modifier.size(24.dp)
            )
            spacer(Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(if (backup.type == "export") "تصدير" else "استيراد", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(formatDateTime(backup.createdAt), fontSize = 12.sp, color = MaktabTheme.colorScheme.onSurfaceVariant)
            }
            Text(formatFileSize(backup.fileSize), fontSize = 14.sp, color = MaktabTheme.colorScheme.onSurfaceVariant)
        }
    }
}

fun formatDateTime(instant: Instant): String {
    val localDateTime = java.time.LocalDateTime.ofInstant(instant, ZoneId.systemDefault())
    return DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm").format(localDateTime)
}

fun formatFileSize(bytes: Long): String {
    return when {
        bytes < 1024 -> "$bytes بايت"
        bytes < 1024 * 1024 -> String.format("%.1f KB", bytes / 1024.0)
        bytes < 1024 * 1024 * 1024 -> String.format("%.1f MB", bytes / (1024.0 * 1024))
        else -> String.format("%.1f GB", bytes / (1024.0 * 1024 * 1024))
    }
}