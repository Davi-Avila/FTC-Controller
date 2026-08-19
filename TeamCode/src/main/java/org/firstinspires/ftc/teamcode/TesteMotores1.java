package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.mecanismos.MotorDireito;
import org.firstinspires.ftc.teamcode.mecanismos.MotorEsquerdo;

@TeleOp
public class TesteMotores1 extends OpMode {
    MotorDireito motorD = new MotorDireito();
    MotorEsquerdo motorE = new MotorEsquerdo();

    @Override
    public void init() {
    motorD.init(hardwareMap);
    motorE.init(hardwareMap);
    }

    @Override
    public void loop() {

    double motorSpeedF = gamepad1.left_stick_y;
    double motorSpeedL = gamepad1.left_stick_x;

    if(motorSpeedL > 0){
        motorE.setMotorSpeed(motorSpeedL);
    }
    else if(motorSpeedL < 0){
        motorD.setMotorSpeed(-motorSpeedL);
    }else{
        motorD.setMotorSpeed(motorSpeedF);
        motorE.setMotorSpeed(-motorSpeedF);
    }

    telemetry.addData("Rotações Motor Direito: ", motorD.getMotorRevs());
    telemetry.addData("Rotações Motor Esquerdo: ", motorE.getMotorRevs());

    telemetry.addData("Y - " , motorSpeedF);
    telemetry.addData("X - " , motorSpeedL);
    }
}
