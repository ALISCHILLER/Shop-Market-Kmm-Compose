package com.msa.eshop.app.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.msa.eshop.app.components.SectionCard
import com.msa.eshop.app.components.SectionTitle
import com.msa.eshop.app.components.SuccessBanner
import com.msa.eshop.core.orDash
import com.msa.eshop.domain.model.User
import com.msa.eshop.presentation.profile.ChangePasswordUiState

@Composable
fun ProfileScreen(
    user: User?,
    biometricEnabled: Boolean,
    securityMessage: String?,
    onBiometricChanged: (Boolean) -> Unit,
    onChangePassword: () -> Unit,
    onLogout: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionCard {
            SectionTitle("پروفایل مشتری", user?.customerName ?: "اطلاعات حساب")
            ProfileRow("نام", user?.customerName.orDash())
            ProfileRow("کد مشتری", user?.customerCode.orDash())
            ProfileRow("موبایل", user?.mobile.orDash())
            ProfileRow("تلفن", user?.phone.orDash())
            ProfileRow("مرکز", user?.center.orDash())
            ProfileRow("کد ملی", user?.nationalCode.orDash())
            ProfileRow("نقش", user?.role?.name.orDash())
            ProfileRow("وضعیت", if (user?.enabled == false) "غیرفعال" else "فعال")
        }

        SectionCard {
            SectionTitle("امنیت حساب", "ورود سریع و تغییر رمز")
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("ورود بیومتریک", fontWeight = FontWeight.Bold)
                    Text("اثر انگشت، Face ID یا قفل دستگاه؛ بسته به پلتفرم", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = biometricEnabled, onCheckedChange = onBiometricChanged)
            }
            SuccessBanner(securityMessage)
            Button(onClick = onChangePassword, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) { Text("تغییر رمز عبور") }
        }

        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(18.dp)) { Text("خروج از حساب") }
    }
}

@Composable
private fun ProfileRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun ChangePasswordScreen(
    state: ChangePasswordUiState,
    onOld: (String) -> Unit,
    onNew: (String) -> Unit,
    onConfirm: (String) -> Unit,
    onSubmit: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionCard {
            SectionTitle("تغییر رمز عبور", "بعد از تغییر رمز، ورود بیومتریک برای امنیت بیشتر غیرفعال می‌شود")
            OutlinedTextField(state.oldPassword, onOld, label = { Text("رمز فعلی") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp))
            OutlinedTextField(state.newPassword, onNew, label = { Text("رمز جدید") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp))
            OutlinedTextField(state.confirmPassword, onConfirm, label = { Text("تکرار رمز جدید") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp))
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            if (state.success) Text("رمز عبور با موفقیت تغییر کرد", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Button(onClick = onSubmit, enabled = !state.loading, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(18.dp)) {
                if (state.loading) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                else Text("ثبت تغییرات")
            }
        }
    }
}
