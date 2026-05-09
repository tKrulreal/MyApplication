package com.example.weather;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView locationTextView;
    private TextView tempTextView;
    private TextView humidTextView;
    private TextView cloudTextView;
    private TextView rainTextView;
    private TextView windTextView;
    private TextView textView;
    private ProgressBar progressBar;
    private MapView mapView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        locationTextView = findViewById(R.id.locationTextView);
        tempTextView = findViewById(R.id.tempTextView);
        humidTextView = findViewById(R.id.humidTextView);
        cloudTextView = findViewById(R.id.cloudTextView);
        rainTextView = findViewById(R.id.rainTextView);
        windTextView = findViewById(R.id.windTextView);
        textView = findViewById(R.id.textView);
        progressBar = findViewById(R.id.progressBar);
        mapView = findViewById(R.id.mapView);

        mapView.onCreate(savedInstanceState);
        mapView.onResume();

        mapView.getMapAsync(googleMap -> {
            FusedLocationProviderClient fusedLocationClient =
                    LocationServices.getFusedLocationProviderClient(this);

            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                            != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                        },
                        1001
                );
                return;
            }

            googleMap.setMyLocationEnabled(true);

            fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
                if (location != null) {
                    LatLng myLocation = new LatLng(location.getLatitude(), location.getLongitude());
                    googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(myLocation, 12));
                    googleMap.clear();
                    googleMap.addMarker(new MarkerOptions().position(myLocation).title("You are here"));
                    showInfo(myLocation);
                }
            });

            googleMap.setOnCameraIdleListener(() -> {
                LatLng myLocation = googleMap.getCameraPosition().target;
                googleMap.clear();
                googleMap.addMarker(new MarkerOptions().position(myLocation).title("Selected location"));
                showInfo(myLocation);
            });
        });
    }

    private void showInfo(LatLng location) {
        textView.setText(
                convertToDegreeMinutesSeconds(location.longitude) + ", " +
                        convertToDegreeMinutesSeconds(location.latitude)
        );

        locationTextView.setText(getCityName(location.latitude, location.longitude));

        progressBar.setVisibility(View.VISIBLE);

        tempTextView.setVisibility(View.INVISIBLE);
        humidTextView.setVisibility(View.INVISIBLE);
        cloudTextView.setVisibility(View.INVISIBLE);
        rainTextView.setVisibility(View.INVISIBLE);
        windTextView.setVisibility(View.INVISIBLE);

        new Thread(() -> {
            HttpURLConnection urlConnection = null;
            try {
                String API_URL =
                        "https://api.open-meteo.com/v1/forecast?latitude=" + location.latitude +
                                "&longitude=" + location.longitude +
                                "&current=temperature_2m,relative_humidity_2m,rain,cloud_cover,wind_speed_10m";

                URL url = new URL(API_URL);
                urlConnection = (HttpURLConnection) url.openConnection();
                urlConnection.setRequestMethod("GET");
                urlConnection.connect();

                InputStream in = urlConnection.getInputStream();
                BufferedReader reader = new BufferedReader(new InputStreamReader(in));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                JSONObject baseJsonResponse = new JSONObject(response.toString());
                JSONObject currentJsonObject = baseJsonResponse.getJSONObject("current");

                double temperature = currentJsonObject.getDouble("temperature_2m");
                double humidity = currentJsonObject.getDouble("relative_humidity_2m");
                double rain = currentJsonObject.getDouble("rain");
                double cloud = currentJsonObject.getDouble("cloud_cover");
                double wind = currentJsonObject.getDouble("wind_speed_10m");

                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);

                    tempTextView.setVisibility(View.VISIBLE);
                    humidTextView.setVisibility(View.VISIBLE);
                    cloudTextView.setVisibility(View.VISIBLE);
                    rainTextView.setVisibility(View.VISIBLE);
                    windTextView.setVisibility(View.VISIBLE);

                    tempTextView.setText("🌡️ " + (int) temperature + "°C");
                    humidTextView.setText("💧 " + (int) humidity + "%");
                    cloudTextView.setText("☁ " + (int) cloud + "%");
                    rainTextView.setText("🌧 " + (int) rain + " mm");
                    windTextView.setText("🌪 " + (int) wind + " km/h");
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    locationTextView.setText("Không tải được dữ liệu");
                });
            } finally {
                if (urlConnection != null) {
                    urlConnection.disconnect();
                }
            }
        }).start();
    }

    private String convertToDegreeMinutesSeconds(double coordinate) {
        int degrees = (int) coordinate;
        double minutesRaw = Math.abs((coordinate - degrees) * 60);
        int minutes = (int) minutesRaw;
        int seconds = (int) ((minutesRaw - minutes) * 60);
        return degrees + "°" + minutes + "'" + seconds + "\"";
    }

    private String getCityName(double latitude, double longitude) {
        try {
            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                if (address.getAdminArea() != null) return address.getAdminArea();
                if (address.getLocality() != null) return address.getLocality();
                return address.getCountryName();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "Unknown location";
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mapView != null) mapView.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mapView != null) mapView.onDestroy();
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        if (mapView != null) mapView.onLowMemory();
    }
}