package com.hanse021.telfind

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.hanse021.telfind.data.*
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private val Red = Color(0xFFFE0000)
private val DeepRed = Color(0xFFB30000)
private val Ink = Color(0xFF333333)
private val Muted = Color(0xFF808080)
private val Page = Color(0xFFEFEFEF)
private val Surface = Color(0xFFFFFFFF)
private val Line = Color(0xFFD9D9D9)
private val SoftRed = Color(0xFFFFEEEE)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(239, 239, 239)
        window.navigationBarColor = android.graphics.Color.WHITE
        window.decorView.systemUiVisibility =
            android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        setContent { TelFindTheme { TelFindApp() } }
    }
}

@Composable
private fun TelFindTheme(content: @Composable () -> Unit) {
    val colors = lightColorScheme(
        primary = Red,
        onPrimary = Color.White,
        secondary = DeepRed,
        background = Page,
        surface = Surface,
        onBackground = Ink,
        onSurface = Ink,
        error = DeepRed
    )
    MaterialTheme(colorScheme = colors, typography = Typography(), content = content)
}

@Composable
private fun TelFindApp() {
    val context = LocalContext.current
    var user by remember { mutableStateOf<User?>(null) }
    var checkingSession by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        val token = ApiClient.token(context)
        if (!token.isNullOrBlank()) {
            runCatching { ApiClient.service(context).me().user }
                .onSuccess { user = it }
                .onFailure { ApiClient.clearSession(context) }
        }
        checkingSession = false
    }
    when {
        checkingSession -> LoadingScreen("Menyiapkan TelFind...")
        user == null -> LoginScreen(onLoggedIn = { user = it })
        user!!.role == "admin" -> AdminShell(user = user!!, onLogout = { ApiClient.clearSession(context); user = null })
        else -> StudentShell(user = user!!, onLogout = { ApiClient.clearSession(context); user = null })
    }
}

@Composable
private fun LoginScreen(onLoggedIn: (User) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var username by remember { mutableStateOf("student") }
    var password by remember { mutableStateOf("Student123!") }
    var error by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize().background(Page), contentAlignment = Alignment.Center) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp).clip(RoundedCornerShape(22.dp)).background(Surface).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BrandMark(size = 66.dp)
            Spacer(Modifier.height(13.dp))
            Text("TelFind", fontSize = 29.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            Text("SCHOOL LOST & FOUND", fontSize = 10.sp, letterSpacing = 2.sp, color = Muted)
            Spacer(Modifier.height(28.dp))
            Text("Selamat datang!", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text("Masuk untuk menemukan atau melaporkan barang.", fontSize = 12.sp, color = Muted)
            Spacer(Modifier.height(24.dp))
            AppTextField(value = username, onValueChange = { username = it }, label = "Username atau email", leading = { Icon(Icons.Default.Person, null) })
            Spacer(Modifier.height(12.dp))
            AppTextField(value = password, onValueChange = { password = it }, label = "Password", leading = { Icon(Icons.Default.Lock, null) }, visual = PasswordVisualTransformation())
            if (error.isNotBlank()) ErrorBox(error)
            Spacer(Modifier.height(18.dp))
            Button(onClick = {
                scope.launch {
                    loading = true; error = ""
                    try {
                        val response = ApiClient.service(context).login(mapOf("username" to username.trim(), "password" to password))
                        ApiClient.saveToken(context, response.token)
                        onLoggedIn(response.user)
                    } catch (e: Throwable) { error = e.readableMessage() }
                    finally { loading = false }
                }
            }, enabled = !loading && username.isNotBlank() && password.isNotBlank(), modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = Red), shape = RoundedCornerShape(12.dp)) {
                if (loading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text("Masuk", fontWeight = FontWeight.Bold)
                if (!loading) Spacer(Modifier.width(8.dp)); if (!loading) Icon(Icons.Default.ArrowForward, null)
            }
            Spacer(Modifier.height(18.dp))
            Text("AKUN DEMO", fontSize = 10.sp, color = Muted, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DemoButton("Siswa") { username = "student"; password = "Student123!" }
                DemoButton("Admin") { username = "admin"; password = "Admin123!" }
                DemoButton("Penemu") { username = "finder"; password = "Finder123!" }
            }
            Spacer(Modifier.height(16.dp))
            Text("Gunakan akun demo atau akun sekolah yang disediakan admin.", fontSize = 10.sp, color = Muted)
        }
    }
}

@Composable
private fun DemoButton(label: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp), shape = RoundedCornerShape(9.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
        Text(label, fontSize = 11.sp, color = DeepRed)
    }
}

private data class NavItem(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
private fun StudentShell(user: User, onLogout: () -> Unit) {
    var selected by remember { mutableIntStateOf(0) }
    var detailId by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        NavItem("Beranda", Icons.Default.Home), NavItem("Cari", Icons.Default.Search),
        NavItem("Lapor", Icons.Default.AddCircle), NavItem("Aktivitas", Icons.Default.History),
        NavItem("Akun", Icons.Default.Person)
    )
    Scaffold(
        containerColor = Page,
        bottomBar = {
            NavigationBar(containerColor = Surface, tonalElevation = 8.dp) {
                tabs.forEachIndexed { index, item ->
                    NavigationBarItem(selected = selected == index && detailId == 0, onClick = { selected = index; detailId = 0 }, icon = { Icon(item.icon, null) }, label = { Text(item.title, fontSize = 10.sp) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Red, selectedTextColor = Red, indicatorColor = SoftRed))
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            if (detailId != 0) ReportDetailScreen(reportId = detailId, onBack = { detailId = 0 })
            else when (selected) {
                0 -> StudentHome(user, onSearch = { selected = 1 }, onCreate = { selected = 2 }, onOpenReport = { detailId = it })
                1 -> SearchScreen(onOpenReport = { detailId = it })
                2 -> CreateReportScreen(onCreated = { selected = 3 })
                3 -> ActivityScreen()
                else -> ProfileScreen(user, onLogout)
            }
        }
    }
}

@Composable
private fun AdminShell(user: User, onLogout: () -> Unit) {
    var selected by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        NavItem("Ringkasan", Icons.Default.Dashboard), NavItem("Laporan", Icons.Default.Inventory2),
        NavItem("Klaim", Icons.Default.FactCheck), NavItem("Jadwal", Icons.Default.CalendarMonth),
        NavItem("Data", Icons.Default.Tune), NavItem("Akun", Icons.Default.Person)
    )
    Scaffold(containerColor = Page, bottomBar = {
        NavigationBar(containerColor = Surface, tonalElevation = 8.dp) {
            tabs.forEachIndexed { index, item ->
                NavigationBarItem(selected = selected == index, onClick = { selected = index }, icon = { Icon(item.icon, null) }, label = { Text(item.title, fontSize = 9.sp) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Red, selectedTextColor = Red, indicatorColor = SoftRed))
            }
        }
    }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (selected) {
                0 -> AdminDashboard(user)
                1 -> AdminReportsScreen()
                2 -> AdminClaimsScreen()
                3 -> AdminSchedulesScreen()
                4 -> AdminMasterDataScreen()
                else -> ProfileScreen(user, onLogout, isAdmin = true)
            }
        }
    }
}

