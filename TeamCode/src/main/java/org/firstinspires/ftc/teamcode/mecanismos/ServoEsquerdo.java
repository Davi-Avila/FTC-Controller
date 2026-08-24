package org.firstinspires.ftc.teamcode.mecanismos;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class ServoEsquerdo {

    private Servo servoPos;


    public void init(HardwareMap map){
        servoPos = map.get(Servo.class, "servoE");
    }

    public void setServoPos(double angulo){
        servoPos.setPosition(angulo);
    }
}
