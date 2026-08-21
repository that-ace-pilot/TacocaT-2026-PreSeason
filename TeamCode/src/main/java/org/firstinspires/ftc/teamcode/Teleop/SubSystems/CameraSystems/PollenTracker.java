package org.firstinspires.ftc.teamcode.Teleop.SubSystems.CameraSystems;

import java.lang.Math;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.Teleop.SubSystems.Intake;
import org.firstinspires.ftc.teamcode.Teleop.SubSystems.MovementSystems.RegMove;

import java.util.List;

public class PollenTracker {
    OpMode op;

    private Limelight3A limelight3A;

    private static double turnLastError;
    private static double forwardLastError;
    private static double currentTargetBearing;
    private static double currentTargetDistance;
    private static double currentTargetYOffset;
    private static double turnPower;
    private static double forwardPower;
    private static double TkP = 0.058;
    private static double TkD = 0.001;
    private static double FkP = 0.010;
    private static double FkD = 0.001;
    private static boolean noTargetDetected;
    public static boolean trackingEnabled;
    private static boolean isChangingTurn;
    private static final double maxTurnPower = 0.5,  aimBoundary = 3, maxForwardPower = 0.75, distanceBoundary = 20;
    private static final double[]stepSizes= {0.1, 0.01, 0.001, 0.0001, 0.00001};
    private static int stepIndex;

    private static final ElapsedTime turnTimer = new ElapsedTime();
    private static final ElapsedTime forwardTimer = new ElapsedTime();
    private static final ElapsedTime staleTimer = new ElapsedTime();

    public void init(OpMode OP) {
        op = OP;

        limelight3A = op.hardwareMap.get(Limelight3A.class, "limelight");
        limelight3A.pipelineSwitch(0);
    }

    public void start() {
        limelight3A.start();
    }

    public void loop() {
        tuner();
        op.telemetry.addData("Stale Timer", staleTimer.milliseconds());

        LLResult llResult = limelight3A.getLatestResult();
        if (llResult != null & llResult.isValid()) {
            noTargetDetected = false;
            staleTimer.reset();

            op.telemetry.addData("Target X offset", llResult.getTx());
            op.telemetry.addData("Target Y offset", llResult.getTy());
            op.telemetry.addData("Target Area offset", llResult.getTa());

            List<LLResultTypes.ColorResult> colors = llResult.getColorResults();
            for (LLResultTypes.ColorResult color : colors) {
                currentTargetBearing = color.getTargetXDegrees();

                currentTargetDistance = 119.56843 * (Math.pow(0.695262, llResult.getTa()));

                currentTargetYOffset = color.getTargetYDegrees();

                op.telemetry.addData("Target Distance", currentTargetDistance);
                op.telemetry.addData("Target Color Area", color.getTargetArea());
            }
        } else {
            noTargetDetected = true;
        }
    }
    
    public static void update() {
        if (trackingEnabled) {
            turnTracking();
            forwardTracking();

            if (noTargetDetected) {
                if (currentTargetYOffset < -10 && staleTimer.milliseconds() < 1000) {
                    pickupBall();
                } else {
                    RegMove.pollenTracking(0, 0);
                    Intake.trackingIntake(0);
                }
            } else {
                RegMove.pollenTracking(turnPower, forwardPower);

                if (currentTargetYOffset < -10) {
                    Intake.trackingIntake(1);
                } else {
                    Intake.trackingIntake(0);
                }
            }
        } else {
            turnLastError = 0;
            forwardLastError = 0;
        }
    }

    public static void turnTracking() {
        double deltaTime = turnTimer.seconds();
        turnTimer.reset();

        if (!trackingEnabled) {
            turnLastError = 0;

            return;
        }

        if (noTargetDetected) {
            turnLastError = 0;

            return;
        }

        double error = currentTargetBearing;
        double pTerm = error * TkP;

        double dTerm = 0;
        if (deltaTime > 0) {
            dTerm = ((error - turnLastError) / deltaTime) * TkD;
        }

        if (Math.abs(error) < aimBoundary) {
            turnPower = 0;
        } else {
            turnPower = Range.clip(pTerm + dTerm, -maxTurnPower, maxTurnPower);
        }

        turnLastError = error;
    }
    