@Composable
private fun ScreenFrame(title: String, subtitle: String? = null, trailing: (@Composable () -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(Page)) {
        Row(Modifier.fillMaxWidth().background(Surface).padding(horizontal = 20.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
                if (!subtitle.isNullOrBlank()) Text(subtitle, fontSize = 11.sp, color = Muted)
            }
            if (trailing != null) trailing()
        }
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 15.dp).verticalScroll(rememberScrollState()), content = content)
    }
}

@Composable
private fun StudentHome(user: User, onSearch: () -> Unit, onCreate: () -> Unit, onOpenReport: (Int) -> Unit) {
    val context = LocalContext.current
    var reports by remember { mutableStateOf<List<Report>>(emptyList()) }
    var matches by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    suspend fun refresh() {
        loading = true; error = ""
        try {
            reports = ApiClient.service(context).reports().reports.take(5)
            matches = ApiClient.service(context).matches().matches.size
        } catch (e: Throwable) { error = e.readableMessage() }
        loading = false
    }
    LaunchedEffect(user.id) { refresh() }
    ScreenFrame("Halo, ${user.fullName.substringBefore(' ')}!", "Apa yang sedang kamu cari hari ini?", trailing = {
        IconButton(onClick = { scope.launch { refresh() } }) { Icon(Icons.Default.Refresh, contentDescription = "Muat ulang", tint = Red) }
    }) {
        Card(colors = CardDefaults.cardColors(containerColor = Ink), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text("Jangan biarkan barang hilang begitu saja.", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold, lineHeight = 25.sp)
                Spacer(Modifier.height(7.dp))
                Text("Temukan barangmu atau bantu teman sekolah menemukan miliknya.", color = Color(0xFFD0D0D0), fontSize = 11.sp, lineHeight = 17.sp)
                Spacer(Modifier.height(17.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Button(onClick = onSearch, colors = ButtonDefaults.buttonColors(containerColor = Red), shape = RoundedCornerShape(10.dp)) { Icon(Icons.Default.Search, null, Modifier.size(17.dp)); Spacer(Modifier.width(5.dp)); Text("Cari barang", fontSize = 11.sp) }
                    OutlinedButton(onClick = onCreate, border = androidx.compose.foundation.BorderStroke(1.dp, Color.White), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White), shape = RoundedCornerShape(10.dp)) { Icon(Icons.Default.Add, null, Modifier.size(17.dp)); Spacer(Modifier.width(4.dp)); Text("Buat laporan", fontSize = 11.sp) }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Laporan terbaru", reports.size.toString(), Icons.Default.Inventory2, Modifier.weight(1f))
            StatCard("Kecocokan", matches.toString(), Icons.Default.AutoAwesome, Modifier.weight(1f))
        }
        Spacer(Modifier.height(18.dp))
        SectionHeader("Laporan terbaru", action = "Lihat semua", onAction = onSearch)
        when {
            loading -> InlineLoading()
            error.isNotBlank() -> ErrorBox(error)
            reports.isEmpty() -> EmptyState("Belum ada laporan barang yang tersedia.")
            else -> reports.forEach { ReportCard(it, onClick = { onOpenReport(it.id) }) }
        }
    }
}

@Composable
private fun SearchScreen(onOpenReport: (Int) -> Unit) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("") }
    var reports by remember { mutableStateOf<List<Report>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    suspend fun search() {
        loading = true; error = ""
        try { reports = ApiClient.service(context).reports(search = query.ifBlank { null }, type = type.ifBlank { null }).reports }
        catch (e: Throwable) { error = e.readableMessage() }
        loading = false
    }
    LaunchedEffect(Unit) { search() }
    ScreenFrame("Cari Barang", "Cari laporan barang hilang dan temuan") {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.weight(1f), singleLine = true, placeholder = { Text("Nama barang, kategori, lokasi...") }, leadingIcon = { Icon(Icons.Default.Search, null) }, shape = RoundedCornerShape(12.dp))
            Spacer(Modifier.width(7.dp))
            Button(onClick = { scope.launch { search() } }, colors = ButtonDefaults.buttonColors(containerColor = Red), contentPadding = PaddingValues(horizontal = 14.dp)) { Text("Cari") }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            FilterChip(selected = type == "", onClick = { type = ""; scope.launch { search() } }, label = { Text("Semua") })
            FilterChip(selected = type == "lost", onClick = { type = "lost"; scope.launch { search() } }, label = { Text("Hilang") })
            FilterChip(selected = type == "found", onClick = { type = "found"; scope.launch { search() } }, label = { Text("Temuan") })
        }
        Spacer(Modifier.height(8.dp))
        when {
            loading -> InlineLoading()
            error.isNotBlank() -> ErrorBox(error)
            reports.isEmpty() -> EmptyState("Tidak ada laporan yang cocok. Coba kata kunci lain.")
            else -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                reports.forEach { ReportCard(it) { onOpenReport(it.id) } }
            }
        }
    }
}

