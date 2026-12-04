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
    //does the pose need to go into the method because it depends on how we start? I think so but will check later
    private final Pose startPosRed = p.of(58.22, 8.63, 0);
    private final Pose humanPlayerRed = p.of(10.52, 9.51, 0);
    private final Pose startPosBlue = p.of(82.70, 129.50, 0);
    private final Pose humanPlayerBlue = p.of(131.99, 129.50, 0);
    private Path toHumanPlayerRed() {
        return line(startPosRed, humanPlayerRed).linear(startPosRed, humanPlayerRed);
    }
    private Path toHivesRed() {
        return line(humanPlayerRed, startPosRed).linear(humanPlayerRed, startPosRed);
    }
    private Path toHumanPlayerBlue() {
        return line(startPosBlue, humanPlayerBlue).linear(startPosBlue, humanPlayerBlue);
    }
    private Path toHivesBlue() {
        return line(humanPlayerBlue, startPosBlue).linear(humanPlayerBlue, startPosBlue);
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

            //pedropathing to flowers probably to get nectars

            //intake and paddle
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

            //el fin

        } else if (robot.getTeam() == MHRobot.team.BLUE){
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
            toHumanPlayerBlue();

            //pedropathing to flowers probably to get nectars

            //intake and paddle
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

            //el fin


        }
    }
}
