package org.firstinspires.ftc.teamcode.autonomo;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
@Autonomous(name = "DeepBlue", group = "BIOBUZ")
public class deepBlue extends LinearOpMode {

    @Override
    public void runOpMode() {
        RoboHardware hw = new RoboHardware();
        hw.init(hardwareMap);

        Cronometro cron = new Cronometro(this);
        Navegacao nav = new Navegacao(this, hw, cron);
        Lancador lancador = new Lancador(this, hw, cron);
        Intake intake = new Intake(hw);
        Missoes missoes = new Missoes(this, nav, lancador, cron);

        while (opModeInInit()) {
            telemetry.addData("Heading", "%.1f", nav.getHeading());
            telemetry.addData("Lançamento", Constantes.EXECUTAR_LANCAMENTO);
            telemetry.addData("LEAVE", Constantes.EXECUTAR_LEAVE);
            telemetry.addData("PARK", Constantes.EXECUTAR_PARK);
            telemetry.update();
        }

        if (!opModeIsActive()) return;

        hw.prepararInicio();
        cron.iniciar();

        try {
            executar(missoes);
        } finally {
            intake.parar();
            lancador.parar();
            nav.parar();
            hw.pararTudo();
        }

        telemetry.addData("Fim", "AUTO concluído em %.1f s", cron.decorrido());
        telemetry.update();
    }
    private void executar(Missoes missoes) {
        if (Constantes.EXECUTAR_LANCAMENTO) missoes.lancarPreCarga();
        if (Constantes.EXECUTAR_LEAVE) missoes.leave();
        if (Constantes.EXECUTAR_PARK) missoes.park();
    }
}
