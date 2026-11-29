package com.hygeonix.AcreditaTech.database;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

import com.hygeonix.AcreditaTech.modelo.Guia;
import com.hygeonix.AcreditaTech.util.Cifrado;
import com.hygeonix.AcreditaTech.util.Reglas;
import com.hygeonix.AcreditaTech.dao.GuiaDao;

final class DatosIniciales {

    private static final int ELECTRICIDAD = 1;
    private static final int PLOMERIA = 2;
    private static final int CARPINTERIA = 3;

    private static final int AZCAPOTZALCO = 1;
    private static final int MIGUEL_HIDALGO = 2;

    // Este constructor es privado para que nadie cree objetos de esta clase, porque solo se usan sus métodos
    // directamente.
    private DatosIniciales() { }

    // Llena la base de datos con todo lo de inicio: catálogos, guías y usuarios de prueba. Lo hace todo
    // junto, y si algo falla no guarda nada.
    static void cargar(SQLiteDatabase bd) {
        bd.beginTransaction();
        try {
            cargarCatalogos(bd);
            cargarGuias(bd);
            cargarUsuariosDePrueba(bd);
            bd.setTransactionSuccessful();
        } finally {
            bd.endTransaction();
        }
    }

    // Guarda las alcaldías, los oficios, los tipos de usuario y los tipos de evaluación.
    private static void cargarCatalogos(SQLiteDatabase bd) {
        insertarCatalogo(bd, ContratoBD.TablaAlcaldias.TABLA, ContratoBD.TablaAlcaldias.ID, ContratoBD.TablaAlcaldias.NOMBRE,
                AZCAPOTZALCO, "Azcapotzalco");
        insertarCatalogo(bd, ContratoBD.TablaAlcaldias.TABLA, ContratoBD.TablaAlcaldias.ID, ContratoBD.TablaAlcaldias.NOMBRE,
                MIGUEL_HIDALGO, "Miguel Hidalgo");

        insertarCatalogo(bd, ContratoBD.TablaOficios.TABLA, ContratoBD.TablaOficios.ID, ContratoBD.TablaOficios.NOMBRE,
                ELECTRICIDAD, "Electricidad Residencial");
        insertarCatalogo(bd, ContratoBD.TablaOficios.TABLA, ContratoBD.TablaOficios.ID, ContratoBD.TablaOficios.NOMBRE,
                PLOMERIA, "Plomería");
        insertarCatalogo(bd, ContratoBD.TablaOficios.TABLA, ContratoBD.TablaOficios.ID, ContratoBD.TablaOficios.NOMBRE,
                CARPINTERIA, "Carpintería");
        insertarCatalogo(bd, ContratoBD.TablaOficios.TABLA, ContratoBD.TablaOficios.ID, ContratoBD.TablaOficios.NOMBRE,
                4, "Albañilería");

        insertarCatalogo(bd, ContratoBD.TablaTiposUsuario.TABLA, ContratoBD.TablaTiposUsuario.ID, ContratoBD.TablaTiposUsuario.TIPO,
                Reglas.ROL_TRABAJADOR, "Trabajador");
        insertarCatalogo(bd, ContratoBD.TablaTiposUsuario.TABLA, ContratoBD.TablaTiposUsuario.ID, ContratoBD.TablaTiposUsuario.TIPO,
                Reglas.ROL_ADMINISTRADOR, "Administrador");

        insertarCatalogo(bd, ContratoBD.TablaTiposEvaluacion.TABLA, ContratoBD.TablaTiposEvaluacion.ID, ContratoBD.TablaTiposEvaluacion.NOMBRE,
                Reglas.TIPO_TECNICA, "Evaluación Técnica");
        insertarCatalogo(bd, ContratoBD.TablaTiposEvaluacion.TABLA, ContratoBD.TablaTiposEvaluacion.ID, ContratoBD.TablaTiposEvaluacion.NOMBRE,
                Reglas.TIPO_SALUD, "Salud Ocupacional");
    }

    // Guarda una opción de un catálogo con su número y su nombre.
    private static void insertarCatalogo(SQLiteDatabase bd, String tabla, String columnaId,
                                         String columnaNombre, int id, String nombre) {
        ContentValues valores = new ContentValues();
        valores.put(columnaId, id);
        valores.put(columnaNombre, nombre);
        bd.insertOrThrow(tabla, null, valores);
    }

    // Guarda todas las guías de estudio de inicio.
    private static void cargarGuias(SQLiteDatabase bd) {
        for (Guia guia : GuiasIniciales.todas()) {
            bd.insertOrThrow(ContratoBD.TablaGuias.TABLA, null, GuiaDao.aValores(guia));
        }
    }

