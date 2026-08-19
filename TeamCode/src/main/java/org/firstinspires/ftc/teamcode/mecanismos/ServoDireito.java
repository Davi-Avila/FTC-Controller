package org.firstinspires.ftc.teamcode.mecanismos;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class ServoDireito {

    private Servo servoPos;


    public void init(HardwareMap map){
        servoPos = map.get(Servo.class, "servoD");
    }

    public void setServoPos(double angulo){
        servoPos.setPosition(angulo);
    }
}
