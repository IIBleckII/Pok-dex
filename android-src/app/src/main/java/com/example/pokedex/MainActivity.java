package com.example.pokedex;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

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

        httpRequest(1);

    }
    public void httpRequest(int intId){
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    URL url = new URL("https://pokeapi.co/api/v2/pokemon/" + intId);
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                    connection.setRequestMethod("GET");

                    int statusCode = connection.getResponseCode();
                    System.out.println("Código de Status: " + statusCode);

                    if(statusCode == HttpURLConnection.HTTP_OK){
                        BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                        String strLine;
                        StringBuilder response = new StringBuilder();
                        while ((strLine = reader.readLine()) != null){
                            response.append(strLine);
                        }
                        reader.close();
                        System.out.println("Corpo da resposta: " + response.toString());
                    }
                    else {
                        System.out.println("Falha na requisição. Código de erro: " + statusCode);
                    }

                    connection.disconnect();

                }catch (Exception e){
                    System.out.println(e);
                }
            }
        }).start();
    }

}