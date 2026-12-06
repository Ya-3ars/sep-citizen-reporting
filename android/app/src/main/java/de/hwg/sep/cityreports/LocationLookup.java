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

/** One foreground lookup with one overall deadline. The Activity owns cancellation. */
public final class LocationLookup {
    public interface Listener { void found(double latitude,double longitude); void unavailable(); }
    private final Context context;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private CancellationSignal signal;
    private Runnable timeout;
    private int generation;
    public LocationLookup(Context context) { this.context=context; }
    public void cancel() {
        generation++;
        if (signal!=null) { signal.cancel(); signal=null; }
        if (timeout!=null) handler.removeCallbacks(timeout);
    }
    public void start(Listener listener) {
        cancel(); int current=generation;
        var manager=(LocationManager)context.getSystemService(Context.LOCATION_SERVICE);
        List<String> providers=new ArrayList<>();
        if (manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) providers.add(LocationManager.NETWORK_PROVIDER);
        if (manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) providers.add(LocationManager.GPS_PROVIDER);
        timeout=() -> { if(current==generation) { cancel(); listener.unavailable(); } };
        handler.postDelayed(timeout,10000);
        next(manager,providers,0,current,listener);
    }
    private void next(LocationManager manager,List<String> providers,int index,int current,Listener listener) {
        if(current!=generation) return;
        if(index>=providers.size()) { cancel(); listener.unavailable(); return; }
        if(ContextCompat.checkSelfPermission(context,Manifest.permission.ACCESS_COARSE_LOCATION)!=PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(context,Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED) {
            cancel(); listener.unavailable(); return;
        }
        signal=new CancellationSignal();
        CancellationSignal request=signal;
        if(index+1<providers.size()) handler.postDelayed(() -> {
            if(current==generation && signal==request) { request.cancel(); next(manager,providers,index+1,current,listener); }
        },3000);
        try {
            LocationManagerCompat.getCurrentLocation(manager,providers.get(index),signal,ContextCompat.getMainExecutor(context),location -> {
                if(current!=generation || signal!=request) return;
                if(location!=null && LocationRules.usable(location.getLatitude(),location.getLongitude(),
                        (SystemClock.elapsedRealtimeNanos()-location.getElapsedRealtimeNanos())/1000000)) {
                    cancel(); listener.found(location.getLatitude(),location.getLongitude());
                } else next(manager,providers,index+1,current,listener);
            });
        } catch(SecurityException | IllegalArgumentException e) { next(manager,providers,index+1,current,listener); }
    }
}
