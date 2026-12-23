package org.firstinspires.ftc.teamcode.MH;

import static org.firstinspires.ftc.teamcode.MH.MHUtils.map;

import static java.lang.Thread.sleep;

import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.robotcore.external.Telemetry;

import com.pedropathing.util.Timer;

public class MHRobot {
    public enum team {
        BLUE,
        RED,
        NULL
    }
    int pulseGateOpenTime = 200;
    public float driveSpeed = 0.85f;
    public team robotTeam = team.NULL;

    VoltageSensor voltageSensor;
    public float voltage;
    //public DcMotorEx intake;
    public DcMotorEx intake;
    public DcMotor backRightMotor;
    public DcMotor backLeftMotor;
    public DcMotor frontRightMotor;
    public DcMotor frontLeftMotor;
    public DcMotorEx outtakeN;
    public DcMotorEx outtakeP;
    public Servo gateN;
    public Servo gateP;
    public Servo blocker;
    Timer pulseGateCounterP;
    Timer pulseGateCounterN;
    public int shooterVelocityP = 1560;
    public int shooterVelocityN = 1555;
    //011309 - NICKS TABLET
    boolean pulseOpenGateP = true;
    boolean pulseOpenGateN = true;
    public float blockerclosed = 0.1f;
    public DcMotor spinner;
    public Servo LED;
    public MHLimeLight limelight = new MHLimeLight();
    public MHImu imu = new MHImu();
    public int limelightToShooterNDistance = 5;
    public int limelightToShooterPDistance = -3;

    Telemetry telemetry;

    public void init(HardwareMap hardwareMap, MHRobot.team t, Telemetry tel)
    {
        telemetry = tel;
        voltageSensor = hardwareMap.get(VoltageSensor.class, "Control Hub");

        backRightMotor = hardwareMap.get(DcMotor.class,"backRightDrive");
        backRightMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backRightMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        backLeftMotor = hardwareMap.get(DcMotor.class,"backLeftDrive");
        backLeftMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backLeftMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        frontRightMotor = hardwareMap.get(DcMotor.class,"frontRightDrive");
        frontRightMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        frontRightMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        frontLeftMotor = hardwareMap.get(DcMotor.class,"frontLeftDrive");
        frontLeftMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        frontLeftMotor.setDirection(DcMotorSimple.Direction.REVERSE);

        backLeftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontLeftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        //intake = hardwareMap.get(DcMotorEx.class, "intake");
        //intake.setDirection(DcMotorEx.Direction.FORWARD);
        intake = hardwareMap.get(DcMotorEx.class, "intake");
        //intake.setDirection(DcMotorEx.Direction.REVERSE);

        outtakeN = hardwareMap.get(DcMotorEx.class, "outtakeN");
        outtakeN.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        outtakeN.setDirection(DcMotorSimple.Direction.REVERSE);
        outtakeN.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        outtakeP = hardwareMap.get(DcMotorEx.class, "outtakeP");
        outtakeP.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        outtakeP.setDirection(DcMotorSimple.Direction.FORWARD);
        outtakeP.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        gateN = hardwareMap.get(Servo.class, "gateN");
        gateP = hardwareMap.get(Servo.class, "gateP");
        blocker = hardwareMap.get(Servo.class, "blocker");

        blocker.setPosition(blockerclosed);

        LED = hardwareMap.get(Servo.class, "light");

        spinner = hardwareMap.get(DcMotor.class, "spinner");
        spinner.setDirection(DcMotorSimple.Direction.FORWARD);

        //TODO : CHANGE THIS ANGLE AND HEIGHT WHEN LIMELIGHT IS MOVED
        limelight.init(hardwareMap.get(Limelight3A.class, "limelight"), telemetry,30, 13.5f);
        setTeam(t);

        imu.init(hardwareMap.get(IMU.class, "imu"), imu.getConfig1());

        closeGateN();
        closeGateP();

    }

    public void reverseMotor(DcMotor motor) {
        if (motor.getDirection() == DcMotorSimple.Direction.FORWARD) {
            motor.setDirection(DcMotorSimple.Direction.REVERSE);
        } else {
            motor.setDirection(DcMotorSimple.Direction.FORWARD);
        }
    }

    public void joystickPowerDrive(Gamepad gamepad, float speed) {
        powerDriveFromJoysticks(gamepad.left_stick_x, gamepad.left_stick_y, gamepad.right_stick_x, speed);
    }

