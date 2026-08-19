package org.firstinspires.ftc.teamcode.mecanismos;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class MotorIntake {
    private DcMotor motorI;

    private Double ticksPorRotacaoI;

    public void init(HardwareMap map) {
        motorI = map.get(DcMotor.class, "motor3");
        motorI.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        ticksPorRotacaoI = motorI.getMotorType().getTicksPerRev();
    }

    public void setMotorSpeed(double speed){
        //valores de -1.0 a 1.0
        motorI.setPower(speed);
    }

    public Double getMotorRevs(){
        return motorI.getCurrentPosition() / ticksPorRotacaoI;
    }
}
