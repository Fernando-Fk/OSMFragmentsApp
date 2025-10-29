package com.example.osmfragmentsapp.ui;

import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.osmfragmentsapp.R;
import com.example.osmfragmentsapp.model.Marcador;
import java.util.Locale;

/**
 * Fragmento de formulario para ingresar datos del marcador.
 * Recibe coordenadas desde la actividad y emite un callback al guardar.
 */
public class FragmentFormulario extends Fragment {

    /** Interface para comunicar el guardado del marcador hacia la Activity. */
    public interface OnGuardarMarcadorListener {
        void onGuardarMarcador(Marcador marcador);
    }

    private OnGuardarMarcadorListener listener;

    private EditText etNombre;
    private EditText etDescripcion;
    private TextView tvLat;
    private TextView tvLon;

    // Últimas coordenadas recibidas desde el mapa
    private double currentLat = Double.NaN;
    private double currentLon = Double.NaN;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnGuardarMarcadorListener) {
            listener = (OnGuardarMarcadorListener) context;
        } else {
            throw new IllegalStateException("La Activity debe implementar OnGuardarMarcadorListener");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_formulario, container, false);
        etNombre = view.findViewById(R.id.etNombre);
        etDescripcion = view.findViewById(R.id.etDescripcion);
        tvLat = view.findViewById(R.id.tvLat);
        tvLon = view.findViewById(R.id.tvLon);
        Button btnGuardar = view.findViewById(R.id.btnGuardar);

        btnGuardar.setOnClickListener(v -> onGuardarClick());
        return view;
    }

    /** Actualiza las coordenadas seleccionadas en el mapa. */
    public void setCoordenadas(double lat, double lon) {
        this.currentLat = lat;
        this.currentLon = lon;
        if (tvLat != null) {
            tvLat.setText(String.format(Locale.US, "%.6f", lat));
        }
        if (tvLon != null) {
            tvLon.setText(String.format(Locale.US, "%.6f", lon));
        }
    }

    private void onGuardarClick() {
        String nombre = etNombre.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();

        if (TextUtils.isEmpty(nombre)) {
            etNombre.setError("Requerido");
            return;
        }
        if (TextUtils.isEmpty(descripcion)) {
            etDescripcion.setError("Requerido");
            return;
        }
        if (Double.isNaN(currentLat) || Double.isNaN(currentLon)) {
            Toast.makeText(getContext(), "Toca el mapa para seleccionar ubicación", Toast.LENGTH_SHORT).show();
            return;
        }

        Marcador marcador = new Marcador(nombre, descripcion, currentLat, currentLon);
        if (listener != null) {
            listener.onGuardarMarcador(marcador);
            Toast.makeText(getContext(), getString(R.string.saved_success), Toast.LENGTH_SHORT).show();
            etNombre.setText("");
            etDescripcion.setText("");
        }
    }
}


