package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.mechanisms.Drivetrain;
import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.Launcher;
import org.firstinspires.ftc.teamcode.limelight.LimelightSystem;


/**
 * The whole robot in one place. TeleOp and Autonomous both use this class,
 * so every OpMode sets up the hardware the same way.
 *
 * When a team adds a new mechanism, add it here.
 */
public class Robot {
    public final Drivetrain drivetrain = new Drivetrain();
    public final Intake intake = new Intake();
    public final Launcher pollenLauncher = new Launcher("Pollen",
            ConfigConstants.NAMES.POLLEN_LAUNCHER, ConfigConstants.NAMES.POLLEN_GATE);
    public final Launcher nectarLauncher = new Launcher("Nectar",
            ConfigConstants.NAMES.NECTAR_LAUNCHER, ConfigConstants.NAMES.NECTAR_GATE);

    // Stays null until an OpMode calls initLimelight(), so TeleOp works
    // even when the Limelight isn't plugged in or configured.
    public LimelightSystem limelight;

    public void init(HardwareMap hwMap) {
        drivetrain.init(hwMap);
        intake.init(hwMap);

        // Set gate positions before init(): init() closes the gate, so it needs
        // the real closed position first. Otherwise, the gate goes to 0.0.
        pollenLauncher.setGatePositions(0.42,0.34);
        pollenLauncher.init(hwMap);
        pollenLauncher.setFlywheelPID(135,0,0.2,12.7);

        nectarLauncher.setGatePositions(0.18, 0.38);
        nectarLauncher.init(hwMap);
        nectarLauncher.setFlywheelPID(110,0,0,12.1);
    }

    /** Sets up and starts the Limelight. Only OpModes that use it call this. */
    public void initLimelight(HardwareMap hwMap, LimelightSystem.Alliance alliance) {
        limelight = new LimelightSystem(hwMap, alliance);
        limelight.start();
    }

    /** Safely grabs the latest hive vision data (returns empty data if Limelight wasn't initialized). */
    public LimelightSystem.HiveVisionData getHiveData() {
        if (limelight != null) {
            return limelight.getHiveData();
        }
        return new LimelightSystem.HiveVisionData();
    }

    public void stopAll() {
        drivetrain.stop();
        intake.stop();
        pollenLauncher.stop();
        nectarLauncher.stop();
        if (limelight != null) {
            limelight.stop();
        }
    }

    public void addTelemetry(Telemetry telemetry) {
        drivetrain.addTelemetry(telemetry);
        intake.addTelemetry(telemetry);
        pollenLauncher.addTelemetry(telemetry);
        nectarLauncher.addTelemetry(telemetry);

        if (limelight != null) {
            limelight.addTelemetry(telemetry, limelight.getHiveData());
        }
    }
}
