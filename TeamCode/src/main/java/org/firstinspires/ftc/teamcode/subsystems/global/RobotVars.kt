package org.firstinspires.ftc.teamcode.subsystems.global

import com.bylazar.configurables.annotations.Configurable
import com.pedropathing.math.Pose
import com.pedropathing.math.Vector
import com.pedropathing.math.Vector2D
import org.firstinspires.ftc.teamcode.subsystems.drive.DriveHardware.getPoseEstimate

@Configurable
object RobotVars {
    @JvmField var nominalVoltage = 12.0
    @JvmField var targetSwitchY = 70.5
    val targetVector: Vector2D
        get() = target-robotPose.toVector2D()
    val robotPose: Pose
        get() = getPoseEstimate()
    val target: Vector2D
        get() = if (robotPose.y() > targetSwitchY) targetClose else targetFar
    @JvmField var targetClose = Vector(0.0, 0.0).toVector2D()
    @JvmField var targetFar = Vector(0.0, 0.0).toVector2D()
}