package org.firstinspires.ftc.teamcode.subsystems.global

import com.pedropathing.ivy.commands.Commands.instant
import com.pedropathing.ivy.commands.Commands.waitMs
import com.pedropathing.ivy.commands.Commands.waitUntil
import com.pedropathing.ivy.groups.Groups.sequential
import org.firstinspires.ftc.teamcode.subsystems.intake.IntakeCommands
import org.firstinspires.ftc.teamcode.subsystems.transfer.TransferCommands
import org.firstinspires.ftc.teamcode.subsystems.transfer.TransferHardware
import org.firstinspires.ftc.teamcode.subsystems.transfer.TransferVars

object RobotCommands {
    val intake = sequential(
        TransferCommands.closeGates,
        IntakeCommands.runIntake,
        TransferCommands.runTransfer,
        waitUntil{ TransferHardware.getIsFull()},
        IntakeCommands.outtake,
        TransferCommands.stopTransfer,
        waitMs(500.0),
        IntakeCommands.stopIntake
        ).requiring(RobotCommands)

    val shoot = sequential(
        TransferCommands.openGates,
            TransferCommands.runTransfer,
            instant{TransferHardware.getIsFull()}
        ).requiring(RobotCommands)
}