package org.firstinspires.ftc.teamcode.subsystems;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.hardware.motors.Motor;

@Configurable // these public static values can be live-tuned from Panels
public class Catapult extends SubsystemBase {
    // Launch power by number of balls loaded. Starting values come from the stock Everybot,
    // which used 223 RPM motors. We have 312s, so these MUST be retuned.
    public static double SHOOT_1 = 0.85;
    public static double SHOOT_2 = 0.89;
    public static double SHOOT_3 = 0.96;
    public static double SHOOT_4 = 1.0;

    public static double RETURN_POWER = 1.0; // power used to pull the arm back down
    public static double LAUNCH_MS = 250;    // how long to drive the arm up
    public static double RETURN_MS = 300;    // how long to pull it back down

    private final Motor left, right;

    public Catapult(final HardwareMap hMap) {
        left  = new Motor(hMap, "leftCatapult",  Motor.GoBILDA.RPM_312);
        right = new Motor(hMap, "rightCatapult", Motor.GoBILDA.RPM_312);

        // Set up so POSITIVE power = launch (arm goes UP). Verify on the robot.
        left.setInverted(true);

        left.setRunMode(Motor.RunMode.RawPower);
        right.setRunMode(Motor.RunMode.RawPower);
    }

    public void set(double power) {
        left.set(power);
        right.set(power);
    }

    public void down() {
        set(-RETURN_POWER);
    }

    public void stop() {
        set(0);
    }
}
