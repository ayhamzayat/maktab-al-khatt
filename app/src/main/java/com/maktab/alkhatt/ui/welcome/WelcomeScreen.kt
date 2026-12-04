package com.maktab.alkhatt.ui.welcome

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
import androidx.compose.runtime.livedata.observeAsState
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
import com.maktab.alkhatt.ui.theme.MaktabTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WelcomeScreen(onComplete: () -> Unit) {
    var termsAccepted by remember { mutableStateOf(false) }
    var commissionRate by remember { mutableStateOf("2") }
    val viewModel: WelcomeViewModel = androidx.lifecycle.viewmodel.compose.viewModel()

    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.loadSettings()
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.size(32.dp))

        Text(
            text = "مكتب الخط",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = MaktabTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.size(8.dp))

        Text(
            text = "تطبيق نقطة بيع واتصالات",
            fontSize = 18.sp,
            color = MaktabTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.size(32.dp))

        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "شروط الاستخدام والعمولة",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.size(16.dp))

                Text(
                    text = "نظام العمولة الافتراضي: ${commissionRate}٪ من كل عملية ناجحة\n\n" +
                           "• جميع البيانات مخزنة محلياً على الجهاز فقط\n" +
                           "• لا توجد مزامنة مع خوادم خارجية\n" +
                           "• مسؤولية النسخ الاحتياطي على المستخدم\n" +
                           "• الوضع التجريبي مفعّل افتراضياً (لا ينفذ عمليات حقيقية)\n" +
                           "• للانتقال للوضع الحقيقي: أوقف التجريبي وامنح صلاحية الهاتف",
                    fontSize = 16.sp,
                    color = MaktabTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.size(16.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("نسبة العمولة (%):", fontSize = 16.sp)
                    TextField(
                        value = commissionRate,
                        onValueChange = { commissionRate = it.filter { it.isDigit() }.take(3) },
                        modifier = Modifier.width(100.dp),
                        singleLine = true,
                        keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                    )
                }

                Spacer(Modifier.size(16.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = termsAccepted,
                        onCheckedChange = { termsAccepted = it },
                        colors = androidx.compose.material3.CheckboxDefaults.colors(
                            checkedColor = MaktabTheme.colorScheme.primary
                        )
                    )
                    Text(
                        text = "أوافق على الشروط وأتحمل مسؤولية الاستخدام",
                        fontSize = 16.sp
                    )
                }
            }
        }

        Spacer(Modifier.size(32.dp))

        Button(
            onClick = {
                if (termsAccepted) {
                    viewModel.setCommissionRate(commissionRate.toDoubleOrNull() ?: 2.0)
                    viewModel.setTermsAccepted(true)
                    viewModel.completeWelcome()
                    onComplete()
                }
            },
            enabled = termsAccepted,
            modifier = Modifier.fillMaxWidth().padding(24.dp).height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaktabTheme.colorScheme.primary,
                contentColor = MaktabTheme.colorScheme.onPrimary
            )
        ) {
            Text(
                text = "موافقة ومتابعة",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}