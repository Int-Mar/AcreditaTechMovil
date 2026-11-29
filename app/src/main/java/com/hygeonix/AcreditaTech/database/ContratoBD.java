package com.hygeonix.AcreditaTech.database;

/**
 * Nombres de las tablas y columnas de la base de datos SQLite de la app, y las
 * sentencias para crearlas. Son los mismos nombres que la base original del
 * proyecto (PostgreSQL: calcaldia, coficio, ctipo_usuario, ctipo_evaluacion,
 * musuario, eevaluacion, ctutorial, mpre_constancia), para que sea fácil
 * compararlas. Solo están las tablas y columnas que la app usa; lo de la web
 * que la app no ocupa (ficha de salud, preguntas, opciones, respuestas) no se
 * copió.
 *
 * Todo el SQL vive en este paquete (database). Las pantallas nunca lo ven.
 */
public final class ContratoBD {

    private ContratoBD() { }

    /** Catálogo de alcaldías. */
    public static final class TablaAlcaldias {
        public static final String TABLA = "calcaldia";
        public static final String ID = "id_alcaldia";
        public static final String NOMBRE = "nombre_alcaldia";

        static final String CREAR = "CREATE TABLE " + TABLA + " ("
                + ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + NOMBRE + " TEXT NOT NULL)";

        private TablaAlcaldias() { }
    }

    /** Catálogo de oficios. */
    public static final class TablaOficios {
        public static final String TABLA = "coficio";
        public static final String ID = "id_oficio";
        public static final String NOMBRE = "nombre_oficio";

        static final String CREAR = "CREATE TABLE " + TABLA + " ("
                + ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + NOMBRE + " TEXT NOT NULL)";

        private TablaOficios() { }
    }

    /** Catálogo de tipos de usuario: 1 Trabajador, 2 Administrador. */
    public static final class TablaTiposUsuario {
        public static final String TABLA = "ctipo_usuario";
        public static final String ID = "id_tipo_usuario";
        public static final String TIPO = "tipo";

        static final String CREAR = "CREATE TABLE " + TABLA + " ("
                + ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + TIPO + " TEXT NOT NULL)";

        private TablaTiposUsuario() { }
    }

    /** Catálogo de tipos de evaluación: 1 Evaluación Técnica, 2 Salud Ocupacional. */
    public static final class TablaTiposEvaluacion {
        public static final String TABLA = "ctipo_evaluacion";
        public static final String ID = "id_tipo_evaluacion";
        public static final String NOMBRE = "nombre";

        static final String CREAR = "CREATE TABLE " + TABLA + " ("
                + ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + NOMBRE + " TEXT NOT NULL)";

        private TablaTiposEvaluacion() { }
    }

    /** Usuarios (trabajadores y administradores). */
    public static final class TablaUsuarios {
        public static final String TABLA = "musuario";
        public static final String ID = "id_usuario";
        public static final String ID_TIPO_USUARIO = "id_tipo_usuario";
        public static final String ID_ALCALDIA = "id_alcaldia";
        public static final String ID_OFICIO = "id_oficio";
        public static final String NOMBRE = "nombre";
        public static final String CORREO = "correo";
        public static final String CONTRASENA = "contrasena";
        public static final String TELEFONO = "telefono";
        public static final String CURP = "curp";
        public static final String RUTA_FOTO = "ruta_foto";
        public static final String ESTATUS = "estatus";
        public static final String FECHA_REGISTRO = "fecha_registro";

        static final String CREAR = "CREATE TABLE " + TABLA + " ("
                + ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + ID_TIPO_USUARIO + " INTEGER NOT NULL REFERENCES " + TablaTiposUsuario.TABLA + "(" + TablaTiposUsuario.ID + "), "
                + ID_ALCALDIA + " INTEGER NOT NULL REFERENCES " + TablaAlcaldias.TABLA + "(" + TablaAlcaldias.ID + "), "
                + ID_OFICIO + " INTEGER NOT NULL REFERENCES " + TablaOficios.TABLA + "(" + TablaOficios.ID + "), "
                + NOMBRE + " TEXT NOT NULL, "
                + CORREO + " TEXT NOT NULL UNIQUE, "
                + CONTRASENA + " TEXT NOT NULL, "
                + TELEFONO + " TEXT NOT NULL UNIQUE, "
                + CURP + " TEXT UNIQUE, "
                + RUTA_FOTO + " TEXT, "
                + ESTATUS + " TEXT NOT NULL DEFAULT 'En Diagnóstico', "
                + FECHA_REGISTRO + " TEXT)";

