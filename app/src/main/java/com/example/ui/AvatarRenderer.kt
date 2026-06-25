package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AvatarRenderer(
    avatarId: String,
    avatarConfig: String,
    modifier: Modifier = Modifier,
    size: Dp = 50.dp,
    borderColor: Color = Color(0x332979FF)
) {
    val emoji = when (avatarId) {
        "viking" -> "🧔‍♂️"
        "wolf" -> "🐺"
        "robot" -> "🤖"
        "dragon" -> "🐉"
        "cyberpunk" -> "👾"
        "knight" -> "🛡️"
        "owl" -> "🦉"
        "ghost" -> "👻"
        "cat" -> "🐱"
        "minimal" -> "👤"
        else -> "👤"
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(2.dp, borderColor, CircleShape)
            .background(Color(0xFF1E293B)), // Slate 800 roughly
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = emoji,
            fontSize = (size.value * 0.5f).sp,
            fontWeight = FontWeight.Bold
        )
    }
}
