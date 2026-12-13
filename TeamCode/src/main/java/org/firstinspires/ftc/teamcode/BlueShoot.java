package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.MH.MHAuto1;
import org.firstinspires.ftc.teamcode.MH.MHRobot;


@Autonomous( name = "BLUE shoot, then stay in place")
public class BlueShoot extends MHAuto1 {
    @Override
    public void runOpMode() {
        runAuto(MHRobot.team.BLUE, true, false,false, false);
    }
}
