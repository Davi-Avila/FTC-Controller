package org.firstinspires.ftc.teamcode.autonomo;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
public class Navegacao {

    private final LinearOpMode op;
    private final RoboHardware hw;
    private final Cronometro cron;

    private double headingError = 0;
    private double targetHeading = 0;
    private double driveSpeed = 0;
    private double turnSpeed = 0;
    private double leftSpeed = 0;
    private double rightSpeed = 0;
    private int leftTarget = 0;
    private int rightTarget = 0;

    public Navegacao(LinearOpMode op, RoboHardware hw, Cronometro cron) {
        this.op = op;
        this.hw = hw;
        this.cron = cron;
    }
    public void andarReto(double velocidadeMax, double metros, double heading) {
        if (!cron.ativo()) return;

        int counts = (int) (metros * Constantes.COUNTS_PER_METER);
        leftTarget = hw.esquerdo.getCurrentPosition() + counts;
        rightTarget = hw.direito.getCurrentPosition() + counts;

        hw.esquerdo.setTargetPosition(leftTarget);
        hw.direito.setTargetPosition(rightTarget);
        hw.esquerdo.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        hw.direito.setMode(DcMotor.RunMode.RUN_TO_POSITION);

        mover(Math.abs(velocidadeMax), 0);

        ElapsedTime limite = new ElapsedTime();
        while (cron.ativo()
                && hw.esquerdo.isBusy() && hw.direito.isBusy()
                && limite.seconds() < Constantes.TIMEOUT_MOVIMENTO_S) {

            turnSpeed = correcao(heading, Constantes.P_DRIVE_GAIN);
            if (metros < 0) turnSpeed *= -1.0;

            mover(driveSpeed, turnSpeed);
            telemetria(true);
        }

        mover(0, 0);
        hw.esquerdo.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        hw.direito.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }
    public void girarPara(double velocidadeMax, double heading) {
        correcao(heading, Constantes.P_DRIVE_GAIN); // atualiza headingError

        ElapsedTime limite = new ElapsedTime();
        while (cron.ativo()
                && Math.abs(headingError) > Constantes.HEADING_THRESHOLD
                && limite.seconds() < Constantes.TIMEOUT_MOVIMENTO_S) {

            turnSpeed = correcao(heading, Constantes.P_TURN_GAIN);
            turnSpeed = Range.clip(turnSpeed, -velocidadeMax, velocidadeMax);

            mover(0, turnSpeed);
            telemetria(false);
        }

        mover(0, 0);
    }
    public void manterHeading(double velocidadeMax, double heading, double segundos) {
        ElapsedTime espera = new ElapsedTime();
        while (cron.ativo() && espera.seconds() < segundos) {
            turnSpeed = correcao(heading, Constantes.P_TURN_GAIN);
            turnSpeed = Range.clip(turnSpeed, -velocidadeMax, velocidadeMax);

            mover(0, turnSpeed);
            telemetria(false);
        }
        mover(0, 0);
    }

    public void parar() {
        mover(0, 0);
    }

    public double getHeading() {
        return hw.imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
    }
    private double correcao(double desejado, double ganho) {
        targetHeading = desejado;
        headingError = targetHeading - getHeading();

        while (headingError > 180) headingError -= 360;
        while (headingError <= -180) headingError += 360;

        return Range.clip(headingError * ganho, -1, 1);
    }

    private void mover(double drive, double turn) {
        driveSpeed = drive;
        turnSpeed = turn;

        leftSpeed = drive - turn;
        rightSpeed = drive + turn;

        double max = Math.max(Math.abs(leftSpeed), Math.abs(rightSpeed));
        if (max > 1.0) {
            leftSpeed /= max;
            rightSpeed /= max;
        }

        hw.esquerdo.setPower(leftSpeed);
        hw.direito.setPower(rightSpeed);
    }

    private void telemetria(boolean reto) {
        op.telemetry.addData("Movimento", reto ? "Reto" : "Giro");
        op.telemetry.addData("Tempo AUTO restante", "%.1f s", cron.restante());
        if (reto) {
            op.telemetry.addData("Alvo E:D", "%d:%d", leftTarget, rightTarget);
            op.telemetry.addData("Atual E:D", "%d:%d",
                    hw.esquerdo.getCurrentPosition(), hw.direito.getCurrentPosition());
        }
        op.telemetry.addData("Heading alvo:atual", "%.1f : %.1f", targetHeading, getHeading());
        op.telemetry.addData("Erro:Giro", "%.1f : %.2f", headingError, turnSpeed);
        op.telemetry.addData("Rodas E:D", "%.2f : %.2f", leftSpeed, rightSpeed);
        op.telemetry.update();
    }
}
