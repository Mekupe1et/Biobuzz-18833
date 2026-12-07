package org.firstinspires.ftc.teamcode.util

import android.R
import com.pedropathing.math.Pose
import com.skeletonarmy.marrow.telemetry.FormatBuilder
import com.skeletonarmy.marrow.telemetry.MarrowTelemetry
import com.skeletonarmy.marrow.telemetry.TelemetryModifier
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.psilynx.psikit.core.Logger
import org.psilynx.psikit.ftc.PedroFollowerOdometryLogger

object HtmlTelemetry {
    private const val PSIKIT_PREFIX = "Telemetry"

    private val backends: MutableSet<Telemetry> = mutableSetOf()
    private val marrowTelemetry by lazy { MarrowTelemetry(MyOpModeManager.telemetry) }

    private val psiKitLines = mutableListOf<String>()

    fun addBackend(telemetry: Telemetry) {
        backends.add(telemetry)
    }

    fun addData(caption: String, value: Any?, vararg modifiers: TelemetryModifier) {
        val strValue = value?.toString() ?: "null"
        for (backend in backends) {
            backend.addData(caption, strValue)
        }
        marrowTelemetry.addData(caption, strValue, *modifiers)
        recordPsiKit(caption, value)
    }

    fun addData(caption: String, formatBuilder: FormatBuilder) {
        val formatted = formatBuilder.format()
        for (backend in backends) {
            backend.addData(caption, formatted)
        }
        marrowTelemetry.addData(caption, formatted)
        recordPsiKit(caption, formatted)
    }

    fun addLine(line: Any?, vararg modifiers: TelemetryModifier) {
        val strLine = line?.toString() ?: ""
        for (backend in backends) {
            backend.addLine(strLine)
        }
        marrowTelemetry.addData(null, strLine, *modifiers)
        psiKitLines.add(strLine)
    }

    fun addLine(formatBuilder: FormatBuilder) {
        val formatted = formatBuilder.format()
        for (backend in backends) {
            backend.addLine(formatted)
        }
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

        if (Logger.isRunning()) {
            Logger.recordOutput("$PSIKIT_PREFIX/Lines", psiKitLines.toTypedArray())
        }
        psiKitLines.clear()
    }

    // pskit

    fun recordOutput(caption: String, value: Any?) {
        if (!Logger.isRunning()) return
        val key = "$PSIKIT_PREFIX/$caption"
        when (value) {
            is Double -> Logger.recordOutput(key, value)
            is Float -> Logger.recordOutput(key, value)
            is Int -> Logger.recordOutput(key, value)
            is Long -> Logger.recordOutput(key, value)
            is Short -> Logger.recordOutput(key, value.toInt())
            is Byte -> Logger.recordOutput(key, value.toInt())
            is Number -> Logger.recordOutput(key, value.toDouble())
            is Boolean -> Logger.recordOutput(key, value)
            is DoubleArray -> Logger.recordOutput(key, value)
            is IntArray -> Logger.recordOutput(key, value)
            is BooleanArray -> Logger.recordOutput(key, value)
            is Pose -> PedroFollowerOdometryLogger.log(
                name = caption,
                xInches = value.x(),
                yInches = value.y(),
                headingRad = value.heading()
            )
            is Enum<*> -> Logger.recordOutput(key, value.name)
            else -> Logger.recordOutput(key, value?.toString() ?: "null")
        }
    }

    fun recordMetadata(caption: String, value: Any?) {
        if (!Logger.isRunning()) return
        val key = "$PSIKIT_PREFIX/Metadata/$caption"
        when (value) {
            is Double -> Logger.recordMetadata(key, value?.toString() ?: "null")
            is Float -> Logger.recordMetadata(key, value?.toString() ?: "null")
            is Int -> Logger.recordMetadata(key, value?.toString() ?: "null")
            is Long -> Logger.recordMetadata(key, value?.toString() ?: "null")
            is Short -> Logger.recordMetadata(key, value?.toString() ?: "null")
            is Byte -> Logger.recordMetadata(key, value?.toString() ?: "null")
            is Number -> Logger.recordMetadata(key, value?.toString() ?: "null")
            is Boolean -> Logger.recordMetadata(key, value?.toString() ?: "null")
            is DoubleArray -> Logger.recordMetadata(key, value?.toString() ?: "null")
            is IntArray -> Logger.recordMetadata(key, value?.toString() ?: "null")
            is BooleanArray -> Logger.recordMetadata(key, value?.toString() ?: "null")
            is Enum<*> -> Logger.recordMetadata(key, value.name)
            else -> Logger.recordMetadata(key, value?.toString() ?: "null")
        }
    }
    internal fun recordPsiKit(caption: String, value: Any?) {
        if (!Logger.isRunning()) return
        val key = "$PSIKIT_PREFIX/$caption"
        when (value) {
            is Double -> Logger.recordOutput(key, value)
            is Float -> Logger.recordOutput(key, value)
            is Int -> Logger.recordOutput(key, value)
            is Long -> Logger.recordOutput(key, value)
            is Short -> Logger.recordOutput(key, value.toInt())
            is Byte -> Logger.recordOutput(key, value.toInt())
            is Number -> Logger.recordOutput(key, value.toDouble())
            is Boolean -> Logger.recordOutput(key, value)
            is DoubleArray -> Logger.recordOutput(key, value)
            is IntArray -> Logger.recordOutput(key, value)
            is BooleanArray -> Logger.recordOutput(key, value)
            is Enum<*> -> Logger.recordOutput(key, value.name)
            else -> Logger.recordOutput(key, value?.toString() ?: "null")
        }
    }
}
