package de.hwg.sep.cityreports;
import androidx.lifecycle.SavedStateHandle;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.Map;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public class SavedSubmissionTest {
    @Test public void processRestoredSnapshotStaysImmutable() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            var saved=new SavedStateHandle(Map.of("snapshot","{\"clientRequestId\":\"stable\"}","latitude",0.0,"longitude",0.0,"photo","/saved/photo"));
            var model=new ReportViewModel(ApplicationProvider.getApplicationContext(),saved);
            assertTrue(model.locked()); assertFalse(model.busy()); assertTrue(model.hasPosition());
            model.select(10,20); model.removePhoto();
            assertEquals(0,model.latitude(),0); assertEquals("/saved/photo",model.text("photo"));
            assertTrue(model.text("message").contains("nicht bestätigt"));
        });
    }
}
