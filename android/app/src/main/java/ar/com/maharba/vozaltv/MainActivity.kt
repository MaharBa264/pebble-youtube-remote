package ar.com.maharba.vozaltv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val config = AppConfig(this)
        val coordinator = (application as VozAlTvApplication).coordinator
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = androidx.compose.ui.graphics.Color(0xFFC62828))) {
                ConfigScreen(config, coordinator)
            }
        }
    }
}

@Composable
private fun ConfigScreen(config: AppConfig, coordinator: SearchCoordinator) {
    var apiKey by remember { mutableStateOf(config.apiKey) }
    var address by remember { mutableStateOf(config.tvAddress) }
    var code by remember { mutableStateOf(config.pairingCode) }
    var status by remember { mutableStateOf("Completa los datos del receptor del TV") }
    var testing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.padding(24.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Voz al TV", style = MaterialTheme.typography.headlineLarge)
            Text("Pebble Time → Moto G100 → YouTube del TCL")
            OutlinedTextField(apiKey, { apiKey = it }, Modifier.fillMaxWidth(),
                label = { Text("Clave de YouTube Data API") }, visualTransformation = PasswordVisualTransformation())
            OutlinedTextField(address, { address = it }, Modifier.fillMaxWidth(),
                label = { Text("Direccion IP del TV") }, placeholder = { Text("192.168.1.50") })
            OutlinedTextField(code, { code = it.filter(Char::isDigit).take(6) }, Modifier.fillMaxWidth(),
                label = { Text("Codigo mostrado en el TV") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            Button(enabled = !testing, onClick = {
                config.apiKey = apiKey; config.tvAddress = address; config.pairingCode = code
                status = "Configuracion guardada"
            }) { Text("Guardar") }
            OutlinedButton(enabled = !testing && address.isNotBlank() && code.length == 6, onClick = {
                config.apiKey = apiKey; config.tvAddress = address; config.pairingCode = code
                testing = true; status = "Contactando al TV..."
                scope.launch {
                    status = runCatching { withContext(Dispatchers.IO) { coordinator.testTv() }; "TV conectado: se envio el video de prueba" }
                        .getOrElse { "Error: ${it.message}" }
                    testing = false
                }
            }) { Text("Probar TV") }
            HorizontalDivider()
            Text(status, style = MaterialTheme.typography.bodyLarge)
            Text("Despues de configurar, abre Voz al TV en el Pebble y pulsa el boton central.",
                style = MaterialTheme.typography.bodyMedium)
        }
    }
}
