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
        flywheelMotorOne = hardwareMap.get(DcMotorEx.class, "flywheelMotor");
        flywheelMotorTwo = hardwareMap.get(DcMotorEx.class, "flywheelMotorTwo");
        flywheelMotorThree = hardwareMap.get(DcMotorEx.class, "flywheelMotorThree");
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
        beamBreak = hardwareMap.get(DigitalChannel.class,"beamBreak");
        //setting the mode to input so it reads instead of outputing
        beamBreak.setMode(DigitalChannel.Mode.INPUT);

    }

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
    private double THREEPOLL = 2460;
    private double FOURPOLL = 2660;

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
    // Reached pos used to see if flipper is at position
    private boolean REACHED_POS = false;
    //negative mode boolean works with sign switch
    private boolean NEGATIVE_MODE = false;


    //switch state for shooting and controlling position of flipper
    enum Poll_shooting {
        MANUAL,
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
            intakeMotor.setPower(gamepad2.right_trigger*gamepad2.right_trigger);
        } else {
            intakeMotor.setPower(-gamepad2.left_trigger*gamepad2.left_trigger);
        }
    //Flipper position code:
        //Gives reset button for gamepad2
        if (gamepad2.options) {
            flywheelMotorOne.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            flywheelMotorTwo.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        }






    }
}