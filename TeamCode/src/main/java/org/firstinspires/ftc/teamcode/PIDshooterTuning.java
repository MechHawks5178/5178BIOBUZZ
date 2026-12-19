package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDCoefficients;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.teamcode.MH.MHRobot;

@TeleOp
public class PIDshooterTuning extends OpMode
{
    public DcMotorEx shooter;
    double targetVelocity = 1550;
    double P = 300.0;
    double F = 15.2;
    boolean shooterIsP = false;
    double[] step_sizes = {10.0, 1.0, 0.1, 0.01, 0.001};
    int step_index = 1;
    public MHRobot robot = new MHRobot();

    @Override

    public void init() {
        robot.init(hardwareMap, MHRobot.team.RED, telemetry);
        robot.openGateN();
        robot.openGateP();
        shooter = robot.outtakeN;
        shooterIsP = false;
        shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shooter.setDirection(DcMotorSimple.Direction.REVERSE);
        PIDFCoefficients pidfCoef = new PIDFCoefficients(P, 0.0 ,0.0,F);
        shooter.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoef);
    }

    @Override
    public void loop() {


        if (gamepad1.yWasPressed())
            if(shooterIsP)
            {
                shooter = robot.outtakeN;
                shooterIsP = false;
            }
        else
            {
                shooter = robot.outtakeP;
                shooterIsP = true;
            }

        if(gamepad1.bWasPressed())
        {
            step_index = (step_index + 1) % step_sizes.length;
        }

        if (gamepad1.dpadLeftWasPressed())
        {
            F -= step_sizes[step_index];
        }
        if (gamepad1.dpadRightWasPressed())
        {
            F += step_sizes[step_index];
        }

        if (gamepad1.dpadUpWasPressed())
        {
            P += step_sizes[step_index];
        }
        if (gamepad1.dpadDownWasPressed())
        {
            P -= step_sizes[step_index];
        }

        PIDFCoefficients pidfCoef = new PIDFCoefficients(P, 0.0 ,0.0,F);
        shooter.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoef);
        if (gamepad1.right_trigger > 0.2) {
            shooter.setVelocity(targetVelocity);
        } else {
            shooter.setVelocity(0);
        }
        double curVelocity = shooter.getVelocity();
        double error = targetVelocity - curVelocity;

        telemetry.addData("Target Velocity: ", targetVelocity);
        telemetry.addData("Current Velocity: ", curVelocity);
        telemetry.addData("Error: ", error);
        telemetry.addData("Tuning P: ", "%4f (D-pad U/D)", P);
        telemetry.addData("Tuning F: ", "%4f (D-pad L/R)", F);
        telemetry.addData("Step Size: ", "%4f (B button)", step_sizes[step_index]);
        telemetry.addData("Shooter Is Pollen: ", shooterIsP);




    }
}
