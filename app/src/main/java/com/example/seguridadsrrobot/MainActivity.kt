@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.seguridadsrrobot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import android.content.Intent
import androidx.activity.enableEdgeToEdge
import com.example.seguridadsrrobot.ui.theme.SeguridadSrRobotTheme
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue as getValueCompose
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.example.seguridadsrrobot.ui.nav.AppNavHost
import com.example.seguridadsrrobot.ui.nav.Dest
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.seguridadsrrobot.ui.UserViewModel
import com.example.seguridadsrrobot.ui.AuthViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Error
import com.example.seguridadsrrobot.ui.screens.LoginScreen
import com.example.seguridadsrrobot.data.UserEntity
import com.example.seguridadsrrobot.data.GoogleAuthService
import com.example.seguridadsrrobot.data.GoogleSignInResult
import com.example.seguridadsrrobot.data.ServiceLocator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class SecurityEvent(val timestampMillis: Long, val intensity: Float)

class MainActivity : ComponentActivity() {
    private lateinit var googleSignInLauncher: ActivityResultLauncher<Intent>
    private lateinit var googleAuthService: GoogleAuthService
    private var authViewModel: AuthViewModel? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Inicializar Google Auth Service
        googleAuthService = GoogleAuthService(this)
        
        // Configurar el launcher para Google Sign-In
        googleSignInLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                handleGoogleSignInResult(result.data)
            }
        }
        
        setContent {
            SeguridadSrRobotTheme(darkTheme = true, dynamicColor = false) {
                val navController = rememberNavController()
                val userViewModel: UserViewModel = viewModel()
                val authViewModel: AuthViewModel = viewModel()
                this@MainActivity.authViewModel = authViewModel
                var selectedDest by remember { mutableStateOf(Dest.Home) }
                
                val isLoggedIn by authViewModel.isLoggedIn.collectAsStateWithLifecycle()
                val currentUserId by authViewModel.currentUserId.collectAsStateWithLifecycle()
                
                            if (!isLoggedIn) {
                // Pantalla de login/registro
                LoginScreen(
                    onLoginSuccess = { userId ->
                        authViewModel.login(userId)
                    },
                    onGoogleSignIn = {
                        startGoogleSignIn()
                    }
                )
                } else {
                    // Aplicación principal
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Panel de Seguridad Sr. Robot", fontSize = 20.sp, fontWeight = FontWeight.Bold) },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                titleContentColor = MaterialTheme.colorScheme.onSurface
                            ),
                                actions = {
                                    // Botón de cerrar sesión
                                    androidx.compose.material3.IconButton(
                                        onClick = {
                                            authViewModel.logout()
                                            selectedDest = Dest.Home
                                        }
                                    ) {
                                        androidx.compose.material3.Icon(
                                            Icons.Default.PowerSettingsNew,
                                            contentDescription = "Cerrar sesión",
                                            tint = Color(0xFFDC2626)
                                        )
                                    }
                                }
                        )
                    },
                    bottomBar = {
                        NavigationBar {
                            Dest.values().forEach { dest ->
                                NavigationBarItem(
                                    selected = selectedDest == dest,
                                    onClick = {
                                        selectedDest = dest
                                        navController.navigate(dest.route) {
                                            launchSingleTop = true
                                            restoreState = true
                                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                                        }
                                    },
                                    icon = { androidx.compose.material3.Icon(dest.icon, contentDescription = dest.label) },
                                    label = { Text(dest.label) }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    // Fondo con gradiente vistoso
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.surface,
                                        MaterialTheme.colorScheme.surfaceVariant,
                                        MaterialTheme.colorScheme.background
                                    )
                                )
                            )
                    )

                    AppNavHost(
                        navController = navController,
                        home = { DashboardScreen(userViewModel) },
                        logs = { LogsScreen(Modifier.padding(innerPadding)) },
                        photos = { PhotosScreen(Modifier.padding(innerPadding)) },
                        profile = { ProfileOrRegister(Modifier.padding(innerPadding), userViewModel) }
                    )
                }
            }
        }
        }
    }
    
    private fun handleGoogleSignInResult(data: Intent?) {
        lifecycleScope.launch {
            when (val result = googleAuthService.handleSignInResult(data)) {
                is GoogleSignInResult.Success -> {
                    val account = result.account
                    // Crear o actualizar usuario en la base de datos
                    val db = ServiceLocator.provideDatabase(this@MainActivity)
                    val existingUser = db.userDao().getUserByUsername(account.email ?: "")
                    
                    val user = if (existingUser != null) {
                        existingUser
                    } else {
                        val newUser = UserEntity(
                            username = account.email ?: "",
                            displayName = account.displayName ?: "",
                            email = account.email ?: "",
                            password = "" // No necesitamos contraseña para Google
                        )
                        val userId = db.userDao().upsert(newUser)
                        db.userDao().getUserById(userId)
                    }
                    
                    user?.let { userEntity -> 
                        // Actualizar el estado de login
                        authViewModel?.login(userEntity.id)
                    } ?: run {
                        // Si no se pudo obtener el usuario, usar el ID directamente
                        val userId = if (existingUser != null) {
                            existingUser.id
                        } else {
                            db.userDao().upsert(UserEntity(
                                username = account.email ?: "",
                                displayName = account.displayName ?: "",
                                email = account.email ?: "",
                                password = ""
                            ))
                        }
                        authViewModel?.login(userId)
                    }
                }
                is GoogleSignInResult.Error -> {
                    // Manejar error
                    println("Error en Google Sign-In: ${result.message}")
                }
            }
        }
    }
    
    private fun startGoogleSignIn() {
        val signInIntent = googleAuthService.getSignInIntent()
        googleSignInLauncher.launch(signInIntent)
    }
}

