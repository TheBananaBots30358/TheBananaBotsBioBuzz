package org.firstinspires.ftc.teamcode;
import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.teamcode.limelight.LimelightSystem;
import org.firstinspires.ftc.teamcode.pedro.Constants;
@Autonomous
public class kevinPath extends OpMode {
    public enum PathState {
        shoot1,
        gotoFlower1,
        gotoGoal2,
        shoot2,
        gotoFlower2,
        backtoGoal2,
        shoot3,
        park,
        done
    }
    private PathState pathState = PathState.done;
    private final PoseFactory poseFactory = PoseFactory.degrees();
    private final Pose start = poseFactory.of(56, 8, 270);
    private final Pose flower1end = poseFactory.of(15, 46.75, 180);
    private final Pose goalEnd = poseFactory.of(63.3, 133, 90);
    private final Pose goalControl = poseFactory.of(30.1, 97, 0);
    private final Pose flower2end = poseFactory.of(46.75, 129, 90);
    private final Pose flower2control = poseFactory.of(45, 114, 0);
    private final Pose goalControl2 = poseFactory.of(56.0028, 117.2424, 0);
    private final Pose parkPose = poseFactory.of(10.7, 90, 0);
    private final Pose flower1enderror = poseFactory.of(15, 46.75, 180);
    private final Pose goalenderror = poseFactory.of(56, 8, 270);
    private final Pose flower2enderror = poseFactory.of(46.7917, 128.2833, 90);
    private final Pose flower2control1error = poseFactory.of(0, 70.75, 0);
    private final Pose flower2control2error = poseFactory.of(40.4847, 103.321, 0);
    private final Pose flower2control3error = poseFactory.of(46.9771, 106.1869, 0);
    private final Pose goal2enderror = poseFactory.of(58.3339, 128.28, 90);
    private final Pose goal2controlerror = poseFactory.of(52.6682, 107.1263, 0);
    private final Pose parkenderror = poseFactory.of(11.6589, 125.8613, 0);
    private final Pose parkcontrolerror = poseFactory.of(49.1206, 94.6946, 0);
    public Path goal1toflower1() { return Paths.line(start, flower1end); }
    public Path flower1togoal2() { return Paths.curve(flower1end, goalControl, goalEnd); }
    public Path goal2toflower2() { return Paths.curve(goalEnd, flower2control, flower2end); }
    public Path flower2togoal2() { return Paths.curve(flower2end, goalControl2, goalEnd); }
    public Path goal2topark() { return Paths.line(goalEnd, parkPose); }
    public Path path1error() { return Paths.line(start, flower1enderror); }
    public Path path2error() { return Paths.line(flower1enderror, goalenderror); }
    public Path path3error() { return Paths.curve(goalenderror, flower2control1error, flower2control2error, flower2control3error, flower2enderror); }
    public Path path4error() { return Paths.curve(flower2enderror, goal2controlerror, goal2enderror); }
    public Path path5error() { return Paths.curve(goal2enderror, parkcontrolerror, parkenderror); }
    private final Robot robot = new Robot();
    private Follower follower;
    private final ElapsedTime stateTimer = new ElapsedTime();
    private final ElapsedTime autoTimer = new ElapsedTime();
    private LimelightSystem vision;
    private boolean isHappyPath = false;
    private boolean gateOpened = false;
    private boolean intakeLowered = false;
    private static final double PATH_DONE_T = 0.98;
    private static final double SHOOT_TIMEOUT = 3.0;
    private static final double GATE_OPEN_TIME = 0.6;
    private static final double MOVE_TIMEOUT = 5.5;
    private static final double MATCH_ABORT_TIME = 29.2;
    @Override
    public void init() {
        robot.init(hardwareMap);
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        vision = new LimelightSystem(hardwareMap, LimelightSystem.Alliance.BLUE);
        robot.pollenLauncher.setGatePositions(0.6, 0.2);
    }
    @Override
    public void start() {
        if (follower == null) {
            pathState = PathState.done;
            return;
        }
        autoTimer.reset();
        stateTimer.reset();
        robot.pollenLauncher.closeGate();
        spinUpLaunchers();
        robot.intake.raiseFlower();
        pathState = PathState.shoot1;
    }
    @Override
    public void loop() {
        follower.update();
        if (autoTimer.seconds() >= MATCH_ABORT_TIME && pathState != PathState.done) {
            follower.stop();
            pathState = PathState.done;
        }
        switch (pathState) {
            case shoot1:
                if (!gateOpened && (robot.pollenLauncher.isReady() || stateTimer.seconds() >= SHOOT_TIMEOUT)) {
                    robot.pollenLauncher.openGate();
                    gateOpened = true;
                    stateTimer.reset();
                } else if (gateOpened && stateTimer.seconds() >= GATE_OPEN_TIME) {
                    robot.pollenLauncher.closeGate();
                    gateOpened = false;
                    isHappyPath = checkHiveTipped();
                    follower.follow(isHappyPath ? goal1toflower1() : path1error());
                    transitionTo(PathState.gotoFlower1);
                }
                break;
            case gotoFlower1:
                if (!intakeLowered) {
                    robot.intake.lowerFlower();
                    robot.intake.start();
                    intakeLowered = true;
                }
                if (isMoveFinished()) {
                    follower.follow(isHappyPath ? flower1togoal2() : path2error());
                    transitionTo(PathState.gotoGoal2);
                }
                break;
            case gotoGoal2:
                if (isMoveFinished()) {
                    if (!isHappyPath) {
                        follower.follow(path3error());
                    }
                    transitionTo(PathState.shoot2);
                }
                break;
            case shoot2:
                if (!isHappyPath && !isMoveFinished()) {
                    break;
                }
                if (!gateOpened && (robot.pollenLauncher.isReady() || stateTimer.seconds() >= SHOOT_TIMEOUT)) {
                    robot.pollenLauncher.openGate();
                    gateOpened = true;
                    stateTimer.reset();
                } else if (gateOpened && stateTimer.seconds() >= GATE_OPEN_TIME) {
                    robot.pollenLauncher.closeGate();
                    gateOpened = false;
                    follower.follow(isHappyPath ? goal2toflower2() : path4error());
                    transitionTo(PathState.gotoFlower2);
                }
                break;
            case gotoFlower2:
                if (isMoveFinished()) {
                    follower.follow(isHappyPath ? flower2togoal2() : path5error());
                    transitionTo(PathState.backtoGoal2);
                }
                break;
            case backtoGoal2:
                if (isMoveFinished()) {
                    transitionTo(PathState.shoot3);
                }
                break;
            case shoot3:
                if (!gateOpened && (robot.pollenLauncher.isReady() || stateTimer.seconds() >= SHOOT_TIMEOUT)) {
                    robot.pollenLauncher.openGate();
                    gateOpened = true;
                    stateTimer.reset();
                } else if (gateOpened && stateTimer.seconds() >= GATE_OPEN_TIME) {
                    robot.pollenLauncher.closeGate();
                    gateOpened = false;
                    if (isHappyPath) {
                        follower.follow(goal2topark());
                    }
                    transitionTo(PathState.park);
                }
                break;
            case park:
                if (!isHappyPath || isMoveFinished()) {
                    transitionTo(PathState.done);
                }
                break;
            case done:
                robot.stopAll();
                break;
        }
        telemetry.addData("state", pathState);
        telemetry.addData("mode", isHappyPath ? "HAPPY" : "ERROR");
        telemetry.addData("state time", "%.2f", stateTimer.seconds());
        telemetry.addData("pose", follower.pose());
        robot.addTelemetry(telemetry);
    }
    @Override
    public void stop() {
        if (follower != null) {
            follower.stop();
        }
        robot.stopAll();
    }
    private boolean checkHiveTipped() {
        if (vision == null) return false;
        LimelightSystem.HiveVisionData data = vision.getHiveData();
        return data != null && data.isTipped;
    }
    private boolean isMoveFinished() {
        return !follower.following()
                || follower.completion() >= PATH_DONE_T
                || stateTimer.seconds() >= MOVE_TIMEOUT;
    }
    private void transitionTo(PathState nextState) {
        stateTimer.reset();
        pathState = nextState;
    }
    private void spinUpLaunchers() {
        robot.pollenLauncher.setVelocity(ConfigConstants.VALUES.POLLEN_VELOCITY);
    }
}