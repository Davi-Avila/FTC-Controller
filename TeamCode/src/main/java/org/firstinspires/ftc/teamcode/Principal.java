package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.teamcode.mecanismos.MotorDireito;
import org.firstinspires.ftc.teamcode.mecanismos.MotorEsquerdo;
import org.firstinspires.ftc.teamcode.mecanismos.MotorIntake;
import org.firstinspires.ftc.teamcode.mecanismos.MotorShooter;
import org.firstinspires.ftc.teamcode.mecanismos.ServoDireito;
import org.firstinspires.ftc.teamcode.mecanismos.ServoEsquerdo;

@TeleOp
public class Principal extends OpMode {

    ServoDireito servoD = new ServoDireito();
    ServoEsquerdo servoE = new ServoEsquerdo();
    MotorDireito motorD = new MotorDireito();
    MotorEsquerdo motorE = new MotorEsquerdo();
    MotorIntake motorI = new MotorIntake();
    MotorShooter motorS = new MotorShooter();
    private CRServo servoS = null;

    @Override
    public void init() {
        motorD.init(hardwareMap);
        motorE.init(hardwareMap);
        motorI.init(hardwareMap);
        motorS.init(hardwareMap);
        servoD.init(hardwareMap);
        servoE.init(hardwareMap);
        servoS = hardwareMap.get(CRServo.class, "servoShooter");

        servoS.setPower(0);
        servoS.setDirection(DcMotorSimple.Direction.REVERSE);

    }

    @Override
    public void loop() {

        double motorSpeedF = -gamepad1.left_stick_y;
        double motorSpeedL = -gamepad1.left_stick_x;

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

        motorE.setMotorSpeed(motorEsquerdo);
        motorD.setMotorSpeed(motorDireito);


        //mover servos
        if (gamepad1.y) {
            servoD.setServoPos(1);
            servoE.setServoPos(0);
        } else {
            servoD.setServoPos(0);
            servoE.setServoPos(1);
        }


        //intake
        if (gamepad1.a) {
            motorI.setMotorSpeed(1);
        } else {
            motorI.setMotorSpeed(0);
        }
        if (gamepad1.b) {
            motorI.setMotorSpeed(-1);
        } else {
            motorI.setMotorSpeed(0);
        }

        //shooter
        if (gamepad1.x) {
            motorS.setMotorSpeed(-0.80);
            servoS.setPower(1);
        } else {
            motorS.setMotorSpeed(0);
            servoS.setPower(0);
        }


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
    }
}
