package org.firstinspires.ftc.teamcode.subsystems.intake

import com.skeletonarmy.marrow.telemetry.modifiers.BoldModifier
import dev.nextftc.hardware.actuators.NextMotor
import dev.nextftc.hardware.actuators.NextServo
import org.firstinspires.ftc.teamcode.util.Subsystem
import org.firstinspires.ftc.teamcode.util.TelemetryLogger

object IntakeHardware: Subsystem() {
    val intakeMotor = NextMotor("intk_mtr")
    val intakeArmServo = NextServo("intk_arm")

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
        TelemetryLogger.log("Intake State", IntakeVars.intakeState)
        TelemetryLogger.log("Intake Power", IntakeVars.intakePower)
        TelemetryLogger.log("Intake Arm Position", IntakeVars.intakeArmPos)
    }

}