package de.hwg.sep.cityreports;

import android.app.Application;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.*;

import com.google.gson.*;

import okhttp3.*;

import retrofit2.*;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.converter.gson.GsonConverterFactory;

import java.io.File;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.*;

/** Small saved values/paths own the flow; image bytes never enter instance-state Bundles. */
public class ReportViewModel extends AndroidViewModel {
    public static final int HOME = 0,
            CATEGORY = 1,
            DESCRIPTION = 2,
            LOCATION = 3,
            PHOTO = 4,
            SUBMIT = 5,
            TRACKING = 6;
    private static final String[] CATEGORIES = {"", "DEFECT", "DAMAGE", "POLLUTION", "PARKING"};
    final SavedStateHandle state;
    final MutableLiveData<Integer> changes = new MutableLiveData<>(0);
    private final ExecutorService photos = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ReportApi api;
    private retrofit2.Call<JsonObject> call, reservationCall, trackingCall;
    private Runnable pendingLookup;
    private int trackingGeneration;
    private boolean sending, preparing, reserving, cleared;

    public ReportViewModel(Application app, SavedStateHandle state) {
        this(app, state, ApiConfig.BASE_URL + "/");
    }

    ReportViewModel(Application app, SavedStateHandle state, String baseUrl) {
        super(app);
        this.state = state;
        api =
                new Retrofit.Builder()
                        .baseUrl(baseUrl)
                        .client(
                                new OkHttpClient.Builder()
                                        .retryOnConnectionFailure(false)
                                        .callTimeout(25, TimeUnit.SECONDS)
                                        .build())
                        .addConverterFactory(GsonConverterFactory.create())
                        .build()
                        .create(ReportApi.class);
        // Migrate an in-progress draft from the earlier single-form app without changing
        // an immutable transmitted snapshot. Its UUID must also own the reservation.
        if (!state.contains("flowVersion")) {
            if (state.contains("category") && !state.contains("draftRequestId")) {
                int old = category();
                state.set("category", old == 1 ? 2 : old == 2 ? 3 : old);
            }
            state.set("flowVersion", 2);
        }
        if (locked()) {
            if (text("draftRequestId").isEmpty()) {
                try {
                    state.set(
                            "draftRequestId",
                            JsonParser.parseString(text("snapshot"))
                                    .getAsJsonObject()
                                    .get("clientRequestId")
                                    .getAsString());
                } catch (RuntimeException ignored) {
                    /* A damaged snapshot stays locked for explicit cancellation. */
                }
            }
            state.set("screen", SUBMIT);
            state.set("draftStep", SUBMIT);
            state.set(
                    "message",
                    "Der Eingang konnte nicht bestätigt werden. Erneut versuchen sendet dieselbe"
                            + " Meldung.");
            state.set("error", true);
        }
        if (screen() == TRACKING && text("trackingInput").matches("[0-9]{6}")) lookupStatus();
    }

    public String text(String key) {
        String value = state.get(key);
        return value == null ? "" : value;
    }

    private int integer(String key, int fallback) {
        Integer value = state.get(key);
        return value == null ? fallback : value;
    }

    private long number(String key) {
        Long value = state.get(key);
        return value == null ? 0 : value;
    }

    public int screen() {
        return integer("screen", HOME);
    }

    public int category() {
        return integer("category", 0);
    }

    public boolean hasPosition() {
        return state.contains("latitude") && state.contains("longitude");
    }

    public double latitude() {
        Double value = state.get("latitude");
        return value == null ? 49.4774 : value;
    }

    public double longitude() {
        Double value = state.get("longitude");
        return value == null ? 8.4452 : value;
    }

    public boolean locked() {
        return !text("snapshot").isEmpty();
    }

    public boolean busy() {
        return sending || preparing || reserving;
    }

    public boolean submitted() {
        return number("confirmedId") > 0;
    }

    public long reservationId() {
        return number("reservationId");
    }

    public String formattedId() {
        return formatId(submitted() ? number("confirmedId") : reservationId());
    }

    public static String formatId(long id) {
        return String.format(Locale.ROOT, "%06d", id);
    }

