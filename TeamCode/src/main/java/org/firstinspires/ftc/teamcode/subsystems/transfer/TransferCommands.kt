package org.firstinspires.ftc.teamcode.subsystems.transfer

import com.pedropathing.ivy.commands.Commands.instant
import com.pedropathing.ivy.groups.Groups.sequential
import org.firstinspires.ftc.teamcode.subsystems.transfer.TransferHardware.setTransferGateModeBig
import org.firstinspires.ftc.teamcode.subsystems.transfer.TransferHardware.setTransferGateModeSmall
import org.firstinspires.ftc.teamcode.subsystems.transfer.TransferHardware.setTransferState

object TransferCommands {
    val runTransfer = instant { setTransferState(TransferState.ON) }
    val stopTransfer = instant { setTransferState(TransferState.OFF) }

    val openGateBig = instant { setTransferGateModeBig(TransferGateState.OPEN) }
    val closeGateBig = instant { setTransferGateModeBig(TransferGateState.CLOSE) }

    val openGateSmall = instant { setTransferGateModeSmall(TransferGateState.OPEN) }
    val closeGateSmall = instant { setTransferGateModeSmall(TransferGateState.CLOSE) }

    val closeGates = sequential(
        closeGateSmall,
        closeGateBig
    )

    val openGates = sequential(
        openGateSmall,
        openGateBig
    )

}