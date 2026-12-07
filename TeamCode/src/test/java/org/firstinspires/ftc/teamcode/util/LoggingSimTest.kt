package org.firstinspires.ftc.teamcode.util

import org.firstinspires.ftc.teamcode.subsystems.intake.IntakeState
import org.firstinspires.ftc.teamcode.subsystems.intake.IntakeVars
import org.firstinspires.ftc.teamcode.subsystems.transfer.TransferState
import org.firstinspires.ftc.teamcode.subsystems.transfer.TransferVars
import org.firstinspires.ftc.teamcode.util.MyOpModeManager.gp1
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.psilynx.psikit.core.LogDataReceiver
import org.psilynx.psikit.core.LogTable
import org.psilynx.psikit.core.Logger
import org.psilynx.psikit.core.rlog.RLOGWriter
import java.io.File

class LoggingSimTest {

    private class CapturingReceiver : LogDataReceiver {
        val loops = mutableListOf<Map<String, Any?>>()

        override fun putTable(table: LogTable) {
            val telemetry = table.getSubtable("RealOutputs/Telemetry")
            loops.add(
                mapOf(
                    "Battery" to telemetry.get("Battery", Double.NaN),
                    "Intake State" to telemetry.get("Intake State", ""),
                    "Intake Power" to telemetry.get("Intake Power", Double.NaN),
                    "Transfer State" to telemetry.get("Transfer State", ""),
                    "Run Turret" to telemetry.get("Run Turret", false),
                    "Loop Count" to telemetry.get("Loop Count", -1),
                )
            )
        }
    }

    private val logFolder = File("build/psikit-test")
    private lateinit var receiver: CapturingReceiver
    private var fakeTime = 0.0
    @Before
    fun startLogger() {
        logFolder.mkdirs()
        receiver = CapturingReceiver()
        fakeTime = 0.0

        Logger.recordMetadata("Robot", "Decode");
        Logger.recordMetadata("Mode", "TeleOp");

        Logger.reset()
        Logger.disableConsoleCapture()
        Logger.setTimeSource { fakeTime }
        Logger.addDataReceiver(receiver)
        Logger.addDataReceiver(RLOGWriter(logFolder.path + "/", "LoggingSimTest.rlog"))
        Logger.start()
    }

    @After
    fun stopLogger() {
        Logger.end()
    }

    private fun simulateLoop(loop: Int) {
        fakeTime += 0.02
        Logger.periodicBeforeUser()

        HtmlTelemetry.recordPsiKit("Battery", 12.5 - loop * 0.1)
        HtmlTelemetry.recordPsiKit("Intake State", IntakeVars.intakeState)
        HtmlTelemetry.recordPsiKit("Intake Power", IntakeVars.intakePower)
        HtmlTelemetry.recordPsiKit("Transfer State", TransferVars.transferState)
        HtmlTelemetry.recordPsiKit("Run Turret", loop % 2 == 0)
        HtmlTelemetry.recordPsiKit("Loop Count", loop)

        //movement
        var driveCmd = 0.5 - loop * 0.1
        var turnCmd = 0.1 - loop * 0.1

        HtmlTelemetry.recordOutput("Drive/Cmd/Forward", driveCmd)
        HtmlTelemetry.recordOutput("Drive/Cmd/Turn", turnCmd)

        Logger.periodicAfterUser(0.0, 0.0)
    }

    @Test
    fun testLoggerIsRunning() {
        assertTrue(Logger.isRunning())
    }

    @Test
    fun testHtmlTelemetryValuesReachPsiKit() {
        IntakeVars.intakeState = IntakeState.INTAKE
        IntakeVars.intakePower = 0.75
        TransferVars.transferState = TransferState.ON

        for (loop in 0 until 5) {
            simulateLoop(loop)
        }
        Logger.end()

        assertEquals(5, receiver.loops.size)

        val first = receiver.loops.first()
        assertEquals(12.5, first["Battery"] as Double, 1e-5)
        assertEquals("INTAKE", first["Intake State"])
        assertEquals(0.75, first["Intake Power"] as Double, 1e-5)
        assertEquals("ON", first["Transfer State"])
        assertEquals(true, first["Run Turret"])
        assertEquals(0, first["Loop Count"])

        val last = receiver.loops.last()
        assertEquals(12.1, last["Battery"] as Double, 1e-5)
        assertEquals(4, last["Loop Count"])
    }

    @Test
    fun testValuesChangeBetweenLoops() {
        IntakeVars.intakeState = IntakeState.INTAKE
        simulateLoop(0)

        IntakeVars.intakeState = IntakeState.OUTTAKE
        IntakeVars.intakePower = -0.9
        simulateLoop(1)
        Logger.end()

        assertEquals("INTAKE", receiver.loops[0]["Intake State"])
        assertEquals("OUTTAKE", receiver.loops[1]["Intake State"])
        assertEquals(-0.9, receiver.loops[1]["Intake Power"] as Double, 1e-5)
    }

    @Test
    fun testRlogFileIsWritten() {
        simulateLoop(0)
        simulateLoop(1)
        Logger.end()

        val logFile = File(logFolder, "LoggingSimTest.rlog")
        assertTrue(logFile.exists())
        assertTrue(logFile.length() > 0)
    }
}
