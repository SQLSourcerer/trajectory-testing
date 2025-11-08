package mra.ftc.trajectories.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.math.RoundingMode;


public class VelocityTrajectoryPoint {
    private final double t;
    private final double v;
    private final double a;

    @JsonCreator
    public VelocityTrajectoryPoint(
            @JsonProperty("t") double t,
            @JsonProperty("v") double v,
            @JsonProperty("a") double a) {
        BigDecimal bd = new BigDecimal(t).setScale(6, RoundingMode.HALF_UP);
        this.t = bd.doubleValue();
        bd = new BigDecimal(v).setScale(6, RoundingMode.HALF_UP);
        this.v = bd.doubleValue();
        bd = new BigDecimal(a).setScale(6, RoundingMode.HALF_UP);
        this.a = bd.doubleValue();
    }

    public double getT() {
        return t;
    }

    public double getV() {
        return v;
    }

    public double getA() {
        return a;
    }
}
