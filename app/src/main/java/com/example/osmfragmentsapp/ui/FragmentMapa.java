package com.example.osmfragmentsapp.ui;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.osmfragmentsapp.R;
import com.example.osmfragmentsapp.model.Marcador;

import org.osmdroid.config.Configuration;
import org.osmdroid.events.MapEventsReceiver;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.OverlayItem;
import org.osmdroid.views.overlay.infowindow.InfoWindow;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;
import org.osmdroid.views.overlay.mylocation.SimpleLocationOverlay;
import org.osmdroid.views.overlay.gestures.RotationGestureOverlay;
import org.osmdroid.views.overlay.MapEventsOverlay;

/**
 * Fragmento que muestra el MapView de OSMdroid y permite añadir marcadores.
 * Notifica a la actividad cuando el usuario toca el mapa.
 */
public class FragmentMapa extends Fragment {

    /** Interface para comunicar toques en el mapa hacia la Activity. */
    public interface OnMapaClickListener {
        void onMapaClick(double lat, double lon);
    }

    private OnMapaClickListener listener;
    private MapView mapView;
    private MyLocationNewOverlay myLocationOverlay;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnMapaClickListener) {
            listener = (OnMapaClickListener) context;
        } else {
            throw new IllegalStateException("La Activity debe implementar OnMapaClickListener");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_mapa, container, false);

        // Configuración global de osmdroid (cache, user agent)
        Configuration.getInstance().setUserAgentValue(requireContext().getPackageName());

        mapView = view.findViewById(R.id.map);
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(5.0);
        mapView.getController().setCenter(new GeoPoint(-34.6037, -58.3816)); // Buenos Aires por defecto

        // Gestos de rotación opcional
        RotationGestureOverlay rotationGestureOverlay = new RotationGestureOverlay(mapView);
        rotationGestureOverlay.setEnabled(true);
        mapView.getOverlays().add(rotationGestureOverlay);

        // Overlay para eventos de toque
        MapEventsReceiver receiver = new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint p) {
                if (listener != null) {
                    listener.onMapaClick(p.getLatitude(), p.getLongitude());
                }
                return true;
            }

            @Override
            public boolean longPressHelper(GeoPoint p) {
                return false;
            }
        };
        mapView.getOverlays().add(new MapEventsOverlay(receiver));

        return view;
    }

    /** Añade un marcador visual al mapa y configura su InfoWindow. */
    public void agregarMarcador(Marcador marcador) {
        if (mapView == null) return;
        Marker marker = new Marker(mapView);
        marker.setPosition(new GeoPoint(marcador.getLat(), marcador.getLon()));
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marker.setTitle(marcador.getNombre());
        marker.setSubDescription(marcador.getDescripcion());
        marker.setOnMarkerClickListener((m, map) -> {
            m.showInfoWindow();
            return true;
        });
        mapView.getOverlays().add(marker);
        mapView.invalidate();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mapView != null) mapView.onPause();
    }
}