@Composable
fun DashboardScreen(userViewModel: UserViewModel? = null) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val db = remember { com.example.seguridadsrrobot.data.ServiceLocator.provideDatabase(context) }
    val userState = userViewModel?.uiState?.collectAsStateWithLifecycle()

    var monitoringEnabled by remember { mutableStateOf(false) }
    val events = remember { mutableStateListOf<SecurityEvent>() }
    var feedJob by remember { mutableStateOf<Job?>(null) }
    
    // Métricas de seguridad
    var totalMonitoringHours by remember { mutableStateOf(0) }
    var totalEvents by remember { mutableStateOf(0) }
    var criticalEvents by remember { mutableStateOf(0) }
    var averageResponseTime by remember { mutableStateOf(0.0) }

    LaunchedEffect(monitoringEnabled) {
        feedJob?.cancel()
        if (monitoringEnabled) {
            feedJob = scope.launch {
                while (isActive) {
                    val now = System.currentTimeMillis()
                    if (isWithinAllowedWindows(now)) {
                        val intensity = (20..100).random() / 100f
                        val event = SecurityEvent(now, intensity)
                        events.add(event)
                        
                        // Actualizar métricas
                        totalEvents++
                        if (intensity > 0.7f) criticalEvents++
                        totalMonitoringHours = (events.size / 3600) + 1
                        averageResponseTime = events.takeLast(10).map { it.intensity }.average()
                        
                        // Persistir en Room si hay usuario
                        val uid = userState?.value?.currentUserId ?: 0L
                        db.securityEventDao().insert(
                            com.example.seguridadsrrobot.data.SecurityEventEntity(
                                userId = uid,
                                timestampMillis = event.timestampMillis,
                                intensity = event.intensity
                            )
                        )
                    }
                    delay(1000)
                }
            }
        }
    }

    LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
            // Header con estado del sistema
            SecurityStatusHeader(
                    monitoringEnabled = monitoringEnabled,
                    onToggle = { monitoringEnabled = !monitoringEnabled }
                )
            }

            item {
            // Métricas principales en grid
            SecurityMetricsGrid(
                totalMonitoringHours = totalMonitoringHours,
                totalEvents = totalEvents,
                criticalEvents = criticalEvents,
                averageResponseTime = averageResponseTime
            )
            }

            item {
            // Gráfico de actividad en tiempo real
            RealTimeActivityChart(events = events)
            }

            item {
            // Indicadores de seguridad
            SecurityIndicators(events = events)
            }

            item {
            // Últimos eventos
            RecentEventsSection(events = events)
            }
        }
}

