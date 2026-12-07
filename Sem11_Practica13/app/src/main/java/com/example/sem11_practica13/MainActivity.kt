package com.example.sem11_practica13

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.sqrt
import kotlin.math.min
import java.util.Locale

private val Naranja = Color(0xFFFF8C00)
private val Fondo = Color(0xFF101014)
private val Tarjeta = Color(0xFF1D1D24)
private val Blanco = Color(0xFFF5F5F5)
private val Gris = Color(0xFFAAAAAA)

class MainActivity : ComponentActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var acelerometro: Sensor? = null

    private var ejeX by mutableFloatStateOf(0f)
    private var ejeY by mutableFloatStateOf(0f)
    private var ejeZ by mutableFloatStateOf(0f)
    private var fuerza by mutableFloatStateOf(0f)

    private var sacudidas by mutableIntStateOf(0)
    private var ultimaSacudida = 0L

    // 1.8 veces la gravedad.
    private val umbral = 1.8f
    private val intervaloSacudida = 900L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorManager = getSystemService(
            Context.SENSOR_SERVICE
        ) as SensorManager

        acelerometro = sensorManager.getDefaultSensor(
            Sensor.TYPE_ACCELEROMETER
        )

        setContent {
            val colores = darkColorScheme(
                primary = Naranja,
                background = Fondo,
                surface = Tarjeta,
                onPrimary = Color.Black,
                onBackground = Blanco,
                onSurface = Blanco
            )

            var alerta by remember {
                mutableStateOf(false)
            }

            // Activa el aviso cuando cambia el contador.
            LaunchedEffect(sacudidas) {
                if (sacudidas > 0) {
                    alerta = true
                    delay(1100)
                    alerta = false
                }
            }

            MaterialTheme(colorScheme = colores) {
                PantallaSensor(
                    x = ejeX,
                    y = ejeY,
                    z = ejeZ,
                    fuerza = fuerza,
                    umbral = umbral,
                    contador = sacudidas,
                    disponible = acelerometro != null,
                    alerta = alerta
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()

        acelerometro?.let { sensor ->
            sensorManager.registerListener(
                this,
                sensor,
                SensorManager.SENSOR_DELAY_GAME
            )
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_ACCELEROMETER) {
            return
        }

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        ejeX = x
        ejeY = y
        ejeZ = z

        // Magnitud del vector de aceleración.
        fuerza = sqrt(x * x + y * y + z * z)

        // Conversión de m/s² a unidades de gravedad.
        val aceleracionG =
            fuerza / SensorManager.GRAVITY_EARTH

        val ahora = SystemClock.elapsedRealtime()

        if (
            aceleracionG > umbral &&
            ahora - ultimaSacudida > intervaloSacudida
        ) {
            ultimaSacudida = ahora
            sacudidas++
        }
    }

    override fun onAccuracyChanged(
        sensor: Sensor?,
        accuracy: Int
    ) {
        // No es necesario modificar la precisión aquí.
    }
}

private fun formato(valor: Float): String {
    return String.format(Locale.US, "%.2f", valor)
}

@Composable
fun TarjetaEje(nombre: String, valor: Float) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(
            containerColor = Tarjeta
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = nombre,
                color = Naranja,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = formato(valor),
                color = Blanco,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "m/s²",
                color = Gris,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
fun PantallaSensor(
    x: Float,
    y: Float,
    z: Float,
    fuerza: Float,
    umbral: Float,
    contador: Int,
    disponible: Boolean,
    alerta: Boolean
) {

    val fondoActual = if (alerta) {
        Color(0xFF54300C)
    } else {
        Fondo
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fondoActual)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "SENSOR MOTION",
            color = Naranja,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold
        )

        Text(
            text = "MONITOR DE ACELERÓMETRO",
            color = Blanco,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Lecturas de movimiento en tiempo real",
            color = Gris,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "COORDENADAS CARTESIANAS",
            color = Naranja,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Box(modifier = Modifier.weight(1f)) {
                TarjetaEje("EJE X", x)
            }

            Box(modifier = Modifier.weight(1f)) {
                TarjetaEje("EJE Y", y)
            }

            Box(modifier = Modifier.weight(1f)) {
                TarjetaEje("EJE Z", z)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Tarjeta
            )
        ) {

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                Text(
                    text = "FUERZA DE ACELERACIÓN",
                    color = Naranja,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${formato(fuerza)} m/s²",
                    color = Blanco,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                val gravedad =
                    fuerza / SensorManager.GRAVITY_EARTH

                LinearProgressIndicator(
                    progress = {
                        (gravedad / umbral).coerceIn(0f, 1f)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp),
                    color = Naranja,
                    trackColor = Color(0xFF33333A)
                )

                Text(
                    text = "Aceleración: ${
                        formato(gravedad)
                    } g  |  Umbral: ${formato(umbral)} g",
                    color = Gris,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (alerta) {
                    Naranja
                } else {
                    Tarjeta
                }
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Text(
                    text = when {
                        !disponible -> "SENSOR NO DISPONIBLE"
                        alerta -> "¡SACUDIDA DETECTADA!"
                        else -> "MONITOREANDO MOVIMIENTO"
                    },
                    color = if (alerta) Color.Black else Naranja,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = when {
                        !disponible ->
                            "Este dispositivo no tiene acelerómetro"
                        alerta ->
                            "¡Se detectó un movimiento fuerte!"
                        else ->
                            "Mueve o sacude el dispositivo"
                    },
                    color = if (alerta) Color.Black else Blanco,
                    textAlign = TextAlign.Center
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Tarjeta
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "SACUDIDAS DETECTADAS",
                    color = Gris,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "$contador",
                    color = Naranja,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Text(
            text = "Desarrollo Móvil Nativo • Sensores",
            color = Gris,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center
        )
    }
}