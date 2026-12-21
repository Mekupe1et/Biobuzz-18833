package org.firstinspires.ftc.teamcode.subsystems.turret.smallTurret

import dev.nextftc.hardware.RobotController
import dev.nextftc.hardware.actuators.NextServo
import org.firstinspires.ftc.teamcode.subsystems.turret.TurretHardware
import org.firstinspires.ftc.teamcode.util.TelemetryLogger

object SmallTurretHardware : TurretHardware(SmallTurretVars) {
    override val s: NextServo = NextServo(RobotController.expansionHub, 0)

    override fun telemetry() {
        TelemetryLogger.log("Small Turret Target", vars.targetPosition)
        TelemetryLogger.log("Small Turret Servo Pos", getPositionServo())
    }
}
