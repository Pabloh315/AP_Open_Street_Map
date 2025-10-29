package com.tuempresa.osmfragments;


import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import org.osmdroid.util.GeoPoint;

public class FormFragment extends Fragment {

    private SharedMapViewModel viewModel;

    private EditText inputTitle, inputDescription, inputLat, inputLon;
    private Button btnSave;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_form, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(SharedMapViewModel.class);

        inputTitle = v.findViewById(R.id.inputTitle);
        inputDescription = v.findViewById(R.id.inputDescription);
        inputLat = v.findViewById(R.id.inputLat);
        inputLon = v.findViewById(R.id.inputLon);
        btnSave = v.findViewById(R.id.btnSave);

        // Rellenar lat/lon con el último toque en el mapa
        viewModel.getLastTap().observe(getViewLifecycleOwner(), (GeoPoint gp) -> {
            if (gp != null) {
                inputLat.setText(String.valueOf(gp.getLatitude()));
                inputLon.setText(String.valueOf(gp.getLongitude()));
            }
        });

        btnSave.setOnClickListener(view -> {
            String title = inputTitle.getText().toString().trim();
            String desc  = inputDescription.getText().toString().trim();
            String slat  = inputLat.getText().toString().trim();
            String slon  = inputLon.getText().toString().trim();

            if (TextUtils.isEmpty(title)) {
                Toast.makeText(requireContext(), "Falta el título", Toast.LENGTH_SHORT).show();
                return;
            }
            if (TextUtils.isEmpty(slat) || TextUtils.isEmpty(slon)) {
                Toast.makeText(requireContext(), "Toca el mapa o ingresa lat/lon", Toast.LENGTH_SHORT).show();
                return;
            }

            double lat, lon;
            try {
                lat = Double.parseDouble(slat);
                lon = Double.parseDouble(slon);
            } catch (NumberFormatException e) {
                Toast.makeText(requireContext(), "Lat/Lon inválidos", Toast.LENGTH_SHORT).show();
                return;
            }

            // Agregar al ViewModel (el MapFragment escuchará y dibujará el marcador)
            viewModel.addPlace(new Place(title, desc, lat, lon));
            Toast.makeText(requireContext(), "Marcador guardado", Toast.LENGTH_SHORT).show();

            // Limpia título/descr. (dejamos lat/lon por si guardas varios en la misma zona)
            inputTitle.setText("");
            inputDescription.setText("");
        });
    }
}

