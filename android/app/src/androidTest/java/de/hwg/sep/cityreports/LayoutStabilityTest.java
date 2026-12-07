package de.hwg.sep.cityreports;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import static org.junit.Assert.*;

import android.graphics.Rect;
import android.view.View;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.lifecycle.ViewModelProvider;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

/** Regression for the author's observed moving controls, media and tracking label. */
@RunWith(AndroidJUnit4.class)
public class LayoutStabilityTest {
    private static void idle() {
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
    }

    private static void awaitFooter(ActivityScenario<MainActivity> scenario, int visibility) {
        // An idle application looper does not mean the separate IME process has
        // delivered its window insets, especially on a freshly booted emulator.
        for (int attempt = 0; attempt < 50; attempt++) {
            boolean[] matched = {false};
            scenario.onActivity(
                    a -> matched[0] = a.findViewById(R.id.footer).getVisibility() == visibility);
            if (matched[0]) {
                idle();
                return;
            }
            android.os.SystemClock.sleep(100);
        }
        fail("Keyboard insets did not produce the expected footer visibility");
    }

    private static Rect bounds(View view) {
        int[] position = new int[2];
        view.getLocationOnScreen(position);
        return new Rect(
                position[0],
                position[1],
                position[0] + view.getWidth(),
                position[1] + view.getHeight());
    }

    private static void stationary(MainActivity activity) {
        ScrollView scroll = activity.findViewById(R.id.content_scroll);
        assertFalse(scroll.canScrollVertically(1));
        assertFalse(scroll.canScrollVertically(-1));
    }

    @Test
    public void commonTopAndFramesStayStableThroughFeedbackAndKeyboard() {
        try (ActivityScenario<MainActivity> scenario =
                ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.start_report)).perform(click());
            int[] top = {0}, frameSize = {0, 0}, viewport = {0, 0};
            Rect[] map = {null}, location = {null}, label = {null};
            scenario.onActivity(
                    a -> {
                        top[0] = bounds(a.findViewById(R.id.category_heading)).top;
                        stationary(a);
                    });
            onView(withId(R.id.category_defect)).perform(click());
            onView(withId(R.id.next)).perform(click());
            scenario.onActivity(
                    a -> {
                        assertEquals(top[0], bounds(a.findViewById(R.id.description_heading)).top);
                        new ViewModelProvider(a)
                                .get(ReportViewModel.class)
                                .changeDescription("Test der stabilen Darstellung");
                    });
            onView(withId(R.id.next)).perform(click());
            idle();
            scenario.onActivity(
                    a -> {
                        assertEquals(top[0], bounds(a.findViewById(R.id.location_heading)).top);
                        stationary(a);
                        View frame = a.findViewById(R.id.map_frame);
                        frameSize[0] = frame.getWidth();
                        frameSize[1] = frame.getHeight();
                        map[0] = bounds(a.findViewById(R.id.map));
                        location[0] = bounds(a.findViewById(R.id.location));
                        viewport[0] = map[0].width();
                        viewport[1] = map[0].height();
                        TextView feedback = a.findViewById(R.id.location_feedback);
                        feedback.setText(
                                "Standort übernommen. Sie können den Ort auf der Karte"
                                        + " korrigieren.");
                        feedback.setVisibility(View.VISIBLE);
                    });
            idle();
            scenario.onActivity(
                    a -> {
                        assertEquals(map[0], bounds(a.findViewById(R.id.map)));
                        assertEquals(location[0], bounds(a.findViewById(R.id.location)));
                        stationary(a);
                        new ViewModelProvider(a).get(ReportViewModel.class).select(49.4774, 8.4452);
                    });
            onView(withId(R.id.next)).perform(click());
            idle();
            scenario.onActivity(
                    a -> {
                        assertEquals(top[0], bounds(a.findViewById(R.id.photo_heading)).top);
                        stationary(a);
                        assertEquals(frameSize[0], a.findViewById(R.id.photo_frame).getWidth());
                        assertEquals(frameSize[1], a.findViewById(R.id.photo_frame).getHeight());
                        assertEquals(viewport[0], a.findViewById(R.id.preview).getWidth());
                        assertEquals(viewport[1], a.findViewById(R.id.preview).getHeight());
                        var model = new ViewModelProvider(a).get(ReportViewModel.class);
                        model.home();
                        model.showTracking();
                    });
            idle();
            scenario.onActivity(
                    a -> {
                        assertEquals(top[0], bounds(a.findViewById(R.id.tracking_frame)).top);
                        stationary(a);
                        assertEquals(frameSize[0], a.findViewById(R.id.tracking_frame).getWidth());
                        assertEquals(frameSize[1], a.findViewById(R.id.tracking_frame).getHeight());
                        label[0] = bounds(a.findViewById(R.id.tracking_heading));
                    });
            for (String status : new String[] {"OPEN", "IN_PROGRESS", "RESOLVED", ""}) {
                scenario.onActivity(
                        a -> {
                            var model = new ViewModelProvider(a).get(ReportViewModel.class);
                            model.state.set("trackingStatus", status);
                            model.message("");
                        });
                idle();
                scenario.onActivity(
                        a -> {
                            assertEquals(label[0], bounds(a.findViewById(R.id.tracking_heading)));
                            stationary(a);
                        });
            }
            onView(withId(R.id.tracking_input)).perform(click());
            awaitFooter(scenario, View.GONE);
            scenario.onActivity(
                    a -> {
                        assertEquals(View.GONE, a.findViewById(R.id.footer).getVisibility());
                        assertEquals(frameSize[1], a.findViewById(R.id.tracking_frame).getHeight());
                    });
            onView(withId(R.id.tracking_input)).perform(closeSoftKeyboard());
            awaitFooter(scenario, View.VISIBLE);
            scenario.onActivity(
                    a -> {
                        assertEquals(View.VISIBLE, a.findViewById(R.id.footer).getVisibility());
                        assertEquals(frameSize[1], a.findViewById(R.id.tracking_frame).getHeight());
                    });
        }
    }
}
