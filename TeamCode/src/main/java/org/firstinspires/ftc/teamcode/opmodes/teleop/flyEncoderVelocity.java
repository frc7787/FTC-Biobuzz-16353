package org.firstinspires.ftc.teamcode.opmodes.teleop;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.hardware.Servo;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.qualcomm.hardware.rev.RevTouchSensor;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.pedro.Constants;
@TeleOp (name="FlyEncoderVelocity")
public class flyEncoderVelocity extends OpMode {
    private DcMotorEx flywheelMotorOne, flywheelMotorTwo, flywheelMotorThree,
            intakeMotor;

    private Follower follower;
    //RGB light
    private Servo indicator;
    //beam break sensor for homing
    private DigitalChannel beamBreak;
    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        //Initailize for flywheelMotors
        flywheelMotorOne = hardwareMap.get(DcMotorEx.class, "flywheelMotorOne");
        flywheelMotorTwo = hardwareMap.get(DcMotorEx.class, "flywheelMotorTwo");
        flywheelMotorOne.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        flywheelMotorTwo.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
//        flywheelMotorThree = hardwareMap.get(DcMotorEx.class, "flywheelMotorThree");
        flywheelMotorOne.setDirection(DcMotorSimple.Direction.REVERSE);
        flywheelMotorOne.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        flywheelMotorTwo.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        //flywheelMotorOne.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        //flywheelMotorTwo.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        flywheelMotorOne.setTargetPosition(FLIP_HOME);
        flywheelMotorTwo.setTargetPosition(FLIP_HOME);
        flywheelMotorOne.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        flywheelMotorTwo.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        flywheelMotorOne.setPower(0);
        flywheelMotorTwo.setPower(0);

        //intake motor initialization
        intakeMotor = hardwareMap.get(DcMotorEx.class, "intakeMotor");

        //indicator light initialization
        indicator = hardwareMap.get(Servo.class, "indicator");

