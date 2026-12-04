package com.tocasavex

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Ink = Color(0xFF06151D)
private val Cyan = Color(0xFF65E8FF)
private val Ice = Color(0xFFBDF7FF)
private val Muted = Color(0xFFA8C9D2)
private val Glass = Color(0xFF153441).copy(alpha = 0.62f)
private const val MAX_FILE_BYTES = 10 * 1024 * 1024

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(7, 25, 35)
        window.navigationBarColor = android.graphics.Color.rgb(6, 21, 29)
        window.decorView.systemUiVisibility = 0
        setContent { TocaSaveXApp() }
    }
}

private fun parseJson(source: String): Any {
    val tokener = JSONTokener(source)
    val value = tokener.nextValue()
    require(tokener.nextClean() == '\u0000') { "Υπάρχουν επιπλέον δεδομένα μετά το JSON." }
    require(value is JSONObject || value is JSONArray) { "Το αρχείο πρέπει να περιέχει JSON object ή array." }
    return value
}

private fun prettyJson(source: String): String = when (val value = parseJson(source)) {
    is JSONObject -> value.toString(2)
    is JSONArray -> value.toString(2)
    else -> source
}

private fun displayName(context: Context, uri: Uri): String {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0) return cursor.getString(index)
        }
    }
    return uri.lastPathSegment?.substringAfterLast('/') ?: "save.json"
}