@Composable
private fun ReportCard(report: Report, onClick: () -> Unit) {
    val context = LocalContext.current
    val fullImage = report.photoUrl.takeIf { it.isNotBlank() }?.let { if (it.startsWith("http")) it else ApiClient.baseUrl(context).trimEnd('/') + it }
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(14.dp), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Row(Modifier.padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
            if (fullImage != null) AsyncImage(model = fullImage, contentDescription = report.itemName, modifier = Modifier.size(82.dp).clip(RoundedCornerShape(10.dp)), contentScale = ContentScale.Crop)
            else Box(Modifier.size(82.dp).clip(RoundedCornerShape(10.dp)).background(SoftRed), contentAlignment = Alignment.Center) { Icon(Icons.Default.Inventory2, null, tint = Red, modifier = Modifier.size(30.dp)) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusTag(if (report.type == "lost") "Barang hilang" else "Barang temuan", if (report.type == "lost") SoftRed else Color(0xFFE8F5EC), if (report.type == "lost") DeepRed else Color(0xFF287A47))
                    Spacer(Modifier.width(5.dp)); StatusTag(report.status.replaceFirstChar { it.uppercase() }, Color(0xFFF0F0F0), Muted)
                }
                Spacer(Modifier.height(7.dp))
                Text(report.itemName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${report.category} • ${report.location}", color = Muted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(report.description, color = Muted, fontSize = 10.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.Default.ChevronRight, null, tint = Muted)
        }
    }
}

@Composable
private fun ReportDetailScreen(reportId: Int, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var report by remember { mutableStateOf<Report?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var claimDetails by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    LaunchedEffect(reportId) {
        loading = true; error = ""
        try { report = ApiClient.service(context).report(reportId).report }
        catch (e: Throwable) { error = e.readableMessage() }
        loading = false
    }
    ScreenFrame("Detail Barang", "Informasi laporan") {
        TextButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null); Text("Kembali") }
        when {
            loading -> InlineLoading()
            error.isNotBlank() -> ErrorBox(error)
            report != null -> {
                val item = report!!
                ReportCard(item, onClick = {})
                Spacer(Modifier.height(12.dp))
                InfoCard("Detail laporan") {
                    InfoLine("Pelapor", item.reporterName)
                    InfoLine("Kategori", item.category)
                    InfoLine("Lokasi", item.location)
                    InfoLine("Tanggal", item.incidentDate)
                    InfoLine("Waktu", item.incidentTime.ifBlank { "Tidak diketahui" })
                    InfoLine("Status", item.status)
                }
                if (item.type == "found" && item.status == "verified") {
                    Spacer(Modifier.height(12.dp))
                    InfoCard("Ajukan klaim kepemilikan") {
                        Text(item.verificationQuestion ?: "Jawab pertanyaan verifikasi dari barang ini.", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        AppTextField(answer, { answer = it }, "Jawaban verifikasi")
                        AppTextField(claimDetails, { claimDetails = it }, "Jelaskan ciri khusus barang milikmu", minLines = 3)
                        if (message.isNotBlank()) ErrorBox(message)
                        Button(onClick = {
                            scope.launch {
                                sending = true; message = ""
                                try {
                                    val result = ApiClient.service(context).createClaim(mapOf("reportId" to item.id, "claimDetails" to claimDetails, "verificationAnswer" to answer))
                                    message = result.message; claimDetails = ""; answer = ""
                                } catch (e: Throwable) { message = e.readableMessage() }
                                sending = false
                            }
                        }, enabled = !sending && answer.isNotBlank() && claimDetails.isNotBlank(), modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Red)) {
                            if (sending) CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp) else Text("Kirim klaim")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateReportScreen(onCreated: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var meta by remember { mutableStateOf(MetaResponse()) }
    var type by remember { mutableStateOf("lost") }
    var itemName by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var incidentDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var incidentTime by remember { mutableStateOf("") }
    var verificationQuestion by remember { mutableStateOf("") }
    var verificationAnswer by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<Category?>(null) }
    var location by remember { mutableStateOf<SchoolLocation?>(null) }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var error by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { photoUri = it }
    LaunchedEffect(Unit) {
        runCatching { ApiClient.service(context).meta() }.onSuccess {
            meta = it; category = it.categories.firstOrNull(); location = it.locations.firstOrNull()
        }.onFailure { error = it.readableMessage() }
    }
    ScreenFrame("Buat Laporan", "Isi data barang secara jelas dan benar") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = type == "lost", onClick = { type = "lost" }, label = { Text("Kehilangan") }, leadingIcon = { Icon(Icons.Default.Search, null) })
            FilterChip(selected = type == "found", onClick = { type = "found" }, label = { Text("Menemukan") }, leadingIcon = { Icon(Icons.Default.Inventory2, null) })
        }
        AppTextField(itemName, { itemName = it }, "Nama barang")
        AppTextField(description, { description = it }, "Deskripsi dan ciri barang", minLines = 3)
        DropdownChooser("Kategori", meta.categories, category, { it.name }, { category = it })
        DropdownChooser("Lokasi kejadian", meta.locations, location, { it.name }, { location = it })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppTextField(incidentDate, { incidentDate = it }, "Tanggal (YYYY-MM-DD)", modifier = Modifier.weight(1f))
            AppTextField(incidentTime, { incidentTime = it }, "Waktu (HH:mm)", modifier = Modifier.weight(1f))
        }
        if (type == "found") {
            InfoCard("Verifikasi pemilik") {
                AppTextField(verificationQuestion, { verificationQuestion = it }, "Pertanyaan rahasia")
                AppTextField(verificationAnswer, { verificationAnswer = it }, "Jawaban rahasia")
            }
        }
        OutlinedButton(onClick = { picker.launch("image/*") }, modifier = Modifier.fillMaxWidth(), border = androidx.compose.foundation.BorderStroke(1.dp, Red)) {
            Icon(Icons.Default.AddPhotoAlternate, null, tint = Red); Spacer(Modifier.width(8.dp)); Text(if (photoUri == null) "Pilih foto barang (opsional)" else "Foto berhasil dipilih", color = DeepRed)
        }
        if (photoUri != null) Text(photoUri.toString().takeLast(38), fontSize = 10.sp, color = Muted)
        if (error.isNotBlank()) ErrorBox(error)
        Button(onClick = {
            scope.launch {
                loading = true; error = ""
                try {
                    val resolver = context.contentResolver
                    val photoPart = photoUri?.let { uri ->
                        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: ByteArray(0)
                        require(bytes.size <= 5 * 1024 * 1024) { "Ukuran foto maksimal 5 MB." }
                        val mime = resolver.getType(uri) ?: "image/jpeg"
                        require(mime in listOf("image/jpeg", "image/png", "image/webp")) { "Foto harus JPG, PNG, atau WEBP." }
                        val extension = when (mime) { "image/png" -> "png"; "image/webp" -> "webp"; else -> "jpg" }
                        val body = bytes.toRequestBody(mime.toMediaType())
                        MultipartBody.Part.createFormData("photo", "telfind-${System.currentTimeMillis()}.$extension", body)
                    }
                    val plain = "text/plain".toMediaType()
                    fun part(value: String) = value.toRequestBody(plain)
                    ApiClient.service(context).createReport(
                        part(type), part(itemName.trim()), part((category?.id ?: 0).toString()), part(description.trim()),
                        part((location?.id ?: 0).toString()), part(incidentDate.trim()), part(incidentTime.trim()),
                        if (type == "found") part(verificationQuestion.trim()) else null,
                        if (type == "found") part(verificationAnswer.trim()) else null,
                        photoPart
                    )
                    onCreated()
                } catch (e: Throwable) { error = e.readableMessage() }
                loading = false
            }
        }, enabled = !loading && itemName.isNotBlank() && description.isNotBlank() && category != null && location != null && incidentDate.isNotBlank() && (type == "lost" || (verificationQuestion.isNotBlank() && verificationAnswer.isNotBlank())), modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = Red)) {
            if (loading) CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp) else Text("Kirim laporan")
        }
    }
}

