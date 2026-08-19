package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp
public class OlaMundo extends OpMode {

    @Override
    public void init() {

    }

    @Override
    public void loop() {
        double velocidade = -gamepad1.left_stick_y / 2;
        double somaGatilhos = gamepad1.left_trigger + gamepad1.right_trigger;

        telemetry.addData("x", gamepad1.left_stick_x);
        telemetry.addData("y", velocidade);
        //telemetry.addData("y", gamepad1.left_stick_y);

        telemetry.addData("a button", gamepad1.a);
        telemetry.addData("b button", gamepad1.b);

        telemetry.addData("Soma gatilhos: ", somaGatilhos);
    }
}
