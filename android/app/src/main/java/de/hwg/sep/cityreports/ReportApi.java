package de.hwg.sep.cityreports;

import com.google.gson.JsonObject;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;

import retrofit2.Call;
import retrofit2.http.*;

public interface ReportApi {
    @Multipart
    @POST("api/reports")
    Call<JsonObject> create(@Part("report") RequestBody report, @Part MultipartBody.Part photo);

    @POST("api/report-reservations")
    Call<JsonObject> reserve(@Body JsonObject request);

    @GET("api/report-status/{id}")
    Call<JsonObject> status(@Path("id") String id);
}
