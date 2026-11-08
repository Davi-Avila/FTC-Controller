package org.firstinspires.ftc.teamcode.autonomo;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
public class RoboHardware {

    public DcMotor esquerdo;
    public DcMotor direito;
    public DcMotor intake;
    public DcMotorEx lancador;
    public CRServo servoAlimentador;
    public CRServo servoIntakeEsq;
    public CRServo servoIntakeDir;
    public IMU imu;

    public void init(HardwareMap map) {
        esquerdo = map.get(DcMotor.class, Constantes.NOME_MOTOR_ESQUERDO);
        direito = map.get(DcMotor.class, Constantes.NOME_MOTOR_DIREITO);
        intake = map.get(DcMotor.class, Constantes.NOME_MOTOR_INTAKE);
        lancador = map.get(DcMotorEx.class, Constantes.NOME_LANCADOR);
        servoAlimentador = map.get(CRServo.class, Constantes.NOME_SERVO_ALIMENTADOR);
        servoIntakeEsq = map.get(CRServo.class, Constantes.NOME_SERVO_INTAKE_ESQ);
        servoIntakeDir = map.get(CRServo.class, Constantes.NOME_SERVO_INTAKE_DIR);
        imu = map.get(IMU.class, Constantes.NOME_IMU);

        esquerdo.setDirection(Constantes.DIRECAO_ESQUERDO);
        direito.setDirection(Constantes.DIRECAO_DIREITO);
        if (Constantes.LANCADOR_INVERTIDO) {
            lancador.setDirection(DcMotorSimple.Direction.REVERSE);
        }
        servoIntakeDir.setDirection(DcMotorSimple.Direction.REVERSE);
        servoAlimentador.setDirection(DcMotorSimple.Direction.REVERSE);

        esquerdo.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        direito.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        esquerdo.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        direito.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        lancador.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        imu.initialize(new IMU.Parameters(
                new RevHubOrientationOnRobot(Constantes.HUB_LOGO, Constantes.HUB_USB)));

        pararTudo();
    }
    public void prepararInicio() {
        esquerdo.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        direito.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        imu.resetYaw();
    }
    public void pararTudo() {
        esquerdo.setPower(0);
        direito.setPower(0);
        intake.setPower(0);
        lancador.setVelocity(0);
        servoAlimentador.setPower(0);
        servoIntakeEsq.setPower(0);
        servoIntakeDir.setPower(0);
    }
}
