package notificaciones.implementacion;

/** IMPLEMENTADOR CONCRETO: envía la notificación por correo institucional. */
public class CanalCorreo implements CanalSalida {

    @Override
    public String obtenerNombre() {
        return "Correo";
    }

    @Override
    public String entregar(String destinatario, String asunto, String cuerpo) {
        return "      Para:    " + destinatario + "@cuh.edu.mx\n"
             + "      Asunto:  " + asunto + "\n"
             + "      Mensaje: " + cuerpo;
    }
}
