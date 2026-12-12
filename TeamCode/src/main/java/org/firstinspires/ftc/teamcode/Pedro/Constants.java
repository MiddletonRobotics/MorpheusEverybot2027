package org.firstinspires.ftc.teamcode.Pedro;

import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants {
    // Results from the Mecanum Tuner.
    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("frontLeft");
        c.frontRightName.set("frontRight");
        c.backLeftName.set("backLeft");
        c.backRightName.set("backRight");
        c.frontLeftDirection.set(DcMotorSimple.Direction.FORWARD);
        c.frontRightDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backLeftDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backRightDirection.set(DcMotorSimple.Direction.REVERSE);
    });

    public static Mecanum drivetrain(HardwareMap h) {
        return new Mecanum(h, drivetrainConfig);
    }

    public static Follower create(HardwareMap h) {
        // TODO: needs Pinpoint Tuner results (localizer) and Foresight Tuner results.
        // return new Follower(localizer(h), drivetrain(h), algorithm);
        return null;
    }
    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_SWINGARM_POD);
        c.xPodOffset.set(-8.47011355903205);
        c.yPodOffset.set(-0.6261159866813599);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });
    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.36631921946615376);
                Controller secondaryTranslationalForward = Controller.proportional(0.13534516336292726);
                Controller primaryTranslationalLateral = Controller.proportional(0.4744747464423643);
                Controller secondaryTranslationalLateral = Controller.proportional(0.17530574061173093);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.013679636473689149));
                c.brake.set(Controller.proportionalFeedforward(0.011627691002635776));

                c.headingFeedback.set(Controller.proportional(5.857967645990875));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.059976408988674616, 0.0069382076690758755));

                c.linearBrakeCoefficients.set(Matrix.diag(0.13920240470711387, 0.11817046095634069));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.001132686505148692, 0.0013270258188432308));

                c.maxAchievableForwardVelocity.set(71.9520076811535);
                c.maxAchievableStrafeVelocity.set(62.24098219986566);
                c.naturalForwardDeceleration.set(23.20434834856429);
                c.naturalStrafeDeceleration.set(30.545724847488586);
            }
    );
}