    public void refreshVoltage() {
        voltage = (float) voltageSensor.getVoltage();
    }
    public void powerDriveFromJoysticks(float left_stick_x,
                                        float left_stick_y,
                                        float right_stick_x,
                                        float speed) {
        setAllMotorModes(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        setAllMotorZeroPowerBehaviours(DcMotor.ZeroPowerBehavior.BRAKE);

        float pwr = -speed * (left_stick_x - left_stick_y + right_stick_x);
        backRightMotor.setPower( Math.signum(pwr) * Math.min(Math.abs(pwr),1));
        pwr = -speed * (left_stick_x + left_stick_y + right_stick_x);
        backLeftMotor.setPower(  Math.signum(pwr) * Math.min(Math.abs(pwr),1));
        pwr =  speed * (-left_stick_x - left_stick_y + right_stick_x);
        frontRightMotor.setPower( Math.signum(pwr) * Math.min(Math.abs(pwr),1));
        pwr = speed * (-left_stick_x + left_stick_y + right_stick_x);
        frontLeftMotor.setPower(  Math.signum(pwr) * Math.min(Math.abs(pwr),1));

    }
    public void runBothShooters() {
        runShooterAtVelocity(outtakeP, shooterVelocityP);
        runShooterAtVelocity(outtakeN, shooterVelocityN);
    }

    public void pulseGateN() {
        if ((pulseGateCounterN.getElapsedTime() > pulseGateOpenTime && !pulseOpenGateN) || (pulseGateCounterN.getElapsedTime() > pulseGateOpenTime && outtakeN.getVelocity() >= shooterVelocityN && pulseOpenGateN)) {
            if (pulseOpenGateN) {
                openGateN();
            } else {
                closeGateN();
            }
            pulseOpenGateN = !pulseOpenGateN;
            pulseGateCounterN.resetTimer();
        }
    }
    public void resetPulseGateN() {
        pulseGateCounterN = new Timer();
        pulseGateCounterN.resetTimer();
        closeGateN();
    }
    public void openGateN() {
        gateN.setPosition(0.85);
    }
    public void closeGateN() {
        gateN.setPosition(1);
    }
    public void pulseGateP() {
        if ((pulseGateCounterP.getElapsedTime() > pulseGateOpenTime && !pulseOpenGateP) || (pulseGateCounterP.getElapsedTime() > pulseGateOpenTime && outtakeP.getVelocity() >= shooterVelocityP && pulseOpenGateP)) {
            if (pulseOpenGateP) {
                openGateP();
            } else {
                closeGateP();
            }
            pulseOpenGateP = !pulseOpenGateP;
            pulseGateCounterP.resetTimer();
        }
    }
    public void resetPulseGateP() {
        pulseGateCounterP = new Timer();
        pulseGateCounterP.resetTimer();
        closeGateP();
    }
    public void openGateP() {
        gateP.setPosition(0.825);
    }
    public void closeGateP() {
        gateP.setPosition(0.55);
    }
    public int getShooterPVelocityFromDistance(float distance) {
        return shooterVelocityP;
    }
    public int getShooterNVelocityFromDistance(float distance) {
        return shooterVelocityN;
    }

    public void runShooterAtVelocity(DcMotorEx shooter, int velocity) {
        float F =  (float) (-449.47321*Math.pow(velocity,-0.619854f)+48.96472-(2.35*voltage));

        //p used to be 300 - test!!
        PIDFCoefficients coefficients = new PIDFCoefficients(300, 0.0 ,0.005,15.2);
        shooter.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, coefficients);
        shooter.setVelocity(velocity);
    }

    public void runIntake(float power) {intake.setPower(power);}

    public void stopIntake() {intake.setPower(0);}


    public void unload() throws InterruptedException {
        runShooterAtVelocity(outtakeP, getShooterPVelocityFromDistance(0));
        runShooterAtVelocity(outtakeN, getShooterNVelocityFromDistance(0));
        sleepMS(1500);
        runIntake(1);
        openGateP();
        openGateN();
        sleepMS(10000);
        closeGateP();
        closeGateN();
        runShooterAtVelocity(outtakeP,0);
        runShooterAtVelocity(outtakeN,0);

    }
    public void sleepMS(int ms) throws InterruptedException {
        Thread.sleep(ms);
    }
    public void setTeam(MHRobot.team t) {
        robotTeam = t;
        if (t == team.RED) {
            limelight.setPipeline(4);
            LED.setPosition(0.28);
        }
        if (t == team.BLUE) {
            limelight.setPipeline(5);
            LED.setPosition(0.6);
        }
        if (t == team.NULL) {
            limelight.setPipeline(6);
            LED.setPosition(1);
        }
    }

    public team getTeam() {
        return robotTeam;
    }

    public void setAllMotorPowers(double power) {
        backRightMotor.setPower(power);
        backLeftMotor.setPower(power);
        frontRightMotor.setPower(power);
        frontLeftMotor.setPower(power);
    }

    public void setAllMotorModes(DcMotor.RunMode e) {
        backRightMotor.setMode(e);
        backLeftMotor.setMode(e);
        frontRightMotor.setMode(e);
        frontLeftMotor.setMode(e);
    }
    public void setAllMotorZeroPowerBehaviours(DcMotor.ZeroPowerBehavior behaviour) {
        backRightMotor.setZeroPowerBehavior(behaviour);
        backLeftMotor.setZeroPowerBehavior(behaviour);
        frontRightMotor.setZeroPowerBehavior(behaviour);
        frontLeftMotor.setZeroPowerBehavior(behaviour);
    }

    public float limelightCircle(float leftStickX, float leftStickY,
                                float speed, float rightStickTolerance,
                                float angleTolerance, float correctionAngle) {

        setAllMotorZeroPowerBehaviours(DcMotor.ZeroPowerBehavior.FLOAT);
        if (speed > limelight.maxTargetSpeed) {
            speed = limelight.maxTargetSpeed;
        }
        if (correctionAngle == 0) {
            return -1;
        }

        float rightStickXFromTx = 1;

        rightStickXFromTx *= Math.abs(map(0f, 1, 0, 37,
                Math.abs(correctionAngle)));
        if (Math.abs(rightStickXFromTx) < rightStickTolerance) {
            rightStickXFromTx = 0;
            if (Math.abs(correctionAngle) > angleTolerance) {
                rightStickXFromTx = 0.12f;
            }
            if (rightStickXFromTx == 0) {
                setAllMotorZeroPowerBehaviours(DcMotor.ZeroPowerBehavior.BRAKE);
            }
        }

        rightStickXFromTx *= Math.signum(correctionAngle);
        telemetry.addData("rightStickXFromTx",rightStickXFromTx);
        powerDriveFromJoysticks(leftStickX, leftStickY, rightStickXFromTx, speed);
        return rightStickXFromTx;
    }

}
