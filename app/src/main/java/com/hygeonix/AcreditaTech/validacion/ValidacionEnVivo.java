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

    // Conecta un campo de texto con su mensaje de error y con la regla que lo revisa. Cada vez que el usuario
    // escribe, o cuando sale del campo, revisa lo escrito y muestra u oculta el error.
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

    // Revisa el campo aunque el usuario no lo haya tocado y dice si está bien. Se usa al presionar el botón
    // de guardar o enviar.
    public boolean validar() {
        tocado = true;
        return revisar();
    }

    // Escribe un texto en el campo sin que se revise ni salga el error, por ejemplo al cargar los datos
    // guardados.
    public void ponerTexto(String texto) {
        activo = false;
        campo.setText(texto);
        activo = true;
        tocado = false;
        ocultar();
    }

    // Borra y esconde el mensaje de error.
    public void ocultar() {
        error.setText("");
        error.setVisibility(View.GONE);
    }

    // Revisa lo que tiene escrito el campo con su regla. Si está bien, o el usuario todavía no lo toca,
    // esconde el error. Si está mal, muestra el mensaje que corresponde.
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
