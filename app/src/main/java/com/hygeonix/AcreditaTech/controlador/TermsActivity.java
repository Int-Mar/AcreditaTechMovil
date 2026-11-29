package com.hygeonix.AcreditaTech.controlador;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

import com.hygeonix.AcreditaTech.R;

public class TermsActivity extends AppCompatActivity {

    // Muestra los términos y condiciones. Al presionar aceptar, abre la pantalla de inicio de sesión y cierra
    // esta.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_terms);

        Button btnAcceptTerms = findViewById(R.id.btnAcceptTerms);
        btnAcceptTerms.setOnClickListener(v -> {
            Intent intent = new Intent(TermsActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }
}