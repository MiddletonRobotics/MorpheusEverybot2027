package org.firstinspires.ftc.teamcode;

import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.StartEndCommand;
import com.seattlesolvers.solverslib.command.button.GamepadButton;
import com.seattlesolvers.solverslib.command.button.Trigger;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;

import org.firstinspires.ftc.teamcode.commands.DrivetrainController;
import org.firstinspires.ftc.teamcode.commands.FieldCentricDrivetrainController;
import org.firstinspires.ftc.teamcode.commands.ShootCatapult;
import org.firstinspires.ftc.teamcode.subsystems.Catapult;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.subsystems.Intake;

public class TeleOpBindings {
    private static final double TRIGGER_THRESHOLD = 0.2;

    private final GamepadEx driver;
    private final Drivetrain drivetrain;
    private final Intake intake;
    private final Catapult catapult;

    public TeleOpBindings(GamepadEx driver, Drivetrain drivetrain, Intake intake, Catapult catapult) {
        this.driver = driver;
        this.drivetrain = drivetrain;
        this.intake = intake;
        this.catapult = catapult;
    }

    public void controlMap() {
        // INTAKE: left trigger = in, left bumper = out
        new Trigger(() -> driver.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER) > TRIGGER_THRESHOLD)
                .whileActiveContinuous(new StartEndCommand(
                        () -> intake.intake(1),
                        () -> intake.intake(0),
                        intake));
        new GamepadButton(driver, GamepadKeys.Button.LEFT_BUMPER)
                .whileActiveContinuous(new StartEndCommand(
                        () -> intake.intake(-1),
                        () -> intake.intake(0),
                        intake));

        // INTAKE SERVO: tap X = up 20 deg, tap again = back to 0, and so on.
        // No subsystem requirement on purpose, so it doesn't interrupt the intake motor.
        new GamepadButton(driver, GamepadKeys.Button.X)
                .whenPressed(new InstantCommand(intake::toggleServo));

        // CATAPULT: right trigger = 4 balls, Y = 3, B = 2, A = 1.
        // The 'false' makes the shot uninterruptible, so extra presses mid-shot are ignored.
        new Trigger(() -> driver.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER) > TRIGGER_THRESHOLD)
                .whenActive(new ShootCatapult(catapult, () -> Catapult.SHOOT_4), false);
        new GamepadButton(driver, GamepadKeys.Button.Y)
                .whenPressed(new ShootCatapult(catapult, () -> Catapult.SHOOT_3), false);
        new GamepadButton(driver, GamepadKeys.Button.B)
                .whenPressed(new ShootCatapult(catapult, () -> Catapult.SHOOT_2), false);
        new GamepadButton(driver, GamepadKeys.Button.A)
                .whenPressed(new ShootCatapult(catapult, () -> Catapult.SHOOT_1), false);

        // Right bumper: hold to manually pull the catapult down (blocked while a shot is running)
        new GamepadButton(driver, GamepadKeys.Button.RIGHT_BUMPER)
                .whileActiveContinuous(new StartEndCommand(catapult::down, catapult::stop, catapult));
    }

    public void configureDefaultCommands() {
        // GamepadEx.getLeftY() is already "stick up = positive".
        // If strafe or turn is backwards on the robot, flip the sign HERE (e.g. () -> -driver.getLeftX()).
        drivetrain.setDefaultCommand(new DrivetrainController(
                drivetrain,
                driver::getLeftY,   // forward
                driver::getLeftX,   // strafe
                driver::getRightX   // turn
        ));
    }

    public void configureFieldCentricDefaultCommands() {
        drivetrain.setDefaultCommand(new FieldCentricDrivetrainController(
                drivetrain,
                driver::getLeftY,   // forward
                driver::getLeftX,   // strafe
                driver::getRightX   // turn
        ));

        // Re-zero field-centric heading using Options or Back button on driver controller
        // (Avoid START button as START+A / START+B is used for FTC controller pairing)
        new GamepadButton(driver, GamepadKeys.Button.OPTIONS)
                .whenPressed(new InstantCommand(drivetrain::resetHeading));
        new GamepadButton(driver, GamepadKeys.Button.BACK)
                .whenPressed(new InstantCommand(drivetrain::resetHeading));
    }
}
