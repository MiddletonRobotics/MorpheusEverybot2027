package org.firstinspires.ftc.teamcode.commands;

import com.seattlesolvers.solverslib.command.CommandBase;

import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;

import java.util.function.DoubleSupplier;

public class FieldCentricDrivetrainController extends CommandBase {
    private final Drivetrain drivetrain;
    private final DoubleSupplier forwardSupplier;
    private final DoubleSupplier strafeSupplier;
    private final DoubleSupplier rotationSupplier;

    public FieldCentricDrivetrainController(Drivetrain subsystem,
                                           DoubleSupplier forward,
                                           DoubleSupplier strafe,
                                           DoubleSupplier rotation) {
        drivetrain = subsystem;
        forwardSupplier = forward;
        strafeSupplier = strafe;
        rotationSupplier = rotation;
        addRequirements(drivetrain);
    }

    @Override
    public void execute() {
        drivetrain.driveFieldCentric(
                forwardSupplier.getAsDouble(),
                strafeSupplier.getAsDouble(),
                rotationSupplier.getAsDouble()
        );
    }
}
