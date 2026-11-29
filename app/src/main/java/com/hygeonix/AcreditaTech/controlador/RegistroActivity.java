package com.hygeonix.AcreditaTech.controlador;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.modelo.Catalogo;
import com.hygeonix.AcreditaTech.modelo.RegistroRequest;
import com.hygeonix.AcreditaTech.servicio.AuthServicio;
import com.hygeonix.AcreditaTech.servicio.Resultado;
import com.hygeonix.AcreditaTech.util.Pantalla;
import com.hygeonix.AcreditaTech.validacion.ValidacionEnVivo;
import com.hygeonix.AcreditaTech.validacion.Validador;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Registro de un trabajador nuevo con los mismos campos que la web. Los datos se
 * revisan en pantalla y AuthServicio los guarda en SQLite con UsuarioDao.
 * Al terminar regresa al inicio de sesión con el correo ya escrito.
 */
public class RegistroActivity extends AppCompatActivity {

    private EditText etNombre;
    private EditText etTelefono;
    private EditText etCorreo;
    private EditText etCurp;
    private EditText etContrasena;
    private Spinner spAlcaldia;
    private Spinner spOficio;
    private CheckBox cbTerminos;

    private ValidacionEnVivo validaNombre;
    private ValidacionEnVivo validaTelefono;
    private ValidacionEnVivo validaCorreo;
    private ValidacionEnVivo validaCurp;
    private ValidacionEnVivo validaContrasena;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        etNombre = findViewById(R.id.etRegNombre);
        etTelefono = findViewById(R.id.etRegTelefono);
        etCorreo = findViewById(R.id.etRegCorreo);
        etCurp = findViewById(R.id.etRegCurp);
        etContrasena = findViewById(R.id.etRegContrasena);
        spAlcaldia = findViewById(R.id.spRegAlcaldia);
        spOficio = findViewById(R.id.spRegOficio);
        cbTerminos = findViewById(R.id.cbRegTerminos);
        Button btnRegistrar = findViewById(R.id.btnRegistrar);
        TextView tvIrLogin = findViewById(R.id.tvIrLogin);

        validaNombre = new ValidacionEnVivo(etNombre, findViewById(R.id.tvRegNombreError), Validador::nombre);
        validaTelefono = new ValidacionEnVivo(etTelefono, findViewById(R.id.tvRegTelefonoError), Validador::telefono);
        validaCorreo = new ValidacionEnVivo(etCorreo, findViewById(R.id.tvRegCorreoError), Validador::correo);
        validaCurp = new ValidacionEnVivo(etCurp, findViewById(R.id.tvRegCurpError), Validador::curp);
        validaContrasena = new ValidacionEnVivo(etContrasena, findViewById(R.id.tvRegContrasenaError),
                Validador::contrasenaNueva);

        cargarCatalogos();

        btnRegistrar.setOnClickListener(v -> registrar());
        tvIrLogin.setOnClickListener(v -> irAlLogin(null));
    }

    /** Llena las listas de alcaldías y oficios desde SQLite. */
    private void cargarCatalogos() {
        Resultado<AuthServicio.Catalogos> resultado = AuthServicio.obtenerCatalogos();
        List<Catalogo> alcaldias = new ArrayList<>();
        List<Catalogo> oficios = new ArrayList<>();
        if (resultado.esExito() && resultado.datos != null) {
            alcaldias.addAll(resultado.datos.alcaldias);
            oficios.addAll(resultado.datos.oficios);
        }
        llenarLista(spAlcaldia, alcaldias, R.string.registro_elige_alcaldia);
        llenarLista(spOficio, oficios, R.string.registro_elige_oficio);
    }

    /** Pone las opciones en el Spinner, con un primer renglón de "Selecciona...". */
    private void llenarLista(Spinner lista, List<Catalogo> opciones, @StringRes int textoInicial) {
        List<Catalogo> conInicio = new ArrayList<>();
        conInicio.add(new Catalogo(0, getString(textoInicial)));
        conInicio.addAll(opciones);
        ArrayAdapter<Catalogo> adaptador = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, conInicio);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        lista.setAdapter(adaptador);
    }

    /** Id de la opción elegida, o 0 si sigue en "Selecciona...". */
    private int idElegido(Spinner lista) {
        Object elegido = lista.getSelectedItem();
        return elegido instanceof Catalogo ? ((Catalogo) elegido).getId() : 0;
    }

    /** Revisa todo, registra en SQLite y regresa al inicio de sesión. */
    private void registrar() {
        boolean nombreOk = validaNombre.validar();
        boolean telefonoOk = validaTelefono.validar();
        boolean correoOk = validaCorreo.validar();
        boolean curpOk = validaCurp.validar();
        boolean contrasenaOk = validaContrasena.validar();
        if (!nombreOk) { etNombre.requestFocus(); return; }
        if (!telefonoOk) { etTelefono.requestFocus(); return; }
        if (!correoOk) { etCorreo.requestFocus(); return; }
        if (!curpOk) { etCurp.requestFocus(); return; }
        if (!contrasenaOk) { etContrasena.requestFocus(); return; }

        int idAlcaldia = idElegido(spAlcaldia);
        int idOficio = idElegido(spOficio);
        if (idAlcaldia == 0) { avisar(R.string.registro_falta_alcaldia); return; }
        if (idOficio == 0) { avisar(R.string.registro_falta_oficio); return; }
        if (!cbTerminos.isChecked()) { avisar(R.string.registro_falta_terminos); return; }

        String correo = etCorreo.getText().toString().trim().toLowerCase(Locale.ROOT);
        RegistroRequest datos = new RegistroRequest();
        datos.setNombre(etNombre.getText().toString().trim());
        datos.setTelefono(etTelefono.getText().toString().trim());
        datos.setCorreo(correo);
        datos.setCurp(etCurp.getText().toString().trim().toUpperCase(Locale.ROOT));
        datos.setContrasena(etContrasena.getText().toString());
        datos.setIdAlcaldia(idAlcaldia);
        datos.setIdOficio(idOficio);
        datos.setAceptaTerminos(true);

        Resultado<Integer> resultado = AuthServicio.registrar(datos);
        if (!resultado.esExito()) {
            Toast.makeText(this, Pantalla.mensaje(this, resultado, R.string.error_interno),
                    Toast.LENGTH_LONG).show();
            return;
        }
        avisar(R.string.srv_registro_exitoso);
        irAlLogin(correo);
    }

    /** Muestra un mensaje corto. */
    private void avisar(@StringRes int mensaje) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
    }

    /** Abre el inicio de sesión; si hay correo, lo deja escrito. */
    private void irAlLogin(String correo) {
        Intent intent = new Intent(this, LoginActivity.class);
        if (correo != null) intent.putExtra(LoginActivity.EXTRA_CORREO, correo);
        startActivity(intent);
        finish();
    }
}
