package com.hygeonix.AcreditaTech.util;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.widget.ImageView;

import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Ayudas para la foto de perfil:
 *  - preparar(): toma la foto de la cámara o de la galería, la reduce y la
 *    convierte en JPG (bytes) para dársela a PerfilServicio.subirFoto.
 *  - guardar(): escribe la foto en la memoria interna privada de la app
 *    (files/fotos). Solo esta app puede leer esa carpeta; no hace falta permiso.
 *  - leerArchivo(): lee una foto guardada.
 *  - mostrar(): pone esos bytes recortados en círculo dentro del avatar.
 */
public final class FotoPerfil {

    /** Lado máximo de la foto en píxeles: suficiente para el avatar y pesa muy poco. */
    private static final int LADO_MAXIMO = 512;
    private static final int CALIDAD_JPG = 85;

    private FotoPerfil() { }

    /**
     * Lee la imagen de la Uri (cámara o galería), la endereza según la orientación
     * con que se tomó, la recorta cuadrada desde el centro, la reduce a 512 px y la
     * comprime en JPG. Regresa null si no se pudo leer.
     *
     * Hace trabajo pesado: llamarla fuera del hilo principal.
     */
    public static byte[] preparar(ContentResolver resolver, Uri uri) {
        try {
            // 1. Medir sin cargar la imagen completa en memoria
            BitmapFactory.Options medidas = new BitmapFactory.Options();
            medidas.inJustDecodeBounds = true;
            try (InputStream entrada = resolver.openInputStream(uri)) {
                if (entrada == null) return null;
                BitmapFactory.decodeStream(entrada, null, medidas);
            }
            if (medidas.outWidth <= 0 || medidas.outHeight <= 0) return null;

            // 2. Cargarla ya reducida (inSampleSize = 2, 4, 8...)
            int escala = 1;
            while (Math.min(medidas.outWidth, medidas.outHeight) / (escala * 2) >= LADO_MAXIMO) escala *= 2;
            BitmapFactory.Options opciones = new BitmapFactory.Options();
            opciones.inSampleSize = escala;
            Bitmap original;
            try (InputStream entrada = resolver.openInputStream(uri)) {
                if (entrada == null) return null;
                original = BitmapFactory.decodeStream(entrada, null, opciones);
            }
            if (original == null) return null;

            // 3. Enderezar (muchas cámaras guardan la foto "acostada" con un dato EXIF)
            int grados = gradosDeRotacion(resolver, uri);

            // 4. Recortar cuadrada desde el centro, rotar y reducir en un solo paso
            int lado = Math.min(original.getWidth(), original.getHeight());
            int x = (original.getWidth() - lado) / 2;
            int y = (original.getHeight() - lado) / 2;
            float factor = Math.min(1f, (float) LADO_MAXIMO / lado);
            Matrix matriz = new Matrix();
            matriz.postScale(factor, factor);
            matriz.postRotate(grados);
            Bitmap lista = Bitmap.createBitmap(original, x, y, lado, lado, matriz, true);
            if (lista != original) original.recycle();

            // 5. Comprimir en JPG
            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            lista.compress(Bitmap.CompressFormat.JPEG, CALIDAD_JPG, salida);
            lista.recycle();
            return salida.toByteArray();
        } catch (IOException | SecurityException | OutOfMemoryError e) {
            return null;
        }
    }

    /**
     * Guarda la foto en la memoria interna privada de la app: files/fotos/nombreArchivo.
     * Si ya había un archivo con ese nombre, lo reemplaza.
     */
    public static File guardar(Context contexto, String nombreArchivo, byte[] foto) throws IOException {
        File carpeta = new File(contexto.getFilesDir(), "fotos");
        if (!carpeta.exists() && !carpeta.mkdirs()) {
            throw new IOException("No se pudo crear la carpeta de fotos");
        }
        File archivo = new File(carpeta, nombreArchivo);
        escribir(archivo, foto);
        return archivo;
    }

    /** Escribe los bytes en el archivo (lo crea o lo reemplaza). */
    public static void escribir(File archivo, byte[] bytes) throws IOException {
        try (FileOutputStream salida = new FileOutputStream(archivo)) {
            salida.write(bytes);
        }
    }

    /** Lee una foto guardada. Regresa null si no hay ruta o el archivo no existe. */
    public static byte[] leerArchivo(String ruta) {
        if (ruta == null || ruta.isEmpty()) return null;
        File archivo = new File(ruta);
        if (!archivo.isFile() || archivo.length() == 0 || archivo.length() > 5 * 1024 * 1024) return null;
        byte[] bytes = new byte[(int) archivo.length()];
        try (FileInputStream entrada = new FileInputStream(archivo)) {
            int leidos = 0;
            while (leidos < bytes.length) {
                int n = entrada.read(bytes, leidos, bytes.length - leidos);
                if (n < 0) return null;
                leidos += n;
            }
            return bytes;
        } catch (IOException e) {
            return null;
        }
    }

    /** Pone la foto (bytes JPG o PNG) recortada en círculo. Regresa false si no se pudo. */
    public static boolean mostrar(ImageView avatar, byte[] foto) {
        if (foto == null || foto.length == 0) return false;
        Bitmap bitmap = BitmapFactory.decodeByteArray(foto, 0, foto.length);
        if (bitmap == null) return false;
        RoundedBitmapDrawable circulo =
                RoundedBitmapDrawableFactory.create(avatar.getResources(), bitmap);
        circulo.setCircular(true);
        avatar.setImageDrawable(circulo);
        return true;
    }

    private static int gradosDeRotacion(ContentResolver resolver, Uri uri) {
        try (InputStream entrada = resolver.openInputStream(uri)) {
            if (entrada == null) return 0;
            int orientacion = new ExifInterface(entrada).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            switch (orientacion) {
                case ExifInterface.ORIENTATION_ROTATE_90: return 90;
                case ExifInterface.ORIENTATION_ROTATE_180: return 180;
                case ExifInterface.ORIENTATION_ROTATE_270: return 270;
                default: return 0;
            }
        } catch (IOException e) {
            return 0;
        }
    }
}