    private void changed() {
        changes.setValue(changes.getValue() + 1);
    }

    public void message(String value) {
        publish(value, false);
    }

    public void error(String value) {
        publish(value, true);
    }

    private void publish(String value, boolean error) {
        state.set("message", value);
        state.set("error", error);
        changed();
    }

    public void startReport() {
        if (submitted()) clearDraft();
        state.set("screen", integer("draftStep", CATEGORY));
        state.set("navHint", "");
        changed();
        if (screen() == SUBMIT && reservationId() == 0) ensureReservation();
    }

    public void home() {
        cancelTracking();
        state.set("screen", HOME);
        state.set("navHint", "");
        changed();
    }

    public void back() {
        if (busy() || locked() || submitted()) return;
        if (screen() == TRACKING || screen() == CATEGORY) {
            home();
            return;
        }
        if (screen() > CATEGORY && screen() <= SUBMIT) setStep(screen() - 1);
    }

    private void setStep(int step) {
        state.set("screen", step);
        state.set("draftStep", step);
        state.set("navHint", "");
        changed();
    }

    public boolean stepValid() {
        switch (screen()) {
            case CATEGORY:
                return category() > 0 && category() < CATEGORIES.length;
            case DESCRIPTION:
                return SubmissionRules.descriptionError(text("description")) == null;
            case LOCATION:
                return hasPosition();
            case PHOTO:
                return !preparing;
            case SUBMIT:
                return submitted();
            default:
                return false;
        }
    }

    public void next() {
        if (busy()) return;
        if (screen() == SUBMIT) {
            if (submitted()) reset();
            else {
                state.set("navHint", "Bitte senden Sie die\nMeldung zuerst ab.");
                changed();
            }
            return;
        }
        if (!stepValid()) {
            state.set(
                    "navHint",
                    screen() == DESCRIPTION && !SubmissionRules.strip(text("description")).isEmpty()
                            ? SubmissionRules.descriptionError(text("description"))
                            : "Diese Angabe\nist verpflichtend");
            changed();
            return;
        }
        setStep(screen() + 1);
        if (screen() == SUBMIT) ensureReservation();
    }

    public void changeCategory(int value) {
        if (locked() || busy() || submitted()) return;
        state.set("category", value);
        state.set("navHint", "");
        changed();
    }

    public void changeDescription(String value) {
        if (locked() || busy() || submitted()) return;
        state.set("description", value);
        state.set("navHint", "");
        changed();
    }

    public void select(double latitude, double longitude) {
        if (locked() || busy() || submitted()) return;
        state.set("latitude", latitude);
        state.set("longitude", longitude);
        state.set("navHint", "");
        changed();
    }

    public void preparePhoto(Uri uri) {
        if (locked() || busy() || submitted()) return;
        String cameraPath = text("camera");
        boolean cameraSource =
                !cameraPath.isEmpty() && uri.equals(Uri.fromFile(new File(cameraPath)));
        preparing = true;
        message("Foto wird vorbereitet …");
        photos.execute(
                () -> {
                    File prepared = null;
                    String failure = null;
                    try {
                        prepared = PhotoPreparer.prepare(getApplication(), uri);
                    } catch (Exception e) {
                        failure =
                                "Das Foto konnte nicht gelesen werden. Bitte wählen Sie ein anderes"
                                        + " Foto.";
                    } finally {
                        if (cameraSource) new File(cameraPath).delete();
                    }
                    File result = prepared;
                    String failureMessage = failure;
                    main.post(
                            () -> {
                                if (cleared) {
                                    if (result != null) result.delete();
                                    return;
                                }
                                preparing = false;
                                if (cameraSource) state.remove("camera");
                                if (result != null) {
                                    discardPhoto();
                                    state.set("photo", result.getAbsolutePath());
                                    message("");
                                } else error(failureMessage);
                            });
                });
    }

    private void discardPhoto() {
        if (!text("photo").isEmpty()) new File(text("photo")).delete();
        state.remove("photo");
    }

    public void removePhoto() {
        if (!locked() && !busy()) {
            discardPhoto();
            message("");
        }
    }

