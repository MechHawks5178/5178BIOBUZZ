package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.MH.MHAuto;
import org.firstinspires.ftc.teamcode.MH.MHRobot;


@Autonomous( name = "BLUE shoot + human player")
public class BlueShootHuman extends MHAuto {
    @Override
    public void runOpMode() {
        runAuto(MHRobot.team.BLUE, true, true);
    }
}
