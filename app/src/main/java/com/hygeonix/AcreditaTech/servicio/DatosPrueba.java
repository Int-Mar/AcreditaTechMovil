package com.hygeonix.AcreditaTech.servicio;

import com.hygeonix.AcreditaTech.modelo.Catalogo;
import com.hygeonix.AcreditaTech.modelo.Evaluacion;
import com.hygeonix.AcreditaTech.modelo.Guia;
import com.hygeonix.AcreditaTech.modelo.PreConstancia;
import com.hygeonix.AcreditaTech.modelo.Usuario;

import java.util.ArrayList;
import java.util.List;

/**
 * "Base de datos" en memoria con datos de prueba. Toma el lugar de las tablas de
 * PostgreSQL del backend (musuario, calcaldia, coficio, eevaluacion, ctutorial,
 * mpre_constancia).
 *
 * NO se guarda nada en el teléfono: al cerrar la app todo vuelve a como está aquí.
 * (Guardar con SQLite será otra tarea.)
 *
 * Cuentas de prueba (correo / contraseña):
 *   juan.perez@gmail.com    / Plomero#2026  → aprobó los dos tests, puede generar su Pre-Constancia
 *   maria.lopez@outlook.com / Electrica#26  → reprobó la técnica, le falta salud (tiene guías de refuerzo)
 *   carlos.ruiz@hotmail.com / Carpinter#1   → su Pre-Constancia ya venció
 *   admin@gmail.com         / Admin#2026    → administrador (la app no lo deja entrar)
 */
public final class DatosPrueba {

    public static final List<Catalogo> ALCALDIAS = new ArrayList<>();
    public static final List<Catalogo> OFICIOS = new ArrayList<>();
    public static final List<Usuario> USUARIOS = new ArrayList<>();
    public static final List<Evaluacion> EVALUACIONES = new ArrayList<>();
    public static final List<Guia> GUIAS = new ArrayList<>();
    public static final List<PreConstancia> CONSTANCIAS = new ArrayList<>();

    /** Siguiente id libre para usuarios y constancias (como SERIAL en PostgreSQL). */
    static int siguienteIdUsuario = 1;
    static int siguienteIdConstancia = 1;

    static {
        cargar();
    }

    private DatosPrueba() { }

