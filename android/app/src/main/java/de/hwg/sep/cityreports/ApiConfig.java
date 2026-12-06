package de.hwg.sep.cityreports;

/** Central place for backend connection settings. */
public final class ApiConfig {

    // Dev setup uses `adb reverse tcp:8080 tcp:8080`, which tunnels the emulator's
    // own localhost:8080 to the host Mac's localhost:8080. Re-run that adb command
    // after each emulator cold boot (the tunnel does not survive a restart).
    // A USB device can use the same adb reverse route. The API binds loopback.
    public static final String BASE_URL = "http://127.0.0.1:8080";

    private ApiConfig() {}
}
