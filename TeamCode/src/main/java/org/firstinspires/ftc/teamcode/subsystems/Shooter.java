package org.firstinspires.ftc.teamcode.subsystems;

import static com.pedropathing.ivy.commands.Commands.conditional;
import static com.pedropathing.ivy.commands.Commands.infinite;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;

import static java.lang.Math.abs;

import com.pedropathing.controllers.Controller;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

public class Shooter {

    private static final double TICKS_PER_REV = 178;
    private DcMotorEx motorTwo;
    private DcMotorEx motorOne;
    private final Telemetry telemetry;
    ElapsedTime timer = new ElapsedTime();

    double kP =0.0033, kS=0.162, kV=0.00027;
    private Mode mode = Mode.OFF;
    private double target = 1400.0;
    private double manualPower = 0.0;
    private final double home = 0.0;


    double reversed = 1.0;
    public Shooter(OpMode opMode) {
        motorOne = opMode.hardwareMap.get(DcMotorEx.class, "shooterLeft");
        motorTwo = opMode.hardwareMap.get(DcMotorEx.class, "shooterRight");
        motorOne.setDirection(DcMotorSimple.Direction.REVERSE);
        motorOne.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motorTwo.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        motorOne.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motorTwo.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);


        telemetry = opMode.telemetry;
    }

    public Command runWithVelocity(double Velocity) {//lets me use my own PIDF, as supposed to run with encoder
        return sequential(setTargetVelocity(Velocity), useInterpolation);
    }
    public Command useInterpolation = instant(() -> mode = Mode.VELOCITY);

    public Command off = instant(() -> mode = Mode.OFF);

    public Command reset() {
        return instant( () -> {
                motorOne.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
                motorTwo.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        });
    }
    public void reverse() {
        reversed = -reversed;
    }

    public Command toggle() {
        return conditional(() -> mode == Mode.OFF, useInterpolation, off);
    }

    public void adjustTarget(double change) {
        target += change;
        setTargetVelocity(target);
    }

    public Command setTargetVelocity(double newVelocity) {
        return instant(() -> this.target = newVelocity);
    }

    public double getVelocity() {
        return (motorOne.getVelocity() +motorTwo.getVelocity())/2;
//        return motorOne.getVelocity(AngleUnit.DEGREES)/6.0;
    }

    public void setPower(double power) {
        motorOne.setPower(power);
        motorTwo.setPower(power);
    }

    public Command setManual(double power) {
        return instant(()-> {manualPower = power;
        mode = Mode.MANUAL;});
    }

    public Command shootThree(Double velocity) {
        return sequential(
                runWithVelocity(velocity),
                waitMs(200),
                off
        );
    }

    double error = 0.0;

    public Command periodic() {
        return infinite(() -> {
            switch (mode) {
                case VELOCITY:
                    setPower((kP*(target-motorOne.getVelocity()) + kV*target + kS*Math.signum(target)));
                    telemetry.addData("time running (debug)", timer);
                    return;
                case OFF:
                    setPower(0);
                case MANUAL:
                    setPower(manualPower);
                    break;
            }

        });
    }


    enum Mode {
        OFF,
        VELOCITY,
        MANUAL
    }
}















