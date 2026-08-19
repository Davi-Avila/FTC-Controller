package org.firstinspires.ftc.teamcode.mecanismos;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class MotorDireito {
    private DcMotor motorD;

    private Double ticksPorRotacaoD;

    public void init(HardwareMap map) {
        motorD = map.get(DcMotor.class, "motor1");
        motorD.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        ticksPorRotacaoD = motorD.getMotorType().getTicksPerRev();
    }

    public void setMotorSpeed(double speed){
        //valores de -1.0 a 1.0
        motorD.setPower(speed);
    }

    public Double getMotorRevs(){
        return motorD.getCurrentPosition() / ticksPorRotacaoD;
    }
}
