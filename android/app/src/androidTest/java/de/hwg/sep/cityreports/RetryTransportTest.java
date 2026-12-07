package de.hwg.sep.cityreports;

import static org.junit.Assert.*;

import androidx.lifecycle.SavedStateHandle;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import okhttp3.mockwebserver.*;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Map;
import java.util.concurrent.TimeUnit;

@RunWith(AndroidJUnit4.class)
public class RetryTransportTest {
    private void main(Runnable work) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(work);
    }

    @Test
    public void lostResponseRetriesIdenticalSnapshotAndSuccessClearsIt() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.enqueue(
                    new MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AFTER_REQUEST));
            server.enqueue(
                    new MockResponse()
                            .setResponseCode(200)
                            .setHeader("Content-Type", "application/json")
                            .setBody("{\"id\":42}"));
            server.start();
            String baseUrl = server.url("/").toString();
            ReportViewModel[] ref = new ReportViewModel[1];
            main(
                    () -> {
                        ref[0] =
                                new ReportViewModel(
                                        ApplicationProvider.getApplicationContext(),
                                        new SavedStateHandle(
                                                Map.of(
                                                        "description",
                                                        "Retry test",
                                                        "category",
                                                        1,
                                                        "latitude",
                                                        0.0,
                                                        "longitude",
                                                        0.0,
                                                        "draftRequestId",
                                                        java.util.UUID.randomUUID().toString(),
                                                        "reservationId",
                                                        42L)),
                                        baseUrl);
                        ref[0].submit();
                    });
            RecordedRequest first = server.takeRequest(10, TimeUnit.SECONDS);
            assertNotNull(first);
            await(ref[0]);
            String[] snapshot = {null};
            main(
                    () -> {
                        assertTrue(ref[0].locked());
                        assertTrue(ref[0].text("message").contains("nicht bestätigt"));
                        snapshot[0] = ref[0].text("snapshot");
                        ref[0].submit();
                    });
            RecordedRequest retry = server.takeRequest(10, TimeUnit.SECONDS);
            assertNotNull(retry);
            assertTrue(first.getBody().readUtf8().contains(snapshot[0]));
            assertTrue(retry.getBody().readUtf8().contains(snapshot[0]));
            await(ref[0]);
            main(
                    () -> {
                        assertFalse(ref[0].locked());
                        assertEquals("", ref[0].text("description"));
                        assertTrue(ref[0].submitted());
                        assertEquals("000042", ref[0].formattedId());
                        ref[0].onCleared();
                    });
        }
    }

    private void await(ReportViewModel model) throws Exception {
        for (int i = 0; i < 300; i++) {
            boolean[] busy = {true};
            main(() -> busy[0] = model.busy());
            if (!busy[0]) return;
            Thread.sleep(100);
        }
        fail("Request did not finish");
    }
}
