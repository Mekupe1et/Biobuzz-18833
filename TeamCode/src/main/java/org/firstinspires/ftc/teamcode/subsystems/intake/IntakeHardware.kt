package org.firstinspires.ftc.teamcode.subsystems.intake

import com.skeletonarmy.marrow.telemetry.modifiers.BoldModifier
import dev.nextftc.hardware.RobotController
import dev.nextftc.hardware.actuators.NextMotor
import dev.nextftc.hardware.actuators.NextServo
import org.firstinspires.ftc.teamcode.util.HtmlTelemetry
import org.firstinspires.ftc.teamcode.util.Subsystem

object IntakeHardware: Subsystem() {
    val intakeMotor = NextMotor(RobotController.expansionHub, 0)
    val intakeArmServo = NextServo(RobotController.expansionHub, 1)

    //raw interactions
    fun setPower(power: Double) = methodWarper { intakeMotor.throttle = power }

    fun setPose(pose: Double) = methodWarper { intakeArmServo.position = pose }

    fun setIntakeState(state: IntakeState) = methodWarper { IntakeVars.intakeState = state }

    fun setIntakeArmState(state: IntakeArmState) = methodWarper { IntakeVars.intakeArmState = state }

    override fun periodic() {
        setPower(IntakeVars.intakePower)
        setPose(IntakeVars.intakeArmPos)
    }

    override fun disabledPeriodic() {
        IntakeCommands.openIntakeArm.schedule()
    }
    override fun telemetry() {
        HtmlTelemetry.log("Intake State", IntakeVars.intakeState)
        HtmlTelemetry.log("Intake Power", IntakeVars.intakePower)
        HtmlTelemetry.log("Intake Arm Position", IntakeVars.intakeArmPos)
    }

}