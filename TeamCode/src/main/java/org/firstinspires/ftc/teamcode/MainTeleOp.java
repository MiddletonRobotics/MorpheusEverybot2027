package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;

import org.firstinspires.ftc.teamcode.subsystems.Catapult;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.subsystems.Intake;

@TeleOp(name = "Robot-Centric TeleOp", group = "TeleOp")
public class MainTeleOp extends CommandOpMode {
    @Override
    public void initialize() {
        Drivetrain drivetrain = new Drivetrain(hardwareMap);
        Intake intake = new Intake(hardwareMap);
        Catapult catapult = new Catapult(hardwareMap);

        TeleOpBindings bindings = new TeleOpBindings(new GamepadEx(gamepad1), drivetrain, intake, catapult);
        bindings.controlMap();
        bindings.configureDefaultCommands();
    }

    @Override
    public void run() {
        super.run(); // runs the command scheduler once
        telemetry.addData("Drive Mode", "Robot-Centric");
        telemetry.addData("Shot powers (1/2/3/4)", "%.2f / %.2f / %.2f / %.2f",
                Catapult.SHOOT_1, Catapult.SHOOT_2, Catapult.SHOOT_3, Catapult.SHOOT_4);
        telemetry.update();
    }
}
