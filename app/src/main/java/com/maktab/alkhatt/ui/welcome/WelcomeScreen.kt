package com.maktab.alkhatt.ui.welcome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.spacer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Row
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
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
        spacer(Modifier.size(32.dp))

        Text(
            text = "مكتب الخط",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = MaktabTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        spacer(Modifier.size(8.dp))

        Text(
            text = "تطبيق نقطة بيع واتصالات",
            fontSize = 18.sp,
            color = MaktabTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        spacer(Modifier.size(32.dp))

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

                spacer(Modifier.size(16.dp))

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

                spacer(Modifier.size(16.dp))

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

                spacer(Modifier.size(16.dp))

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

        spacer(Modifier.size(32.dp))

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