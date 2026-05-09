package com.example.health;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private SensorManager sensorManager;

    private Sensor temperatureSensor, pressureSensor, humidSensor, proximitySensor,
            lightSensor, magneticSensor, gyroscopeSensor, accelerometerSensor;

    private TextView temperatureTextView, pressureTextView, humidTextView, proximityTextView,
            lightTextView, magneticTextView, stepTextView, gyroTextView;

    private boolean isWalking = false;
    private int stepCount = 0;
    private static final float STEP_THRESHOLD = 12.0f;

    private Button resetButton;
    private ProgressBar progressBar;
    private static final float TARGET = 100;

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

        resetButton = findViewById(R.id.resetButton);
        progressBar = findViewById(R.id.progressBar);
        stepTextView = findViewById(R.id.stepTextView);
        gyroTextView = findViewById(R.id.gyroTextView);

        createSensors();
        registerSensors();

        progressBar.setProgress((int) ((100 * stepCount) / TARGET));

        resetButton.setOnClickListener(v -> {
            stepCount = 0;
            stepTextView.setText("0");
            progressBar.setProgress(0);
        });
    }

    private void createSensors() {
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);

        temperatureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_AMBIENT_TEMPERATURE);
        if (temperatureSensor != null) {
            temperatureTextView = findViewById(R.id.tempTextView);
            temperatureTextView.setVisibility(View.VISIBLE);
        }

        pressureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE);
        if (pressureSensor != null) {
            pressureTextView = findViewById(R.id.pressureTextView);
            pressureTextView.setVisibility(View.VISIBLE);
        }

        humidSensor = sensorManager.getDefaultSensor(Sensor.TYPE_RELATIVE_HUMIDITY);
        if (humidSensor != null) {
            humidTextView = findViewById(R.id.humidTextView);
            humidTextView.setVisibility(View.VISIBLE);
        }

        proximitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        if (proximitySensor != null) {
            proximityTextView = findViewById(R.id.proximityTextView);
            proximityTextView.setVisibility(View.VISIBLE);
        }

        lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
        if (lightSensor != null) {
            lightTextView = findViewById(R.id.lightTextView);
            lightTextView.setVisibility(View.VISIBLE);
        }

        magneticSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
        if (magneticSensor != null) {
            magneticTextView = findViewById(R.id.magneticTextView);
            magneticTextView.setVisibility(View.VISIBLE);
        }

        gyroscopeSensor = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        accelerometerSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
    }

    private void registerSensors() {
        SensorEventListener sensorListener = new SensorEventListener() {
            @Override
            public void onAccuracyChanged(Sensor sensor, int accuracy) {
            }

            @Override
            public void onSensorChanged(SensorEvent event) {

                if (event.sensor.getType() == Sensor.TYPE_AMBIENT_TEMPERATURE) {
                    float value = event.values[0];
                    temperatureTextView.setText("🌡️ " + String.format("%.0f", value) + "°C");
                }

                if (event.sensor.getType() == Sensor.TYPE_PRESSURE) {
                    float value = event.values[0];
                    pressureTextView.setText("🕛 " + String.format("%.0f", value) + "hPA");
                }

                if (event.sensor.getType() == Sensor.TYPE_RELATIVE_HUMIDITY) {
                    float value = event.values[0];
                    humidTextView.setText("💧 " + String.format("%.0f", value) + "%");
                }

                if (event.sensor.getType() == Sensor.TYPE_PROXIMITY) {
                    float value = event.values[0];
                    proximityTextView.setText("📏 " + String.format("%.0f", value) + "cm");
                }

                if (event.sensor.getType() == Sensor.TYPE_LIGHT) {
                    float value = event.values[0];
                    lightTextView.setText("💡 " + String.format("%.0f", value) + "lux");
                }

                if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
                    float[] values = event.values;
                    float azimuth = (float) Math.toDegrees(Math.atan2(values[0], values[1]));
                    if (azimuth < 0) azimuth += 360;
                    magneticTextView.setText("🧭 " + String.format("%.0f", azimuth) + "°");
                }

                if (event.sensor.getType() == Sensor.TYPE_GYROSCOPE) {
                    float xAxis = event.values[0];
                    float yAxis = event.values[1];
                    float zAxis = event.values[2];

                    gyroTextView.setText(
                            "X: " + String.format("%.1f", xAxis) +
                                    "\nY: " + String.format("%.1f", yAxis) +
                                    "\nZ: " + String.format("%.1f", zAxis)
                    );
                }

                if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
                    float x = event.values[0];
                    float y = event.values[1];
                    float z = event.values[2];

                    float acceleration = (float) Math.sqrt(x * x + y * y + z * z);

                    if (isWalking && acceleration < STEP_THRESHOLD) {
                        isWalking = false;
                    } else if (!isWalking && acceleration > STEP_THRESHOLD) {
                        isWalking = true;
                        stepCount++;
                        stepTextView.setText(String.valueOf(stepCount));
                        progressBar.setProgress((int) ((100 * stepCount) / TARGET));
                    }
                }
            }
        };

        if (temperatureSensor != null)
            sensorManager.registerListener(sensorListener, temperatureSensor, SensorManager.SENSOR_DELAY_NORMAL);

        if (pressureSensor != null)
            sensorManager.registerListener(sensorListener, pressureSensor, SensorManager.SENSOR_DELAY_NORMAL);

        if (humidSensor != null)
            sensorManager.registerListener(sensorListener, humidSensor, SensorManager.SENSOR_DELAY_NORMAL);

        if (proximitySensor != null)
            sensorManager.registerListener(sensorListener, proximitySensor, SensorManager.SENSOR_DELAY_NORMAL);

        if (lightSensor != null)
            sensorManager.registerListener(sensorListener, lightSensor, SensorManager.SENSOR_DELAY_NORMAL);

        if (magneticSensor != null)
            sensorManager.registerListener(sensorListener, magneticSensor, SensorManager.SENSOR_DELAY_NORMAL);

        if (gyroscopeSensor != null)
            sensorManager.registerListener(sensorListener, gyroscopeSensor, SensorManager.SENSOR_DELAY_NORMAL);

        if (accelerometerSensor != null)
            sensorManager.registerListener(sensorListener, accelerometerSensor, SensorManager.SENSOR_DELAY_NORMAL);
    }
}