@Composable
private fun ActivityScreen() {
    val context = LocalContext.current
    var claims by remember { mutableStateOf<List<Claim>>(emptyList()) }
    var schedules by remember { mutableStateOf<List<Schedule>>(emptyList()) }
    var notices by remember { mutableStateOf<List<Notice>>(emptyList()) }
    var matches by remember { mutableStateOf<List<MatchItem>>(emptyList()) }
    var myReports by remember { mutableStateOf<List<Report>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    suspend fun refresh() {
        loading = true; error = ""
        try {
            val api = ApiClient.service(context)
            claims = api.claims().claims; schedules = api.schedules().schedules; notices = api.notifications().notifications; matches = api.matches().matches; myReports = api.reports(mine = "true").reports
        } catch (e: Throwable) { error = e.readableMessage() }
        loading = false
    }
    LaunchedEffect(Unit) { refresh() }
    ScreenFrame("Aktivitas", "Pantau klaim, pengambilan, dan notifikasi", trailing = { IconButton(onClick = { scope.launch { refresh() } }) { Icon(Icons.Default.Refresh, null, tint = Red) } }) {
        if (loading) InlineLoading() else if (error.isNotBlank()) ErrorBox(error) else {
            SectionHeader("Smart Match")
            if (matches.isEmpty()) EmptyState("Belum ada kecocokan otomatis untuk laporanmu.") else matches.take(5).forEach { match ->
                InfoCard("${match.score}% kecocokan") {
                    InfoLine("Laporanmu", match.lostReport.itemName)
                    InfoLine("Barang temuan", match.foundReport.itemName)
                    InfoLine("Lokasi", match.foundReport.location)
                }
            }
            Spacer(Modifier.height(10.dp)); SectionHeader("Laporan saya")
            if (myReports.isEmpty()) EmptyState("Kamu belum membuat laporan.") else myReports.take(8).forEach { ReportCard(it, onClick = {}) }
            Spacer(Modifier.height(10.dp)); SectionHeader("Klaim saya")
            if (claims.isEmpty()) EmptyState("Belum ada klaim.") else claims.forEach { claim -> InfoCard(claim.itemName) {
                InfoLine("Status", claim.status); InfoLine("Diajukan", claim.createdAt); if (claim.adminNote.isNotBlank()) InfoLine("Catatan admin", claim.adminNote)
            } }
            Spacer(Modifier.height(10.dp)); SectionHeader("Jadwal pengambilan")
            if (schedules.isEmpty()) EmptyState("Belum ada jadwal pengambilan.") else schedules.forEach { schedule -> InfoCard(schedule.itemName) {
                InfoLine("Lokasi", schedule.storage); InfoLine("Waktu", schedule.pickupAt); InfoLine("Status", schedule.status)
            } }
            Spacer(Modifier.height(10.dp)); SectionHeader("Notifikasi", action = "Tandai semua dibaca", onAction = {
                scope.launch { runCatching { ApiClient.service(context).markAllNotificationsRead() }; refresh() }
            })
            if (notices.isEmpty()) EmptyState("Belum ada notifikasi.") else notices.forEach { n ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = if (n.isRead) Surface else SoftRed)) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Notifications, null, tint = Red)
                        Spacer(Modifier.width(9.dp)); Column(Modifier.weight(1f)) { Text(n.message, fontSize = 11.sp); Text(n.createdAt, fontSize = 9.sp, color = Muted) }
                        if (!n.isRead) TextButton(onClick = { scope.launch { ApiClient.service(context).markNotificationRead(n.id); refresh() } }) { Text("Baca", fontSize = 10.sp) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileScreen(user: User, onLogout: () -> Unit, isAdmin: Boolean = false) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var fullName by remember { mutableStateOf(user.fullName) }
    var email by remember { mutableStateOf(user.email) }
    var baseUrl by remember { mutableStateOf(ApiClient.baseUrl(context)) }
    var status by remember { mutableStateOf("") }
    var testing by remember { mutableStateOf(false) }
    var registered by remember { mutableStateOf<List<RegisteredItem>>(emptyList()) }
    var newItemName by remember { mutableStateOf("") }
    var newItemDescription by remember { mutableStateOf("") }
    var newItemCategory by remember { mutableStateOf(0) }
    var categories by remember { mutableStateOf<List<Category>>(emptyList()) }
    LaunchedEffect(Unit) {
        runCatching { ApiClient.service(context).meta() }.onSuccess { categories = it.categories; newItemCategory = it.categories.firstOrNull()?.id ?: 0 }
        if (!isAdmin) runCatching { ApiClient.service(context).registeredItems().items }.onSuccess { registered = it }
    }
    ScreenFrame("Akun", "Profil dan pengaturan aplikasi") {
        InfoCard("Profil pengguna") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(54.dp).clip(CircleShape).background(SoftRed), contentAlignment = Alignment.Center) { Text(user.fullName.take(1).uppercase(), color = Red, fontSize = 23.sp, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.width(12.dp)); Column { Text(user.fullName, fontWeight = FontWeight.Bold); Text(if (isAdmin) "Administrator" else "Siswa", fontSize = 11.sp, color = Muted); Text(user.email, fontSize = 10.sp, color = Muted) }
            }
            AppTextField(fullName, { fullName = it }, "Nama lengkap")
            AppTextField(email, { email = it }, "Email")
            Button(onClick = { scope.launch {
                status = ""
                try { ApiClient.service(context).updateProfile(mapOf("fullName" to fullName, "email" to email)); status = "Profil berhasil diperbarui." }
                catch (e: Throwable) { status = e.readableMessage() }
            } }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Red)) { Text("Simpan profil") }
        }
        Spacer(Modifier.height(12.dp))
        InfoCard("Koneksi server") {
            Text("Alamat API digunakan aplikasi untuk berkomunikasi dengan backend TelFind.", fontSize = 10.sp, color = Muted)
            AppTextField(baseUrl, { baseUrl = it }, "Alamat server API")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { runCatching { ApiClient.setBaseUrl(context, baseUrl); status = "Alamat server disimpan." }.onFailure { status = it.message ?: "Alamat tidak valid" } }, modifier = Modifier.weight(1f)) { Text("Simpan alamat") }
                Button(onClick = { scope.launch { testing = true; status = try { ApiClient.service(context).health()["app"]?.toString() ?: "Server aktif" } catch (e: Throwable) { e.readableMessage() }; testing = false } }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Red)) { if (testing) CircularProgressIndicator(Modifier.size(16.dp), color = Color.White) else Text("Tes koneksi") }
            }
        }
        if (!isAdmin) {
            Spacer(Modifier.height(12.dp))
            InfoCard("Barang pribadi terdaftar") {
                Text("Daftarkan barang agar dapat dikenali melalui QR TelFind.", fontSize = 10.sp, color = Muted)
                AppTextField(newItemName, { newItemName = it }, "Nama barang")
                AppTextField(newItemDescription, { newItemDescription = it }, "Deskripsi (opsional)")
                if (categories.isNotEmpty()) DropdownChooser("Kategori", categories, categories.firstOrNull { it.id == newItemCategory }, { it.name }, { newItemCategory = it.id })
                Button(onClick = { scope.launch {
                    try {
                        ApiClient.service(context).createRegisteredItem(mapOf("name" to newItemName, "description" to newItemDescription, "categoryId" to newItemCategory))
                        registered = ApiClient.service(context).registeredItems().items; newItemName = ""; newItemDescription = ""; status = "Barang berhasil didaftarkan."
                    } catch (e: Throwable) { status = e.readableMessage() }
                } }, enabled = newItemName.isNotBlank() && newItemCategory > 0, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Red)) { Text("Daftarkan barang") }
                registered.forEach { item ->
                    Divider(color = Line)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) { Text(item.name, fontWeight = FontWeight.SemiBold, fontSize = 12.sp); Text("${item.category} • ${item.qrCode}", fontSize = 9.sp, color = Muted) }
                        IconButton(onClick = { scope.launch { runCatching { ApiClient.service(context).deleteRegisteredItem(item.id); registered = ApiClient.service(context).registeredItems().items } } }) { Icon(Icons.Default.Delete, null, tint = DeepRed) }
                    }
                }
            }
        }
        if (isAdmin) AdminUsersPanel(currentUserId = user.id)
        if (status.isNotBlank()) Text(status, color = if (status.contains("gagal", true) || status.contains("error", true)) DeepRed else Color(0xFF287A47), fontSize = 11.sp)
        Spacer(Modifier.height(10.dp))
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth(), border = androidx.compose.foundation.BorderStroke(1.dp, DeepRed), colors = ButtonDefaults.outlinedButtonColors(contentColor = DeepRed)) { Icon(Icons.Default.Logout, null); Spacer(Modifier.width(8.dp)); Text("Keluar dari akun") }
        Text("TelFind Android • Versi 1.0.0", modifier = Modifier.fillMaxWidth().padding(top = 16.dp), color = Muted, fontSize = 9.sp)
    }
}

