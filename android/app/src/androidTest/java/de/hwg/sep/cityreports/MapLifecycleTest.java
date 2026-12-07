package de.hwg.sep.cityreports;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import static org.junit.Assert.*;

import androidx.lifecycle.ViewModelProvider;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class MapLifecycleTest {
    @Test
    public void tapSelectsAndRecreationRetainsPosition() throws Exception {
        try (ActivityScenario<MainActivity> scenario =
                ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(
                    a -> {
                        var model = new ViewModelProvider(a).get(ReportViewModel.class);
                        assertFalse(model.hasPosition());
                        model.startReport();
                        model.changeCategory(1);
                        model.next();
                        model.changeDescription("Ortstest");
                        model.next();
                    });
            onView(withId(R.id.map)).perform(scrollTo());
            var instrumentation =
                    androidx.test.platform.app.InstrumentationRegistry.getInstrumentation();
            instrumentation.waitForIdleSync();
            int[] xy = new int[2];
            scenario.onActivity(
                    a -> {
                        var map = a.findViewById(R.id.map);
                        var visible = new android.graphics.Rect();
                        assertTrue(map.getGlobalVisibleRect(visible));
                        assertTrue(visible.height() > 100);
                        xy[0] = visible.centerX();
                        xy[1] = visible.centerY();
                    });
            long down = android.os.SystemClock.uptimeMillis();
            var press =
                    android.view.MotionEvent.obtain(
                            down, down, android.view.MotionEvent.ACTION_DOWN, xy[0], xy[1], 0);
            instrumentation.sendPointerSync(press);
            press.recycle();
            Thread.sleep(100);
            var release =
                    android.view.MotionEvent.obtain(
                            down,
                            android.os.SystemClock.uptimeMillis(),
                            android.view.MotionEvent.ACTION_UP,
                            xy[0],
                            xy[1],
                            0);
            instrumentation.sendPointerSync(release);
            release.recycle();
            SubmissionIntegrationTest.await(scenario, ReportViewModel::hasPosition);
            double[] selected = new double[2];
            scenario.onActivity(
                    a -> {
                        var model = new ViewModelProvider(a).get(ReportViewModel.class);
                        assertTrue(model.hasPosition());
                        selected[0] = model.latitude();
                        selected[1] = model.longitude();
                    });
            scenario.recreate();
            scenario.onActivity(
                    a -> {
                        var model = new ViewModelProvider(a).get(ReportViewModel.class);
                        assertEquals(selected[0], model.latitude(), 0);
                        assertEquals(selected[1], model.longitude(), 0);
                    });
        }
    }
}
