package de.hwg.sep.cityreports;

import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;

public class ReportViewModel extends ViewModel {
    final SavedStateHandle state;
    public ReportViewModel(SavedStateHandle state) { this.state=state; }
    public boolean hasPosition() { return state.contains("latitude") && state.contains("longitude"); }
    public double latitude() { Double value=state.get("latitude"); return value == null ? 49.4774 : value; }
    public double longitude() { Double value=state.get("longitude"); return value == null ? 8.4452 : value; }
    public void select(double latitude, double longitude) { state.set("latitude",latitude); state.set("longitude",longitude); }
}
