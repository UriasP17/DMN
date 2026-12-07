
package com.example.sem13_practica15

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessaging

private val Naranja = Color(0xFFFF8C00)
private val Fondo = Color(0xFF101014)
private val Tarjeta = Color(0xFF1D1D24)
private val Blanco = Color(0xFFF5F5F5)
private val Gris = Color(0xFFAAAAAA)

private const val CANAL_ID = "canal_practica15"

class MainActivity : ComponentActivity() {

    private var pantallaDetalle by mutableStateOf(false)
    private var tituloDetalle by mutableStateOf("")
    private var mensajeDetalle by mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        crearCanal()
        procesarIntent(intent)

        setContent {

            val colores = darkColorScheme(
                primary = Naranja,
                background = Fondo,
                surface = Tarjeta,
                onPrimary = Color.Black,
                onBackground = Blanco,
                onSurface = Blanco
            )

            var permisoConcedido by remember {
                mutableStateOf(tienePermiso())
            }

            var mensaje by remember {
                mutableStateOf("Aplicación lista")
            }

            var token by remember {
                mutableStateOf("Aún no se ha solicitado")
            }

            val clipboard = LocalClipboardManager.current

            val solicitarPermiso =
                rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { concedido ->

                    permisoConcedido = concedido

                    mensaje = if (concedido) {
                        "Permiso de notificaciones concedido"
                    } else {
                        "Permiso de notificaciones denegado"
                    }
                }

            fun obtenerToken() {
                token = "Obteniendo token..."

                FirebaseMessaging.getInstance().token
                    .addOnCompleteListener { tarea ->

                        if (tarea.isSuccessful) {
                            token = tarea.result

                            Log.d(
                                "FCM_TOKEN",
                                "Token: $token"
                            )

                            mensaje = "Token FCM obtenido correctamente"
                        } else {
                            token = "Error al obtener token"

                            mensaje = tarea.exception
                                ?.localizedMessage
                                ?: "No se pudo conectar con Firebase"
                        }
                    }
            }

            MaterialTheme(colorScheme = colores) {

                if (pantallaDetalle) {

                    PantallaDetalle(
                        titulo = tituloDetalle,
                        mensaje = mensajeDetalle,
                        volver = {
                            pantallaDetalle = false
                        }
                    )

                } else {

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Fondo)
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = "NOTIFY CENTER",
                            color = Naranja,
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Text(
                            text = "CENTRO DE NOTIFICACIONES",
                            color = Blanco,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "Notificaciones locales y Firebase FCM",
                            color = Gris,
                            textAlign = TextAlign.Center
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Tarjeta
                            )
                        ) {

                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {

                                Text(
                                    text = "NOTIFICACIONES LOCALES",
                                    color = Naranja,
                                    fontWeight = FontWeight.Bold
                                )

                                HorizontalDivider(
                                    color = Naranja.copy(alpha = 0.35f)
                                )

                                Text(
                                    text = if (permisoConcedido) {
                                        "Permiso de notificaciones activo"
                                    } else {
                                        "Permiso de notificaciones pendiente"
                                    },
                                    color = Gris
                                )

                                OutlinedButton(
                                    onClick = {
                                        if (Build.VERSION.SDK_INT >= 33) {
                                            solicitarPermiso.launch(
                                                Manifest.permission
                                                    .POST_NOTIFICATIONS
                                            )
                                        } else {
                                            permisoConcedido = true
                                            mensaje = "No requiere permiso runtime"
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults
                                        .outlinedButtonColors(
                                            contentColor = Naranja
                                        )
                                ) {
                                    Text("SOLICITAR PERMISO")
                                }

                                Button(
                                    onClick = {
                                        if (tienePermiso()) {
                                            enviarNotificacion()
                                            mensaje = "Notificación enviada"
                                        } else {
                                            mensaje = "Primero concede el permiso"
                                        }
                                    },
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
                                        "ENVIAR NOTIFICACIÓN",
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        tituloDetalle = "Notificación local"
                                        mensajeDetalle =
                                            "Esta es una prueba de notificación."
                                        pantallaDetalle = true
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults
                                        .outlinedButtonColors(
                                            contentColor = Naranja
                                        )
                                ) {
                                    Text("ABRIR DETALLE")
                                }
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
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {

                                Text(
                                    text = "FIREBASE CLOUD MESSAGING",
                                    color = Naranja,
                                    fontWeight = FontWeight.Bold
                                )

                                HorizontalDivider(
                                    color = Naranja.copy(alpha = 0.35f)
                                )

                                Text(
                                    text = "TOKEN DEL DISPOSITIVO",
                                    color = Blanco,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = token,
                                    color = Gris,
                                    style = MaterialTheme.typography.bodySmall
                                )

                                Button(
                                    onClick = { obtenerToken() },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Naranja,
                                        contentColor = Color.Black
                                    )
                                ) {
                                    Text(
                                        "OBTENER TOKEN FCM",
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        if (
                                            token.isNotBlank() &&
                                            token != "Aún no se ha solicitado" &&
                                            token != "Obteniendo token..." &&
                                            token != "Error al obtener token"
                                        ) {
                                            clipboard.setText(
                                                AnnotatedString(token)
                                            )
                                            mensaje = "Token copiado"
                                        } else {
                                            mensaje = "Primero obtén el token"
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults
                                        .outlinedButtonColors(
                                            contentColor = Naranja
                                        )
                                ) {
                                    Text("COPIAR TOKEN")
                                }
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Tarjeta
                            )
                        ) {
                            Text(
                                text = mensaje,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                textAlign = TextAlign.Center,
                                color = Naranja
                            )
                        }

                        Text(
                            text = "Desarrollo Móvil Nativo • Práctica 15",
                            color = Gris,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }

    private fun tienePermiso(): Boolean {
        return Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
    }

    private fun crearCanal() {
        if (Build.VERSION.SDK_INT >= 26) {

            val canal = NotificationChannel(
                CANAL_ID,
                "Notificaciones de Practica 15",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones locales y mensajes FCM"
            }

            val manager = getSystemService(
                NotificationManager::class.java
            )

            manager.createNotificationChannel(canal)
        }
    }

    private fun enviarNotificacion() {

        if (!tienePermiso()) return

        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra("abrir_detalle", true)
            putExtra("titulo", "Notificación local")
            putExtra(
                "mensaje",
                "¡Funcionó! Abriste la notificación."
            )

            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            100,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val notificacion = NotificationCompat.Builder(
            this,
            CANAL_ID
        )
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Comunidad Notify")
            .setContentText("Toca aquí para abrir el detalle")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(this)
                .notify(100, notificacion)
        } catch (e: SecurityException) {
            Log.e("NOTIFICACIONES", "Permiso denegado", e)
        }
    }

    private fun procesarIntent(nuevoIntent: Intent?) {
        if (nuevoIntent?.getBooleanExtra("abrir_detalle", false) == true) {

            tituloDetalle = nuevoIntent.getStringExtra("titulo")
                ?: "Notificación"

            mensajeDetalle = nuevoIntent.getStringExtra("mensaje")
                ?: "Sin contenido"

            pantallaDetalle = true
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        procesarIntent(intent)
    }
}

@Composable
fun PantallaDetalle(
    titulo: String,
    mensaje: String,
    volver: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "DETALLE DE NOTIFICACIÓN",
            color = Naranja,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Tarjeta
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = titulo,
                    color = Naranja,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = mensaje,
                    color = Blanco
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = volver,
            colors = ButtonDefaults.buttonColors(
                containerColor = Naranja,
                contentColor = Color.Black
            )
        ) {
            Text("VOLVER AL INICIO")
        }
    }
}
