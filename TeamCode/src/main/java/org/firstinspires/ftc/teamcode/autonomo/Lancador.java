package org.firstinspires.ftc.teamcode.autonomo;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;
public class Lancador {

    private final LinearOpMode op;
    private final RoboHardware hw;
    private final Cronometro cron;

    public Lancador(LinearOpMode op, RoboHardware hw, Cronometro cron) {
        this.op = op;
        this.hw = hw;
        this.cron = cron;
    }

    public void acelerar() {
        hw.lancador.setVelocity(Constantes.LANCADOR_VELOCIDADE_ALVO);
    }

    public boolean pronto() {
        return Math.abs(hw.lancador.getVelocity()) >= Constantes.LANCADOR_VELOCIDADE_MIN;
    }

    public void alimentar(boolean ligado) {
        hw.servoAlimentador.setPower(ligado ? 1 : 0);
    }

    public void parar() {
        hw.lancador.setVelocity(0);
        alimentar(false);
    }
    public boolean disparar() {
        acelerar();
        ElapsedTime t = new ElapsedTime();

        while (cron.ativo() && !pronto()) {
            if (t.seconds() > Constantes.TEMPO_ACELERACAO_MAX_S) {
                parar();
                return false;
            }
            telemetria("Acelerando");
            op.idle();
        }

        if (!cron.ativo()) {
            parar();
            return false;
        }

        alimentar(true);
        t.reset();
        while (cron.ativo() && t.seconds() < Constantes.TEMPO_ALIMENTACAO_S) {
            telemetria("Alimentando");
            op.idle();
        }

        parar();
        return true;
    }

    private void telemetria(String fase) {
        op.telemetry.addData("Lancador", fase);
        op.telemetry.addData("Velocidade", "%.0f / %d",
                hw.lancador.getVelocity(), Constantes.LANCADOR_VELOCIDADE_ALVO);
        op.telemetry.addData("Tempo AUTO restante", "%.1f s", cron.restante());
        op.telemetry.update();
    }
}
