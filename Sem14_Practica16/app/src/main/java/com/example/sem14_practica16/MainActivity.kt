
package com.example.sem14_practica16

import android.os.Bundle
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
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager

private val Naranja = Color(0xFFFF8C00)
private val Fondo = Color(0xFF101014)
private val Tarjeta = Color(0xFF1D1D24)
private val Blanco = Color(0xFFF5F5F5)
private val Gris = Color(0xFFAAAAAA)

private const val NOMBRE_TRABAJO = "sincronizacion_unica"

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val workManager = WorkManager.getInstance(this)

        setContent {

            val colores = darkColorScheme(
                primary = Naranja,
                background = Fondo,
                surface = Tarjeta,
                onPrimary = Color.Black,
                onBackground = Blanco,
                onSurface = Blanco
            )

            val flujoTrabajos = remember {
                workManager.getWorkInfosForUniqueWorkFlow(
                    NOMBRE_TRABAJO
                )
            }

            val trabajos by flujoTrabajos.collectAsState(
                initial = emptyList()
            )

            val trabajo = trabajos.firstOrNull()

            val estado = trabajo?.state

            val progreso = when (estado) {
                WorkInfo.State.SUCCEEDED -> 100
                else -> trabajo?.progress
                    ?.getInt("progreso", 0) ?: 0
            }

            val descripcionEstado = when (estado) {
                null -> "SIN INICIAR"
                WorkInfo.State.ENQUEUED -> "EN COLA"
                WorkInfo.State.RUNNING -> "EN EJECUCIÓN"
                WorkInfo.State.SUCCEEDED -> "COMPLETADA"
                WorkInfo.State.FAILED -> "FALLIDA"
                WorkInfo.State.BLOCKED -> "BLOQUEADA"
                WorkInfo.State.CANCELLED -> "CANCELADA"
            }

            val resultado = when (estado) {
                WorkInfo.State.SUCCEEDED ->
                    trabajo.outputData.getString("resultado")
                        ?: "Tarea completada"

                WorkInfo.State.FAILED ->
                    trabajo.outputData.getString("resultado")
                        ?: "La tarea falló"

                WorkInfo.State.RUNNING ->
                    "Sincronizando datos..."

                WorkInfo.State.ENQUEUED ->
                    "Esperando condiciones de ejecución"

                WorkInfo.State.CANCELLED ->
                    "La tarea fue cancelada"

                else -> "Esperando ejecución de la tarea..."
            }

            fun iniciarTrabajo() {

                val restricciones = Constraints.Builder()
                    .setRequiresBatteryNotLow(true)
                    .setRequiredNetworkType(
                        NetworkType.CONNECTED
                    )
                    .build()

                val solicitud =
                    OneTimeWorkRequestBuilder<SincronizacionWorker>()
                        .setConstraints(restricciones)
                        .build()

                workManager.enqueueUniqueWork(
                    NOMBRE_TRABAJO,
                    ExistingWorkPolicy.REPLACE,
                    solicitud
                )
            }

            MaterialTheme(colorScheme = colores) {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Fondo)
                        .verticalScroll(rememberScrollState())
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement =
                        Arrangement.spacedBy(16.dp)
                ) {

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "WORK SYNC",
                        color = Naranja,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "TAREAS EN SEGUNDO PLANO",
                        color = Blanco,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Sincronización con WorkManager",
                        color = Gris,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Tarjeta
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(16.dp)
                        ) {

                            Text(
                                text = "RESTRICCIONES DE EJECUCIÓN",
                                color = Naranja,
                                fontWeight = FontWeight.Bold
                            )

                            HorizontalDivider(
                                color = Naranja.copy(alpha = 0.35f)
                            )

                            Text(
                                text = "• Conexión activa a Internet",
                                color = Blanco
                            )

                            Text(
                                text = "• Batería no baja",
                                color = Blanco
                            )

                            Text(
                                text = "ESTADO: $descripcionEstado",
                                color = Naranja,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "$progreso%",
                                color = Blanco,
                                style =
                                    MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )

                            LinearProgressIndicator(
                                progress = {
                                    (progreso / 100f)
                                        .coerceIn(0f, 1f)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(12.dp),
                                color = Naranja,
                                trackColor = Color(0xFF34343A)
                            )

                            Button(
                                onClick = { iniciarTrabajo() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Naranja,
                                    contentColor = Color.Black
                                )
                            ) {
                                Text(
                                    text = "INICIAR SINCRONIZACIÓN",
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    workManager.cancelUniqueWork(
                                        NOMBRE_TRABAJO
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                enabled = estado ==
                                        WorkInfo.State.ENQUEUED ||
                                        estado == WorkInfo.State.RUNNING ||
                                        estado == WorkInfo.State.BLOCKED,
                                colors =
                                    ButtonDefaults.outlinedButtonColors(
                                        contentColor = Naranja
                                    )
                            ) {
                                Text("CANCELAR TAREA")
                            }
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Tarjeta
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {

                            Text(
                                text = "RESULTADO",
                                color = Naranja,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = resultado,
                                color = Blanco
                            )
                        }
                    }

                    Text(
                        text = "Desarrollo Móvil Nativo • Práctica 16",
                        color = Gris,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
