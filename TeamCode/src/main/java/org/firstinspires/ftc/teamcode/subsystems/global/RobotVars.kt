package org.firstinspires.ftc.teamcode.subsystems.global

import com.pedropathing.math.Vector
import org.firstinspires.ftc.teamcode.subsystems.drive.DriveHardware.getPoseEstimate

object RobotVars {
    @JvmField var nominalVoltage = 12.0
    var targetVector = Vector(0.0, 0.0)
    val robotPose: Vector
        get() = Vector(getPoseEstimate().x(), getPoseEstimate().y())
}