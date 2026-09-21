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

    // Potência final enviada a cada motor de tração
    double leftPower;
    double rightPower;

    // Zona morta do stick: ignora ruído/deriva quando o analógico está "solto"
    final double DEADZONE = 0.05;

    // Limite de velocidade máxima do drivetrain (0.0 a 1.0)
    final double SPEED_LIMIT = 0.8;

    // Variável do intake (mantida do código original)
    double intakePower;

    @Override
    public void init() {
        leftDrive = hardwareMap.get(DcMotor.class, "motorEsquerdo");
        rightDrive = hardwareMap.get(DcMotor.class, "motorDireito");
        intake = hardwareMap.get(DcMotor.class, "motorIntake");
        launcher = hardwareMap.get(DcMotorEx.class, "motorShooter");
        windmillServo = hardwareMap.get(CRServo.class, "servoShooter");
        leftIntakeServo = hardwareMap.get(CRServo.class, "servoEsquerdo");
        rightIntakeServo = hardwareMap.get(CRServo.class, "servoDireito");

        // Se o robô continuar virando ao invés de andar reto, inverta as DUAS linhas abaixo
        // (troque FORWARD por REVERSE e vice-versa) até o robô andar reto com o stick centralizado no eixo de giro.
        leftDrive.setDirection(DcMotor.Direction.REVERSE);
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

        launcher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(40, 0, 0, 12.5));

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

        // O servo do windmill foi reprogramado para modo Continuous Rotation, e o sentido de
        // giro padrão dele ficou invertido em relação ao que precisamos. Se ainda girar ao
        // contrário depois disso, remova esta linha em vez de deixá-la.
        windmillServo.setDirection(DcMotorSimple.Direction.REVERSE);
    }

    @Override
    public void loop() {

        // ================= DRIVETRAIN (Arcade Drive) =================

        // No SDK do FTC o eixo Y do stick vem invertido (empurrar para frente = valor
        // negativo), por isso negamos aqui para que "para frente" vire positivo.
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
        // Como rightDrive já está com Direction.REVERSE, os DOIS lados usam a mesma
        // convenção de sinal: para andar reto, leftPower e rightPower ficam iguais.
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


        // ================= INTAKE / SHOOTER (sem alterações de lógica) =================

        //mover servos
        if (gamepad1.y) {
            rightIntakeServo.setPower(1);
            leftIntakeServo.setPower(1);
        } else {
            rightIntakeServo.setPower(0);
            leftIntakeServo.setPower(0);
        }

        //intake
        if (gamepad1.b) {
            intake.setPower(-1);
        } else {
            intake.setPower(0);
        }

        //shooter
        if (gamepad1.x) {
            launcher.setPower(-0.80);
            windmillServo.setPower(1);
        } else {
            launcher.setPower(0);
            windmillServo.setPower(0);
        }

        telemetry.addData("Drive", drive);
        telemetry.addData("Turn", turn);
        telemetry.addData("Left Power", leftPower);
        telemetry.addData("Right Power", rightPower);
    }
}