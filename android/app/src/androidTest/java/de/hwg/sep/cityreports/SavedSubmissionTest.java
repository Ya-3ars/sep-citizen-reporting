package de.hwg.sep.cityreports;

import static org.junit.Assert.*;

import androidx.lifecycle.SavedStateHandle;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Map;

@RunWith(AndroidJUnit4.class)
public class SavedSubmissionTest {
    @Test
    public void processRestoredSnapshotStaysImmutable() {
        InstrumentationRegistry.getInstrumentation()
                .runOnMainSync(
                        () -> {
                            var saved =
                                    new SavedStateHandle(
                                            Map.of(
                                                    "snapshot",
                                                    "{\"clientRequestId\":\"stable\"}",
                                                    "latitude",
                                                    0.0,
                                                    "longitude",
                                                    0.0,
                                                    "photo",
                                                    "/saved/photo"));
                            var model =
                                    new ReportViewModel(
                                            ApplicationProvider.getApplicationContext(), saved);
                            assertTrue(model.locked());
                            assertFalse(model.busy());
                            assertTrue(model.hasPosition());
                            model.select(10, 20);
                            model.removePhoto();
                            assertEquals(0, model.latitude(), 0);
                            assertEquals("/saved/photo", model.text("photo"));
                            assertTrue(model.text("message").contains("nicht bestätigt"));
                            model.onCleared();
                        });
    }

    @Test
    public void legacyDraftAndPendingUuidSurviveUpgradeAndReceiptSurvivesRestore() {
        InstrumentationRegistry.getInstrumentation()
                .runOnMainSync(
                        () -> {
                            String key = java.util.UUID.randomUUID().toString();
                            var state =
                                    new SavedStateHandle(
                                            Map.of(
                                                    "category",
                                                    1,
                                                    "description",
                                                    "Schaden aus früherer Version",
                                                    "snapshot",
                                                    "{\"clientRequestId\":\"" + key + "\"}"));
                            var old =
                                    new ReportViewModel(
                                            ApplicationProvider.getApplicationContext(), state);
                            assertEquals(2, old.category());
                            assertEquals(key, old.text("draftRequestId"));
                            assertEquals(ReportViewModel.SUBMIT, old.screen());
                            assertTrue(old.locked());
                            old.onCleared();
                            var receipt =
                                    new ReportViewModel(
                                            ApplicationProvider.getApplicationContext(),
                                            new SavedStateHandle(
                                                    Map.of(
                                                            "screen",
                                                            ReportViewModel.SUBMIT,
                                                            "confirmedId",
                                                            123L)));
                            assertTrue(receipt.submitted());
                            assertEquals("000123", receipt.formattedId());
                            receipt.next();
                            assertEquals(ReportViewModel.HOME, receipt.screen());
                            receipt.onCleared();
                        });
    }
}
