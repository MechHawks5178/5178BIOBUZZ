package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.MH.MHRobot;

@TeleOp(name="Main Mech Hawks TeleOp")
public class TeleOpMode extends LinearOpMode {
    float driveSpeed = 0.85f;
    int shootVelocity = 1600;

    public MHRobot robot = new MHRobot();

    @Override
    public void runOpMode() throws InterruptedException {

        //TODO : Make it so teleop users can select team
        robot.init(hardwareMap, MHRobot.team.NULL, telemetry);
        //set drive speed at 0.5 initially
        driveSpeed = 1f;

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
    public void teleLoop() {
        telemetry.addData("BL", robot.backLeftMotor.getVelocity());
        telemetry.addData("FL", robot.frontLeftMotor.getVelocity());
        telemetry.addData("BR", robot.backRightMotor.getVelocity());
        telemetry.addData("FR", robot.frontRightMotor.getVelocity());


        //save processing/battery if limelight not needed
        if (gamepad1.right_bumper || gamepad2.right_trigger > 0.2 || gamepad1.left_bumper || gamepad2.left_trigger > 0.2) {
            robot.limelight.update();
        }
        telemetry.addData("TEMP", robot.limelight.TEMP);

        telemetry.addData("Latest Angle", robot.limelight.latestAimPointCorrectionAngle);
        telemetry.addData("Latest Distance", robot.limelight.latestAimPointDistance);
        telemetry.addData("Latest Target Speed", robot.limelight.maxTargetSpeed);
        telemetry.addData("Pipeline", robot.limelight.pipeline);

        //PLAYER 1 CONTROLS

        //movement: limelight circle if button, otherwise drive normal
        if (gamepad1.right_bumper) {
            //NECTAR
            //we are replacing 'limelight target' with 'limelight circle' which allows non-rotational joystick movement
            //robot.limelight.target(robot, telemetry);
            robot.limelightCircle(gamepad1.left_stick_x,gamepad1.left_stick_y,driveSpeed,0.2f, 1.5f,-5f);
        } if (gamepad1.left_bumper) {
            //we are replacing 'limelight target' with 'limelight circle' which allows non-rotational joystick movement
            //robot.limelight.target(robot, telemetry);
            robot.limelightCircle(gamepad1.left_stick_x,gamepad1.left_stick_y,driveSpeed,0.2f, 1.5f,5f);
        } else {
            robot.joystickPowerDrive(gamepad1, driveSpeed);
        }

        //PLAYER 2 CONTROLS

        robot.intake.setPower(gamepad2.left_stick_y);

        if (gamepad2.dpadDownWasPressed())  { shootVelocity -= 50; }
        if (gamepad2.dpadUpWasPressed())  { shootVelocity += 50; }

        telemetry.addData("gateN Pos", robot.gateN.getPosition());
        telemetry.addData("gateP Pos", robot.gateP.getPosition());

        telemetry.addData("shootVelocity", shootVelocity);
        telemetry.addData("currentShooterVelocity", robot.outtakeP.getVelocity());

        if (gamepad2.right_trigger > 0.2) {
            //robot.runShooterAtVelocity(robot.outtakeP, shootVelocity);
            //TODO : do the distance scaling thing
            robot.runShooterAtVelocity(robot.outtakeN, shootVelocity - 50);//robot.getShooterVelocityFromDistance(robot.limelight.latestAimPointDistance));
        } else {
            robot.runShooterAtVelocity(robot.outtakeN, 0);
        }
        if (gamepad2.left_trigger > 0.2) {
            //robot.runShooterAtVelocity(robot.outtakeP, shootVelocity);
            //TODO : do the distance scaling thing
            robot.runShooterAtVelocity(robot.outtakeP, shootVelocity);//robot.getShooterVelocityFromDistance(robot.limelight.latestAimPointDistance));
        } else {
            robot.runShooterAtVelocity(robot.outtakeP, 0);
        }

        telemetry.update();
    }

}
