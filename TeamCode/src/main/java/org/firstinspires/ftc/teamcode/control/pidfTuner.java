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

    boolean left = true;
    double scalar = 0.001000;
    double target =1000.0;

    @Override
    public void runOpMode() {
        Scheduler.reset();

        //TelemetryManager panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();

        DcMotorEx motorOne = hardwareMap.get(DcMotorEx.class, "shooterLeft");
        DcMotorEx motorTwo = hardwareMap.get(DcMotorEx.class, "shooterRight");
        motorTwo.setDirection(DcMotorSimple.Direction.REVERSE);

        Command kSLtuner = Command.build()
                .setStart(() -> {
                    kSL =0.0; kPL =0.0; kVL =0.0;})
                .setExecute(() -> {
                    if (gamepad1.dpadLeftWasPressed()) {
                        scalar /= 10;
                    }
                    if (gamepad1.dpadRightWasPressed()) {
                        scalar *= 10;
                    }
                    if (gamepad1.dpadUpWasPressed()) {
                        kSL += 0.25*scalar;
                    }
                    if (gamepad1.dpadDownWasPressed()) {
                        kSL -= 0.25*scalar;
                    }
                    telemetry.addData("kS tuner is running, all constants ", "have been reset");
                telemetry.addData("Press left bumper when motor just",
                            "barely begins to move without" +
                            "\n stalling, increment with arrows");
                    telemetry.addData("increment", 0.25*scalar);
                })
                .setDone(() -> gamepad1.optionsWasPressed());

        Command kVLtuner = Command.build()
                .setStart(() -> {
                    kPL =0.0; kVL =0.0;})
                .setExecute(() -> {
                    if (gamepad1.dpadLeftWasPressed()) {
                        scalar /= 10;
                    }
                    if (gamepad1.dpadRightWasPressed()) {
                        scalar *= 10;
                    }
                    if (gamepad1.dpadUpWasPressed()) {
                        kVL += 0.25*scalar;
                    }
                    if (gamepad1.dpadDownWasPressed()) {
                        kVL -= 0.25*scalar;
                    }
                    telemetry.addData("kV tuner is running", "kV and kP have been reset");
                    telemetry.addData("Press left bumper when velocity is correct",
                                    "\n increment with arrows");
                    telemetry.addData("increment", 0.25*scalar);
                })
                .setDone(() -> gamepad1.optionsWasPressed());

        Command kPLtuner = Command.build()
                .setStart(() -> {
                    kPL =0.0;})
                .setExecute(() -> {
                    if (gamepad1.dpadLeftWasPressed()) {
                        scalar /= 10;
                    }
                    if (gamepad1.dpadRightWasPressed()) {
                        scalar *= 10;
                    }
                    if (gamepad1.dpadUpWasPressed()) {
                        kPL += 0.25*scalar;
                    }
                    if (gamepad1.dpadDownWasPressed()) {
                        kPL -= 0.25*scalar;
                    }
                    telemetry.addData("kP tuner is running,", "kP has been reset");
                    telemetry.addData("Press left bumper when velocity has desired behaviour",
                            "\n increment with arrows");
                    telemetry.addData("increment", 0.25*scalar);

                })
                .setDone(() -> gamepad1.optionsWasPressed());

        Command kSRtuner = Command.build()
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

        Command kVRtuner = Command.build()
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

        Command kPRtuner = Command.build()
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
            if (gamepad1.shareWasPressed()) {
                left = !left;
            }
            if (left) {
                if (gamepad1.circleWasPressed() && !Scheduler.isScheduled(kSLtuner)) {
                    Scheduler.schedule(kSLtuner);
                }
                if (gamepad1.squareWasPressed() && !Scheduler.isScheduled(kVLtuner)) {
                    Scheduler.schedule(kVLtuner);
                }
                if (gamepad1.crossWasPressed() && !Scheduler.isScheduled(kPLtuner)) {
                    Scheduler.schedule(kPLtuner);
                }
                telemetry.addData("kV", kVL);
                telemetry.addData("kS", kSL);
                telemetry.addData("kP", kPL);
            } else {
                if (gamepad1.circleWasPressed() && !Scheduler.isScheduled(kSLtuner)) {
                    Scheduler.schedule(kSRtuner);
                }
                if (gamepad1.squareWasPressed() && !Scheduler.isScheduled(kVLtuner)) {
                    Scheduler.schedule(kVRtuner);
                }
                if (gamepad1.crossWasPressed() && !Scheduler.isScheduled(kPLtuner)) {
                    Scheduler.schedule(kPRtuner);
                }
                telemetry.addData("kV", kVR);
                telemetry.addData("kS", kSR);
                telemetry.addData("kP", kPR);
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
            telemetry.addData("editing left", left);

            telemetry.update();
        }
    }
}
