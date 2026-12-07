package de.hwg.sep.cityreports;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.*;

import static org.junit.Assert.*;

import android.widget.*;

import androidx.lifecycle.ViewModelProvider;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class GuidedFlowTest {
    @Test
    public void requiredStepsSingleChoiceBackAndCancellation() throws Exception {
        try (ActivityScenario<MainActivity> scenario =
                ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.start_report)).perform(click());
            onView(withId(R.id.next)).perform(click());
            scenario.onActivity(
                    a -> {
                        var m = new ViewModelProvider(a).get(ReportViewModel.class);
                        assertEquals(ReportViewModel.CATEGORY, m.screen());
                        assertEquals("Diese Angabe\nist verpflichtend", m.text("navHint"));
                    });
            onView(withId(R.id.category_defect)).perform(click());
            onView(withId(R.id.category_parking)).perform(click());
            scenario.onActivity(
                    a -> {
                        assertFalse(
                                ((RadioButton) a.findViewById(R.id.category_defect)).isChecked());
                        assertTrue(
                                ((RadioButton) a.findViewById(R.id.category_parking)).isChecked());
                    });
            onView(withId(R.id.next)).perform(click());
            onView(withId(R.id.next)).perform(click());
            scenario.onActivity(
                    a ->
                            assertEquals(
                                    ReportViewModel.DESCRIPTION,
                                    new ViewModelProvider(a).get(ReportViewModel.class).screen()));
            onView(withId(R.id.description)).perform(click());
            // Check the promised focus behavior before keyboard dismissal, which can
            // legitimately move focus on different Android/IME configurations.
            scenario.onActivity(
                    a ->
                            assertEquals(
                                    "",
                                    ((EditText) a.findViewById(R.id.description))
                                            .getHint()
                                            .toString()));
            onView(withId(R.id.description))
                    .perform(replaceText("Falsch geparktes Fahrzeug"), closeSoftKeyboard());
            onView(withId(R.id.next)).perform(click());
            onView(withId(R.id.next)).perform(click());
            scenario.onActivity(
                    a -> {
                        var m = new ViewModelProvider(a).get(ReportViewModel.class);
                        assertEquals(ReportViewModel.LOCATION, m.screen());
                        m.select(49.4774, 8.4452);
                    });
            onView(withId(R.id.next)).perform(click());
            scenario.recreate();
            scenario.onActivity(
                    a -> {
                        var m = new ViewModelProvider(a).get(ReportViewModel.class);
                        assertEquals(ReportViewModel.PHOTO, m.screen());
                        assertEquals(4, m.category());
                        assertEquals("Falsch geparktes Fahrzeug", m.text("description"));
                        ScrollView scroll = a.findViewById(R.id.content_scroll);
                        assertFalse(scroll.canScrollVertically(1));
                        assertFalse(scroll.canScrollVertically(-1));
                    });
            onView(withId(R.id.back)).perform(click());
            onView(withId(R.id.next)).perform(click());
            onView(withId(R.id.next)).perform(click());
            SubmissionIntegrationTest.await(scenario, m -> m.reservationId() > 0 && !m.busy());
            onView(withId(R.id.next)).perform(click());
            scenario.onActivity(
                    a -> {
                        var m = new ViewModelProvider(a).get(ReportViewModel.class);
                        assertEquals(ReportViewModel.SUBMIT, m.screen());
                        assertFalse(m.submitted());
                    });
            onView(withId(R.id.cancel_report)).perform(click());
            onView(withText("Zurück")).inRoot(isDialog()).perform(click());
            scenario.onActivity(
                    a ->
                            assertEquals(
                                    ReportViewModel.SUBMIT,
                                    new ViewModelProvider(a).get(ReportViewModel.class).screen()));
            onView(withId(R.id.cancel_report)).perform(click());
            onView(withText("Abbrechen")).inRoot(isDialog()).perform(click());
            scenario.onActivity(
                    a -> {
                        var m = new ViewModelProvider(a).get(ReportViewModel.class);
                        assertEquals(ReportViewModel.HOME, m.screen());
                        assertEquals("", m.text("description"));
                    });
            onView(withId(R.id.start_tracking)).perform(click());
            scenario.onActivity(
                    a -> {
                        EditText input = a.findViewById(R.id.tracking_input);
                        input.setText("1234567");
                        assertEquals("123456", input.getText().toString());
                    });
            onView(withId(R.id.back)).perform(click());
        }
    }
}
