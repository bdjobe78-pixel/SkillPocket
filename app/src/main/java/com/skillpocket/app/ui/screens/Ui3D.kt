package com.skillpocket.app.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Header3D(title: String, modifier: Modifier = Modifier.fillMaxWidth()) {
    val shape = RoundedCornerShape(20.dp)
    Box(modifier) {
        Box(
            Modifier
                .matchParentSize()
                .padding(top = 6.dp)
                .shadow(12.dp, shape)
                .background(Color(0xFF222F8C), shape)
        )
        Text(
            text = tr(title),
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            modifier = Modifier
                .padding(bottom = 6.dp)
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(listOf(Color(0xFF7C9BFF), Color(0xFF7448E8))),
                    shape
                )
                .padding(18.dp)
        )
    }
}

// A raised button that sinks when pressed
@Composable
fun Button3D(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val sink by animateDpAsState(if (pressed) 5.dp else 0.dp, label = "sink")
    val shape = RoundedCornerShape(18.dp)
    val face = if (enabled) listOf(Color(0xFFFFD267), Color(0xFFFF8F2E))
    else listOf(Color(0xFF6B7299), Color(0xFF565C82))
    val side = if (enabled) Color(0xFFA4550C) else Color(0xFF383D5C)
    val ink = if (enabled) Color(0xFF1B0F3B) else Color(0xFFC5CBE8)

    Box(
        modifier
            .height(58.dp)
            .clickable(
                interactionSource = source,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
    ) {
        Box(
            Modifier
                .padding(top = 6.dp)
                .fillMaxSize()
                .shadow(8.dp, shape)
                .background(side, shape)
        )
        CompositionLocalProvider(
            LocalContentColor provides ink,
            LocalTextStyle provides LocalTextStyle.current.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        ) {
            Row(
                modifier = Modifier
                    .offset(y = sink)
                    .fillMaxWidth()
                    .height(52.dp)
                    .background(Brush.verticalGradient(face), shape)
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
        }
    }
}

@Composable
fun Card3D(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Box(modifier) {
        Box(
            Modifier
                .matchParentSize()
                .padding(top = 6.dp)
                .shadow(10.dp, shape)
                .background(Color(0xFF12458F), shape)
        )
        Column(
            modifier = Modifier
                .padding(bottom = 6.dp)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF3656C9), Color(0xFF263A8C))),
                    shape
                ),
            content = content
        )
    }
}
