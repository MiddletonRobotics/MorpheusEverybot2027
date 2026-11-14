package org.firstinspires.ftc.teamcode.commands;

import com.qualcomm.robotcore.util.ElapsedTime;
import com.seattlesolvers.solverslib.command.CommandBase;

import org.firstinspires.ftc.teamcode.subsystems.Catapult;

import java.util.function.DoubleSupplier;

/**
 * One timed catapult shot: drive up for LAUNCH_MS, pull down for RETURN_MS, then stop.
 * execute() is called once per scheduler loop, so this uses a timer + if, not a while loop.
 * A while loop here would freeze the drivetrain, the buttons and telemetry until the shot finished.
 */
public class ShootCatapult extends CommandBase {
    private final Catapult catapult;
    private final DoubleSupplier launchPower;
    private final ElapsedTime timer = new ElapsedTime();

    public ShootCatapult(Catapult catapult, DoubleSupplier launchPower) {
        this.catapult = catapult;
        this.launchPower = launchPower;
        addRequirements(catapult);
    }

    @Override
    public void initialize() {
        timer.reset();
    }

    @Override
    public void execute() {
        if (timer.milliseconds() < Catapult.LAUNCH_MS) {
            catapult.set(launchPower.getAsDouble());
        } else {
            catapult.down();
        }
    }

    @Override
    public boolean isFinished() {
        return timer.milliseconds() >= Catapult.LAUNCH_MS + Catapult.RETURN_MS;
    }

    @Override
    public void end(boolean interrupted) {
        catapult.stop(); // never leave the catapult powered
    }
}
