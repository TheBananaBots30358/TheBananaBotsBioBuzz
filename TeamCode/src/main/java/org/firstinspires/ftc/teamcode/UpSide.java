package org.firstinspires.ftc.teamcode;


import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Disabled

@Autonomous
public class UpSide extends OpMode {


    public enum state {
        shoot1, stopshoot1,
        drive_to_flower_1, flower_nudge_fwd_1, flower_nudge_back_1,
        drive_to_goal_1,
        cycle_1_spin_up, cycle_1_shoot,
        drive_to_flower_2, flower_nudge_fwd_2, flower_nudge_back_2,
        drive_to_goal_2,
        cycle_2_spin_up, cycle_2_shoot,
        return_to_shooting_spot, retry_spin_up, retry_shoot,
        park, done
    }


    private state current_state = state.done;
    private final PoseFactory pose_factory = PoseFactory.degrees();


    private final Pose start_pose = pose_factory.of(52, 9.3364, 270);
    private final Pose flower_control_pose = pose_factory.of(20, 46.75, 180);
    private final Pose flower_intake_pose = pose_factory.of(17.5, 46.75, 180);
    private final Pose flower_push_pose = pose_factory.of(12.5, 43.75, 180);
    private final Pose goal_control_1 = pose_factory.of(19.9383, 90.0549, 0);
    private final Pose goal_control_2 = pose_factory.of(56.4254, 118.7839, 0);
    private final Pose goal_score_pose = pose_factory.of(61, 130, 90);
    private final Pose flower_intake_pose_2 = pose_factory.of(48.0691, 118.3273, 90);
    private final Pose flower_nudge_pose_2 = pose_factory.of(45.0691, 123, 90);
    private final Pose flower_control_pose_2 = pose_factory.of(43.9561, 98.1724, 0);
    private final Pose park_pose = pose_factory.of(12, 116.872, 0);
    private final Pose park_control_pose = pose_factory.of(49.2363, 111.4036, 0);
    private final Pose return_control_pose = pose_factory.of(91.6201, 103.3095, 0);


    private Path start_to_flower_path;
    private Path flower_nudge_fwd_path;
    private Path flower_nudge_back_path;
    private Path flower_to_goal_path;
    private Path goal_to_flower_path_2;
    private Path flower_push_path_2;
    private Path flower_back_path_2;
    private Path flower_to_goal_path_2;
    private Path park_path;
    private Path return_to_shooting_path;


    private final Robot robot = new Robot();
    private Follower follower;
    private final ElapsedTime state_timer = new ElapsedTime();


    private static final int pollen_target_velo =
            (int) ConfigConstants.VALUES.POLLEN_VELOCITY;
    private static final double shoot_duration_sec = 3.5;


    private boolean action_triggered = false;


    @Override
    public void init() {
        robot.init(hardwareMap);
        follower = Constants.create(hardwareMap);
        follower.setPose(start_pose);


        start_to_flower_path = Paths.curve(start_pose, flower_control_pose, flower_intake_pose)
                .linear(start_pose, flower_intake_pose);


        flower_nudge_fwd_path = Paths.line(flower_intake_pose, flower_push_pose)
                .linear(flower_intake_pose, flower_push_pose);


        flower_nudge_back_path = Paths.line(flower_push_pose, flower_intake_pose)
                .linear(flower_push_pose, flower_intake_pose);


        flower_to_goal_path = Paths.curve(flower_intake_pose, goal_control_1, goal_control_2, goal_score_pose)
                .linear(flower_intake_pose, goal_score_pose);


        goal_to_flower_path_2 = Paths.line(goal_score_pose, flower_intake_pose_2)
                .linear(goal_score_pose, flower_intake_pose_2);


        flower_push_path_2 = Paths.line(flower_intake_pose_2, flower_nudge_pose_2)
                .linear(flower_intake_pose_2, flower_nudge_pose_2);


        flower_back_path_2 = Paths.line(flower_nudge_pose_2, flower_intake_pose_2)
                .linear(flower_nudge_pose_2, flower_intake_pose_2);


        flower_to_goal_path_2 = Paths.curve(flower_intake_pose_2, flower_control_pose_2, goal_score_pose)
                .linear(flower_intake_pose_2, goal_score_pose);


        park_path = Paths.curve(goal_score_pose, park_control_pose, park_pose)
                .linear(goal_score_pose, park_pose);


        return_to_shooting_path = Paths.curve(goal_score_pose, return_control_pose, start_pose)
                .linear(goal_score_pose, start_pose);
    }


    @Override
    public void start() {
        if (follower == null) {
            current_state = state.done;
            return;
        }


        close_gates();
        state_timer.reset();
        action_triggered = false;
        current_state = state.shoot1;
        robot.intake.toggleFlower();
    }


