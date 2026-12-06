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
    private android.widget.EditText description;
    private android.widget.Spinner category;
    private boolean rendering;
    private String previewPath="";
    private final ActivityResultLauncher<String> picker=registerForActivityResult(new ActivityResultContracts.GetContent(),uri -> {
        if(uri!=null) model.preparePhoto(uri);
    });
    private final ActivityResultLauncher<android.net.Uri> camera=registerForActivityResult(new ActivityResultContracts.TakePicture(),success -> {
        String path=model.text("camera");
        if(success && !path.isEmpty()) model.preparePhoto(android.net.Uri.fromFile(new File(path)));
        else if(!path.isEmpty()) { new File(path).delete(); model.state.remove("camera"); }
    });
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
                if(model.locked() || model.busy()) return true;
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
        setupForm();
        for(int id:new int[]{R.id.description_error,R.id.location_feedback,R.id.tile_feedback}) hideWhenEmpty(findViewById(id));
        renderPosition();
    }
    private void locate() {
        if(model.locked() || model.busy()) return;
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
        if(!model.hasPosition()) { map.getOverlays().remove(marker); ((TextView)findViewById(R.id.coordinates)).setText(R.string.choose_location); map.invalidate(); }
        if(model.hasPosition()) {
            marker.setPosition(new GeoPoint(model.latitude(),model.longitude()));
            if(!map.getOverlays().contains(marker)) map.getOverlays().add(marker);
            ((TextView)findViewById(R.id.coordinates)).setText(String.format(Locale.GERMANY,"Gewählter Ort: %.6f, %.6f",model.latitude(),model.longitude()));
            map.invalidate();
        }
    }

    private void hideWhenEmpty(TextView view) {
        view.setVisibility(view.length()==0 ? android.view.View.GONE : android.view.View.VISIBLE);
        view.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s,int start,int count,int after) {}
            public void onTextChanged(CharSequence s,int start,int before,int count) { view.setVisibility(s.length()==0 ? android.view.View.GONE : android.view.View.VISIBLE); }
            public void afterTextChanged(android.text.Editable value) {}
        });
    }
    private void setupForm() {
        description=findViewById(R.id.description); category=findViewById(R.id.category);
        description.setText(model.text("description")); category.setSelection(model.category());
        description.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s,int start,int count,int after) {}
            public void onTextChanged(CharSequence s,int start,int before,int count) { if(!rendering && !model.locked()) {
                model.state.set("description",s.toString()); model.draftChanged();
                TextView error=findViewById(R.id.description_error);
                if(error.length()>0) error.setText(SubmissionRules.descriptionError(s.toString()));
            } }
            public void afterTextChanged(android.text.Editable e) {}
        });
        category.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(android.widget.AdapterView<?> parent,android.view.View view,int position,long id) { if(!rendering && !model.locked() && model.category()!=position) { model.state.set("category",position); model.draftChanged(); } }
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
        findViewById(R.id.pick_photo).setOnClickListener(v -> picker.launch("image/*"));
        findViewById(R.id.take_photo).setOnClickListener(v -> {
            try {
                File directory=new File(getCacheDir(),"photos");
                if(!directory.isDirectory() && !directory.mkdirs()) throw new java.io.IOException();
                File file=File.createTempFile("camera-",".jpg",directory); model.state.set("camera",file.getAbsolutePath());
                camera.launch(androidx.core.content.FileProvider.getUriForFile(this,getPackageName()+".files",file));
            } catch(java.io.IOException | android.content.ActivityNotFoundException e) { model.message("Die Kamera ist nicht verfügbar. Sie können ein Foto auswählen."); }
        });
        findViewById(R.id.remove_photo).setOnClickListener(v -> model.removePhoto());
        findViewById(R.id.submit).setOnClickListener(v -> {
            lookup.cancel();
            String error=model.locked() ? null : model.validate();
            ((TextView)findViewById(R.id.description_error)).setText(SubmissionRules.descriptionError(model.text("description")));
            if(error!=null) {
                model.error(error);
                android.view.View invalid=model.category()==0 ? category : SubmissionRules.descriptionError(model.text("description"))!=null ? description : map;
                invalid.requestFocus(); invalid.getParent().requestChildFocus(invalid,invalid);
            } else model.submit();
        });
        findViewById(R.id.new_report).setOnClickListener(v -> new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Neue Meldung beginnen?")
                .setMessage("Die vorherige Meldung könnte bereits eingegangen sein. Eine neue Meldung kann ein Duplikat erzeugen.")
                .setNegativeButton("Abbrechen",null).setPositiveButton("Neue Meldung",(dialog,which) -> model.reset()).show());
        model.changes.observe(this,ignored -> renderForm());
    }
    private void renderForm() {
        rendering=true;
        if(!description.getText().toString().equals(model.text("description"))) description.setText(model.text("description"));
        if(category.getSelectedItemPosition()!=model.category()) category.setSelection(model.category());
        boolean editable=!model.locked() && !model.busy();
        for(int id:new int[]{R.id.description,R.id.category,R.id.location,R.id.pick_photo,R.id.take_photo,R.id.remove_photo}) findViewById(id).setEnabled(editable);
        android.widget.Button submit=findViewById(R.id.submit); submit.setEnabled(!model.busy());
        submit.setText(model.busy() ? "Bitte warten …" : model.locked() ? "Erneut versuchen" : getString(R.string.submit));
        findViewById(R.id.new_report).setVisibility(model.locked() && !model.busy() ? android.view.View.VISIBLE : android.view.View.GONE);
        TextView feedback=findViewById(R.id.feedback); feedback.setText(model.text("message"));
        feedback.setTextColor(ContextCompat.getColor(this,Boolean.TRUE.equals(model.state.get("error")) ? R.color.error : R.color.ink));
        feedback.setVisibility(model.text("message").isEmpty() ? android.view.View.GONE : android.view.View.VISIBLE);
        String path=model.text("photo"); android.widget.ImageView preview=findViewById(R.id.preview);
        if(!previewPath.equals(path)) { preview.setImageURI(path.isEmpty() ? null : android.net.Uri.fromFile(new File(path))); previewPath=path; }
        preview.setVisibility(path.isEmpty() ? android.view.View.GONE : android.view.View.VISIBLE);
        findViewById(R.id.remove_photo).setVisibility(path.isEmpty() ? android.view.View.GONE : android.view.View.VISIBLE);
        renderPosition(); rendering=false;
    }
    @Override protected void onResume() { super.onResume(); map.onResume(); }
    @Override protected void onPause() { lookup.cancel(); locationFeedback.setText(""); map.onPause(); super.onPause(); }
    @Override protected void onDestroy() { lookup.cancel(); map.onDetach(); super.onDestroy(); }
}
