package org.firstinspires.ftc.teamcode;

import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.BRAKE;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

@TeleOp
public class CodigoClaude extends OpMode {

    private DcMotor leftDrive = null;
    private DcMotor rightDrive = null;
    private DcMotorEx launcher = null;
    private DcMotor intake = null;
    private CRServo leftIntakeServo = null;
    private CRServo rightIntakeServo = null;
    private CRServo windmillServo = null;

    public final int LAUNCHER_TARGET_VELOCITY = 1250;
    public final int LAUNCHER_MIN_VELOCITY = 1200;

    // O launcher girava na direção certa com setPower(-0.80) (controle aberto, sem feedback).
    // Só que isso não garante que o encoder conta na MESMA direção que esse sinal de potência -
    // e foi exatamente isso que causava a corrida até a velocidade máxima: o controlador via
    // o erro crescendo por causa do sinal trocado, não porque o ganho estava errado.
    // Agora corrigimos isso com launcher.setDirection(REVERSE) no init() (em vez de potência
    // negativa), que deixa o sinal do encoder e o sinal da potência consistentes entre si -
    // por isso usamos velocidade POSITIVA aqui.
    final double LAUNCHER_DIRECTION_SIGN = 1;

    // Potência final enviada a cada motor de tração
    double leftPower;
    double rightPower;

    // Zona morta do stick: ignora ruído/deriva quando o analógico está "solto"
    final double DEADZONE = 0.05;

    // Limite de velocidade máxima do drivetrain (0.0 a 1.0)
    final double SPEED_LIMIT = 0.8;

    @Override
    public void init() {
        leftDrive = hardwareMap.get(DcMotor.class, "motorEsquerdo");
        rightDrive = hardwareMap.get(DcMotor.class, "motorDireito");
        intake = hardwareMap.get(DcMotor.class, "motorIntake");
        launcher = hardwareMap.get(DcMotorEx.class, "motorShooter");
        // Gira na mesma direção física que antes (era setPower(-0.80)), mas agora via
        // Direction, para manter o sinal do encoder consistente com o sinal de potência -
        // isso é o que corrige o controle de velocidade em malha fechada.
        //qqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqqi8launcher.setDirection(DcMotorSimple.Direction.REVERSE);
        windmillServo = hardwareMap.get(CRServo.class, "servoShooter");
        leftIntakeServo = hardwareMap.get(CRServo.class, "servoEsquerdo");
        rightIntakeServo = hardwareMap.get(CRServo.class, "servoDireito");

        // IMPORTANTE: nos testes, direções OPOSTAS (FORWARD/REVERSE) faziam o robô girar
        // ao mandar comando de "andar reto" e andar reto ao mandar comando de "girar" —
        // ou seja, esse chassi precisa das duas rodas na MESMA direção.
        //
        // Se depois de testar o robô ainda andar para trás quando você empurra o stick pra
        // frente, NÃO mude estas duas linhas — em vez disso, troque o sinal de "drive" lá no
        // loop() (procure o comentário "TROQUE AQUI SE FOR NECESSÁRIO").
        //
        // Se, em vez disso, o giro estiver invertido (turn para a direita gira pra esquerda),
        // troque as DUAS linhas abaixo para REVERSE (as duas, não uma só).
        leftDrive.setDirection(DcMotor.Direction.FORWARD);
        rightDrive.setDirection(DcMotor.Direction.FORWARD);

        /*
         * Setting zeroPowerBehavior to BRAKE enables a "brake mode". This causes the motor to
         * slow down much faster when it is coasting. This creates a much more controllable
         * drivetrain. As the robot stops much quicker.
         */
        leftDrive.setZeroPowerBehavior(BRAKE);
        rightDrive.setZeroPowerBehavior(BRAKE);
        intake.setZeroPowerBehavior(BRAKE);

        launcher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // Os coeficientes abaixo (copiados de outro exemplo) estavam fazendo o launcher
        // acelerar até o máximo em vez de estabilizar em LAUNCHER_TARGET_VELOCITY - sinal de
        // que não são os valores certos para este motor/encoder. Comentei o override para
        // usar o PIDF padrão que o hub já calcula para o motor configurado no Driver Hub.
        // Veja a telemetria "PIDF atual" no loop() para saber quais valores estão em uso;
        // se ainda não segurar bem em 1250, ajuste a partir desses valores (comece só
        // mudando o F, depois o P, deixando I e D em 0 por enquanto).
        // launcher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(40, 0, 0, 12.5));

        /*
         * set Feeders to an initial value to initialize the servo controller
         */
        leftIntakeServo.setPower(0);
        rightIntakeServo.setPower(0);
        windmillServo.setPower(0);

        /*
         * Much like our drivetrain motors, we set the right intake servo to reverse so that both
         * servos work to pull elements into the intake.
         */
        rightIntakeServo.setDirection(DcMotorSimple.Direction.REVERSE);

        // Direção do windmill já confirmada como correta - não alterar.
        windmillServo.setDirection(DcMotorSimple.Direction.REVERSE);
    }

