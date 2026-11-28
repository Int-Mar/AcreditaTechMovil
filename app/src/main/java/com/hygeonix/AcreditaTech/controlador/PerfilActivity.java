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
import com.hygeonix.AcreditaTech.servicio.PerfilServicio;
import com.hygeonix.AcreditaTech.servicio.Resultado;
import com.hygeonix.AcreditaTech.util.FotoPerfil;
import com.hygeonix.AcreditaTech.util.Pantalla;
import com.hygeonix.AcreditaTech.util.SessionManager;
import com.hygeonix.AcreditaTech.validacion.ValidacionEnVivo;
import com.hygeonix.AcreditaTech.validacion.Validador;

import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Perfil: muestra los datos de PerfilServicio.verPerfil y, con "Hacer cambios",
 * deja cambiar nombre, teléfono y foto. El correo y la alcaldía son solo lectura.
 *
 * Foto: el círculo es un botón que solo funciona en modo edición. Al tocarlo se
 * elige "Tomar foto" (intent implícito de cámara, contrato TakePicture) o
 * "Galería" (selector de fotos del sistema, contrato PickVisualMedia). Los dos
 * usan ActivityResultLauncher.
 *
 * La foto nueva se ve al instante y se guarda en un archivo temporal
 * (cache/fotos/pendiente.jpg) para que NO se pierda si se gira el teléfono.
 * Al pulsar "Guardar cambios", PerfilServicio.subirFoto la guarda en la memoria
 * interna privada de la app (files/fotos) y su ruta en SQLite.
 */
public class PerfilActivity extends AppCompatActivity {

    private static final int FONDO_BLOQUEADO = Color.parseColor("#D9D9D9");
    private static final int FONDO_EDITABLE = Color.WHITE;
    private static final String TIPO_JPG = "image/jpeg";

    // Llaves para guardar el estado de la pantalla al girar el teléfono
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
    /** Relleno del avatar cuando muestra el ícono por defecto (se quita con foto real). */
    private int rellenoAvatar;
    /**
     * Foto elegida que todavía no se guarda (se guarda con "Guardar cambios").
     * También está en el archivo temporal archivoPendiente() por si se gira el teléfono.
     */
    private byte[] fotoPendiente;

    private final ExecutorService hilo = Executors.newSingleThreadExecutor();
    private final Handler principal = new Handler(Looper.getMainLooper());

    // ── Resultados de los intents (se registran antes de que la pantalla arranque) ──

