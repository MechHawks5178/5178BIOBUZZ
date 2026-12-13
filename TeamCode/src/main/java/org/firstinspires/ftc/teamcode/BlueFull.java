package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.MH.MHAuto1;
import org.firstinspires.ftc.teamcode.MH.MHRobot;


@Autonomous( name = "BLUE FULL AUTO")
public class BlueFull extends MHAuto1 {
    @Override
    public void runOpMode() {
        runAuto(MHRobot.team.BLUE, true, true,false, true);
    }
}