    @Override
    public void loop() {

        // ================= DRIVETRAIN (Arcade Drive) =================

        // No SDK do FTC o eixo Y do stick vem invertido (empurrar para frente = valor
        // negativo), por isso negamos aqui para que "para frente" vire positivo.
        // TROQUE AQUI SE FOR NECESSÁRIO: se o robô andar para trás quando você empurra o
        // stick pra frente, remova o "-" da linha abaixo (ou adicione, se não tiver).
        double drive = -gamepad1.left_stick_y; // avançar/recuar
        double turn = gamepad1.left_stick_x;   // girar (positivo = girar para a direita)

        // Zona morta: evita que o robô se mova sozinho por ruído do analógico
        if (Math.abs(drive) < DEADZONE) drive = 0;
        if (Math.abs(turn) < DEADZONE) turn = 0;

        // Overrides do D-pad: movimento "digital" na potência máxima
        if (gamepad1.dpad_up) drive = 1;
        if (gamepad1.dpad_down) drive = -1;
        if (gamepad1.dpad_left) turn = -1;
        if (gamepad1.dpad_right) turn = 1;

        // Curva de resposta quadrática (mantendo o sinal): deixa o controle mais fino em
        // baixas velocidades sem perder a potência máxima quando o stick está no fim de curso.
        drive = Math.copySign(drive * drive, drive);
        turn = Math.copySign(turn * turn, turn);

        // Mixagem clássica de arcade drive.
        leftPower = drive + turn;
        rightPower = drive - turn;

        // Normalização: só reduz potência se algum motor passar de 1.0, preservando a
        // proporção entre os dois lados (mantém a curva/raio de giro pretendido)
        double max = Math.max(1.0, Math.max(Math.abs(leftPower), Math.abs(rightPower)));
        leftPower /= max;
        rightPower /= max;

        // Limite de velocidade máxima
        leftPower *= SPEED_LIMIT;
        rightPower *= SPEED_LIMIT;

        leftDrive.setPower(leftPower);
        rightDrive.setPower(rightPower);


        // ================= INTAKE =================

        //mover servos
        if (gamepad1.y) {
            rightIntakeServo.setPower(1);
            leftIntakeServo.setPower(1);
        } else {
            rightIntakeServo.setPower(0);
            leftIntakeServo.setPower(0);
        }

        //intake
        if (gamepad1.left_trigger >= 0.5) {
            intake.setPower(-1);
        } else {
            intake.setPower(0);
        }


        // ================= LAUNCHER / WINDMILL =================

        // Usamos setVelocity() em vez de setPower(): como o launcher está em
        // RUN_USING_ENCODER com os coeficientes PIDF já configurados no init(), setVelocity()
        // ativa o controle em malha fechada, que ajusta a potência sozinho para manter a
        // velocidade alvo mesmo quando a carga muda (ex: ao disparar um elemento) — bem mais
        // estável do que aplicar uma potência fixa de -0.80.
        if (gamepad1.right_trigger >= 0.5) {
            launcher.setVelocity(1500);
        } else {
            launcher.setVelocity(0);
        }

        // Com Direction.REVERSE já aplicado no motor, getVelocity() deve vir positivo e
        // consistente com o alvo. Mantemos o Math.abs() só por segurança.
        boolean launcherPronto = Math.abs(launcher.getVelocity()) >= LAUNCHER_MIN_VELOCITY;

        // O windmill só liga quando X está pressionado E o launcher já girando rápido o
        // suficiente - evita alimentar o elemento antes do motor estar pronto para lançar.
        if (gamepad1.right_trigger >= 0.5 && launcherPronto) {
            windmillServo.setPower(1);
        } else {
            windmillServo.setPower(0);
        }

        telemetry.addData("Drive", drive);
        telemetry.addData("Turn", turn);
        telemetry.addData("Left Power", leftPower);
        telemetry.addData("Right Power", rightPower);
        telemetry.addData("Velocidade do launcher", launcher.getVelocity());
        telemetry.addData("Alvo", LAUNCHER_DIRECTION_SIGN * LAUNCHER_TARGET_VELOCITY);
        telemetry.addData("Launcher pronto?", launcherPronto);
        telemetry.addData("Potencia de saida do launcher", launcher.getPower());
        telemetry.addData("PIDF atual", launcher.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER));
    }
}