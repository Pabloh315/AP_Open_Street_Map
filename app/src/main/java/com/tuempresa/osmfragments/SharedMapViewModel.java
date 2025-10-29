package com.tuempresa.osmfragments;


import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import org.osmdroid.util.GeoPoint;

import java.util.ArrayList;
import java.util.List;

public class SharedMapViewModel extends ViewModel {

    // Último tap en el mapa (para llenar form)
    private final MutableLiveData<GeoPoint> lastTap = new MutableLiveData<>();

    // Lista in-memory de lugares guardados
    private final MutableLiveData<List<Place>> places = new MutableLiveData<>(new ArrayList<>());

    public LiveData<GeoPoint> getLastTap() {
        return lastTap;
    }

    public void setLastTap(GeoPoint gp) {
        lastTap.setValue(gp);
    }

    public LiveData<List<Place>> getPlaces() {
        return places;
    }

    public void addPlace(Place p) {
        List<Place> current = places.getValue();
        if (current == null) current = new ArrayList<>();
        current.add(p);
        places.setValue(current);
    }
}
