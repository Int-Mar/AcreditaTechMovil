package com.hygeonix.AcreditaTech.modelo;

/** Una guía de estudio (tabla ctutorial del backend). */
public class Guia {
    public int id_tutorial;
    /** Oficio al que pertenece (GuiaServicio solo regresa las del oficio del usuario). */
    public int id_oficio;
    /** 1 = técnica, 2 = salud ocupacional. */
    public int id_tipo_evaluacion;
    public String codigo;
    public String codigo_tema;
    public String tema;
    public String titulo;
    /** Texto de la guía. */
    public String contenido_multimedia;
    public String infografia_sugerida;

    public Guia() { }

    public Guia(int id_tutorial, int id_oficio, int id_tipo_evaluacion, String codigo,
                String codigo_tema, String tema, String titulo,
                String contenido_multimedia, String infografia_sugerida) {
        this.id_tutorial = id_tutorial;
        this.id_oficio = id_oficio;
        this.id_tipo_evaluacion = id_tipo_evaluacion;
        this.codigo = codigo;
        this.codigo_tema = codigo_tema;
        this.tema = tema;
        this.titulo = titulo;
        this.contenido_multimedia = contenido_multimedia;
        this.infografia_sugerida = infografia_sugerida;
    }
}
