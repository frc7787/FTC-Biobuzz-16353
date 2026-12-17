package org.firstinspires.ftc.teamcode.opmodes.teleop;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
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

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.drivetrain.DrivePowers;
import static com.pedropathing.api.Paths.line;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.pedro.Constants;



@TeleOp(name= "newRobot", group = "$")

public class newRobot extends OpMode {
    //direction's are based of off the assumption that the intake is the front of the robot
    //CH = control hub, and EH = expansion hub
    // shooter motor names are different in code than the are in config
    //continue from prevouis line: SHOOTERleftMotorCH2 is called shooterLeft and SHOTERrightEH2 is called shooterRight
     private DcMotorEx SHOOTERleftMotorCH2, SHOOTERrightMotorEH2,
    //FLIPPERCH3 is called flipperMotor
    //intakeMotorEH3 is called intakeMotor on config
    intakeMotorEH3, FLIPPERCH3;
    private Follower follower;
    // Creates positions using degrees for heading
    private final PoseFactory p = PoseFactory.radians();

    // Starting position for red
    private final Pose startPose = p.of(8.75, 134.25, 0);

    //destinations for red hives
    //33, 133
    //50,67
    private final Pose hivePosition1 = p.of(41.367, 121.663, 0.7628 * Math.PI);
    private final Pose hivePosition2 = p.of(35.352, 37.475, 3.8136);


    @Override
    public void init()  {
        //initalization for drive code
        follower = Constants.create(hardwareMap);

        //Shooter motor's initialization
        SHOOTERrightMotorEH2 = hardwareMap.get(DcMotorEx.class, "shooterRight");
        SHOOTERleftMotorCH2 = hardwareMap.get(DcMotorEx.class, "shooterLeft");
        SHOOTERleftMotorCH2.setDirection(DcMotorSimple.Direction.REVERSE);
        //Flipper motor initialization
        FLIPPERCH3 = hardwareMap.get(DcMotorEx.class, "flipperMotor");
        FLIPPERCH3.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        FLIPPERCH3.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        FLIPPERCH3.setDirection(DcMotorSimple.Direction.REVERSE);
        //Intake Motor intialization
        intakeMotorEH3 = hardwareMap.get(DcMotorEx.class, "intakeMotor");
    }

    private boolean CALIBRATIONAVAILABLE = true;
    private double motorPower = 2700 ;
    private boolean manualControl = false;

    private void goToPosition(Pose destination) {

        // Read current robot position
        Pose currentPose = follower.pose();


        // Create a path from current position
        // to the selected destination
        Path path = line(currentPose, destination).linear(currentPose, destination);

        // Start following path
        follower.follow(path);
    }

    @Override
    public void loop() {
         int currentPosition = FLIPPERCH3.getCurrentPosition()+383;
        // Reset heading
        if (gamepad1.optionsWasPressed()) {
            follower.localizer.setHeading(0.0);
        }

        telemetry.addData("heading checkpoint", follower.pose().heading());

// Calibrate starting position b
        if (gamepad1.shareWasPressed() && CALIBRATIONAVAILABLE) {
            follower.setPose(startPose);
            CALIBRATIONAVAILABLE = false;
        }

// Start autonomous paths
        if (!follower.following() && !CALIBRATIONAVAILABLE) {

            if (gamepad1.triangleWasPressed()) {
                goToPosition(hivePosition1);
            }

            else if (gamepad1.crossWasPressed()) {
                goToPosition(hivePosition2);


            }
        }

// Interrupt autonomous movement
        if (follower.following()) {

            // Check whether driver wants manual control
            if (Math.abs(gamepad1.left_stick_x) > 0.15 ||
                    Math.abs(gamepad1.left_stick_y) > 0.15 ||
                    Math.abs(gamepad1.right_stick_x) > 0.15 ||
                    gamepad1.circleWasPressed()) {

                follower.stop();
            }
        }

// Update Pedro
if (!follower.following()) {
    follower.manual(
            ManualDrive.fieldCentric(
                    -gamepad1.left_stick_y,
                   -gamepad1.left_stick_x,
                    -gamepad1.right_stick_x,
                    follower.pose().heading()
            )
            );
}

//// Update Pedro every loop
follower.update();
        if(gamepad2.rightBumperWasPressed()){
            SHOOTERleftMotorCH2.setVelocity(motorPower);
            SHOOTERrightMotorEH2.setVelocity(motorPower);
        }if(gamepad2.leftBumperWasPressed()){
            SHOOTERleftMotorCH2.setPower(0);
            SHOOTERrightMotorEH2.setPower(0);
        }if(gamepad2.dpadDownWasPressed()){
            FLIPPERCH3.setPower(0);
        }if(gamepad2.triangleWasPressed()){
            FLIPPERCH3.setTargetPosition(currentPosition);
            FLIPPERCH3.setMode(DcMotor.RunMode.RUN_TO_POSITION);
            FLIPPERCH3.setPower(0.75);

        }if (Math.abs(gamepad2.right_trigger) > 0.1) {
            intakeMotorEH3.setPower(gamepad2.right_trigger * gamepad2.right_trigger);
        } else {
            intakeMotorEH3.setPower(-gamepad2.left_trigger * gamepad2.left_trigger);
        }

        if(gamepad2.dpadUpWasPressed()){
            manualControl = !manualControl;

        }
        if(gamepad2.dpad_right && manualControl){
            FLIPPERCH3.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            FLIPPERCH3.setPower(0.15);
        } else if (gamepad2.dpad_left && manualControl) {
            FLIPPERCH3.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            FLIPPERCH3.setPower(-0.25);

        } else if (!gamepad2.dpad_left && !gamepad2.dpad_right && manualControl) {
            FLIPPERCH3.setPower(0);
        }
        if(gamepad2.optionsWasPressed()){
            FLIPPERCH3.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            FLIPPERCH3.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        }

        telemetry.addData("Pose", follower.pose());
        telemetry.addData("Heading", follower.pose().heading());
        telemetry.addData("Heading", follower.pose().heading());
        telemetry.addData("Following Path", follower.following());
        telemetry.addData("Calibrated", !CALIBRATIONAVAILABLE);
        telemetry.addData("flipper encoder", FLIPPERCH3.getCurrentPosition());
        telemetry.addData("manual control",manualControl);
        telemetry.addData("real velocity",SHOOTERleftMotorCH2.getVelocity());
        telemetry.addData("real velocity 2nd ",SHOOTERrightMotorEH2.getVelocity());
        telemetry.update();
    }
}