package org.firstinspires.ftc.teamcode.util

import com.bylazar.telemetry.PanelsTelemetry
import com.skeletonarmy.marrow.telemetry.HtmlColor
import com.skeletonarmy.marrow.telemetry.modifiers.BoldModifier
import com.skeletonarmy.marrow.telemetry.modifiers.ColorModifier
import com.skeletonarmy.marrow.telemetry.modifiers.ConditionalModifier
import com.skeletonarmy.marrow.telemetry.modifiers.ItalicModifier
import dev.nextftc.hardware.lynx.NextLynxModule
import dev.nextftc.robot.opmode.BlazeBulkReadHook
import dev.nextftc.robot.opmode.BlazeOpMode
import dev.nextftc.telemetry.ftc.FtcTelemetry
import org.firstinspires.ftc.teamcode.subsystems.global.Robot
import org.firstinspires.ftc.teamcode.subsystems.global.Robot.voltage
import java.util.Locale


open class MyOpmode(private val disable: List<Subsystem> = emptyList()) : BlazeOpMode(
    Robot,
    BlazeBulkReadHook(NextLynxModule.Type.CONTROL_HUB, false),
    BlazeBulkReadHook(NextLynxModule.Type.EXPANSION_HUB, false),
) {
    companion object {
        var totalLoopTime = 0.0
    }
    init {
        FtcTelemetry.config.driverStationPrefixes =
            (listOf("/Battery", "/Telemetry") +
                Subsystem.subsystems.map { "/${it.javaClass.simpleName}" })
                .distinct()
        TelemetryLogger.addBackend(PanelsTelemetry.ftcTelemetry)
    }

    override fun disabledPeriodic() = runLoopPhase({ disabledPeriodic() }) { playLoop() }
    override fun start() = runPhase({ start() }) { pressStart() }
    override fun periodic() = runLoopPhase({ periodic() }) { loop() }
    override fun end() = runPhase({ end() }) { finish() }

    override fun onExpansionHubBulkData() {
        forEachSubsystem { pid() }
        onExpHubBulk()
    }

    override fun onControlHubBulkData() = onCtrlHubBulk()
    override fun onLocalizationData() = onLocData()

    private inline fun runLoopPhase(
        noinline subsystemAction: Subsystem.() -> Unit,
        userAction: () -> Unit
    ) {
        val startNano = System.nanoTime()
        forEachSubsystem(subsystemAction)
        userAction()
        totalLoopTime = (System.nanoTime() - startNano) / 1_000_000.0
        forEachTelemetry()
    }

    private inline fun runPhase(
        noinline subsystemAction: Subsystem.() -> Unit,
        userAction: () -> Unit
    ) {
        forEachSubsystem(subsystemAction)
        userAction()
        forEachTelemetry()
    }

    private fun forEachSubsystem(action: Subsystem.() -> Unit) {
        Subsystem.subsystems.forEach { subsystem ->
            if(disable.contains(subsystem))
                return@forEach
            subsystem.methodWarper { subsystem.action() }
        }
    }

    private fun forEachTelemetry() {
        TelemetryLogger.addData(
            "Battery", voltage, ConditionalModifier(
                 { voltage < 11.0 },
                ColorModifier(HtmlColor.RED),
                ColorModifier(HtmlColor.GREEN),
                )
        )
        Subsystem.subsystems.forEach {
            TelemetryLogger.subsystemPrefix = it.javaClass.simpleName
            TelemetryLogger.log("--${it.javaClass.simpleName}--", BoldModifier())
            it.telemetry()
            TelemetryLogger.log("Subsystem Loop Time: ${it.looptime} ms", ItalicModifier())
            TelemetryLogger.subsystemPrefix = ""
        }
        TelemetryLogger.log("Total Loop Time: ${String.format(Locale.US, "%.2f", totalLoopTime)} ms", BoldModifier())
        TelemetryLogger.update()
    }

    /** Called repeatedly while the OpMode is in the INIT phase. */
    open fun playLoop() {}

    /** Called exactly once after the PLAY button is pressed. */
    open fun pressStart() {}

    /** Called repeatedly while the OpMode is actively running. */
    open fun loop() {}

    /** Called exactly once when the OpMode finishes execution. */
    open fun finish() {}

    open fun onCtrlHubBulk() {}
    open fun onExpHubBulk() {}
    open fun onLocData() {}
}