package com.hygeonix.AcreditaTech.controlador;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.modelo.ConstanciaResponse;
import com.hygeonix.AcreditaTech.modelo.DatosConstancia;
import com.hygeonix.AcreditaTech.util.ConstanciaServicio;
import com.hygeonix.AcreditaTech.util.Resultado;
import com.hygeonix.AcreditaTech.util.ConstanciaPdf;
import com.hygeonix.AcreditaTech.util.Pantalla;
import com.hygeonix.AcreditaTech.util.SessionManager;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ConstanciaActivity extends AppCompatActivity {

    private Button btnDescargar;
    private TextView[] lineas;
    private SessionManager sesion;

    private final ExecutorService hilo = Executors.newSingleThreadExecutor();
    private final Handler principal = new Handler(Looper.getMainLooper());

    // Al abrir la pantalla de la Pre-Constancia, pone el diseño y el menú de abajo, escribe el nombre del
    // usuario y busca los renglones de texto. Deja el botón de descargar apagado hasta saber si puede usarlo
    // y luego revisa el estado de su constancia.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pre_constancia);

        NavActivity.setupNav(this);

        sesion = new SessionManager(this);
        TextView txtNombre = findViewById(R.id.txtRecipientName);
        txtNombre.setText(sesion.getNombre());

        lineas = new TextView[]{
                findViewById(R.id.txtConstanciaLine1),
                findViewById(R.id.txtConstanciaLine2),
                findViewById(R.id.txtConstanciaLine3),
                findViewById(R.id.txtConstanciaLine4),
                findViewById(R.id.txtConstanciaLine5),
                findViewById(R.id.txtConstanciaLine6),
        };
        btnDescargar = findViewById(R.id.btnDownload);
        btnDescargar.setEnabled(false);
        btnDescargar.setOnClickListener(v -> descargar());

        cargarEstado();
    }

    // Al cerrar la pantalla, detiene el trabajo en segundo plano.
    @Override
    protected void onDestroy() {
        super.onDestroy();
        hilo.shutdown();
    }

    // Pregunta si el usuario ya tiene constancia o si puede generarla. Si la sesión venció, lo manda a
    // iniciar sesión; si hubo un error, lo muestra; si salió bien, enseña el estado.
    private void cargarEstado() {
        Resultado<ConstanciaResponse> resultado = ConstanciaServicio.verMiConstancia(sesion.getToken());
        if (Pantalla.sesionExpirada(this, resultado)) return;
        if (!resultado.esExito() || resultado.datos == null) {
            mostrarLineas(Pantalla.mensaje(this, resultado, R.string.error_interno));
            return;
        }
        mostrarEstado(resultado.datos);
    }

    // Llena la pantalla según el caso. Si ya tiene constancia, muestra su código, estado y fechas, y solo
    // deja descargar si sigue vigente. Si aprobó todo pero aún no la genera, le avisa que ya puede. Si le
    // faltan pruebas, deja el botón apagado.
    private void mostrarEstado(ConstanciaResponse c) {
        if (c.isTieneConstancia()) {
            boolean vigente = "Vigente".equals(c.getEstado());
            mostrarLineas(
                    getString(R.string.constancia_motivo),
                    getString(R.string.constancia_codigo, c.getCodigo()),
                    getString(R.string.constancia_estado, c.getEstado()),
                    getString(R.string.constancia_emitida, fecha(c.getEmitida())),
                    getString(R.string.constancia_vigente_hasta, fecha(c.getVigenteHasta())),
                    getString(R.string.constancia_aviso));
            btnDescargar.setEnabled(vigente);
            btnDescargar.setText(vigente ? R.string.btn_descargar_constancia : R.string.constancia_vencida);
        } else if (c.isPuedeGenerar()) {
            mostrarLineas(
                    getString(R.string.constancia_aprobaste),
                    getString(R.string.constancia_puedes_generar));
            btnDescargar.setEnabled(true);
            btnDescargar.setText(R.string.btn_descargar_constancia);
        } else {
            mostrarLineas(getString(R.string.constancia_bloqueada) + ".");
            btnDescargar.setEnabled(false);
            btnDescargar.setText(R.string.constancia_bloqueada);
        }
    }

    // Pide los datos de la constancia. Si todo está bien, apaga el botón, pone que está descargando y en
    // segundo plano crea el PDF y lo guarda en Descargas. Al terminar avisa si se guardó o si hubo un error.
    private void descargar() {
        Resultado<DatosConstancia> resultado = ConstanciaServicio.descargarPdf(sesion.getToken());
        if (Pantalla.sesionExpirada(this, resultado)) return;
        if (!resultado.esExito() || resultado.datos == null) {
            terminarDescarga(null, Pantalla.mensaje(this, resultado, R.string.error_interno));
            return;
        }

        DatosConstancia datos = resultado.datos;
        btnDescargar.setEnabled(false);
        btnDescargar.setText(R.string.constancia_descargando);
        hilo.execute(() -> {
            try {
                String nombre = "pre-constancia-" + datos.getConstancia().getCodigo() + ".pdf";
                Uri archivo = guardarEnDescargas(datos, nombre);
                principal.post(() -> terminarDescarga(archivo, getString(R.string.constancia_guardada)));
            } catch (IOException e) {
                principal.post(() -> terminarDescarga(null, getString(R.string.constancia_error_guardar)));
            }
        });
    }

    // Al terminar la descarga muestra un aviso, vuelve a revisar el estado y, si el archivo se guardó, lo
    // abre.
    private void terminarDescarga(Uri archivo, String mensaje) {
        if (isFinishing() || isDestroyed()) return;
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
        cargarEstado();
        if (archivo != null) abrirPdf(archivo);
    }

    // Guarda el PDF en la carpeta de Descargas. En teléfonos nuevos lo crea primero como pendiente, lo llena
    // y luego lo marca como listo; si falla, lo borra. En teléfonos viejos lo guarda en la carpeta de
    // descargas de la app. Regresa la dirección del archivo.
    private Uri guardarEnDescargas(DatosConstancia datos, String nombre) throws IOException {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentResolver resolver = getContentResolver();
            ContentValues valores = new ContentValues();
            valores.put(MediaStore.Downloads.DISPLAY_NAME, nombre);
            valores.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
            valores.put(MediaStore.Downloads.IS_PENDING, 1);
            Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, valores);
            if (uri == null) throw new IOException("No se pudo crear el archivo");
            try (OutputStream salida = resolver.openOutputStream(uri)) {
                if (salida == null) throw new IOException("No se pudo abrir el archivo");
                ConstanciaPdf.crear(this, datos, salida);
            } catch (IOException e) {
                resolver.delete(uri, null, null);
                throw e;
            }
            valores.clear();
            valores.put(MediaStore.Downloads.IS_PENDING, 0);
            resolver.update(uri, valores, null, null);
            return uri;
        } else {
            File carpeta = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
            if (carpeta == null) throw new IOException("Sin almacenamiento");
            File archivo = new File(carpeta, nombre);
            try (OutputStream salida = new FileOutputStream(archivo)) {
                ConstanciaPdf.crear(this, datos, salida);
            }
            return FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", archivo);
        }
    }

    // Intenta abrir el PDF con alguna app del teléfono que lea PDF. Si no hay ninguna, no hace nada.
    private void abrirPdf(Uri uri) {
        Intent ver = new Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/pdf")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(ver);
        } catch (android.content.ActivityNotFoundException e) {
        }
    }

    // Escribe los textos que se le den en los renglones de la constancia, uno por renglón, y deja vacíos los
    // que sobren.
    private void mostrarLineas(String... textos) {
        for (int i = 0; i < lineas.length; i++) {
            lineas[i].setText(i < textos.length ? textos[i] : "");
        }
    }

    // Cambia una fecha de año-mes-día a día/mes/año para que se lea mejor.
    private static String fecha(String iso) {
        if (iso == null || iso.length() < 10) return iso == null ? "" : iso;
        return iso.substring(8, 10) + "/" + iso.substring(5, 7) + "/" + iso.substring(0, 4);
    }
}
