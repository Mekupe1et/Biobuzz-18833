package org.firstinspires.ftc.teamcode.subsystems.global

import com.pedropathing.ivy.commands.Commands.waitMs
import com.pedropathing.ivy.commands.Commands.waitUntil
import com.pedropathing.ivy.groups.Groups.sequential
import org.firstinspires.ftc.teamcode.subsystems.intake.IntakeCommands
import org.firstinspires.ftc.teamcode.subsystems.transfer.TransferHardware
import org.firstinspires.ftc.teamcode.subsystems.transfer.TransferVars

object RobotCommands {
    val intake = sequential(
        IntakeCommands.runIntake,
        waitUntil{ TransferHardware.getIsFull()},
        IntakeCommands.outtake,
        waitMs(500.0),
        IntakeCommands.stopIntake
        )
}