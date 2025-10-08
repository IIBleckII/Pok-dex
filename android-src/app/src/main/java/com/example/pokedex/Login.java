package com.example.pokedex;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Login extends AppCompatActivity {
    UserDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        dbHelper = new UserDatabaseHelper(this);

        EditText edtNome=findViewById(R.id.edtLoginNome);
        EditText edtSenha=findViewById(R.id.edtLoginSenha);
        Button btnLogin=findViewById(R.id.btnLogin);
        TextView tvwCadastro=findViewById(R.id.tvw_cadastrar);

        btnLogin.setOnClickListener(new View.OnClickListener() {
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
                    if(dbHelper.isPasswordUserCorrect(strNome,strSenha)){
                        Intent intent=new Intent(Login.this, MainActivity.class);
                        intent.putExtra("nome",strNome);
                        startActivity(intent);
                    }else{
                        edtNome.requestFocus();
                        edtNome.setError("Nome ou senha incorretos");
                    }
                }
            }
        });
        tvwCadastro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent=new Intent(Login.this, Register.class);
                startActivity(intent);
            }
        });
    }
}