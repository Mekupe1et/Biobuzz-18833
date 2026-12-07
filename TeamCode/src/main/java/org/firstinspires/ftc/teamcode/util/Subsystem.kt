package org.firstinspires.ftc.teamcode.util

import org.firstinspires.ftc.teamcode.util.Util.getTimeStamp
import dev.nextftc.robot.Telemetry

abstract class Subsystem {
    companion object{
        val subsystems = ArrayList<Subsystem>()
    }
    init {
        subsystems.add(this)
    }
    var looptime = 0.0
    private val methodWarperDepth = ThreadLocal<Int>()
    /** Called repeatedly while the OpMode is in the INIT phase. */
    open fun disabledPeriodic() {}

    /** Called exactly once after the PLAY button is pressed. */
    open fun start() {}

    /** Called repeatedly while the OpMode is actively running. */
    open fun periodic() {}

    /** Called exactly once when the OpMode finishes execution. */
    open fun end() {}

    open fun telemetry() {}

    open fun pid(){}

    fun <T> methodWarper(action: () -> T): T {
        val depth = methodWarperDepth.get() ?: 0
        val startTime = if (depth == 0) getTimeStamp() else 0L
        methodWarperDepth.set(depth + 1)
        return try {
            action()
        } finally {
            if (depth == 0) {
                methodWarperDepth.remove()
                addToTime(startTime)
            } else {
                methodWarperDepth.set(depth)
            }
        }
    }

    open fun addToTime(startTime: Long) {
        looptime += getTimeStamp() - startTime
    }

}