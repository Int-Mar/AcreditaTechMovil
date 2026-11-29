package com.hygeonix.AcreditaTech.modelo;

public class Usuario {

    private int idUsuario;
    private int idTipoUsuario;
    private String nombre;
    private String correo;
    private String contrasena;
    private String telefono;
    private String curp;
    private String rutaFoto;
    private String estatus;
    private String fechaRegistro;
    private int idAlcaldia;
    private String nombreAlcaldia;
    private int idOficio;
    private String nombreOficio;

    // Crea un objeto vacío, sin datos, para llenarlo después.
    public Usuario() { }

    // Crea un usuario con sus datos principales: tipo, nombre, correo, contraseña, teléfono, CURP, alcaldía,
    // oficio, estatus y fecha de registro.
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

    // Hace una copia del usuario con todos sus datos menos la contraseña, para poder mostrarla o mandarla sin
    // riesgo.
    public Usuario copiaSinContrasena() {
        Usuario copia = new Usuario(idTipoUsuario, nombre, correo, null, telefono, curp,
                idAlcaldia, idOficio, estatus, fechaRegistro);
        copia.setIdUsuario(idUsuario);
        copia.setRutaFoto(rutaFoto);
        copia.setNombreAlcaldia(nombreAlcaldia);
        copia.setNombreOficio(nombreOficio);
        return copia;
    }

    // Regresa y cambia el número del usuario.
    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    // Regresa y cambia el tipo de usuario, trabajador o administrador.
    public int getIdTipoUsuario() { return idTipoUsuario; }
    public void setIdTipoUsuario(int idTipoUsuario) { this.idTipoUsuario = idTipoUsuario; }

    // Regresa y cambia el nombre.
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    // Regresa y cambia el correo.
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    // Regresa y cambia la contraseña protegida.
    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }

    // Regresa y cambia el teléfono.
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    // Regresa y cambia la CURP.
    public String getCurp() { return curp; }
    public void setCurp(String curp) { this.curp = curp; }

    // Regresa y cambia dónde está guardada su foto.
    public String getRutaFoto() { return rutaFoto; }
    public void setRutaFoto(String rutaFoto) { this.rutaFoto = rutaFoto; }

    // Regresa y cambia su estatus.
    public String getEstatus() { return estatus; }
    public void setEstatus(String estatus) { this.estatus = estatus; }

    // Regresa y cambia la fecha en que se registró.
    public String getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(String fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    // Regresa y cambia el número de su alcaldía.
    public int getIdAlcaldia() { return idAlcaldia; }
    public void setIdAlcaldia(int idAlcaldia) { this.idAlcaldia = idAlcaldia; }

    // Regresa y cambia el nombre de su alcaldía.
    public String getNombreAlcaldia() { return nombreAlcaldia; }
    public void setNombreAlcaldia(String nombreAlcaldia) { this.nombreAlcaldia = nombreAlcaldia; }

    // Regresa y cambia el número de su oficio.
    public int getIdOficio() { return idOficio; }
    public void setIdOficio(int idOficio) { this.idOficio = idOficio; }

    // Regresa y cambia el nombre de su oficio.
    public String getNombreOficio() { return nombreOficio; }
    public void setNombreOficio(String nombreOficio) { this.nombreOficio = nombreOficio; }
}
