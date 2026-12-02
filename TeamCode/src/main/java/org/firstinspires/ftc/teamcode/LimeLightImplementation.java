package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.limelight.LimelightSystem;
@TeleOp
public class LimeLightImplementation extends LinearOpMode {
    private LimelightSystem limelight;
    private LimelightSystem.HiveVisionData data;
    @Override
    public void runOpMode(){
        limelight = new LimelightSystem(hardwareMap, LimelightSystem.Alliance.RED);
        limelight.start();
        waitForStart();
        update();
        while (opModeIsActive()) {
            update();
            telemetry.addData("Hive tipped", !hiveUpright());
            telemetry.addData("Pitch", data.pitchDeg);
            telemetry.update();
        }
    }
    private void update(){
        data = limelight.getHiveData();
    }
    private boolean hiveUpright(){
        update();
        return data.isUpright;
    }
}