    @Override
    public void loop() {
        follower.update();


        switch (current_state) {
            case shoot1:
                spin_up_launchers();
                if (is_at_shooting_speed()) {
                    open_gates();
                    state_timer.reset();
                    current_state = state.stopshoot1;
                }
                break;


            case stopshoot1:
                spin_up_launchers();
                if (state_timer.seconds() >= shoot_duration_sec) {
                    close_gates();
                    follower.follow(start_to_flower_path);
                    action_triggered = false;
                    state_timer.reset();
                    current_state = state.drive_to_flower_1;
                }
                break;


            case drive_to_flower_1:
                if (!action_triggered && follower.completion() >= 0.25) {
                    robot.intake.lowerFlower();
                    robot.intake.start();
                    action_triggered = true;
                }
                if (!follower.following()) {
                    follower.follow(flower_nudge_fwd_path);
                    state_timer.reset();
                    current_state = state.flower_nudge_fwd_1;
                }
                break;


            case flower_nudge_fwd_1:
                if (!follower.following() && state_timer.milliseconds() > 2000) {
                    follower.follow(flower_nudge_back_path);
                    state_timer.reset();
                    current_state = state.flower_nudge_back_1;
                }
                break;


            case flower_nudge_back_1:
                if (!follower.following()) {
                    robot.intake.stop();
                    robot.intake.raiseFlower();
                    follower.follow(flower_to_goal_path);
                    action_triggered = false;
                    state_timer.reset();
                    current_state = state.drive_to_goal_1;
                }
                break;


            case drive_to_goal_1:
                if (follower.completion() >= 0.25) {
                    robot.intake.raiseFlower();
                }
                if (follower.completion() >= 0.40) {
                    spin_up_launchers();
                }
                if (!follower.following()) {
                    state_timer.reset();
                    if (!hiveTipped()) {
                        follower.follow(return_to_shooting_path);
                        current_state = state.return_to_shooting_spot;
                    } else {
                        current_state = state.cycle_2_spin_up;
                    }
                }
                break;


            case return_to_shooting_spot:
                if (!follower.following()) {
                    state_timer.reset();
                    current_state = state.retry_spin_up;
                }
                break;


            case retry_spin_up:
                spin_up_launchers();
                if (is_at_shooting_speed() || state_timer.seconds() > 2.0) {
                    open_gates();
                    state_timer.reset();
                    current_state = state.retry_shoot;
                }
                break;


            case retry_shoot:
                spin_up_launchers();
                if (state_timer.seconds() >= shoot_duration_sec) {
                    close_gates();
                    current_state = state.done;
                }
                break;


            case drive_to_flower_2:
                if (!action_triggered && follower.completion() >= 0.50) {
                    robot.intake.lowerFlower();
                    robot.intake.start();
                    action_triggered = true;
                }
                if (!follower.following()) {
                    follower.follow(flower_push_path_2);
                    state_timer.reset();
                    current_state = state.flower_nudge_fwd_2;
                }
                break;


            case flower_nudge_fwd_2:
                if (!follower.following() && state_timer.milliseconds() >= 3000) {
                    follower.follow(flower_back_path_2);
                    state_timer.reset();
                    current_state = state.flower_nudge_back_2;
                }
                break;


            case flower_nudge_back_2:
                if (!follower.following()) {
                    robot.intake.stop();
                    robot.intake.toggleFlower();
                    follower.follow(flower_to_goal_path_2);
                    action_triggered = false;
                    state_timer.reset();
                    current_state = state.drive_to_goal_2;
                }
                break;


            case drive_to_goal_2:
                if (follower.completion() >= 0.40) {
                    spin_up_launchers();
                }
                if (!follower.following()) {
                    state_timer.reset();
                    current_state = state.cycle_1_spin_up;
                }
                break;


            case cycle_1_spin_up:
                spin_up_launchers();
                if (is_at_shooting_speed()) {
                    open_gates();
                    state_timer.reset();
                    current_state = state.cycle_1_shoot;
                }
                break;


            case cycle_1_shoot:
                spin_up_launchers();
                if (state_timer.seconds() >= shoot_duration_sec) {
                    close_gates();
                    follower.follow(goal_to_flower_path_2);
                    action_triggered = false;
                    state_timer.reset();
                    current_state = state.drive_to_flower_2;
                }
                break;


            case cycle_2_spin_up:
                spin_up_launchers();
                if (is_at_shooting_speed() || state_timer.seconds() > 2.0) {
                    open_gates();
                    state_timer.reset();
                    current_state = state.cycle_2_shoot;
                }
                break;


            case cycle_2_shoot:
                spin_up_launchers();
                if (state_timer.seconds() >= shoot_duration_sec) {
                    close_gates();
                    follower.follow(park_path);
                    state_timer.reset();
                    current_state = state.park;
                }
                break;


            case park:
                if (!follower.following()) {
                    current_state = state.done;
                }
                break;


            case done:
                robot.stopAll();
                break;
        }


        telemetry.addData("State", current_state);
        telemetry.addData("State Time", "%.2f", state_timer.seconds());
        telemetry.addData("Pose", follower.pose());
        telemetry.addData("Hive Tipped", hiveTipped());
        telemetry.addData("Path Completion", "%.2f", follower.completion());
        robot.addTelemetry(telemetry);
    }


    @Override
    public void stop() {
        if (follower != null) {
            follower.stop();
        }
        robot.stopAll();
    }


    private boolean is_at_shooting_speed() {
        return robot.pollenLauncher.isReady();
    }


    private void spin_up_launchers() {
        robot.pollenLauncher.setVelocity(pollen_target_velo);
    }


    private void open_gates() {
        robot.pollenLauncher.openGate();
    }


    private void close_gates() {
        robot.pollenLauncher.closeGate();
    }


    private boolean hiveTipped() {
        return true;
    }
}