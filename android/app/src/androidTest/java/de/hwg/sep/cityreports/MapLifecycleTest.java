package de.hwg.sep.cityreports;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.lifecycle.ViewModelProvider;
import org.junit.Test;
import org.junit.runner.RunWith;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public class MapLifecycleTest {
    @Test public void tapSelectsAndRecreationRetainsPosition() throws Exception {
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(a -> assertFalse(new ViewModelProvider(a).get(ReportViewModel.class).hasPosition()));
            scenario.onActivity(a -> ((android.widget.ScrollView)a.findViewById(R.id.main)).scrollTo(0,a.findViewById(R.id.map).getTop()-100));
            Thread.sleep(500);
            int[] xy=new int[2];
            scenario.onActivity(a -> { var map=a.findViewById(R.id.map); map.getLocationOnScreen(xy); xy[0]+=map.getWidth()/3; xy[1]+=map.getHeight()/3; });
            var instrumentation=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation();
            long down=android.os.SystemClock.uptimeMillis();
            var press=android.view.MotionEvent.obtain(down,down,android.view.MotionEvent.ACTION_DOWN,xy[0],xy[1],0);
            instrumentation.sendPointerSync(press); press.recycle(); Thread.sleep(100);
            var release=android.view.MotionEvent.obtain(down,android.os.SystemClock.uptimeMillis(),android.view.MotionEvent.ACTION_UP,xy[0],xy[1],0);
            instrumentation.sendPointerSync(release); release.recycle();
            SubmissionIntegrationTest.await(scenario,ReportViewModel::hasPosition);
            double[] selected=new double[2];
            scenario.onActivity(a -> { var model=new ViewModelProvider(a).get(ReportViewModel.class); assertTrue(model.hasPosition()); selected[0]=model.latitude(); selected[1]=model.longitude(); });
            scenario.recreate();
            scenario.onActivity(a -> { var model=new ViewModelProvider(a).get(ReportViewModel.class); assertEquals(selected[0],model.latitude(),0); assertEquals(selected[1],model.longitude(),0); });
        }
    }
}
