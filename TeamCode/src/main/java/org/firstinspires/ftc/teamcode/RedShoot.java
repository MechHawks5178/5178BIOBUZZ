package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.MH.MHAuto1;
import org.firstinspires.ftc.teamcode.MH.MHRobot;


@Autonomous( name = "RED shoot, then stay in place")
public class RedShoot extends MHAuto1 {
    @Override
    public void runOpMode() {
        runAuto(MHRobot.team.RED, true, false, false, false);
    }
}
