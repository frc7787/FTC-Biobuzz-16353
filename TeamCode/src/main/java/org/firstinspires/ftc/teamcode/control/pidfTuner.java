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

    double kP =0.0033, kS=0.16, kV=0.00027;
    double[] prev = {kP, kS, kV};
    double scalar = 0.001;
    double target =1000.0;

    @Override
    public void runOpMode() {
        Scheduler.reset();

        //TelemetryManager panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();

        DcMotorEx motorOne = hardwareMap.get(DcMotorEx.class, "flywheelMotorOne");
        DcMotorEx motorTwo = hardwareMap.get(DcMotorEx.class, "flywheelMotorTwo");
        motorTwo.setDirection(DcMotorSimple.Direction.REVERSE);

        Command kStuner = Command.build()
                .setStart(() -> {
                    prev[0] = kP; prev[1] = kS; prev[2] = kV;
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
                    telemetry.addData("previous constants", prev);
                })
                .setDone(() -> gamepad1.leftBumperWasPressed());

        Command kVtuner = Command.build()
                .setStart(() -> {
                    prev[0] = kP; prev[1] = kS; prev[2] = kV;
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
                    telemetry.addData("previous constants", prev);
                })
                .setDone(() -> gamepad1.leftBumperWasPressed());

        Command kPtuner = Command.build()
                .setStart(() -> {
                    prev[0] = kP; prev[1] = kS; prev[2] = kV;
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
                    telemetry.addData("previous constants", prev);
                })
                .setDone(() -> gamepad1.leftBumperWasPressed());



        waitForStart();

        while (opModeIsActive()) {
            if (gamepad1.start) { motorOne.setPower(0.0);} else {
                motorOne.setPower(kP*(target-motorOne.getVelocity()) + kV*target + kS*Math.signum(target));}
            if (gamepad1.aWasPressed() && !Scheduler.isScheduled(kStuner)) {
                Scheduler.schedule(kStuner);
            }
            if (gamepad1.bWasPressed() && !Scheduler.isScheduled(kStuner)) {
                Scheduler.schedule(kVtuner);
            }
            if (gamepad1.yWasPressed() && !Scheduler.isScheduled(kStuner)) {
                Scheduler.schedule(kPtuner);
            }
            if (gamepad1.rightBumperWasPressed()) {
                target+= 100;
            } else if (gamepad1.leftBumperWasPressed()) {
                target-= 100;
            }
            telemetry.addData("Flywheel Target Velocity", target);
            telemetry.addData("Flywheel Velocity", motorOne.getVelocity());

            Scheduler.execute();

            telemetry.addData("kV", kV);
            telemetry.addData("kS", kS);
            telemetry.addData("kP", kP);
            telemetry.update();
        }
    }
}