@Composable
private fun AdminDashboard(user: User) {
    val context = LocalContext.current
    var stats by remember { mutableStateOf<AdminStats?>(null) }
    var reports by remember { mutableStateOf<List<Report>>(emptyList()) }
    var error by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(user.id) {
        try { val api = ApiClient.service(context); stats = api.adminStats(); reports = api.reports(status = "pending").reports.take(4) }
        catch (e: Throwable) { error = e.readableMessage() }
        loading = false
    }
    ScreenFrame("Dashboard Admin", "Ringkasan aktivitas TelFind") {
        if (loading) InlineLoading() else if (error.isNotBlank()) ErrorBox(error) else {
            val s = stats ?: AdminStats()
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("Total laporan", s.total.toString(), Icons.Default.Inventory2, Modifier.weight(1f))
                StatCard("Menunggu", s.pending.toString(), Icons.Default.PendingActions, Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("Klaim pending", s.claims.toString(), Icons.Default.FactCheck, Modifier.weight(1f))
                StatCard("Dikembalikan", s.returned.toString(), Icons.Default.CheckCircle, Modifier.weight(1f))
            }
            Spacer(Modifier.height(18.dp)); SectionHeader("Laporan menunggu verifikasi")
            if (reports.isEmpty()) EmptyState("Tidak ada laporan yang menunggu.") else reports.forEach { ReportCard(it, onClick = {}) }
            Spacer(Modifier.height(14.dp)); SectionHeader("Laporan per kategori")
            s.byCategory.take(6).forEach { row ->
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) { Text(row.name, fontSize = 11.sp); Text(row.total.toString(), fontWeight = FontWeight.Bold, color = Red) }
            }
        }
    }
}

