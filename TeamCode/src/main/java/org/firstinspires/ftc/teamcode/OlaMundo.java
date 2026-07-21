package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp
public class OlaMundo extends OpMode {

    @Override
    public void init() {
        telemetry.addData("Olá", "Mundo");
    }

    @Override
    public void loop() {

    }
}
