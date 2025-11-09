package mra.ftc.trajectories.controller;

import mra.ftc.trajectories.model.SCurveVelocity;
import mra.ftc.trajectories.model.VelocityTrajectory;
import mra.ftc.trajectories.model.VelocityTrajectoryPoint;
import mra.ftc.trajectories.model.VelocityTrajectoryStats;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.IntStream;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
public class VelocityTrajectoryController {

    @GetMapping("/trajectory")
    public VelocityTrajectoryStats getVelocityTrajectory(
            @RequestParam double v0,
            @RequestParam double v1,
            @RequestParam double a0,
            @RequestParam double aMax,
            @RequestParam double jMax,
            @RequestParam int points) {
        SCurveVelocity trajectory = new SCurveVelocity(v0, v1, a0, aMax, jMax);
        double fullSeconds = Math.ceil(trajectory.getTotalTime());
        double dt = fullSeconds / (double) points;
        return new VelocityTrajectoryStats(trajectory.t1, trajectory.t2, trajectory.t3, trajectory.tf, trajectory.aPeak, IntStream.rangeClosed(0, points)
                .mapToObj((i) -> new VelocityTrajectoryPoint(dt * i, trajectory.getVelocity(dt * i), trajectory.getAcceleration(dt * i)))
                .toList());
    }
}