@Composable
fun SecurityStatusHeader(monitoringEnabled: Boolean, onToggle: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(
            containerColor = if (monitoringEnabled) 
                Color(0xFF1A472A) else Color(0xFF4A1A1A)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
            Text(
                    text = if (monitoringEnabled) "SISTEMA ACTIVO" else "SISTEMA INACTIVO",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (monitoringEnabled) Color(0xFF4ADE80) else Color(0xFFF87171)
                )
                Spacer(modifier = Modifier.height(4.dp))
            Text(
                    text = if (monitoringEnabled) "Monitoreo de seguridad en ejecución" else "Sistema de seguridad desactivado",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
            
            androidx.compose.material3.Icon(
                imageVector = Icons.Default.Security,
                contentDescription = null,
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = if (monitoringEnabled) Color(0xFF4ADE80) else Color(0xFFF87171),
                        shape = CircleShape
                    )
                    .padding(12.dp),
                tint = Color.White
            )
        }
        
        androidx.compose.material3.Button(
            onClick = onToggle,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = if (monitoringEnabled) Color(0xFFDC2626) else Color(0xFF059669)
            )
        ) {
            androidx.compose.material3.Icon(
                Icons.Default.PowerSettingsNew, 
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                if (monitoringEnabled) "DESACTIVAR SISTEMA" else "ACTIVAR SISTEMA",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SecurityMetricsGrid(
    totalMonitoringHours: Int,
    totalEvents: Int,
    criticalEvents: Int,
    averageResponseTime: Double
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "MÉTRICAS DE SEGURIDAD",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricCard(
                title = "Horas de Monitoreo",
                value = "$totalMonitoringHours h",
                icon = Icons.Default.Timer,
                color = Color(0xFF3B82F6),
                modifier = Modifier.weight(1f)
            )
            
            MetricCard(
                title = "Eventos Totales",
                value = "$totalEvents",
                icon = Icons.Default.Notifications,
                color = Color(0xFF10B981),
                modifier = Modifier.weight(1f)
            )
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricCard(
                title = "Eventos Críticos",
                value = "$criticalEvents",
                icon = Icons.Default.Warning,
                color = Color(0xFFEF4444),
                modifier = Modifier.weight(1f)
            )
            
            MetricCard(
                title = "Tiempo Respuesta",
                value = "${String.format("%.1f", averageResponseTime)}s",
                icon = Icons.Default.TrendingUp,
                color = Color(0xFF8B5CF6),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            androidx.compose.material3.Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier
                    .size(32.dp)
                    .background(color.copy(alpha = 0.1f), CircleShape)
                    .padding(8.dp),
                tint = color
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Text(
                text = title,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
fun RealTimeActivityChart(events: List<SecurityEvent>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .shadow(4.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "ACTIVIDAD EN TIEMPO REAL",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Box(modifier = Modifier.fillMaxSize()) {
                AnimatedLineChart(events = events)
            }
        }
    }
}

@Composable
fun AnimatedLineChart(events: List<SecurityEvent>) {
    val lineColor = MaterialTheme.colorScheme.primary
    val progress by animateFloatAsState(
        targetValue = if (events.size >= 2) 1f else 0f,
        animationSpec = tween(1000)
    )
    
    Canvas(modifier = Modifier.fillMaxSize()) {
        val filtered = events.takeLast(50)
        if (filtered.size >= 2) {
            val maxIntensity = 1f
            val path = androidx.compose.ui.graphics.Path()
            val stepX = size.width / (filtered.size - 1)
            
            filtered.forEachIndexed { index, event ->
                val x = index * stepX * progress
                val y = size.height - (event.intensity / maxIntensity) * size.height * 0.8f
                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            
            // Línea principal
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 3f, cap = StrokeCap.Round)
            )
            
            // Puntos en la línea
            filtered.forEachIndexed { index, event ->
                val x = index * stepX * progress
                val y = size.height - (event.intensity / maxIntensity) * size.height * 0.8f
                drawCircle(
                    color = lineColor,
                    radius = 4f,
                    center = androidx.compose.ui.geometry.Offset(x, y)
                )
            }
        }
    }
}

@Composable
fun SecurityIndicators(events: List<SecurityEvent>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "INDICADORES DE SEGURIDAD",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SecurityIndicator(
                    title = "Sistema",
                    status = "Operativo",
                    icon = Icons.Default.CheckCircle,
                    color = Color(0xFF10B981)
                )
                
                SecurityIndicator(
                    title = "Cámaras",
                    status = "Activas",
                    icon = Icons.Default.CameraAlt,
                    color = Color(0xFF3B82F6)
                )
                
                SecurityIndicator(
                    title = "Red",
                    status = "Estable",
                    icon = Icons.Default.Security,
                    color = Color(0xFF8B5CF6)
                )
            }
        }
    }
}

@Composable
fun SecurityIndicator(
    title: String,
    status: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        androidx.compose.material3.Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier
                .size(40.dp)
                .background(color.copy(alpha = 0.1f), CircleShape)
                .padding(10.dp),
            tint = color
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        Text(
            text = status,
            fontSize = 10.sp,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun RecentEventsSection(events: List<SecurityEvent>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "ÚLTIMOS EVENTOS",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                events.asReversed().take(5).forEach { event ->
                    EventRow(event = event)
                }
            }
        }
    }
}

