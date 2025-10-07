package com.example.pokedex;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Cadastrar extends AppCompatActivity {
    UserDatabaseHelper dbHelper;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_cadastrar);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        dbHelper=new UserDatabaseHelper(this);
        Button btnCadastrar=findViewById(R.id.btnCadastrar);
        EditText edtNome= findViewById(R.id.edtCadastroNome);
        EditText edtSenha= findViewById(R.id.edtCadastroSenha);

        btnCadastrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(edtNome.getText().toString().isEmpty()){
                    edtNome.requestFocus();
                    edtNome.setError("Preencha o campo");
                } else if (edtSenha.getText().toString().isEmpty()) {
                    edtSenha.requestFocus();
                    edtSenha.setError("Preencha o campo");
                }else{
                    String strNome=edtNome.getText().toString();
                    String strSenha=edtSenha.getText().toString();
                    if(dbHelper.isUserRegistered(strNome,strSenha)){
                        edtNome.requestFocus();
                        edtNome.setError("Esse nome já está em uso");
                    }else {
                        dbHelper.registerUser(strNome,strSenha);
                        Intent intent=new Intent(Cadastrar.this, MainActivity.class);
                        intent.putExtra("nome",strNome);
                        startActivity(intent);
                    }
                }
            }
        });
    }
}