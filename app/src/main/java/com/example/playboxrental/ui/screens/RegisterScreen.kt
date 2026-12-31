package com.example.playboxrental.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.playboxrental.R
import com.example.playboxrental.ui.theme.PlayboxRentalTheme

@Composable
fun RegisterScreen(
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onLoginClick: () -> Unit = {},
    onRegisterSubmit: (nama: String, email: String, noTelepon: String, password: String) -> Unit = { _, _, _, _ -> },
    onClearError: () -> Unit = {}
) {
    val context = LocalContext.current

    val navy800 = Color(0xFF10254A)
    val accentBlue = Color(0xFF2874D0)
    val textPrimary = Color(0xFF0F172A)
    val textSecondary = Color(0xFF64748B)
    val borderColor = Color(0xFFE2E8F0)

    var nama by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var noTelepon by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var konfirmasiPassword by remember { mutableStateOf("") }

    var passwordVisible by remember { mutableStateOf(false) }
    var konfirmasiVisible by remember { mutableStateOf(false) }

    LaunchedEffect(errorMessage) {
        if (!errorMessage.isNullOrBlank()) {
            Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
            onClearError()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        // Back button row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            Surface(
                onClick = onLoginClick,
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFF6F8FB),
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("‹", fontSize = 22.sp, color = textPrimary, fontWeight = FontWeight.Medium)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Image(
            painter = painterResource(id = R.drawable.logo_patachi),
            contentDescription = "Logo Patachi",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .width(96.dp)
                .height(62.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Buat Akun Baru",
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            color = textPrimary
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Daftar untuk mulai menyewa PlayStation di Patachi.",
            fontSize = 13.sp,
            color = textSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(26.dp))

        RegisterTextField(
            label = "Nama Lengkap",
            value = nama,
            onValueChange = { nama = it },
            placeholder = "Masukkan nama lengkap",
            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(14.dp))

        RegisterTextField(
            label = "Email",
            value = email,
            onValueChange = { email = it },
            placeholder = "nama@email.com",
            keyboardType = KeyboardType.Email,
            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(14.dp))

        RegisterTextField(
            label = "Nomor Telepon",
            value = noTelepon,
            onValueChange = { input -> noTelepon = input.filter { it.isDigit() } },
            placeholder = "08xxxxxxxxxx",
            keyboardType = KeyboardType.Phone,
            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(14.dp))

        RegisterTextField(
            label = "Password",
            value = password,
            onValueChange = { password = it },
            placeholder = "Minimal 8 karakter",
            isPassword = true,
            passwordVisible = passwordVisible,
            onTogglePassword = { passwordVisible = !passwordVisible },
            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(14.dp))

        RegisterTextField(
            label = "Konfirmasi Password",
            value = konfirmasiPassword,
            onValueChange = { konfirmasiPassword = it },
            placeholder = "Ulangi password",
            isPassword = true,
            passwordVisible = konfirmasiVisible,
            onTogglePassword = { konfirmasiVisible = !konfirmasiVisible },
            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(26.dp))

        Button(
            onClick = {
                when {
                    nama.isBlank() || email.isBlank() || noTelepon.isBlank() ||
                        password.isBlank() || konfirmasiPassword.isBlank() -> {
                        Toast.makeText(context, "Semua kolom harus diisi", Toast.LENGTH_SHORT).show()
                    }
                    password.length < 8 -> {
                        Toast.makeText(context, "Password minimal 8 karakter", Toast.LENGTH_SHORT).show()
                    }
                    password != konfirmasiPassword -> {
                        Toast.makeText(context, "Konfirmasi password tidak cocok", Toast.LENGTH_SHORT).show()
                    }
                    else -> {
                        onRegisterSubmit(nama.trim(), email.trim(), noTelepon.trim(), password)
                    }
                }
            },
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = navy800,
                contentColor = Color.White,
                disabledContainerColor = navy800.copy(alpha = 0.6f),
                disabledContentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(
                    text = "Daftar Sekarang",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Sudah punya akun? ", fontSize = 13.sp, color = textSecondary)
            TextButton(onClick = onLoginClick, contentPadding = PaddingValues(0.dp)) {
                Text(
                    text = "Masuk",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = accentBlue
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun RegisterTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePassword: (() -> Unit)? = null,
    enabled: Boolean = true
) {
    val accentBlue = Color(0xFF2874D0)
    val textPrimary = Color(0xFF0F172A)
    val textSecondary = Color(0xFF64748B)

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = textPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            placeholder = { Text(text = placeholder, fontSize = 13.sp) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isPassword) KeyboardType.Password else keyboardType
            ),
            visualTransformation = if (isPassword && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = { onTogglePassword?.invoke() }) {
                        Icon(
                            imageVector = if (passwordVisible) {
                                Icons.Outlined.VisibilityOff
                            } else {
                                Icons.Outlined.Visibility
                            },
                            contentDescription = "Tampilkan password",
                            tint = textSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            } else {
                null
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accentBlue,
                unfocusedBorderColor = Color(0xFFE2E8F0),
                focusedContainerColor = Color(0xFFF6F8FB),
                unfocusedContainerColor = Color(0xFFF6F8FB),
                focusedTextColor = textPrimary,
                unfocusedTextColor = textPrimary,
                focusedPlaceholderColor = Color(0xFF94A3B8),
                unfocusedPlaceholderColor = Color(0xFF94A3B8),
                cursorColor = accentBlue
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    PlayboxRentalTheme {
        RegisterScreen()
    }
}
