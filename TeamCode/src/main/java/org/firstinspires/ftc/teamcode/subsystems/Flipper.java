package org.firstinspires.ftc.teamcode.subsystems;

import static com.pedropathing.ivy.commands.Commands.infinite;
import static com.pedropathing.ivy.commands.Commands.instant;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Flipper {
    private DcMotorEx flipper;
    private HardwareMap hardwareMap;
    private boolean on = false;
    private double power = 0.75;

    private double targetPosition;

    private boolean runWithPosition = false;
    public Flipper(OpMode opMode) {
        flipper = opMode.hardwareMap.get(DcMotorEx.class, "flipperMotor");

        flipper.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        flipper.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        flipper.setDirection(DcMotorSimple.Direction.REVERSE);
    }

    public Command on() {return instant(() -> {on = true;});}
    public Command off() {return instant(() -> {on = false;});}
    public Command toggle() {return instant(() -> {on = !on;});}

    public Command periodic() {
        return infinite(() -> {
            if (on) {
                flipper.setPower(power);
            } else {
                flipper.setPower(0.0);
            }
        });
    }

    enum Mode {
        POWER,
        OFF,
        POSITION
    }
}
