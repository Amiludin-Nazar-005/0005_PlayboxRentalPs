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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.playboxrental.ui.theme.PlayboxRentalTheme

@Composable
fun LoginScreen(
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onLoginClick: (email: String, password: String) -> Unit = { _, _ -> },
    onRegisterClick: () -> Unit = {},
    onClearError: () -> Unit = {}
) {
    val context = LocalContext.current

    val navyDark = Color(0xFF061638)
    val navyBlue = Color(0xFF123B83)

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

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

        Spacer(modifier = Modifier.height(60.dp))

        // Logo dan identitas aplikasi
        Text(
            text = "🎮",
            fontSize = 55.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Patachi",
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = navyDark
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Sewa PS, Main Lebih Seru!",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Judul login
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Selamat Datang!",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = navyDark
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Masuk ke akun Patachi kamu untuk melanjutkan.",
                fontSize = 14.sp,
                color = Color.Gray,
                lineHeight = 21.sp
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Input email
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Email",
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = navyDark
            )

            Spacer(modifier = Modifier.height(9.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Masukkan email kamu")
                },
                singleLine = true,
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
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

        Spacer(modifier = Modifier.height(20.dp))

        // Input password
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Password",
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = navyDark
            )

            Spacer(modifier = Modifier.height(9.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Masukkan password")
                },
                singleLine = true,
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    TextButton(
                        onClick = {
                            passwordVisible = !passwordVisible
                        }
                    ) {
                        Text(
                            text = if (passwordVisible) "Sembunyi" else "Lihat",
                            color = navyBlue,
                            fontSize = 12.sp
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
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

        Spacer(modifier = Modifier.height(12.dp))

        // Lupa password
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = {
                    Toast.makeText(
                        context,
                        "Fitur lupa password belum tersedia",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            ) {
                Text(
                    text = "Lupa Password?",
                    color = navyBlue,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Tombol login
        Button(
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    Toast.makeText(
                        context,
                        "Email dan password wajib diisi",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    onLoginClick(email.trim(), password)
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
                    text = "Masuk",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Pemisah
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = Color(0xFFE0E4EC)
            )

            Text(
                text = "  atau masuk dengan  ",
                color = Color.Gray,
                fontSize = 12.sp
            )

            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = Color(0xFFE0E4EC)
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Tombol Google sementara
        OutlinedButton(
            onClick = {
                Toast.makeText(
                    context,
                    "Login Google belum tersedia",
                    Toast.LENGTH_SHORT
                ).show()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(53.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = navyDark
            )
        ) {
            Text(
                text = "G",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "Lanjutkan dengan Google",
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Menu register
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Belum punya akun? ",
                fontSize = 13.sp,
                color = Color.Gray
            )

            TextButton(
                onClick = onRegisterClick,
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = "Daftar Sekarang",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = navyBlue
                )
            }
        }

        Spacer(modifier = Modifier.height(25.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    PlayboxRentalTheme {
        LoginScreen()
    }
}
