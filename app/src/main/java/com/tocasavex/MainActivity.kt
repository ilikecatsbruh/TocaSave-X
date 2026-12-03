package com.tocasavex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF06151D)
private val Cyan = Color(0xFF65E8FF)
private val Ice = Color(0xFFBDF7FF)
private val Muted = Color(0xFFA8C9D2)
private val Glass = Color(0xFF153441).copy(alpha = 0.62f)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TocaSaveXApp() }
    }
}

@Composable
private fun TocaSaveXApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showInfo by remember { mutableStateOf(false) }
    MaterialTheme(colorScheme = darkColorScheme(primary = Cyan, onPrimary = Ink, background = Ink, surface = Color(0xFF102630), onSurface = Ice)) {
        Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF071923), Color(0xFF0B2B39), Color(0xFF06131D))))) {
            Box(Modifier.size(260.dp).offset(x = 190.dp, y = (-65).dp).blur(90.dp).background(Cyan.copy(.22f), CircleShape))
            Box(Modifier.size(220.dp).offset(x = (-90).dp, y = 410.dp).blur(90.dp).background(Color(0xFF168DB0).copy(.20f), CircleShape))
            Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("TOCA", color = Ice, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                        Text("SAVE X", color = Cyan, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    }
                    GlassIconButton(Icons.Rounded.Info) { showInfo = true }
                }
                GlassPanel(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(Modifier.size(48.dp).clip(RoundedCornerShape(17.dp)).background(Cyan.copy(.14f)), Alignment.Center) {
                            Icon(Icons.Rounded.AutoAwesome, null, tint = Cyan, modifier = Modifier.size(25.dp))
                        }
                        Column(Modifier.weight(1f)) {
                            Text("Το save σου, στα μέτρα σου.", color = Ice, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text("Εισαγωγή · Έλεγχος · Αντίγραφα ασφαλείας", color = Muted, fontSize = 11.sp)
                        }
                    }
                }
                Text("ΕΡΓΑΛΕΙΑ", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                GlassPanel(Modifier.fillMaxWidth()) {
                    ToolRow(Icons.Rounded.Tune, "Εύκολη τροποποίηση", "Απλές, καθοδηγούμενες επιλογές", "Άνοιγμα") { selectedTab = 0 }
                    Divider(color = Color.White.copy(.08f), modifier = Modifier.padding(vertical = 14.dp))
                    ToolRow(Icons.Rounded.Code, "Expert Mode", "Επεξεργασία και έλεγχος JSON", "Άνοιγμα") { selectedTab = 1 }
                    Divider(color = Color.White.copy(.08f), modifier = Modifier.padding(vertical = 14.dp))
                    ToolRow(Icons.Rounded.Backup, "Αντίγραφα ασφαλείας", "Προστασία πριν από κάθε αλλαγή", "Προβολή") { selectedTab = 2 }
                }
                GlassPanel(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.FolderOpen, null, tint = Cyan)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Δεν έχει επιλεγεί αρχείο", color = Ice, fontWeight = FontWeight.SemiBold)
                            Text("Εισήγαγε ένα save για να ξεκινήσεις.", color = Muted, fontSize = 12.sp)
                        }
                        Surface(color = Cyan, shape = RoundedCornerShape(14.dp)) {
                            Text("Εισαγωγή", color = Ink, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                GlassPanel(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        NavItem(Icons.Rounded.Home, "Αρχική", selectedTab == 0) { selectedTab = 0 }
                        NavItem(Icons.Rounded.Code, "Expert", selectedTab == 1) { selectedTab = 1 }
                        NavItem(Icons.Rounded.Backup, "Backups", selectedTab == 2) { selectedTab = 2 }
                    }
                }
                Text("TocaSave X · 0.1.0", color = Muted.copy(.65f), fontSize = 10.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 8.dp))
            }
            if (showInfo) AlertDialog(
                onDismissRequest = { showInfo = false },
                containerColor = Color(0xFF102B38),
                title = { Text("Σχετικά με το TocaSave X", color = Ice) },
                text = { Text("Το TocaSave X είναι εργαλείο εισαγωγής και επιθεώρησης αρχείων αποθήκευσης. Δεν παρακάμπτει αγορές ή ελέγχους πληρωμών.", color = Muted) },
                confirmButton = { TextButton(onClick = { showInfo = false }) { Text("Εντάξει", color = Cyan) } }
            )
        }
    }
}

@Composable
private fun GlassPanel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.clip(RoundedCornerShape(26.dp))
        .background(Brush.linearGradient(listOf(Color.White.copy(.105f), Glass, Color(0xFF0B2632).copy(.78f))))
        .border(1.dp, Brush.linearGradient(listOf(Color.White.copy(.24f), Cyan.copy(.12f), Color.White.copy(.04f))), RoundedCornerShape(26.dp))
        .padding(18.dp), content = content)
}

@Composable
private fun GlassIconButton(icon: ImageVector, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.White.copy(.08f)).border(1.dp, Color.White.copy(.16f), CircleShape)) {
        Icon(icon, null, tint = Cyan)
    }
}

@Composable
private fun ToolRow(icon: ImageVector, title: String, subtitle: String, action: String, onClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Cyan.copy(.12f)), Alignment.Center) { Icon(icon, null, tint = Cyan) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Ice, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
        TextButton(onClick = onClick) { Text(action, color = Cyan, fontSize = 12.sp) }
    }
}

@Composable
private fun NavItem(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = if (selected) Cyan else Muted, modifier = Modifier.size(21.dp))
            Text(label, color = if (selected) Cyan else Muted, fontSize = 10.sp)
        }
    }
}