@Composable
private fun TocaSaveXApp() {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showInfo by remember { mutableStateOf(false) }
    var fileName by remember { mutableStateOf<String?>(null) }
    var json by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Επίλεξε ένα αρχείο JSON για να ξεκινήσεις.") }
    var valid by remember { mutableStateOf<Boolean?>(null) }
    var backups by remember { mutableStateOf(emptyList<File>()) }

    fun refreshBackups() {
        backups = File(context.filesDir, "backups").listFiles()
            ?.filter { it.isFile && it.extension == "json" }?.sortedByDescending { it.lastModified() } ?: emptyList()
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) runCatching {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: error("Δεν ήταν δυνατή η ανάγνωση.")
            require(bytes.size <= MAX_FILE_BYTES) { "Το αρχείο είναι μεγαλύτερο από 10 MB." }
            json = bytes.toString(Charsets.UTF_8)
            fileName = displayName(context, uri)
            valid = runCatching { parseJson(json) }.isSuccess
            status = if (valid == true) "Το αρχείο εισήχθη και το JSON είναι έγκυρο." else "Το αρχείο εισήχθη, αλλά το JSON χρειάζεται έλεγχο."
            selectedTab = 0
        }.onFailure { status = "Σφάλμα εισαγωγής: \${it.message ?: "Άγνωστο σφάλμα"}" }
    }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) runCatching {
            parseJson(json)
            context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray(Charsets.UTF_8)) } ?: error("Δεν ήταν δυνατή η αποθήκευση.")
            status = "Το JSON εξήχθη επιτυχώς."
        }.onFailure { status = "Σφάλμα εξαγωγής: \${it.message ?: "Άγνωστο σφάλμα"}" }
    }

    LaunchedEffect(Unit) { refreshBackups() }

    MaterialTheme(colorScheme = darkColorScheme(primary = Cyan, onPrimary = Ink, background = Ink, surface = Color(0xFF102630), onSurface = Ice)) {
        Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF071923), Color(0xFF0B2B39), Color(0xFF06131D))))) {
            Box(Modifier.size(260.dp).offset(x = 190.dp, y = (-65).dp).blur(90.dp).background(Cyan.copy(.22f), CircleShape))
            Box(Modifier.size(220.dp).offset(x = (-90).dp, y = 410.dp).blur(90.dp).background(Color(0xFF168DB0).copy(.20f), CircleShape))
            Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("TOCA", color = Ice, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                        Text("SAVE X", color = Cyan, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    GlassIconButton(Icons.Rounded.Info) { showInfo = true }
                }
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    when (selectedTab) {
                        0 -> HomeScreen(fileName, status, valid, { importLauncher.launch(arrayOf("*/*")) }, { selectedTab = 1 }, { selectedTab = 2 }, { selectedTab = 3 })
                        1 -> EasyScreen(fileName, json, valid, status,
                            { runCatching { json = prettyJson(json); valid = true; status = "Το JSON μορφοποιήθηκε." }.onFailure { valid = false; status = "Μη έγκυρο JSON: \${it.message}" } },
                            { importLauncher.launch(arrayOf("*/*")) },
                            { if (json.isNotBlank()) exportLauncher.launch(fileName?.substringBeforeLast('.')?.plus("_edited.json") ?: "save_edited.json") })
                        2 -> ExpertScreen(fileName, json, status, valid,
                            { json = it; valid = null; status = "Υπάρχουν μη αποθηκευμένες αλλαγές." },
                            { runCatching { parseJson(json) }.onSuccess { valid = true; status = "Το JSON είναι έγκυρο." }.onFailure { valid = false; status = "Σφάλμα JSON: \${it.message}" } },
                            { if (json.isNotBlank()) exportLauncher.launch(fileName?.substringBeforeLast('.')?.plus("_edited.json") ?: "save_edited.json") },
                            { importLauncher.launch(arrayOf("*/*")) })
                        else -> BackupScreen(backups, json.isNotBlank(),
                            {
                                runCatching {
                                    parseJson(json)
                                    val dir = File(context.filesDir, "backups").apply { mkdirs() }
                                    val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                                    File(dir, "backup_$stamp.json").writeText(json, Charsets.UTF_8)
                                    refreshBackups()
                                    status = "Το αντίγραφο ασφαλείας δημιουργήθηκε."
                                }.onFailure { status = "Δεν δημιουργήθηκε backup: \${it.message}" }
                            },
                            { backup ->
                                runCatching {
                                    json = backup.readText(Charsets.UTF_8); parseJson(json)
                                    fileName = backup.name; valid = true
                                    status = "Το backup φορτώθηκε στον editor. Κάνε εξαγωγή για αποθήκευση."
                                    selectedTab = 2
                                }.onFailure { status = "Αποτυχία επαναφοράς: \${it.message}" }
                            },
                            { backup ->
                                runCatching { json = backup.readText(Charsets.UTF_8); parseJson(json); exportLauncher.launch(backup.name) }
                                    .onFailure { status = "Αποτυχία εξαγωγής: \${it.message}" }
                            })
                    }
                }
                GlassPanel(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        NavItem(Icons.Rounded.Home, "Αρχική", selectedTab == 0) { selectedTab = 0 }
                        NavItem(Icons.Rounded.Tune, "Εύκολα", selectedTab == 1) { selectedTab = 1 }
                        NavItem(Icons.Rounded.Code, "Expert", selectedTab == 2) { selectedTab = 2 }
                        NavItem(Icons.Rounded.Backup, "Backups", selectedTab == 3) { selectedTab = 3; refreshBackups() }
                    }
                }
                Text("TocaSave X · 0.2.0", color = Muted.copy(.65f), fontSize = 10.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 4.dp))
            }
            if (showInfo) AlertDialog(
                onDismissRequest = { showInfo = false }, containerColor = Color(0xFF102B38),
                title = { Text("Σχετικά με το TocaSave X", color = Ice) },
                text = { Text("Επεξεργάζεται αρχεία JSON που επιλέγεις εσύ. Δεν αποκτά πρόσβαση στα ιδιωτικά δεδομένα άλλων εφαρμογών και δεν παρακάμπτει αγορές.", color = Muted) },
                confirmButton = { TextButton(onClick = { showInfo = false }) { Text("Εντάξει", color = Cyan) } }
            )
        }
    }
}

