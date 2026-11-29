package com.hygeonix.AcreditaTech.controlador;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.modelo.EditarPerfilRequest;
import com.hygeonix.AcreditaTech.modelo.PerfilResponse;
import com.hygeonix.AcreditaTech.modelo.Usuario;
import com.hygeonix.AcreditaTech.util.PerfilServicio;
import com.hygeonix.AcreditaTech.util.Resultado;
import com.hygeonix.AcreditaTech.util.FotoPerfil;
import com.hygeonix.AcreditaTech.util.Pantalla;
import com.hygeonix.AcreditaTech.util.SessionManager;
import com.hygeonix.AcreditaTech.validacion.ValidacionEnVivo;
import com.hygeonix.AcreditaTech.validacion.Validador;

import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PerfilActivity extends AppCompatActivity {

    private static final int FONDO_EDITABLE = Color.WHITE;
    private static final String TIPO_JPG = "image/jpeg";

    private static final String ESTADO_EDITANDO = "editando";
    private static final String ESTADO_HAY_FOTO_PENDIENTE = "hayFotoPendiente";

    private ImageView imgAvatar;
    private ImageView imgCambiarFoto;
    private TextView tvOficio;
    private EditText etNombre;
    private EditText etCorreo;
    private EditText etTelefono;
    private EditText etAlcaldia;
    private TextView tvError;
    private Button btnEditar;
    private Button btnCancelar;

    private ValidacionEnVivo validaNombre;
    private ValidacionEnVivo validaTelefono;

    private SessionManager sesion;
    private Usuario usuario;
    private boolean editando = false;
    private int rellenoAvatar;
    private byte[] fotoPendiente;

    private final ExecutorService hilo = Executors.newSingleThreadExecutor();
    private final Handler principal = new Handler(Looper.getMainLooper());

    // Pide permiso para usar la cámara. Si el usuario lo da, abre la cámara; si no, le avisa que sin permiso
    // no se puede.
    private final ActivityResultLauncher<String> pedirPermisoCamara =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
                if (concedido) abrirCamara();
                else Toast.makeText(this, R.string.foto_permiso_negado, Toast.LENGTH_LONG).show();
            });

    // Abre la cámara para tomar la foto. Si se tomó, la prepara; si el usuario se arrepintió, borra el
    // archivo vacío.
    private final ActivityResultLauncher<Uri> lanzadorCamara =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), seTomo -> {
                if (Boolean.TRUE.equals(seTomo)) procesarFoto(uriCaptura(), true);
                else archivoCaptura().delete();
            });

    // Abre la galería para elegir una foto. Si eligió una, la prepara.
    private final ActivityResultLauncher<PickVisualMediaRequest> lanzadorGaleria =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) procesarFoto(uri, false);
            });

    // Al abrir el perfil, busca todas las partes de la pantalla y conecta el nombre y el teléfono con sus
    // revisiones en vivo. El botón de abajo sirve para editar y luego para guardar, y el de cancelar deshace
    // los cambios. Después carga el perfil. Si la pantalla se volvió a crear, por ejemplo al girar el
    // teléfono, regresa a como estaba, incluso con la foto que no se había guardado.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        NavActivity.setupNav(this);

        sesion = new SessionManager(this);
        imgAvatar = findViewById(R.id.imgAvatar);
        imgCambiarFoto = findViewById(R.id.imgCambiarFoto);
        tvOficio = findViewById(R.id.tvOficioTitle);
        etNombre = findViewById(R.id.etNameProfile);
        etCorreo = findViewById(R.id.etEmailProfile);
        etTelefono = findViewById(R.id.etPhoneProfile);
        etAlcaldia = findViewById(R.id.etAlcaldiaProfile);
        tvError = findViewById(R.id.tvProfileErrorBanner);
        btnEditar = findViewById(R.id.btnEditSaveProfile);
        btnCancelar = findViewById(R.id.btnCancelProfile);
        rellenoAvatar = imgAvatar.getPaddingLeft();

        validaNombre = new ValidacionEnVivo(etNombre, findViewById(R.id.tvNameError), Validador::nombre);
        validaTelefono = new ValidacionEnVivo(etTelefono, findViewById(R.id.tvPhoneError), Validador::telefono);

        imgAvatar.setOnClickListener(v -> elegirFoto());

        btnEditar.setEnabled(false);
        btnEditar.setOnClickListener(v -> {
            if (editando) guardar();
            else modoEdicion(true);
        });
        btnCancelar.setOnClickListener(v -> {
            descartarFotoPendiente();
            mostrarPerfil();
            modoEdicion(false);
        });

        cargarPerfil();

        boolean estabaEditando = savedInstanceState != null
                && savedInstanceState.getBoolean(ESTADO_EDITANDO, false);
        modoEdicion(estabaEditando && usuario != null);
        if (estabaEditando && savedInstanceState.getBoolean(ESTADO_HAY_FOTO_PENDIENTE, false)) {
            recuperarFotoPendiente();
        }
    }

    // Antes de que la pantalla se vuelva a crear, guarda si estaba editando y si había una foto sin guardar.
    @Override
    protected void onSaveInstanceState(@NonNull Bundle estado) {
        super.onSaveInstanceState(estado);
        estado.putBoolean(ESTADO_EDITANDO, editando);
        estado.putBoolean(ESTADO_HAY_FOTO_PENDIENTE, fotoPendiente != null);
    }

    // Al cerrar la pantalla, detiene el trabajo en segundo plano.
    @Override
    protected void onDestroy() {
        super.onDestroy();
        hilo.shutdown();
    }

    // Pide los datos del usuario. Si la sesión venció, lo manda a iniciar sesión; si hubo un error, lo
    // muestra. Si salió bien, guarda su nombre y oficio y los muestra.
    private void cargarPerfil() {
        Resultado<PerfilResponse> resultado = PerfilServicio.verPerfil(sesion.getToken());
        if (Pantalla.sesionExpirada(this, resultado)) return;
        if (!resultado.esExito() || resultado.datos == null || resultado.datos.getPerfil() == null) {
            mostrarError(Pantalla.mensaje(this, resultado, R.string.error_interno));
            return;
        }
        usuario = resultado.datos.getPerfil();
        sesion.guardarNombre(usuario.getNombre());
        sesion.guardarOficio(usuario.getNombreOficio());
        mostrarPerfil();
    }

    // Llena la pantalla con los datos del usuario: su oficio y estatus arriba, su nombre, teléfono, correo,
    // alcaldía y su foto. Al final prende el botón de editar.
    private void mostrarPerfil() {
        if (usuario == null) return;
        tvError.setVisibility(View.GONE);
        String oficio = usuario.getNombreOficio() != null && !usuario.getNombreOficio().trim().isEmpty()
                ? usuario.getNombreOficio() : getString(R.string.perfil_oficio_default);
        String estatus = usuario.getEstatus() != null ? " · " + usuario.getEstatus() : "";
        tvOficio.setText(oficio.toUpperCase() + estatus);
        validaNombre.ponerTexto(usuario.getNombre());
        validaTelefono.ponerTexto(usuario.getTelefono());
        etCorreo.setText(usuario.getCorreo());
        etAlcaldia.setText(usuario.getNombreAlcaldia());
        mostrarFoto(FotoPerfil.leerArchivo(usuario.getRutaFoto()));
        btnEditar.setEnabled(true);
    }

    // Pone la foto del usuario en el círculo. Si no tiene foto, pone el dibujo de perfil que viene por
    // defecto.
    private void mostrarFoto(byte[] foto) {
        if (FotoPerfil.mostrar(imgAvatar, foto)) {
            imgAvatar.setPadding(0, 0, 0, 0);
        } else {
            imgAvatar.setImageResource(R.drawable.perfil);
            imgAvatar.setPadding(rellenoAvatar, rellenoAvatar, rellenoAvatar, rellenoAvatar);
        }
    }

    // Prende o apaga el modo de editar. Cuando se prende, deja escribir en el nombre y el teléfono, deja
    // cambiar la foto y muestra el botón de cancelar. Cuando se apaga, bloquea todo y esconde los errores.
    private void modoEdicion(boolean activo) {
        editando = activo;
        editable(etNombre, activo);
        editable(etTelefono, activo);
        imgAvatar.setEnabled(activo);
        imgAvatar.setClickable(activo);
        imgCambiarFoto.setVisibility(activo ? View.VISIBLE : View.GONE);
        if (activo) {
            etNombre.requestFocus();
            etNombre.setSelection(etNombre.getText().length());
        } else {
            validaNombre.ocultar();
            validaTelefono.ocultar();
        }
        btnCancelar.setVisibility(activo ? View.VISIBLE : View.GONE);
        btnEditar.setText(activo ? R.string.perfil_guardar : R.string.perfil_hacer_cambios);
    }

    // Deja escribir o bloquea un campo de texto, y le pone fondo blanco o gris según el caso.
    private static void editable(EditText campo, boolean activo) {
        campo.setEnabled(activo);
        campo.setFocusable(activo);
        campo.setFocusableInTouchMode(activo);
        campo.setBackgroundColor(activo ? FONDO_EDITABLE : ContextCompat.getColor(campo.getContext(), R.color.gris_bloqueado));
    }

    // Si está editando, pregunta si quiere tomar una foto con la cámara o elegir una de la galería.
    private void elegirFoto() {
        if (!editando) return;
        CharSequence[] opciones = {getString(R.string.foto_tomar), getString(R.string.foto_galeria)};
        new AlertDialog.Builder(this)
                .setTitle(R.string.perfil_foto_desc)
                .setItems(opciones, (dialogo, cual) -> {
                    if (cual == 0) tomarFoto();
                    else abrirGaleria();
                })
                .setNegativeButton(R.string.perfil_cancelar, null)
                .show();
    }

    // Si ya tiene permiso de la cámara, la abre; si no, primero pide el permiso.
    private void tomarFoto() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            abrirCamara();
        } else {
            pedirPermisoCamara.launch(Manifest.permission.CAMERA);
        }
    }

    // Abre la cámara para guardar la foto en un archivo temporal. Si el teléfono no tiene cámara, lo avisa.
    private void abrirCamara() {
        try {
            lanzadorCamara.launch(uriCaptura());
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.foto_sin_camara, Toast.LENGTH_LONG).show();
        }
    }

    // Abre la galería mostrando solo fotos. Si no hay galería, lo avisa.
    private void abrirGaleria() {
        try {
            lanzadorGaleria.launch(new PickVisualMediaRequest.Builder()
                    .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                    .build());
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.foto_sin_galeria, Toast.LENGTH_LONG).show();
        }
    }

    // Regresa el archivo temporal donde la cámara guarda la foto, y crea su carpeta si no existe.
    private File archivoCaptura() {
        File carpeta = new File(getCacheDir(), "fotos");
        if (!carpeta.exists()) carpeta.mkdirs();
        return new File(carpeta, "captura.jpg");
    }

    // Regresa una dirección segura del archivo temporal para que la cámara pueda escribir en él.
    private Uri uriCaptura() {
        return FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", archivoCaptura());
    }

    // Regresa el archivo temporal donde se guarda la foto elegida que aún no se ha guardado en el perfil.
    private File archivoPendiente() {
        File carpeta = new File(getCacheDir(), "fotos");
        if (!carpeta.exists()) carpeta.mkdirs();
        return new File(carpeta, "pendiente.jpg");
    }

    // En segundo plano prepara la foto, borra el archivo de la cámara y guarda una copia temporal por si se
    // gira la pantalla. Al terminar, si salió bien, la muestra como foto pendiente; si no, avisa que no se
    // pudo leer.
    private void procesarFoto(Uri uri, boolean deCamara) {
        hilo.execute(() -> {
            byte[] bytes = FotoPerfil.preparar(getContentResolver(), uri);
            if (deCamara) archivoCaptura().delete();
            if (bytes != null) {
                try {
                    FotoPerfil.escribir(archivoPendiente(), bytes);
                } catch (java.io.IOException e) {
                }
            }
            principal.post(() -> {
                if (isFinishing() || isDestroyed()) return;
                if (bytes == null) {
                    Toast.makeText(this, R.string.foto_error_leer, Toast.LENGTH_LONG).show();
                    return;
                }
                fotoPendiente = bytes;
                mostrarFoto(bytes);
            });
        });
    }

    // Lee la foto temporal que no se había guardado y la vuelve a mostrar.
    private void recuperarFotoPendiente() {
        hilo.execute(() -> {
            byte[] bytes = FotoPerfil.leerArchivo(archivoPendiente().getAbsolutePath());
            principal.post(() -> {
                if (isFinishing() || isDestroyed() || bytes == null) return;
                fotoPendiente = bytes;
                mostrarFoto(bytes);
            });
        });
    }

    // Olvida la foto que no se guardó y borra su archivo temporal.
    private void descartarFotoPendiente() {
        fotoPendiente = null;
        archivoPendiente().delete();
    }

    // Revisa el nombre y el teléfono y pone el cursor en el que esté mal. Si no cambió nada, solo sale del
    // modo editar. Si cambiaron los datos, los guarda y actualiza el nombre en pantalla. Si hay una foto
    // nueva, la sube. Si algo falla, muestra el error; si todo sale bien, sale del modo editar y lo avisa.
    private void guardar() {
        if (usuario == null) return;

        boolean nombreOk = validaNombre.validar();
        boolean telefonoOk = validaTelefono.validar();
        if (!nombreOk) {
            etNombre.requestFocus();
            return;
        }
        if (!telefonoOk) {
            etTelefono.requestFocus();
            return;
        }

        String nombre = etNombre.getText().toString().trim();
        String telefono = etTelefono.getText().toString().trim();
        boolean cambiaronDatos = !nombre.equals(usuario.getNombre()) || !telefono.equals(usuario.getTelefono());
        if (!cambiaronDatos && fotoPendiente == null) {
            modoEdicion(false);
            return;
        }

        if (cambiaronDatos) {
            Resultado<Void> resultado = PerfilServicio.editarPerfil(sesion.getToken(),
                    new EditarPerfilRequest(nombre, telefono));
            if (Pantalla.sesionExpirada(this, resultado)) return;
            if (!resultado.esExito()) {
                mostrarError(Pantalla.mensaje(this, resultado, R.string.error_interno));
                return;
            }
            usuario.setNombre(nombre);
            usuario.setTelefono(telefono);
            sesion.guardarNombre(nombre);
            Pantalla.mostrarNombre(this);
        }

        if (fotoPendiente != null) {
            Resultado<String> resultado = PerfilServicio.subirFoto(this, sesion.getToken(), fotoPendiente, TIPO_JPG);
            if (Pantalla.sesionExpirada(this, resultado)) return;
            if (!resultado.esExito()) {
                mostrarError(Pantalla.mensaje(this, resultado, R.string.error_interno));
                return;
            }
            usuario.setRutaFoto(resultado.datos);
            descartarFotoPendiente();
        }

        tvError.setVisibility(View.GONE);
        modoEdicion(false);
        Toast.makeText(this, R.string.perfil_actualizado, Toast.LENGTH_SHORT).show();
    }

    // Muestra un mensaje de error en la franja de arriba del perfil.
    private void mostrarError(String mensaje) {
        tvError.setText(mensaje);
        tvError.setVisibility(View.VISIBLE);
    }
}
