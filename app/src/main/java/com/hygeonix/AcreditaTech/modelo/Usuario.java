package com.hygeonix.AcreditaTech.modelo;

/**
 * Un usuario (tabla musuario del backend). Los datos viven en memoria
 * (servicio/DatosPrueba): al cerrar la app se pierden los cambios.
 *
 * PerfilServicio.verPerfil regresa una copia SIN la contraseña, igual que el
 * SELECT del backend, que nunca la mandaba.
 */
public class Usuario {
    public int id_usuario;
    /** 1 = trabajador, 2 = administrador (ver servicio/Reglas). */
    public int id_tipo_usuario;
    public String nombre;
    public String correo;
    /** Contraseña cifrada ("sal:hash"), nunca en texto plano. Ver servicio/Cifrado. */
    public String contrasena;
    public String telefono;
    public String curp;
    /** Nombre del archivo de la foto ("foto-5.jpg"), o null si no tiene. */
    public String foto_url;
    /** La foto misma (JPG o PNG). Solo en memoria, no se guarda en el teléfono. */
    public byte[] foto;
    /** "En Diagnóstico", "Preparación Completada" o "Vencida". */
    public String estatus;
    public String fecha_registro;
    public int id_alcaldia;
    public String nombre_alcaldia;
    public int id_oficio;
    public String nombre_oficio;

    /** Copia para mostrar en pantalla: todo menos la contraseña. */
    public Usuario copiaSinContrasena() {
        Usuario c = new Usuario();
        c.id_usuario = id_usuario;
        c.id_tipo_usuario = id_tipo_usuario;
        c.nombre = nombre;
        c.correo = correo;
        c.telefono = telefono;
        c.curp = curp;
        c.foto_url = foto_url;
        c.foto = foto;
        c.estatus = estatus;
        c.fecha_registro = fecha_registro;
        c.id_alcaldia = id_alcaldia;
        c.nombre_alcaldia = nombre_alcaldia;
        c.id_oficio = id_oficio;
        c.nombre_oficio = nombre_oficio;
        return c;
    }
}
