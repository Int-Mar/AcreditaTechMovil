package com.hygeonix.AcreditaTech.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public final class AcreditaDbHelper extends SQLiteOpenHelper {

    private static final String NOMBRE_BD = "acreditatech.db";
    private static final int VERSION_BD = 2;

    private static AcreditaDbHelper instancia;

    // Crea el ayudante de la base de datos una sola vez al abrir la app.
    public static synchronized void iniciar(Context contexto) {
        if (instancia == null) {
            instancia = new AcreditaDbHelper(contexto.getApplicationContext());
        }
    }

    // Regresa el ayudante de la base de datos ya creado. Si todavía no se creó, avisa con un error.
    public static synchronized AcreditaDbHelper obtener() {
        if (instancia == null) {
            throw new IllegalStateException("Llama a AcreditaDbHelper.iniciar() en AcreditaTechApp");
        }
        return instancia;
    }

    // Crea el ayudante con el nombre y la versión de la base de datos. Es privado para que solo se cree desde
    // iniciar.
    private AcreditaDbHelper(Context contexto) {
        super(contexto, NOMBRE_BD, null, VERSION_BD);
    }

    // Al abrir la base de datos, activa la revisión de que los datos relacionados entre tablas sí existan.
    @Override
    public void onConfigure(SQLiteDatabase bd) {
        super.onConfigure(bd);
        bd.setForeignKeyConstraintsEnabled(true);
    }

    // La primera vez que se instala la app, crea todas las tablas y las llena con los datos de inicio.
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

    // Cuando la app se actualiza a una versión nueva de la base de datos, hace los cambios necesarios sin
    // borrar lo que ya estaba guardado.
    @Override
    public void onUpgrade(SQLiteDatabase bd, int versionVieja, int versionNueva) {
        // Versión 1: tablas iniciales, se crean en onCreate.
        // Versión 2: agrega la columna favorita a ctutorial (guías) con ALTER TABLE; no borra datos.
        if (versionVieja < 2) {
            bd.execSQL(ContratoBD.TablaGuias.AGREGAR_FAVORITA);
        }
    }
}
