package com.tuempresa.osmfragments;



import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.events.MapEventsReceiver;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.MapEventsOverlay;
import org.osmdroid.views.overlay.Marker;

import java.util.List;

public class MapFragment extends Fragment {

    private SharedMapViewModel viewModel;
    private MapView mapView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_map, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(SharedMapViewModel.class);
        mapView = v.findViewById(R.id.map);

        // Configuración básica del MapView
        mapView.setMultiTouchControls(true);
        mapView.setTilesScaledToDpi(true);

        // Centro inicial (ej: La Paz, Bolivia) y zoom
        GeoPoint start = new GeoPoint(-16.4897, -68.1193);
        IMapController controller = mapView.getController();
        controller.setZoom(12.0);
        controller.setCenter(start);

        // Overlay para detectar taps
        MapEventsOverlay eventsOverlay = new MapEventsOverlay(requireContext(), new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint p) {
                // Enviar último tap al ViewModel (el Form se rellenará)
                viewModel.setLastTap(p);
                return true; // consumimos el evento
            }

            @Override
            public boolean longPressHelper(GeoPoint p) {
                return false;
            }
        });
        mapView.getOverlays().add(eventsOverlay);

        // Observa la lista de lugares: al cambiar, dibuja marcadores
        viewModel.getPlaces().observe(getViewLifecycleOwner(), this::renderMarkers);
    }

    private void renderMarkers(List<Place> places) {
        // Limpia marcadores previos (deja el overlay de eventos)
        // Una forma simple: elimina todos los Marker (pero conserva el eventsOverlay)
        // Para simplicidad, removemos todos y re-agregamos el eventsOverlay:
        mapView.getOverlays().clear();

        // Reagregamos el eventsOverlay para seguir captando taps
        MapEventsOverlay eventsOverlay = new MapEventsOverlay(requireContext(), new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint p) {
                viewModel.setLastTap(p);
                return true;
            }
            @Override
            public boolean longPressHelper(GeoPoint p) { return false; }
        });
        mapView.getOverlays().add(eventsOverlay);

        // Agregamos cada marcador
        for (Place p : places) {
            Marker m = new Marker(mapView);
            m.setPosition(new GeoPoint(p.latitude, p.longitude));
            m.setTitle(p.title);
            // Al tocar el marcador, mostrar la info (title/snippet) → InfoWindow por defecto
            m.setSnippet(p.description == null ? "" : p.description);
            m.setOnMarkerClickListener((marker, mapView) -> {
                marker.showInfoWindow();
                mapView.getController().animateTo(marker.getPosition());
                return true; // consumimos el click
            });
            mapView.getOverlays().add(m);
        }

        mapView.invalidate();
    }

    @Override
    public void onResume() {
        super.onResume();
        mapView.onResume(); // necesario para osmdroid
    }

    @Override
    public void onPause() {
        super.onPause();
        mapView.onPause(); // necesario para osmdroid
    }
}
