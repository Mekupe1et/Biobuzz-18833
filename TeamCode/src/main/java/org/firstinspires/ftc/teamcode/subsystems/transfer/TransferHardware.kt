package org.firstinspires.ftc.teamcode.subsystems.transfer

import dev.nextftc.hardware.actuators.NextMotor
import dev.nextftc.hardware.actuators.NextServo
import org.firstinspires.ftc.teamcode.util.TelemetryLogger
import org.firstinspires.ftc.teamcode.util.Subsystem

object TransferHardware: Subsystem() {
    val TransferMotor = NextMotor("tM")
    val TransferGateServoSmall = NextServo("SS")
    val TransferGateServoBig = NextServo("SB")

    fun setPower(power: Double) =
        methodWarper { TransferMotor.throttle = power }

    fun setServoSmallGatePos(pose: Double) = methodWarper { TransferGateServoSmall.position = pose }
    fun setServoBigGatePos(pose: Double) = methodWarper { TransferGateServoBig.position = pose }
    fun setTransferState(state: TransferState) =
        methodWarper { TransferVars.transferState = state }

    fun setTransferGateModeBig(state: TransferGateState) =
        methodWarper { TransferVars.transferGateStateBig = state }

    fun setTransferGateModeSmall(state: TransferGateState) =
        methodWarper { TransferVars.transferGateStateSmall = state }

    override fun periodic() {
        setPower(TransferVars.transferPower)
        setServoSmallGatePos(TransferVars.transferGateModeSmall)
        setServoBigGatePos(TransferVars.transferGateModeBig)
    }
    override fun telemetry() {
        TelemetryLogger.log("Transfer Power: ${TransferVars.transferPower}")
        TelemetryLogger.log("Transfer Gate Small State: ${TransferVars.transferGateStateSmall}")
        TelemetryLogger.log("Transfer Gate Small Position: ${TransferVars.transferGateModeSmall}")
        TelemetryLogger.log("Transfer Gate Big State: ${TransferVars.transferGateStateBig}")
        TelemetryLogger.log("Transfer Gate Big Position: ${TransferVars.transferGateModeBig}")
    }
}