    public static void forwardTracking() {
        double deltaTime = forwardTimer.seconds();
        forwardTimer.reset();

        if (!trackingEnabled) {
            forwardLastError = 0;

            return;
        }

        if (noTargetDetected) {
            forwardLastError = 0;

            return;
        }

        double error = currentTargetDistance;
        double pTerm = error * FkP;

        double dTerm = 0;
        if (deltaTime > 0) {
            dTerm = ((error - forwardLastError) / deltaTime) * FkD;
        }

        if (Math.abs(error) < distanceBoundary) {
            forwardPower = 0;
        } else {
            forwardPower = Range.clip(pTerm + dTerm, 0, maxForwardPower);
        }

        forwardLastError = error;
    }

    public static void pickupBall() {
        if (staleTimer.milliseconds() < 1000) {
            RegMove.pollenTracking(0,1);
        } else {
            RegMove.pollenTracking(0,0);
        }

        if (staleTimer.milliseconds() < 3000) {
            Intake.trackingIntake(1);
        } else {
            Intake.trackingIntake(0);
        }
    }

    public void tuner() {
        if (isChangingTurn) {
            if (op.gamepad1.bWasPressed()) {
                setTkP(TkP + stepSizes[stepIndex]);
            } else if (op.gamepad1.aWasPressed()) {
                setTkP(TkP - stepSizes[stepIndex]);
            } else if (op.gamepad1.yWasPressed()) {
                setTkD(TkD + stepSizes[stepIndex]);
            } else if (op.gamepad1.xWasPressed()) {
                setTkD(TkD - stepSizes[stepIndex]);
            }
        } else {
            if (op.gamepad1.bWasPressed()) {
                setFkP(FkP + stepSizes[stepIndex]);
            } else if (op.gamepad1.aWasPressed()) {
                setFkP(FkP - stepSizes[stepIndex]);
            } else if (op.gamepad1.yWasPressed()) {
                setFkD(FkD + stepSizes[stepIndex]);
            } else if (op.gamepad1.xWasPressed()) {
                setFkD(FkD - stepSizes[stepIndex]);
            }
        }

        if (op.gamepad1.dpadRightWasPressed()) {
            if (stepIndex < stepSizes.length - 1){
                stepIndex = stepIndex + 1;
            }
        } else if (op.gamepad1.dpadLeftWasPressed()) {
            if (stepIndex > 0) {
                stepIndex = stepIndex - 1;
            }
        } else if (op.gamepad1.dpadUpWasPressed()) {
            trackingEnabled = !trackingEnabled;

            if (RegMove.frontLeftDrive.getZeroPowerBehavior() == DcMotor.ZeroPowerBehavior.BRAKE && trackingEnabled) {
                RegMove.frontLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
                RegMove.frontRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
                RegMove.backLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
                RegMove.backRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
            } else if (RegMove.frontLeftDrive.getZeroPowerBehavior() == DcMotor.ZeroPowerBehavior.FLOAT && !trackingEnabled) {
                RegMove.frontLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
                RegMove.frontRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
                RegMove.backLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
                RegMove.backRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            }
        } else if (op.gamepad1.dpadDownWasPressed()) {
            isChangingTurn = !isChangingTurn;
        }

        op.telemetry.addData("TkD", TkD);
        op.telemetry.addData("TkP", TkP);
        op.telemetry.addData("FkP", FkP);
        op.telemetry.addData("FkD", FkD);
        op.telemetry.addData("T = turning, F = Forward", isChangingTurn);
        op.telemetry.addData("Step Size", stepSizes[stepIndex]);
    }

    public void setTkP (double newTkP) {
        TkP = newTkP;
    }

    public void setTkD (double newTkD) {
        TkD = newTkD;
    }

    public void setFkP (double newFkP) {
        FkP = newFkP;
    }

    public void setFkD (double newFkD) {
        FkD = newFkD;
    }
}