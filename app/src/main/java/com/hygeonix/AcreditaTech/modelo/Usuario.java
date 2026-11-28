package com.hygeonix.AcreditaTech.modelo;

/**
 * Un usuario (tabla musuario). Se guarda en SQLite (database/UsuarioDao).
 *
 * PerfilServicio.verPerfil regresa una copia SIN la contraseña, igual que el
 * SELECT del backend, que nunca la mandaba.
 */
public class Usuario {

    private int idUsuario;
    /** 1 = trabajador, 2 = administrador (ver servicio/Reglas). */
    private int idTipoUsuario;
    private String nombre;
    private String correo;
    /** Contraseña cifrada ("sal:hash"), nunca en texto plano. Ver servicio/Cifrado. */
    private String contrasena;
    private String telefono;
    private String curp;
    /** Ruta de la foto en la memoria interna de la app (files/fotos/...), o null si no tiene. */
    private String rutaFoto;
    /** "En Diagnóstico", "Preparación Completada" o "Vencida". */
    private String estatus;
    /** Fecha "aaaa-mm-dd". */
    private String fechaRegistro;
    private int idAlcaldia;
    private String nombreAlcaldia;
    private int idOficio;
    private String nombreOficio;

    public Usuario() { }

    public Usuario(int idTipoUsuario, String nombre, String correo, String contrasena,
                   String telefono, String curp, int idAlcaldia, int idOficio,
                   String estatus, String fechaRegistro) {
        this.idTipoUsuario = idTipoUsuario;
        this.nombre = nombre;
        this.correo = correo;
        this.contrasena = contrasena;
        this.telefono = telefono;
        this.curp = curp;
        this.idAlcaldia = idAlcaldia;
        this.idOficio = idOficio;
        this.estatus = estatus;
        this.fechaRegistro = fechaRegistro;
    }

    /** Copia para mostrar en pantalla: todo menos la contraseña. */
    public Usuario copiaSinContrasena() {
        Usuario copia = new Usuario(idTipoUsuario, nombre, correo, null, telefono, curp,
                idAlcaldia, idOficio, estatus, fechaRegistro);
        copia.setIdUsuario(idUsuario);
        copia.setRutaFoto(rutaFoto);
        copia.setNombreAlcaldia(nombreAlcaldia);
        copia.setNombreOficio(nombreOficio);
        return copia;
    }

    // ── Getters y setters ──────────────────────────────────────────────────

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public int getIdTipoUsuario() { return idTipoUsuario; }
    public void setIdTipoUsuario(int idTipoUsuario) { this.idTipoUsuario = idTipoUsuario; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getCurp() { return curp; }
    public void setCurp(String curp) { this.curp = curp; }

    public String getRutaFoto() { return rutaFoto; }
    public void setRutaFoto(String rutaFoto) { this.rutaFoto = rutaFoto; }

    public String getEstatus() { return estatus; }
    public void setEstatus(String estatus) { this.estatus = estatus; }

    public String getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(String fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public int getIdAlcaldia() { return idAlcaldia; }
    public void setIdAlcaldia(int idAlcaldia) { this.idAlcaldia = idAlcaldia; }

    public String getNombreAlcaldia() { return nombreAlcaldia; }
    public void setNombreAlcaldia(String nombreAlcaldia) { this.nombreAlcaldia = nombreAlcaldia; }

    public int getIdOficio() { return idOficio; }
    public void setIdOficio(int idOficio) { this.idOficio = idOficio; }

    public String getNombreOficio() { return nombreOficio; }
    public void setNombreOficio(String nombreOficio) { this.nombreOficio = nombreOficio; }
}
