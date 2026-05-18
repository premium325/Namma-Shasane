package com.example.nammashasane.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.nammashasane.R
import com.example.nammashasane.navigation.Screen
import com.example.nammashasane.ui.theme.HeritageRed
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(navController: NavHostController) {
    val alpha = remember { Animatable(0f) }
    val scale = remember { Animatable(0.7f) }
    val textOffsetY = remember { Animatable(30f) }

    LaunchedEffect(key1 = true) {
        launch {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }

        launch {
            alpha.animateTo(1f, animationSpec = tween(1000))
        }

        delay(300)
        textOffsetY.animateTo(0f, animationSpec = tween(800, easing = LinearOutSlowInEasing))

        delay(2500L)

        navController.navigate(Screen.Home.route) {
            popUpTo(Screen.Splash.route) { inclusive = true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(HeritageRed, Color(0xFF4A0000)) // Deepened the gradient slightly
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth() // Ensures the column can center its children properly
                .alpha(alpha.value)
        ) {
            // --- LOGO FRAME ---
            Surface(
                modifier = Modifier
                    .size(180.dp)
                    .scale(scale.value)
                    .clip(CircleShape)
                    .border(3.dp, Color.White.copy(alpha = 0.3f), CircleShape),
                color = Color.White,
                tonalElevation = 12.dp
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                    contentDescription = "Namma Shasane Logo",
                    modifier = Modifier.padding(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            // --- PRO TYPOGRAPHY SECTION ---
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .offset(y = textOffsetY.value.dp)
                    .padding(horizontal = 24.dp) // Prevents text from touching screen edges
            ) {
                Text(
                    text = "NAMMA SHASANE",
                    color = Color.White,
                    fontSize = 30.sp, // Reduced slightly to ensure single-line fit
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 4.sp // Adjusted spacing for readability
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "HISTORY DECODED",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 5.sp // Tracking out the sub-header for a premium feel
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // --- FOOTER INFO ---
        Text(
            text = "INTERNSHIP PROJECT 2026 | PESITM",
            color = Color.White.copy(alpha = 0.4f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 50.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.5.sp,
            textAlign = TextAlign.Center
        )
    }
}