@Composable
private fun HomeScreen(fileName: String?, status: String, valid: Boolean?, onImport: () -> Unit, onEasy: () -> Unit, onExpert: () -> Unit, onBackups: () -> Unit) {
    GlassPanel(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(46.dp).clip(RoundedCornerShape(16.dp)).background(Cyan.copy(.14f)), Alignment.Center) { Icon(Icons.Rounded.AutoAwesome, null, tint = Cyan) }
            Column(Modifier.weight(1f)) {
                Text("Το save σου, στα μέτρα σου.", color = Ice, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("Εισαγωγή · Έλεγχος · Αντίγραφα ασφαλείας", color = Muted, fontSize = 11.sp)
            }
        }
    }
    Text("ΕΡΓΑΛΕΙΑ", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
    GlassPanel(Modifier.fillMaxWidth()) {
        ToolRow(Icons.Rounded.Tune, "Εύκολη λειτουργία", "Έλεγχος και μορφοποίηση JSON", "Άνοιγμα", onEasy)
        Divider(color = Color.White.copy(.08f))
        ToolRow(Icons.Rounded.Code, "Expert Mode", "Επεξεργασία JSON με validation", "Άνοιγμα", onExpert)
        Divider(color = Color.White.copy(.08f))
        ToolRow(Icons.Rounded.Backup, "Αντίγραφα ασφαλείας", "Δημιουργία και επαναφορά backups", "Προβολή", onBackups)
    }
    GlassPanel(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.FolderOpen, null, tint = Cyan); Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(fileName ?: "Δεν έχει επιλεγεί αρχείο", color = Ice, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(if (fileName == null) "Επίλεξε ένα save JSON από τη συσκευή." else status, color = Muted, fontSize = 11.sp)
            }
            Button(onClick = onImport, colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Ink), shape = RoundedCornerShape(13.dp)) { Text("Εισαγωγή", fontWeight = FontWeight.Bold) }
        }
        if (fileName != null) StatusLine(valid)
    }
    Text("Οι αλλαγές εξαρτώνται από την πραγματική δομή του save. Δεν επινοούνται πεδία παιχνιδιού.", color = Muted, fontSize = 11.sp)
}

@Composable
private fun EasyScreen(fileName: String?, json: String, valid: Boolean?, status: String, onFormat: () -> Unit, onImport: () -> Unit, onExport: () -> Unit) {
    ScreenHeading("Εύκολη λειτουργία", "Απλά εργαλεία για το αρχείο σου.")
    GlassPanel(Modifier.fillMaxWidth()) {
        Text(fileName ?: "Δεν έχει φορτωθεί αρχείο", color = Ice, fontWeight = FontWeight.Bold)
        Text(if (json.isBlank()) "Κάνε εισαγωγή ενός JSON save για να ξεκινήσεις." else status, color = Muted, fontSize = 12.sp)
        StatusLine(valid)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onImport, colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Ink)) { Text("Εισαγωγή") }
            OutlinedButton(onClick = onFormat, enabled = json.isNotBlank(), colors = ButtonDefaults.outlinedButtonColors(contentColor = Cyan)) { Text("Μορφοποίηση") }
        }
        OutlinedButton(onClick = onExport, enabled = json.isNotBlank() && valid == true, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = Cyan)) {
            Icon(Icons.Rounded.FileDownload, null); Spacer(Modifier.width(6.dp)); Text("Εξαγωγή αρχείου")
        }
    }
    GlassPanel(Modifier.fillMaxWidth()) {
        Text("Τι κάνει;", color = Ice, fontWeight = FontWeight.Bold)
        Text("Ελέγχει αν το αρχείο είναι έγκυρο JSON και το μορφοποιεί. Δεν αλλάζει άγνωστες ρυθμίσεις ή δεδομένα παιχνιδιού.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun ExpertScreen(fileName: String?, json: String, status: String, valid: Boolean?, onChange: (String) -> Unit, onValidate: () -> Unit, onExport: () -> Unit, onImport: () -> Unit) {
    ScreenHeading("Expert Mode", "Άμεση επεξεργασία του JSON save.")
    GlassPanel(Modifier.fillMaxWidth()) {
        Text(fileName ?: "Δεν έχει φορτωθεί αρχείο", color = Ice, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        OutlinedTextField(
            value = json, onValueChange = onChange, modifier = Modifier.fillMaxWidth().heightIn(min = 260.dp, max = 520.dp),
            placeholder = { Text("Κάνε εισαγωγή JSON ή επικόλλησε εδώ…", color = Muted) },
            textStyle = MaterialTheme.typography.bodySmall.copy(color = Ice),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Cyan, unfocusedBorderColor = Muted.copy(.35f), cursorColor = Cyan, focusedTextColor = Ice, unfocusedTextColor = Ice)
        )
        Text(status, color = Muted, fontSize = 11.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onValidate, enabled = json.isNotBlank(), colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Ink)) { Icon(Icons.Rounded.CheckCircle, null); Spacer(Modifier.width(5.dp)); Text("Έλεγχος") }
            OutlinedButton(onClick = onImport, colors = ButtonDefaults.outlinedButtonColors(contentColor = Cyan)) { Text("Άνοιγμα") }
        }
        OutlinedButton(onClick = onExport, enabled = json.isNotBlank() && valid == true, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = Cyan)) {
            Icon(Icons.Rounded.Save, null); Spacer(Modifier.width(6.dp)); Text("Εξαγωγή JSON")
        }
        StatusLine(valid)
    }
    Text("Οι αλλαγές μένουν στην εφαρμογή μέχρι να κάνεις εξαγωγή. Το αρχικό αρχείο δεν αντικαθίσταται.", color = Muted, fontSize = 11.sp)
}

