package org.firstinspires.ftc.teamcode.mecanismos;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class MotorShooter {
    private DcMotor motorS;

    private Double ticksPorRotacaoS;

    public void init(HardwareMap map) {
        motorS = map.get(DcMotor.class, "motor4");
        motorS.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        ticksPorRotacaoS = motorS.getMotorType().getTicksPerRev();
    }

    public void setMotorSpeed(double speed){
        //valores de -1.0 a 1.0
        motorS.setPower(speed);
    }

    public Double getMotorRevs(){
        return motorS.getCurrentPosition() / ticksPorRotacaoS;
    }
}
