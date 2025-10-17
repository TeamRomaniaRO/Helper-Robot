package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@com.qualcomm.robotcore.eventloop.opmode.TeleOp(name = "Helper Robot TeleOp", group = "TeleOp")
public class TeleOp extends OpMode {
    /**This is where you initialize motors and other needed hardware.
     * If you want to add your own, just decide on a name and add them instead of "exampleMotor"
     * You can add as many as you want, just
     */
    private double targetAngle = 0;///This is a variable we will later use in the function for calculating
    private DcMotor leftDriveMotor, rightDriveMotor/**, exampleMotor*/;

    private DcMotor intakeMotor, doorMotor;///Here we initialize auxiliary motors.

    private AnalogInput potentiometer;///Here we initialize sensors, in our case an Analog Input.

    /// This is all we need for the helper robot
    /// You are free to add any other motors or sensors that you might want to use.

    @Override
    public void init() {
        ///Here we initialize the robot: get their values from HardwareMap and give them settings
        ///Like ZeroPowerBehavior or RunMode
        leftDriveMotor = hardwareMap.get(DcMotor.class, "leftDriveMotor");///This name has to match the one on the
                                                                                    ///driver station or else you will have errors
        rightDriveMotor = hardwareMap.get(DcMotor.class, "leftDriveMotor");
        intakeMotor = hardwareMap.get(DcMotor.class, "intakeMotor");///you may have to reverse this as well
        doorMotor = hardwareMap.get(DcMotor.class, "doorMotor");
        potentiometer = hardwareMap.get(AnalogInput.class, "potentiometer");

        leftDriveMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);///FLOAT instead of BRAKE if you dont want the motor to stop instantly after setting its power to 0.
        rightDriveMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        doorMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        leftDriveMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        rightDriveMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        intakeMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        doorMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
//+ to open - to close
        leftDriveMotor.setDirection(DcMotorSimple.Direction.REVERSE);///You have to reverse one of the drive motors accordingly so they spin synchronized and in the same direction
        ///You can reverse the direction of any motor accordingly if you need to(if the door is given a closed position and it goes up nistead of closing down.
    }

    @Override
    public void loop() {
        double drive = -gamepad1.left_stick_y;  // forward/backward movement
        double turn  = gamepad1.right_stick_x;  // rotation, change x to y if you want Tank Drive
        ///Formula for arcade drive (same for Tank drive, the only difference are the inputs)
        double leftPower  = drive + turn;
        double rightPower = drive - turn;

        leftDriveMotor.setPower(leftPower);
        rightDriveMotor.setPower(rightPower);///Update the motor powers every loopK
        if(gamepad1.dpadUpWasPressed()){///open the door
            targetAngle = 135;
            intakeMotor.setPower(-1);///Automation to push out the biodiversity units out of both ends(door and intake)
        }
        if(gamepad1.dpadDownWasPressed()){///close the door
            targetAngle = 0;
        }
        if(gamepad1.cross){///activate intake
            intakeMotor.setPower(1);
        }
        moveToAngle(targetAngle, potentiometer, doorMotor);///call the method so it updates every loop iteration
    }
    ///This is a method which makes the shaft behave like a servo
    public void moveToAngle(double targetAngle, AnalogInput potentiometer, DcMotor motor) {
        double kP = 0.2;       // tune this
        double tolerance = 2.0;
        double minPower = 0.1;
        double maxPower = 0.6;

        // Read potentiometer
        double voltage = potentiometer.getVoltage();
        double currentAngle = (voltage / 3.3) * 270.0;

        double error = targetAngle - currentAngle;

        // If close enough, stop motor
        if (Math.abs(error) <= tolerance) {
            motor.setPower(0);
            return;
        }

        // Proportional control
        double power = kP * error;
        power = Math.copySign(Math.min(Math.max(Math.abs(power), minPower), maxPower), power);

        motor.setPower(power);
    }

}
