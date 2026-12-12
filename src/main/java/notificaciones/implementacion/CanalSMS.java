package notificaciones.implementacion;

/**
 * IMPLEMENTADOR CONCRETO agregado después: SMS de máximo 160 caracteres.
 * Se agregó SIN tocar ninguna clase de notificación.
 */
public class CanalSMS implements CanalSalida {

    private static final int MAXIMO_CARACTERES = 160;

    @Override
    public String obtenerNombre() {
        return "SMS";
    }

    @Override
    public String entregar(String destinatario, String asunto, String cuerpo) {
        String texto = asunto + ": " + cuerpo;
        if (texto.length() > MAXIMO_CARACTERES) {
            texto = texto.substring(0, MAXIMO_CARACTERES - 3) + "...";
        }
        return "      SMS a " + destinatario + " (" + texto.length() + " car.): " + texto;
    }
}
