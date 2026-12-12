package notificaciones.abstraccion;

import notificaciones.implementacion.CanalSalida;

/** ABSTRACCIÓN REFINADA: alerta que exige atención inmediata. */
public class NotificacionUrgente extends Notificacion {

    private static final int HORAS_RESPUESTA = 4;

    public NotificacionUrgente(CanalSalida canal) {
        super(canal);
    }

    @Override
    public String obtenerTipo() {
        return "Urgente";
    }

    @Override
    protected String construirAsunto(String evento) {
        return "⚠ URGENTE - atender de inmediato";
    }

    @Override
    protected String construirCuerpo(String evento) {
        return evento.toUpperCase() + ". Responder en máximo " + HORAS_RESPUESTA + " h.";
    }
}
