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
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.playboxrental.R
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

    val navy800 = Color(0xFF10254A)
    val accentBlue = Color(0xFF2874D0)
    val borderColor = Color(0xFFE2E8F0)
    val inputBg = Color(0xFFF6F8FB)
    val textPrimary = Color(0xFF0F172A)
    val textSecondary = Color(0xFF64748B)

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
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        // Logo resmi Patachi
        Image(
            painter = painterResource(id = R.drawable.logo_patachi),
            contentDescription = "Logo Patachi",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .width(124.dp)
                .height(80.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Patachi",
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            color = navy800
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Sewa PlayStation, Main Lebih Seru",
            fontSize = 13.sp,
            color = textSecondary
        )

        Spacer(modifier = Modifier.height(40.dp))

        // Judul login
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Masuk ke Akun",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Lanjutkan untuk melihat paket dan pesanan kamu.",
                fontSize = 13.sp,
                color = textSecondary
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Email
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Email",
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = textPrimary
            )
            Spacer(modifier = Modifier.height(7.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("nama@email.com", fontSize = 13.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Email,
                        contentDescription = null,
                        tint = textSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                },
                singleLine = true,
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentBlue,
                    unfocusedBorderColor = borderColor,
                    focusedContainerColor = inputBg,
                    unfocusedContainerColor = inputBg,
                    focusedTextColor = textPrimary,
                    unfocusedTextColor = textPrimary,
                    focusedPlaceholderColor = Color(0xFF94A3B8),
                    unfocusedPlaceholderColor = Color(0xFF94A3B8),
                    cursorColor = accentBlue
                )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Password
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Password",
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = textPrimary
            )
            Spacer(modifier = Modifier.height(7.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Masukkan password", fontSize = 13.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = textSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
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
                },
                singleLine = true,
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp),
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentBlue,
                    unfocusedBorderColor = borderColor,
                    focusedContainerColor = inputBg,
                    unfocusedContainerColor = inputBg,
                    focusedTextColor = textPrimary,
                    unfocusedTextColor = textPrimary,
                    focusedPlaceholderColor = Color(0xFF94A3B8),
                    unfocusedPlaceholderColor = Color(0xFF94A3B8),
                    cursorColor = accentBlue
                )
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = {
                    Toast.makeText(context, "Fitur lupa password belum tersedia", Toast.LENGTH_SHORT).show()
                },
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                Text(
                    text = "Lupa Password?",
                    color = accentBlue,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Tombol masuk
        Button(
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    Toast.makeText(context, "Email dan password wajib diisi", Toast.LENGTH_SHORT).show()
                } else {
                    onLoginClick(email.trim(), password)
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
                    text = "Masuk",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = borderColor)
            Text("  atau  ", color = textSecondary, fontSize = 12.sp)
            HorizontalDivider(modifier = Modifier.weight(1f), color = borderColor)
        }

        Spacer(modifier = Modifier.height(18.dp))

        OutlinedButton(
            onClick = {
                Toast.makeText(context, "Login Google belum tersedia", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, borderColor),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = textPrimary)
        ) {
            Text("G", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = navy800)
            Spacer(modifier = Modifier.width(10.dp))
            Text("Lanjutkan dengan Google", fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Belum punya akun? ", fontSize = 13.sp, color = textSecondary)
            TextButton(
                onClick = onRegisterClick,
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = "Daftar Sekarang",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = accentBlue
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    PlayboxRentalTheme {
        LoginScreen()
    }
}
