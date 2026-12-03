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
    //TODO: These are PLACEHOLDER numbers because I don't know which ones to use. Will need field. Must be the start and endpoints of the path.
    //does the pose need to go into the method because it depends on how we start? I think so but will check later
    private final Pose startPose = p.of(58.22, 8.63, 0);
    private final Pose park = p.of(58.22, 30.6, 0);
    private Path hives() {
        return line(startPose, park).linear(startPose, park);
    }
    @Override
    public void runOpMode() throws InterruptedException {
        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);

        //computah, what team are we on
        robot.init(hardwareMap, MHRobot.team.NULL, telemetry);

        //TODO: Need to figure out what coords to use for line, go where to where?
        //parameters are startPose and park for line() and linear()


        //outtake on! yaey
        robot.runShooterAtVelocity(robot.outtakeP, 1500);
        robot.runShooterAtVelocity(robot.outtakeN, 1500);

        //wait ~5 secs so it doesn't on/off instantly
        //this feels too easy so it cant be right???? we used it last year, but I'm pretty sure its more complicated
        sleep(5000);

        //outtake off (will add later)
        robot.runShooterAtVelocity(robot.outtakeP, 0);
        robot.runShooterAtVelocity(robot.outtakeN, 0);

        //pedropathing to flowers probably to get nectars

        //intake and paddle
        robot.runIntake(1);

        //wait 5 secs to intake, maybe more?
        //sleep(5000);

        //turn off intake
        robot.stopIntake();

        //el fin
    }
}
