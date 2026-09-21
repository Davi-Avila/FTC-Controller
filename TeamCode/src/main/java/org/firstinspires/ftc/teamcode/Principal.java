package org.firstinspires.ftc.teamcode;

import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.BRAKE;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.teamcode.mecanismos.MotorDireito;
import org.firstinspires.ftc.teamcode.mecanismos.MotorEsquerdo;
import org.firstinspires.ftc.teamcode.mecanismos.MotorIntake;
import org.firstinspires.ftc.teamcode.mecanismos.MotorShooter;
import org.firstinspires.ftc.teamcode.mecanismos.ServoDireito;
import org.firstinspires.ftc.teamcode.mecanismos.ServoEsquerdo;

@TeleOp
public class Principal extends OpMode {

    private DcMotor leftDrive = null;
    private DcMotor rightDrive = null;
    private DcMotorEx launcher = null;
    private DcMotor intake = null;
    private CRServo leftIntakeServo = null;
    private CRServo rightIntakeServo = null;
    private CRServo windmillServo = null;

    public final int LAUNCHER_TARGET_VELOCITY = 1250;
    public final int LAUNCHER_MIN_VELOCITY = 1200;

    double leftPower;
    double rightPower;

    // Create a variable to set to the intake.
    double intakePower;

    @Override
    public void init() {
        leftDrive = hardwareMap.get(DcMotor.class, "motorEsquerdo");
        rightDrive = hardwareMap.get(DcMotor.class, "motorDireito");
        intake = hardwareMap.get(DcMotor.class, "motorIntake");
        launcher = hardwareMap.get(DcMotorEx.class, "motorShooter");
        windmillServo = hardwareMap.get(CRServo.class, "servoShooter");
        leftIntakeServo = hardwareMap.get(CRServo.class, "servoEsquerdo");
        rightIntakeServo = hardwareMap.get(CRServo.class, "servoDireito");

        leftDrive.setDirection(DcMotor.Direction.FORWARD);
        rightDrive.setDirection(DcMotor.Direction.REVERSE);

        /*
         * Setting zeroPowerBehavior to BRAKE enables a "brake mode". This causes the motor to
         * slow down much faster when it is coasting. This creates a much more controllable
         * drivetrain. As the robot stops much quicker.
         */
        leftDrive.setZeroPowerBehavior(BRAKE);
        rightDrive.setZeroPowerBehavior(BRAKE);
        intake.setZeroPowerBehavior(BRAKE);

        launcher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        launcher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(40, 0, 0, 12.5));

        /*
         * set Feeders to an initial value to initialize the servo controller
         */
        leftIntakeServo.setPower(0);
        rightIntakeServo.setPower(0);
        windmillServo.setPower(0);

        /*
         * Much like our drivetrain motors, we set the right intake servo to reverse so that both
         * servos work to pull elements into the intake.
         */
        rightIntakeServo.setDirection(DcMotorSimple.Direction.REVERSE);



    }

    @Override
    public void loop() {

        double motorSpeedF = -gamepad1.left_stick_x;
        double motorSpeedL = gamepad1.left_stick_y;

        if (gamepad1.dpad_up) {
            motorSpeedF = 1;
        }
        if (gamepad1.dpad_down) {
            motorSpeedF = -1;
        }
        if (gamepad1.dpad_left) {
            motorSpeedL = 1;
        }
        if (gamepad1.dpad_right) {
            motorSpeedL = -1;
        }

        //removivel
        motorSpeedF = Math.copySign(motorSpeedF * motorSpeedF, motorSpeedF);  //pega o sinal do segundo número e copia para o primeiro número
        motorSpeedL = Math.copySign(motorSpeedL * motorSpeedL, motorSpeedL);

        double motorEsquerdo = motorSpeedF - motorSpeedL;
        double motorDireito = -(motorSpeedF + motorSpeedL);

        double max = Math.max(1.0, Math.max(Math.abs(motorEsquerdo), Math.abs(motorDireito)));

        motorEsquerdo /= max;
        motorDireito /= max;


        motorEsquerdo *= 0.8;
        motorDireito *= 0.8;

        leftDrive.setPower(motorEsquerdo);
        rightDrive.setPower(motorDireito);


        //mover servos
        if (gamepad1.y) {
            rightIntakeServo.setPower(1);
            leftIntakeServo.setPower(1);
        } else {
            rightIntakeServo.setPower(0);
            leftIntakeServo.setPower(0);
        }


        //intake
        if (gamepad1.b) {
            intake.setPower(-1);
        } else {
            intake.setPower(0);
        }

        //shooter
        if (gamepad1.x) {
            launcher.setPower(-0.80);
            windmillServo.setPower(1);
        } else {
            launcher.setPower(0);
            windmillServo.setPower(0);
        }

        /*
        telemetry.addData("Rotações Motor Direito: ", motorD.getMotorRevs());
        telemetry.addData("Rotações Motor Esquerdo: ", motorE.getMotorRevs());

        //telemetry.addData("Y - ", motorSpeedF);
        //telemetry.addData("X - ", motorSpeedL);

        telemetry.addData("Velocidade Motor Direito: ", motorD);
        telemetry.addData("Velocidade Motor Esquerdo: ", motorE);

        telemetry.addData("Gatilho Direito: ", gamepad1.right_trigger);
        telemetry.addData("Gatilho Esquerdo: ", gamepad1.left_trigger);

        telemetry.addData("A - ", gamepad1.a);
        telemetry.addData("B - ", gamepad1.b);

         */
    }
}
