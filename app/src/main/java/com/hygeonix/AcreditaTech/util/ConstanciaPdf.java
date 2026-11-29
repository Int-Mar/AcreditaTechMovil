package com.hygeonix.AcreditaTech.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.modelo.DatosConstancia;

import java.io.IOException;
import java.io.OutputStream;

public final class ConstanciaPdf {

    private static final int ANCHO = 842;
    private static final int ALTO = 595;
    private static final int ANCHO_PANEL = 270;

    private static final int AZUL = Color.parseColor("#1B4B73");
    private static final int AZUL_OSC = Color.parseColor("#10293D");
    private static final int NARANJA = Color.parseColor("#F7931E");
    private static final int GRIS = Color.parseColor("#5D6163");
    private static final int FONDO_TARJETA = Color.parseColor("#F4F7FA");

    // Este constructor es privado para que nadie cree objetos de esta clase, porque solo se usan sus métodos
    // directamente.
    private ConstanciaPdf() { }

    // Crea un documento PDF de una sola hoja acostada, dibuja en ella la constancia y la guarda en el archivo
    // que se le da. Al final cierra el documento.
    public static void crear(Context contexto, DatosConstancia datos, OutputStream salida) throws IOException {
        PdfDocument documento = new PdfDocument();
        try {
            PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(ANCHO, ALTO, 1).create();
            PdfDocument.Page pagina = documento.startPage(info);
            dibujar(contexto, pagina.getCanvas(), datos);
            documento.finishPage(pagina);
            documento.writeTo(salida);
        } finally {
            documento.close();
        }
    }

    // Dibuja toda la constancia: pinta la franja azul de la izquierda con la línea naranja, el logo, el
    // nombre de la app y la vigencia. Del lado derecho escribe el título, el nombre del trabajador, su CURP,
    // cuatro recuadros con oficio, alcaldía, folio y fechas, y abajo la firma y el aviso.
    private static void dibujar(Context contexto, Canvas lienzo, DatosConstancia datos) {
        Paint pincel = new Paint(Paint.ANTI_ALIAS_FLAG);

        lienzo.drawColor(Color.WHITE);

        pincel.setShader(new LinearGradient(0, 0, ANCHO_PANEL, ALTO, AZUL, AZUL_OSC, Shader.TileMode.CLAMP));
        lienzo.drawRect(0, 0, ANCHO_PANEL, ALTO, pincel);
        pincel.setShader(null);

        pincel.setColor(NARANJA);
        lienzo.drawRect(ANCHO_PANEL, 0, ANCHO_PANEL + 7, ALTO, pincel);

        Bitmap logo = BitmapFactory.decodeResource(contexto.getResources(), R.drawable.logoblanco);
        if (logo != null) {
            float escala = Math.min(110f / logo.getWidth(), 80f / logo.getHeight());
            RectF destino = new RectF(38, 42, 38 + logo.getWidth() * escala, 42 + logo.getHeight() * escala);
            lienzo.drawBitmap(logo, null, destino, pincel);
            logo.recycle();
        }

        texto(lienzo, pincel, "AcreditaTech", 38, 160, 23, Color.WHITE, true);
        texto(lienzo, pincel, contexto.getString(R.string.pdf_subtitulo), 38, 185, 10, Color.WHITE, false);
        texto(lienzo, pincel, contexto.getString(R.string.pdf_vigencia, datos.getMesesVigencia()),
                38, ALTO - 50, 9, Color.WHITE, false);

        int x = ANCHO_PANEL + 50;
        int anchoUtil = ANCHO - x - 50;
        texto(lienzo, pincel, contexto.getString(R.string.pdf_titulo).toUpperCase(), x, 90, 11, GRIS, true);
        texto(lienzo, pincel, contexto.getString(R.string.pdf_otorga), x, 140, 12, GRIS, false);
        texto(lienzo, pincel, datos.getTrabajador().getNombre(), x, 185, tamanoQueCabe(pincel, datos.getTrabajador().getNombre(), anchoUtil, 30), AZUL, true);
        if (datos.getTrabajador().getCurp() != null) {
            texto(lienzo, pincel, "CURP  " + datos.getTrabajador().getCurp(), x, 215, 11, GRIS, false);
        }

        int anchoTarjeta = (anchoUtil - 20) / 2;
        tarjeta(lienzo, pincel, contexto.getString(R.string.pdf_oficio), datos.getTrabajador().getNombreOficio(), x, 250, anchoTarjeta);
        tarjeta(lienzo, pincel, contexto.getString(R.string.pdf_alcaldia), datos.getTrabajador().getNombreAlcaldia(),
                x + anchoTarjeta + 20, 250, anchoTarjeta);
        tarjeta(lienzo, pincel, contexto.getString(R.string.pdf_folio), datos.getConstancia().getCodigo(), x, 330, anchoTarjeta);
        tarjeta(lienzo, pincel, contexto.getString(R.string.pdf_vigente),
                fecha(datos.getConstancia().getFechaEmision()) + " – " + fecha(datos.getConstancia().getFechaVencimiento()),
                x + anchoTarjeta + 20, 330, anchoTarjeta);

        String firma = datos.getConstancia().getFirmaDigital() != null ? datos.getConstancia().getFirmaDigital() : "";
        texto(lienzo, pincel, contexto.getString(R.string.pdf_firma), x, 450, 8, GRIS, true);
        texto(lienzo, pincel, firma, x, 465, 7, GRIS, false);
        texto(lienzo, pincel, contexto.getString(R.string.constancia_aviso), x, 520, 9, GRIS, false);
    }

