package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.ConfigConstants;
import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.mechanisms.Launcher;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;


@TeleOp(name = "TeleOp Main", group = "Competition")
public class TeleOpMain extends OpMode {
    private static final double SLOW_MODE_SCALE = 0.4;
    private final Robot robot = new Robot();
    // Pinpoint
    private GoBildaPinpointDriver pinpoint;
    // Driving modes
    private boolean fieldCentricEnabled = false;
    private boolean rightBumperWasDown = false;
    private boolean reverseToggle = false;
    // Flower toggle
    private boolean flowerButtonWasDown = false;
    private ElapsedTime debounce = new ElapsedTime();

    @Override
    public void init() {
        robot.init(hardwareMap);
        // Initialize Pinpoint
        pinpoint = hardwareMap.get(
                GoBildaPinpointDriver.class, "pinpoint"
        );
        pinpoint.setEncoderResolution(
                GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD
        );
        pinpoint.resetPosAndIMU();
        // Keep telemetry persistent
        telemetry.setAutoClear(false);
        telemetry.addLine("READY");
        telemetry.update();
    }

    @Override
    public void loop() {
        // Update odometry
        pinpoint.update();
        // Launcher velocity
        robot.nectarLauncher.setVelocity(ConfigConstants.VALUES.NECTAR_VELOCITY);
        robot.pollenLauncher.setVelocity(ConfigConstants.VALUES.POLLEN_VELOCITY);
        // Toggle driving mode with right bumper
        if (gamepad1.right_bumper && !rightBumperWasDown) {
            fieldCentricEnabled = !fieldCentricEnabled;
        }
        if (gamepad1.left_bumper && debounce.milliseconds() < 200) {
            debounce.reset();
            reverseToggle = !reverseToggle;
        }
        rightBumperWasDown = gamepad1.right_bumper;
        // Reset heading
        if (gamepad1.options) {
            pinpoint.resetPosAndIMU();
        }
        driveControls();
        intakeControls();
        if (gamepad2.a) {
            launcherControls(robot.pollenLauncher, gamepad2.a);
        } if (gamepad2.b){
            launcherControls(robot.nectarLauncher, gamepad2.b);
        } else if (gamepad2.x) {
            launcherControls(robot.pollenLauncher, gamepad2.x);
            launcherControls(robot.nectarLauncher, gamepad2.x);
        } else {
            launcherControls(robot.pollenLauncher, gamepad2.ps);
            launcherControls(robot.nectarLauncher, gamepad2.ps);
        }
        // Continuously display driving mode
        displayDrivingMode();
    }

    @Override
    public void stop() {
        robot.stopAll();
    }

    private void driveControls() {
        double rawForward = -gamepad1.left_stick_y;
        double rawRight = gamepad1.left_stick_x;
        double rawRotate = gamepad1.right_stick_x;
        if (reverseToggle) {
            rawForward = gamepad1.left_stick_y;
            rawRight = -gamepad1.left_stick_x;
            rawRotate = gamepad1.right_stick_x;
        }
        // Joystick smoothing
        double forward =
                0.6666666666666666 * Math.pow(rawForward, 3)
                        + 0.33333333333333 * rawForward;
        double right =
                0.6666666666666666 * Math.pow(rawRight, 3)
                        + 0.33333333333333 * rawRight;
        double rotate =
                0.6666666666666666 * Math.pow(rawRotate, 3)
                        + 0.33333333333333 * rawRotate;
        // Field-centric transformation
        if (fieldCentricEnabled) {
            double heading = pinpoint.getHeading(AngleUnit.RADIANS);
            double rotX = (right * Math.cos(-heading)) - (forward * Math.sin(-heading));
            double rotY = (right * Math.sin(-heading)) + (forward * Math.cos(-heading));
            forward = rotY;
            right = rotX;
        }
        // Slow mode
        if (gamepad1.left_bumper) {
            forward *= SLOW_MODE_SCALE;
            right *= SLOW_MODE_SCALE;
            rotate *= SLOW_MODE_SCALE;
        }
        robot.drivetrain.drive(forward, right, rotate);
    }

    // Persistent driving mode display
    private void displayDrivingMode() {
        telemetry.clearAll();
        if (fieldCentricEnabled) {
            telemetry.addLine("🟩🟩🟩🟩🟩🟩🟩🟩🟩");
            telemetry.addLine("");
            telemetry.addLine("       FIELD CENTRIC");
            telemetry.addLine("");
            telemetry.addLine("🟩🟩🟩🟩🟩🟩🟩🟩🟩");
        } else {
            telemetry.addLine("🟥🟥🟥🟥🟥🟥🟥🟥🟥");
            telemetry.addLine("");
            telemetry.addLine("       ROBOT CENTRIC");
            telemetry.addLine("");
            telemetry.addLine("🟥🟥🟥🟥🟥🟥🟥🟥🟥");
        }
        robot.addTelemetry(telemetry);
        telemetry.update();
    }

    private void intakeControls() {
        // Intake
        if (gamepad2.right_trigger > 0.5) {
            robot.intake.start();
        } else if (gamepad2.left_trigger > 0.5) {
            robot.intake.reverse();
        } else {
            robot.intake.stop();
        }
        // Flower toggle
        if (gamepad2.y && debounce.milliseconds() > 200) {
            debounce.reset();
            robot.intake.toggleFlower();
        }
        flowerButtonWasDown = gamepad2.y;
        // Flower tuning
        robot.intake.tuneFloInt(
                gamepad1.dpad_up,
                gamepad1.dpad_down,
                telemetry
        );
    }

    private void launcherControls(Launcher launcher, boolean shootButton){
        if (shootButton) {
            launcher.shoot();
        } else {
            launcher.closeGate();
        }
    }
}