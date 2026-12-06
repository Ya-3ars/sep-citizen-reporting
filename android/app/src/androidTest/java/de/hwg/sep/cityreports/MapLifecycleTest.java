package de.hwg.sep.cityreports;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.lifecycle.ViewModelProvider;
import org.junit.Test;
import org.junit.runner.RunWith;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.action.ViewActions.click;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public class MapLifecycleTest {
    @Test public void tapSelectsAndRecreationRetainsPosition() {
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(a -> assertFalse(new ViewModelProvider(a).get(ReportViewModel.class).hasPosition()));
            onView(withId(R.id.map)).perform(click());
            double[] selected=new double[2];
            scenario.onActivity(a -> { var model=new ViewModelProvider(a).get(ReportViewModel.class); assertTrue(model.hasPosition()); selected[0]=model.latitude(); selected[1]=model.longitude(); });
            scenario.recreate();
            scenario.onActivity(a -> { var model=new ViewModelProvider(a).get(ReportViewModel.class); assertEquals(selected[0],model.latitude(),0); assertEquals(selected[1],model.longitude(),0); });
        }
    }
}
