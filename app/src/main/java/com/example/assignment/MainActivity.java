package com.example.assignment;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Scanner;

public class MainActivity extends AppCompatActivity {

    SharedPreferences prefs;
    TextView txtData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        txtData = findViewById(R.id.txtData);

        prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        int theme = prefs.getInt("theme", 0);

        if (theme == 1)
            setTheme(R.style.Theme_MyApp_Dark);
        else if (theme == 2)
            setTheme(R.style.Theme_MyApp_Custom);
        else
            setTheme(R.style.Theme_MyApp_Light);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        fetchUsers();
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        SharedPreferences.Editor editor = prefs.edit();

        if (item.getItemId() == R.id.lightTheme) {
            editor.putInt("theme", 0);
        } else if (item.getItemId() == R.id.darkTheme) {
            editor.putInt("theme", 1);
        } else if (item.getItemId() == R.id.customTheme) {
            editor.putInt("theme", 2);
        }
        editor.apply();
        recreate();   // apply theme
        return true;
    }
    private void fetchUsers() {

        new Thread(() -> {
            try {
                URL url = new URL("https://jsonplaceholder.typicode.com/users");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                InputStream in = conn.getInputStream();
                Scanner sc = new Scanner(in);
                String json = sc.useDelimiter("\\A").next();
                sc.close();

                JSONArray arr = new JSONArray(json);
                ArrayList<User> users = new ArrayList<>();

                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    users.add(new User(
                            obj.getString("name"),
                            obj.getString("email")
                    ));
                }

                runOnUiThread(() ->
                        Toast.makeText(this, "Users Loaded: " + users.size(), Toast.LENGTH_SHORT).show()
                );

            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Network Error!", Toast.LENGTH_SHORT).show()
                );
            }
        }).start();
    }

}
