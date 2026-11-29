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

public final class FotoPerfil {

    private static final int LADO_MAXIMO = 512;
    private static final int CALIDAD_JPG = 85;

    // Este constructor es privado para que nadie cree objetos de esta clase, porque solo se usan sus métodos
    // directamente.
    private FotoPerfil() { }

    // Prepara la foto que eligió o tomó el usuario. Primero ve qué tan grande es sin abrirla toda, luego la
    // abre más chica para no gastar memoria, la endereza si salió girada, le recorta un cuadrado del centro,
    // la deja de máximo 512 de lado y la convierte a JPG. Si algo falla, regresa vacío.
    public static byte[] preparar(ContentResolver resolver, Uri uri) {
        try {
            BitmapFactory.Options medidas = new BitmapFactory.Options();
            medidas.inJustDecodeBounds = true;
            try (InputStream entrada = resolver.openInputStream(uri)) {
                if (entrada == null) return null;
                BitmapFactory.decodeStream(entrada, null, medidas);
            }
            if (medidas.outWidth <= 0 || medidas.outHeight <= 0) return null;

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

            int grados = gradosDeRotacion(resolver, uri);

            int lado = Math.min(original.getWidth(), original.getHeight());
            int x = (original.getWidth() - lado) / 2;
            int y = (original.getHeight() - lado) / 2;
            float factor = Math.min(1f, (float) LADO_MAXIMO / lado);
            Matrix matriz = new Matrix();
            matriz.postScale(factor, factor);
            matriz.postRotate(grados);
            Bitmap lista = Bitmap.createBitmap(original, x, y, lado, lado, matriz, true);
            if (lista != original) original.recycle();

            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            lista.compress(Bitmap.CompressFormat.JPEG, CALIDAD_JPG, salida);
            lista.recycle();
            return salida.toByteArray();
        } catch (IOException | SecurityException | OutOfMemoryError e) {
            return null;
        }
    }

    // Guarda la foto dentro de una carpeta de fotos de la app; si la carpeta no existe, la crea. Regresa el
    // archivo guardado.
    public static File guardar(Context contexto, String nombreArchivo, byte[] foto) throws IOException {
        File carpeta = new File(contexto.getFilesDir(), "fotos");
        if (!carpeta.exists() && !carpeta.mkdirs()) {
            throw new IOException("No se pudo crear la carpeta de fotos");
        }
        File archivo = new File(carpeta, nombreArchivo);
        escribir(archivo, foto);
        return archivo;
    }

    // Escribe los datos de la foto dentro del archivo.
    public static void escribir(File archivo, byte[] bytes) throws IOException {
        try (FileOutputStream salida = new FileOutputStream(archivo)) {
            salida.write(bytes);
        }
    }

    // Lee una foto guardada en el teléfono y la regresa como datos. Si no existe, está vacía, pesa más de 5
    // megas o hay un error, regresa vacío.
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

    // Pone la foto en el círculo del perfil. Si la foto está vacía o no se puede abrir, no hace nada y avisa
    // que no se pudo.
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

    // Revisa la información que guarda la cámara dentro de la foto para saber cuántos grados está girada.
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
