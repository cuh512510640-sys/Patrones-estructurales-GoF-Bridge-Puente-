package notificaciones.abstraccion;

import notificaciones.implementacion.CanalSalida;

/**
 * ABSTRACCIÓN del Bridge.
 *
 * Define QUÉ se notifica y con qué formato. Mantiene una REFERENCIA al
 * implementador ({@link CanalSalida}) y le DELEGA la entrega (composición,
 * no herencia). Ese campo es el "puente".
 */
public abstract class Notificacion {

    /** El puente: referencia a la implementación. */
    protected final CanalSalida canal;

    protected Notificacion(CanalSalida canal) {
        if (canal == null) {
            throw new IllegalArgumentException("La notificación necesita un canal de salida");
        }
        this.canal = canal;
    }

    /**
     * Operación de alto nivel. Cada variante arma el asunto y el cuerpo a su manera
     * y luego delega la entrega en el canal.
     */
    public final String enviar(String destinatario, String evento) {
        if (destinatario == null || destinatario.isBlank()) {
            throw new IllegalArgumentException("El destinatario es obligatorio");
        }
        return canal.entregar(destinatario, construirAsunto(evento), construirCuerpo(evento));
    }

    /** Nombre del tipo de notificación. */
    public abstract String obtenerTipo();

    protected abstract String construirAsunto(String evento);

    protected abstract String construirCuerpo(String evento);

    public String obtenerNombreCanal() {
        return canal.obtenerNombre();
    }
}