@Composable
private fun AdminReportsScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var reports by remember { mutableStateOf<List<Report>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    suspend fun refresh() { loading = true; try { reports = ApiClient.service(context).reports(status = "pending").reports; error = "" } catch (e: Throwable) { error = e.readableMessage() }; loading = false }
    LaunchedEffect(Unit) { refresh() }
    ScreenFrame("Moderasi Laporan", "Verifikasi laporan barang dari siswa", trailing = { IconButton(onClick = { scope.launch { refresh() } }) { Icon(Icons.Default.Refresh, null, tint = Red) } }) {
        if (loading) InlineLoading() else if (error.isNotBlank()) ErrorBox(error) else if (reports.isEmpty()) EmptyState("Semua laporan sudah diperiksa.") else reports.forEach { report ->
            Card(colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                Column(Modifier.padding(13.dp)) {
                    ReportCard(report, onClick = {})
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { scope.launch { runCatching { ApiClient.service(context).updateReportStatus(report.id, mapOf("status" to "rejected")) }; refresh() } }, modifier = Modifier.weight(1f)) { Text("Tolak", color = DeepRed) }
                        Button(onClick = { scope.launch { runCatching { ApiClient.service(context).updateReportStatus(report.id, mapOf("status" to "verified")) }; refresh() } }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Red)) { Text("Verifikasi") }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminClaimsScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var claims by remember { mutableStateOf<List<Claim>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    suspend fun refresh() { loading = true; try { claims = ApiClient.service(context).claims().claims.filter { it.status == "pending" }; error = "" } catch (e: Throwable) { error = e.readableMessage() }; loading = false }
    LaunchedEffect(Unit) { refresh() }
    ScreenFrame("Verifikasi Klaim", "Periksa klaim kepemilikan barang") {
        if (loading) InlineLoading() else if (error.isNotBlank()) ErrorBox(error) else if (claims.isEmpty()) EmptyState("Tidak ada klaim yang menunggu.") else claims.forEach { claim ->
            InfoCard(claim.itemName) {
                InfoLine("Pemohon", claim.claimantName)
                InfoLine("Email", claim.claimantEmail ?: "Tidak tersedia")
                Text(claim.claimDetails, fontSize = 11.sp, color = Ink)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Jawaban verifikasi", fontSize = 10.sp, color = Muted)
                    Spacer(Modifier.weight(1f))
                    StatusTag(if (claim.answerMatch == true) "Cocok" else "Tidak cocok", if (claim.answerMatch == true) Color(0xFFE8F5EC) else SoftRed, if (claim.answerMatch == true) Color(0xFF287A47) else DeepRed)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { scope.launch { runCatching { ApiClient.service(context).updateClaimStatus(claim.id, mapOf("status" to "rejected")) }; refresh() } }, modifier = Modifier.weight(1f)) { Text("Tolak", color = DeepRed) }
                    Button(onClick = { scope.launch { runCatching { ApiClient.service(context).updateClaimStatus(claim.id, mapOf("status" to "approved")) }; refresh() } }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Red)) { Text("Setujui") }
                }
            }
        }
    }
}

@Composable
private fun AdminSchedulesScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var schedules by remember { mutableStateOf<List<Schedule>>(emptyList()) }
    var meta by remember { mutableStateOf(MetaResponse()) }
    var claimId by remember { mutableStateOf("") }
    var storageId by remember { mutableIntStateOf(0) }
    var pickupAt by remember { mutableStateOf(LocalDateTime.now().plusDays(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"))) }
    var error by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    suspend fun refresh() {
        loading = true
        try { val api = ApiClient.service(context); schedules = api.schedules().schedules; meta = api.meta(); if (storageId == 0) storageId = meta.storageLocations.firstOrNull()?.id ?: 0; error = "" }
        catch (e: Throwable) { error = e.readableMessage() }
        loading = false
    }
    LaunchedEffect(Unit) { refresh() }
    ScreenFrame("Jadwal Pengambilan", "Buat dan selesaikan jadwal penyerahan barang") {
        InfoCard("Buat jadwal baru") {
            AppTextField(claimId, { claimId = it }, "ID klaim yang sudah disetujui", keyboardType = KeyboardType.Number)
            if (meta.storageLocations.isNotEmpty()) DropdownChooser("Lokasi penyimpanan", meta.storageLocations, meta.storageLocations.firstOrNull { it.id == storageId }, { it.name }, { storageId = it.id })
            AppTextField(pickupAt, { pickupAt = it }, "Waktu (YYYY-MM-DDTHH:mm)")
            Button(onClick = { scope.launch {
                try { ApiClient.service(context).createSchedule(mapOf("claimId" to claimId.toInt(), "storageId" to storageId, "pickupAt" to pickupAt)); claimId = ""; refresh() }
                catch (e: Throwable) { error = e.readableMessage() }
            } }, enabled = claimId.toIntOrNull() != null && storageId > 0 && pickupAt.isNotBlank(), modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Red)) { Text("Buat jadwal") }
        }
        Spacer(Modifier.height(14.dp)); SectionHeader("Daftar jadwal")
        if (loading) InlineLoading() else if (schedules.isEmpty()) EmptyState("Belum ada jadwal.") else schedules.forEach { item ->
            InfoCard(item.itemName) {
                InfoLine("Pemohon", item.claimantName); InfoLine("Lokasi", item.storage); InfoLine("Waktu", item.pickupAt); InfoLine("Status", item.status)
                if (item.status == "scheduled") Button(onClick = { scope.launch { runCatching { ApiClient.service(context).updateScheduleStatus(item.id, mapOf("status" to "completed")) }; refresh() } }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Red)) { Text("Konfirmasi barang dikembalikan") }
            }
        }
        if (error.isNotBlank()) ErrorBox(error)
    }
}

private data class AdminMasterEntry(
    val id: Int,
    val name: String,
    val description: String,
    val hours: String = ""
)

