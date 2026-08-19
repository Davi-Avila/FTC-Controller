package org.firstinspires.ftc.teamcode.mecanismos;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Motores {

    private DcMotor motor;

    private Double ticksPorRotacao;

    public void init(HardwareMap map){
        motor = map.get(DcMotor.class, "motor1");
        motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        ticksPorRotacao = motor.getMotorType().getTicksPerRev();
    }

    public void setMotorSpeed(double speed){
        //valores de -1.0 a 1.0
        motor.setPower(speed);
    }

    public Double getMotorRevs(){
        return motor.getCurrentPosition() / ticksPorRotacao;
    }
}
