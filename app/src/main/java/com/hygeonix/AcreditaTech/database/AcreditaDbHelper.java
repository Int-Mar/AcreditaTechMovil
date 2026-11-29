package com.hygeonix.AcreditaTech.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Crea y abre la base de datos SQLite de la app ("acreditatech.db"), que vive en
 * la memoria privada del teléfono.
 *
 * La primera vez que se abre la app, Android llama a onCreate(): ahí se crean las
 * tablas y se cargan los datos iniciales (catálogos, las 40 guías y las cuentas de
 * prueba). Las siguientes veces solo la abre.
 *
 * Hay UNA sola instancia para toda la app (se inicia en AcreditaTechApp).
 * Solo los DAOs (paquete dao) la usan.
 */
public final class AcreditaDbHelper extends SQLiteOpenHelper {

    private static final String NOMBRE_BD = "acreditatech.db";
    private static final int VERSION_BD = 1;

    private static AcreditaDbHelper instancia;

    /** Se llama una vez al abrir la app (AcreditaTechApp.onCreate). */
    public static synchronized void iniciar(Context contexto) {
        if (instancia == null) {
            instancia = new AcreditaDbHelper(contexto.getApplicationContext());
        }
    }

    /** La base ya iniciada. La usan los DAOs. */
    public static synchronized AcreditaDbHelper obtener() {
        if (instancia == null) {
            throw new IllegalStateException("Llama a AcreditaDbHelper.iniciar() en AcreditaTechApp");
        }
        return instancia;
    }

    private AcreditaDbHelper(Context contexto) {
        super(contexto, NOMBRE_BD, null, VERSION_BD);
    }

    /** Activa las llaves foráneas (REFERENCES ... ON DELETE CASCADE). */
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

    /**
     * Versión 1 es la primera; todavía no hay cambios de estructura.
     * Si algún día se cambia una tabla, se sube VERSION_BD y aquí se migra.
     */
    @Override
    public void onUpgrade(SQLiteDatabase bd, int versionVieja, int versionNueva) {
        bd.execSQL("DROP TABLE IF EXISTS " + ContratoBD.TablaConstancias.TABLA);
        bd.execSQL("DROP TABLE IF EXISTS " + ContratoBD.TablaGuias.TABLA);
        bd.execSQL("DROP TABLE IF EXISTS " + ContratoBD.TablaEvaluaciones.TABLA);
        bd.execSQL("DROP TABLE IF EXISTS " + ContratoBD.TablaUsuarios.TABLA);
        bd.execSQL("DROP TABLE IF EXISTS " + ContratoBD.TablaTiposEvaluacion.TABLA);
        bd.execSQL("DROP TABLE IF EXISTS " + ContratoBD.TablaTiposUsuario.TABLA);
        bd.execSQL("DROP TABLE IF EXISTS " + ContratoBD.TablaOficios.TABLA);
        bd.execSQL("DROP TABLE IF EXISTS " + ContratoBD.TablaAlcaldias.TABLA);
        onCreate(bd);
    }
}
