package midvightmirage.payload.util.enums;

import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.NonNull;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

public enum Easing implements StringRepresentable {
    LINEAR(x -> x),

    IN_BACK   (x -> 2.70158 * x * x * x - 1.70158 * x * x),
    IN_BOUNCE (x -> 1 - easeOutBounce(1 - x)),
    IN_CIRC   (x -> 1 - Math.sqrt(1 - Math.pow(x, 2))),
    IN_CUBIC  (x -> x * x * x),
    IN_ELASTIC(x -> x == 0 ? 0 : x == 1 ? 1 : -Math.pow(2, 10 * x - 10) * Math.sin((x * 10 - 10.75) * ((2 * Math.PI) / 3))),
    IN_EXPO   (x -> x == 0 ? 0 : Math.pow(2, 10 * x - 10)),
    IN_QUAD   (x -> x * x),
    IN_QUART  (x -> x * x * x * x),
    IN_QUINT  (x -> x * x * x * x * x),
    IN_SINE   (x -> 1 - Math.cos((x * Math.PI) / 2)),

    OUT_BACK   (x -> 1 + 2.70158 * Math.pow(x - 1, 3) + 1.70158 * Math.pow(x - 1, 2)),
    OUT_BOUNCE (Easing::easeOutBounce),
    OUT_CIRC   (x -> Math.sqrt(1 - Math.pow(x - 1, 2))),
    OUT_CUBIC  (x -> 1 - Math.pow(1 - x, 3)),
    OUT_ELASTIC(x -> x == 0 ? 0 : x == 1 ? 1 : Math.pow(2, -10 * x) * Math.sin((x * 10 - 0.75) * ((2 * Math.PI) / 3)) + 1),
    OUT_EXPO   (x -> x == 1 ? 1 : 1 - Math.pow(2, -10 * x)),
    OUT_QUAD   (x -> 1 - (1 - x) * (1 - x)),
    OUT_QUART  (x -> 1 - Math.pow(1 - x, 4)),
    OUT_QUINT  (x -> 1 - Math.pow(1 - x, 5)),
    OUT_SINE   (x -> Math.sin((x * Math.PI) / 2)),

    IN_OUT_BACK   (x -> x < 0.5 ? (Math.pow(2 * x, 2) * (3.5949095 * 2 * x - 2.5949095)) / 2 : (Math.pow(2 * x - 2, 2) * (3.5949095 * (x * 2 - 2) + 2.5949095) + 2) / 2),
    IN_OUT_BOUNCE (x -> x < 0.5 ? (1 - easeOutBounce(1 - 2 * x)) / 2 : (1 + easeOutBounce(2 * x - 1)) / 2),
    IN_OUT_CIRC   (x -> x < 0.5 ? (1 - Math.sqrt(1 - Math.pow(2 * x, 2))) / 2 : (Math.sqrt(1 - Math.pow(-2 * x + 2, 2)) + 1) / 2),
    IN_OUT_CUBIC  (x -> x < 0.5 ? 4 * x * x * x : 1 - Math.pow(-2 * x + 2, 3) / 2),
    IN_OUT_ELASTIC(x -> x == 0 ? 0 : x == 1 ? 1 : x < 0.5 ? -(Math.pow(2, 20 * x - 10) * Math.sin((20 * x - 11.125) * ((2 * Math.PI) / 4.5))) / 2 : (Math.pow(2, -20 * x + 10) * Math.sin((20 * x - 11.125) * ((2 * Math.PI) / 4.5))) / 2 + 1),
    IN_OUT_EXPO  (x -> x == 0 ? 0 : x == 1 ? 1 : x < 0.5 ? Math.pow(2, 20 * x - 10) / 2 : (2 - Math.pow(2, -20 * x + 10)) / 2),
    IN_OUT_QUAD  (x -> x < 0.5 ? 2 * x * x : 1 - Math.pow(-2 * x + 2, 2) / 2),
    IN_OUT_QUART (x -> x < 0.5 ? 8 * x * x * x * x : 1 - Math.pow(-2 * x + 2, 4) / 2),
    IN_OUT_QUINT (x -> x < 0.5 ? 16 * x * x * x * x * x : 1 - Math.pow(-2 * x + 2, 5) / 2),
    IN_OUT_SINE  (x -> -(Math.cos(Math.PI * x) - 1) / 2);

    private static double easeOutBounce(double x) {
        var n1 = 7.5625;
        var d1 = 2.75;

        if (x < 1 / d1) {
            return n1 * x * x;
        } else if (x < 2 / d1) {
            return n1 * (x -= 1.5 / d1) * x + 0.75;
        } else if (x < 2.5 / d1) {
            return n1 * (x -= 2.25 / d1) * x + 0.9375;
        } else {
            return n1 * (x -= 2.625 / d1) * x + 0.984375;
        }

    }

    private final Function<Double, Double> easingFunction;

    Easing(Function<Double, Double> easingFunction) {
        this.easingFunction = easingFunction;
    }

    public double getEasedValue(double t) {
        return easingFunction.apply(t);
    }

    /*
    public float getEasedValue(float t) {
        return (float) getEasedValue((double) t);
    }
     */

    public double getEasedValue(double t, double min, double max) {
        return min + (getEasedValue(t) * (max - min));
    }

    public float getEasedValue(float t, float min, float max) {
        return (float) getEasedValue(t, min, (double) max);
    }

    @Override
    public @NonNull String getSerializedName() {
        return this.name().toLowerCase();
    }

    public static List<String> getNameList() {
        return Arrays.stream(values()).map(Easing::getSerializedName).toList();
    }

    public static Easing fromString(String string) {
        return valueOf(string.toUpperCase());
    }
}
