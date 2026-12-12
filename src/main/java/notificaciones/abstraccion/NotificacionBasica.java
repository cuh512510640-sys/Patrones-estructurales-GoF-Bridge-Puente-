package notificaciones.abstraccion;

import notificaciones.implementacion.CanalSalida;

/** ABSTRACCIÓN REFINADA: aviso informativo, sin prisa. */
public class NotificacionBasica extends Notificacion {

    public NotificacionBasica(CanalSalida canal) {
        super(canal);
    }

    @Override
    public String obtenerTipo() {
        return "Básica";
    }

    @Override
    protected String construirAsunto(String evento) {
        return "Aviso de soporte técnico";
    }

    @Override
    protected String construirCuerpo(String evento) {
        return evento + ".";
    }
}
