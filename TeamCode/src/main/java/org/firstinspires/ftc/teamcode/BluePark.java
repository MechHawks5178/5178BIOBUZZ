package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.MH.MHAuto1;
import org.firstinspires.ftc.teamcode.MH.MHRobot;


@Autonomous( name = "BLUE Park (forward 10in)")
public class BluePark extends MHAuto1 {
    @Override
    public void runOpMode() {
        runAuto(MHRobot.team.BLUE, false, false, true, false);
    }
}
