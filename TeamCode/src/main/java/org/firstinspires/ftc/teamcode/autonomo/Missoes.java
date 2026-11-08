package org.firstinspires.ftc.teamcode.autonomo;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
public class Missoes {

    private final LinearOpMode op;
    private final Navegacao nav;
    private final Lancador lancador;
    private final Cronometro cron;

    public Missoes(LinearOpMode op, Navegacao nav, Lancador lancador, Cronometro cron) {
        this.op = op;
        this.nav = nav;
        this.lancador = lancador;
        this.cron = cron;
    }
    public boolean lancarPreCarga() {
        status("Lançamento: mirando");
        nav.girarPara(Constantes.TURN_SPEED, Constantes.ANGULO_MIRA_GRAUS);
        nav.manterHeading(Constantes.TURN_SPEED, Constantes.ANGULO_MIRA_GRAUS, 0.5);

        status("Lançamento: disparando");
        boolean ok = lancador.disparar();

        nav.girarPara(Constantes.TURN_SPEED, 0);
        return ok;
    }
    public void leave() {
        status("LEAVE");
        nav.andarReto(Constantes.DRIVE_SPEED, Constantes.DIST_LEAVE_M, 0);
    }
    public void park() {
        status("PARK");
        nav.girarPara(Constantes.TURN_SPEED, Constantes.ANGULO_PARK_GRAUS);
        nav.manterHeading(Constantes.TURN_SPEED, Constantes.ANGULO_PARK_GRAUS, 0.3);
        nav.andarReto(Constantes.DRIVE_SPEED, Constantes.DIST_PARK_M, Constantes.ANGULO_PARK_GRAUS);
    }

    private void status(String texto) {
        op.telemetry.addData("Missão", texto);
        op.telemetry.addData("Tempo AUTO restante", "%.1f s", cron.restante());
        op.telemetry.update();
    }
}
