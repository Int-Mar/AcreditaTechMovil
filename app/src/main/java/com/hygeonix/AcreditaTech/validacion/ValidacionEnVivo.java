package com.hygeonix.AcreditaTech.validacion;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import java.util.function.Function;

public final class ValidacionEnVivo {

    private final EditText campo;
    private final TextView error;
    private final Function<String, Integer> regla;
    private boolean tocado = false;
    private boolean activo = true;

    public ValidacionEnVivo(EditText campo, TextView error, Function<String, Integer> regla) {
        this.campo = campo;
        this.error = error;
        this.regla = regla;

        campo.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }

            @Override
            public void afterTextChanged(Editable s) {
                if (!activo) return;
                tocado = true;
                revisar();
            }
        });
        campo.setOnFocusChangeListener((v, tieneFoco) -> {
            if (!tieneFoco && activo && campo.isEnabled()) {
                tocado = true;
                revisar();
            }
        });
    }

    public boolean validar() {
        tocado = true;
        return revisar();
    }

    public void ponerTexto(String texto) {
        activo = false;
        campo.setText(texto);
        activo = true;
        tocado = false;
        ocultar();
    }

    public void ocultar() {
        error.setText("");
        error.setVisibility(View.GONE);
    }

    private boolean revisar() {
        Integer mensaje = regla.apply(campo.getText().toString());
        if (mensaje == null || !tocado) {
            ocultar();
            return mensaje == null;
        }
        error.setText(mensaje.intValue());
        error.setVisibility(View.VISIBLE);
        return false;
    }
}