@Composable
private fun AdminMasterDataScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var meta by remember { mutableStateOf(MetaResponse()) }
    var selectedKind by remember { mutableStateOf("categories") }
    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var messageIsError by remember { mutableStateOf(false) }
    var showEditor by remember { mutableStateOf(false) }
    var editingId by remember { mutableStateOf<Int?>(null) }
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var hours by remember { mutableStateOf("Senin–Jumat, 07.00–15.00") }
    var deleteTarget by remember { mutableStateOf<AdminMasterEntry?>(null) }

    suspend fun refresh() {
        loading = true
        try {
            meta = ApiClient.service(context).meta()
        } catch (e: Throwable) {
            message = e.readableMessage()
            messageIsError = true
        }
        loading = false
    }

    LaunchedEffect(Unit) { refresh() }

    val entries = when (selectedKind) {
        "categories" -> meta.categories.map { AdminMasterEntry(it.id, it.name, it.description.orEmpty()) }
        "locations" -> meta.locations.map { AdminMasterEntry(it.id, it.name, it.description.orEmpty()) }
        else -> meta.storageLocations.map { AdminMasterEntry(it.id, it.name, it.description.orEmpty(), it.hours.orEmpty()) }
    }
    val sectionTitle = when (selectedKind) {
        "categories" -> "Kategori barang"
        "locations" -> "Lokasi sekolah"
        else -> "Lokasi penyimpanan"
    }

    ScreenFrame(
        "Master Data",
        "Kelola kategori, lokasi sekolah, dan lokasi penyimpanan",
        trailing = {
            IconButton(onClick = { scope.launch { refresh() } }) {
                Icon(Icons.Default.Refresh, contentDescription = "Muat ulang", tint = Red)
            }
        }
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = selectedKind == "categories",
                onClick = { selectedKind = "categories" },
                label = { Text("Kategori", fontSize = 10.sp) }
            )
            FilterChip(
                selected = selectedKind == "locations",
                onClick = { selectedKind = "locations" },
                label = { Text("Lokasi", fontSize = 10.sp) }
            )
            FilterChip(
                selected = selectedKind == "storage",
                onClick = { selectedKind = "storage" },
                label = { Text("Penyimpanan", fontSize = 10.sp) }
            )
        }
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {
                editingId = null
                name = ""
                description = ""
                hours = "Senin–Jumat, 07.00–15.00"
                showEditor = true
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Red),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(7.dp))
            Text("Tambah $sectionTitle")
        }
        if (message.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            if (messageIsError) ErrorBox(message)
            else Text(message, color = Color(0xFF287A47), fontSize = 10.sp)
        }
        Spacer(Modifier.height(12.dp))
        SectionHeader("$sectionTitle (${entries.size})")
        if (loading) {
            InlineLoading()
        } else if (entries.isEmpty()) {
            EmptyState("Belum ada data ${sectionTitle.lowercase()}. Tambahkan data pertama.")
        } else {
            entries.forEach { entry ->
                InfoCard(entry.name) {
                    if (entry.description.isNotBlank()) Text(entry.description, color = Muted, fontSize = 10.sp)
                    if (selectedKind == "storage" && entry.hours.isNotBlank()) InfoLine("Jam layanan", entry.hours)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                editingId = entry.id
                                name = entry.name
                                description = entry.description
                                hours = entry.hours.ifBlank { "Senin–Jumat, 07.00–15.00" }
                                showEditor = true
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Edit")
                        }
                        OutlinedButton(
                            onClick = { deleteTarget = entry },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = DeepRed),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFCACA))
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Hapus")
                        }
                    }
                }
                Spacer(Modifier.height(9.dp))
            }
        }
    }

    if (showEditor) {
        AlertDialog(
            onDismissRequest = { if (!saving) showEditor = false },
            title = { Text(if (editingId == null) "Tambah $sectionTitle" else "Edit $sectionTitle") },
            text = {
                Column(
                    Modifier.fillMaxWidth().heightIn(max = 430.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    AppTextField(name, { name = it }, "Nama")
                    AppTextField(description, { description = it }, "Deskripsi")
                    if (selectedKind == "storage") AppTextField(hours, { hours = it }, "Jam layanan")
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !saving && name.isNotBlank(),
                    onClick = {
                        scope.launch {
                            saving = true
                            message = ""
                            messageIsError = false
                            try {
                                val body = mutableMapOf(
                                    "name" to name.trim(),
                                    "description" to description.trim()
                                )
                                if (selectedKind == "storage") body["hours"] = hours.trim()
                                val api = ApiClient.service(context)
                                if (editingId == null) api.createAdminMaster(selectedKind, body)
                                else api.updateAdminMaster(selectedKind, editingId!!, body)
                                showEditor = false
                                val successMessage = if (editingId == null) "Data berhasil ditambahkan." else "Data berhasil diperbarui."
                                refresh()
                                message = successMessage
                                messageIsError = false
                            } catch (e: Throwable) {
                                message = e.readableMessage()
                                messageIsError = true
                            } finally {
                                saving = false
                            }
                        }
                    }
                ) {
                    if (saving) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                    else Text("Simpan", color = Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditor = false }, enabled = !saving) { Text("Batal") }
            }
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Hapus data?") },
            text = { Text("Data '${target.name}' akan dihapus. Jika sudah digunakan oleh laporan, server akan menolak penghapusan.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        try {
                            ApiClient.service(context).deleteAdminMaster(selectedKind, target.id)
                            deleteTarget = null
                            refresh()
                            message = "Data berhasil dihapus."
                            messageIsError = false
                        } catch (e: Throwable) {
                            message = e.readableMessage()
                            messageIsError = true
                            deleteTarget = null
                        }
                    }
                }) { Text("Hapus", color = DeepRed) }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Batal") } }
        )
    }
}

