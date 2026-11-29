package com.hygeonix.AcreditaTech.controlador;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.modelo.LoginRequest;
import com.hygeonix.AcreditaTech.modelo.LoginResponse;
import com.hygeonix.AcreditaTech.modelo.PerfilResponse;
import com.hygeonix.AcreditaTech.servicio.AuthServicio;
import com.hygeonix.AcreditaTech.servicio.PerfilServicio;
import com.hygeonix.AcreditaTech.servicio.Reglas;
import com.hygeonix.AcreditaTech.servicio.Resultado;
import com.hygeonix.AcreditaTech.util.Pantalla;
import com.hygeonix.AcreditaTech.util.SessionManager;
import com.hygeonix.AcreditaTech.validacion.ValidacionEnVivo;
import com.hygeonix.AcreditaTech.validacion.Validador;

import java.util.Locale;

public class LoginActivity extends AppCompatActivity {

    /** Extra con el correo recién registrado, para dejarlo escrito. */
    public static final String EXTRA_CORREO = "correo";

    private EditText etEmail;
    private EditText etPassword;
    private SessionManager sesion;
    private ValidacionEnVivo validaCorreo;
    private ValidacionEnVivo validaContrasena;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        sesion = new SessionManager(this);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvErrorCorreo = findViewById(R.id.tvEmailError);
        TextView tvErrorContrasena = findViewById(R.id.tvPasswordError);

        validaCorreo = new ValidacionEnVivo(etEmail, tvErrorCorreo, Validador::correo);
        validaContrasena = new ValidacionEnVivo(etPassword, tvErrorContrasena, Validador::contrasena);

        btnLogin.setOnClickListener(v -> iniciarSesion());

        String correoRegistrado = getIntent().getStringExtra(EXTRA_CORREO);
        if (correoRegistrado != null) {
            validaCorreo.ponerTexto(correoRegistrado);
            etPassword.requestFocus();
        }

        TextView tvIrRegistro = findViewById(R.id.tvIrRegistro);
        tvIrRegistro.setOnClickListener(v -> {
            startActivity(new Intent(this, RegistroActivity.class));
            finish();
        });
    }

    private void iniciarSesion() {
        String correo = etEmail.getText().toString().trim();
        String contrasena = etPassword.getText().toString();

        boolean correoOk = validaCorreo.validar();
        boolean contrasenaOk = validaContrasena.validar();
        if (!correoOk) {
            etEmail.requestFocus();
            return;
        }
        if (!contrasenaOk) {
            etPassword.requestFocus();
            return;
        }

        Resultado<LoginResponse> resultado = AuthServicio.iniciarSesion(
                new LoginRequest(correo.toLowerCase(Locale.ROOT), contrasena));

        if (!resultado.esExito() || resultado.datos == null) {
            Toast.makeText(this, Pantalla.mensaje(this, resultado, R.string.error_login),
                    Toast.LENGTH_LONG).show();
            return;
        }

        LoginResponse cuerpo = resultado.datos;
        if (cuerpo.getIdTipoUsuario() == Reglas.ROL_ADMINISTRADOR) {
            AuthServicio.cerrarSesion(cuerpo.getToken());
            Toast.makeText(this, R.string.error_solo_trabajador, Toast.LENGTH_LONG).show();
            return;
        }

        sesion.guardarToken(cuerpo.getToken());
        guardarNombreYOficio();
        startActivity(new Intent(this, MenuActivity.class));
        finish();
    }

    /** Guarda el nombre y el oficio del perfil para los encabezados. */
    private void guardarNombreYOficio() {
        Resultado<PerfilResponse> perfil = PerfilServicio.verPerfil(sesion.getToken());
        if (perfil.esExito() && perfil.datos != null && perfil.datos.getPerfil() != null) {
            sesion.guardarNombre(perfil.datos.getPerfil().getNombre());
            sesion.guardarOficio(perfil.datos.getPerfil().getNombreOficio());
        }
    }
}
