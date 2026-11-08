package org.firstinspires.ftc.teamcode.autonomo;
public class Intake {

    private final RoboHardware hw;

    public Intake(RoboHardware hw) {
        this.hw = hw;
    }

    public void ligar() {
        hw.intake.setPower(-1);
        hw.servoIntakeEsq.setPower(1);
        hw.servoIntakeDir.setPower(1);
    }

    public void parar() {
        hw.intake.setPower(0);
        hw.servoIntakeEsq.setPower(0);
        hw.servoIntakeDir.setPower(0);
    }
}
