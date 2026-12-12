package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;

import org.firstinspires.ftc.teamcode.subsystems.Catapult;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.subsystems.Intake;

@TeleOp(name = "Red Side Field-Centric TeleOp", group = "TeleOp")
public class RedFieldCentricTeleOp extends CommandOpMode {
    private Drivetrain drivetrain;
    private Intake intake;

    @Override
    public void initialize() {
        drivetrain = new Drivetrain(hardwareMap);
        intake = new Intake(hardwareMap);
        Catapult catapult = new Catapult(hardwareMap);

        // Red Alliance heading offset (0 degrees relative to power-on orientation)
        drivetrain.setAllianceOffsetRad(0.0);

        TeleOpBindings bindings = new TeleOpBindings(new GamepadEx(gamepad1), drivetrain, intake, catapult);
        bindings.controlMap();
        bindings.configureFieldCentricDefaultCommands();
    }

    @Override
    public void run() {
        super.run(); // runs the command scheduler once
        telemetry.addData("Drive Mode", "Field-Centric (Red Side)");
        if (drivetrain.isPinpointPresent()) {
            telemetry.addData("Heading Sensor", "GoBILDA Pinpoint (FUSED ODOMETRY)");
            telemetry.addData("Pinpoint X (in)", "%.2f", drivetrain.getPinpointPose().getX(org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit.INCH));
            telemetry.addData("Pinpoint Y (in)", "%.2f", drivetrain.getPinpointPose().getY(org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit.INCH));
        } else {
            telemetry.addData("Heading Sensor", "Control Hub IMU");
            telemetry.addData("IMU Status", drivetrain.isImuInitialized() ? "OK" : "ERROR: " + drivetrain.getImuErrorMessage());
        }
        telemetry.addData("Raw Yaw (deg)", "%.1f", Math.toDegrees(drivetrain.getRawHeadingRad()));
        telemetry.addData("Field Heading (deg)", "%.1f", drivetrain.getHeadingDeg());
        telemetry.addData("Shot powers (1/2/3/4)", "%.2f / %.2f / %.2f / %.2f",
                Catapult.SHOOT_1, Catapult.SHOOT_2, Catapult.SHOOT_3, Catapult.SHOOT_4);
        telemetry.addData("Intake Servo", "%s  cmd=%.3f", intake.isServoUp() ? "MOVED" : "HOME", intake.getServoCommand());
        telemetry.update();
    }
}
