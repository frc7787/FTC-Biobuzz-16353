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

import org.firstinspires.ftc.robotcore.external.Telemetry;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

public class Flywheel {

    private static final double TICKS_PER_REV = 178;
    private DcMotorEx motorTwo;
    private DcMotorEx motorOne;
    private final Telemetry telemetry;

    /*
    private final Controller pidf = Controller.sum(
            Controller.proportionalFeedforward(0.0075),
            Controller.proportional(0.1),
            Controller.staticFeedforward(0.0065));

     */

    private final Controller pidf = Controller.sum(
            Controller.proportionalFeedforward(0.00027),
            Controller.proportional(0.0033),
            Controller.staticFeedforward(0.1873));
    private Mode mode = Mode.OFF;
    private double targetVelocity = 1400.0;
    private double targetPosition = 0.0;
    private final double home = 0.0;


    double reversed = 1.0;
    public Flywheel(OpMode opMode) {
        motorOne = opMode.hardwareMap.get(DcMotorEx.class, "flywheelMotorOne");
        motorTwo = opMode.hardwareMap.get(DcMotorEx.class, "flywheelMotorTwo");
        motorTwo.setDirection(DcMotorSimple.Direction.REVERSE);
        motorOne.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motorTwo.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        motorOne.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motorTwo.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);


        telemetry = opMode.telemetry;
    }

    public Command setTargetPosition(double target) {
        return instant(()-> this.targetPosition = target);
    }
    public Command runToPosition(double Position) {
        return sequential(setTargetPosition(Position), usePosition);
    }
    public Command runToPosition() {
        return sequential(setTargetPosition(targetPosition), usePosition);
    }
    public Command usePosition = instant(() -> {mode = Mode.POSITION;});

    public Command runWithVelocity(double Velocity) {//lets me use my own PIDF, as supposed to run with encoder
        return sequential(setTargetVelocity(Velocity), useInterpolation);
    }
    public Command useInterpolation = instant(() -> mode = Mode.VELOCITY);

    public Command home() {
        return runToPosition(0.0);
    }

    public Command up() {
        return runToPosition(50.0);
    }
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
        targetVelocity += change;
        setTargetVelocity(targetVelocity);
    }

    public Command setTargetVelocity(double newVelocity) {
        return instant(() -> this.targetVelocity = newVelocity);
    }

    public double getVelocity() {
        return motorOne.getVelocity(AngleUnit.DEGREES)/6.0;
    }

    public void setPower(double power) {
        motorOne.setPower(power);
        motorTwo.setPower(power);
    }


    public Command shootThree(Double velocity) {
        return sequential(
                runWithVelocity(velocity),
                waitMs(200),
                off
        );
    }

    public Command shootThree() {
        return sequential(
                useInterpolation,
                waitMs(200),
                off
        );
    }

    double error = 0.0;

    public Command periodic() {
        return infinite(() -> {
            switch (mode) {
                case VELOCITY:
                    setPower(pidf.calculate(getVelocity(), targetVelocity*reversed));
                    return;
                case OFF:
                    setPower(0);
                    return;
                case POSITION:
                    setPower(pidf.calculate(motorOne.getCurrentPosition()%TICKS_PER_REV, targetPosition));
                    if (abs(motorOne.getCurrentPosition() - targetPosition) < 40) {
                        mode = Mode.OFF;
                    }
                    break;
            }

        });
    }


    enum Mode {
        OFF,
        VELOCITY,
        POSITION
    }
}















