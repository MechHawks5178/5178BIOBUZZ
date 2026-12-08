package org.firstinspires.ftc.teamcode.MH;

import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static org.firstinspires.ftc.teamcode.pedroPathing.Tuning.follower;

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.BezierLine;
import com.pedropathing.geometry.Pose;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.paths.PathChain;
import com.pedropathing.util.Timer;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedroPathing.Constants;


@Disabled
@Autonomous( name = "Main Pedro")
//new Pose (0,0,0);//  new Pose (0,20,0);// // STRAFE TESTING POSES

public class MHAuto extends LinearOpMode {
    //todo: ftcsim
    private ElapsedTime runtime = new ElapsedTime();

    public MHRobot robot = new MHRobot();
    //3 seems to equal 1 foot
    Pose startingPose = new Pose(60,9,Math.toRadians(0));
    Pose leavePose = new Pose(65,9,Math.toRadians(0));
    Pose park10InchesPose = new Pose(70,9,Math.toRadians(0));
    Pose gardenPose = new Pose(57,9+43,Math.toRadians(-90));
    Pose preParkPose = new Pose(59+48,9+36,Math.toRadians(0));
    Pose parkPose = new Pose(60+48+38,9+52,Math.toRadians(0));
    Pose parkOtherSidePose = new Pose(60+18,9-52,Math.toRadians(0));
    Pose preGardenPose = new Pose(57,9+24,Math.toRadians(-90));
    Pose preParkLeavePose = new Pose(60+30, 9+24, Math.toRadians(0));
    Follower follower;
    boolean updateFollower = true;
    boolean shoot = false;
    boolean parkInsteadOfShooting;
    boolean goToGarden = false;
    int pathState = 0;
    Timer pathTimer, actionTimer, opmodeTimer;
    PathChain leavePath, gardenPath, preGardenPath, park10Inches, preParkGardenPath,preParkLeavePath,parkPath, parkOtherSidePath;

    public void buildPaths() {
        leavePath = newPath(startingPose,leavePose);
        preParkGardenPath = follower.pathBuilder()
                        .addPath(new BezierLine(gardenPose,preParkPose))
                        .addPath(new BezierLine(preParkPose,parkPose))
                        .setLinearHeadingInterpolation(gardenPose.getHeading(),parkPose.getHeading())
                        .build();
        preParkLeavePath = follower.pathBuilder()
                    .addPath(new BezierLine(leavePose,preParkLeavePose))
                    .addPath(new BezierLine(preParkLeavePose,preParkPose))
                    .setLinearHeadingInterpolation(leavePose.getHeading(),preParkPose.getHeading())
                    .build();
        parkPath = newPath(preParkPose, parkPose);
        gardenPath = newPath(preGardenPose, gardenPose);
        preGardenPath = newPath(leavePose, preGardenPose);
        park10Inches = newPath(startingPose, park10InchesPose);
        parkOtherSidePath = newPath(leavePose, parkOtherSidePose);
    }

    public void setBluePoints() {
        startingPose = reversePose(startingPose);
    }

    public void fuckassAutoLoop() {
        switch (pathState) {
            case 0:
                if (shoot) {
                    robot.runShooterAtVelocity(robot.outtakeP, robot.getShooterPVelocityFromDistance(0));
                    robot.runShooterAtVelocity(robot.outtakeN, robot.getShooterNVelocityFromDistance(0));
                }
                sleep(15000);
                follower.followPath(leavePath);
                setPathState(pathState + 1);
                break;
            case 1:
                if (follower.isBusy()) {break;}
                if (shoot) {
                    shoot();
                }
                setPathState(pathState+1);
                break;
            case 2:
                if (follower.isBusy()) {break;}
                follower.followPath(parkOtherSidePath);
                setPathState(pathState+1);
                break;
        }
    }

    public void autoLoopMove10Inches() {
        switch (pathState) {
            case 0:
                follower.followPath(park10Inches);
                setPathState(pathState + 1);
                break;
            case 1:
                if (follower.isBusy()) {break;}

                break;
        }
    }

