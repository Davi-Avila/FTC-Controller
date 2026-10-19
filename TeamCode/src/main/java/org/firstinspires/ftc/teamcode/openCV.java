package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.core.MatOfPoint;
import org.opencv.core.Point;
import org.opencv.core.Rect;
import org.opencv.core.Scalar;
import org.opencv.core.Size;
import org.opencv.imgproc.Imgproc;
import org.opencv.imgproc.Moments;
import org.openftc.easyopencv.OpenCvCamera;
import org.openftc.easyopencv.OpenCvCameraFactory;
import org.openftc.easyopencv.OpenCvCameraRotation;
import org.openftc.easyopencv.OpenCvPipeline;

import java.util.ArrayList;
import java.util.List;

@TeleOp(name = "OpenCV Testing", group = "Teste")
public class openCV extends LinearOpMode {

    private static final String NOME_DA_CAMERA = "Webcam 1";

    private static final int CAMERA_WIDTH = 640;
    private static final int CAMERA_HEIGHT = 480;

    public static final double objectWidthInRealWorldUnits = 3.75;
    public static final double focalLength = 728;

    private static final Scalar COR_MIN = new Scalar(20, 100, 100);
    private static final Scalar COR_MAX = new Scalar(30, 255, 255);

    private volatile double cX = 0;
    private volatile double cY = 0;
    private volatile double width = 0;
    private volatile boolean detectado = false;

    private OpenCvCamera camera;

    @Override
    public void runOpMode() {

        initOpenCV();

        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
        FtcDashboard.getInstance().startCameraStream(camera, 30);

        telemetry.addLine("Camera iniciada. Aponte para o objeto e aperte PLAY.");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            if (detectado) {
                telemetry.addData("Coordenada", "(" + (int) cX + ", " + (int) cY + ")");
                telemetry.addData("Largura (px)", (int) width);
                telemetry.addData("Distancia (pol)", "%.2f", getDistance(width));
            } else {
                telemetry.addLine("Nenhum objeto detectado");
            }
            telemetry.addData("FPS", "%.1f", camera.getFps());
            telemetry.update();
        }

        camera.stopStreaming();
        camera.closeCameraDevice();
    }

    private void initOpenCV() {
        int cameraMonitorViewId = hardwareMap.appContext.getResources().getIdentifier(
                "cameraMonitorViewId", "id", hardwareMap.appContext.getPackageName());

        camera = OpenCvCameraFactory.getInstance().createWebcam(
                hardwareMap.get(WebcamName.class, NOME_DA_CAMERA), cameraMonitorViewId);

        camera.setPipeline(new BlobDetectionPipeline());

        camera.openCameraDeviceAsync(new OpenCvCamera.AsyncCameraOpenListener() {
            @Override
            public void onOpened() {
                camera.startStreaming(CAMERA_WIDTH, CAMERA_HEIGHT, OpenCvCameraRotation.UPRIGHT);
            }

            @Override
            public void onError(int errorCode) {
                telemetry.addData("Erro ao abrir a camera", errorCode);
                telemetry.update();
            }
        });
    }

    class BlobDetectionPipeline extends OpenCvPipeline {

        private final Mat hsv = new Mat();
        private final Mat mascara = new Mat();
        private final Mat hierarquia = new Mat();
        private final Mat kernel = Imgproc.getStructuringElement(Imgproc.MORPH_RECT, new Size(5, 5));

        @Override
        public Mat processFrame(Mat input) {
            Imgproc.cvtColor(input, hsv, Imgproc.COLOR_RGB2HSV);
            Core.inRange(hsv, COR_MIN, COR_MAX, mascara);

            Imgproc.morphologyEx(mascara, mascara, Imgproc.MORPH_OPEN, kernel);
            Imgproc.morphologyEx(mascara, mascara, Imgproc.MORPH_CLOSE, kernel);

            List<MatOfPoint> contornos = new ArrayList<>();
            Imgproc.findContours(mascara, contornos, hierarquia,
                    Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE);

            MatOfPoint maior = null;
            double maiorArea = 0;
            for (MatOfPoint c : contornos) {
                double area = Imgproc.contourArea(c);
                if (area > maiorArea) {
                    maiorArea = area;
                    maior = c;
                }
            }

            if (maior != null) {
                Rect caixa = Imgproc.boundingRect(maior);
                Moments m = Imgproc.moments(maior);
                double x = m.get_m10() / m.get_m00();
                double y = m.get_m01() / m.get_m00();
                double larg = caixa.width;

                Imgproc.drawContours(input, contornos, contornos.indexOf(maior), new Scalar(255, 0, 0), 2);
                Imgproc.circle(input, new Point(x, y), 5, new Scalar(0, 255, 0), -1);
                Imgproc.putText(input, "(" + (int) x + ", " + (int) y + ")",
                        new Point(x + 10, y), Imgproc.FONT_HERSHEY_COMPLEX, 0.5, new Scalar(0, 255, 0), 2);
                Imgproc.putText(input, "Largura: " + (int) larg + " px",
                        new Point(x + 10, y + 20), Imgproc.FONT_HERSHEY_SIMPLEX, 0.5, new Scalar(0, 255, 0), 2);
                Imgproc.putText(input, String.format("Dist: %.2f pol", getDistance(larg)),
                        new Point(x + 10, y + 40), Imgproc.FONT_HERSHEY_SIMPLEX, 0.5, new Scalar(0, 255, 0), 2);

                cX = x;
                cY = y;
                width = larg;
                detectado = true;
            } else {
                detectado = false;
            }

            for (MatOfPoint c : contornos) {
                c.release();
            }

            return input;
        }
    }

    private static double getDistance(double widthPx) {
        if (widthPx <= 0) return 0;
        return (objectWidthInRealWorldUnits * focalLength) / widthPx;
    }
}
