package com.example.carparkingsystem.ui.theme.screens.login

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext                     // ✅ Added
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel                // ✅ Added
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.carparkingsystem.R
import com.example.carparkingsystem.data.AuthViewModel               // ✅ Added
import com.example.carparkingsystem.navigation.ROUTE_REGISTER

// ── Color Palette ─────────────────────────────────────────────────────────────
private val DarkBg      = Color(0xFF050A14)
private val NeonCyan    = Color(0xFF00E5FF)
private val NeonBlue    = Color(0xFF0066FF)
private val NeonPurple  = Color(0xFF7B2FFF)
private val SubtleWhite = Color(0xAAFFFFFF)

@Composable
fun LoginScreen(navController: NavController) {
    // ── State variables ───────────────────────────────────────────────────────
    var email        by remember { mutableStateOf("") }
    var password     by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    val authViewModel: AuthViewModel = viewModel()                  // ✅ Added
    val context = LocalContext.current                              // ✅ Added

    // ── Animations ────────────────────────────────────────────────────────────
    val infiniteTransition = rememberInfiniteTransition(label = "bg")

    val orbOffset by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation  = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "orb"
    )

    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation  = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "pulse"
    )

    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -600f, targetValue = 1200f,
        animationSpec = infiniteRepeatable(
            animation  = tween(2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "shimmer"
    )

    val p1y by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = -30f,
        animationSpec = infiniteRepeatable(
            animation  = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "p1"
    )
    val p2y by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = -20f,
        animationSpec = infiniteRepeatable(
            animation  = tween(3100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "p2"
    )
    val p3y by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = -25f,
        animationSpec = infiniteRepeatable(
            animation  = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "p3"
    )

    // ── Root Box (background canvas) ──────────────────────────────────────────
    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(color = DarkBg)

                // Cyan orb — drifts top-left
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(NeonCyan.copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(
                            x = size.width * 0.15f + orbOffset * 80f,
                            y = size.height * 0.15f + orbOffset * 40f
                        ),
                        radius = size.width * 0.55f
                    ),
                    radius = size.width * 0.55f,
                    center = Offset(
                        x = size.width * 0.15f + orbOffset * 80f,
                        y = size.height * 0.15f + orbOffset * 40f
                    )
                )

                // Purple orb — drifts bottom-right
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(NeonPurple.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(
                            x = size.width * 0.85f - orbOffset * 60f,
                            y = size.height * 0.82f - orbOffset * 30f
                        ),
                        radius = size.width * 0.5f
                    ),
                    radius = size.width * 0.5f,
                    center = Offset(
                        x = size.width * 0.85f - orbOffset * 60f,
                        y = size.height * 0.82f - orbOffset * 30f
                    )
                )

                // Subtle grid overlay
                val gridSpacing = 48.dp.toPx()
                for (x in 0..(size.width / gridSpacing).toInt() + 1) {
                    drawLine(
                        color       = Color.White.copy(alpha = 0.025f),
                        start       = Offset(x * gridSpacing, 0f),
                        end         = Offset(x * gridSpacing, size.height),
                        strokeWidth = 1f
                    )
                }
                for (y in 0..(size.height / gridSpacing).toInt() + 1) {
                    drawLine(
                        color       = Color.White.copy(alpha = 0.025f),
                        start       = Offset(0f, y * gridSpacing),
                        end         = Offset(size.width, y * gridSpacing),
                        strokeWidth = 1f
                    )
                }
            }
    ) {
        // ── Floating particles ────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .size(8.dp)
                .offset(x = 40.dp, y = (200f + p1y).dp)
                .background(NeonCyan.copy(alpha = 0.7f), CircleShape)
                .blur(3.dp)
        )
        Box(
            modifier = Modifier
                .size(5.dp)
                .offset(x = 320.dp, y = (350f + p2y).dp)
                .background(NeonPurple.copy(alpha = 0.8f), CircleShape)
                .blur(2.dp)
        )
        Box(
            modifier = Modifier
                .size(6.dp)
                .offset(x = 80.dp, y = (550f + p3y).dp)
                .background(NeonBlue.copy(alpha = 0.7f), CircleShape)
                .blur(2.dp)
        )

        // ── Main content column ───────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // ── Logo with pulsing glow ring ───────────────────────────────────
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        NeonCyan.copy(alpha = pulseAlpha * 0.6f),
                                        NeonBlue.copy(alpha = pulseAlpha * 0.3f),
                                        Color.Transparent
                                    )
                                )
                            )
                        }
                )
                Box(
                    modifier = Modifier
                        .size(148.dp)
                        .border(
                            width = 2.dp,
                            brush = Brush.sweepGradient(
                                listOf(NeonCyan, NeonBlue, NeonPurple, NeonCyan)
                            ),
                            shape = CircleShape
                        )
                )
                androidx.compose.foundation.Image(
                    painter            = painterResource(id = R.drawable.logo),
                    contentDescription = "logo",
                    modifier           = Modifier
                        .size(136.dp)
                        .clip(CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Title ─────────────────────────────────────────────────────────
            Text(
                text          = "WELCOME BACK",
                fontSize      = 26.sp,
                fontWeight    = FontWeight.Black,
                letterSpacing = 4.sp,
                color         = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text          = "Sign in to your account",
                fontSize      = 13.sp,
                color         = NeonCyan.copy(alpha = 0.7f),
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(28.dp))

            // ── Glass card with fields ────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.04f),
                                    Color.Transparent
                                ),
                                start = Offset(shimmerOffset - 300f, 0f),
                                end   = Offset(shimmerOffset + 300f, size.height)
                            )
                        )
                    }
                    .background(
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.08f),
                                Color.White.copy(alpha = 0.03f)
                            )
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                NeonCyan.copy(alpha = 0.5f),
                                NeonPurple.copy(alpha = 0.3f),
                                Color.Transparent
                            )
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {

                    NeonTextField(
                        value         = email,
                        onValueChange = { email = it },
                        label         = "Email",
                        placeholder   = "Enter your email",
                        leadingIcon   = { Icon(Icons.Default.Email, null, tint = NeonCyan) },
                        keyboardType  = KeyboardType.Email
                    )

                    NeonTextField(
                        value                = password,
                        onValueChange        = { password = it },
                        label                = "Password",
                        placeholder          = "Enter your password",
                        leadingIcon          = { Icon(Icons.Default.Lock, null, tint = NeonCyan) },
                        keyboardType         = KeyboardType.Password,
                        visualTransformation = if (showPassword)
                            VisualTransformation.None
                        else
                            PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector        = if (showPassword)
                                        Icons.Default.Visibility
                                    else
                                        Icons.Default.VisibilityOff,
                                    contentDescription = null,
                                    tint               = NeonCyan.copy(alpha = 0.7f)
                                )
                            }
                        }
                    )

                    Text(
                        text       = "Forgot Password?",
                        color      = NeonCyan,
                        fontSize   = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier   = Modifier.align(Alignment.End)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // ── Login button ──────────────────────────────────────────────────
            Button(
                onClick = {
                    authViewModel.login(                             // ✅ Now calls Firebase
                        email = email,
                        password = password,
                        navController = navController,
                        context = context
                    )
                },
                modifier       = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .shadow(
                        elevation    = 12.dp,
                        shape        = RoundedCornerShape(16.dp),
                        ambientColor = NeonCyan.copy(alpha = 0.4f),
                        spotColor    = NeonBlue.copy(alpha = 0.6f)
                    ),
                shape          = RoundedCornerShape(16.dp),
                colors         = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(listOf(NeonCyan, NeonBlue, NeonPurple)),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text          = "LOG IN",
                        fontSize      = 15.sp,
                        fontWeight    = FontWeight.Bold,
                        letterSpacing = 3.sp,
                        color         = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Register prompt ───────────────────────────────────────────────
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text(
                    text     = "Don't have an account? ",
                    color    = SubtleWhite,
                    fontSize = 13.sp
                )
                Text(
                    text       = "Register",
                    color      = NeonCyan,
                    fontSize   = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier   = Modifier.clickable {
                        navController.navigate(ROUTE_REGISTER)
                    }
                )
            }
        }
    }
}

