package org.firstinspires.ftc.teamcode.autonomo;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;
public class Cronometro {

    private final LinearOpMode op;
    private final ElapsedTime tempo = new ElapsedTime();

    public Cronometro(LinearOpMode op) {
        this.op = op;
    }
    public void iniciar() {
        tempo.reset();
    }

    public double decorrido() {
        return tempo.seconds();
    }

    public double restante() {
        return Constantes.DURACAO_AUTO_S - tempo.seconds();
    }

    public boolean expirou() {
        return restante() <= Constantes.MARGEM_FINAL_S;
    }
    public boolean ativo() {
        return op.opModeIsActive() && !expirou();
    }
}
