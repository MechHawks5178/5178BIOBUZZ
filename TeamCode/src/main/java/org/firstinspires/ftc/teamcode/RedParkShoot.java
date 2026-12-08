package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.MH.MHAuto;
import org.firstinspires.ftc.teamcode.MH.MHRobot;


@Autonomous( name = "RED shoot + park")
public class RedParkShoot extends MHAuto {
    @Override
    public void runOpMode() {
        runAuto(MHRobot.team.RED, true, false, false, false);
    }
}
