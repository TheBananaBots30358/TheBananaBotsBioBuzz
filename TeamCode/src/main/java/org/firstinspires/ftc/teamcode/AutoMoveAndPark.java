package org.firstinspires.ftc.teamcode;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous
public class AutoMoveAndPark extends LinearOpMode {

    private Follower follower;
    private final PoseFactory poseFactory = PoseFactory.degrees();
    private final Pose start = poseFactory.of(9.1177, 82.5109, 270);
    private final Pose park = poseFactory.of(9.0639, 92.5514, 270);
    private final Robot robot = new Robot();
    private boolean flowerRaised = false;

    @Override
    public void runOpMode() {
        robot.init(hardwareMap);
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        waitForStart();

        follower.follow(path());

        while (opModeIsActive()) {
            follower.update();

            if (!flowerRaised && (!follower.following() || follower.completion() >= 1.0)) {
                robot.intake.raiseFlower();
                flowerRaised = true;
            }

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
    }

    public Path path() {
        return Paths.line(start, park).linear(start, park);
    }
}