// ── Reusable neon text field ──────────────────────────────────────────────────
@Composable
private fun NeonTextField(
    value                : String,
    onValueChange        : (String) -> Unit,
    label                : String,
    placeholder          : String,
    leadingIcon          : @Composable (() -> Unit)? = null,
    trailingIcon         : @Composable (() -> Unit)? = null,
    keyboardType         : KeyboardType = KeyboardType.Text,
    visualTransformation : VisualTransformation = VisualTransformation.None
) {
    OutlinedTextField(
        value                = value,
        onValueChange        = onValueChange,
        label                = { Text(label, color = NeonCyan.copy(alpha = 0.8f), fontSize = 12.sp) },
        placeholder          = { Text(placeholder, color = Color.White.copy(alpha = 0.3f), fontSize = 13.sp) },
        leadingIcon          = leadingIcon,
        trailingIcon         = trailingIcon,
        singleLine           = true,
        visualTransformation = visualTransformation,
        keyboardOptions      = KeyboardOptions(keyboardType = keyboardType),
        shape                = RoundedCornerShape(14.dp),
        colors               = OutlinedTextFieldDefaults.colors(
            focusedTextColor        = Color.White,
            unfocusedTextColor      = Color.White.copy(alpha = 0.85f),
            focusedBorderColor      = NeonCyan,
            unfocusedBorderColor    = Color.White.copy(alpha = 0.2f),
            focusedContainerColor   = Color.White.copy(alpha = 0.05f),
            unfocusedContainerColor = Color.White.copy(alpha = 0.03f),
            cursorColor             = NeonCyan,
            focusedLabelColor       = NeonCyan,
            unfocusedLabelColor     = NeonCyan.copy(alpha = 0.5f)
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    LoginScreen(rememberNavController())
}