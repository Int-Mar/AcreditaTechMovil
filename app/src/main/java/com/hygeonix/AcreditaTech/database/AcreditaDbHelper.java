package com.hygeonix.AcreditaTech.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public final class AcreditaDbHelper extends SQLiteOpenHelper {

    private static final String NOMBRE_BD = "acreditatech.db";
    private static final int VERSION_BD = 2;

    private static AcreditaDbHelper instancia;

    public static synchronized void iniciar(Context contexto) {
        if (instancia == null) {
            instancia = new AcreditaDbHelper(contexto.getApplicationContext());
        }
    }

    public static synchronized AcreditaDbHelper obtener() {
        if (instancia == null) {
            throw new IllegalStateException("Llama a AcreditaDbHelper.iniciar() en AcreditaTechApp");
        }
        return instancia;
    }

    private AcreditaDbHelper(Context contexto) {
        super(contexto, NOMBRE_BD, null, VERSION_BD);
    }

    @Override
    public void onConfigure(SQLiteDatabase bd) {
        super.onConfigure(bd);
        bd.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase bd) {
        bd.execSQL(ContratoBD.TablaAlcaldias.CREAR);
        bd.execSQL(ContratoBD.TablaOficios.CREAR);
        bd.execSQL(ContratoBD.TablaTiposUsuario.CREAR);
        bd.execSQL(ContratoBD.TablaTiposEvaluacion.CREAR);
        bd.execSQL(ContratoBD.TablaUsuarios.CREAR);
        bd.execSQL(ContratoBD.TablaEvaluaciones.CREAR);
        bd.execSQL(ContratoBD.TablaGuias.CREAR);
        bd.execSQL(ContratoBD.TablaConstancias.CREAR);

        DatosIniciales.cargar(bd);
    }

    @Override
    public void onUpgrade(SQLiteDatabase bd, int versionVieja, int versionNueva) {
        // Versión 1: tablas iniciales, se crean en onCreate.
        // Versión 2: agrega la columna favorita a ctutorial (guías) con ALTER TABLE; no borra datos.
        if (versionVieja < 2) {
            bd.execSQL(ContratoBD.TablaGuias.AGREGAR_FAVORITA);
        }
    }
}
