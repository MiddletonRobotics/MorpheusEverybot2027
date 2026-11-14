package org.firstinspires.ftc.teamcode.autonomous;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
import com.seattlesolvers.solverslib.command.WaitCommand;

import org.firstinspires.ftc.teamcode.commands.ShootCatapult;
import org.firstinspires.ftc.teamcode.subsystems.Catapult;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;

/** Timed auto with no encoders: drive straight for DRIVE_MS, then stop. */
@Configurable
@Autonomous(name = "Leave Auto", group = "Auto")
public class LeaveAuto extends CommandOpMode {
    public static double DRIVE_POWER = 0.4; // negative = drive backward
    public static long DRIVE_MS = 1200;

    @Override
    public void initialize() {
        Drivetrain drivetrain = new Drivetrain(hardwareMap);
        Catapult catapult = new Catapult(hardwareMap);

        schedule(new SequentialCommandGroup(
                // Uncomment to fire a preload before leaving:
                // new ShootCatapult(catapult, () -> Catapult.SHOOT_1),
                new InstantCommand(() -> drivetrain.drive(DRIVE_POWER, 0, 0), drivetrain),
                new WaitCommand(DRIVE_MS),
                new InstantCommand(drivetrain::stop, drivetrain)
        ));
    }
}
