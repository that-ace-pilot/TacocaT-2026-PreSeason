package org.firstinspires.ftc.teamcode.Teleop.SubSystems;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;

public class Intake {
    // --------- Making an OpMode object to use for hardware maps, gamepads, etc ------------ //
    static OpMode op;
    public static DcMotor intake;

    // ---------- Speed of Both Intakes ----------- //
    static final double INTAKE_MOTOR_SPEED = 1;


    // -------- Initialization for intake system. Grabs from OpMode, maps the hardware ----------- //
    public static void init(OpMode OP){
        op = OP;

        intake = op.hardwareMap.get(DcMotor.class, "intake");
    }

    public static void loop(){
        moveIntakeConOne();
    }


    // ----------- Method containing controls to use/move the intake ---------- //
    public static void moveIntakeConOne(){

        // ------ RT = Intake In, LT = Intake Out -------- //

        if (op.gamepad1.right_trigger > 0){
            intake.setPower(INTAKE_MOTOR_SPEED);
        } else if (op.gamepad1.left_trigger > 0){
            intake.setPower(-INTAKE_MOTOR_SPEED);
        } else {
            intake.setPower(0);
        }
    }

    public static void trackingIntake (double power) {
        intake.setPower(power);
    }
}
