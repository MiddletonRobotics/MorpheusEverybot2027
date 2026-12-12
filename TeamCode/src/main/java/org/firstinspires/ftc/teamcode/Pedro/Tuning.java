package org.firstinspires.ftc.teamcode.Pedro;

import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.pedropathing.tuning.autotune.Procedure;
import com.pedropathing.tuning.autotune.Tuner;

import org.firstinspires.ftc.teamcode.Pedro.procedures.ForesightTuner;
import org.firstinspires.ftc.teamcode.Pedro.procedures.MecanumTuner;
import org.firstinspires.ftc.teamcode.Pedro.procedures.PinpointTuner;
import org.firstinspires.ftc.teamcode.Pedro.procedures.Tests;

/**
 * Registers Pedro autotune procedures. Each @Tuner method must be static, take no
 * parameters, and return a Procedure. They show up in the web UI at
 * http://192.168.43.1:10158 while connected to the robot's Wi-Fi.
 */
public class Tuning {
    @Tuner(name = "Mecanum Tuner")
    public static Procedure mecanum() {
        return new MecanumTuner();
    }

    @Tuner(name = "Pinpoint Tuner")
    public static Procedure pinpoint() {
        return new PinpointTuner();
    }

    // Localizer and algorithm are null until the Pinpoint and Foresight tuners are done,
    // so only the tests that need just the drivetrain will work for now.
    @Tuner(name = "Tests")
    public static Procedure tests() {
        return new Tests(Constants::drivetrain, null, null);
    }
    @Tuner(name= "localizer")
    public static Procedure localizertests() {
        return new Tests(hardwareMap -> new Mecanum(hardwareMap, Constants.drivetrainConfig), (hardwareMap -> new PinpointLocalizer(hardwareMap, Constants.localizerConfig)), null);
    }
    @Tuner
    public static Procedure foresightTuner() {
        return new ForesightTuner((hardwareMap) -> new PinpointLocalizer(hardwareMap, Constants.localizerConfig), (hardwareMap) -> new Mecanum(hardwareMap, Constants.drivetrainConfig));
    }
}