    // Guarda los usuarios de prueba, sus evaluaciones y una constancia ya vencida, para poder probar los
    // distintos casos de la app.
    private static void cargarUsuariosDePrueba(SQLiteDatabase bd) {
        long juan = insertarUsuario(bd, Reglas.ROL_TRABAJADOR, "Juan Pérez García", "juan.perez@gmail.com",
                "Plomero#2026", "5512345678", "PEGJ900515HDFRRN09", AZCAPOTZALCO, PLOMERIA,
                Reglas.ESTATUS_COMPLETADO, "2026-09-02");
        long maria = insertarUsuario(bd, Reglas.ROL_TRABAJADOR, "María López Hernández", "maria.lopez@outlook.com",
                "Electrica#26", "5598765432", "LOHM950320MDFPRR05", MIGUEL_HIDALGO, ELECTRICIDAD,
                Reglas.ESTATUS_EN_PROCESO, "2026-10-14");
        long carlos = insertarUsuario(bd, Reglas.ROL_TRABAJADOR, "Carlos Ruiz Mendoza", "carlos.ruiz@hotmail.com",
                "Carpinter#1", "5511223344", "RUMC880101HDFZNR03", AZCAPOTZALCO, CARPINTERIA,
                Reglas.ESTATUS_VENCIDA, "2025-09-20");
        insertarUsuario(bd, Reglas.ROL_ADMINISTRADOR, "Admin AcreditaTech", "admin@gmail.com",
                "Admin#2026", "5500000000", "AAAA000101HDFBCD01", AZCAPOTZALCO, ELECTRICIDAD,
                Reglas.ESTATUS_EN_PROCESO, "2025-08-01");

        insertarEvaluacion(bd, juan, Reglas.TIPO_TECNICA, 78, Reglas.APROBADO, 1, null);
        insertarEvaluacion(bd, juan, Reglas.TIPO_SALUD, 85, Reglas.APTO, 1, null);

        insertarEvaluacion(bd, maria, Reglas.TIPO_TECNICA, 40, "No Aprobado", 2, "E-T2");

        long tecnicaCarlos = insertarEvaluacion(bd, carlos, Reglas.TIPO_TECNICA, 70, Reglas.APROBADO, 1, null);
        insertarEvaluacion(bd, carlos, Reglas.TIPO_SALUD, 90, Reglas.APTO, 1, null);

        String codigo = "ACR-5F3A9C21";
        String emision = "2025-10-01";
        ContentValues constancia = new ContentValues();
        constancia.put(ContratoBD.TablaConstancias.ID_EVALUACION, tecnicaCarlos);
        constancia.put(ContratoBD.TablaConstancias.ID_USUARIO, carlos);
        constancia.put(ContratoBD.TablaConstancias.CODIGO, codigo);
        constancia.put(ContratoBD.TablaConstancias.FECHA_EMISION, emision);
        constancia.put(ContratoBD.TablaConstancias.FECHA_VENCIMIENTO, "2026-10-01");
        constancia.put(ContratoBD.TablaConstancias.FIRMA, Cifrado.firmar(codigo + "|" + carlos + "|" + emision));
        bd.insertOrThrow(ContratoBD.TablaConstancias.TABLA, null, constancia);
    }

    // Guarda un usuario con su contraseña protegida y regresa su número nuevo.
    private static long insertarUsuario(SQLiteDatabase bd, int rol, String nombre, String correo,
                                        String contrasena, String telefono, String curp,
                                        int idAlcaldia, int idOficio, String estatus, String fechaRegistro) {
        ContentValues valores = new ContentValues();
        valores.put(ContratoBD.TablaUsuarios.ID_TIPO_USUARIO, rol);
        valores.put(ContratoBD.TablaUsuarios.NOMBRE, nombre);
        valores.put(ContratoBD.TablaUsuarios.CORREO, correo);
        valores.put(ContratoBD.TablaUsuarios.CONTRASENA, Cifrado.cifrar(contrasena));
        valores.put(ContratoBD.TablaUsuarios.TELEFONO, telefono);
        valores.put(ContratoBD.TablaUsuarios.CURP, curp);
        valores.put(ContratoBD.TablaUsuarios.ID_ALCALDIA, idAlcaldia);
        valores.put(ContratoBD.TablaUsuarios.ID_OFICIO, idOficio);
        valores.put(ContratoBD.TablaUsuarios.ESTATUS, estatus);
        valores.put(ContratoBD.TablaUsuarios.FECHA_REGISTRO, fechaRegistro);
        return bd.insertOrThrow(ContratoBD.TablaUsuarios.TABLA, null, valores);
    }

    // Guarda una evaluación de un usuario y regresa su número nuevo.
    private static long insertarEvaluacion(SQLiteDatabase bd, long idUsuario, int tipo, double calificacion,
                                           String estado, int intentos, String temasDebiles) {
        ContentValues valores = new ContentValues();
        valores.put(ContratoBD.TablaEvaluaciones.ID_USUARIO, idUsuario);
        valores.put(ContratoBD.TablaEvaluaciones.TIPO, tipo);
        valores.put(ContratoBD.TablaEvaluaciones.CALIFICACION, calificacion);
        valores.put(ContratoBD.TablaEvaluaciones.ESTADO, estado);
        valores.put(ContratoBD.TablaEvaluaciones.INTENTOS, intentos);
        valores.put(ContratoBD.TablaEvaluaciones.TEMAS_DEBILES, temasDebiles);
        return bd.insertOrThrow(ContratoBD.TablaEvaluaciones.TABLA, null, valores);
    }
}