    public void autoLoop() {
        switch (pathState) {
            case 0:
                if (shoot) {
                    robot.runShooterAtVelocity(robot.outtakeP, robot.getShooterPVelocityFromDistance(0));
                    robot.runShooterAtVelocity(robot.outtakeN, robot.getShooterNVelocityFromDistance(0));
                }
                follower.followPath(leavePath);
                setPathState(pathState + 1);
                break;
            case 1:
                if (follower.isBusy()) { break; }
                if (shoot) {
                    shoot();
                }
                setPathState(pathState+1);
                break;

            case 2:
                if (follower.isBusy()) { break; }
                if (goToGarden) {
                    robot.runIntake(-1);
                    robot.spinner.setPower(-1);
                    preGardenPath = newPath(follower.getPose(), preGardenPose);
                    follower.followPath(preGardenPath);
                }
                setPathState(pathState+1);
                break;

            case 3:
                if (follower.isBusy()) { break; }
                if (goToGarden) {
                    follower.followPath(gardenPath);
                    setPathState(pathState + 1);
                }
                break;

            case 4:
                if (follower.isBusy()) { break; }
                sleep(500);

                robot.runIntake(0);
                robot.spinner.setPower(0);

                if (goToGarden) {
                    follower.followPath(preParkGardenPath);
                } else {
                    preParkLeavePath = follower.pathBuilder()
                            .addPath(new BezierLine(follower.getPose(),preParkLeavePose))
                            .addPath(new BezierLine(preParkLeavePose,preParkPose))
                            .addPath(new BezierLine(preParkPose,parkPose))
                            .setLinearHeadingInterpolation(follower.getPose().getHeading(),preParkPose.getHeading())
                            .build();
                    follower.followPath(preParkLeavePath);
                }

                break;

            case 5:
                if (follower.isBusy()) { break; }
                follower.followPath(parkPath);
                break;
        }
    }

    public void shoot() {
        robot.setAllMotorPowers(0);
        updateFollower = true;
        robot.reverseMotor(robot.frontLeftMotor);
        robot.reverseMotor(robot.backRightMotor);
        while (robot.limelightCircle(0,0,
                0.75f,0.1f,1.5f,
                robot.limelight.latestTx) != 0 && pathTimer.getElapsedTimeSeconds() < 3) {
            robot.limelight.update();
        }
        robot.reverseMotor(robot.frontLeftMotor);
        robot.reverseMotor(robot.backRightMotor);
        robot.setAllMotorPowers(0);
        robot.openGateP();
        robot.openGateN();
        robot.runIntake(-1);
        sleep(3000);
        robot.runShooterAtVelocity(robot.outtakeP, 0);
        robot.runShooterAtVelocity(robot.outtakeN, 0);
        robot.closeGateN();
        robot.closeGateP();
        robot.runIntake(0);
    }

    public void setPathState(int pState) {
        pathState = pState;
        pathTimer.resetTimer();
        updateFollower = true;
    }



    public void pedroInit(MHRobot.team t) {
        robot.init(hardwareMap, t, telemetry);
        follower = Constants.createFollower(hardwareMap);
        /*if (t == MHRobot.team.BLUE) {
            setBluePoints();
        }*/
        buildPaths();
        follower.setStartingPose(startingPose);

        pathTimer = new Timer();
        opmodeTimer = new Timer();
        opmodeTimer.resetTimer();
    }

    public void runAuto(MHRobot.team t, boolean shootDuringAuto, boolean garden, boolean parkInstead, boolean thing) {
        parkInsteadOfShooting = parkInstead;
        shoot = shootDuringAuto;
        goToGarden = garden;
        pedroInit(t);
        waitForStart();
        opmodeTimer.resetTimer();
        while (opModeIsActive()) {
            if (updateFollower) { follower.update(); };
            robot.limelight.update();
            if (parkInsteadOfShooting) {
                autoLoopMove10Inches();
            } else if (thing) {
                fuckassAutoLoop();
            } else {
                autoLoop();
            }
            telemetry.addData("POSE",follower.getPose());
            telemetry.addData("pathState",pathState);
            telemetry.addData("TEMP",robot.limelight.TEMP);
            telemetry.update();
        }
    }


    @Override
    public void runOpMode() {
        //NOTHING BECAUSE THIS IS A TEMPLATE THINGY
    }
    public Pose reversePose(Pose pose) {
        return new Pose(144-pose.getX(),pose.getY(),Math.toRadians(180) - pose.getHeading());
    }

    public PathChain newPath(Pose from, Pose to) {
        return follower.pathBuilder()
                .addPath(new BezierLine(from,to))
                .setLinearHeadingInterpolation(from.getHeading(),to.getHeading())
                .build();
    }
}

