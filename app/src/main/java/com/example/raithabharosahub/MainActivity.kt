package com.example.raithabharosahub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.*
import com.example.raithabharosahub.data.local.remote.CropHistory
import com.example.raithabharosahub.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val application = context.applicationContext as RaithaApplication
            
            val viewModel: MainViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return MainViewModel(application.database) as T
                    }
                }
            )

            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    RaithaAppNavigation(viewModel)
                }
            }
        }
    }
}

@Composable
fun RaithaAppNavigation(viewModel: MainViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "onboarding") {
        composable("onboarding") { OnboardingScreen(navController, viewModel) }
        composable("dashboard") { DashboardScreen(navController, viewModel) }
        composable("input") { InputCenterScreen(navController, viewModel) }
        composable("action") { ActionPlanScreen(navController, viewModel) }
        composable("history") { HistoryScreen(navController, viewModel) }
        composable("profile") { ProfileScreen(navController, viewModel) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(navController: NavController, viewModel: MainViewModel) {
    val context = LocalContext.current
    val isKannada by viewModel.isKannada.collectAsState()
    
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoginMode by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }

    var passwordVisible by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }
    val crops = listOf("Sugarcane", "Ragi", "Paddy", "Maize", "Groundnut")
    var selectedCrop by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🌾", fontSize = 60.sp)
        Text(
            text = if (isLoginMode) (if(isKannada) "ಮತ್ತೆ ಸ್ವಾಗತ" else "Welcome Back") else (if(isKannada) "ಖಾತೆ ರಚಿಸಿ" else "Create Account"),
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF2E7D32)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text(if(isKannada) "ಬಳಕೆದಾರರ ಹೆಸರು" else "Username") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(if(isKannada) "ಪಾಸ್‌ವರ್ಡ್" else "Password") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        val image = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(imageVector = image, contentDescription = null, tint = Color.Gray)
                        }
                    }
                )

                if (!isLoginMode) {
                    Spacer(modifier = Modifier.height(12.dp))

                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = selectedCrop ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(if(isKannada) "ಬೆಳೆಯನ್ನು ಆರಿಸಿ" else "Select Primary Crop") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            crops.forEach { crop ->
                                DropdownMenuItem(
                                    text = { Text(crop) },
                                    onClick = { selectedCrop = crop; expanded = false }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (errorMessage.isNotEmpty()) {
            Text(errorMessage, color = Color.Red, fontSize = 13.sp, modifier = Modifier.padding(top = 12.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (username.isBlank()) {
                    errorMessage = context.getString(R.string.err_empty_username)
                    return@Button
                }
                viewModel.handleAuth(username, isLoginMode) { error ->
                    if (error != null) {
                        errorMessage = error
                    } else {
                        if (!isLoginMode) {
                            viewModel.saveProfile(username, selectedCrop ?: "General")
                        }
                        navController.navigate("dashboard") {
                            popUpTo("onboarding") { inclusive = true }
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
        ) {
            Text(if (isLoginMode) (if(isKannada) "ಲಾಗಿನ್" else "Login") else (if(isKannada) "ನೋಂದಣಿ" else "Register"), fontSize = 18.sp)
        }

        TextButton(onClick = {
            isLoginMode = !isLoginMode
            errorMessage = ""
        }) {
            Text(if (isLoginMode) (if(isKannada) "ಖಾತೆ ಇಲ್ಲವೇ? ನೋಂದಾಯಿಸಿ" else "Don't have an account? Register") else (if(isKannada) "ಈಗಾಗಲೇ ಖಾತೆ ಇದೆಯೇ? ಲಾಗಿನ್ ಮಾಡಿ" else "Already have an account? Login"))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController, viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsState()
    val isKannada by viewModel.isKannada.collectAsState()
    var showLocDialog by remember { mutableStateOf(false) }
    var newLoc by remember { mutableStateOf("") }
    
    val animatedIndex by animateIntAsState(
        targetValue = state.sowingIndex,
        animationSpec = tween(durationMillis = 1500),
        label = "indexAnimation"
    )

    val indicatorColor = if (state.isGo) Color(0xFF4CAF50) else Color(0xFFF44336)

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("${if(isKannada) "ಸ್ವಾಗತ" else "Welcome"}, ${state.farmerName}", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                    Text(state.location, fontSize = 14.sp, color = Color.Gray)
                    IconButton(onClick = { showLocDialog = true }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.EditLocation, null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                    }
                }
            }
            IconButton(onClick = { navController.navigate("profile") }) {
                Text("👤", fontSize = 28.sp)
            }
        }

        AnimatedVisibility(visible = state.weatherDescription.contains("Rain", ignoreCase = true)) {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)), modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color.Red)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if(isKannada) "ಮಳೆ ಮುನ್ಸೂಚನೆ: ಬಿತ್ತನೆ ವಿಳಂಬ ಮಾಡಿ." else "Rain Forecast: Delay Sowing.", color = Color.Red, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SowingGauge(animatedIndex, indicatorColor, isKannada)
        
        Text(
            text = state.statusMessage,
            color = if (state.isGo) Color(0xFF2E7D32) else Color(0xFFD32F2F),
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            WeatherStatItem(Icons.Default.Thermostat, "${state.currentTemp.toInt()}°C", if(isKannada) "ತಾಪಮಾನ" else "Temp", Color(0xFFFF5722))
            WeatherStatItem(Icons.Default.Cloud, state.weatherDescription.split(" ").first().replaceFirstChar { it.uppercase() }, if(isKannada) "ಹವಾಮಾನ" else "Weather", Color(0xFF2196F3))
            WeatherStatItem(Icons.Default.Visibility, "${state.moistureLevel}%", if(isKannada) "ತೇವಾಂಶ" else "Moisture", Color(0xFF4CAF50))
        }

        Spacer(modifier = Modifier.height(24.dp))
        
        Text(if(isKannada) "ಮಾರುಕಟ್ಟೆ ಬೆಲೆಗಳು" else "Market Prices (Mandi)", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.align(Alignment.Start))
        
        LazyRow(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            items(state.marketPrices) { item ->
                Card(modifier = Modifier.padding(end = 12.dp).width(120.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9))) {
                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(item.cropName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(item.price, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        NavigationBar(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)),
            containerColor = Color(0xFFF0F0F0)
        ) {
            NavigationBarItem(icon = { Icon(Icons.Default.EditNote, null) }, label = { Text(if(isKannada) "ಮಣ್ಣು" else "Input") }, selected = false, onClick = { navController.navigate("input") })
            NavigationBarItem(icon = { Icon(Icons.Default.CalendarMonth, null) }, label = { Text(if(isKannada) "ಯೋಜನೆ" else "Plan") }, selected = false, onClick = { navController.navigate("action") })
            NavigationBarItem(icon = { Icon(Icons.Default.History, null) }, label = { Text(if(isKannada) "ಇತಿಹಾಸ" else "History") }, selected = false, onClick = { navController.navigate("history") } )
        }
    }

    if (showLocDialog) {
        AlertDialog(
            onDismissRequest = { showLocDialog = false },
            title = { Text(if(isKannada) "ಸ್ಥಳವನ್ನು ನವೀಕರಿಸಿ" else "Update Location") },
            text = {
                OutlinedTextField(
                    value = newLoc,
                    onValueChange = { newLoc = it },
                    label = { Text(if(isKannada) "ನಗರದ ಹೆಸರು" else "Enter City Name") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateLocation(newLoc)
                    showLocDialog = false
                }) {
                    Text(if(isKannada) "ನವೀಕರಿಸಿ" else "Update")
                }
            }
        )
    }
}

@Composable
fun SowingGauge(index: Int, color: Color, isKannada: Boolean) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(200.dp)) {
        Canvas(modifier = Modifier.size(180.dp)) {
            drawArc(
                color = color.copy(alpha = 0.2f),
                startAngle = 0f, sweepAngle = 360f, useCenter = false,
                style = Stroke(width = 15.dp.toPx())
            )
            drawArc(
                color = color,
                startAngle = -90f, sweepAngle = (index / 100f) * 360f, useCenter = false,
                style = Stroke(width = 15.dp.toPx())
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${index}%", fontSize = 44.sp, fontWeight = FontWeight.ExtraBold, color = color)
            Text(if(isKannada) "ಸೂಚ್ಯಂಕ" else "Index", fontSize = 12.sp, color = Color.Gray)
        }
    }
}

@Composable
fun WeatherStatItem(icon: ImageVector, value: String, label: String, tint: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(28.dp))
        Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(label, fontSize = 12.sp, color = Color.Gray)
    }
}

@Composable
fun ProfileScreen(navController: NavController, viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsState()
    val isKannada by viewModel.isKannada.collectAsState()
    
    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text("👤 " + if (isKannada) "ಪ್ರೊಫೈಲ್" else "Profile", fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(24.dp))
        
        Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(4.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("${if (isKannada) "ಹೆಸರು" else "Username"}: ${state.farmerName}", fontSize = 18.sp)
                Text("${if (isKannada) "ಬೆಳೆ" else "Primary Crop"}: ${state.primaryCrop}", fontSize = 18.sp, color = Color.Gray)
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = { viewModel.toggleLanguage() },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(if (isKannada) "Switch to English" else "ಕನ್ನಡಕ್ಕೆ ಬದಲಾಯಿಸಿ (Kannada)", fontSize = 16.sp)
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { viewModel.clearAllHistory() },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(if (isKannada) "ಇತಿಹಾಸವನ್ನು ಅಳಿಸಿ" else "Clear History", fontSize = 16.sp, color = Color.White)
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        Button(
            onClick = {
                viewModel.logout()
                navController.navigate("onboarding") { popUpTo(0) }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(if (isKannada) "ಲಾಗ್ ಔಟ್" else "Logout", fontSize = 18.sp, color = Color.White)
        }
        
        TextButton(onClick = { navController.popBackStack() }, modifier = Modifier.fillMaxWidth()) {
            Text(if (isKannada) "ಹಿಂದಕ್ಕೆ" else "Back")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputCenterScreen(navController: NavController, viewModel: MainViewModel) {
    val context = LocalContext.current
    val isKannada by viewModel.isKannada.collectAsState()
    
    var n by remember { mutableStateOf("") }
    var p by remember { mutableStateOf("") }
    var k by remember { mutableStateOf("") }
    var yield by remember { mutableStateOf("") }
    var selectedSeason by remember { mutableStateOf("Kharif 2024") }
    var seasonExpanded by remember { mutableStateOf(false) }
    var soilHealthScore by remember { mutableStateOf<Int?>(null) }
    var advice by remember { mutableStateOf("") }
    
    val seasons = listOf("Kharif 2024", "Rabi 2024", "Summer 2025")

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text("📝 " + if (isKannada) "ಮಣ್ಣಿನ ವಿಶ್ಲೇಷಣೆ" else "Soil Analysis", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        
        Card(elevation = CardDefaults.cardElevation(defaultElevation = 4.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(16.dp)) {
                ExposedDropdownMenuBox(expanded = seasonExpanded, onExpandedChange = { seasonExpanded = !seasonExpanded }) {
                    OutlinedTextField(
                        value = selectedSeason,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Season") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = seasonExpanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(expanded = seasonExpanded, onDismissRequest = { seasonExpanded = false }) {
                        seasons.forEach { s ->
                            DropdownMenuItem(text = { Text(s) }, onClick = { selectedSeason = s; seasonExpanded = false })
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(value = n, onValueChange = { n = it }, label = { Text("Nitrogen (N) %") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = p, onValueChange = { p = it }, label = { Text("Phosphorus (P) %") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = k, onValueChange = { k = it }, label = { Text("Potassium (K) %") }, modifier = Modifier.fillMaxWidth())
            }
        }
        
        if (soilHealthScore != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9))) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Soil Health Score: $soilHealthScore/100", fontWeight = FontWeight.Bold, color = if (soilHealthScore!! > 60) Color(0xFF2E7D32) else Color.Red)
                    Text(advice, fontSize = 14.sp)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = yield, onValueChange = { yield = it }, label = { Text(if(isKannada) "ಇಳುವರಿ" else "Yield (Tons)") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    viewModel.addCropHistory(selectedSeason, yield, n.toIntOrNull() ?: 0, p.toIntOrNull() ?: 0, k.toIntOrNull() ?: 0)
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text(if (isKannada) "ಉಳಿಸಿ" else "Save Data")
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        Button(
            onClick = {
                val nv = n.toIntOrNull() ?: 0
                val pv = p.toIntOrNull() ?: 0
                val kv = k.toIntOrNull() ?: 0
                soilHealthScore = (nv + pv + kv).coerceAtMost(100)
                advice = when {
                    nv < 20 -> context.getString(R.string.advice_low_n)
                    pv < 20 -> context.getString(R.string.advice_low_p)
                    kv < 20 -> context.getString(R.string.advice_low_k)
                    else -> context.getString(R.string.advice_perfect)
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text(if(isKannada) "ವಿಶ್ಲೇಷಿಸಿ" else "Analyze")
        }
    }
}

@Composable
fun ActionPlanScreen(navController: NavController, viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsState()
    val weatherIcons = listOf("☀️", "⛅", "🌧️", "☀️", "🌩️", "⛅", "☀️")
    val weatherAdvice = when (state.primaryCrop) {
        "Sugarcane" -> listOf(
            stringResource(R.string.advice_sugar_1), stringResource(R.string.advice_sugar_2), 
            stringResource(R.string.advice_sugar_3), stringResource(R.string.advice_sugar_4), 
            stringResource(R.string.advice_sugar_5), stringResource(R.string.advice_sugar_6), 
            stringResource(R.string.advice_sugar_7)
        )
        "Paddy" -> listOf(
            stringResource(R.string.advice_paddy_1), stringResource(R.string.advice_paddy_2), 
            stringResource(R.string.advice_paddy_3), stringResource(R.string.advice_paddy_4), 
            stringResource(R.string.advice_paddy_5), stringResource(R.string.advice_paddy_6), 
            stringResource(R.string.advice_paddy_7)
        )
        else -> List(7) { stringResource(R.string.advice_default) }
    }
    val df = SimpleDateFormat("MMM dd", Locale.getDefault())
    
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(stringResource(R.string.plan_title), fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.weather_guide_title, state.primaryCrop), color = Color(0xFF2E7D32), fontWeight = FontWeight.Medium, modifier = Modifier.padding(bottom = 16.dp))

        LazyColumn(modifier = Modifier.weight(1f).padding(top = 16.dp)) {
            items(7) { day ->
                val date = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, day) }.time
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(weatherIcons[day], fontSize = 32.sp, modifier = Modifier.padding(end = 16.dp))
                        Column {
                            Text(df.format(date), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text(weatherAdvice[day], color = Color.DarkGray)
                        }
                    }
                }
            }
        }
        Button(onClick = { navController.popBackStack() }, modifier = Modifier.fillMaxWidth().height(56.dp).padding(top = 8.dp), shape = RoundedCornerShape(16.dp)) { Text(stringResource(R.string.back_dashboard)) }
    }
}

@Composable
fun HistoryScreen(navController: NavController, viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsState()
    
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(stringResource(R.string.history_title), fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))

        if (state.history.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.no_history), color = Color.Gray)
            }
        } else {
            Column(modifier = Modifier.weight(1f)) {
                YieldChart(state.history)
                Spacer(modifier = Modifier.height(16.dp))
                LazyColumn {
                    items(state.history) { record ->
                        HistoryCard(record, viewModel)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { navController.popBackStack() }, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(16.dp)) { Text(stringResource(R.string.back_dashboard)) }
    }
}

@Composable
fun YieldChart(history: List<CropHistory>) {
    val yields = history.map { it.yield.filter { char -> char.isDigit() }.toFloatOrNull() ?: 0f }.reversed()
    if (yields.size < 2) return

    Card(
        modifier = Modifier.fillMaxWidth().height(150.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            val maxYield = (yields.maxOrNull() ?: 100f).coerceAtLeast(10f)
            val spacing = size.width / (yields.size - 1)
            
            val path = Path().apply {
                yields.forEachIndexed { index, yield ->
                    val x = index * spacing
                    val y = size.height - (yield / maxYield * size.height)
                    if (index == 0) moveTo(x, y) else lineTo(x, y)
                }
            }
            drawPath(path, color = Color(0xFF2E7D32), style = Stroke(width = 3.dp.toPx()))
        }
    }
}

@Composable
fun HistoryCard(record: CropHistory, viewModel: MainViewModel) {
    val isKannada by viewModel.isKannada.collectAsState()
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), elevation = CardDefaults.cardElevation(defaultElevation = 4.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("🌾", fontSize = 40.sp, modifier = Modifier.padding(end = 16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Season: ${record.season}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("${if(isKannada) "ಬೆಳೆ" else "Crop"}: ${record.crop}", color = Color(0xFF2E7D32), fontWeight = FontWeight.Medium)
                Text("${if(isKannada) "ಇಳುವರಿ" else "Yield"}: ${record.yield}", color = Color.Gray)
                if (record.nitrogen > 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    NPKProgressBar("N", record.nitrogen, Color(0xFF4CAF50))
                    NPKProgressBar("P", record.phosphorus, Color(0xFF2196F3))
                    NPKProgressBar("K", record.potassium, Color(0xFFFFC107))
                }
            }
            IconButton(onClick = { viewModel.deleteCropHistory(record) }) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete_record), tint = Color.Red.copy(alpha = 0.6f))
            }
        }
    }
}

@Composable
fun NPKProgressBar(label: String, value: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(16.dp))
        LinearProgressIndicator(
            progress = { value / 100f },
            modifier = Modifier.height(4.dp).weight(1f).clip(RoundedCornerShape(2.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.2f)
        )
        Text("${value}%", fontSize = 10.sp, modifier = Modifier.padding(start = 8.dp), color = Color.Gray)
    }
}
