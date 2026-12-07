package de.hwg.sep.cityreports;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.LocationManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import androidx.core.content.ContextCompat;
import androidx.core.location.LocationManagerCompat;
import androidx.core.os.CancellationSignal;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** One foreground lookup with one overall deadline. The Activity owns cancellation. */
public final class LocationLookup {
    public interface Listener {
        void found(double latitude, double longitude);

        void unavailable();
    }

    static final class Fix {
        final double latitude, longitude;
        final long ageMillis;

        Fix(double latitude, double longitude, long ageMillis) {
            this.latitude = latitude;
            this.longitude = longitude;
            this.ageMillis = ageMillis;
        }
    }

    interface Source {
        List<String> providers();

        void request(String provider, CancellationSignal cancellation, Consumer<Fix> callback);
    }

    private final Source source;
    private final long deadlineMillis, fallbackMillis;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private CancellationSignal signal;
    private Runnable timeout;
    private int generation;

    public LocationLookup(Context context) {
        this(new AndroidSource(context), 10000, 3000);
    }

    LocationLookup(Source source, long deadlineMillis, long fallbackMillis) {
        this.source = source;
        this.deadlineMillis = deadlineMillis;
        this.fallbackMillis = fallbackMillis;
    }

    public void cancel() {
        generation++;
        if (signal != null) {
            signal.cancel();
            signal = null;
        }
        if (timeout != null) handler.removeCallbacks(timeout);
    }

    public void start(Listener listener) {
        cancel();
        int current = generation;
        timeout =
                () -> {
                    if (current == generation) {
                        cancel();
                        listener.unavailable();
                    }
                };
        handler.postDelayed(timeout, deadlineMillis);
        next(source.providers(), 0, current, listener);
    }

    private void next(List<String> providers, int index, int current, Listener listener) {
        if (current != generation) return;
        if (index >= providers.size()) {
            cancel();
            listener.unavailable();
            return;
        }
        signal = new CancellationSignal();
        CancellationSignal request = signal;
        if (index + 1 < providers.size())
            handler.postDelayed(
                    () -> {
                        if (current == generation && signal == request) {
                            request.cancel();
                            next(providers, index + 1, current, listener);
                        }
                    },
                    fallbackMillis);
        try {
            source.request(
                    providers.get(index),
                    request,
                    location -> {
                        if (current != generation || signal != request) return;
                        if (location != null
                                && LocationRules.usable(
                                        location.latitude,
                                        location.longitude,
                                        location.ageMillis)) {
                            cancel();
                            listener.found(location.latitude, location.longitude);
                        } else next(providers, index + 1, current, listener);
                    });
        } catch (SecurityException | IllegalArgumentException e) {
            next(providers, index + 1, current, listener);
        }
    }

    private static final class AndroidSource implements Source {
        private final Context context;
        private final LocationManager manager;

        AndroidSource(Context context) {
            this.context = context;
            manager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        }

        public List<String> providers() {
            List<String> providers = new ArrayList<>();
            if (ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.ACCESS_COARSE_LOCATION)
                            != PackageManager.PERMISSION_GRANTED
                    && ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.ACCESS_FINE_LOCATION)
                            != PackageManager.PERMISSION_GRANTED) return providers;
            if (manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER))
                providers.add(LocationManager.NETWORK_PROVIDER);
            if (manager.isProviderEnabled(LocationManager.GPS_PROVIDER))
                providers.add(LocationManager.GPS_PROVIDER);
            return providers;
        }

        public void request(
                String provider, CancellationSignal cancellation, Consumer<Fix> callback) {
            if (ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.ACCESS_COARSE_LOCATION)
                            != PackageManager.PERMISSION_GRANTED
                    && ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.ACCESS_FINE_LOCATION)
                            != PackageManager.PERMISSION_GRANTED) {
                callback.accept(null);
                return;
            }
            LocationManagerCompat.getCurrentLocation(
                    manager,
                    provider,
                    cancellation,
                    ContextCompat.getMainExecutor(context),
                    location ->
                            callback.accept(
                                    location == null
                                            ? null
                                            : new Fix(
                                                    location.getLatitude(),
                                                    location.getLongitude(),
                                                    (SystemClock.elapsedRealtimeNanos()
                                                                    - location
                                                                            .getElapsedRealtimeNanos())
                                                            / 1000000)));
        }
    }
}
