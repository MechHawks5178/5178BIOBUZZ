package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.MH.MHAuto;
import org.firstinspires.ftc.teamcode.MH.MHRobot;


@Autonomous( name = "RED Leave")
public class RedLeave extends MHAuto {
    @Override
    public void runOpMode() {
        runAuto(MHRobot.team.RED, false, false, false, false);
    }
}
