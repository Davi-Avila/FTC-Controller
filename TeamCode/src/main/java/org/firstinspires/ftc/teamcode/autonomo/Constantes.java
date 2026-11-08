package org.firstinspires.ftc.teamcode.autonomo;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotorSimple;


public final class Constantes {

    private Constantes() {}


    public static final String NOME_MOTOR_ESQUERDO = "motorEsquerdo";
    public static final String NOME_MOTOR_DIREITO = "motorDireito";
    public static final String NOME_MOTOR_INTAKE = "motorIntake";
    public static final String NOME_LANCADOR = "motorShooter";
    public static final String NOME_SERVO_ALIMENTADOR = "servoShooter";
    public static final String NOME_SERVO_INTAKE_ESQ = "servoEsquerdo";
    public static final String NOME_SERVO_INTAKE_DIR = "servoDireito";
    public static final String NOME_IMU = "imu";

    public static final DcMotorSimple.Direction DIRECAO_ESQUERDO = DcMotorSimple.Direction.FORWARD;
    public static final DcMotorSimple.Direction DIRECAO_DIREITO = DcMotorSimple.Direction.FORWARD;
    public static final boolean LANCADOR_INVERTIDO = false;

    public static final RevHubOrientationOnRobot.LogoFacingDirection HUB_LOGO =
            RevHubOrientationOnRobot.LogoFacingDirection.DOWN;
    public static final RevHubOrientationOnRobot.UsbFacingDirection HUB_USB =
            RevHubOrientationOnRobot.UsbFacingDirection.BACKWARD;

    public static final double COUNTS_PER_MOTOR_REV = 537.7;
    public static final double DRIVE_GEAR_REDUCTION = 1.0;
    public static final double WHEEL_DIAMETER_M = 0.096;
    public static final double COUNTS_PER_METER =
            (COUNTS_PER_MOTOR_REV * DRIVE_GEAR_REDUCTION) / (WHEEL_DIAMETER_M * Math.PI);

    public static final double DRIVE_SPEED = 0.4;
    public static final double TURN_SPEED = 0.2;
    public static final double HEADING_THRESHOLD = 1.0;
    public static final double P_TURN_GAIN = 0.02;
    public static final double P_DRIVE_GAIN = 0.03;
    public static final double DURACAO_AUTO_S = 30.0;
    public static final double MARGEM_FINAL_S = 0.5;
    public static final double TIMEOUT_MOVIMENTO_S = 6.0;
    public static final int LANCADOR_VELOCIDADE_ALVO = 1500;
    public static final int LANCADOR_VELOCIDADE_MIN = 1200;
    public static final double TEMPO_ACELERACAO_MAX_S = 5.0;
    public static final double TEMPO_ALIMENTACAO_S = 2.0;
    public static final boolean EXECUTAR_LANCAMENTO = false;
    public static final boolean EXECUTAR_LEAVE = true;
    public static final boolean EXECUTAR_PARK = true;
    public static final double ANGULO_MIRA_GRAUS = 0.0;
    public static final double DIST_LEAVE_M = 0.20;
    public static final double ANGULO_PARK_GRAUS = 90.0;
    public static final double DIST_PARK_M = 0.50;
}