    private void clearDraft() {
        discardPhoto();
        if (!text("camera").isEmpty()) new File(text("camera")).delete();
        for (String key :
                new String[] {
                    "camera",
                    "snapshot",
                    "snapshotPhoto",
                    "description",
                    "category",
                    "latitude",
                    "longitude",
                    "draftRequestId",
                    "reservationId",
                    "confirmedId",
                    "draftStep",
                    "message",
                    "error",
                    "navHint"
                }) state.remove(key);
    }

    public void reset() {
        if (!busy()) {
            clearDraft();
            home();
        }
    }

    public String validate() {
        if (category() < 1 || category() >= CATEGORIES.length)
            return "Bitte wählen Sie eine Kategorie.";
        String error = SubmissionRules.descriptionError(text("description"));
        if (error != null) return error;
        if (!hasPosition()) return "Bitte wählen Sie einen Ort auf der Karte.";
        return null;
    }

    public void ensureReservation() {
        if (reservationId() > 0 || busy() || submitted()) return;
        if (text("draftRequestId").isEmpty())
            state.set("draftRequestId", UUID.randomUUID().toString());
        JsonObject body = new JsonObject();
        body.addProperty("clientRequestId", text("draftRequestId"));
        reserving = true;
        message("Tracking-ID wird reserviert …");
        reservationCall = api.reserve(body);
        reservationCall.enqueue(
                new Callback<JsonObject>() {
                    public void onResponse(
                            retrofit2.Call<JsonObject> request, Response<JsonObject> response) {
                        if (cleared) return;
                        reserving = false;
                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().has("id")) {
                            state.set("reservationId", response.body().get("id").getAsLong());
                            message("");
                        } else {
                            error(
                                    serverMessage(
                                            response,
                                            "Die Tracking-ID konnte nicht reserviert werden. Bitte"
                                                    + " versuchen Sie es erneut."));
                        }
                        if (response.errorBody() != null) response.errorBody().close();
                    }

                    public void onFailure(retrofit2.Call<JsonObject> request, Throwable failure) {
                        if (!cleared) {
                            reserving = false;
                            error(
                                    "Die Tracking-ID konnte nicht reserviert werden. Bitte"
                                            + " versuchen Sie es erneut.");
                        }
                    }
                });
    }

    public void submit() {
        if (busy() || submitted()) return;
        if (!locked()) {
            String invalid = validate();
            if (invalid != null) {
                error(invalid);
                return;
            }
            if (reservationId() == 0) {
                ensureReservation();
                return;
            }
            JsonObject payload = new JsonObject();
            payload.addProperty("clientRequestId", text("draftRequestId"));
            payload.addProperty("description", SubmissionRules.strip(text("description")));
            payload.addProperty("category", CATEGORIES[category()]);
            payload.addProperty("latitude", latitude());
            payload.addProperty("longitude", longitude());
            state.set("snapshot", payload.toString());
            state.set("snapshotPhoto", text("photo"));
        }
        MultipartBody.Part photo = null;
        String path = text("snapshotPhoto");
        if (!path.isEmpty()) {
            File file = new File(path);
            if (!file.isFile()) {
                error(
                        "Das gespeicherte Foto fehlt. Der frühere Eingang bleibt unklar. Prüfen Sie"
                                + " die Tracking-ID, bevor Sie neu beginnen.");
                return;
            }
            photo =
                    MultipartBody.Part.createFormData(
                            "photo",
                            "report.jpg",
                            RequestBody.create(MediaType.parse("image/jpeg"), file));
        }
        sending = true;
        message("Meldung wird übermittelt …");
        call =
                api.create(
                        RequestBody.create(MediaType.parse("application/json"), text("snapshot")),
                        photo);
        call.enqueue(
                new Callback<JsonObject>() {
                    public void onResponse(
                            retrofit2.Call<JsonObject> request, Response<JsonObject> response) {
                        if (cleared) return;
                        sending = false;
                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().has("id")) {
                            long id = response.body().get("id").getAsLong();
                            clearDraft();
                            state.set("screen", SUBMIT);
                            state.set("confirmedId", id);
                            changed();
                        } else if (SubmissionRules.definitiveRejection(response.code())) {
                            String feedback =
                                    serverMessage(
                                            response,
                                            "Bitte prüfen Sie Ihre Angaben und versuchen Sie es"
                                                    + " erneut.");
                            state.remove("snapshot");
                            state.remove("snapshotPhoto");
                            error(feedback);
                        } else uncertain();
                        if (response.errorBody() != null) response.errorBody().close();
                    }

                    public void onFailure(retrofit2.Call<JsonObject> request, Throwable failure) {
                        if (!cleared) {
                            sending = false;
                            uncertain();
                        }
                    }
                });
    }

    private String serverMessage(Response<JsonObject> response, String fallback) {
        try {
            JsonObject error =
                    JsonParser.parseString(response.errorBody().string()).getAsJsonObject();
            String message = error.get("message").getAsString();
            if (error.has("fieldErrors"))
                for (var entry : error.getAsJsonObject("fieldErrors").entrySet())
                    message += "\n" + entry.getValue().getAsString();
            return message;
        } catch (Exception ignored) {
            return fallback;
        }
    }

    private void uncertain() {
        error(
                "Der Eingang konnte nicht bestätigt werden. Erneut versuchen sendet dieselbe"
                        + " Meldung ohne Duplikat.");
    }

    public void showTracking() {
        cancelTracking();
        state.set("screen", TRACKING);
        state.set("trackingInput", "");
        state.set("trackingStatus", "");
        state.set("trackingFeedback", "");
        changed();
    }

    public void trackingInput(String value) {
        cancelTracking();
        state.set("trackingInput", value);
        state.set("trackingStatus", "");
        state.set("trackingFeedback", "");
        changed();
        if (value.matches("[0-9]{6}")) {
            pendingLookup = this::lookupStatus;
            main.postDelayed(pendingLookup, 350);
        }
    }

    public void lookupStatus() {
        cancelTracking();
        String value = text("trackingInput");
        if (!value.matches("[0-9]{6}")) return;
        int generation = trackingGeneration;
        state.set("trackingStatus", "");
        state.set("trackingFeedback", "Status wird geladen …");
        changed();
        trackingCall = api.status(value);
        trackingCall.enqueue(
                new Callback<JsonObject>() {
                    public void onResponse(
                            retrofit2.Call<JsonObject> request, Response<JsonObject> response) {
                        if (cleared || generation != trackingGeneration) {
                            if (response.errorBody() != null) response.errorBody().close();
                            return;
                        }
                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().has("status")) {
                            String status = response.body().get("status").getAsString();
                            if (status.equals("OPEN")
                                    || status.equals("IN_PROGRESS")
                                    || status.equals("RESOLVED")) {
                                state.set("trackingStatus", status);
                                state.set("trackingFeedback", "");
                            } else
                                state.set(
                                        "trackingFeedback", "Status konnte nicht geladen werden.");
                        } else
                            state.set(
                                    "trackingFeedback",
                                    response.code() == 404 || response.code() == 400
                                            ? "Keine Meldung unter dieser Tracking-ID gefunden."
                                            : "Status konnte nicht geladen werden. Bitte versuchen"
                                                    + " Sie es erneut.");
                        if (response.errorBody() != null) response.errorBody().close();
                        changed();
                    }

                    public void onFailure(retrofit2.Call<JsonObject> request, Throwable failure) {
                        if (!cleared && generation == trackingGeneration) {
                            state.set(
                                    "trackingFeedback",
                                    "Status konnte nicht geladen werden. Bitte versuchen Sie es"
                                            + " erneut.");
                            changed();
                        }
                    }
                });
    }

    private void cancelTracking() {
        trackingGeneration++;
        if (pendingLookup != null) main.removeCallbacks(pendingLookup);
        if (trackingCall != null) trackingCall.cancel();
    }

    @Override
    protected void onCleared() {
        cleared = true;
        if (call != null) call.cancel();
        if (reservationCall != null) reservationCall.cancel();
        cancelTracking();
        photos.shutdownNow();
    }
}
