package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.ElapsedTime;

import java.util.Timer;

@Autonomous
public class rookieAuto extends OpMode {
    private DcMotorEx frontRight,frontLeft, backRight, backLeft,
            intakeMotor;
    private boolean TIMERESET = true;
    private boolean MOTORON = false;
    private double delayTime = 5;
    private double motorRunTime = 0.5;
    ElapsedTime timer = new ElapsedTime();
    @Override
    public void init() {
        frontRight = hardwareMap.get(DcMotorEx.class,"frontRight");
        backRight = hardwareMap.get(DcMotorEx.class,"backRight");
        frontLeft = hardwareMap.get(DcMotorEx.class,"frontLeft");
        backLeft = hardwareMap.get(DcMotorEx.class,"backLeft");
        frontRight.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        frontLeft.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        frontLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        //timer.reset();
    }

    @Override
    public void init_loop() {
        if(gamepad1.rightBumperWasPressed()){
            delayTime += 0.25;
        } else if (gamepad1.leftBumperWasPressed()) {
            delayTime -= 0.25;
        }
        telemetry.addData("Delay before moving",delayTime+"s");

    }

    @Override
    public void loop() {

        if(TIMERESET){
            timer.reset();
            TIMERESET = false;
        }
        if(timer.seconds() > delayTime && !MOTORON) {
            frontRight.setPower(0.5);
            frontLeft.setPower(0.5);
            backRight.setPower(0.5);
            backLeft.setPower(0.5);
            MOTORON = true;
        } else if (MOTORON && timer.seconds() > motorRunTime + delayTime) {
            frontRight.setPower(0.0);
            frontLeft.setPower(0.0);
            backRight.setPower(0.0);
            backLeft.setPower(0.0);
        }

        telemetry.addData("timer",timer.seconds());
        telemetry.update();
    }
}
