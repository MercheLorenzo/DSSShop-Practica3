package es.ugr.dss.dssshop.views;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.api.Result;
import es.ugr.dss.dssshop.model.Store;

public class MapsActivity extends AppCompatActivity implements OnMapReadyCallback {
    private GoogleMap map;
    private Store selected;
    private TextView status;
    private Button infoButton, directionsButton;
    private CancellationTokenSource locationRequest;

    private final ActivityResultLauncher<String[]> permission = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                if (hasLocation()) locate();
                else
                    Ui.toast(this, "Permiso denegado. Puedes consultar los almacenes sin compartir ubicación.");
            });

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_maps);
        status = findViewById(R.id.status);
        infoButton = findViewById(R.id.btnStoreInfo);
        directionsButton = findViewById(R.id.btnDirections);
        infoButton.setEnabled(false);
        directionsButton.setEnabled(false);
        Navigation.bind(this, () -> true, null);
        findViewById(R.id.btnLocation).setOnClickListener(v -> {
            if (hasLocation()) locate();
            else permission.launch(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION});
        });
        infoButton.setOnClickListener(v -> showStoreInfo());
        directionsButton.setOnClickListener(v -> directions());
        SupportMapFragment f = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (f != null) f.getMapAsync(this);
    }

    @Override
    public void onMapReady(GoogleMap m) {
        map = m;
        map.getUiSettings().setZoomControlsEnabled(true);
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(37.1773, -3.5986), 12));
        map.setOnMarkerClickListener(marker -> {
            if (marker.getTag() instanceof Store) select((Store) marker.getTag());
            return false; // Show the standard info window with title and address.
        });
        map.setOnInfoWindowClickListener(marker -> {
            if (marker.getTag() instanceof Store) {
                select((Store) marker.getTag());
                showStoreInfo();
            }
        });
        Result.run(ApiClient.getProductApi().getStores(), stores -> {
            if (isDestroyed() || isFinishing()) return;
            if (stores == null || stores.isEmpty()) {
                status.setText("No hay almacenes disponibles");
                return;
            }
            for (Store s : stores) {
                Marker marker = map.addMarker(new MarkerOptions()
                        .position(new LatLng(s.latitude, s.longitude))
                        .title(s.name).snippet(s.displayAddress()));
                if (marker != null) marker.setTag(s);
            }
            status.setText(stores.size() + " almacenes. Selecciona un marcador");
        }, e -> {
            if (!isDestroyed() && !isFinishing()) status.setText(e);
        });
        if (hasLocation()) locate();
    }

    private void select(Store store) {
        selected = store;
        status.setText(store.name + " seleccionado");
        infoButton.setEnabled(true);
        directionsButton.setEnabled(true);
    }

    private void showStoreInfo() {
        if (selected == null) return;
        new AlertDialog.Builder(this)
                .setTitle(selected.name)
                .setMessage("Dirección de referencia:\n" + selected.displayAddress()
                        + "\n\nUbicación de demostración académica. No es un almacén comercial real.")
                .setNegativeButton("Cerrar", null)
                .setPositiveButton("Indicaciones", (dialog, which) -> directions())
                .show();
    }

    private boolean hasLocation() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    @SuppressWarnings("MissingPermission")
    private void locate() {
        if (map == null || !hasLocation()) return;
        map.setMyLocationEnabled(true);
        if (locationRequest != null) locationRequest.cancel();
        locationRequest = new CancellationTokenSource();
        int priority = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED ? Priority.PRIORITY_HIGH_ACCURACY
                : Priority.PRIORITY_BALANCED_POWER_ACCURACY;
        LocationServices.getFusedLocationProviderClient(this)
                .getCurrentLocation(priority, locationRequest.getToken())
                .addOnSuccessListener(this, l -> {
                    if (l != null) map.animateCamera(CameraUpdateFactory.newLatLngZoom(
                            new LatLng(l.getLatitude(), l.getLongitude()), 14));
                    else Ui.toast(this, "Ubicación no disponible; activa la localización");
                }).addOnFailureListener(this, e -> Ui.toast(this, "No se pudo obtener ubicación"));
    }

    private void directions() {
        if (selected == null) {
            Ui.toast(this, "Selecciona primero un almacén");
            return;
        }
        Uri uri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination="
                + selected.latitude + "," + selected.longitude + "&travelmode=driving");
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (ActivityNotFoundException e) {
            Ui.toast(this, "No hay aplicación para abrir indicaciones");
        }
    }

    @Override
    protected void onDestroy() {
        if (locationRequest != null) locationRequest.cancel();
        super.onDestroy();
    }
}
