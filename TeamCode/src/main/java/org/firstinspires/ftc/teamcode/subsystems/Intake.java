package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.hardware.motors.Motor;

public class Intake extends SubsystemBase {
    private final Motor intakeMotor;

    public Intake(final HardwareMap hMap) {
        intakeMotor = new Motor(hMap, "intake", Motor.GoBILDA.RPM_312);
        intakeMotor.setRunMode(Motor.RunMode.RawPower);
    }

    /** Positive = pull balls in, negative = spit out. */
    public void intake(double power) {
        intakeMotor.set(power);
    }
}
