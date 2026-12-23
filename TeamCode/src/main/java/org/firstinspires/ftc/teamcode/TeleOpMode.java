package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.teamcode.MH.MHRobot;

@TeleOp(name="Main Mech Hawks TeleOp")
public class TeleOpMode extends LinearOpMode {

    public MHRobot robot = new MHRobot();

    @Override
    public void runOpMode() throws InterruptedException {

        //TODO : Make it so teleop users can select team
        robot.init(hardwareMap, MHRobot.team.RED, telemetry);
        //set drive speed at 0.5 initially
        robot.driveSpeed = 1f;

        while (!isStarted() && !isStopRequested()) {
            if (gamepad1.x) {
                robot.setTeam(MHRobot.team.BLUE);
                telemetry.addData("Team : ", "BLUE");
            }
            if (gamepad1.b) {
                robot.setTeam(MHRobot.team.RED);
                telemetry.addData("Team : ", "RED");
            }
            if (gamepad1.a) {
                robot.setTeam(MHRobot.team.NULL);
                telemetry.addData("Team : ", "NULL");
            }
            telemetry.addData("Pipeline",robot.limelight.pipeline);
            telemetry.update();
        }

        while (opModeIsActive()) {
            teleLoop();
        }
    }

    public boolean shooterButtonHeld() {
        return (gamepad2.right_trigger > 0.2 || gamepad2.left_trigger > 0.2);
    }
    public void teleLoop() {

        //right: back left
        //left: frontleft
        //strafe: back right
        //

        //save processing/battery if limelight not needed
        robot.limelight.update();
        telemetry.addData("TEMP", robot.limelight.TEMP);


        telemetry.addData("Latest Angle", robot.limelight.latestAimPointCorrectionAngle);
        telemetry.addData("Latest TX", robot.limelight.latestTx);
        telemetry.addData("Latest Distance", robot.limelight.latestAimPointDistance);
        telemetry.addData("Latest Target Speed", robot.limelight.maxTargetSpeed);
        telemetry.addData("Pipeline", robot.limelight.latestResult.getPipelineIndex());

        if (gamepad2.dpadLeftWasPressed()) {
            float pos = (float) robot.blocker.getPosition();
            robot.blocker.setPosition(pos - 0.05);
        }
        if (gamepad2.dpadRightWasPressed()) {
            float pos = (float) robot.blocker.getPosition();
            robot.blocker.setPosition(pos + 0.05);
        }
        telemetry.addData("blocker",robot.blocker.getPosition());
        //PLAYER 1 CONTROLS

        //movement: limelight circle if button, otherwise drive normal
        if (gamepad1.right_bumper && robot.limelight.latestAimPointCorrectionAngle != 0) {
            //NECTAR
            robot.limelightCircle(gamepad1.left_stick_x,gamepad1.left_stick_y,
                    robot.driveSpeed,0.1f, 1.5f,
                    robot.limelight.latestAimPointCorrectionAngle-2);

        } else if (gamepad1.left_bumper && robot.limelight.latestAimPointCorrectionAngle != 0) {
            //POLLEN
            robot.limelightCircle(gamepad1.left_stick_x,gamepad1.left_stick_y,
                    robot.driveSpeed,0.1f, 1.5f,
                    robot.limelight.latestAimPointCorrectionAngle+1.5f);

        } else if (gamepad1.a && robot.limelight.latestAimPointCorrectionAngle != 0) {

            robot.limelightCircle(gamepad1.left_stick_x,gamepad1.left_stick_y,
                    robot.driveSpeed,0.1f, 1.5f,
                    robot.limelight.latestAimPointCorrectionAngle);

        } else {
            robot.joystickPowerDrive(gamepad1, robot.driveSpeed);
        }

        //PLAYER 2 CONTROLS

        robot.intake.setPower(gamepad2.left_stick_y);
        if (Math.abs(gamepad2.left_stick_y) > 0.2) {
            robot.spinner.setPower(gamepad2.left_stick_y);
        } else {
            robot.spinner.setPower(0);
        }

        //close 0.4 open 0.55
        /*if (gamepad2.dpad_up)  { robot.openGateP(); } else {
            robot.closeGateP();
        }
        if (gamepad2.y)  { robot.openGateN(); } else {
            robot.closeGateN();
        }*/
        if (gamepad2.dpad_down)  { robot.pulseGateP(); } else {
            robot.resetPulseGateP();
        }
        if (gamepad2.a)  { robot.pulseGateN(); } else {
            robot.resetPulseGateN();
        }

        telemetry.addData("gateN Pos", robot.gateN.getPosition());
        telemetry.addData("gateP Pos", robot.gateP.getPosition());

        telemetry.addData("outtake P vel", robot.outtakeP.getVelocity());
        telemetry.addData("outtake N vel", robot.outtakeN.getVelocity());

        if (gamepad2.right_trigger > 0.2) {
            //robot.runShooterAtVelocity(robot.outtakeP, shootVelocity);
            //TODO : do the distance scaling thing
            robot.runShooterAtVelocity(robot.outtakeN, robot.shooterVelocityN);
        } else {
            robot.runShooterAtVelocity(robot.outtakeN, 0);
        }
        if (gamepad2.left_trigger > 0.2) {
            //robot.runShooterAtVelocity(robot.outtakeP, shootVelocity);
            //TODO : do the distance scaling thing
            robot.runShooterAtVelocity(robot.outtakeP, robot.shooterVelocityP);
        } else {
            robot.runShooterAtVelocity(robot.outtakeP, 0);
        }

        telemetry.update();
    }

}
