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
@TeleOp
public class decQualifier extends OpMode {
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
//        flywheelMotorThree = hardwareMap.get(DcMotorEx.class, "flywheelMotorThree");
        flywheelMotorOne.setDirection(DcMotorSimple.Direction.REVERSE);
        flywheelMotorOne.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        flywheelMotorTwo.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        flywheelMotorOne.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        flywheelMotorTwo.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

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

                if (Math.abs(flywheelMotorOne.getCurrentPosition() - amountAway * sign_switch) == 0) {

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
    @Override
    public void loop() {
        //Drive code:
        //Using pedro pathing drive follower requires otopodes to use
        follower.manual(
                ManualDrive.fieldCentric(
                        -gamepad1.left_stick_y,
                        -gamepad1.left_stick_x,
                        -gamepad1.right_stick_x,
                        follower.pose().heading()
                )
        );
        follower.update();
        //If statement to reset heading for feild centric drive
        if (gamepad1.options) {
            follower.localizer.setHeading(0.0);
        }
        //Intake code:
        //so that it prevents both being pressed loop
        if (Math.abs(gamepad2.right_trigger) > 0.1) {
            //Gives fine control
            intakeMotor.setPower(gamepad2.right_trigger * gamepad2.right_trigger);
        } else {
            intakeMotor.setPower(-gamepad2.left_trigger * gamepad2.left_trigger);
        }
        //Flipper position code:
        //Gives reset button for gamepad2
        if (gamepad2.options) {
            flywheelMotorOne.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            flywheelMotorTwo.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        }
        //buttons for negative positions and pollen shooting
        if (gamepad1.crossWasPressed()) {
            NEGATIVE_MODE = true;
        }
        if (gamepad1.triangleWasPressed()) {
            NEGATIVE_MODE = false;
        }
        if (NEGATIVE_MODE) {
            sign_switch = -1;
            indicator.setPosition(RED);
        }
        if (!NEGATIVE_MODE) {
            sign_switch = 1;
            indicator.setPosition(BLUE);
        }
        if (gamepad2.triangleWasPressed()) {
            currentPosition = POLL_ONE;
            currentRpm = ONEPOLL;
            state = Poll_shooting.POLL_POS;

        }

        if (gamepad2.circleWasPressed()) {
            currentPosition = POLL_TWO;
            currentRpm = TWOPOLL;
            state = Poll_shooting.POLL_POS;
        }

        if (gamepad2.crossWasPressed()) {
            currentPosition = POLL_THREE;
            currentRpm = THREEPOLL;
            state = Poll_shooting.POLL_POS;
        }

        if (gamepad2.squareWasPressed()) {
            currentPosition = POLL_FOUR;
            currentRpm = FOURPOLL;
            state = Poll_shooting.POLL_POS;
        }if(gamepad2.leftBumperWasPressed()){
            state = Poll_shooting.MOVE_HOME;
        }if (gamepad2.rightBumperWasPressed() && state == Poll_shooting.AT_POS){
            timer.reset();
            state = Poll_shooting.POLL_LAUNCH;
        }
        //manual control for flipper with gamepad2
        flywheelMotorOne.setPower(gamepad2.right_stick_y*gamepad2.right_stick_y);
        flywheelMotorTwo.setPower(gamepad2.right_stick_y*gamepad2.right_stick_y);
        pollShooting();
        telemetry.addData("modulo 180", flywheelMotorOne.getCurrentPosition()%180);
        telemetry.addData("amount Away", amountAway);
        telemetry.addData("Motor Position:",flywheelMotorOne.getCurrentPosition());
        telemetry.addData("Motor Position 2: ",flywheelMotorTwo.getCurrentPosition());
        telemetry.addData("current rpm",+ currentRpm);
        telemetry.addData("real rpm", flywheelMotorOne.getVelocity());
        telemetry.addData("TIMER",timer);
        telemetry.addData("state",state);
        telemetry.addData("dpadUp",gamepad1.dpad_up);
        telemetry.addData("dpadDown",gamepad1.dpad_down);
        telemetry.update();

    }

}