@Composable
private fun BackupScreen(backups: List<File>, hasFile: Boolean, onCreate: () -> Unit, onRestore: (File) -> Unit, onExport: (File) -> Unit) {
    ScreenHeading("Αντίγραφα ασφαλείας", "Τα backups αποθηκεύονται ιδιωτικά στη συσκευή.")
    GlassPanel(Modifier.fillMaxWidth()) {
        Text("Δημιουργία backup", color = Ice, fontWeight = FontWeight.Bold)
        Text(if (hasFile) "Αποθήκευσε αντίγραφο του τρέχοντος JSON." else "Πρώτα εισήγαγε ένα αρχείο JSON.", color = Muted, fontSize = 12.sp)
        Button(onClick = onCreate, enabled = hasFile, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Ink)) { Icon(Icons.Rounded.Backup, null); Spacer(Modifier.width(7.dp)); Text("Δημιουργία αντιγράφου") }
    }
    Text("ΑΠΟΘΗΚΕΥΜΕΝΑ BACKUPS (\${backups.size})", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    if (backups.isEmpty()) GlassPanel(Modifier.fillMaxWidth()) { Text("Δεν υπάρχουν backups ακόμη.", color = Muted, fontSize = 13.sp) }
    backups.forEach { backup ->
        GlassPanel(Modifier.fillMaxWidth()) {
            Text(backup.name, color = Ice, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text("\${backup.length() / 1024} KB · \${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(backup.lastModified()))}", color = Muted, fontSize = 11.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onRestore(backup) }, colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Ink)) { Text("Επαναφορά") }
                OutlinedButton(onClick = { onExport(backup) }, colors = ButtonDefaults.outlinedButtonColors(contentColor = Cyan)) { Text("Εξαγωγή") }
            }
        }
    }
    Text("Η επαναφορά φορτώνει το αντίγραφο στον editor· κάνε εξαγωγή για να το αποθηκεύσεις.", color = Muted, fontSize = 11.sp)
}

@Composable
private fun ScreenHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, color = Ice, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun StatusLine(valid: Boolean?) {
    val label = when (valid) { true -> "Έγκυρο JSON"; false -> "Χρειάζεται έλεγχος"; null -> "Δεν έχει γίνει έλεγχος" }
    val tint = when (valid) { true -> Color(0xFF7DE6B0); false -> Color(0xFFFFA38F); null -> Muted }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        Icon(if (valid == true) Icons.Rounded.CheckCircle else Icons.Rounded.Info, null, tint = tint, modifier = Modifier.size(16.dp))
        Text(label, color = tint, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun GlassPanel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color.White.copy(.105f), Glass, Color(0xFF0B2632).copy(.78f))))
            .border(1.dp, Brush.linearGradient(listOf(Color.White.copy(.24f), Cyan.copy(.12f), Color.White.copy(.04f))), RoundedCornerShape(24.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp), content = content
    )
}

@Composable
private fun GlassIconButton(icon: ImageVector, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(46.dp).clip(CircleShape).background(Color.White.copy(.08f)).border(1.dp, Color.White.copy(.16f), CircleShape)) {
        Icon(icon, null, tint = Cyan)
    }
}

@Composable
private fun ToolRow(icon: ImageVector, title: String, subtitle: String, action: String, onClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(13.dp)).background(Cyan.copy(.12f)), Alignment.Center) { Icon(icon, null, tint = Cyan) }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Ice, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(subtitle, color = Muted, fontSize = 10.sp)
        }
        TextButton(onClick = onClick) { Text(action, color = Cyan, fontSize = 11.sp) }
    }
}

@Composable
private fun NavItem(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    TextButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 7.dp, vertical = 5.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = if (selected) Cyan else Muted, modifier = Modifier.size(20.dp))
            Text(label, color = if (selected) Cyan else Muted, fontSize = 9.sp)
        }
    }
}
