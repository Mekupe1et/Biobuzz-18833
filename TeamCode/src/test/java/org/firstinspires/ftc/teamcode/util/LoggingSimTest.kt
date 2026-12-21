//package org.firstinspires.ftc.teamcode.util
//
//import com.pedropathing.math.Pose
//import org.firstinspires.ftc.teamcode.subsystems.intake.IntakeState
//import org.firstinspires.ftc.teamcode.subsystems.intake.IntakeVars
//import org.firstinspires.ftc.teamcode.subsystems.transfer.TransferState
//import org.firstinspires.ftc.teamcode.subsystems.transfer.TransferVars
//import org.junit.After
//import org.junit.Assert.*
//import org.junit.Before
//import org.junit.Test
//
//import java.io.File
//import kotlin.math.PI
//
//class LoggingSimTest {
//    companion object {
//        private const val SIMULATED_LOOP_COUNT = 250
//        private const val LOOP_PERIOD_SECONDS = 0.02
//    }
//
//    private class CapturingReceiver : LogDataReceiver {
//        val loops = mutableListOf<Map<String, Any?>>()
//
//        override fun putTable(table: LogTable) {
//            val telemetry = table.getSubtable("RealOutputs/Telemetry")
//            loops.add(
//                mapOf(
//                    "Battery" to telemetry.get("Battery", Double.NaN),
//                    "Intake State" to telemetry.get("Intake State", ""),
//                    "Intake Power" to telemetry.get("Intake Power", Double.NaN),
//                    "Transfer State" to telemetry.get("Transfer State", ""),
//                    "Run Turret" to telemetry.get("Run Turret", false),
//                    "Loop Count" to telemetry.get("Loop Count", -1),
//                    "Drive/Cmd/Forward" to telemetry.get("Drive/Cmd/Forward", Double.NaN),
//                    "Drive/Cmd/Turn" to telemetry.get("Drive/Cmd/Turn", Double.NaN),
//                    "Odometry Pose Logged" to
//                            (table.getSubtable("/Odometry").get("Pose2d") != null),
//                    "Pose X" to table.getSubtable("/Odometry/PedroInches").get("x", Double.NaN),
//                    "Pose Y" to table.getSubtable("/Odometry/PedroInches").get("y", Double.NaN),
//                )
//            )
//        }
//    }
//
//    private val logFolder = File("build/psikit-test")
//    private lateinit var receiver: CapturingReceiver
//    private var fakeTime = 1.0
//    @Before
//    fun startLogger() {
//        logFolder.mkdirs()
//        receiver = CapturingReceiver()
//        fakeTime = 0.0
//
//        Logger.recordMetadata("Robot", "Decode");
//        Logger.recordMetadata("Mode", "TeleOp");
//
//        Logger.reset()
//        Logger.disableConsoleCapture()
//        Logger.setTimeSource { fakeTime }
//        Logger.addDataReceiver(receiver)
//        Logger.addDataReceiver(RLOGWriter(logFolder.path + "/", "LoggingSimTest.rlog"))
//        Logger.start()
//    }
//
//    @After
//    fun stopLogger() {
//        Logger.end()
//    }
//
//    private fun simulateLoop(loop: Int) {
//        fakeTime += LOOP_PERIOD_SECONDS
//        Logger.periodicBeforeUser()
//
//        val sample = loop % 5
//        TelemetryLogger.log("Battery", 12.5 - sample * 0.1)
//        TelemetryLogger.log("Intake State", IntakeVars.intakeState)
//        TelemetryLogger.log("Intake Power", IntakeVars.intakePower)
//        TelemetryLogger.log("Transfer State", TransferVars.transferState)
//        TelemetryLogger.log("Run Turret", loop % 2 == 0)
//        TelemetryLogger.log("Loop Count", loop)
//
//        //movement
//        val driveCmd = 0.5 - sample * 0.1
//        val turnCmd = 0.1 - sample * 0.1
//
//        TelemetryLogger.log("Drive/Cmd/Forward", driveCmd)
//        TelemetryLogger.log("Drive/Cmd/Turn", turnCmd)
//        TelemetryLogger.log("Drive/Cmd/Pose", poseForLoop(loop))
//
//        Logger.periodicAfterUser(0.0, 0.0)
//    }
//
//    private fun poseForLoop(loop: Int): Pose {
//        val progress = loop.toDouble() / (SIMULATED_LOOP_COUNT - 1) * 4.0
//        val side = minOf(progress.toInt(), 3)
//        val sideProgress = progress - side
//        val sideLength = 48.0
//
//        return when (side) {
//            0 -> Pose(48.0 + sideLength * sideProgress, 48.0, 0.0)
//            1 -> Pose(96.0, 48.0 + sideLength * sideProgress, PI / 2.0)
//            2 -> Pose(96.0 - sideLength * sideProgress, 96.0, PI)
//            else -> Pose(48.0, 96.0 - sideLength * sideProgress, -PI / 2.0)
//        }
//    }
//
//    @Test
//    fun testLoggerIsRunning() {
//        assertTrue(Logger.isRunning())
//    }
//
//    @Test
//    fun testHtmlTelemetryValuesReachPsiKit() {
//        IntakeVars.intakeState = IntakeState.INTAKE
//        IntakeVars.intakePower = 0.75
//        TransferVars.transferState = TransferState.ON
//
//        for (loop in 0 until SIMULATED_LOOP_COUNT) {
//            simulateLoop(loop)
//        }
//        Logger.end()
//
//        assertEquals(SIMULATED_LOOP_COUNT, receiver.loops.size)
//        assertEquals(5.0, fakeTime, 1e-9)
//
//        val first = receiver.loops.first()
//        assertEquals(12.5, first["Battery"] as Double, 1e-5)
//        assertEquals("INTAKE", first["Intake State"])
//        assertEquals(0.75, first["Intake Power"] as Double, 1e-5)
//        assertEquals("ON", first["Transfer State"])
//        assertEquals(true, first["Run Turret"])
//        assertEquals(0, first["Loop Count"])
//        assertEquals(0.5, first["Drive/Cmd/Forward"] as Double, 1e-5)
//        assertEquals(0.1, first["Drive/Cmd/Turn"] as Double, 1e-5)
//        assertEquals(true, first["Odometry Pose Logged"])
//        assertEquals(48.0, first["Pose X"] as Double, 1e-5)
//        assertEquals(48.0, first["Pose Y"] as Double, 1e-5)
//
//        val secondSide = receiver.loops[SIMULATED_LOOP_COUNT / 3]
//        assertEquals(96.0, secondSide["Pose X"] as Double, 1e-5)
//        assertTrue(secondSide["Pose Y"] as Double > 48.0)
//
//        val last = receiver.loops.last()
//        assertEquals(12.1, last["Battery"] as Double, 1e-5)
//        assertEquals(SIMULATED_LOOP_COUNT - 1, last["Loop Count"])
//        assertEquals(0.1, last["Drive/Cmd/Forward"] as Double, 1e-5)
//        assertEquals(-0.3, last["Drive/Cmd/Turn"] as Double, 1e-5)
//        assertEquals(48.0, last["Pose X"] as Double, 1e-5)
//        assertEquals(48.0, last["Pose Y"] as Double, 1e-5)
//    }
//
//    @Test
//    fun testValuesChangeBetweenLoops() {
//        IntakeVars.intakeState = IntakeState.INTAKE
//        simulateLoop(0)
//
//        IntakeVars.intakeState = IntakeState.OUTTAKE
//        IntakeVars.intakePower = -0.9
//        simulateLoop(1)
//        Logger.end()
//
//        assertEquals("INTAKE", receiver.loops[0]["Intake State"])
//        assertEquals("OUTTAKE", receiver.loops[1]["Intake State"])
//        assertEquals(-0.9, receiver.loops[1]["Intake Power"] as Double, 1e-5)
//    }
//
//    @Test
//    fun testRlogFileIsWritten() {
//        simulateLoop(0)
//        simulateLoop(1)
//        Logger.end()
//
//        val logFile = File(logFolder, "LoggingSimTest.rlog")
//        assertTrue(logFile.exists())
//        assertTrue(logFile.length() > 0)
//    }
//}
