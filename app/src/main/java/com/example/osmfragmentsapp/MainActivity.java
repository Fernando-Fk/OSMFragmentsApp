package com.example.osmfragmentsapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.osmfragmentsapp.model.Marcador;
import com.example.osmfragmentsapp.ui.FragmentFormulario;
import com.example.osmfragmentsapp.ui.FragmentMapa;

/**
 * Activity principal que aloja el formulario y el mapa.
 * Media la comunicación entre ambos fragments.
 */
public class MainActivity extends AppCompatActivity implements
        FragmentMapa.OnMapaClickListener,
        FragmentFormulario.OnGuardarMarcadorListener {

    private static final int REQ_LOCATION = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        checkAndRequestPermissions();
    }

    private void checkAndRequestPermissions() {
        boolean fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        boolean coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;

        if (!fine || !coarse) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    REQ_LOCATION);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_LOCATION) {
            boolean granted = true;
            for (int r : grantResults) {
                if (r != PackageManager.PERMISSION_GRANTED) {
                    granted = false;
                    break;
                }
            }
            if (!granted) {
                Toast.makeText(this, R.string.permission_denied, Toast.LENGTH_SHORT).show();
            }
        }
    }

    // FragmentMapa -> Activity: usuario tocó el mapa
    @Override
    public void onMapaClick(double lat, double lon) {
        FragmentFormulario form = (FragmentFormulario) getSupportFragmentManager()
                .findFragmentById(R.id.fragment_formulario);
        if (form != null) {
            form.setCoordenadas(lat, lon);
        }
    }

    // FragmentFormulario -> Activity: usuario guardó marcador
    @Override
    public void onGuardarMarcador(Marcador marcador) {
        FragmentMapa mapa = (FragmentMapa) getSupportFragmentManager()
                .findFragmentById(R.id.fragment_mapa);
        if (mapa != null) {
            mapa.agregarMarcador(marcador);
        }

        // Mostrar un dialog con los datos guardados como feedback
        new AlertDialog.Builder(this)
                .setTitle(R.string.marker_dialog_title)
                .setMessage(marcador.getNombre() + "\n" + marcador.getDescripcion())
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }
}