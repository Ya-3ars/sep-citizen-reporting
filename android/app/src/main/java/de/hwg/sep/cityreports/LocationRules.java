package de.hwg.sep.cityreports;

public final class LocationRules {
    private LocationRules() {}

    public static boolean usable(double latitude, double longitude, long ageMillis) {
        return Double.isFinite(latitude)
                && Double.isFinite(longitude)
                && Math.abs(latitude) <= 90
                && Math.abs(longitude) <= 180
                && ageMillis >= 0
                && ageMillis <= 120000;
    }
}
