package org.firstinspires.ftc.teamcode.subsystems;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.hardware.motors.Motor;

@Configurable
public class Intake extends SubsystemBase {
    // Axon in servo mode: full travel is 355 degrees by default (change if you reprogrammed it).
    public static double SERVO_RANGE_DEG = 355;
    // Servo position (0..1) that counts as "0". Tune live in Panels, then type the final value here.
    public static double HOME_POSITION = 0.5;
    // How far a tap moves it from "0". Negative = other way.
    public static double SERVO_MOVE_DEG = -20;

    private final Motor intakeMotor;
    private final Servo intakeServo;
    private boolean servoUp = false;

    public Intake(final HardwareMap hMap) {
        intakeMotor = new Motor(hMap, "intake", Motor.GoBILDA.RPM_312);
        intakeMotor.setRunMode(Motor.RunMode.RawPower);

        intakeServo = hMap.get(Servo.class, "intakeServo");
        intakeServo.setPosition(HOME_POSITION); // go to "0" at INIT and hold
    }

    /** Positive = pull balls in, negative = spit out. */
    public void intake(double power) {
        intakeMotor.set(power);
    }

    /** Each tap flips between "0" (home) and +SERVO_MOVE_DEG. */
    public void toggleServo() {
        servoUp = !servoUp;
        double target = servoUp ? HOME_POSITION + SERVO_MOVE_DEG / SERVO_RANGE_DEG : HOME_POSITION;
        intakeServo.setPosition(Math.max(0, Math.min(1, target)));
    }

    /** For telemetry: the position the code last sent to the servo. */
    public double getServoCommand() {
        return intakeServo.getPosition();
    }

    public boolean isServoUp() {
        return servoUp;
    }
}