    private static void cargar() {
        // ── Catálogos ──────────────────────────────────────────────────────
        ALCALDIAS.add(new Catalogo(1, "Azcapotzalco"));
        ALCALDIAS.add(new Catalogo(2, "Miguel Hidalgo"));

        OFICIOS.add(new Catalogo(1, "Plomería"));
        OFICIOS.add(new Catalogo(2, "Electricidad"));
        OFICIOS.add(new Catalogo(3, "Carpintería"));

        // ── Usuarios ───────────────────────────────────────────────────────
        Usuario juan = usuario(Reglas.ROL_TRABAJADOR, "Juan Pérez García", "juan.perez@gmail.com",
                "Plomero#2026", "5512345678", "PEGJ900515HDFRRN09", 1, 1,
                Reglas.ESTATUS_COMPLETADO, "2026-09-02");
        Usuario maria = usuario(Reglas.ROL_TRABAJADOR, "María López Hernández", "maria.lopez@outlook.com",
                "Electrica#26", "5598765432", "LOHM950320MDFPRR05", 2, 2,
                Reglas.ESTATUS_EN_PROCESO, "2026-10-14");
        Usuario carlos = usuario(Reglas.ROL_TRABAJADOR, "Carlos Ruiz Mendoza", "carlos.ruiz@hotmail.com",
                "Carpinter#1", "5511223344", "RUMC880101HDFZNR03", 1, 3,
                Reglas.ESTATUS_VENCIDA, "2025-09-20");
        usuario(Reglas.ROL_ADMINISTRADOR, "Admin AcreditaTech", "admin@gmail.com",
                "Admin#2026", "5500000000", "AAAA000101HDFBCD01", 1, 1,
                Reglas.ESTATUS_EN_PROCESO, "2025-08-01");

        // ── Evaluaciones (los tests se presentan en la web) ────────────────
        EVALUACIONES.add(new Evaluacion(1, juan.id_usuario, Reglas.TIPO_TECNICA, 78, Reglas.APROBADO, 1));
        EVALUACIONES.add(new Evaluacion(2, juan.id_usuario, Reglas.TIPO_SALUD, 85, Reglas.APTO, 1));

        Evaluacion tecnicaMaria = new Evaluacion(3, maria.id_usuario, Reglas.TIPO_TECNICA, 40, "No Aprobado", 2);
        tecnicaMaria.temas_debiles.add("E-T2");
        EVALUACIONES.add(tecnicaMaria);
        // María todavía no presenta el test de salud: no tiene registro (sale "Pendiente")

        EVALUACIONES.add(new Evaluacion(4, carlos.id_usuario, Reglas.TIPO_TECNICA, 70, Reglas.APROBADO, 1));
        EVALUACIONES.add(new Evaluacion(5, carlos.id_usuario, Reglas.TIPO_SALUD, 90, Reglas.APTO, 1));

        // ── Pre-Constancias ────────────────────────────────────────────────
        PreConstancia vencida = new PreConstancia();
        vencida.id_constancia = siguienteIdConstancia++;
        vencida.id_evaluacion = 4;
        vencida.id_usuario = carlos.id_usuario;
        vencida.codigo = "ACR-5F3A9C21";
        vencida.fecha_emision = "2025-10-01";
        vencida.fecha_vencimiento = "2026-10-01";
        vencida.firma_digital = Cifrado.firmar(vencida.codigo + "|" + carlos.id_usuario + "|" + vencida.fecha_emision);
        CONSTANCIAS.add(vencida);

        // ── Guías de estudio ───────────────────────────────────────────────
        int t = Reglas.TIPO_TECNICA;
        int s = Reglas.TIPO_SALUD;

        // Plomería (1)
        GUIAS.add(new Guia(1, 1, t, "PLO-T1", "P-T1", "Detección de fugas",
                "Cómo encontrar una fuga en la instalación",
                "1. Cierra todas las llaves de la casa.\n2. Revisa el medidor: si la aguja se mueve, hay fuga.\n3. Revisa uniones, codos y conexiones de tinacos y calentadores.\n4. Las manchas de humedad en muros indican fuga en tubería oculta.",
                "Diagrama del recorrido del agua desde el medidor"));
        GUIAS.add(new Guia(2, 1, t, "PLO-T2", "P-T2", "Unión de tubería de cobre",
                "Soldadura de tubería de cobre paso a paso",
                "1. Corta el tubo a escuadra y quita la rebaba.\n2. Lija el tubo y el interior de la conexión.\n3. Aplica pasta fundente en ambos.\n4. Calienta la conexión, no la soldadura, y deja que corra por capilaridad.\n5. Limpia el exceso de pasta al terminar.",
                "Secuencia de fotos de una unión bien soldada"));
        GUIAS.add(new Guia(3, 1, s, "PLO-S1", "P-S1", "Postura y cargas",
                "Cuidado de la espalda al cargar material",
                "Dobla las rodillas, no la espalda. Mantén la carga pegada al cuerpo. Pide ayuda para piezas de más de 25 kg y usa faja solo como apoyo.",
                "Ilustración de la postura correcta para levantar peso"));

        // Electricidad (2)
        GUIAS.add(new Guia(4, 2, t, "ELE-T1", "E-T1", "Ley de Ohm",
                "Voltaje, corriente y resistencia",
                "V = I × R. Si conoces dos valores puedes calcular el tercero. Ejemplo: un foco de 60 W a 127 V consume cerca de 0.47 A.",
                "Triángulo de la Ley de Ohm"));
        GUIAS.add(new Guia(5, 2, t, "ELE-T2", "E-T2", "Calibre de conductores",
                "Cómo elegir el calibre del cable",
                "El calibre depende de la corriente del circuito. Para contactos de uso general se usa calibre 12 AWG con pastilla de 20 A; para alumbrado, 14 AWG con pastilla de 15 A. Nunca pongas una pastilla mayor a lo que soporta el cable.",
                "Tabla de calibres AWG y su corriente máxima"));
        GUIAS.add(new Guia(6, 2, s, "ELE-S1", "E-S1", "EPP eléctrico",
                "Equipo de protección personal para electricistas",
                "Usa guantes dieléctricos, calzado con suela aislante y lentes de seguridad. Antes de trabajar baja la pastilla y comprueba con un probador que no haya voltaje.",
                "Checklist del equipo de protección"));

        // Carpintería (3)
        GUIAS.add(new Guia(7, 3, t, "CAR-T1", "C-T1", "Tipos de madera",
                "Maderas duras y blandas",
                "Las maderas duras (encino, caoba) son resistentes y se usan en muebles finos. Las blandas (pino, cedro) son fáciles de trabajar y más económicas.",
                "Comparativa de vetas de madera"));
        GUIAS.add(new Guia(8, 3, s, "CAR-S1", "C-S1", "Uso seguro de sierras",
                "Prevención de cortes con herramienta eléctrica",
                "Usa siempre la guarda de la sierra, lentes y protección auditiva. Nunca retires la pieza con la hoja en movimiento y usa empujadores para piezas pequeñas.",
                "Señalización de zonas de peligro de la sierra de mesa"));
    }

