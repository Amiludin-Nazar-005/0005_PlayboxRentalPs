package com.example.playboxrental.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

    val navyDark = Color(0xFF061638)
    val navyBlue = Color(0xFF123B83)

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
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(16.dp))

        // Tombol kembali
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            TextButton(
                onClick = onLoginClick,
                contentPadding = PaddingValues(horizontal = 0.dp)
            ) {
                Text(
                    text = "← Kembali",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = navyDark
                )
            }
        }

        Spacer(modifier = Modifier.height(15.dp))

        // Identitas Patachi
        Text(
            text = "🎮",
            fontSize = 48.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Buat Akun Patachi",
            fontSize = 27.sp,
            fontWeight = FontWeight.ExtraBold,
            color = navyDark
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Daftar sekarang dan nikmati pengalaman sewa PS!",
            fontSize = 13.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            lineHeight = 19.sp,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Nama lengkap
        RegisterTextField(
            label = "Nama Lengkap",
            value = nama,
            onValueChange = { nama = it },
            placeholder = "Masukkan nama lengkap",
            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(17.dp))

        // Email
        RegisterTextField(
            label = "Email",
            value = email,
            onValueChange = { email = it },
            placeholder = "Masukkan email",
            keyboardType = KeyboardType.Email,
            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(17.dp))

        // Nomor telepon
        RegisterTextField(
            label = "Nomor Telepon",
            value = noTelepon,
            onValueChange = { input ->
                noTelepon = input.filter { it.isDigit() }
            },
            placeholder = "Masukkan nomor telepon",
            keyboardType = KeyboardType.Phone,
            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(17.dp))

        // Password
        RegisterTextField(
            label = "Password",
            value = password,
            onValueChange = { password = it },
            placeholder = "Minimal 8 karakter",
            isPassword = true,
            passwordVisible = passwordVisible,
            onTogglePassword = {
                passwordVisible = !passwordVisible
            },
            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(17.dp))

        // Konfirmasi password
        RegisterTextField(
            label = "Konfirmasi Password",
            value = konfirmasiPassword,
            onValueChange = { konfirmasiPassword = it },
            placeholder = "Ulangi password",
            isPassword = true,
            passwordVisible = konfirmasiVisible,
            onTogglePassword = {
                konfirmasiVisible = !konfirmasiVisible
            },
            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Tombol daftar
        Button(
            onClick = {
                when {
                    nama.isBlank() ||
                        email.isBlank() ||
                        noTelepon.isBlank() ||
                        password.isBlank() ||
                        konfirmasiPassword.isBlank() -> {
                        Toast.makeText(
                            context,
                            "Semua kolom harus diisi",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    password.length < 8 -> {
                        Toast.makeText(
                            context,
                            "Password minimal 8 karakter",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    password != konfirmasiPassword -> {
                        Toast.makeText(
                            context,
                            "Konfirmasi password tidak cocok",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    else -> {
                        onRegisterSubmit(nama.trim(), email.trim(), noTelepon.trim(), password)
                    }
                }
            },
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = navyDark,
                contentColor = Color.White,
                disabledContainerColor = navyDark.copy(alpha = 0.6f),
                disabledContentColor = Color.White
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(22.dp)
                )
            } else {
                Text(
                    text = "Daftar Sekarang",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Kembali ke login
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Sudah punya akun?",
                fontSize = 13.sp,
                color = Color.Gray
            )

            TextButton(
                onClick = onLoginClick
            ) {
                Text(
                    text = "Masuk",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = navyBlue
                )
            }
        }

        Spacer(modifier = Modifier.height(25.dp))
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
    val navyBlue = Color(0xFF123B83)

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF061638)
        )

        Spacer(modifier = Modifier.height(7.dp))

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            placeholder = {
                Text(
                    text = placeholder,
                    fontSize = 13.sp
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isPassword) {
                    KeyboardType.Password
                } else {
                    keyboardType
                }
            ),
            visualTransformation = if (isPassword && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            trailingIcon = if (isPassword) {
                {
                    TextButton(
                        onClick = {
                            onTogglePassword?.invoke()
                        }
                    ) {
                        Text(
                            text = if (passwordVisible) "Sembunyi" else "Lihat",
                            fontSize = 11.sp,
                            color = navyBlue
                        )
                    }
                }
            } else {
                null
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF2874D0),
                unfocusedBorderColor = Color(0xFFB8C7DC),
                focusedContainerColor = Color(0xFFF0F5FC),
                unfocusedContainerColor = Color(0xFFF0F5FC),
                focusedTextColor = Color(0xFF061638),
                unfocusedTextColor = Color(0xFF061638),
                focusedPlaceholderColor = Color(0xFF8996A8),
                unfocusedPlaceholderColor = Color(0xFF8996A8),
                cursorColor = Color(0xFF2874D0)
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
