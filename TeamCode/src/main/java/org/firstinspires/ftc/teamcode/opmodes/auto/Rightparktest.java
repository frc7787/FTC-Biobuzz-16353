package org.firstinspires.ftc.teamcode.opmodes.auto;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;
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

@Autonomous(name = "shoot once, right")
public class Rightparktest extends OpMode {
    private Follower follower;
    private Shooter shooter;
    private Flipper flipper;
    private final PoseFactory p = PoseFactory.radians();

    ///left and right are relative to the driver
    private Boolean bottom = true;
    public boolean partner = false;
    public double delay = 0.0;
    public double delay2 = 0.0;
    public double shootTime = 200.0;
    public double shootVelocity = 2550;
    public final Pose start_right = p.of(56, 9, 3*Math.PI/2);
    public final Pose start_partner = p.of(32, 9, 0);
    public final Pose shoot_right = p.of(63, 14, Math.PI); //also start
    public final Pose shoot_left = p.of(9,132, Math.PI);
    public final Pose loading_zone_right = p.of(10, 91, Math.PI/2); //centeredish is 9,104
    public final Pose loading_zone_left = p.of(9, 123, Math.PI/2);
    public final Pose garden = p.of(14,9, Math.PI);
    public Pose under_hive = p.of(59, 64, 0);

    public Pose start_position = start_right;


    private final Path startToHive = curve(start_partner, new Pose(24, 58), new Pose(66, 13), under_hive).linear(shoot_right.heading(), under_hive.heading());
    private final Path hiveToShoot = line(under_hive, shoot_right).linear(under_hive, shoot_right);
    private final Path startToShootBasic = line(start_position, shoot_right).linear(start_position, shoot_right);
    private final Path rightToLoad = curve(shoot_right, new Pose(33, 28), loading_zone_right).linear(shoot_right.heading(), loading_zone_right.heading());
    private final Path rightToFarLoad = curve(shoot_right, new Pose(58, 115), new Pose(66, 121), loading_zone_left)
            .heading(Interpolator.piecewise().until(0.2, Interpolator.linear(0, Math.PI/2))
                    .until(1.0, Interpolator.constant(Math.PI/2)));
    private final Path rightToGarden = curve(shoot_right, new Pose(33, 9), garden).linear(shoot_right, garden);
    private final Path gardenToRight = curve(garden, new Pose(33, 28), shoot_right).linear(shoot_right, garden);
    private final Path leftToGarden = line(shoot_left, garden);
    private final Path gardenToLeft = line(garden, shoot_left);

    DcMotorEx intake;


//    private Command localShootThree() {
//        return
//    }

    private Command goPark() {
        if (bottom) {
            return follow(follower, rightToLoad);
        } else {
            return follow(follower, rightToFarLoad);
        }
    }

    private Command goShoot() {
        if (partner) {
            return sequential(
                    follow(follower, startToHive),
                    waitMs(delay),
                    follow(follower, hiveToShoot));
        } else {
            return follow(follower, startToShootBasic);
        }
    }

    private Command autoRoutine() {
        return sequential(
                waitMs(delay2),
                goShoot(),
                waitMs(250),
                shoot(shooter, flipper, shootVelocity, shootTime),
//                intakeCommand,
//                follow(follower, rightToGarden),
//                waitMs(2000),
//                stopIntake,
//                follow(follower, gardenToRight),
//                waitMs(1000),
//                shoot(shooter, shootVelocity, shootTime),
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
            partner = !partner;
            if (partner) {
                start_position = start_partner;
            } else {
                start_position = start_right;
            }
        }
        telemetry.addData("(dpadR) Partner start position", partner);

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
        follower.setPose(start_position);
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