package org.firstinspires.ftc.teamcode.subsystems;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.hardware.motors.Motor;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

@Configurable
public class Drivetrain extends SubsystemBase {
    // Pinpoint pod offsets in millimeters relative to robot tracking center.
    // X pod offset: left of center = positive, right of center = negative.
    // Y pod offset: forward of center = positive, backward = negative.
    public static double PINPOINT_X_OFFSET_MM = 0.0;
    public static double PINPOINT_Y_OFFSET_MM = 0.0;

    // Heading hold (tunable live from Panels).
    public static boolean HEADING_HOLD_ENABLED = true;
    public static double HEADING_KP = 1.0;            // turn power per radian of error
    public static double MAX_HOLD_CORRECTION = 0.3;   // cap on correction turn power
    public static double TURN_DEADBAND = 0.05;        // stick below this = "not turning"
    public static double HOLD_SETTLE_SEC = 0.25;      // wait after releasing turn before locking

    private boolean holdingHeading = false;
    private double targetHeadingRad = 0;
    private long lastTurnInputNanos = 0;

    private final Motor frontLeft, frontRight, backLeft, backRight;
    private GoBildaPinpointDriver pinpoint;
    private IMU imu;
    private boolean isPinpointPresent = false;
    private boolean imuInitialized = false;
    private String imuErrorMessage = "";
    private double allianceOffsetRad = 0;
    private double userResetOffsetRad = 0;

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

        // 1. Try initializing GoBILDA Pinpoint Computer (primary odometry & heading source)
        try {
            pinpoint = hMap.get(GoBildaPinpointDriver.class, "pinpoint");
            pinpoint.setOffsets(PINPOINT_X_OFFSET_MM, PINPOINT_Y_OFFSET_MM, DistanceUnit.MM);
            pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_SWINGARM_POD);
            pinpoint.setEncoderDirections(
                    GoBildaPinpointDriver.EncoderDirection.FORWARD,
                    GoBildaPinpointDriver.EncoderDirection.FORWARD
            );
            // No reset here on purpose: the Pinpoint zeroes its position and calibrates its
            // IMU by itself when it powers on, and keeps tracking across OpModes. So heading
            // is set when the robot turns on, never at OpMode init. Use resetHeading() to re-zero.
            isPinpointPresent = true;
        } catch (Exception e) {
            pinpoint = null;
            isPinpointPresent = false;
        }

        // 2. Fallback to Control Hub internal IMU if Pinpoint is not connected
        try {
            try {
                imu = hMap.get(IMU.class, "imu");
            } catch (Exception e) {
                imu = hMap.get(IMU.class, "imu 1");
            }

            IMU.Parameters parameters = new IMU.Parameters(
                    new RevHubOrientationOnRobot(
                            RevHubOrientationOnRobot.LogoFacingDirection.BACKWARD,
                            RevHubOrientationOnRobot.UsbFacingDirection.UP
                    )
            );
            imu.initialize(parameters);
            imuInitialized = true;
        } catch (Exception e) {
            imu = null;
            imuInitialized = false;
            imuErrorMessage = e.getMessage() != null ? e.getMessage() : e.toString();
        }
    }

    @Override
    public void periodic() {
        if (pinpoint != null && isPinpointPresent) {
            pinpoint.update();
        }
    }

    /** Resets the user field heading reference to match current physical robot orientation. */
    public void resetHeading() {
        userResetOffsetRad = getRawHeadingRad();
        if (pinpoint != null && isPinpointPresent) {
            pinpoint.resetPosAndIMU();
            userResetOffsetRad = 0;
        }
        holdingHeading = false; // raw heading may have jumped; re-lock on the new value
    }

    /** Sets the alliance starting heading offset in radians (e.g. 0 for Red, Math.PI for Blue). */
    public void setAllianceOffsetRad(double offsetRad) {
        this.allianceOffsetRad = offsetRad;
        this.userResetOffsetRad = 0;
    }

    /** Returns raw heading in radians from Pinpoint (if present) or Control Hub IMU. */
    public double getRawHeadingRad() {
        if (pinpoint != null && isPinpointPresent) {
            return pinpoint.getPosition().getHeading(AngleUnit.RADIANS);
        } else if (imu != null && imuInitialized) {
            return imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
        }
        return 0.0;
    }

    /** Returns robot field heading in radians (raw + allianceOffset - userResetOffset). */
    public double getHeadingRad() {
        double heading = getRawHeadingRad() + allianceOffsetRad - userResetOffsetRad;
        return AngleUnit.normalizeRadians(heading);
    }

    /** Returns robot field heading in degrees for telemetry display. */
    public double getHeadingDeg() {
        return Math.toDegrees(getHeadingRad());
    }

    public boolean isPinpointPresent() {
        return isPinpointPresent;
    }

    public boolean isImuInitialized() {
        return imuInitialized;
    }

    public String getImuErrorMessage() {
        return imuErrorMessage;
    }

    /** Returns Pinpoint 2D position pose (X, Y, Heading) if Pinpoint is active. */
    public Pose2D getPinpointPose() {
        if (pinpoint != null && isPinpointPresent) {
            return pinpoint.getPosition();
        }
        return new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0);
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

    /** Field-centric drive: rotates (forward, strafe) by current IMU/Pinpoint heading angle. */
    public void driveFieldCentric(double forward, double strafe, double turn) {
        double heading = getHeadingRad();
        double rotX = strafe * Math.cos(heading) + forward * Math.sin(heading);
        double rotY = -strafe * Math.sin(heading) + forward * Math.cos(heading);
        drive(rotY, rotX, applyHeadingHold(turn));
    }

    /**
     * Heading hold: while the driver isn't turning, steer back to the heading the robot
     * had when they let go of the turn stick. Cancels mechanical drift when driving straight.
     */
    private double applyHeadingHold(double turn) {
        long now = System.nanoTime();
        double rawHeading = getRawHeadingRad();

        if (!HEADING_HOLD_ENABLED || Math.abs(turn) > TURN_DEADBAND) {
            // Driver is turning: follow them and forget any held heading.
            holdingHeading = false;
            lastTurnInputNanos = now;
            return turn;
        }

        // Let the robot's rotation settle after the stick is released before locking on.
        if (!holdingHeading) {
            if ((now - lastTurnInputNanos) / 1e9 < HOLD_SETTLE_SEC) {
                return 0;
            }
            targetHeadingRad = rawHeading;
            holdingHeading = true;
        }

        // Positive drive() turn spins the robot clockwise, which decreases heading.
        double error = AngleUnit.normalizeRadians(rawHeading - targetHeadingRad);
        double correction = HEADING_KP * error;
        return Math.max(-MAX_HOLD_CORRECTION, Math.min(MAX_HOLD_CORRECTION, correction));
    }

    public void stop() {
        drive(0, 0, 0);
    }
}

