package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.hardware.motors.Motor;

public class Drivetrain extends SubsystemBase {
    private final Motor frontLeft, frontRight, backLeft, backRight;

    public Drivetrain(final HardwareMap hMap) {
        frontLeft  = new Motor(hMap, "frontLeft",  Motor.GoBILDA.RPM_435);
        backLeft   = new Motor(hMap, "backLeft",   Motor.GoBILDA.RPM_435);
        frontRight = new Motor(hMap, "frontRight", Motor.GoBILDA.RPM_435);
        backRight  = new Motor(hMap, "backRight",  Motor.GoBILDA.RPM_435);

        // Right side is mirrored, same as the stock Everybot.
        frontRight.setInverted(true);
        backRight.setInverted(true);

        for (Motor m : new Motor[]{frontLeft, frontRight, backLeft, backRight}) {
            m.setRunMode(Motor.RunMode.RawPower);
            m.setZeroPowerBehavior(Motor.ZeroPowerBehavior.BRAKE);
        }
    }

    /** forward/strafe/turn are -1..1. Plain mecanum mixing, scaled so no wheel exceeds 1. */
    public void drive(double forward, double strafe, double turn) {
        double fl = forward + strafe + turn;
        double fr = forward - strafe - turn;
        double bl = forward - strafe + turn;
        double br = forward + strafe - turn;

        double max = Math.max(1.0, Math.max(Math.max(Math.abs(fl), Math.abs(fr)),
                                            Math.max(Math.abs(bl), Math.abs(br))));
        frontLeft.set(fl / max);
        frontRight.set(fr / max);
        backLeft.set(bl / max);
        backRight.set(br / max);
    }

    public void stop() {
        drive(0, 0, 0);
    }
}
