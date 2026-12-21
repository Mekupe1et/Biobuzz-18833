package org.firstinspires.ftc.teamcode.pedro;

import com.qualcomm.robotcore.hardware.DcMotorSimple;
import dev.nextftc.hardware.lynx.NextLynxModule;

public final class MyMecanumConfig {
    public final NextLynxModule frontLeftHub;
    public final int frontLeftPort;
    public final NextLynxModule frontRightHub;
    public final int frontRightPort;
    public final NextLynxModule backLeftHub;
    public final int backLeftPort;
    public final NextLynxModule backRightHub;
    public final int backRightPort;

    public DcMotorSimple.Direction frontLeftDirection = DcMotorSimple.Direction.FORWARD;
    public DcMotorSimple.Direction frontRightDirection = DcMotorSimple.Direction.FORWARD;
    public DcMotorSimple.Direction backLeftDirection = DcMotorSimple.Direction.FORWARD;
    public DcMotorSimple.Direction backRightDirection = DcMotorSimple.Direction.FORWARD;
    public boolean manualBrakeMode = true;
    public double powerThreshold = 0.01;

    public MyMecanumConfig(
            NextLynxModule frontLeftHub, int frontLeftPort,
            NextLynxModule frontRightHub, int frontRightPort,
            NextLynxModule backLeftHub, int backLeftPort,
            NextLynxModule backRightHub, int backRightPort
    ) {
        this.frontLeftHub = frontLeftHub;
        this.frontLeftPort = frontLeftPort;
        this.frontRightHub = frontRightHub;
        this.frontRightPort = frontRightPort;
        this.backLeftHub = backLeftHub;
        this.backLeftPort = backLeftPort;
        this.backRightHub = backRightHub;
        this.backRightPort = backRightPort;
    }
}
