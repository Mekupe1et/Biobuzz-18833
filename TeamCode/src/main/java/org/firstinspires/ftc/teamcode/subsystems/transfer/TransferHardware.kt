package org.firstinspires.ftc.teamcode.subsystems.transfer

import dev.nextftc.hardware.RobotController
import dev.nextftc.hardware.actuators.NextMotor
import dev.nextftc.hardware.actuators.NextServo
import dev.nextftc.hardware.sensors.NextDigitalSensor
import org.firstinspires.ftc.teamcode.util.Subsystem
import org.firstinspires.ftc.teamcode.util.TelemetryLogger

object TransferHardware: Subsystem() {
    val transferMotor = NextMotor(RobotController.expansionHub, 0)
    val transferGateServoSmall = NextServo(RobotController.controlHub, 1)
    val transferGateServoBig = NextServo(RobotController.controlHub, 2)
    val transferDistanceSensor = NextDigitalSensor(RobotController.controlHub, 3)
    private var wasTriggered = false

    fun setPower(power: Double) =
        methodWarper { transferMotor.throttle = power }

    fun setServoSmallGatePos(pose: Double) = methodWarper { transferGateServoSmall.position = pose }
    fun setServoBigGatePos(pose: Double) = methodWarper { transferGateServoBig.position = pose }
    fun setTransferState(state: TransferState) =
        methodWarper { TransferVars.transferState = state }

    fun setTransferGateModeBig(state: TransferGateState) =
        methodWarper { TransferVars.transferGateStateBig = state }

    fun setTransferGateModeSmall(state: TransferGateState) =
        methodWarper { TransferVars.transferGateStateSmall = state }
    fun getIsTriggered(): Boolean = methodWarper { transferDistanceSensor.isTriggered }
    fun getIsIn(): Boolean = methodWarper {
        val isTriggered = getIsTriggered()
        val risingEdge = isTriggered && !wasTriggered
        wasTriggered = isTriggered
        risingEdge
    }
    fun manageBalls(){
        if (getIsIn()) {
            TransferVars.balls++
        }
    }
    fun resetBalls() = methodWarper { TransferVars.balls = 0 }
    fun getIsFull(): Boolean = methodWarper { TransferVars.balls >= TransferVars.maxBalls }
    override fun periodic() {
        setPower(TransferVars.transferPower)
        setServoSmallGatePos(TransferVars.transferGateModeSmall)
        setServoBigGatePos(TransferVars.transferGateModeBig)
        manageBalls()
    }
    override fun telemetry() {
        TelemetryLogger.log("Transfer Power: ${TransferVars.transferPower}")
        TelemetryLogger.log("Transfer Gate Small State: ${TransferVars.transferGateStateSmall}")
        TelemetryLogger.log("Transfer Gate Small Position: ${TransferVars.transferGateModeSmall}")
        TelemetryLogger.log("Transfer Gate Big State: ${TransferVars.transferGateStateBig}")
        TelemetryLogger.log("Transfer Gate Big Position: ${TransferVars.transferGateModeBig}")
    }
}