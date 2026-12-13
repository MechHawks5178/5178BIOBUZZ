package org.firstinspires.ftc.teamcode.MH;

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.BezierCurve;
import com.pedropathing.geometry.BezierLine;
import com.pedropathing.geometry.Curve;
import com.pedropathing.geometry.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.PathChain;
import com.pedropathing.util.Timer;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

import java.util.ArrayList;
import java.util.List;


@Disabled
@Autonomous( name = "Main Pedro 2")
//new Pose (0,0,0);//  new Pose (0,20,0);// // STRAFE TESTING POSES

public class MHAuto2 extends LinearOpMode {
    //todo: ftcsim
    private ElapsedTime runtime = new ElapsedTime();

    public MHRobot robot = new MHRobot();
    /*    +X (FWD)
           |
       +Y -+- -Y
           |
          -X     */
    // left is NEGATIVE turning
    // W 16 in, L 18 in
    // tile is 24 in
    int tileSize = 24;
    int robotWidth = 16;
    int robotLength = 18;

    Pose pStart = new Pose(0,0,Math.toRadians(0));
    Pose pShoot1 = new Pose(8,0,Math.toRadians(0));
    Pose pPreGarden = new Pose(-1,tileSize,Math.toRadians(-90)); //-1 because its not as wide as long
    Pose pGarden = new Pose(-1,tileSize*3 - robotLength,Math.toRadians(-90));
    Pose pShoot2 = new Pose(tileSize*5 - 2,tileSize - robotWidth,Math.toRadians(180));
    //need Flower2
    Pose pFlower2 = new Pose(tileSize*5 - 5,tileSize - robotWidth,Math.toRadians(-20));
    Pose pPark = new Pose(tileSize*3.5,tileSize*3-robotWidth,Math.toRadians(180));
    Pose pcGarden_Shoot2 = new Pose(tileSize*5,tileSize*1.5);


    //3 seems to equal 1 foot
    Follower follower;
    boolean updateFollower = true;
    int pathState = 0;
    Timer pathTimer, actionTimer, opmodeTimer;
    PathChain Start_Shoot1, Shoot1_Garden, Garden_Shoot2,Shoot2_Flower2;

    public void buildPaths() {

    }


    public void autoLoop() {
        switch (pathState) {
            case 0:
                setPathState(pathState + 1);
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
        follower.setStartingPose(pStart);

        pathTimer = new Timer();
        opmodeTimer = new Timer();
        opmodeTimer.resetTimer();
    }

    public void runAuto(MHRobot.team t) {
        pedroInit(t);
        waitForStart();
        opmodeTimer.resetTimer();
        while (opModeIsActive()) {
            if (updateFollower) { follower.update(); };
            robot.limelight.update();
            autoLoop();
            telemetry.addData("POSE",follower.getPose());
            telemetry.addData("pathState",pathState);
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

    public PathChain newLinearPath(Pose... poses) {
        if (poses.length < 2) {
            return null;
        }

        List<Path> pathsList = new ArrayList<Path>();
        for (int i = 0; i < poses.length-1; i++) {
            Path newPath = new Path(new BezierLine(poses[i],poses[i+1]));
            pathsList.add(newPath);
        }
        Path[] paths = new Path[pathsList.size()];
        pathsList.toArray(paths);

        return new PathChain(paths);
    }

    public PathChain newCurvedPath(Pose pose1, Pose pose2, Pose controlPose) {
        return follower.pathBuilder()
                .addPath(new BezierCurve(pose1, controlPose, pose2))
                .setLinearHeadingInterpolation(pose1.getHeading(),pose2.getHeading())
                .build();
    }
}

