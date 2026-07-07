package com.example.data

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

object TelemetryService {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var simulationJob: Job? = null

    private val _isSimulating = MutableStateFlow(false)
    val isSimulating = _isSimulating.asStateFlow()

    fun startSimulation() {
        if (simulationJob != null && simulationJob?.isActive == true) return

        _isSimulating.value = true
        simulationJob = serviceScope.launch {
            while (isActive) {
                delay(6000) // update every 6 seconds for a responsive real-time feel
                simulateStep()
            }
        }
    }

    fun stopSimulation() {
        simulationJob?.cancel()
        simulationJob = null
        _isSimulating.value = false
    }

    private fun simulateStep() {
        // 1. Update Bus Route ETAs and telemetry
        val currentRoutes = AppState.allRoutes.value
        val updatedRoutes = currentRoutes.map { route ->
            // Parse numerical ETA from string "12 min"
            val etaNumber = route.eta.replace(" min", "").toIntOrNull() ?: 5
            
            val newEtaNumber = if (etaNumber <= 1) {
                // Reset with a new bus sequence
                Random.nextInt(15, 25)
            } else {
                etaNumber - 1
            }

            // Fluctuating confidence level
            val confidenceChange = Random.nextInt(-3, 4)
            val newConfidence = (route.confidence + confidenceChange).coerceIn(80, 99)

            // Dynamic crowd level changes with low probability
            val crowdLevels = listOf("Light", "Moderate", "Full", "Crowded")
            val newCrowdLevel = if (Random.nextFloat() < 0.25f) {
                crowdLevels.random()
            } else {
                route.crowdLevel
            }

            route.copy(
                eta = "$newEtaNumber min",
                confidence = newConfidence,
                crowdLevel = newCrowdLevel
            )
        }
        
        // Push updated routes to AppState
        AppState.updateRoutes(updatedRoutes)

        // 2. Randomly inject dynamic live community signals from other virtual commuters
        if (Random.nextFloat() < 0.18f) {
            val virtualUserNames = listOf("Siddharth", "Priya K.", "Rohan", "Meera", "Vikram", "Tanvi")
            val selectedUser = virtualUserNames.random()
            val simulatedSignals = listOf(
                "Bus ${updatedRoutes.random().routeNumber} spotted moving smoothly near Silk Board" to "location",
                "Slight bottleneck near Whitefield ITPL entrance" to "alert",
                "Bus ${updatedRoutes.random().routeNumber} arrived at destination on time" to "location",
                "Moderate rain starting near Electronic City" to "alert",
                "Verification count increased for Route ${updatedRoutes.random().routeNumber}" to "location"
            )
            val (title, type) = simulatedSignals.random()
            
            // Add signal to the app state
            AppState.addSimulatedSignal(title, type, selectedUser)
        }
    }
}
