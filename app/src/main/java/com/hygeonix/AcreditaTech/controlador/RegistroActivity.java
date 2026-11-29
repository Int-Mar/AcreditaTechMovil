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
import com.hygeonix.AcreditaTech.util.AuthServicio;
import com.hygeonix.AcreditaTech.util.Resultado;
import com.hygeonix.AcreditaTech.util.Pantalla;
import com.hygeonix.AcreditaTech.validacion.ValidacionEnVivo;
import com.hygeonix.AcreditaTech.validacion.Validador;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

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

    // Al abrir la pantalla de registro, busca todos los campos, conecta cada uno con su revisión en vivo y
    // llena las listas de alcaldías y oficios. El botón registra al usuario y el texto de abajo regresa al
    // inicio de sesión.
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

    // Trae las alcaldías y los oficios de la base de datos y llena con ellos las dos listas para elegir.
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

    // Llena una lista para elegir, poniendo primero un texto que pide escoger una opción y después las
    // opciones.
    private void llenarLista(Spinner lista, List<Catalogo> opciones, @StringRes int textoInicial) {
        List<Catalogo> conInicio = new ArrayList<>();
        conInicio.add(new Catalogo(0, getString(textoInicial)));
        conInicio.addAll(opciones);
        ArrayAdapter<Catalogo> adaptador = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, conInicio);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        lista.setAdapter(adaptador);
    }

    // Regresa el número de la opción que eligió el usuario en la lista; si no ha elegido nada, regresa cero.
    private int idElegido(Spinner lista) {
        Object elegido = lista.getSelectedItem();
        return elegido instanceof Catalogo ? ((Catalogo) elegido).getId() : 0;
    }

    // Revisa todos los campos y pone el cursor en el primero que esté mal. Luego revisa que haya elegido
    // alcaldía y oficio y que haya aceptado los términos. Si todo está bien, junta los datos y registra al
    // usuario. Si sale bien, lo avisa y lo manda al inicio de sesión con su correo ya escrito; si no, muestra
    // el error.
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

    // Muestra un aviso corto en la parte de abajo de la pantalla.
    private void avisar(@StringRes int mensaje) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
    }

    // Abre la pantalla de inicio de sesión y cierra la de registro. Si se le da un correo, lo manda para que
    // ya aparezca escrito.
    private void irAlLogin(String correo) {
        Intent intent = new Intent(this, LoginActivity.class);
        if (correo != null) intent.putExtra(LoginActivity.EXTRA_CORREO, correo);
        startActivity(intent);
        finish();
    }
}
