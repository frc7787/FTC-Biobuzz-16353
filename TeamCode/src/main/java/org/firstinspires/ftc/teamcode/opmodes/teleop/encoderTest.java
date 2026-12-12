package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
@Disabled
@TeleOp
public class encoderTest extends OpMode {
    private DcMotorEx flywheelMotorOne, flywheelMotorTwo;
    @Override
    public void init() {
        flywheelMotorOne = hardwareMap.get(DcMotorEx.class,"flywheelMotorOne");
        flywheelMotorTwo = hardwareMap.get(DcMotorEx.class,"flywheelMotorTwo");
    
        flywheelMotorOne.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        flywheelMotorTwo.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        flywheelMotorOne.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        flywheelMotorTwo.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }

    @Override
    public void loop() {
            flywheelMotorTwo.setTargetPosition(300);
            flywheelMotorTwo.setMode(DcMotor.RunMode.RUN_TO_POSITION);
            flywheelMotorTwo.setPower(0.1);



        telemetry.addData("flywheelMotorONE current position", flywheelMotorOne.getCurrentPosition());
        telemetry.addData("flywheelMotorTWO current position", flywheelMotorTwo.getCurrentPosition());

        telemetry.update();

    }
}
