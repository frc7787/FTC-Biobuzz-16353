package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
//reverted to before i pulled
public class Constants {
    public static Follower create(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }

    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("frontLeftMotor");
        c.frontRightName.set("frontRightMotor");
        c.backLeftName.set("backLeftMotor");
        c.backRightName.set("backRightMotor");
        c.frontLeftDirection.set(DcMotorSimple.Direction.FORWARD);
        c.frontRightDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backLeftDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backRightDirection.set(DcMotorSimple.Direction.REVERSE);
        c.manualBrakeMode.set(true);
    });

    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(6.11069206177719);
        //0.3984182838379868
        //1.0784867053895486
        //5.863010076087291
        c.yPodOffset.set(-3.534038573738158);
        //-1.0449877310925582
        //-0.2915391584080974
        //1.0784867053895486
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });

    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.2586859116286361);
                Controller secondaryTranslationalForward = Controller.proportional(0.09557753213191822);
                Controller primaryTranslationalLateral = Controller.proportional(0.3894869397474183);
                Controller secondaryTranslationalLateral = Controller.proportional(0.14390501695396735);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.012609119255598322));
                c.brake.set(Controller.proportionalFeedforward(0.010717751367258574));

                c.headingFeedback.set(Controller.proportional(5.234281532442398));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.05220485088481139, 0.005704985930837396));

                c.linearBrakeCoefficients.set(Matrix.diag(0.07855709728976625, 0.05891883752565899));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0015739164083343072, 0.0014678898221319315));

                c.maxAchievableForwardVelocity.set(80.20081388540733);
                c.maxAchievableStrafeVelocity.set(61.724064413760644);
                c.naturalForwardDeceleration.set(28.01970046772929);
                c.naturalStrafeDeceleration.set(63.43010389927301);
            }
    ); // end of Karim & Josh Foresight

    /*
    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.3043919546040935);
                Controller secondaryTranslationalForward = Controller.proportional(0.11246469372338866);
                Controller primaryTranslationalLateral = Controller.proportional(0.5021977122054305);
                Controller secondaryTranslationalLateral = Controller.proportional(0.1855486356898958);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.01263276888414395));
                c.brake.set(Controller.proportionalFeedforward(0.010737853551522358));

                c.headingFeedback.set(Controller.proportional(5.681452392148098));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.05699043863122662, 0.0033630888834394177));

                c.linearBrakeCoefficients.set(Matrix.diag(0.11696975726286628, 0.05986430016083318));
                c.quadraticBrakeCoefficients.set(Matrix.diag(5.362605567024223E-4, 0.001447066989189596));

                c.maxAchievableForwardVelocity.set(80.89903903411074);
                c.maxAchievableStrafeVelocity.set(65.45752340827845);
                c.naturalForwardDeceleration.set(29.95762958675175);
                c.naturalStrafeDeceleration.set(61.64229827973857);
            }
    ); // end of Tyler's foresight

     */

}