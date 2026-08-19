package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.mecanismos.MotorDireito;
import org.firstinspires.ftc.teamcode.mecanismos.MotorEsquerdo;
import org.firstinspires.ftc.teamcode.mecanismos.MotorIntake;
import org.firstinspires.ftc.teamcode.mecanismos.ServoDireito;

@TeleOp
public class TesteMotores1 extends OpMode {

    ServoDireito servoD = new ServoDireito();
    MotorDireito motorD = new MotorDireito();
    MotorEsquerdo motorE = new MotorEsquerdo();
    MotorIntake motorI = new MotorIntake();

    @Override
    public void init() {
    motorD.init(hardwareMap);
    motorE.init(hardwareMap);
    motorI.init(hardwareMap);
    servoD.init(hardwareMap);
    }

    @Override
    public void loop() {
    double motorSpeedF = gamepad1.left_stick_y;
    double motorSpeedL = gamepad1.left_stick_x;

    if(motorSpeedL > 0){
        motorE.setMotorSpeed(motorSpeedL * 0.8);
    }
    else if(motorSpeedL < 0){
        motorD.setMotorSpeed(motorSpeedL * 0.8);
    }else{
        motorD.setMotorSpeed(motorSpeedF * 0.8);
        motorE.setMotorSpeed(-motorSpeedF * 0.8);
    }

    if(gamepad1.right_trigger == 1){
        servoD.setServoPos(1);
    }
    else{
        servoD.setServoPos(-1);
    }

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