    // Dibuja un recuadro gris claro con una rayita naranja arriba, un título pequeño y debajo el dato en
    // letras grandes.
    private static void tarjeta(Canvas lienzo, Paint pincel, String etiqueta, String valor,
                                int x, int y, int ancho) {
        pincel.setColor(FONDO_TARJETA);
        lienzo.drawRoundRect(new RectF(x, y, x + ancho, y + 62), 4, 4, pincel);
        pincel.setColor(NARANJA);
        lienzo.drawRect(x, y, x + ancho, y + 3, pincel);
        texto(lienzo, pincel, etiqueta.toUpperCase(), x + 12, y + 22, 8, GRIS, true);
        String v = valor != null ? valor : "";
        texto(lienzo, pincel, v, x + 12, y + 48, tamanoQueCabe(pincel, v, ancho - 24, 14), AZUL_OSC, true);
    }

    // Escribe un texto en la hoja en el lugar, tamaño y color que se le piden, con o sin negritas.
    private static void texto(Canvas lienzo, Paint pincel, String texto, float x, float y,
                              float tamano, int color, boolean negrita) {
        pincel.setColor(color);
        pincel.setTextSize(tamano);
        pincel.setTypeface(negrita ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        lienzo.drawText(texto != null ? texto : "", x, y, pincel);
    }

    // Va haciendo la letra más chica poco a poco hasta que el texto quepa en el ancho que hay, sin bajar de
    // un tamaño mínimo.
    private static float tamanoQueCabe(Paint pincel, String texto, float ancho, float tamano) {
        pincel.setTypeface(Typeface.DEFAULT_BOLD);
        pincel.setTextSize(tamano);
        while (texto != null && pincel.measureText(texto) > ancho && tamano > 8) {
            tamano -= 0.5f;
            pincel.setTextSize(tamano);
        }
        return tamano;
    }

    // Cambia una fecha de año-mes-día a día/mes/año para que se lea mejor.
    private static String fecha(String iso) {
        if (iso == null || iso.length() < 10) return iso == null ? "" : iso;
        return iso.substring(8, 10) + "/" + iso.substring(5, 7) + "/" + iso.substring(0, 4);
    }
}
