package org.firstinspires.ftc.teamcode.util

import com.bylazar.opmodecontrol.Plugin.activeOpMode
import com.pedropathing.math.Pose
import com.skeletonarmy.marrow.telemetry.FormatBuilder
import com.skeletonarmy.marrow.telemetry.MarrowTelemetry
import com.skeletonarmy.marrow.telemetry.TelemetryModifier
import dev.nextftc.telemetry.Telemetry as NextFtcTelemetry
import dev.nextftc.telemetry.ftc.FtcTelemetry
import org.firstinspires.ftc.robotcore.external.Telemetry


object TelemetryLogger {
    var subsystemPrefix = ""
    private val backends: MutableSet<Telemetry> = mutableSetOf()
    private val marrowTelemetry by lazy { MarrowTelemetry(MyOpModeManager.telemetry) }
    private var lineIndex = 0

    private val psiKitLines = mutableListOf<String>()

    fun addBackend(telemetry: Telemetry) {
        backends.add(telemetry)
    }

    fun addData(caption: String, value: Any?, vararg modifiers: TelemetryModifier) {
        val strValue = value?.toString() ?: "null"
        val path = if (subsystemPrefix.isBlank()) caption else "$subsystemPrefix/$caption"
        for (backend in backends) {
            backend.addData(path, strValue)
        }
        NextFtcTelemetry.log(path, strValue)
        if (activeOpMode != null) {
            marrowTelemetry.addData(path, strValue, *modifiers)
        }
    }

    fun addData(caption: String, formatBuilder: FormatBuilder) {
        val formatted = formatBuilder.format()
        val path = if (subsystemPrefix.isBlank()) caption else "$subsystemPrefix/$caption"
        for (backend in backends) {
            backend.addData(path, formatted)
        }
        NextFtcTelemetry.log(path, formatted)
        marrowTelemetry.addData(path, formatted)
    }

    fun addLine(line: Any?, vararg modifiers: TelemetryModifier) {
        val strLine = line?.toString() ?: ""
        for (backend in backends) {
            backend.addLine(strLine)
        }
        NextFtcTelemetry.log("Telemetry/Line/$lineIndex", strLine)
        lineIndex++
        marrowTelemetry.addData(null, strLine, *modifiers)
        psiKitLines.add(strLine)
    }

    fun addLine(formatBuilder: FormatBuilder) {
        val formatted = formatBuilder.format()
        for (backend in backends) {
            backend.addLine(formatted)
        }
        NextFtcTelemetry.log("Telemetry/Line/$lineIndex", formatted)
        lineIndex++
        marrowTelemetry.addData(null, formatted)
        psiKitLines.add(formatted)
    }

    fun log(caption: String, value: Any?, vararg modifiers: TelemetryModifier) {
        addData(caption, value, *modifiers)
    }

    fun log(line: Any?) {
        addLine(line)
    }

    fun log(line: String, modifier: TelemetryModifier, vararg extraModifiers: TelemetryModifier) {
        addLine(line, modifier, *extraModifiers)
    }

    fun update() {
        for (backend in backends) {
            backend.update()
        }
        marrowTelemetry.update()
        FtcTelemetry.update()
        lineIndex = 0
    }
}
