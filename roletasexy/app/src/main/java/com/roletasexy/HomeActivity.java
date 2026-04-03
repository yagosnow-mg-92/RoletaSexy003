package com.roletasexy;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    private EditText etNomeHomem, etNomeMulher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        etNomeHomem = findViewById(R.id.etNomeHomem);
        etNomeMulher = findViewById(R.id.etNomeMulher);
        Button btnComecar = findViewById(R.id.btnComecar);

        btnComecar.setOnClickListener(v -> {
            String nomeHomem = etNomeHomem.getText().toString().trim();
            String nomeMulher = etNomeMulher.getText().toString().trim();

            if (TextUtils.isEmpty(nomeHomem)) {
                etNomeHomem.setError("Digite o nome dele!");
                etNomeHomem.requestFocus();
                return;
            }
            if (TextUtils.isEmpty(nomeMulher)) {
                etNomeMulher.setError("Digite o nome dela!");
                etNomeMulher.requestFocus();
                return;
            }

            Intent intent = new Intent(this, GameActivity.class);
            intent.putExtra("nomeHomem", nomeHomem);
            intent.putExtra("nomeMulher", nomeMulher);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_up, R.anim.fade_out);
        });
    }
}
