package com.skillpocket.app.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class DashboardItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector
)

// top color, bottom color, side (depth) color
private val Palettes = listOf(
    Triple(0xFFFF7A8A, 0xFFE83E6B, 0xFF9C1F45),
    Triple(0xFFFFC55A, 0xFFF58A1F, 0xFFA4550C),
    Triple(0xFF3FE0B5, 0xFF0FA98C, 0xFF076655),
    Triple(0xFF5CC8FF, 0xFF2478E6, 0xFF12458F),
    Triple(0xFFB58CFF, 0xFF7448E8, 0xFF432793),
    Triple(0xFFFF8FD0, 0xFFD63FA8, 0xFF85206A),
    Triple(0xFF7C9BFF, 0xFF3D55E0, 0xFF222F8C),
    Triple(0xFFFF9E6B, 0xFFEB5A3C, 0xFF93301D)
)

// A raised block that sinks when pressed
@Composable
private fun Block3D(
    palette: Triple<Long, Long, Long>,
    height: Int,
    onClick: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val sink by animateDpAsState(if (pressed) 6.dp else 0.dp, label = "sink")
    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height((height + 7).dp)
            .clickable(interactionSource = source, indication = null, onClick = onClick)
    ) {
        Box(
            Modifier
                .padding(top = 7.dp)
                .fillMaxSize()
                .shadow(14.dp, shape)
                .background(Color(palette.third), shape)
        )
        Column(
            modifier = Modifier
                .offset(y = sink)
                .fillMaxWidth()
                .height(height.dp)
                .background(
                    Brush.verticalGradient(listOf(Color(palette.first), Color(palette.second))),
                    shape
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            content = content
        )
    }
}

@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit = {}
) {
    val dashboardItems = listOf(
        DashboardItem("profile", "My Profile", "Personal information", Icons.Default.Person),
        DashboardItem("skills", "My Skills", "Manage your skills", Icons.Default.Star),
        DashboardItem("experience", "Experience", "Work experience", Icons.Default.Work),
        DashboardItem("education", "Education", "Academic details", Icons.Default.School),
        DashboardItem("projects", "Projects", "Show your projects", Icons.Default.Folder),
        DashboardItem("certificates", "Certificates", "Your achievements", Icons.Default.Verified),
        DashboardItem("cv", "Build CV", "Create professional CV", Icons.Default.Description),
        DashboardItem("portfolio", "Portfolio", "Build your portfolio", Icons.Default.Web)
    )

    val context = LocalContext.current
    LaunchedEffect(Unit) { Lang.load(context) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("SkillPocket", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            TextButton(onClick = { Lang.toggle(context) }) {
                Text(if (Lang.bengali) "English" else "বাংলা", fontWeight = FontWeight.Bold)
            }
        }

        Block3D(Palettes[6], 120, { onNavigate("cv") }) {
            Text(tr("Build Your Future"), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(tr("Create your professional CV"), fontSize = 13.sp, color = Color.White)
            Spacer(Modifier.height(10.dp))
            Text(tr("Create My CV  →"), fontWeight = FontWeight.Bold, color = Color(0xFFFFE58A))
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            itemsIndexed(dashboardItems, key = { _, it -> it.id }) { index, item ->
                Block3D(Palettes[index % Palettes.size], 118, { onNavigate(item.id) }) {
                    Icon(item.icon, item.title, Modifier.size(32.dp), tint = Color.White)
                    Spacer(Modifier.height(8.dp))
                    Text(tr(item.title), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                    Text(if (Lang.bengali) "খুলতে চাপুন" else item.subtitle, fontSize = 11.sp, color = Color.White)
                }
            }
        }
    }
}