        private TablaUsuarios() { }
    }

    /** Resultados de los tests de cada usuario. */
    public static final class TablaEvaluaciones {
        public static final String TABLA = "eevaluacion";
        public static final String ID = "id_evaluacion";
        public static final String ID_USUARIO = "id_usuario";
        public static final String TIPO = "tipo_evaluacion";
        public static final String CALIFICACION = "calificacion";
        public static final String ESTADO = "estado_aprobacion";
        public static final String INTENTOS = "intentos_acumulados";
        /** Temas débiles separados por coma, por ejemplo "E-T2,E-T4". */
        public static final String TEMAS_DEBILES = "temas_debiles";

        static final String CREAR = "CREATE TABLE " + TABLA + " ("
                + ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + ID_USUARIO + " INTEGER NOT NULL REFERENCES " + TablaUsuarios.TABLA + "(" + TablaUsuarios.ID + ") ON DELETE CASCADE, "
                + TIPO + " INTEGER NOT NULL REFERENCES " + TablaTiposEvaluacion.TABLA + "(" + TablaTiposEvaluacion.ID + "), "
                + CALIFICACION + " REAL NOT NULL DEFAULT 0, "
                + ESTADO + " TEXT NOT NULL DEFAULT 'Pendiente', "
                + INTENTOS + " INTEGER NOT NULL DEFAULT 0, "
                + TEMAS_DEBILES + " TEXT)";

        private TablaEvaluaciones() { }
    }

    /** Guías de estudio de cada oficio. */
    public static final class TablaGuias {
        public static final String TABLA = "ctutorial";
        public static final String ID = "id_tutorial";
        public static final String ID_TIPO = "id_tipo_evaluacion";
        public static final String ID_OFICIO = "id_oficio";
        public static final String CODIGO = "codigo";
        public static final String CODIGO_TEMA = "codigo_tema";
        public static final String TEMA = "tema";
        public static final String TITULO = "titulo";
        public static final String CONTENIDO = "contenido_multimedia";
        public static final String INFOGRAFIA = "infografia_sugerida";

        static final String CREAR = "CREATE TABLE " + TABLA + " ("
                + ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + ID_TIPO + " INTEGER NOT NULL REFERENCES " + TablaTiposEvaluacion.TABLA + "(" + TablaTiposEvaluacion.ID + "), "
                + ID_OFICIO + " INTEGER NOT NULL REFERENCES " + TablaOficios.TABLA + "(" + TablaOficios.ID + "), "
                + CODIGO + " TEXT NOT NULL, "
                + CODIGO_TEMA + " TEXT NOT NULL, "
                + TEMA + " TEXT NOT NULL, "
                + TITULO + " TEXT NOT NULL, "
                + CONTENIDO + " TEXT NOT NULL, "
                + INFOGRAFIA + " TEXT, "
                + "UNIQUE (" + ID_OFICIO + ", " + CODIGO + "))";

        private TablaGuias() { }
    }

    /** Pre-Constancias emitidas. */
    public static final class TablaConstancias {
        public static final String TABLA = "mpre_constancia";
        public static final String ID = "id_constancia";
        public static final String ID_EVALUACION = "id_evaluacion";
        public static final String ID_USUARIO = "id_usuario";
        public static final String CODIGO = "codigo";
        public static final String FECHA_EMISION = "fecha_emision";
        public static final String FECHA_VENCIMIENTO = "fecha_vencimiento";
        public static final String FIRMA = "firma_digital";

        static final String CREAR = "CREATE TABLE " + TABLA + " ("
                + ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + ID_EVALUACION + " INTEGER NOT NULL REFERENCES " + TablaEvaluaciones.TABLA + "(" + TablaEvaluaciones.ID + ") ON DELETE CASCADE, "
                + ID_USUARIO + " INTEGER NOT NULL REFERENCES " + TablaUsuarios.TABLA + "(" + TablaUsuarios.ID + ") ON DELETE CASCADE, "
                + CODIGO + " TEXT NOT NULL UNIQUE, "
                + FECHA_EMISION + " TEXT NOT NULL, "
                + FECHA_VENCIMIENTO + " TEXT NOT NULL, "
                + FIRMA + " TEXT NOT NULL)";

        private TablaConstancias() { }
    }
}
