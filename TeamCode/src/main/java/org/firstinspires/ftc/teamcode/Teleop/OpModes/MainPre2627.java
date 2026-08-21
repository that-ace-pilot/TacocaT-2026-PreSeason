package org.firstinspires.ftc.teamcode.Teleop.OpModes;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Teleop.SubSystems.CameraSystems.PollenTracker;
import org.firstinspires.ftc.teamcode.Teleop.SubSystems.Intake;
import org.firstinspires.ftc.teamcode.Teleop.SubSystems.MovementSystems.RegMove;

@TeleOp(name = "MainPreSeason")
public class MainPre2627 extends OpMode {
    RegMove movement = new RegMove();
    Intake intake = new Intake();
    PollenTracker pollenTracker = new PollenTracker();

    @Override
    public void init() {
        movement.init(this);
        pollenTracker.init(this);
        intake.init(this);
    }

    @Override
    public void start() {
        pollenTracker.start();
    }

    @Override
    public void loop() {
       /* if (!pollenTracker.trackingEnabled) {
            movement.drive(gamepad1.left_stick_y, -gamepad1.left_stick_x, gamepad1.right_stick_x);
        }*/

        movement.drive(-gamepad1.left_stick_y, gamepad1.left_stick_x, -gamepad1.right_stick_x);
        //movement.testWheelDirection(gamepad1.a, gamepad1.b, gamepad1.y, gamepad1.x);
        intake.loop();

       pollenTracker.loop();
       pollenTracker.update();
    }
}
