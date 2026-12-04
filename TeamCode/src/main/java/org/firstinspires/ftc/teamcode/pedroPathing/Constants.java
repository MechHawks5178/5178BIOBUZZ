package org.firstinspires.ftc.teamcode.pedroPathing;

import com.pedropathing.control.FilteredPIDFCoefficients;
import com.pedropathing.control.PIDFCoefficients;
import com.pedropathing.control.PredictiveBrakingCoefficients;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.FollowerConstants;
import com.pedropathing.ftc.FollowerBuilder;
import com.pedropathing.ftc.drivetrains.MecanumConstants;
import com.pedropathing.ftc.localization.Encoder;
import com.pedropathing.ftc.localization.constants.ThreeWheelConstants;
import com.pedropathing.paths.PathConstraints;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Constants {
    //10.16
    public static FollowerConstants followerConstants = new FollowerConstants()
            .mass(10.1)
            .headingPIDFCoefficients(new PIDFCoefficients(0.96,0,0,0.01))
            .translationalPIDFCoefficients(new PIDFCoefficients(0.15, 0, 0, 0.01))
            .drivePIDFCoefficients(new FilteredPIDFCoefficients(0.025,0,0.00001,0.6,0.01))
            .centripetalScaling(0)
            .predictiveBrakingCoefficients(new PredictiveBrakingCoefficients(0.1, 0.057038, 0.00220265))
            .forwardZeroPowerAcceleration(-38.779)
            .lateralZeroPowerAcceleration(105.489);

    public static ThreeWheelConstants localizerConstants = new ThreeWheelConstants()
            .forwardTicksToInches(0.001989)
            .strafeTicksToInches(0.001989)
            .turnTicksToInches(0.000971*2)
            .leftPodY(6.7)
            .rightPodY(-6.7)
            .strafePodX(2.15)
            .leftEncoder_HardwareMapName("frontLeftDrive")
            .rightEncoder_HardwareMapName("backLeftDrive")
            .strafeEncoder_HardwareMapName("backRightDrive")
            .leftEncoderDirection(Encoder.FORWARD)
            .rightEncoderDirection(Encoder.FORWARD)
            .strafeEncoderDirection(Encoder.REVERSE);

    public static MecanumConstants driveConstants = new MecanumConstants()
            .maxPower(1)

            .leftFrontMotorName("backRightDrive")
            .rightFrontMotorName("backLeftDrive")
            .leftRearMotorName("frontRightDrive")
            .rightRearMotorName("frontLeftDrive")

            .leftFrontMotorDirection(DcMotorSimple.Direction.REVERSE)
            .rightFrontMotorDirection(DcMotorSimple.Direction.FORWARD)
            .leftRearMotorDirection(DcMotorSimple.Direction.REVERSE)
            .rightRearMotorDirection(DcMotorSimple.Direction.FORWARD)

            .xVelocity(60.0)
            .yVelocity(38);


    public static PathConstraints pathConstraints = new PathConstraints(0.99, 100, 1, 1);

    public static Follower createFollower(HardwareMap hardwareMap) {
        return new FollowerBuilder(followerConstants, hardwareMap)
                .threeWheelLocalizer(localizerConstants)
                .pathConstraints(pathConstraints)
                .mecanumDrivetrain(driveConstants)
                .build();
    }
}
