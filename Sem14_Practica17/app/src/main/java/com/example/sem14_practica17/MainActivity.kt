package com.example.sem14_practica17

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

private val Naranja = Color(0xFFFF8C00)
private val Fondo = Color(0xFF101014)
private val Tarjeta = Color(0xFF1D1D24)
private val Blanco = Color(0xFFF5F5F5)
private val Gris = Color(0xFFAAAAAA)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val colores = darkColorScheme(
                primary = Naranja,
                background = Fondo,
                surface = Tarjeta,
                onPrimary = Color.Black,
                onBackground = Blanco,
                onSurface = Blanco
            )

            MaterialTheme(colorScheme = colores) {
                PantallaPrincipal()
            }
        }
    }
}

@Composable
fun PantallaPrincipal(
    modelo: PracticaViewModel = viewModel()
) {

    val estado by modelo.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "STATE FLOW",
            color = Naranja,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold
        )

        Text(
            text = "ARQUITECTURA MVVM",
            color = Blanco,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Manejo de estados con Jetpack Compose",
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "CONTROL DE ESTADOS",
                    color = Naranja,
                    fontWeight = FontWeight.Bold
                )

                HorizontalDivider(
                    color = Naranja.copy(alpha = 0.35f)
                )

                Button(
                    onClick = {
                        modelo.cargarDatos()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Naranja,
                        contentColor = Color.Black
                    )
                ) {
                    Text(
                        text = "CARGAR DATOS",
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = {
                        modelo.cargarDatos(simularError = true)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Naranja
                    )
                ) {
                    Text("SIMULAR ERROR")
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Tarjeta
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Text(
                    text = "ESTADO DE LA INTERFAZ",
                    color = Naranja,
                    fontWeight = FontWeight.Bold
                )

                HorizontalDivider(
                    color = Naranja.copy(alpha = 0.35f)
                )

                when (val actual = estado) {

                    is UiState.Loading -> {
                        EstadoCargando()
                    }

                    is UiState.Success -> {
                        EstadoExitoso(actual.data)
                    }

                    is UiState.Error -> {
                        EstadoError(
                            mensaje = actual.message,
                            reintentar = {
                                modelo.reintentar()
                            }
                        )
                    }
                }
            }
        }

        Text(
            text = "Desarrollo Móvil Nativo • Práctica 17",
            color = Gris,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun EstadoCargando() {

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            CircularProgressIndicator(
                color = Naranja
            )

            Text(
                text = "Cargando información...",
                color = Blanco,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Procesando solicitud",
                color = Gris,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun EstadoExitoso(datos: List<String>) {

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Datos cargados correctamente",
            color = Naranja,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Materias disponibles: ${datos.size}",
            color = Gris
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            itemsIndexed(datos) { indice, materia ->

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Fondo
                    )
                ) {

                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        Surface(
                            color = Naranja,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "${indice + 1}",
                                modifier = Modifier.padding(10.dp),
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }

                        Text(
                            text = materia,
                            color = Blanco,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EstadoError(
    mensaje: String,
    reintentar: () -> Unit
) {

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            Text(
                text = "ERROR AL CARGAR",
                color = Naranja,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = mensaje,
                color = Blanco,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Puedes intentar nuevamente",
                color = Gris,
                textAlign = TextAlign.Center
            )

            Button(
                onClick = reintentar,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Naranja,
                    contentColor = Color.Black
                )
            ) {
                Text(
                    text = "REINTENTAR",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
