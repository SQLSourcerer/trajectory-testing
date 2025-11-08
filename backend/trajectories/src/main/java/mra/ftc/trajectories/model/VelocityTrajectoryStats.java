package mra.ftc.trajectories.model;

import java.util.List;

public class VelocityTrajectoryStats {
    private final double t1, t2, t3, tf, aPeak;
    private final List<VelocityTrajectoryPoint> points;

    public VelocityTrajectoryStats(double t1, double t2, double t3, double tf, double aPeak, List<VelocityTrajectoryPoint> points) {
        this.t1 = t1;
        this.t2 = t2;
        this.t3 = t3;
        this.tf = tf;
        this.aPeak = aPeak;
        this.points = points;
    }

    public double getT1() {
        return t1;
    }

    public double getT2() {
        return t2;
    }

    public double getT3() {
        return t3;
    }

    public double getTf() {
        return tf;
    }

    public double getaPeak() {
        return aPeak;
    }

    public List<VelocityTrajectoryPoint> getPoints() {
        return points;
    }
}
