
package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Disabled
@TeleOp
public class decQualifier extends OpMode {

    private DcMotorEx flywheelMotorOne, flywheelMotorTwo, intakeMotor;
    private Follower follower;
    private Servo indicator;

    private final ElapsedTime timer = new ElapsedTime();

    private static final double RED = 0.38;
    private static final double BLUE = 0.50;

    private static final int FLIPPER_HOME = 0;

    private static final int POLL_ONE = 70;
    private static final int POLL_TWO = 67;
    private static final int POLL_THREE = 60;
    private static final int POLL_FOUR = 52;

    private static final double ONEPOLL = 2200;
    private static final double TWOPOLL = 2200;
    private static final double THREEPOLL = 2655;
    private static final double FOURPOLL = 3000;

    private int signSwitch = 1;
    private int currentPosition = FLIPPER_HOME;
    private int amountAway;

    private double currentRpm = ONEPOLL;

    private boolean negativeMode = false;

    private enum PollShooting {
        MOVE_HOME,
        CHECK_HOME,
        IDLE,
        POLL_POS,
        CHECK_POS,
        AT_POS,
        POLL_LAUNCH
    }

    private PollShooting state = PollShooting.IDLE;

    @Override
    public void init() {

        follower = Constants.create(hardwareMap);

        flywheelMotorOne = hardwareMap.get(DcMotorEx.class, "flywheelMotorOne");
        flywheelMotorTwo = hardwareMap.get(DcMotorEx.class, "flywheelMotorTwo");
        intakeMotor = hardwareMap.get(DcMotorEx.class, "intakeMotor");

        indicator = hardwareMap.get(Servo.class, "indicator");

        flywheelMotorOne.setDirection(DcMotorSimple.Direction.REVERSE);

        flywheelMotorOne.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        flywheelMotorTwo.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        flywheelMotorOne.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        flywheelMotorTwo.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        flywheelMotorOne.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        flywheelMotorTwo.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    private boolean manualControl() {

        double manualPower = -gamepad2.right_stick_y;

        if (Math.abs(manualPower*manualPower) > 0.08) {

            state = PollShooting.IDLE;

            flywheelMotorOne.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            flywheelMotorTwo.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

            flywheelMotorOne.setPower(manualPower*manualPower*0.1);
            flywheelMotorTwo.setPower(manualPower*manualPower*0.1);

            return true;
        }

        if (state == PollShooting.IDLE) {
            flywheelMotorOne.setPower(0);
            flywheelMotorTwo.setPower(0);
        }

        return false;
    }

    private void pollShooting() {

        switch (state) {

            case MOVE_HOME:

                amountAway = flywheelMotorOne.getCurrentPosition() - (flywheelMotorOne.getCurrentPosition() % 179);
                flywheelMotorTwo.setTargetPosition(amountAway*signSwitch);
                flywheelMotorOne.setTargetPosition(amountAway*signSwitch);
                flywheelMotorOne.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                flywheelMotorTwo.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                flywheelMotorTwo.setPower(0.3);
                flywheelMotorOne.setPower(0.3);

                state = PollShooting.CHECK_HOME;
                break;

            case CHECK_HOME:

                if (Math.abs(flywheelMotorOne.getCurrentPosition() - amountAway)<= 5||Math.abs(flywheelMotorTwo.getCurrentPosition() - amountAway)<= 5) {

                    flywheelMotorOne.setPower(0);
                    flywheelMotorTwo.setPower(0);

                    flywheelMotorTwo.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
                    flywheelMotorOne.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
                    flywheelMotorOne.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
                    flywheelMotorTwo.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

                    state = PollShooting.IDLE;
                }
                break;

            case IDLE:
                break;

            case POLL_POS:

                flywheelMotorTwo.setTargetPosition(currentPosition*signSwitch);
                flywheelMotorOne.setTargetPosition(currentPosition * signSwitch);
                flywheelMotorOne.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                flywheelMotorTwo.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                flywheelMotorTwo.setPower(0.7);
                flywheelMotorOne.setPower(0.7);

                state = PollShooting.CHECK_POS;
                break;

            case CHECK_POS:

                if (Math.abs(flywheelMotorOne.getCurrentPosition() - currentPosition*signSwitch)<= 5||Math.abs(flywheelMotorOne.getCurrentPosition() - currentPosition*signSwitch)<= 5) {

                    flywheelMotorOne.setPower(0);
                    flywheelMotorTwo.setPower(0);

                    flywheelMotorOne.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
                    flywheelMotorTwo.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

                    state = PollShooting.AT_POS;
                }
                break;

            case AT_POS:

                flywheelMotorOne.setPower(0);
                break;

            case POLL_LAUNCH:

                flywheelMotorOne.setVelocity(currentRpm * signSwitch);
                flywheelMotorTwo.setVelocity(currentRpm * signSwitch);

                if (timer.seconds() > 2) {

                    flywheelMotorOne.setVelocity(200 * signSwitch);
                    flywheelMotorTwo.setVelocity(200 * signSwitch);

                    flywheelMotorOne.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
                    flywheelMotorTwo.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

                    state = PollShooting.MOVE_HOME;
                }
                break;
        }
    }

    @Override
    public void loop() {

        follower.manual(
                ManualDrive.fieldCentric(
                        -gamepad1.left_stick_y,
                        -gamepad1.left_stick_x,
                        -gamepad1.right_stick_x,
                        follower.pose().heading()
                )
        );

        follower.update();

        if (gamepad1.options) {
            follower.localizer.setHeading(0.0);
        }

        if (Math.abs(gamepad2.right_trigger) > 0.1) {
            intakeMotor.setPower(gamepad2.right_trigger * gamepad2.right_trigger);
        } else {
            intakeMotor.setPower(-gamepad2.left_trigger * gamepad2.left_trigger);
        }

        if (gamepad2.options) {

            flywheelMotorOne.setPower(0);
            flywheelMotorTwo.setPower(0);

            flywheelMotorOne.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            flywheelMotorTwo.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

            flywheelMotorOne.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            flywheelMotorTwo.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

            state = PollShooting.IDLE;
        }

        if (gamepad1.crossWasPressed()) {
            negativeMode = true;
        }

        if (gamepad1.triangleWasPressed()) {
            negativeMode = false;
        }

        signSwitch = negativeMode ? -1 : 1;
        indicator.setPosition(negativeMode ? RED : BLUE);

        if (gamepad2.triangleWasPressed()) {
            currentPosition = POLL_ONE;
            currentRpm = ONEPOLL;
            state = PollShooting.POLL_POS;
        }

        if (gamepad2.circleWasPressed()) {
            currentPosition = POLL_TWO;
            currentRpm = TWOPOLL;
            state = PollShooting.POLL_POS;
        }

        if (gamepad2.crossWasPressed()) {
            currentPosition = POLL_THREE;
            currentRpm = THREEPOLL;
            state = PollShooting.POLL_POS;
        }

        if (gamepad2.squareWasPressed()) {
            currentPosition = POLL_FOUR;
            currentRpm = FOURPOLL;
            state = PollShooting.POLL_POS;
        }

        if (gamepad2.leftBumperWasPressed()) {
            state = PollShooting.MOVE_HOME;
        }

        if (gamepad2.rightBumperWasPressed() && state == PollShooting.AT_POS) {
            timer.reset();
            state = PollShooting.POLL_LAUNCH;
        }

        manualControl();

        if (Math.abs(gamepad2.right_stick_y) <= 0.08) {
            pollShooting();
        }

        telemetry.addData("Motor One Position", flywheelMotorOne.getCurrentPosition());
        telemetry.addData("Motor Two Position", flywheelMotorTwo.getCurrentPosition());
        telemetry.addData("Current RPM", currentRpm);
        telemetry.addData("Actual Velocity", flywheelMotorOne.getVelocity());
        telemetry.addData("Timer", timer.seconds());
        telemetry.addData("State", state);
        telemetry.addData("Negative Mode", negativeMode);
        telemetry.addData("Manual Power", -gamepad2.right_stick_y);

        telemetry.update();
    }
}
