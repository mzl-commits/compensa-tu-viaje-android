package com.compensatuviaje.tracker.feature.vehicle

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.compensatuviaje.tracker.designsystem.BigActionButton
import com.compensatuviaje.tracker.model.Truck

@Composable
fun VehicleScreen(
    onConfirmed: () -> Unit = {},
    onLogout: () -> Unit = {},
    viewModel: VehicleViewModel? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (viewModel == null) {
            // Placeholder/Fallback if ViewModel is not provided
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Error: ViewModel no proporcionado", color = MaterialTheme.colorScheme.error)
            }
            return@Surface
        }

        val uiState by viewModel.uiState.collectAsState()

        when (val state = uiState) {
            is VehicleUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 4.dp
                    )
                }
            }
            is VehicleUiState.Content -> {
                VehicleContent(
                    truck = state.truck,
                    isConfirming = state.isConfirming,
                    onConfirm = { viewModel.onConfirm(onConfirmed) },
                    onLogout = { viewModel.onLogout(onLogout) }
                )
            }
            is VehicleUiState.Error -> {
                VehicleErrorState(
                    message = state.message,
                    onLogout = { viewModel.onLogout(onLogout) }
                )
            }
        }
    }
}

@Composable
private fun VehicleContent(
    truck: Truck,
    isConfirming: Boolean,
    onConfirm: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Section: Title & Icon
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 40.dp)
        ) {
            Text(
                text = "Confirmación de Vehículo",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Verificá que los datos coincidan con tu camión asignado antes de iniciar la ruta.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Premium Truck Icon Circle with Gradient Background
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.LocalShipping,
                    contentDescription = "Icono de camión",
                    tint = Color.White,
                    modifier = Modifier.size(64.dp)
                )
            }
        }

        // Middle Section: License Plate Card & Details
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Stylized License Plate View
            Card(
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFF176) // Yellow license plate background
                ),
                border = BorderStroke(3.dp, Color.Black),
                modifier = Modifier
                    .width(260.dp)
                    .height(90.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = truck.licensePlate.uppercase(),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 4.sp
                        ),
                        color = Color.Black,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Vehicle Category Detail
            Text(
                text = "CATEGORÍA DEL VEHÍCULO",
                style = MaterialTheme.typography.labelLarge,
                color = Color.Gray,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = truck.category.replace("_", " ").uppercase(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Bottom Section: Actions
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BigActionButton(
                text = if (isConfirming) "Asociando..." else "Confirmar y continuar",
                onClick = onConfirm,
                enabled = !isConfirming,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedButton(
                onClick = onLogout,
                enabled = !isConfirming,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(100) // Match design system button shape
            ) {
                Text(
                    text = "Cerrar sesión",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun VehicleErrorState(
    message: String,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = "Advertencia",
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(72.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Error de Configuración",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onErrorContainer
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(32.dp))
        BigActionButton(
            text = "Volver al login",
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun VehicleContentPreview() {
    com.compensatuviaje.tracker.designsystem.AppTheme {
        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            VehicleContent(
                truck = Truck("truck-123", "ABC-123", "camion_semirremolque"),
                isConfirming = false,
                onConfirm = {},
                onLogout = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun VehicleErrorPreview() {
    com.compensatuviaje.tracker.designsystem.AppTheme {
        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            VehicleErrorState(
                message = "No se encontró información del vehículo. Cerrá sesión e intentá de nuevo.",
                onLogout = {}
            )
        }
    }
}

