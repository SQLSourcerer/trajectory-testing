package mra.ftc.trajectories.model;

public class SCurveVelocity implements VelocityTrajectory {
    public final double v0, v1, a0, aMax, jMax;
    public final double t1, t2, t3, tf;
    public final double aPeak;
    private final double dir;  // +1 = accelerating, -1 = decelerating
    private final boolean trivial;  // true if v0 == v1

    public SCurveVelocity(double v0, double v1, double a0, double aMax, double jMax) {
        this.v0 = v0;
        this.v1 = v1;
        this.a0 = a0;
        this.aMax = Math.abs(aMax);
        this.jMax = Math.abs(jMax);

        this.dir = Math.signum(v1 - v0);
        double dv = Math.abs(v1 - v0);

        // Check for trivial trajectory
        if (dv < 1e-6) {
            trivial = true;
            t1 = 0;
            t2 = 0;
            t3 = 0;
            tf = 0.0;
            aPeak = 0.0;
            return;
        }

        trivial = false;

        // Assume full acceleration first
        double t1tmp = (aMax - a0) / jMax;
        double t3tmp = aMax / jMax;
        double dvFull = 0.5 * (a0 + aMax) * t1tmp + 0.5 * aMax * t3tmp;
        double t2tmp = (dv - dvFull) / aMax;

        if (t2tmp < 0) {
            // Triangular (never reach full aMax)
            t2tmp = 0;
            double aPeakLocal = Math.sqrt(a0 * a0 + 2 * jMax * dv);
            double t1Local = (aPeakLocal - a0) / jMax;
            double t3Local = aPeakLocal / jMax;
            this.aPeak = aPeakLocal;
            this.t1 = t1Local;
            this.t2 = 0;
            this.t3 = t3Local;
        } else {
            this.aPeak = aMax;
            this.t1 = t1tmp;
            this.t2 = t2tmp;
            this.t3 = t3tmp;
        }

        this.tf = t1 + t2 + t3;
    }

    @Override
    public double getAcceleration(double t) {
        if (trivial) return 0;

        double a;
        if (t < 0) a = a0;
        else if (t < t1) a = a0 + jMax * t;
        else if (t < t1 + t2) a = aPeak;
        else if (t < tf) a = aPeak - jMax * (t - t1 - t2);
        else a = 0;
        return dir * a;
    }

    @Override
    public double getVelocity(double t) {
        if (trivial) return v1;
        if (t <= 0) return v0;
        double v;
        if (t < t1)
            v = v0 + a0 * t + 0.5 * jMax * t * t;
        else if (t < t1 + t2)
            v = v0 + (a0 + aPeak) * t1 / 2 + aPeak * (t - t1);
        else if (t < tf) {
            double dt3 = t - t1 - t2;
            double v2 = v0 + (a0 + aPeak) * t1 / 2 + aPeak * t2;
            v = v2 + aPeak * dt3 - 0.5 * jMax * dt3 * dt3;
        } else v = v1;
        return v0 + dir * Math.abs(v - v0);
    }

    @Override
    public double getTotalTime() {
        return tf;
    }

    @Override
    public boolean isZeroJerk(double t) {
        return trivial || t <= 0 || (t >= t1 && t < t1 + t2) || t > tf;
    }
}