    private static Usuario usuario(int rol, String nombre, String correo, String contrasena,
                                   String telefono, String curp, int idAlcaldia, int idOficio,
                                   String estatus, String fechaRegistro) {
        Usuario u = new Usuario();
        u.id_usuario = siguienteIdUsuario++;
        u.id_tipo_usuario = rol;
        u.nombre = nombre;
        u.correo = correo;
        u.contrasena = Cifrado.cifrar(contrasena);
        u.telefono = telefono;
        u.curp = curp;
        u.id_alcaldia = idAlcaldia;
        u.nombre_alcaldia = nombreDe(ALCALDIAS, idAlcaldia);
        u.id_oficio = idOficio;
        u.nombre_oficio = nombreDe(OFICIOS, idOficio);
        u.estatus = estatus;
        u.fecha_registro = fechaRegistro;
        USUARIOS.add(u);
        return u;
    }

    // ── Consultas (como las funciones de modelos/*.js del backend) ─────────

    public static String nombreDe(List<Catalogo> catalogo, int id) {
        for (Catalogo c : catalogo) if (c.id == id) return c.nombre;
        return null;
    }

    public static Usuario buscarUsuario(int idUsuario) {
        for (Usuario u : USUARIOS) if (u.id_usuario == idUsuario) return u;
        return null;
    }

    public static Usuario buscarPorCorreo(String correo) {
        for (Usuario u : USUARIOS) if (u.correo.equalsIgnoreCase(correo)) return u;
        return null;
    }

    public static Usuario buscarPorTelefono(String telefono) {
        for (Usuario u : USUARIOS) if (u.telefono.equals(telefono)) return u;
        return null;
    }

    public static Usuario buscarPorCurp(String curp) {
        for (Usuario u : USUARIOS) if (u.curp.equalsIgnoreCase(curp)) return u;
        return null;
    }

    /** Teléfono que ya tiene OTRO usuario (para validar al editar el perfil). */
    public static Usuario buscarTelefonoDeOtro(String telefono, int idUsuario) {
        for (Usuario u : USUARIOS) {
            if (u.telefono.equals(telefono) && u.id_usuario != idUsuario) return u;
        }
        return null;
    }

    /** Evaluaciones del usuario, la más reciente primero (ORDER BY id_evaluacion DESC). */
    public static List<Evaluacion> evaluacionesDe(int idUsuario) {
        List<Evaluacion> lista = new ArrayList<>();
        for (int i = EVALUACIONES.size() - 1; i >= 0; i--) {
            Evaluacion e = EVALUACIONES.get(i);
            if (e.id_usuario == idUsuario) lista.add(e);
        }
        return lista;
    }

    /** Última Pre-Constancia del usuario, o null si no tiene. */
    public static PreConstancia constanciaDe(int idUsuario) {
        for (int i = CONSTANCIAS.size() - 1; i >= 0; i--) {
            PreConstancia c = CONSTANCIAS.get(i);
            if (c.id_usuario == idUsuario) return c;
        }
        return null;
    }
}
