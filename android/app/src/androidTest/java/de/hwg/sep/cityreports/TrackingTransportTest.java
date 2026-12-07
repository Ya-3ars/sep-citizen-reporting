package de.hwg.sep.cityreports;

import static org.junit.Assert.*;

import androidx.lifecycle.SavedStateHandle;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import okhttp3.mockwebserver.*;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

@RunWith(AndroidJUnit4.class)
public class TrackingTransportTest {
    private void main(Runnable action) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(action);
    }

    private void await(BooleanSupplier condition) throws Exception {
        for (int i = 0; i < 100; i++) {
            boolean[] done = {false};
            main(() -> done[0] = condition.getAsBoolean());
            if (done[0]) return;
            Thread.sleep(100);
        }
        fail("Asynchronous state did not settle");
    }

    @Test
    public void partialInputMakesNoRequestAndObsoleteResponseCannotReplaceNewStatus()
            throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.enqueue(
                    new MockResponse()
                            .setBody("{\"status\":\"OPEN\"}")
                            .setBodyDelay(2, TimeUnit.SECONDS));
            server.enqueue(new MockResponse().setBody("{\"status\":\"RESOLVED\"}"));
            server.enqueue(new MockResponse().setResponseCode(404));
            server.enqueue(
                    new MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AFTER_REQUEST));
            server.enqueue(new MockResponse().setBody("{\"status\":\"IN_PROGRESS\"}"));
            server.start();
            String baseUrl = server.url("/").toString();
            ReportViewModel[] ref = new ReportViewModel[1];
            main(
                    () -> {
                        ref[0] =
                                new ReportViewModel(
                                        ApplicationProvider.getApplicationContext(),
                                        new SavedStateHandle(),
                                        baseUrl);
                        ref[0].showTracking();
                        ref[0].trackingInput("12345");
                    });
            try {
                assertNull(server.takeRequest(700, TimeUnit.MILLISECONDS));
                main(() -> ref[0].trackingInput("000123"));
                assertEquals(
                        "/api/report-status/000123",
                        server.takeRequest(5, TimeUnit.SECONDS).getPath());
                main(() -> ref[0].trackingInput("000124"));
                assertEquals(
                        "/api/report-status/000124",
                        server.takeRequest(5, TimeUnit.SECONDS).getPath());
                await(() -> ref[0].text("trackingStatus").equals("RESOLVED"));
                Thread.sleep(2200);
                main(
                        () -> {
                            assertEquals("RESOLVED", ref[0].text("trackingStatus"));
                            ref[0].trackingInput("000125");
                            assertEquals("", ref[0].text("trackingStatus"));
                        });
                assertNotNull(server.takeRequest(5, TimeUnit.SECONDS));
                await(() -> ref[0].text("trackingFeedback").startsWith("Keine Meldung"));
                main(() -> ref[0].lookupStatus());
                assertNotNull(server.takeRequest(5, TimeUnit.SECONDS));
                await(() -> ref[0].text("trackingFeedback").startsWith("Status konnte"));
                main(() -> ref[0].lookupStatus());
                assertNotNull(server.takeRequest(5, TimeUnit.SECONDS));
                await(() -> ref[0].text("trackingStatus").equals("IN_PROGRESS"));
                main(
                        () -> {
                            ref[0].trackingInput("123456");
                            ref[0].home();
                        });
                assertNull(server.takeRequest(700, TimeUnit.MILLISECONDS));
            } finally {
                main(() -> ref[0].onCleared());
            }
        }
    }

    @Test
    public void reservationLostResponseAndRestoredDraftKeepTheSameUuid() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.enqueue(
                    new MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AFTER_REQUEST));
            server.enqueue(new MockResponse().setBody("{\"id\":456}"));
            server.start();
            String baseUrl = server.url("/").toString();
            ReportViewModel[] ref = new ReportViewModel[1];
            SavedStateHandle state = new SavedStateHandle();
            main(
                    () -> {
                        ref[0] =
                                new ReportViewModel(
                                        ApplicationProvider.getApplicationContext(),
                                        state,
                                        baseUrl);
                        ref[0].ensureReservation();
                    });
            String first = server.takeRequest(5, TimeUnit.SECONDS).getBody().readUtf8();
            await(() -> !ref[0].busy());
            main(
                    () -> {
                        assertEquals(0, ref[0].reservationId());
                        ref[0].onCleared();
                        ref[0] =
                                new ReportViewModel(
                                        ApplicationProvider.getApplicationContext(),
                                        state,
                                        baseUrl);
                        ref[0].ensureReservation();
                    });
            try {
                assertEquals(first, server.takeRequest(5, TimeUnit.SECONDS).getBody().readUtf8());
                await(() -> !ref[0].busy());
                main(() -> assertEquals("000456", ref[0].formattedId()));
            } finally {
                main(() -> ref[0].onCleared());
            }
        }
    }

    @Test
    public void processRestoredTrackingRefreshesItsPreviouslyDisplayedStatus() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.enqueue(new MockResponse().setBody("{\"status\":\"RESOLVED\"}"));
            server.start();
            String baseUrl = server.url("/").toString();
            ReportViewModel[] ref = new ReportViewModel[1];
            main(
                    () ->
                            ref[0] =
                                    new ReportViewModel(
                                            ApplicationProvider.getApplicationContext(),
                                            new SavedStateHandle(
                                                    java.util.Map.of(
                                                            "screen",
                                                            ReportViewModel.TRACKING,
                                                            "trackingInput",
                                                            "000123",
                                                            "trackingStatus",
                                                            "OPEN")),
                                            baseUrl));
            try {
                assertEquals(
                        "/api/report-status/000123",
                        server.takeRequest(5, TimeUnit.SECONDS).getPath());
                await(() -> ref[0].text("trackingStatus").equals("RESOLVED"));
            } finally {
                main(() -> ref[0].onCleared());
            }
        }
    }
}
