package org.firstinspires.ftc.teamcode.opmodes

import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.teamcode.subsystems.global.RobotCommands
import org.firstinspires.ftc.teamcode.util.MyOpModeManager.gp1
import org.firstinspires.ftc.teamcode.util.MyOpmode
@TeleOp
class teleop: MyOpmode() {
    init {
        gp1.leftBumper.onTrue(RobotCommands.intake)
        gp1.rightBumper.onTrue(RobotCommands.shoot)
    }
}