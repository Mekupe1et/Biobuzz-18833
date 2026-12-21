//package org.firstinspires.ftc.teamcode.util
//
//import dev.nextftc.telemetry.Telemetry
//import dev.nextftc.telemetry.backend.MockTelemetryBackend
//import org.junit.After
//import org.junit.Assert.assertEquals
//import org.junit.Before
//import org.junit.Test
//
//class TelemetryLoggerNextFtcTest {
//    private lateinit var backend: MockTelemetryBackend
//
//    @Before
//    fun registerBackend() {
//        backend = MockTelemetryBackend()
//        Telemetry.registry.register(backend)
//        TelemetryLogger.subsystemPrefix = "Drive"
//    }
//
//    @After
//    fun unregisterBackend() {
//        TelemetryLogger.subsystemPrefix = ""
//        Telemetry.registry.unregister(backend)
//    }
//
//    @Test
//    fun logsDataAndLinesToNextFtcTelemetry() {
//        TelemetryLogger.log("Battery", 12.5)
//        TelemetryLogger.log("Drive ready")
//
//        assertEquals(listOf("12.5"), backend.valuesAt("Drive/Battery"))
//
//        val linePath = backend.paths.single { it.startsWith("Telemetry/Line/") }
//        assertEquals(listOf("Drive ready"), backend.valuesAt(linePath))
//    }
//}
