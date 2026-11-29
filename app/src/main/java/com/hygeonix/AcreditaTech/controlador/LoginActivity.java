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
import com.hygeonix.AcreditaTech.util.AuthServicio;
import com.hygeonix.AcreditaTech.util.PerfilServicio;
import com.hygeonix.AcreditaTech.util.Reglas;
import com.hygeonix.AcreditaTech.util.Resultado;
import com.hygeonix.AcreditaTech.util.Pantalla;
import com.hygeonix.AcreditaTech.util.SessionManager;
import com.hygeonix.AcreditaTech.validacion.ValidacionEnVivo;
import com.hygeonix.AcreditaTech.validacion.Validador;

import java.util.Locale;

public class LoginActivity extends AppCompatActivity {

    public static final String EXTRA_CORREO = "correo";

    private EditText etEmail;
    private EditText etPassword;
    private SessionManager sesion;
    private ValidacionEnVivo validaCorreo;
    private ValidacionEnVivo validaContrasena;

    // Al abrir la pantalla de inicio de sesión, conecta los campos de correo y contraseña con sus revisiones
    // en vivo y le dice al botón que inicie sesión. Si viene de registrarse, escribe su correo y pasa a la
    // contraseña. El texto de abajo lleva a la pantalla de registro.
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

    // Revisa que el correo y la contraseña estén bien escritos; si alguno no, pone el cursor ahí. Luego
    // intenta iniciar sesión. Si falla, muestra el error. Si es administrador, no lo deja entrar porque la
    // app es solo para trabajadores. Si todo está bien, guarda la sesión, su nombre y su oficio, y abre el
    // menú.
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

    // Busca el perfil del usuario y guarda su nombre y su oficio para mostrarlos en las demás pantallas.
    private void guardarNombreYOficio() {
        Resultado<PerfilResponse> perfil = PerfilServicio.verPerfil(sesion.getToken());
        if (perfil.esExito() && perfil.datos != null && perfil.datos.getPerfil() != null) {
            sesion.guardarNombre(perfil.datos.getPerfil().getNombre());
            sesion.guardarOficio(perfil.datos.getPerfil().getNombreOficio());
        }
    }
}
