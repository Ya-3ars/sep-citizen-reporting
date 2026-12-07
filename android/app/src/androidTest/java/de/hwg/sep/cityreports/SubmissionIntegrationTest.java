package de.hwg.sep.cityreports;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import static org.junit.Assert.*;

import android.graphics.Bitmap;
import android.net.Uri;

import androidx.lifecycle.ViewModelProvider;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.google.gson.*;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.*;
import java.net.*;
import java.util.concurrent.atomic.AtomicReference;

/** Requires the local demo API through adb reverse. Removes only its own reports. */
@RunWith(AndroidJUnit4.class)
public class SubmissionIntegrationTest {
    @Test
    public void photoAndNoPhotoReachRealBackendAndClearForm() throws Exception {
        for (boolean photo : new boolean[] {false, true}) {
            String unique = "Android integration " + java.util.UUID.randomUUID();
            Long id = null;
            try (ActivityScenario<MainActivity> scenario =
                    ActivityScenario.launch(MainActivity.class)) {
                AtomicReference<ReportViewModel> ref = new AtomicReference<>();
                scenario.onActivity(
                        a -> {
                            var model = new ViewModelProvider(a).get(ReportViewModel.class);
                            ref.set(model);
                            model.startReport();
                            model.changeDescription(unique);
                            model.changeCategory(2);
                            model.select(49.4774, 8.4452);
                            if (photo) {
                                try {
                                    File input =
                                            File.createTempFile(
                                                    "test-photo-", ".png", a.getCacheDir());
                                    Bitmap bitmap =
                                            Bitmap.createBitmap(1800, 900, Bitmap.Config.ARGB_8888);
                                    bitmap.eraseColor(android.graphics.Color.RED);
                                    try (OutputStream out = new FileOutputStream(input)) {
                                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
                                    }
                                    bitmap.recycle();
                                    model.preparePhoto(Uri.fromFile(input));
                                } catch (IOException e) {
                                    throw new RuntimeException(e);
                                }
                            }
                        });
                await(scenario, model -> !model.busy());
                scenario.recreate();
                scenario.onActivity(
                        a -> {
                            var model = new ViewModelProvider(a).get(ReportViewModel.class);
                            assertEquals(unique, model.text("description"));
                            assertEquals(2, model.category());
                            assertTrue(model.hasPosition());
                            if (photo) {
                                assertFalse(model.text("photo").isEmpty());
                                var opts = new android.graphics.BitmapFactory.Options();
                                opts.inJustDecodeBounds = true;
                                android.graphics.BitmapFactory.decodeFile(
                                        model.text("photo"), opts);
                                assertEquals(1600, opts.outWidth);
                                assertEquals(800, opts.outHeight);
                            }
                        });
                scenario.onActivity(
                        a -> {
                            var model = new ViewModelProvider(a).get(ReportViewModel.class);
                            for (int step = 0; step < 4; step++) model.next();
                        });
                await(scenario, model -> model.reservationId() > 0 && !model.busy());
                long[] reserved = {0};
                scenario.onActivity(
                        a ->
                                reserved[0] =
                                        new ViewModelProvider(a)
                                                .get(ReportViewModel.class)
                                                .reservationId());
                // Wait for recreation/photo layout, then scroll immediately (fullScroll animates).
                androidx.test.platform.app.InstrumentationRegistry.getInstrumentation()
                        .waitForIdleSync();
                scenario.onActivity(
                        a -> {
                            var scroll =
                                    (android.widget.ScrollView) a.findViewById(R.id.content_scroll);
                            scroll.setSmoothScrollingEnabled(false);
                            scroll.scrollTo(0, scroll.getChildAt(0).getHeight());
                        });
                androidx.test.platform.app.InstrumentationRegistry.getInstrumentation()
                        .waitForIdleSync();
                onView(withId(R.id.submit)).perform(click());
                await(scenario, ReportViewModel::submitted);
                AtomicReference<String> message = new AtomicReference<>();
                scenario.onActivity(
                        a -> {
                            var model = new ViewModelProvider(a).get(ReportViewModel.class);
                            assertFalse(model.locked());
                            assertFalse(model.hasPosition());
                            assertEquals("", model.text("description"));
                            message.set(model.formattedId());
                        });
                id = Long.parseLong(message.get());
                assertEquals(reserved[0], id.longValue());
                scenario.onActivity(
                        a -> {
                            var model = new ViewModelProvider(a).get(ReportViewModel.class);
                            assertFalse(a.findViewById(R.id.back).isEnabled());
                            model.back();
                            assertEquals(ReportViewModel.SUBMIT, model.screen());
                            a.getOnBackPressedDispatcher().onBackPressed();
                            assertEquals(ReportViewModel.SUBMIT, model.screen());
                            assertTrue(model.submitted());
                            assertTrue(model.stepValid());
                            model.next();
                            assertEquals(ReportViewModel.HOME, model.screen());
                            model.showTracking();
                            model.trackingInput(ReportViewModel.formatId(reserved[0]));
                        });
                await(scenario, model -> model.text("trackingStatus").equals("OPEN"));
                var connection =
                        (HttpURLConnection)
                                new URL(ApiConfig.BASE_URL + "/api/reports/" + id).openConnection();
                JsonObject stored;
                try (InputStream in = connection.getInputStream()) {
                    stored = JsonParser.parseReader(new InputStreamReader(in)).getAsJsonObject();
                } finally {
                    connection.disconnect();
                }
                assertEquals(unique, stored.get("description").getAsString());
                assertEquals(photo, !stored.get("photoUrl").isJsonNull());
            } finally {
                if (id != null) {
                    var connection =
                            (HttpURLConnection)
                                    new URL(
                                                    ApiConfig.BASE_URL
                                                            + "/api/reports/"
                                                            + id
                                                            + "?version=0")
                                            .openConnection();
                    connection.setRequestMethod("DELETE");
                    assertEquals(204, connection.getResponseCode());
                    connection.disconnect();
                }
            }
        }
    }

    interface Condition {
        boolean ready(ReportViewModel model);
    }

    static void await(ActivityScenario<MainActivity> scenario, Condition condition)
            throws Exception {
        long deadline = System.currentTimeMillis() + 30000;
        while (System.currentTimeMillis() < deadline) {
            boolean[] ready = {false};
            scenario.onActivity(
                    a ->
                            ready[0] =
                                    condition.ready(
                                            new ViewModelProvider(a).get(ReportViewModel.class)));
            if (ready[0]) return;
            Thread.sleep(100);
        }
        scenario.onActivity(
                a ->
                        fail(
                                "Timed out: "
                                        + new ViewModelProvider(a)
                                                .get(ReportViewModel.class)
                                                .text("message")));
    }
}
