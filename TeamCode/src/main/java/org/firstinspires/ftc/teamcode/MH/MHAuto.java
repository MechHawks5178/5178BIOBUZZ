package org.firstinspires.ftc.teamcode.MH;


import static com.pedropathing.api.Paths.line;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.pedropathing.follower.Follower;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

//Looking at the robot with the ramp facing you, the odometry pods from left to right are 0, 1, and 2
@Autonomous(name="Mech Hawks Auto")
public class MHAuto extends LinearOpMode {
    public MHRobot robot = new MHRobot();
    private Follower follower;
    //PoseFactory can be degrees or radians, is currently degrees but we can change later
    private final PoseFactory p = PoseFactory.degrees();
    //important to note that startPosRed IS ALSO where we shoot for one side of the hives <3
    private final Pose startPosRed = p.of(58.22, 8.63, 0);
    private final Pose humanPlayerRed = p.of(3.85, 106.27, 0);
    private final Pose hive2Red = p.of(57.60, 105, 180);
    private final Pose flowerRed = p.of(46.14, 135.21, 0);
    private final Pose startPosBlue = p.of(82.70, 129.50, 0);
    private final Pose humanPlayerBlue = p.of(137.4, 33.46, 0);
    private final Pose hive2Blue = p.of(83.66, 33.77, 180);
    private final Pose flowerBlue = p.of(94.15, 6.43, 0);
    private Path toHumanPlayerRed() {
        return line(startPosRed, humanPlayerRed).linear(startPosRed, humanPlayerRed);
    }
    private Path toHivesRed() {
        return line(humanPlayerRed, hive2Red).linear(humanPlayerRed, hive2Red);
    }
    private Path toFlowerRed() {
        return line(hive2Red, flowerRed).linear(hive2Red, flowerRed);
    }
    private Path flowersToHivesRed(){
        return line(flowerRed, startPosRed).linear(flowerRed, startPosRed);
    }
    private Path toHumanPlayerBlue() {
        return line(startPosBlue, humanPlayerBlue).linear(startPosBlue, humanPlayerBlue);
    }
    private Path toHivesBlue() {
        return line(humanPlayerBlue, hive2Blue).linear(humanPlayerBlue, hive2Blue);
    }
    private Path toFlowerBlue(){
        return line(hive2Blue, flowerBlue).linear(hive2Blue, flowerBlue);
    }
    private Path flowersToHivesBlue(){
        return line(flowerBlue, startPosBlue).linear(flowerBlue, startPosBlue);
    }


    @Override
    public void runOpMode() throws InterruptedException {
        follower = Constants.create(hardwareMap);
        follower.setPose(startPosRed);

        //computah, what team are we on
        robot.init(hardwareMap, MHRobot.team.NULL, telemetry);
        if(robot.getTeam() == MHRobot.team.RED) {

            //outtake on! yaey
            robot.runShooterAtVelocity(robot.outtakeP, 1500);
            robot.runShooterAtVelocity(robot.outtakeN, 1500);

            //wait ~5 secs so it doesn't on/off instantly
            //this feels too easy so it cant be right???? we used it last year, but I'm pretty sure its more complicated
            sleep(5000);

            //outtake off
            robot.runShooterAtVelocity(robot.outtakeP, 0);
            robot.runShooterAtVelocity(robot.outtakeN, 0);

            //pedroPathing to human player zone
            toHumanPlayerRed();

            //intake human player ballz
            robot.runIntake(1);

            //wait 5 secs to intake, maybe more?
            sleep(5000);

            //turn off intake
            robot.stopIntake();

            //back to hives to shoot
            toHivesRed();

            //outtake on! yaey
            robot.runShooterAtVelocity(robot.outtakeP, 1500);
            robot.runShooterAtVelocity(robot.outtakeN, 1500);

            //wait ~5 secs so it doesn't on/off instantly
            sleep(5000);

            //outtake off
            robot.runShooterAtVelocity(robot.outtakeP, 0);
            robot.runShooterAtVelocity(robot.outtakeN, 0);

            //go to flower
            toFlowerRed();

            //intake
            robot.runIntake(1);

            //wait ~5 secs
            sleep(5000);

            //intake off
            robot.stopIntake();

            //go to hives
            flowersToHivesRed();

            //outtake on, only pollen bc we went to flowers
            robot.runShooterAtVelocity(robot.outtakeP, 1500);

            //wait 5ish secs for outtake
            sleep(5000);

            //outtake off
            robot.runShooterAtVelocity(robot.outtakeN, 0);

            //el fin

        } else if (robot.getTeam() == MHRobot.team.BLUE){
            //outtake on! yaey
            robot.runShooterAtVelocity(robot.outtakeP, 1500);
            robot.runShooterAtVelocity(robot.outtakeN, 1500);

            //wait ~5 secs so it doesn't on/off instantly
            sleep(5000);

            //outtake off
            robot.runShooterAtVelocity(robot.outtakeP, 0);
            robot.runShooterAtVelocity(robot.outtakeN, 0);

            //pedroPathing to human player zone
            toHumanPlayerBlue();

            //intake human player ballz
            robot.runIntake(1);

            //wait 5 secs to intake, maybe more?
            sleep(5000);

            //turn off intake
            robot.stopIntake();

            //back to hives to shoot
            toHivesBlue();

            //outtake on! yaey
            robot.runShooterAtVelocity(robot.outtakeP, 1500);
            robot.runShooterAtVelocity(robot.outtakeN, 1500);

            //wait ~5 secs so it doesn't on/off instantly
            sleep(5000);

            //outtake off
            robot.runShooterAtVelocity(robot.outtakeP, 0);
            robot.runShooterAtVelocity(robot.outtakeN, 0);

            //go to flower
            toFlowerBlue();

            //intake
            robot.runIntake(1);

            //wait ~5 secs
            sleep(5000);

            //intake off
            robot.stopIntake();

            //go to hives
            flowersToHivesBlue();

            //outtake on, only pollen bc we went to flowers
            robot.runShooterAtVelocity(robot.outtakeP, 1500);

            //wait 5ish secs for outtake
            sleep(5000);

            //outtake off
            robot.runShooterAtVelocity(robot.outtakeN, 0);

            //el fin


        }
    }
}
