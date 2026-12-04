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
    private ElapsedTime runtime = new ElapsedTime();

    public MHRobot robot = new MHRobot();
    //3 seems to equal 1 foot
    Pose startingPose = new Pose(60,9,Math.toRadians(0));
    Pose leavePose = new Pose(65,9,Math.toRadians(0));
    Pose humanPlayerPose = new Pose(61,9+24,Math.toRadians(270));
    Follower follower;
    boolean updateFollower = true;
    boolean shoot = false;
    boolean humanPlayer = false;
    int pathState = 0;
    Timer pathTimer, actionTimer, opmodeTimer;
    PathChain leavePath, humanPlayerPath;

    public void buildPaths() {
        leavePath = newPath(startingPose,leavePose);
        humanPlayerPath = newPath(leavePose, humanPlayerPose);
    }

    public void setBluePoints() {
        startingPose = reversePose(startingPose);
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
                if (humanPlayer) {
                    humanPlayerPath = newPath(follower.getPose(), humanPlayerPose);
                    follower.followPath(humanPlayerPath);
                }
                setPathState(pathState+1);
                break;

            case 3:
                if (follower.isBusy()) { break; }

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
                robot.limelight.latestTx) != 0) {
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

    public void runAuto(MHRobot.team t, boolean shootDuringAuto, boolean goToHumanPlayer) {
        shoot = shootDuringAuto;
        humanPlayer = goToHumanPlayer;
        pedroInit(t);
        waitForStart();
        opmodeTimer.resetTimer();
        while (opModeIsActive()) {
            if (updateFollower) { follower.update(); };
            robot.limelight.update();
            autoLoop();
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

