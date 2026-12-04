package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.MH.MHAuto;
import org.firstinspires.ftc.teamcode.MH.MHRobot;


@Autonomous( name = "Leave")
public class Leave extends MHAuto {
    @Override
    public void runOpMode() {
        runAuto(MHRobot.team.BLUE, false, false);
    }
}