    /** Pide el permiso de cámara; si lo da, abre la cámara. */
    private final ActivityResultLauncher<String> pedirPermisoCamara =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
                if (concedido) abrirCamara();
                else Toast.makeText(this, R.string.foto_permiso_negado, Toast.LENGTH_LONG).show();
            });

    /** La cámara guardó la foto en el archivo que le pasamos (content:// de FileProvider). */
    private final ActivityResultLauncher<Uri> lanzadorCamara =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), seTomo -> {
                if (Boolean.TRUE.equals(seTomo)) procesarFoto(uriCaptura(), true);
                else archivoCaptura().delete();
            });

    /** El selector de fotos regresa la Uri de la imagen elegida (o null si canceló). */
    private final ActivityResultLauncher<PickVisualMediaRequest> lanzadorGaleria =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) procesarFoto(uri, false);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Vinculamos con tu layout de perfil
        setContentView(R.layout.activity_perfil);

        // Activamos la barra de navegación inferior y el mini menú flotante automáticamente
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

        // Errores al instante mientras edita (mismas reglas que los servicios)
        validaNombre = new ValidacionEnVivo(etNombre, findViewById(R.id.tvNameError), Validador::nombre);
        validaTelefono = new ValidacionEnVivo(etTelefono, findViewById(R.id.tvPhoneError), Validador::telefono);

        // El círculo de la foto es un botón (deshabilitado hasta "Hacer cambios")
        imgAvatar.setOnClickListener(v -> elegirFoto());

        btnEditar.setEnabled(false);
        btnEditar.setOnClickListener(v -> {
            if (editando) guardar();
            else modoEdicion(true);
        });
        btnCancelar.setOnClickListener(v -> {
            // Regresa a lo que estaba guardado y descarta la foto nueva
            descartarFotoPendiente();
            mostrarPerfil();
            modoEdicion(false);
        });

        cargarPerfil();

        // ¿Se giró el teléfono? Regresa a como estaba: modo edición y foto sin guardar.
        // (Lo que se escribió en nombre y teléfono lo recupera Android solo.)
        boolean estabaEditando = savedInstanceState != null
                && savedInstanceState.getBoolean(ESTADO_EDITANDO, false);
        modoEdicion(estabaEditando && usuario != null);
        if (estabaEditando && savedInstanceState.getBoolean(ESTADO_HAY_FOTO_PENDIENTE, false)) {
            recuperarFotoPendiente();
        }
    }

    /** Android lo llama antes de destruir la pantalla (por ejemplo, al girar). */
    @Override
    protected void onSaveInstanceState(@NonNull Bundle estado) {
        super.onSaveInstanceState(estado);
        estado.putBoolean(ESTADO_EDITANDO, editando);
        // La foto NO va en el Bundle (puede pesar mucho); ya está en archivoPendiente()
        estado.putBoolean(ESTADO_HAY_FOTO_PENDIENTE, fotoPendiente != null);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        hilo.shutdown();
    }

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

    /** Foto real recortada en círculo, o el ícono por defecto si no tiene. */
    private void mostrarFoto(byte[] foto) {
        if (FotoPerfil.mostrar(imgAvatar, foto)) {
            imgAvatar.setPadding(0, 0, 0, 0); // que la foto llene todo el círculo
        } else {
            imgAvatar.setImageResource(R.drawable.perfil);
            imgAvatar.setPadding(rellenoAvatar, rellenoAvatar, rellenoAvatar, rellenoAvatar);
        }
    }

    /** Nombre, teléfono y foto se editan desde la app; el correo y la alcaldía no. */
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

    private static void editable(EditText campo, boolean activo) {
        campo.setEnabled(activo);
        campo.setFocusable(activo);
        campo.setFocusableInTouchMode(activo);
        campo.setBackgroundColor(activo ? FONDO_EDITABLE : FONDO_BLOQUEADO);
    }

    // ── Foto de perfil ─────────────────────────────────────────────────────

    /** Diálogo con las dos opciones: "Tomar foto" o "Galería". */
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

    /** La cámara necesita el permiso CAMERA (está en el manifest); se pide la primera vez. */
    private void tomarFoto() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            abrirCamara();
        } else {
            pedirPermisoCamara.launch(Manifest.permission.CAMERA);
        }
    }

    /**
     * Intent implícito: "que cualquier app de cámara tome una foto". Le pasamos,
     * con FileProvider (content://, nunca file://), un archivo temporal donde
     * guardarla en tamaño completo.
     */
    private void abrirCamara() {
        try {
            lanzadorCamara.launch(uriCaptura());
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.foto_sin_camara, Toast.LENGTH_LONG).show();
        }
    }

    /** Selector de fotos del sistema: no necesita permiso de almacenamiento. */
    private void abrirGaleria() {
        try {
            lanzadorGaleria.launch(new PickVisualMediaRequest.Builder()
                    .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                    .build());
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.foto_sin_galeria, Toast.LENGTH_LONG).show();
        }
    }

    /** Archivo temporal para la cámara (carpeta cache/fotos, ver res/xml/rutas_archivos.xml). */
    private File archivoCaptura() {
        File carpeta = new File(getCacheDir(), "fotos");
        if (!carpeta.exists()) carpeta.mkdirs();
        return new File(carpeta, "captura.jpg");
    }

    /** Uri "content://" del archivo temporal, que la app de cámara sí puede escribir. */
    private Uri uriCaptura() {
        return FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", archivoCaptura());
    }

    /** Archivo temporal con la foto elegida que aún no se guarda (sobrevive al girar). */
    private File archivoPendiente() {
        File carpeta = new File(getCacheDir(), "fotos");
        if (!carpeta.exists()) carpeta.mkdirs();
        return new File(carpeta, "pendiente.jpg");
    }

    /**
     * Reduce la foto, la deja en fotoPendiente y en archivoPendiente() para
     * guardarla después. Si vino de la cámara, borra la captura original.
     */
    private void procesarFoto(Uri uri, boolean deCamara) {
        hilo.execute(() -> {
            byte[] bytes = FotoPerfil.preparar(getContentResolver(), uri);
            if (deCamara) archivoCaptura().delete();
            if (bytes != null) {
                try {
                    FotoPerfil.escribir(archivoPendiente(), bytes);
                } catch (java.io.IOException e) {
                    // Sin archivo temporal solo se pierde al girar; la foto sigue en memoria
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

    /** Después de girar el teléfono: vuelve a cargar la foto que no se había guardado. */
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

    private void descartarFotoPendiente() {
        fotoPendiente = null;
        archivoPendiente().delete();
    }

    // ── Guardar ────────────────────────────────────────────────────────────

    private void guardar() {
        if (usuario == null) return;

        // 1. Validación en pantalla: si algo no cumple, no se llama al servicio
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
            modoEdicion(false); // no cambió nada, no hace falta llamar al servicio
            return;
        }

        // 2. Los servicios hacen la validación final (400 dato inválido, 409 teléfono repetido)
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
            usuario.setRutaFoto(resultado.datos); // ruta del archivo en la memoria interna
            descartarFotoPendiente();
        }

        tvError.setVisibility(View.GONE);
        modoEdicion(false);
        Toast.makeText(this, R.string.perfil_actualizado, Toast.LENGTH_SHORT).show();
    }

    private void mostrarError(String mensaje) {
        tvError.setText(mensaje);
        tvError.setVisibility(View.VISIBLE);
    }
}
