package de.hwg.sep.cityreports;

import static org.junit.Assert.*;

import androidx.core.os.CancellationSignal;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;

@RunWith(AndroidJUnit4.class)
public class LocationLookupTest {
    static class Source implements LocationLookup.Source {
        List<String> providers = List.of("network", "gps");
        final List<Consumer<LocationLookup.Fix>> callbacks = new ArrayList<>();

        public List<String> providers() {
            return providers;
        }

        public void request(
                String provider,
                CancellationSignal cancellation,
                Consumer<LocationLookup.Fix> callback) {
            callbacks.add(callback);
        }
    }

    void main(Runnable work) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(work);
    }

    @Test
    public void deadlineAndProviderFallbackAreBounded() throws Exception {
        var source = new Source();
        var done = new CountDownLatch(1);
        main(
                () ->
                        new LocationLookup(source, 150, 50)
                                .start(
                                        new LocationLookup.Listener() {
                                            public void found(double lat, double lon) {
                                                fail("No provider returned a fix");
                                            }

                                            public void unavailable() {
                                                done.countDown();
                                            }
                                        }));
        assertTrue(done.await(2, TimeUnit.SECONDS));
        main(() -> assertEquals(2, source.callbacks.size()));
    }

    @Test
    public void cancellationIgnoresLateFixAndOlderProviderCallback() throws Exception {
        var source = new Source();
        LocationLookup[] lookup = new LocationLookup[1];
        int[] updates = {0};
        main(
                () -> {
                    lookup[0] = new LocationLookup(source, 500, 50);
                    lookup[0].start(
                            new LocationLookup.Listener() {
                                public void found(double lat, double lon) {
                                    updates[0]++;
                                }

                                public void unavailable() {
                                    updates[0]++;
                                }
                            });
                    lookup[0].cancel();
                    source.callbacks.get(0).accept(new LocationLookup.Fix(1, 2, 0));
                });
        Thread.sleep(200);
        main(() -> assertEquals(0, updates[0]));
    }

    @Test
    public void staleFixFallsBackAndZeroApproximateCoordinatesAreAccepted() {
        var source = new Source();
        double[] found = {99, 99};
        main(
                () -> {
                    new LocationLookup(source, 1000, 500)
                            .start(
                                    new LocationLookup.Listener() {
                                        public void found(double lat, double lon) {
                                            found[0] = lat;
                                            found[1] = lon;
                                        }

                                        public void unavailable() {
                                            fail("Fresh GPS fix available");
                                        }
                                    });
                    source.callbacks.get(0).accept(new LocationLookup.Fix(5, 6, 120001));
                    source.callbacks
                            .get(0)
                            .accept(new LocationLookup.Fix(7, 8, 0)); // old provider must not win
                    source.callbacks.get(1).accept(new LocationLookup.Fix(0, 0, 0));
                    assertEquals(0, found[0], 0);
                    assertEquals(0, found[1], 0);
                });
    }
}