        //beam break sensor initalization
//        beamBreak = hardwareMap.get(DigitalChannel.class,"beamBreak");
        //setting the mode to input so it reads instead of outputing
//        beamBreak.setMode(DigitalChannel.Mode.INPUT);

    }
    //timer used for how long the shooter spins to shoot
    ElapsedTime timer = new ElapsedTime();
    //Home position for flipper
    private int FLIPPER_HOME = 0;

    //POSITION FOR FLIPPER FOR SHOOTING POLLEN
    private int POLL_ONE = 70;
    private int POLL_TWO = 67;
    private int POLL_THREE = 60;
    private int POLL_FOUR = 0;

    //POSITION FOR SHOOTING  NECTER
    private int NEC_ONE;
    private int NEC_TWO;
    private int NEC_THREE;
    private int NEC_FOUR;

    //RPM FOR POLLEN
    private double ONEPOLL = 2200;
    private double TWOPOLL = 2200;
    private double THREEPOLL = 2100;
    private double FOURPOLL = 2660;
    //POSITION FOR FLIPPER FOR SHOOTING POLLEN
    //RPM FOR NECTER
    private double ONENEC = 2400;
    private double TWONEC = 2560;
    private double THREENEC = 2660;
    private double FOURNEC = 2660;

    //miscelanous int values
    //works to set shooting positions from one heading to shoot for another
    private int sign_switch = 1;
    //Used for indicator light to show wether we are shooting in negative heading or positive one
    private static final double RED = 0.38;
    private static final double BLUE = 0.50;


    //booleans
    // Reached pos used to see  if flipper is at position
    private boolean REACHED_POS = false;
    //negative mode boolean works with sign switch
    private boolean NEGATIVE_MODE = false;
    // double and int for tracking the modulo equation and double for the current rpm
    private double currentRpm = ONEPOLL;
    private int currentPosition = FLIPPER_HOME;
    private int amountAway;
    //switch state for shooting and controlling position of flipper
    enum Poll_shooting {
        MOVE_HOME,
        CHECK_HOME,
        IDLE,
        POLL_POS,
        CHECK_POS,
        AT_POS,
        POLL_LAUNCH
    }

    public enum flipState {
        FLIP_START,
        FLIP_MOVING,
        FLIP_WAITING,
        FLIP_HOMING,
        FLIP_DONE
    }

    private flipState currentFlipState = flipState.FLIP_DONE;
    private static final int FLIP_HOME =0;
    private static final int FLIP_TARGET = -600;
    private static final int FLIP_TOLERANCE = 20;
    private static final double FLIP_POWER = 1.0;
    private static final double HOME_POWER = 0.15;
    private boolean returnFlipperHome = false;



    ;

    //sets shooting state to idle at beginning of program
    private Poll_shooting state = Poll_shooting.IDLE;
    private void pollShooting() {

        switch (state) {
            case MOVE_HOME:

                amountAway = flywheelMotorOne.getCurrentPosition() -(flywheelMotorOne.getCurrentPosition()%180);
                flywheelMotorOne.setTargetPosition(amountAway);
                flywheelMotorOne.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                flywheelMotorOne.setPower(0.3);

                state = Poll_shooting.CHECK_HOME;
                break;

            case CHECK_HOME:

                if (Math.abs(flywheelMotorOne.getCurrentPosition() - amountAway * sign_switch) < 20) {

                    flywheelMotorOne.setPower(0);
                    flywheelMotorTwo.setPower(0);
                    flywheelMotorOne.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);


                    state = Poll_shooting.IDLE;
                }
                break;

            case IDLE:
                flywheelMotorOne.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
                flywheelMotorTwo.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

                break;

            case POLL_POS:
                flywheelMotorOne.setTargetPosition(currentPosition*sign_switch);
                flywheelMotorOne.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                flywheelMotorOne.setPower(0.7);

                state = Poll_shooting.CHECK_POS;


                break;

            case CHECK_POS:
                if (Math.abs(flywheelMotorOne.getCurrentPosition() - currentPosition*sign_switch)== 0) {
                    flywheelMotorTwo.setPower(0);
                    flywheelMotorOne.setPower(0);
                    flywheelMotorOne.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
                    flywheelMotorTwo.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
                    state = Poll_shooting.AT_POS;
                }


                break;

            case AT_POS:
                flywheelMotorOne.setPower(0);
                break;

            case POLL_LAUNCH:
                flywheelMotorOne.setVelocity(currentRpm*sign_switch);
                flywheelMotorTwo.setVelocity(currentRpm*sign_switch);

                if (timer.seconds() > 1.6) {
                    flywheelMotorOne.setVelocity(200*sign_switch);
                    //flywheelMotorTwo.setPower(50); set POWER to 50?????????
                    flywheelMotorTwo.setVelocity(200*sign_switch);

                    //flywheelMotorOne.setPower(0.3);
                    //flywheelMotorTwo.setPower(0.3);

                    flywheelMotorOne.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
                    flywheelMotorTwo.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

                    state = Poll_shooting.MOVE_HOME;
                }
                break;




        }
    }

    private boolean flipperAtPosition(int target) {
        /*
        boolean motorOneReady =
                Math.abs(flywheelMotorOne.getCurrentPosition() - target)
                        <= FLIP_TOLERANCE;
        boolean motorTwoReady =
                Math.abs(flywheelMotorTwo.getCurrentPosition() - target)
                        <= FLIP_TOLERANCE;
         */
        boolean motorOneReady = Math.abs(flywheelMotorOne.getCurrentPosition()) - Math.abs(target) > FLIP_TOLERANCE;
        boolean motorTwoReady = Math.abs(flywheelMotorOne.getCurrentPosition()) - Math.abs(target) > FLIP_TOLERANCE;

        return motorOneReady || motorTwoReady;
    }

    private void startFlipper() {
        if (currentFlipState == flipState.FLIP_DONE) {
            returnFlipperHome=false;
            currentFlipState = flipState.FLIP_START;
        }
    }

    private void homeFlipper() {
        if (currentFlipState != flipState.FLIP_DONE) {
            returnFlipperHome=true;
        }
    }

    private boolean isFlipperExtended() {
        return currentFlipState == flipState.FLIP_WAITING;
    }

    private boolean isFlipperDone() {
        return currentFlipState == flipState.FLIP_DONE;
    }

    @Override
    public void loop() {

        switch (currentFlipState) {
            case FLIP_START:
                // wait for input
                //flywheelMotorOne.setTargetPosition(FLIP_TARGET);
                //flywheelMotorTwo.setTargetPosition(FLIP_TARGET);
                //flywheelMotorOne.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                //flywheelMotorTwo.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                //flywheelMotorOne.setPower(FLIP_POWER);
                //flywheelMotorTwo.setPower(FLIP_POWER);
                flywheelMotorOne.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
                flywheelMotorTwo.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
                flywheelMotorOne.setVelocity(-1*currentRpm);
                flywheelMotorTwo.setVelocity(-1*currentRpm);
                currentFlipState=flipState.FLIP_MOVING;
                break;
            case FLIP_MOVING:
                // on it's way
                if (flipperAtPosition(FLIP_TARGET)) {
                    currentFlipState = flipState.FLIP_WAITING;
                    flywheelMotorOne.setVelocity(0);
                    flywheelMotorTwo.setVelocity(0);
                }
                break;
            case FLIP_WAITING:
                if (returnFlipperHome) {
                    flywheelMotorOne.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                    flywheelMotorTwo.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                    amountAway = flywheelMotorOne.getCurrentPosition() - (flywheelMotorOne.getCurrentPosition() % 179);
                    flywheelMotorOne.setTargetPosition(amountAway);
                    flywheelMotorTwo.setTargetPosition(amountAway);
                    flywheelMotorOne.setPower(HOME_POWER);
                    flywheelMotorTwo.setPower(HOME_POWER);
                    currentFlipState = flipState.FLIP_HOMING;


                }
                break;
            case FLIP_HOMING:
                if (flipperAtPosition(amountAway)) {
                    flywheelMotorOne.setPower(0);
                    flywheelMotorTwo.setPower(0);
                    returnFlipperHome = false;
                    flywheelMotorOne.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
                    flywheelMotorTwo.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
                    currentFlipState=flipState.FLIP_DONE;
                }
            case FLIP_DONE:
                // no action required
                break;
        } // end of flipState

        if (gamepad1.xWasPressed()) {
            startFlipper();
        } else if (gamepad1.yWasPressed()) {
            homeFlipper();
        } else if (gamepad1.aWasPressed()) {
            //flywheelMotorOne.setPower(0.3);
            //flywheelMotorTwo.setPower(0.3);
        } else if (gamepad1.bWasPressed()) {
            flywheelMotorOne.setPower(0.0);
            flywheelMotorTwo.setPower(0.0);
            currentFlipState = flipState.FLIP_WAITING;
        } else if (gamepad1.dpadUpWasPressed()) {
            currentRpm += 50;
        } else if (gamepad2.dpadDownWasPressed()) {
            currentRpm -= 50;
        }




        //manual control for flipper with gamepad2
        //flywheelMotorOne.setPower(gamepad2.right_stick_y*gamepad2.right_stick_y);
        //flywheelMotorTwo.setPower(gamepad2.right_stick_y*gamepad2.right_stick_y);
        //pollShooting();
        telemetry.addData("modulo 180", flywheelMotorOne.getCurrentPosition()%179);
        telemetry.addData("amount Away", amountAway);
        telemetry.addData("Motor Position:",flywheelMotorOne.getCurrentPosition());
        telemetry.addData("Motor Position 2: ",flywheelMotorTwo.getCurrentPosition());
        telemetry.addData("current rpm",+ currentRpm);
        telemetry.addData("real rpm", flywheelMotorOne.getVelocity());
        telemetry.addData("TIMER",timer);
        telemetry.addData("current flip state",currentFlipState);
        telemetry.addData("dpadUp",gamepad1.dpad_up);
        telemetry.addData("dpadDown",gamepad1.dpad_down);
        telemetry.update();

    }

}