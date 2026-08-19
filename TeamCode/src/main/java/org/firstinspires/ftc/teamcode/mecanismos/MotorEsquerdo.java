package org.firstinspires.ftc.teamcode.mecanismos;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class MotorEsquerdo {
    private DcMotor motorE;

    private Double ticksPorRotacaoE;

    public void init(HardwareMap map) {
        motorE = map.get(DcMotor.class, "motor2");
        motorE.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        ticksPorRotacaoE = motorE.getMotorType().getTicksPerRev();
    }

    public void setMotorSpeed(double speed){
        //valores de -1.0 a 1.0
        motorE.setPower(speed);
    }

    public Double getMotorRevs(){
        return motorE.getCurrentPosition() / ticksPorRotacaoE;
    }
}
