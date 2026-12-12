package notificaciones.implementacion;

/**
 * IMPLEMENTADOR (interfaz de implementación del Bridge).
 *
 * Define las operaciones de bajo nivel: CÓMO se entrega un mensaje.
 * No sabe nada de tipos de notificación (básica, urgente...).
 */
public interface CanalSalida {

    /** Nombre del canal, para mostrarlo en pantalla. */
    String obtenerNombre();

    /**
     * Entrega el mensaje por este canal.
     *
     * @return comprobante de entrega (lo que "salió" por el canal)
     */
    String entregar(String destinatario, String asunto, String cuerpo);
}
