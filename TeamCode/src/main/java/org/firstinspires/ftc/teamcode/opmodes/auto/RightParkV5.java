package org.firstinspires.ftc.teamcode.opmodes.auto;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;
import static com.pedropathing.api.Paths.path;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import static org.firstinspires.ftc.teamcode.control.AutoCommandsKt.shoot;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.control.OpModeStorage;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Flipper;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;

@Autonomous(name = "shoot twice, right then left", group = "$")
public class RightParkV5 extends OpMode {
    private Follower follower;
    private Shooter shooter;
    private Flipper flipper;
    private final PoseFactory p = PoseFactory.radians();

    ///left and right are relative to the driver
    private Boolean bottom = false;
    public boolean outsideHive = false;
    public double delay = 0.0;
    public double delay2 = 0.0;
    public double shootTime = 250.0;
    public double shootVelocity = 2550;
    public final Pose start_right = p.of(60, 9, 3*Math.PI/2);
    public final Pose shoot_left = p.of(60,135, Math.PI/2);
    public final Pose loading_zone_right = p.of(11, 91, Math.PI/2); //centeredish is 9,104
    public final Pose loading_zone_left = p.of(11, 123, Math.PI/2);
    public final Pose garden = p.of(10,9, Math.PI);
    public final Pose preGarden = p.of(27.2, 9, Math.PI);
    public Pose outsideHiveCtrlPt1 = new Pose(18, 106.4);
    public Pose outsideHiveCtrlPt2 = new Pose(60, 104.6);
    public Pose insideHiveCtrlPt1 = new Pose(76.3, 9);
    public Pose insideHiveCtrlPt2 = new Pose(56, 14);


    private final Path leftToLeftLoad = curve(shoot_left, new Pose(61, 117), loading_zone_left).linear(shoot_left, loading_zone_left);
    private final Path leftToRightLoad = curve(shoot_left, new Pose(49.9, 91), loading_zone_right).reverseTangent();    private final Path rightToGarden = path(
            curve(start_right, new Pose(44.9, 18.3), preGarden).linear(start_right, preGarden),
            line(preGarden, garden).constant(garden));
    private final Path gardenToRight = curve(garden, new Pose(33, 23), start_right).linear(start_right, garden);
    //private final Path leftToGarden = line(shoot_left, garden).linear(shoot_left, garden);
    private final Path gardenToLeftInside = curve(garden, insideHiveCtrlPt1, insideHiveCtrlPt2, shoot_left)
            .heading(Interpolator.piecewise()
                    .until(0.24, Interpolator.constant(garden))
                    .until(1.0, Interpolator.tangent));
    private final Path gardenToLeftOutside = curve(garden, outsideHiveCtrlPt1, outsideHiveCtrlPt2, shoot_left)
            .heading(Interpolator.piecewise().until(0.34, Interpolator.constant(garden))
                    .until(0.74, Interpolator.linear(garden, shoot_left))
                    .until(1.0, Interpolator.constant(shoot_left)));
    public Path gardenToLeftPath = gardenToLeftInside;


    DcMotorEx intake;


    private Command goPark() {
        if (bottom) {
            return follow(follower, leftToRightLoad);
        } else {
            return follow(follower, leftToLeftLoad);
        }
    }


    private Command autoRoutine() {
        return sequential(
                waitMs(delay2),
                shoot(shooter, flipper, shootVelocity, shootTime),
                intakeCommand,
                follow(follower, rightToGarden),
                waitMs(500),
                stopIntake,
                follow(follower, gardenToLeftInside),
                waitMs(500),
                shoot(shooter, flipper, shootVelocity, shootTime),
                goPark()
        ).with(shooter.periodic()).with(flipper.periodic());
    }

    public Command intakeCommand = instant(() -> {intake.setPower(0.75);});
    public Command stopIntake = instant(() -> {intake.setPower(0.0);});

    @Override
    public void init() {
        intake = hardwareMap.get(DcMotorEx.class, "intakeMotor");
        Scheduler.reset();
        follower = Constants.create(hardwareMap);

        flipper = new Flipper(this);
        shooter = new Shooter(this);
    }

    @Override
    public void init_loop() {
        if (gamepad1.dpadUpWasPressed()) {
            bottom = false;
        } else if (gamepad1.dpadDownWasPressed()) {
            bottom = true;
        }
        telemetry.addData("(dpadU/D) parking position", bottom? "bottom" : "top");

        if (gamepad1.dpadRightWasPressed()) {
            outsideHive = !outsideHive;
            if (outsideHive) {
                gardenToLeftPath = gardenToLeftOutside;
            } else {
                gardenToLeftPath = gardenToLeftInside;
            }
        }
        telemetry.addData("(dpadR) goes under hive to get to shooting position", !outsideHive);

        if (gamepad1.dpadLeftWasPressed()) {
            shootTime += 10;
        }
        telemetry.addData("(DpadL) time shooter runs for", shootTime+"ms");

        if (gamepad1.leftBumperWasPressed()) {
            delay += 250;
        } else if (gamepad1.rightBumperWasPressed()) {
            delay -= 250;
        }
        telemetry.addData("(bumpers) Delay before moving to shoot position in partner mode", delay/1000+"s");

        if (gamepad1.xWasPressed()) {
            delay2 += 250;
        } else if (gamepad1.yWasPressed()) {
            delay2 -=250;
        }
        telemetry.addData("(x/y) Delay before moving at all", delay2/1000+"s");

        if (gamepad1.aWasPressed()) {
            shootVelocity += 50;
        } else if (gamepad1.bWasPressed()) {
            shootVelocity -= 50;
        }
        telemetry.addData("(a/b) Shooting Velocity", shootVelocity);

        telemetry.update();
    }

    @Override
    public void start() {
        follower.setPose(start_right);
        follower.update();
        Scheduler.schedule(autoRoutine());
    }


    @Override
    public void loop() {
        follower.update();
        Scheduler.execute();
    }

    @Override
    public void stop() {
        OpModeStorage.autonomousEndPose = follower.pose(); //saves your position in that file
    }
}