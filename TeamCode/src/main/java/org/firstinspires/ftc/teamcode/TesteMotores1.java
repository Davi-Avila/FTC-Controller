package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.mecanismos.MotorDireito;
import org.firstinspires.ftc.teamcode.mecanismos.MotorEsquerdo;
import org.firstinspires.ftc.teamcode.mecanismos.MotorIntake;
import org.firstinspires.ftc.teamcode.mecanismos.ServoDireito;
import org.firstinspires.ftc.teamcode.mecanismos.ServoEsquerdo;

@TeleOp
public class TesteMotores1 extends OpMode {

    ServoDireito servoD = new ServoDireito();
    ServoEsquerdo servoE = new ServoEsquerdo();
    MotorDireito motorD = new MotorDireito();
    MotorEsquerdo motorE = new MotorEsquerdo();
    MotorIntake motorI = new MotorIntake();

    @Override
    public void init() {
    motorD.init(hardwareMap);
    motorE.init(hardwareMap);
    motorI.init(hardwareMap);
    servoD.init(hardwareMap);
    servoE.init(hardwareMap);
    }

    @Override
    public void loop() {

    double motorSpeedF = -gamepad1.left_stick_y;
    double motorSpeedL = -gamepad1.left_stick_x;

    if(gamepad1.dpad_up){
        motorSpeedF = -1;
    }
    if(gamepad1.dpad_down){
        motorSpeedF = 1;
    }
    if(gamepad1.dpad_left){
        motorSpeedL = -1;
    }
    if(gamepad1.dpad_right){
        motorSpeedL = 1;
    }

    motorSpeedF = Math.copySign(motorSpeedF * motorSpeedF, motorSpeedF);  //pega o sinal do segundo número e copia para o primeiro número
    motorSpeedL = Math.copySign(motorSpeedL * motorSpeedL, motorSpeedL);

    double motorEsquerdo = motorSpeedF - motorSpeedL;
    double motorDireito = -(motorSpeedF + motorSpeedL);

    double max = Math.max(1.0, Math.max(Math.abs(motorEsquerdo), Math.abs(motorDireito)));

    motorEsquerdo /= max;
    motorDireito /= max;

    //teste D-Pad
        /*
        if(gamepad1.dpad_down || gamepad1.dpad_up || gamepad1.dpad_left || gamepad1.dpad_right){
            if(gamepad1.dpad_up && gamepad1.dpad_right){
                motorEsquerdo = -1;
                motorDireito = 0.5;
            }
            else if(gamepad1.dpad_up && gamepad1.dpad_left){
                motorEsquerdo = -0.5;
                motorDireito = 1;
            }
            else if(gamepad1.dpad_down && gamepad1.dpad_right){
                motorEsquerdo = 1;
                motorDireito = -0.5;
            }
            else if(gamepad1.dpad_down && gamepad1.dpad_left){
                motorEsquerdo = 0.5;
                motorDireito = -1;
            }
            else if(gamepad1.dpad_up){
                motorEsquerdo = -1;
                motorDireito = 1;
            }
            else if(gamepad1.dpad_down){
                motorEsquerdo = 1;
                motorDireito = -1;
            }
            else if(gamepad1.dpad_right){
                motorEsquerdo = -1;
                motorDireito = -1;
            }
            else if(gamepad1.dpad_left){
                motorEsquerdo = 1;
                motorDireito = 1;
            }
        }
    */



    motorEsquerdo *= 0.8;
    motorDireito *= 0.8;

    motorE.setMotorSpeed(motorEsquerdo);
    motorD.setMotorSpeed(motorDireito);


    /*
    if(motorSpeedL > 0){
        motorE.setMotorSpeed(motorSpeedL * 0.8);
    }
    else if(motorSpeedL < 0){
        motorD.setMotorSpeed(motorSpeedL * 0.8);
    }else{
        motorD.setMotorSpeed(motorSpeedF * 0.8);
        motorE.setMotorSpeed(-motorSpeedF * 0.8);
    }
     */




    if(gamepad1.y){
        servoD.setServoPos(-1);
        servoE.setServoPos(1);
    }


    /*else{
        servoD.setServoPos(-1);
    }*/


    if(gamepad1.a){
        motorI.setMotorSpeed(0.7);
    }
    else{
        motorI.setMotorSpeed(0);
    }
    if(gamepad1.b){
        motorI.setMotorSpeed(-0.7);
    }
    else{
        motorI.setMotorSpeed(0);
    }



    telemetry.addData("Rotações Motor Direito: ", motorD.getMotorRevs());
    telemetry.addData("Rotações Motor Esquerdo: ", motorE.getMotorRevs());

    telemetry.addData("Y - " , motorSpeedF);
    telemetry.addData("X - " , motorSpeedL);

    telemetry.addData("Gatilho Direito: " , gamepad1.right_trigger);
    telemetry.addData("Gatilho Esquerdo: " , gamepad1.left_trigger);

    telemetry.addData("A - " , gamepad1.a);
    telemetry.addData("B - " , gamepad1.b);
    }
}
