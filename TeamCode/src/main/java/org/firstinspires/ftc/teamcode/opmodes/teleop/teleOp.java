package org.firstinspires.ftc.teamcode.opmodes.teleop;

import static com.pedropathing.ivy.Scheduler.schedule;

import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.control.OpModeStorage;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.subsystems.Flywheel;

@Disabled
@TeleOp
public class teleOp extends OpMode {
    public Flywheel flywheel;
    public DcMotorEx intake;

    public Follower follower;
    public double CLOSE_RPM = 1200;

    public double FAR_RPM = 2500;


    @Override
    public void init() {
        Scheduler.reset();
        flywheel = new Flywheel(this);
        intake = hardwareMap.get(DcMotorEx.class, "intakeMotor");
        follower = Constants.create(hardwareMap);

//        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

    }
    @Override
    public void start() {
        super.start();

        schedule(
                flywheel.periodic()
        );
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

        telemetry.addData("checkpoint", "1");

        //flywheel logic
        if (gamepad2.bWasPressed()) {
            flywheel.runWithVelocity(CLOSE_RPM);
        } else if (gamepad2.aWasPressed()) {
            flywheel.runWithVelocity(FAR_RPM);
        }
        if (gamepad2.dpadUpWasPressed()) {
            flywheel.adjustTarget(100);
        } else if (gamepad2.dpadDownWasPressed()) {
            flywheel.adjustTarget(-100);
        }
        if (gamepad2.xWasPressed()) {
            flywheel.toggle();
        } else if (gamepad2.dpadLeftWasPressed()) {
            flywheel.home();
        }
        if (gamepad2.dpadRightWasPressed()) {
            flywheel.reverse();
        }

        telemetry.addData("checkpoint", "2");
        telemetry.update();
        Scheduler.execute();
    }
    public Command intake() {
        return Command.build()
                .setExecute(()->{
                    intake.setPower(gamepad2.left_trigger - gamepad2.right_trigger);
                    telemetry.addData("intake power", gamepad2.left_trigger - gamepad2.right_trigger);
                }).requiring(intake);
    }

}
