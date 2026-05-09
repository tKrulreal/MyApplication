package com.example.myapplication;

import static android.Manifest.permission.READ_MEDIA_IMAGES;

import android.content.ContentResolver;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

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
//        String fileContents = "Nội dung trong file thuộc thư mục của ứng dụng";
//        try (FileOutputStream fos = openFileOutput("data.txt", MODE_PRIVATE)){
//            fos.write(fileContents.getBytes());
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//        try(FileInputStream fis = openFileInput("data.txt")){
//            InputStreamReader isr = new InputStreamReader(fis);
//            BufferedReader br = new BufferedReader(isr);
//            StringBuilder sb = new StringBuilder();
//            String line;
//            while ((line = br.readLine()) != null){
//                sb.append(line).append("\n");
//            }
//            String readFileContents = sb.toString();
//            Toast .makeText(this, readFileContents, Toast.LENGTH_LONG).show();
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
       // // ĐỌC ẢNH TỪ THƯ VIỆN ẢNH
//        if (checkAndRequestPermission()) {
//            readImages();
//        }
//        SharedPreferences preferences = getPreferences( MODE_PRIVATE);
//        //Ghi dữ liệu
//        SharedPreferences.Editor editor = preferences.edit();
//        editor.putString("username", "Khương");
//        editor.putInt("age", 20);
//        editor.apply();
//        //Đọc dữ liệu
//        String username = preferences.getString("username", "defaultName");
//        int age = preferences.getInt("age", 0);
//        Toast.makeText(this, "username: " + username + ", age: " + age, Toast.LENGTH_LONG).show();
        AppDatabase db = AppDatabase.getInstance(this);

// Ghi dữ liệu
        db.personDao().insert(new Person("John", 30));
        db.personDao().insert(new Person("Alice", 25));

// Đọc dữ liệu
        List<Person> personList = db.personDao().getAll();
        for (Person p : personList) {
            Log.d("Person", "ID: " + p.id + ", Name: " + p.name + ", Age: " + p.age);
        }
    }
    private static final int REQUEST_CODE_READ_MEDIA_IMAGES = 101;
    private boolean checkAndRequestPermission() {
        if (checkSelfPermission(READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{READ_MEDIA_IMAGES}, REQUEST_CODE_READ_MEDIA_IMAGES);
            return false;
        } else {
            return true;
        }
    }
    private void readImages() {
        List<String> images = new ArrayList<>();
        Uri uri = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL);
        ContentResolver contentResolver = getContentResolver();
        Cursor cursor = contentResolver.query(uri, null, null, null, null);
        if (cursor != null) {
            try {
                while (cursor.moveToNext()) {
                    String imagePath = cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA));
                    images.add(imagePath);
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                cursor.close();
            }
        }
        Toast.makeText(this, "images: " + images.size(), Toast.LENGTH_LONG).show();
    }
}