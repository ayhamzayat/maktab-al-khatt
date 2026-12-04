package com.maktab.alkhatt.ui.backup

import com.maktab.alkhatt.ui.theme.info
import com.maktab.alkhatt.ui.theme.success
import com.maktab.alkhatt.ui.theme.warning
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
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

    val exporting by viewModel.exporting.collectAsState(initial = false)
    val importing by viewModel.importing.collectAsState(initial = false)
    val showReminder by viewModel.showReminder.collectAsState(initial = false)
    val backupHistory by viewModel.backupHistory.collectAsState(initial = emptyList())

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
                        Spacer(Modifier.size(12.dp))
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
                    Spacer(Modifier.size(8.dp))
                    Text("إنشاء ملف نسخة احتياطية يحتوي على جميع بيانات التطبيق (قاعدة البيانات، الإعدادات، العمليات).", fontSize = 14.sp, color = MaktabTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.size(16.dp))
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
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaktabTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                        } else {
                            Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.FileDownload, contentDescription = "", tint = MaktabTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.size(8.dp))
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
                    Spacer(Modifier.size(8.dp))
                    Text("تحذير: الاستيراد سيستبدل جميع البيانات الحالية ولا يمكن التراجع.", fontSize = 14.sp, color = MaktabTheme.colorScheme.error)
                    Spacer(Modifier.size(16.dp))
                    OutlinedButton(
                        onClick = { showingImportPicker = true },
                        enabled = !importing,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FileUpload, contentDescription = "", modifier = Modifier.size(20.dp))
                            Spacer(Modifier.size(8.dp))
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
                    Spacer(Modifier.size(8.dp))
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
            Spacer(Modifier.size(12.dp))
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