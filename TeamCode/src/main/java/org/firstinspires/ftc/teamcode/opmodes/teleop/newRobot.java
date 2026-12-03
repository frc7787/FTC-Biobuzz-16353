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
public class newRobot extends OpMode {
    //direction's are based of off the assumption that the intake is the front of the robot
    //CH = control hub, and EH = expansion hub
    private DcMotorEx SHOOTERleftMotorEH, SHOOTERrightMotorEH,
    intakeMotorEH,FLIPPEREH;
    @Override
    public void init() {
    //Shooter motor's initialization
        SHOOTERrightMotorEH = hardwareMap.get(DcMotorEx.class,"SHOOTERrightMOTOREH");
        SHOOTERleftMotorEH = hardwareMap.get(DcMotorEx.class,"SHOOTERleftMOTOREH");
        SHOOTERrightMotorEH.setDirection(DcMotorSimple.Direction.REVERSE);
    //Flipper motor initialization
        FLIPPEREH = hardwareMap.get(DcMotorEx.class,"FLIPPEREH");
        FLIPPEREH.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        FLIPPEREH.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    //Intake Motor intialization
        intakeMotorEH = hardwareMap.get(DcMotorEx.class,"intakeMotorEH");
    }

    @Override
    public void loop() {


    }
}