@Composable
private fun AdminUsersPanel(currentUserId: Int) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var users by remember { mutableStateOf<List<AdminUser>>(emptyList()) }
    var message by remember { mutableStateOf("") }
    var messageIsError by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }

    suspend fun refresh() {
        loading = true
        try {
            users = ApiClient.service(context).adminUsers().users
        } catch (e: Throwable) {
            message = e.readableMessage()
            messageIsError = true
        }
        loading = false
    }

    LaunchedEffect(Unit) { refresh() }

    InfoCard("Pengelolaan pengguna") {
        Text("Ubah peran dan status akun siswa. Akun yang dinonaktifkan tidak dapat login.", fontSize = 10.sp, color = Muted)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = { scope.launch { refresh() } }) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = Red, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text("Muat ulang", color = Red, fontSize = 10.sp)
            }
        }
        if (loading) InlineLoading()
        else if (users.isEmpty()) EmptyState("Belum ada pengguna.")
        else users.forEach { user ->
            Column(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(34.dp).clip(CircleShape).background(SoftRed), contentAlignment = Alignment.Center) {
                        Text(user.fullName.take(1).uppercase(), color = Red, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(9.dp))
                    Column(Modifier.weight(1f)) {
                        Text(user.fullName, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                        Text("${user.username} • ${user.email}", fontSize = 9.sp, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Switch(
                        checked = user.active,
                        enabled = user.id != currentUserId,
                        onCheckedChange = { active ->
                            scope.launch {
                                try {
                                    ApiClient.service(context).updateAdminUser(user.id, mapOf("active" to active))
                                    refresh()
                                    message = "Status akun ${user.username} diperbarui."
                                    messageIsError = false
                                } catch (e: Throwable) { message = e.readableMessage(); messageIsError = true }
                            }
                        }
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Peran akun", fontSize = 10.sp, color = Muted, modifier = Modifier.weight(1f))
                    if (user.id == currentUserId) {
                        Text("Administrator (akun sendiri)", fontSize = 10.sp, color = Muted)
                    } else {
                        Box(Modifier.width(150.dp)) {
                            DropdownChooser(
                                "Peran",
                                listOf("student", "admin"),
                                user.role,
                                { if (it == "admin") "Administrator" else "Siswa" },
                                { role ->
                                    scope.launch {
                                        try {
                                            ApiClient.service(context).updateAdminUser(user.id, mapOf("role" to role))
                                            refresh()
                                            message = "Peran ${user.username} diperbarui."
                                            messageIsError = false
                                        } catch (e: Throwable) { message = e.readableMessage(); messageIsError = true }
                                    }
                                }
                            )
                        }
                    }
                }
            }
            Divider(color = Line)
        }
        if (message.isNotBlank()) {
            Text(message, color = if (messageIsError) DeepRed else Color(0xFF287A47), fontSize = 10.sp)
        }
    }
}

@Composable
private fun BrandMark(size: androidx.compose.ui.unit.Dp = 42.dp) {
    Box(Modifier.size(size).clip(RoundedCornerShape(size / 3)).background(Red), contentAlignment = Alignment.Center) {
        Text("T", color = Color.White, fontSize = (size.value * .58f).sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    leading: (@Composable () -> Unit)? = null,
    visual: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange, label = { Text(label) }, modifier = modifier,
        leadingIcon = leading, visualTransformation = visual,
        minLines = minLines, maxLines = if (minLines == 1) 1 else 5,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(11.dp), colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Red, focusedLabelColor = Red, cursorColor = Red,
            unfocusedBorderColor = Line, focusedContainerColor = Surface, unfocusedContainerColor = Surface
        )
    )
}

@Composable
private fun <T> DropdownChooser(label: String, options: List<T>, selected: T?, title: (T) -> String, onSelect: (T) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Ink)
        Spacer(Modifier.height(4.dp))
        Box {
            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Line), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 13.dp)) {
                Text(selected?.let(title) ?: "Pilih $label", modifier = Modifier.weight(1f), color = Ink, fontSize = 12.sp)
                Icon(Icons.Default.ArrowDropDown, null, tint = Muted)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.heightIn(max = 280.dp).background(Surface)) {
                options.forEach { option -> DropdownMenuItem(text = { Text(title(option), fontSize = 12.sp) }, onClick = { onSelect(option); expanded = false }) }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(14.dp)) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(SoftRed), contentAlignment = Alignment.Center) { Icon(icon, null, tint = Red, modifier = Modifier.size(19.dp)) }
            Spacer(Modifier.width(9.dp))
            Column { Text(label, fontSize = 9.sp, color = Muted); Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink) }
        }
    }
}

@Composable
private fun SectionHeader(title: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(bottom = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.weight(1f))
        if (action != null && onAction != null) TextButton(onClick = onAction, contentPadding = PaddingValues(horizontal = 4.dp)) { Text(action, color = DeepRed, fontSize = 10.sp) }
    }
}

@Composable
private fun InfoCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(14.dp), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Ink)
            content()
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Text(label, color = Muted, fontSize = 10.sp, modifier = Modifier.width(98.dp))
        Text(value, color = Ink, fontSize = 10.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun StatusTag(text: String, bg: Color, fg: Color) {
    Box(Modifier.clip(RoundedCornerShape(6.dp)).background(bg).padding(horizontal = 7.dp, vertical = 4.dp)) { Text(text, color = fg, fontSize = 8.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
private fun ErrorBox(message: String) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEEEE)), shape = RoundedCornerShape(10.dp)) {
        Row(Modifier.padding(11.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.ErrorOutline, null, tint = DeepRed); Spacer(Modifier.width(8.dp)); Text(message, color = DeepRed, fontSize = 10.sp) }
    }
}

@Composable
private fun EmptyState(message: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.Inventory2, null, tint = Muted, modifier = Modifier.size(32.dp))
        Spacer(Modifier.height(8.dp)); Text(message, color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun InlineLoading() {
    Row(Modifier.fillMaxWidth().padding(20.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = Red); Spacer(Modifier.width(10.dp)); Text("Memuat data...", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun LoadingScreen(text: String) {
    Box(Modifier.fillMaxSize().background(Page), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) { BrandMark(58.dp); Spacer(Modifier.height(14.dp)); CircularProgressIndicator(color = Red); Spacer(Modifier.height(10.dp)); Text(text, color = Muted, fontSize = 12.sp) }
    }
}

private fun statusLabel(status: String): String = when (status.lowercase()) {
    "pending" -> "Menunggu"
    "verified" -> "Terverifikasi"
    "claimed" -> "Diklaim"
    "returned" -> "Dikembalikan"
    "expired" -> "Kedaluwarsa"
    "rejected" -> "Ditolak"
    "approved" -> "Disetujui"
    "scheduled" -> "Terjadwal"
    "completed" -> "Selesai"
    "cancelled" -> "Dibatalkan"
    else -> status.replaceFirstChar { it.uppercase() }
}

private fun Throwable.readableMessage(): String {
    if (this is HttpException) {
        val body = runCatching { response()?.errorBody()?.string() }.getOrNull()
        if (!body.isNullOrBlank()) {
            val message = runCatching { JSONObject(body).optString("error") }.getOrNull()
            if (!message.isNullOrBlank()) return message
        }
        return "Server mengembalikan HTTP ${code()}. Periksa koneksi atau data yang dikirim."
    }
    return when {
        message?.contains("Unable to resolve host", true) == true -> "Server tidak ditemukan. Pastikan backend hidup dan alamat API benar."
        message?.contains("Failed to connect", true) == true -> "Tidak dapat terhubung ke server. Pastikan backend berjalan pada port 4000 dan ADB reverse aktif."
        message?.contains("CLEARTEXT", true) == true -> "Koneksi HTTP diblokir. Untuk uji lokal, periksa usesCleartextTraffic pada manifest."
        else -> message ?: "Terjadi kesalahan. Coba lagi."
    }
}
