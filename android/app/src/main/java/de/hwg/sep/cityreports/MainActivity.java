package de.hwg.sep.cityreports;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.MapTileProviderBase;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.MapEventsOverlay;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.events.MapEventsReceiver;
import java.io.File;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private ReportViewModel model;
    private MapView map;
    private Marker marker;
    private LocationLookup lookup;
    private TextView locationFeedback;
    private final ActivityResultLauncher<String[]> permission=registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                if(Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_COARSE_LOCATION))
                        || Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION))) locate();
                else locationFeedback.setText("Kein Standortzugriff. Wählen Sie den Ort auf der Karte.");
            });
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        model=new ViewModelProvider(this).get(ReportViewModel.class);
        Configuration.getInstance().setUserAgentValue(getPackageName());
        Configuration.getInstance().setOsmdroidBasePath(new File(getCacheDir(),"map"));
        Configuration.getInstance().setOsmdroidTileCache(new File(getCacheDir(),"map/tiles"));
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),(v,insets) -> {
            var bars=insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left,bars.top,bars.right,bars.bottom); return insets;
        });
        ViewCompat.setAccessibilityHeading(findViewById(R.id.heading),true);
        new androidx.core.view.WindowInsetsControllerCompat(getWindow(),findViewById(R.id.main)).setAppearanceLightNavigationBars(true);
        locationFeedback=findViewById(R.id.location_feedback);
        lookup=new LocationLookup(this);
        map=findViewById(R.id.map); map.setTileSource(TileSourceFactory.MAPNIK); map.setMultiTouchControls(true);
        map.getController().setZoom(16.0); map.getController().setCenter(new GeoPoint(model.latitude(),model.longitude()));
        map.setTilesScaledToDpi(true);
        marker=new Marker(map); marker.setIcon(ContextCompat.getDrawable(this,R.drawable.map_pin)); marker.setAnchor(Marker.ANCHOR_CENTER,Marker.ANCHOR_BOTTOM); marker.setInfoWindow(null);
        map.getOverlays().add(new MapEventsOverlay(new MapEventsReceiver() {
            public boolean singleTapConfirmedHelper(GeoPoint point) {
                lookup.cancel(); model.select(point.getLatitude(),point.getLongitude()); renderPosition();
                locationFeedback.setText(""); return true;
            }
            public boolean longPressHelper(GeoPoint point) { return false; }
        }));
        map.setOnTouchListener((v,event) -> { v.getParent().requestDisallowInterceptTouchEvent(true); return false; });
        map.getTileProvider().getTileRequestCompleteHandlers().add(new android.os.Handler(getMainLooper(),message -> {
            TextView feedback=findViewById(R.id.tile_feedback);
            if(message.what==MapTileProviderBase.MAPTILE_FAIL_ID) feedback.setText("Kartenkacheln nicht verfügbar. Ein gewählter Ort bleibt erhalten.");
            else if(message.what==MapTileProviderBase.MAPTILE_SUCCESS_ID) feedback.setText("");
            return false;
        }));
        findViewById(R.id.location).setOnClickListener(v -> {
            if(ContextCompat.checkSelfPermission(this,Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED) locate();
            else permission.launch(new String[]{Manifest.permission.ACCESS_COARSE_LOCATION,Manifest.permission.ACCESS_FINE_LOCATION});
        });
        renderPosition();
    }
    private void locate() {
        locationFeedback.setText("Standort wird gesucht …");
        lookup.start(new LocationLookup.Listener() {
            public void found(double latitude,double longitude) {
                model.select(latitude,longitude); renderPosition(); map.getController().animateTo(new GeoPoint(latitude,longitude));
                locationFeedback.setText("Standort übernommen. Sie können den Ort auf der Karte korrigieren.");
            }
            public void unavailable() { locationFeedback.setText("Standort nicht verfügbar. Wählen Sie den Ort auf der Karte."); }
        });
    }
    private void renderPosition() {
        if(model.hasPosition()) {
            marker.setPosition(new GeoPoint(model.latitude(),model.longitude()));
            if(!map.getOverlays().contains(marker)) map.getOverlays().add(marker);
            ((TextView)findViewById(R.id.coordinates)).setText(String.format(Locale.GERMANY,"Gewählter Ort: %.6f, %.6f",model.latitude(),model.longitude()));
            map.invalidate();
        }
    }
    @Override protected void onResume() { super.onResume(); map.onResume(); }
    @Override protected void onPause() { lookup.cancel(); locationFeedback.setText(""); map.onPause(); super.onPause(); }
    @Override protected void onDestroy() { lookup.cancel(); map.onDetach(); super.onDestroy(); }
}
