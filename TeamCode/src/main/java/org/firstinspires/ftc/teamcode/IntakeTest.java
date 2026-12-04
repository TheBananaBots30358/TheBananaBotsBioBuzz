package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.mechanisms.Intake;
@TeleOp
public class IntakeTest extends LinearOpMode {
    @Override
    public void runOpMode() {
        Intake intake = new Intake();
        intake.init(hardwareMap);
        ElapsedTime debounce = new ElapsedTime();
        waitForStart();
        while (opModeIsActive()){
            if (gamepad1.right_bumper) {
                intake.reverse();
            }
            else if (gamepad1.left_bumper) {
                intake.start();
            }
            else {
                intake.stop();
            }
            if (gamepad1.y && debounce.milliseconds() >= 200){
                intake.toggleFlower();
                debounce.reset();
            }
        }
    }
}
