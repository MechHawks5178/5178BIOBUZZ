package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.MH.MHAuto1;
import org.firstinspires.ftc.teamcode.MH.MHRobot;


@Autonomous( name = "RED Park (forward 10in)")
public class RedPark extends MHAuto1 {
    @Override
    public void runOpMode() {
        runAuto(MHRobot.team.RED, false, false, true, false);
    }
}
