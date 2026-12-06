package de.hwg.sep.cityreports;

import android.app.Application;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import androidx.lifecycle.*;
import com.google.gson.*;
import okhttp3.*;
import retrofit2.*;
import retrofit2.converter.gson.GsonConverterFactory;
import java.io.File;
import java.util.UUID;
import java.util.concurrent.*;

/** Holds small saved values; prepared image bytes stay in private files, never Bundles. */
public class ReportViewModel extends AndroidViewModel {
    final SavedStateHandle state;
    final MutableLiveData<Integer> changes=new MutableLiveData<>(0);
    private final ExecutorService photos=Executors.newSingleThreadExecutor();
    private final Handler main=new Handler(Looper.getMainLooper());
    private final ReportApi api;
    private retrofit2.Call<JsonObject> call;
    private boolean sending,preparing,cleared;
    public ReportViewModel(Application app,SavedStateHandle state) {
        this(app,state,ApiConfig.BASE_URL+"/");
    }
    ReportViewModel(Application app,SavedStateHandle state,String baseUrl) {
        super(app); this.state=state;
        api=new Retrofit.Builder().baseUrl(baseUrl)
                .client(new OkHttpClient.Builder().retryOnConnectionFailure(false).callTimeout(25,TimeUnit.SECONDS).build())
                .addConverterFactory(GsonConverterFactory.create()).build().create(ReportApi.class);
        if(locked()) { state.set("message","Der Eingang konnte nicht bestätigt werden. Erneut versuchen sendet dieselbe Meldung."); state.set("error",true); }
    }
    public String text(String key) { String value=state.get(key); return value==null ? "" : value; }
    public int category() { Integer value=state.get("category"); return value==null ? 0 : value; }
    public boolean hasPosition() { return state.contains("latitude") && state.contains("longitude"); }
    public double latitude() { Double value=state.get("latitude"); return value==null ? 49.4774 : value; }
    public double longitude() { Double value=state.get("longitude"); return value==null ? 8.4452 : value; }
    public void select(double latitude,double longitude) { if(!locked()) { state.set("latitude",latitude); state.set("longitude",longitude); draftChanged(); } }
    public void draftChanged() {
        if(Boolean.TRUE.equals(state.get("confirmed"))) { state.remove("confirmed"); message(""); }
    }
    public boolean locked() { return !text("snapshot").isEmpty(); }
    public boolean busy() { return sending || preparing; }
    private void changed() { changes.setValue(changes.getValue()+1); }
    public void message(String value) { publish(value,false); }
    public void error(String value) { publish(value,true); }
    private void publish(String value,boolean error) { state.set("message",value); state.set("error",error); changed(); }
    public void preparePhoto(Uri uri) {
        if(locked() || busy()) return;
        String cameraPath=text("camera");
        boolean cameraSource=!cameraPath.isEmpty() && uri.equals(Uri.fromFile(new File(cameraPath)));
        preparing=true; message("Foto wird vorbereitet …");
        photos.execute(() -> {
            File prepared=null; String failure=null;
            try { prepared=PhotoPreparer.prepare(getApplication(),uri); }
            catch(Exception e) { failure="Das Foto konnte nicht gelesen werden. Bitte wählen Sie ein anderes Foto."; }
            finally { if(cameraSource) new File(cameraPath).delete(); }
            File result=prepared; String error=failure;
            main.post(() -> {
                if(cleared) { if(result!=null) result.delete(); return; }
                preparing=false;
                if(cameraSource) state.remove("camera");
                if(result!=null) { discardPhoto(); state.set("photo",result.getAbsolutePath()); message("Foto hinzugefügt."); }
                else error(error);
            });
        });
    }
    private void discardPhoto() { if(!text("photo").isEmpty()) new File(text("photo")).delete(); state.remove("photo"); }
    public void removePhoto() { if(!locked() && !busy()) { discardPhoto(); message(""); } }
    public void reset() {
        if(busy()) return;
        discardPhoto(); for(String key:new String[]{"snapshot","snapshotPhoto","description","category","latitude","longitude","confirmed"}) state.remove(key);
        message("");
    }
    public String validate() {
        if(category()==0) return "Bitte wählen Sie eine Kategorie.";
        String error=SubmissionRules.descriptionError(text("description"));
        if(error!=null) return error;
        if(!hasPosition()) return "Bitte wählen Sie einen Ort auf der Karte.";
        return null;
    }
    public void submit() {
        if(busy()) return;
        if(!locked()) {
            String error=validate(); if(error!=null) { error(error); return; }
            JsonObject payload=new JsonObject(); payload.addProperty("clientRequestId",UUID.randomUUID().toString());
            payload.addProperty("description",SubmissionRules.strip(text("description")));
            payload.addProperty("category",category()==1 ? "DEFECT" : "POLLUTION");
            payload.addProperty("latitude",latitude()); payload.addProperty("longitude",longitude());
            state.set("snapshot",payload.toString()); state.set("snapshotPhoto",text("photo"));
        }
        MultipartBody.Part photo=null; String path=text("snapshotPhoto");
        if(!path.isEmpty()) {
            File file=new File(path);
            if(!file.isFile()) { error("Das gespeicherte Foto fehlt. Der frühere Eingang bleibt unklar. Beginnen Sie gegebenenfalls eine neue Meldung."); return; }
            photo=MultipartBody.Part.createFormData("photo","report.jpg",RequestBody.create(MediaType.parse("image/jpeg"),file));
        }
        sending=true; message("Meldung wird übermittelt …");
        call=api.create(RequestBody.create(MediaType.parse("application/json"),text("snapshot")),photo);
        call.enqueue(new retrofit2.Callback<JsonObject>() {
            @Override public void onResponse(retrofit2.Call<JsonObject> request,retrofit2.Response<JsonObject> response) {
                if(cleared) return; sending=false;
                if(response.isSuccessful() && response.body()!=null && response.body().has("id")) {
                    reset(); state.set("confirmed",true); message("Ihre Meldung wurde übermittelt. Meldungsnummer: "+response.body().get("id").getAsLong());
                } else if(SubmissionRules.definitiveRejection(response.code())) {
                    String message="Bitte prüfen Sie Ihre Angaben und versuchen Sie es erneut.";
                    try { JsonObject error=JsonParser.parseString(response.errorBody().string()).getAsJsonObject();
                        message=error.get("message").getAsString();
                        if(error.has("fieldErrors")) for(var entry:error.getAsJsonObject("fieldErrors").entrySet()) message+="\n"+entry.getValue().getAsString();
                    } catch(Exception ignored) { /* retain generic, safe feedback */ }
                    state.remove("snapshot"); state.remove("snapshotPhoto"); error(message);
                } else uncertain();
                if(response.errorBody()!=null) response.errorBody().close();
            }
            @Override public void onFailure(retrofit2.Call<JsonObject> request,Throwable failure) { if(!cleared) { sending=false; uncertain(); } }
        });
    }
    private void uncertain() { error("Der Eingang konnte nicht bestätigt werden. Erneut versuchen sendet dieselbe Meldung ohne Duplikat."); }
    @Override protected void onCleared() { cleared=true; if(call!=null) call.cancel(); photos.shutdownNow(); }
}
