package org.firstinspires.ftc.teamcode.subsystems.turret.bigTurret

import dev.nextftc.hardware.RobotController
import dev.nextftc.hardware.actuators.NextServo
import org.firstinspires.ftc.teamcode.subsystems.turret.TurretHardware
import org.firstinspires.ftc.teamcode.util.TelemetryLogger

object BigTurretHardware : TurretHardware(BigTurretVars) {
    override val s: NextServo = NextServo(RobotController.expansionHub, 0)

    override fun telemetry() {
        TelemetryLogger.log("Big Turret Target", vars.targetPosition)
        TelemetryLogger.log("Big Turret Servo Pos", getPositionServo())
    }
}