@Composable
fun EventRow(event: SecurityEvent) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.material3.Icon(
                imageVector = if (event.intensity > 0.7f) Icons.Default.Warning else Icons.Default.Notifications,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = if (event.intensity > 0.7f) Color(0xFFEF4444) else Color(0xFF3B82F6)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column {
                Text(
                    text = formatTime(event.timestampMillis),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Intensidad: ${(event.intensity * 100).toInt()}%",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }
        
        Text(
            text = if (event.intensity > 0.7f) "CRÍTICO" else "NORMAL",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (event.intensity > 0.7f) Color(0xFFEF4444) else Color(0xFF10B981)
        )
    }
}

private fun isWithinAllowedWindows(nowMillis: Long): Boolean {
    val now = java.util.Calendar.getInstance().apply { timeInMillis = nowMillis }
    val hour = now.get(java.util.Calendar.HOUR_OF_DAY)
    val minute = now.get(java.util.Calendar.MINUTE)
    val totalMinutes = hour * 60 + minute
    val ranges = listOf(
        7 * 60 to 8 * 60 + 30,    // 07:00 - 08:30
        12 * 60 + 30 to 14 * 60 + 30, // 12:30 - 14:30
        20 * 60 to 21 * 60 + 30   // 20:00 - 21:30
    )
    return ranges.any { (start, end) -> totalMinutes in start..end }
}

private fun formatTime(millis: Long): String {
    val sdf = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(millis))
}

private fun formatDateTime(millis: Long): String {
    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(millis))
}

private fun formatDate(millis: Long): String {
    val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(millis))
}

@Preview(showBackground = true)
@Composable
fun DashboardPreview() {
    SeguridadSrRobotTheme(darkTheme = true, dynamicColor = false) {
        DashboardScreen()
    }
}

@Composable
fun LogsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val db = remember { com.example.seguridadsrrobot.data.ServiceLocator.provideDatabase(context) }
    var selectedPeriod by remember { mutableStateOf("Hoy") }
    val periods = listOf("Hoy", "Semana", "Mes", "Todo")
    
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "HISTORIAL DE EVENTOS",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = "Filtra los eventos por período de tiempo",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        periods.forEach { period ->
                            androidx.compose.material3.FilterChip(
                                selected = selectedPeriod == period,
                                onClick = { selectedPeriod = period },
                                label = { Text(period) },
                                colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }
        
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "ESTADÍSTICAS DEL PERÍODO",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatisticItem(
                            label = "Total Eventos",
                            value = "1,247",
                            icon = Icons.Default.Notifications,
                            color = Color(0xFF3B82F6)
                        )
                        StatisticItem(
                            label = "Críticos",
                            value = "23",
                            icon = Icons.Default.Warning,
                            color = Color(0xFFEF4444)
                        )
                        StatisticItem(
                            label = "Promedio",
                            value = "85%",
                            icon = Icons.Default.TrendingUp,
                            color = Color(0xFF10B981)
                        )
                    }
                }
            }
        }
        
        // Lista de eventos simulados
        items(20) { index ->
            LogEventItem(
                event = SecurityEvent(
                    timestampMillis = System.currentTimeMillis() - (index * 60000L),
                    intensity = (20..100).random() / 100f
                )
            )
        }
    }
}

@Composable
fun StatisticItem(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        androidx.compose.material3.Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier
                .size(32.dp)
                .background(color.copy(alpha = 0.1f), CircleShape)
                .padding(8.dp),
            tint = color
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun LogEventItem(event: SecurityEvent) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.material3.Icon(
                    imageVector = if (event.intensity > 0.7f) Icons.Default.Warning else Icons.Default.Notifications,
                    contentDescription = null,
                    modifier = Modifier
                        .size(24.dp)
                        .background(
                            color = if (event.intensity > 0.7f) Color(0xFFEF4444).copy(alpha = 0.1f) else Color(0xFF3B82F6).copy(alpha = 0.1f),
                            shape = CircleShape
                        )
                        .padding(6.dp),
                    tint = if (event.intensity > 0.7f) Color(0xFFEF4444) else Color(0xFF3B82F6)
                )
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column {
                    Text(
                        text = formatDateTime(event.timestampMillis),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Intensidad: ${(event.intensity * 100).toInt()}%",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            }
            
            Text(
                text = if (event.intensity > 0.7f) "CRÍTICO" else "NORMAL",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (event.intensity > 0.7f) Color(0xFFEF4444) else Color(0xFF10B981)
            )
        }
    }
}

