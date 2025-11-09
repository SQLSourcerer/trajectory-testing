package mra.ftc.trajectories.model;

/**
 * Generates a jerk-limited (S-curve) velocity trajectory between two velocities,
 * given a starting acceleration, max acceleration, and max jerk limits.
 *
 * Handles:
 *  - Positive and negative Δv (acceleration and deceleration)
 *  - Nonzero starting acceleration
 *  - Very small Δv cases (smooth overshoot when unavoidable)
 *  - Continuous (C¹) velocity and acceleration
 */
public class SCurveVelocity implements VelocityTrajectory {
    public final double v0, v1, a0, aMax, jMax;
    public final double t1, t2, t3, tf;
    public final double aPeak;
    private final double dir;        // +1 if accelerating, -1 if decelerating
    private final boolean trivial;   // true if v0 ≈ v1
    private final boolean singlePhase; // true if only one jerk phase used

    /**
     * Constructs a jerk-limited velocity trajectory between two velocities.
     *
     * <p>This constructor automatically determines whether to use a
     * full (trapezoidal), triangular, or single-phase motion profile
     * based on the relationship between the input parameters and the
     * achievable velocity change under the specified jerk and acceleration limits.</p>
     *
     * @param v0   Initial velocity (units: same as output velocity, e.g. m/s)
     * @param v1   Target (final) velocity
     * @param a0   Initial acceleration (can be positive or negative)
     * @param aMax Maximum magnitude of acceleration allowed (≥ 0)
     * @param jMax Maximum magnitude of jerk allowed (≥ 0)
     *
     *             <p><b>Behavior:</b></p>
     *             <ul>
     *               <li>If {@code |v1 - v0|} ≈ 0, the trajectory is trivial (no motion).</li>
     *               <li>If {@code Δv} is large enough to reach {@code aMax}, a full trapezoidal
     *                   jerk-limited profile is used.</li>
     *               <li>If {@code Δv} is moderate, a triangular profile is used (never reaches {@code aMax}).</li>
     *               <li>If {@code Δv} is too small for the initial acceleration to be brought to zero
     *                   within jerk limits, a single jerk phase is used. This may produce a small
     *                   smooth overshoot in velocity.</li>
     *             </ul>
     *
     *             <p>The trajectory is direction-independent: both acceleration and deceleration motions
     *             are supported. All internal calculations are done in a normalized, positive-motion frame,
     *             and the result is mirrored according to the sign of {@code v1 - v0}.</p>
     */
    public SCurveVelocity(double v0, double v1, double a0, double aMax, double jMax) {
        this.v0 = v0;
        this.v1 = v1;
        this.a0 = a0;
        this.aMax = Math.abs(aMax);
        this.jMax = Math.abs(jMax);

        this.dir = Math.signum(v1 - v0);
        double dv = Math.abs(v1 - v0);

        // --- Trivial case: no velocity change ---
        if (dv < 1e-9) {
            trivial = true;
            singlePhase = false;
            t1 = t2 = t3 = tf = aPeak = 0.0;
            return;
        }

        trivial = false;

        // Always work in a normalized "positive motion" frame
        double a0dir = Math.abs(a0);

        // --- Determine if it's too small to null a0 within jerk limits ---
        double dv_to_zero_accel = 0.5 * a0dir * a0dir / jMax;
        if (dv < dv_to_zero_accel && a0dir > 1e-9) {
            // Single-phase motion: constant jerk to reduce acceleration
            singlePhase = true;

            double disc = a0dir * a0dir - 2 * jMax * dv;
            if (disc < 0) disc = 0;
            double tActual = (a0dir - Math.sqrt(disc)) / jMax;

            this.t1 = tActual;
            this.t2 = 0;
            this.t3 = 0;
            this.tf = tActual;
            this.aPeak = Math.max(0.0, a0dir - jMax * tActual);
            return;
        }

        singlePhase = false;

        // --- Decide whether to jerk up (increase accel) or down (decrease accel) first ---
        boolean jerkUpFirst = (dv > dv_to_zero_accel);
        double jerkSign = jerkUpFirst ? 1.0 : -1.0;
        double jEff = jerkSign * jMax;

        // --- Try full aMax motion ---
        double aTarget = jerkUpFirst ? aMax : 0.0;
        double t1tmp = (aTarget - a0dir) / jEff;
        double t3tmp = aTarget / jMax; // symmetric fall
        if (t1tmp < 0) t1tmp = 0;

        // Velocity change from full (trapezoidal) motion
        double dvFull = 0.5 * (a0dir + aTarget) * Math.abs(t1tmp) + 0.5 * aTarget * t3tmp;
        double t2tmp = (dv - dvFull) / Math.max(aTarget, 1e-9);

        double aPeakLocal, t1Local, t2Local, t3Local;

        if (t2tmp < 0) {
            // --- Triangular profile (never reach full aMax) ---
            t2Local = 0;
            aPeakLocal = Math.sqrt(0.5 * (a0dir * a0dir + 2 * jMax * dv));
            t1Local = Math.abs((aPeakLocal - a0dir) / jMax);
            t3Local = Math.abs(aPeakLocal / jMax);
        } else {
            // --- Full trapezoidal profile ---
            aPeakLocal = aTarget;
            t1Local = Math.abs(t1tmp);
            t2Local = t2tmp;
            t3Local = t3tmp;
        }

        this.aPeak = aPeakLocal;
        this.t1 = t1Local;
        this.t2 = t2Local;
        this.t3 = t3Local;
        this.tf = t1 + t2 + t3;
    }

    @Override
    public double getAcceleration(double t) {
        if (trivial) return 0;

        double a;
        if (singlePhase) {
            if (t < 0) a = a0;
            else if (t < tf) a = a0 - Math.signum(a0) * jMax * t;
            else a = 0;
            return dir * a;
        }

        if (t < 0) a = a0;
        else if (t < t1) a = a0 + Math.signum(aMax - a0) * jMax * t;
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
        if (singlePhase) {
            if (t < tf)
                v = v0 + a0 * t - 0.5 * Math.signum(a0) * jMax * t * t;
            else
                v = v0 + a0 * tf - 0.5 * Math.signum(a0) * jMax * tf * tf;
            return v0 + dir * Math.abs(v - v0);
        }

        // Multi-phase
        if (t < t1)
            v = v0 + a0 * t + 0.5 * Math.signum(aMax - a0) * jMax * t * t;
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
        return trivial || singlePhase ||
                t <= 0 || (t >= t1 && t < t1 + t2) || t > tf;
    }
}
