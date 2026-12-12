package org.firstinspires.ftc.teamcode.control;

//import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import java.lang.Math;


@TeleOp
public class pidfTuner extends LinearOpMode {

    double kPL =0.000000, kSL=0.000000, kVL=0.000000;
    double kPR =0.000000, kSR=0.000000, kVR=0.000000;

    double kP =0.000000, kS=0.000000, kV=0.000000;
    double scalar = 0.001000;
    double target =1000.0;

    @Override
    public void runOpMode() {
        Scheduler.reset();

        //TelemetryManager panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();

        DcMotorEx motorOne = hardwareMap.get(DcMotorEx.class, "shooterLeft");
        DcMotorEx motorTwo = hardwareMap.get(DcMotorEx.class, "shooterRight");
        motorTwo.setDirection(DcMotorSimple.Direction.REVERSE);

        Command kStuner = Command.build()
                .setStart(() -> {
                    kS =0.0; kP =0.0; kV =0.0;})
                .setExecute(() -> {
                    if (gamepad1.dpadLeftWasPressed()) {
                        scalar /= 10;
                    }
                    if (gamepad1.dpadRightWasPressed()) {
                        scalar *= 10;
                    }
                    if (gamepad1.dpadUpWasPressed()) {
                        kS += 0.25*scalar;
                    }
                    if (gamepad1.dpadDownWasPressed()) {
                        kS -= 0.25*scalar;
                    }
                    telemetry.addData("kS tuner is running, all constants ", "have been reset");
                telemetry.addData("Press left bumper when motor just",
                            "barely begins to move without" +
                            "\n stalling, increment with arrows");
                    telemetry.addData("increment", 0.25*scalar);
                })
                .setDone(() -> gamepad1.optionsWasPressed());

        Command kVtuner = Command.build()
                .setStart(() -> {
                    kP =0.0; kV =0.0;})
                .setExecute(() -> {
                    if (gamepad1.dpadLeftWasPressed()) {
                        scalar /= 10;
                    }
                    if (gamepad1.dpadRightWasPressed()) {
                        scalar *= 10;
                    }
                    if (gamepad1.dpadUpWasPressed()) {
                        kV += 0.25*scalar;
                    }
                    if (gamepad1.dpadDownWasPressed()) {
                        kV -= 0.25*scalar;
                    }
                    telemetry.addData("kV tuner is running", "kV and kP have been reset");
                    telemetry.addData("Press left bumper when velocity is correct",
                                    "\n increment with arrows");
                    telemetry.addData("increment", 0.25*scalar);
                })
                .setDone(() -> gamepad1.optionsWasPressed());

        Command kPtuner = Command.build()
                .setStart(() -> {
                    kP =0.0;})
                .setExecute(() -> {
                    if (gamepad1.dpadLeftWasPressed()) {
                        scalar /= 10;
                    }
                    if (gamepad1.dpadRightWasPressed()) {
                        scalar *= 10;
                    }
                    if (gamepad1.dpadUpWasPressed()) {
                        kP += 0.25*scalar;
                    }
                    if (gamepad1.dpadDownWasPressed()) {
                        kP -= 0.25*scalar;
                    }
                    telemetry.addData("kP tuner is running,", "kP has been reset");
                    telemetry.addData("Press left bumper when velocity has desired behaviour",
                            "\n increment with arrows");
                    telemetry.addData("increment", 0.25*scalar);

                })
                .setDone(() -> gamepad1.optionsWasPressed());



        waitForStart();

        while (opModeIsActive()) {
            if (gamepad1.triangle) { motorOne.setPower(0.0);
                motorTwo.setPower(0.0);} else {
                motorOne.setPower(kPL*(target-motorOne.getVelocity()) + kVL*target + kSL*Math.signum(target));
                motorTwo.setPower(kPR*(target-motorOne.getVelocity()) + kVR*target + kSR*Math.signum(target));
            }
            if (gamepad1.circleWasPressed() && !Scheduler.isScheduled(kStuner)) {
                Scheduler.schedule(kStuner);
            }
            if (gamepad1.squareWasPressed() && !Scheduler.isScheduled(kVtuner)) {
                Scheduler.schedule(kVtuner);
            }
            if (gamepad1.crossWasPressed() && !Scheduler.isScheduled(kPtuner)) {
                Scheduler.schedule(kPtuner);
            }
            if (gamepad1.rightBumperWasPressed()) {
                target+= 100;
            } else if (gamepad1.leftBumperWasPressed()) {
                target-= 100;
            }
            telemetry.addData("Shooter Target Velocity", target);
            telemetry.addData("Shooter Left Velocity", motorOne.getVelocity());
            telemetry.addData("Shooter Right Velocity", motorTwo.getVelocity());

            Scheduler.execute();

            telemetry.addData("kV", kV);
            telemetry.addData("kS", kS);
            telemetry.addData("kP", kP);
            telemetry.update();
        }
    }
}
