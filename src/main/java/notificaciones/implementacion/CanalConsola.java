package notificaciones.implementacion;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** IMPLEMENTADOR CONCRETO: muestra la notificación en la consola del técnico de guardia. */
public class CanalConsola implements CanalSalida {

    @Override
    public String obtenerNombre() {
        return "Consola";
    }

    @Override
    public String entregar(String destinatario, String asunto, String cuerpo) {
        String hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        return "      [" + hora + "] @" + destinatario + " | " + asunto + " | " + cuerpo;
    }
}
