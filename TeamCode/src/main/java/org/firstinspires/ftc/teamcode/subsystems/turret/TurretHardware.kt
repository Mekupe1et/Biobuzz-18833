package org.firstinspires.ftc.teamcode.subsystems.turret

import androidx.core.math.MathUtils.clamp
import dev.nextftc.hardware.actuators.NextServo
import dev.nextftc.units.radians
import org.firstinspires.ftc.teamcode.subsystems.drive.DriveHardware
import org.firstinspires.ftc.teamcode.subsystems.drive.DriveHardware.follower
import org.firstinspires.ftc.teamcode.subsystems.global.RobotVars.robotPose
import org.firstinspires.ftc.teamcode.subsystems.global.RobotVars.targetVector
import org.firstinspires.ftc.teamcode.util.MyOpmode
import org.firstinspires.ftc.teamcode.util.Subsystem
import org.firstinspires.ftc.teamcode.util.TelemetryLogger
import org.firstinspires.ftc.teamcode.util.Util.rotateVector
import org.firstinspires.ftc.teamcode.util.Util.vectorAngle
import org.firstinspires.ftc.teamcode.util.Util.wrap360
import kotlin.math.atan2
import kotlin.math.sin
import kotlin.math.cos

abstract class TurretHardware(val vars: TurretVars) : Subsystem() {
    // Lazy initialize to avoid null refs during object creation
    protected abstract val s: NextServo


    // --- CACHED VALUES (The "Snapshot") ---
    private var cachedServoPos = 0.0
    private var lastSetPos = -1.0 // Track what we LAST sent to the hub


    var targetVec = targetVector.plus((rotateVector(vars.turretPos, robotPose.heading())))

    /**
     * Read all hardware ONCE at the start of the loop.
     * This eliminates redundant I2C/USB overhead.
     */
    override fun periodic() {
        cachedServoPos = s.position
    }

    fun setPosition(pos: Double) = methodWarper {
        // Optimization: Only write to hardware if the change is significant (> 0.1%)
        // This keeps the Control Hub's command buffer clear.
        if (Math.abs(lastSetPos - pos) > 0.0001) {
            s.position = pos
            lastSetPos = pos
        }
    }

    fun setAngle(angle: Double) = methodWarper {
        // Multiplication is slightly faster than division; pre-calc 1/servoRange if possible
        val pos = (angle + vars.servoOffset + (vars.servoRange * 0.5)) / vars.servoRange
        setPosition(pos)
    }


    fun getPositionServo(): Double = cachedServoPos
    fun getTargetAngle(): Double = cachedServoPos * 360.0

    fun getGlobalHeadingTarget(): Double = methodWarper {
        val baseHeading = -Math.toDegrees(DriveHardware.getPoseEstimate().heading())
        wrap360(baseHeading + getTargetAngle())
    }

    /**
     * Normalizes an angle to [-PI, PI] using atan2 for O(1) performance.
     * Much faster than while loops for large angles.
     */
    protected fun fastNormalizeRad(radians: Double): Double = methodWarper {
        atan2(sin(radians), cos(radians))
    }
    fun update () = methodWarper{
        if (!vars.runTurret) return@methodWarper
        // 1. Snapshot robot state to local variables
        val robotHeadingRad = robotPose.heading().radians + (follower.value.twist().omega.radians * MyOpmode.totalLoopTime / 1000.0) + follower.value.twist().omega.radians * vars.rotationPred
        val globalTargetAngleRad = vectorAngle(targetVec)

        var localAngleRad = globalTargetAngleRad - robotHeadingRad.magnitude

        // 3. Normalize to shortest path
        localAngleRad = fastNormalizeRad(localAngleRad)

        // 4. Convert and Clamp
        val localAngleDeg = Math.toDegrees(localAngleRad)
        val finalAngle = clamp(localAngleDeg, -vars.servoRange * 0.5, vars.servoRange * 0.5)

        setAngle(finalAngle)
    }

    override fun start() {
        vars.runTurret = true
        lastSetPos = -1.0
        vars.targetPosition = 180.0
    }

    override fun telemetry() {
        TelemetryLogger.addData("Turret Servo Pos", getPositionServo())
        TelemetryLogger.addData("Turret Target Angle", getTargetAngle())
        TelemetryLogger.addData("Turret Global Heading Target", getGlobalHeadingTarget())
        TelemetryLogger.addData("Turret Target Vector", targetVec)
        TelemetryLogger.addData("Turret Robot Heading", Math.toDegrees(robotPose.heading().radians.baseUnitMagnitude))
        TelemetryLogger.addData("Turret Global Target Angle", Math.toDegrees(vectorAngle(targetVec)))
        TelemetryLogger.addData("Turret Servo Range", vars.servoRange)
        TelemetryLogger.addData("Turret Servo Offset", vars.servoOffset)
        TelemetryLogger.addData("Turret Run Turret", vars.runTurret)
        TelemetryLogger.addData("Turret Turret Pos", vars.turretPos)
        TelemetryLogger.addData("Turret Rotation Prediction", vars.rotationPred)
    }

}