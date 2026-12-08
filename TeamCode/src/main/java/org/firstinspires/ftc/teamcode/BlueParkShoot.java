package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.MH.MHAuto;
import org.firstinspires.ftc.teamcode.MH.MHRobot;


@Autonomous( name = "BLUE shoot + park")
public class BlueParkShoot extends MHAuto {
    @Override
    public void runOpMode() {
        runAuto(MHRobot.team.BLUE, true, false, false, false);
    }
}
