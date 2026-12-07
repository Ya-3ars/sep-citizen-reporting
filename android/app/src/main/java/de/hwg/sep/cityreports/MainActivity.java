package de.hwg.sep.cityreports;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import org.osmdroid.config.Configuration;
import org.osmdroid.events.MapEventsReceiver;
import org.osmdroid.tileprovider.MapTileProviderBase;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.*;

import java.io.File;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private static final int[] PANELS = {
        R.id.screen_home,
        R.id.screen_category,
        R.id.screen_description,
        R.id.screen_location,
        R.id.screen_photo,
        R.id.screen_submit,
        R.id.screen_tracking
    };
    private static final int[] CHOICES = {
        R.id.category_defect, R.id.category_damage, R.id.category_pollution, R.id.category_parking
    };
    private ReportViewModel model;
    private EditText description, trackingInput;
    private RadioGroup category;
    private boolean rendering, mapReady, mapResumed, activityResumed;
    private int renderedScreen = -1;
    private String previewPath = "";
    private MapView map;
    private Marker marker;
    private LocationLookup lookup;
    private TextView locationFeedback;
    private final View[] dots = new View[5];
    private final ActivityResultLauncher<String> picker =
            registerForActivityResult(
                    new ActivityResultContracts.GetContent(),
                    uri -> {
                        if (uri != null) model.preparePhoto(uri);
                    });
    private final ActivityResultLauncher<android.net.Uri> camera =
            registerForActivityResult(
                    new ActivityResultContracts.TakePicture(),
                    success -> {
                        String path = model.text("camera");
                        if (success && !path.isEmpty())
                            model.preparePhoto(android.net.Uri.fromFile(new File(path)));
                        else if (!path.isEmpty()) {
                            new File(path).delete();
                            model.state.remove("camera");
                        }
                    });
    private final ActivityResultLauncher<String[]> permission =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> {
                        if (model.screen() != ReportViewModel.LOCATION) return;
                        if (Boolean.TRUE.equals(
                                        result.get(Manifest.permission.ACCESS_COARSE_LOCATION))
                                || Boolean.TRUE.equals(
                                        result.get(Manifest.permission.ACCESS_FINE_LOCATION)))
                            locate();
                        else
                            feedback(
                                    locationFeedback,
                                    "Kein Standortzugriff. Wählen Sie den Ort auf der Karte.");
                    });

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        model = new ViewModelProvider(this).get(ReportViewModel.class);
        Configuration.getInstance().setUserAgentValue(getPackageName());
        Configuration.getInstance().setOsmdroidBasePath(new File(getCacheDir(), "map"));
        Configuration.getInstance().setOsmdroidTileCache(new File(getCacheDir(), "map/tiles"));
        setContentView(R.layout.activity_main);
        // This focus sink only dismisses field/keyboard focus; it is not an interactive control.
        if (android.os.Build.VERSION.SDK_INT >= 26)
            findViewById(R.id.content).setDefaultFocusHighlightEnabled(false);
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (view, insets) -> {
                    var bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    boolean keyboard = insets.isVisible(WindowInsetsCompat.Type.ime());
                    view.setPadding(
                            bars.left,
                            bars.top,
                            bars.right,
                            keyboard ? insets.getInsets(WindowInsetsCompat.Type.ime()).bottom : 0);
                    View footer = findViewById(R.id.footer);
                    footer.setVisibility(keyboard ? View.GONE : View.VISIBLE);
                    footer.setPadding(0, dp(8), 0, dp(8) + bars.bottom);
                    footer.setMinimumHeight(dp(40) + bars.bottom);
                    new androidx.core.view.WindowInsetsControllerCompat(getWindow(), view)
                            .setAppearanceLightNavigationBars(keyboard);
                    return insets;
                });
        ((TextView) findViewById(R.id.attribution))
                .setMovementMethod(android.text.method.LinkMovementMethod.getInstance());
        for (int id :
                new int[] {
                    R.id.category_heading,
                    R.id.description_heading,
                    R.id.location_heading,
                    R.id.photo_heading,
                    R.id.submission_question,
                    R.id.tracking_status
                }) ViewCompat.setAccessibilityHeading(findViewById(id), true);
        lookup = new LocationLookup(this);
        locationFeedback = findViewById(R.id.location_feedback);
        map = findViewById(R.id.map);
        setupNavigation();
        setupForm();
        findViewById(R.id.content_scroll)
                .addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> sizeMedia(b - t));
        model.changes.observe(this, ignored -> render());
        if (model.screen() == ReportViewModel.SUBMIT
                && model.reservationId() == 0
                && !model.submitted()) model.ensureReservation();
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void sizeMedia(int available) {
        // Size all three frames together. Keyboard appearance must not resize the media.
        var insets = ViewCompat.getRootWindowInsets(findViewById(R.id.main));
        if (insets != null && insets.isVisible(WindowInsetsCompat.Type.ime())) {
            TextView footer = findViewById(R.id.footer);
            int footerBody =
                    Math.max(
                            dp(40),
                            textHeight(footer, getString(R.string.copyright), dp(200)) + dp(16));
            available +=
                    insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
                            - insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom
                            - footerBody;
        }
        float scale = getResources().getConfiguration().fontScale;
        int width = Math.max(dp(80), findViewById(R.id.content_scroll).getWidth() - dp(96));
        int titleHeight = 0, explanationHeight = 0;
        TextView title = findViewById(R.id.tracking_status),
                explanation = findViewById(R.id.tracking_explanation);
        for (int id :
                new int[] {
                    R.string.tracking_initial,
                    R.string.status_open,
                    R.string.status_progress,
                    R.string.status_resolved
                }) titleHeight = Math.max(titleHeight, textHeight(title, getString(id), width));
        for (int id :
                new int[] {
                    R.string.explanation_open,
                    R.string.explanation_progress,
                    R.string.explanation_resolved
                })
            explanationHeight =
                    Math.max(explanationHeight, textHeight(explanation, getString(id), width));
        int trackingMinimum =
                dp(88)
                        + textHeight(
                                findViewById(R.id.tracking_heading),
                                getString(R.string.tracking_heading),
                                width)
                        + titleHeight
                        + explanationHeight;
        int caption =
                Math.max(
                        dp(48),
                        textHeight(
                                        findViewById(R.id.remove_photo),
                                        getString(R.string.remove_photo),
                                        width)
                                + dp(16));
        int viewport = Math.max(dp(140), Math.min(dp(280), available - dp(245 + 175 * scale)));
        int frame = Math.max(trackingMinimum, viewport + dp(32) + caption);
        viewport = frame - dp(32) - caption;
        setHeight(R.id.map, viewport);
        setHeight(R.id.preview, viewport);
        setHeight(R.id.coordinates, caption);
        setHeight(R.id.remove_photo, caption);
        setHeight(R.id.map_frame, frame);
        setHeight(R.id.photo_frame, frame);
        setHeight(R.id.tracking_frame, frame);
    }

    private int textHeight(TextView view, String text, int width) {
        return android.text.StaticLayout.Builder.obtain(
                        text, 0, text.length(), view.getPaint(), width)
                .setIncludePad(view.getIncludeFontPadding())
                .build()
                .getHeight();
    }

    private void setHeight(int id, int height) {
        View view = findViewById(id);
        if (view.getLayoutParams().height != height) {
            view.getLayoutParams().height = height;
            view.requestLayout();
        }
    }

    private void setupNavigation() {
        LinearLayout row = findViewById(R.id.steps);
        for (int i = 0; i < 5; i++) {
            FrameLayout cell = new FrameLayout(this);
            row.addView(cell, new LinearLayout.LayoutParams(dp(20), dp(24)));
            dots[i] = new View(this);
            dots[i].setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            cell.addView(dots[i], new FrameLayout.LayoutParams(dp(6), dp(6), Gravity.CENTER));
        }
        findViewById(R.id.start_report).setOnClickListener(v -> model.startReport());
        findViewById(R.id.start_tracking).setOnClickListener(v -> model.showTracking());
        findViewById(R.id.next)
                .setOnClickListener(
                        v -> {
                            hideKeyboard();
                            lookup.cancel();
                            model.next();
                        });
        findViewById(R.id.back).setOnClickListener(v -> back());
        getOnBackPressedDispatcher()
                .addCallback(
                        this,
                        new OnBackPressedCallback(true) {
                            @Override
                            public void handleOnBackPressed() {
                                if (model.screen() == ReportViewModel.HOME) finish();
                                else back();
                            }
                        });
    }

    private void back() {
        hideKeyboard();
        lookup.cancel();
        if (model.busy() || model.submitted()) return;
        if (model.locked()) {
            cancelReport();
            return;
        }
        model.back();
    }

    private void hideKeyboard() {
        ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE))
                .hideSoftInputFromWindow(findViewById(R.id.main).getWindowToken(), 0);
        findViewById(R.id.content).requestFocus();
    }

    private void setupForm() {
        description = findViewById(R.id.description);
        category = findViewById(R.id.category);
        description.addTextChangedListener(
                new SimpleTextWatcher(
                        value -> {
                            if (!rendering) model.changeDescription(value);
                        }));
        description.setOnFocusChangeListener(
                (view, focused) ->
                        description.setHint(focused ? "" : getString(R.string.description_hint)));
        category.setOnCheckedChangeListener(
                (group, id) -> {
                    if (rendering) return;
                    for (int i = 0; i < CHOICES.length; i++)
                        if (CHOICES[i] == id) model.changeCategory(i + 1);
                });
        findViewById(R.id.location)
                .setOnClickListener(
                        v -> {
                            if (ContextCompat.checkSelfPermission(
                                            this, Manifest.permission.ACCESS_COARSE_LOCATION)
                                    == PackageManager.PERMISSION_GRANTED) locate();
                            else
                                permission.launch(
                                        new String[] {
                                            Manifest.permission.ACCESS_COARSE_LOCATION,
                                            Manifest.permission.ACCESS_FINE_LOCATION
                                        });
                        });
        findViewById(R.id.pick_photo).setOnClickListener(v -> picker.launch("image/*"));
        findViewById(R.id.take_photo)
                .setOnClickListener(
                        v -> {
                            try {
                                File directory = new File(getCacheDir(), "photos");
                                if (!directory.isDirectory() && !directory.mkdirs())
                                    throw new java.io.IOException();
                                File file = File.createTempFile("camera-", ".jpg", directory);
                                model.state.set("camera", file.getAbsolutePath());
                                camera.launch(
                                        androidx.core.content.FileProvider.getUriForFile(
                                                this, getPackageName() + ".files", file));
                            } catch (java.io.IOException
                                    | android.content.ActivityNotFoundException e) {
                                String path = model.text("camera");
                                if (!path.isEmpty()) new File(path).delete();
                                model.state.remove("camera");
                                model.error(
                                        "Die Kamera ist nicht verfügbar. Sie können ein Foto"
                                                + " auswählen.");
                            }
                        });
        findViewById(R.id.remove_photo).setOnClickListener(v -> model.removePhoto());
        findViewById(R.id.submit)
                .setOnClickListener(
                        v -> {
                            hideKeyboard();
                            model.submit();
                        });
        findViewById(R.id.cancel_report).setOnClickListener(v -> cancelReport());
        trackingInput = findViewById(R.id.tracking_input);
        trackingInput.addTextChangedListener(
                new SimpleTextWatcher(
                        value -> {
                            if (!rendering) model.trackingInput(value);
                        }));
        trackingInput.setOnEditorActionListener(
                (view, action, event) -> {
                    if (action == android.view.inputmethod.EditorInfo.IME_ACTION_DONE) {
                        hideKeyboard();
                        model.lookupStatus();
                        return true;
                    }
                    return false;
                });
    }

    private void cancelReport() {
        if (model.busy()) return;
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Meldung abbrechen?")
                .setMessage(
                        model.locked()
                                ? "Die Meldung könnte bereits eingegangen sein. Notieren Sie die"
                                        + " Tracking-ID "
                                        + model.formattedId()
                                        + ". Eine neue Meldung kann ein Duplikat erzeugen."
                                : "Ihre Eingaben werden verworfen.")
                .setNegativeButton("Zurück", null)
                .setPositiveButton("Abbrechen", (dialog, which) -> model.reset())
                .show();
    }

    private void ensureMap() {
        if (mapReady) return;
        mapReady = true;
        map.setTileSource(TileSourceFactory.MAPNIK);
        map.setMultiTouchControls(true);
        map.setTilesScaledToDpi(true);
        map.getController().setZoom(16.0);
        map.getController().setCenter(new GeoPoint(model.latitude(), model.longitude()));
        marker = new Marker(map);
        marker.setIcon(ContextCompat.getDrawable(this, R.drawable.map_pin));
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marker.setInfoWindow(null);
        map.getOverlays()
                .add(
                        new MapEventsOverlay(
                                new MapEventsReceiver() {
                                    public boolean singleTapConfirmedHelper(GeoPoint point) {
                                        if (model.locked() || model.busy() || model.submitted())
                                            return true;
                                        lookup.cancel();
                                        model.select(point.getLatitude(), point.getLongitude());
                                        feedback(locationFeedback, "");
                                        return true;
                                    }

                                    public boolean longPressHelper(GeoPoint point) {
                                        return false;
                                    }
                                }));
        map.setOnTouchListener(
                (view, event) -> {
                    view.getParent().requestDisallowInterceptTouchEvent(true);
                    return false;
                });
        map.getTileProvider()
                .getTileRequestCompleteHandlers()
                .add(
                        new android.os.Handler(
                                getMainLooper(),
                                message -> {
                                    TextView text = findViewById(R.id.tile_feedback);
                                    if (message.what == MapTileProviderBase.MAPTILE_FAIL_ID)
                                        feedback(
                                                text,
                                                "Kartenkacheln nicht verfügbar. Ein gewählter Ort"
                                                        + " bleibt erhalten.");
                                    else if (message.what == MapTileProviderBase.MAPTILE_SUCCESS_ID)
                                        feedback(text, "");
                                    return false;
                                }));
    }

    private void locate() {
        if (model.locked() || model.busy() || model.screen() != ReportViewModel.LOCATION) return;
        feedback(locationFeedback, "Standort wird gesucht …");
        lookup.start(
                new LocationLookup.Listener() {
                    public void found(double latitude, double longitude) {
                        model.select(latitude, longitude);
                        map.getController().animateTo(new GeoPoint(latitude, longitude));
                        feedback(
                                locationFeedback,
                                "Standort übernommen. Sie können den Ort auf der Karte"
                                        + " korrigieren.");
                    }

                    public void unavailable() {
                        feedback(
                                locationFeedback,
                                "Standort nicht verfügbar. Wählen Sie den Ort auf der Karte.");
                    }
                });
    }

    private void renderPosition() {
        if (!mapReady) return;
        TextView coordinates = findViewById(R.id.coordinates);
        if (!model.hasPosition()) {
            map.getOverlays().remove(marker);
            coordinates.setText("");
        } else {
            marker.setPosition(new GeoPoint(model.latitude(), model.longitude()));
            if (!map.getOverlays().contains(marker)) map.getOverlays().add(marker);
            coordinates.setText(
                    String.format(Locale.ROOT, "%.6f, %.6f", model.latitude(), model.longitude()));
        }
        map.invalidate();
    }

    private void feedback(TextView view, String value) {
        view.setText(value);
        view.setVisibility(
                value.isEmpty()
                        ? (view == locationFeedback ? View.INVISIBLE : View.GONE)
                        : View.VISIBLE);
    }

    /** Render one retained state without writing user edits back through listeners. */
    private void render() {
        rendering = true;
        try {
            int screen = model.screen();
            renderScreen(screen);
            renderNavigation(screen);
            renderForm();
            if (screen == ReportViewModel.LOCATION) ensureMap();
            updateMapLifecycle();
            renderPosition();
            renderPhoto();
            renderFeedback();
            renderSubmission();
            renderTracking();
            resetFocusOnScreenChange(screen);
        } finally {
            rendering = false;
        }
    }

    private void renderScreen(int screen) {
        for (int i = 0; i < PANELS.length; i++)
            findViewById(PANELS[i]).setVisibility(i == screen ? View.VISIBLE : View.GONE);
        ((LinearLayout) findViewById(R.id.content))
                .setGravity(
                        screen == ReportViewModel.SUBMIT
                                ? Gravity.CENTER
                                : Gravity.TOP | Gravity.CENTER_HORIZONTAL);
    }

    private void renderNavigation(int screen) {
        boolean wizard = screen >= ReportViewModel.CATEGORY && screen <= ReportViewModel.SUBMIT;
        findViewById(R.id.navigation)
                .setVisibility(screen == ReportViewModel.HOME ? View.GONE : View.VISIBLE);
        findViewById(R.id.steps).setVisibility(wizard ? View.VISIBLE : View.INVISIBLE);
        Button next = findViewById(R.id.next);
        next.setVisibility(wizard ? View.VISIBLE : View.INVISIBLE);
        next.setText(screen == ReportViewModel.SUBMIT ? R.string.finish : R.string.next);
        next.setTextColor(
                ContextCompat.getColor(this, model.stepValid() ? R.color.ink : R.color.secondary));
        next.setEnabled(!model.busy());
        ViewCompat.setStateDescription(next, model.stepValid() ? null : "Noch nicht verfügbar");
        Button back = findViewById(R.id.back);
        back.setEnabled(!model.busy() && !model.submitted());
        back.setTextColor(
                ContextCompat.getColor(this, back.isEnabled() ? R.color.ink : R.color.secondary));
        TextView navHint = findViewById(R.id.nav_hint);
        navHint.setText(model.text("navHint"));
        navHint.setVisibility(wizard ? View.VISIBLE : View.INVISIBLE);
        ((LinearLayout) findViewById(R.id.steps))
                .setContentDescription("Schritt " + screen + " von 5");
        for (int i = 0; i < dots.length; i++) {
            int size = dp(i + 1 == screen ? 10 : 6);
            var params = dots[i].getLayoutParams();
            params.width = size;
            params.height = size;
            dots[i].setLayoutParams(params);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(ContextCompat.getColor(this, R.color.ink));
            dots[i].setBackground(circle);
        }
    }

    private void renderForm() {
        if (!description.getText().toString().equals(model.text("description")))
            description.setText(model.text("description"));
        if (model.category() == 0) category.clearCheck();
        else if (model.category() <= CHOICES.length) category.check(CHOICES[model.category() - 1]);
        boolean editable = !model.locked() && !model.busy() && !model.submitted();
        for (int id :
                new int[] {
                    R.id.description,
                    R.id.location,
                    R.id.pick_photo,
                    R.id.take_photo,
                    R.id.remove_photo
                }) findViewById(id).setEnabled(editable);
        for (int id : CHOICES) findViewById(id).setEnabled(editable);
        String descriptionError =
                model.text("description").isEmpty()
                        ? null
                        : SubmissionRules.descriptionError(model.text("description"));
        feedback(
                findViewById(R.id.description_error),
                descriptionError == null ? "" : descriptionError);
    }

    private void renderPhoto() {
        String path = model.text("photo");
        ImageView preview = findViewById(R.id.preview);
        if (!previewPath.equals(path)) {
            preview.setImageURI(path.isEmpty() ? null : android.net.Uri.fromFile(new File(path)));
            previewPath = path;
        }
        preview.setImportantForAccessibility(
                path.isEmpty()
                        ? View.IMPORTANT_FOR_ACCESSIBILITY_NO
                        : View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        findViewById(R.id.remove_photo)
                .setVisibility(path.isEmpty() ? View.INVISIBLE : View.VISIBLE);
    }

    private void renderFeedback() {
        for (int id : new int[] {R.id.feedback, R.id.photo_feedback}) {
            TextView text = findViewById(id);
            feedback(text, model.text("message"));
            text.setTextColor(
                    ContextCompat.getColor(
                            this,
                            Boolean.TRUE.equals(model.state.get("error"))
                                    ? R.color.error
                                    : R.color.secondary));
        }
    }

    private void renderSubmission() {
        TextView question = findViewById(R.id.submission_question);
        question.setText(
                model.submitted()
                        ? "Meldung unter der Tracking-ID " + model.formattedId() + " abgeschickt."
                        : model.reservationId() > 0
                                ? "Wollen Sie die Meldung mit der Tracking-ID "
                                        + model.formattedId()
                                        + " abschicken?"
                                : "Meldung abschicken");
        Button submit = findViewById(R.id.submit);
        submit.setText(
                model.submitted()
                        ? "Abgeschickt"
                        : model.busy()
                                ? "Bitte warten …"
                                : model.locked() || model.reservationId() == 0
                                        ? "Erneut versuchen"
                                        : getString(R.string.submit));
        submit.setEnabled(!model.busy() && !model.submitted());
        findViewById(R.id.cancel_report)
                .setVisibility(model.submitted() ? View.GONE : View.VISIBLE);
        findViewById(R.id.cancel_report).setEnabled(!model.busy());
        LinearLayout actions = (LinearLayout) submit.getParent();
        actions.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams submitParams =
                (LinearLayout.LayoutParams) submit.getLayoutParams();
        submitParams.width = model.submitted() ? dp(180) : 0;
        submitParams.weight = model.submitted() ? 0 : 1;
        submitParams.setMarginEnd(model.submitted() ? 0 : dp(8));
        submit.setLayoutParams(submitParams);
    }

    private void resetFocusOnScreenChange(int screen) {
        if (renderedScreen != screen) {
            lookup.cancel();
            feedback(locationFeedback, "");
            findViewById(R.id.content).requestFocus();
            ((ScrollView) findViewById(R.id.content_scroll)).scrollTo(0, 0);
            renderedScreen = screen;
        }
    }

    private void renderTracking() {
        if (!trackingInput.getText().toString().equals(model.text("trackingInput")))
            trackingInput.setText(model.text("trackingInput"));
        String status = model.text("trackingStatus"),
                title = model.text("trackingFeedback"),
                explanation = "";
        switch (status) {
            case "OPEN":
                title = getString(R.string.status_open);
                explanation = getString(R.string.explanation_open);
                break;
            case "IN_PROGRESS":
                title = getString(R.string.status_progress);
                explanation = getString(R.string.explanation_progress);
                break;
            case "RESOLVED":
                title = getString(R.string.status_resolved);
                explanation = getString(R.string.explanation_resolved);
                break;
            default:
                if (title.isEmpty()) title = getString(R.string.tracking_initial);
        }
        ((TextView) findViewById(R.id.tracking_status)).setText(title);
        feedback(findViewById(R.id.tracking_explanation), explanation);
    }

    private void updateMapLifecycle() {
        boolean active = activityResumed && mapReady && model.screen() == ReportViewModel.LOCATION;
        if (active && !mapResumed) {
            map.onResume();
            mapResumed = true;
        }
        if (!active && mapResumed) {
            map.onPause();
            mapResumed = false;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        activityResumed = true;
        updateMapLifecycle();
        if (model.screen() == ReportViewModel.TRACKING) model.lookupStatus();
    }

    @Override
    protected void onPause() {
        activityResumed = false;
        lookup.cancel();
        feedback(locationFeedback, "");
        updateMapLifecycle();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        lookup.cancel();
        map.onDetach();
        super.onDestroy();
    }

    private static final class SimpleTextWatcher implements android.text.TextWatcher {
        private final java.util.function.Consumer<String> changed;

        SimpleTextWatcher(java.util.function.Consumer<String> changed) {
            this.changed = changed;
        }

        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

        public void onTextChanged(CharSequence s, int start, int before, int count) {
            changed.accept(s.toString());
        }

        public void afterTextChanged(android.text.Editable value) {}
    }
}