@Composable
fun PhotosScreen(modifier: Modifier = Modifier) {
    var selectedFilter by remember { mutableStateOf("Recientes") }
    val filters = listOf("Recientes", "Favoritas", "Críticos", "Todos")
    
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "GALERÍA DE FOTOS",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = "Fotos capturadas por eventos de seguridad",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        filters.forEach { filter ->
                            androidx.compose.material3.FilterChip(
                                selected = selectedFilter == filter,
                                onClick = { selectedFilter = filter },
                                label = { Text(filter) },
                                colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }
        
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "ESTADÍSTICAS DE FOTOS",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatisticItem(
                            label = "Total Fotos",
                            value = "156",
                            icon = Icons.Default.CameraAlt,
                            color = Color(0xFF3B82F6)
                        )
                        StatisticItem(
                            label = "Favoritas",
                            value = "23",
                            icon = Icons.Default.CheckCircle,
                            color = Color(0xFF10B981)
                        )
                        StatisticItem(
                            label = "Críticas",
                            value = "12",
                            icon = Icons.Default.Warning,
                            color = Color(0xFFEF4444)
                        )
                    }
                }
            }
        }
        
        // Grid de fotos simuladas
        item {
            PhotoGrid()
        }
    }
}

@Composable
fun PhotoGrid() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "FOTOS RECIENTES",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        // Grid 2x2 de fotos
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PhotoItem(
                    modifier = Modifier.weight(1f),
                    isCritical = true,
                    timestamp = "14:23"
                )
                PhotoItem(
                    modifier = Modifier.weight(1f),
                    isCritical = false,
                    timestamp = "14:15"
                )
            }
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PhotoItem(
                    modifier = Modifier.weight(1f),
                    isCritical = false,
                    timestamp = "13:45"
                )
                PhotoItem(
                    modifier = Modifier.weight(1f),
                    isCritical = true,
                    timestamp = "13:22"
                )
            }
        }
    }
}

@Composable
fun PhotoItem(
    modifier: Modifier = Modifier,
    isCritical: Boolean,
    timestamp: String
) {
    Card(
        modifier = modifier
            .height(120.dp)
            .shadow(4.dp, RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(
            containerColor = if (isCritical) Color(0xFFEF4444).copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
    Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                androidx.compose.material3.Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),
                    tint = if (isCritical) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = timestamp,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                if (isCritical) {
                    Text(
                        text = "CRÍTICO",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFEF4444)
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileOrRegister(modifier: Modifier = Modifier, userViewModel: UserViewModel) {
    val context = LocalContext.current
    val db = remember { com.example.seguridadsrrobot.data.ServiceLocator.provideDatabase(context) }
    var currentUser by remember { mutableStateOf<UserEntity?>(null) }
    
    // Cargar información del usuario actual
    LaunchedEffect(Unit) {
        try {
            // Por ahora usamos un ID fijo, pero debería venir del estado de autenticación
            val user = db.userDao().getUserById(1L)
            currentUser = user
        } catch (e: Exception) {
            // Manejar error silenciosamente
        }
    }
    
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (currentUser != null) {
            item {
                // Header del perfil
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Avatar
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .background(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.material3.Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.size(40.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = currentUser?.displayName ?: "Usuario",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        
                        Text(
                            text = "¡Bienvenido al sistema de seguridad!",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
            
            item {
                // Estadísticas del usuario
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "ESTADÍSTICAS PERSONALES",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatisticItem(
                                label = "Días Activo",
                                value = "15",
                                icon = Icons.Default.Timer,
                                color = Color(0xFF3B82F6)
                            )
                            StatisticItem(
                                label = "Eventos",
                                value = "247",
                                icon = Icons.Default.Notifications,
                                color = Color(0xFF10B981)
                            )
                            StatisticItem(
                                label = "Fotos",
                                value = "89",
                                icon = Icons.Default.CameraAlt,
                                color = Color(0xFF8B5CF6)
                            )
                        }
                    }
                }
            }
            
            item {
                // Información adicional del usuario
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "INFORMACIÓN DE LA CUENTA",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Usuario:",
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                            Text(
                                text = currentUser?.username ?: "",
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Email:",
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                            Text(
                                text = currentUser?.email ?: "",
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Miembro desde:",
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                            Text(
                                text = currentUser?.createdAt?.let { formatDate(it) } ?: "",
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        } else {
            // Mostrar mensaje de carga o error
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        androidx.compose.material3.CircularProgressIndicator(
                            modifier = Modifier.size(48.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "Cargando información del usuario...",
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}