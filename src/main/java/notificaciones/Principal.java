package notificaciones;

import notificaciones.abstraccion.Notificacion;
import notificaciones.abstraccion.NotificacionBasica;
import notificaciones.abstraccion.NotificacionUrgente;
import notificaciones.implementacion.CanalConsola;
import notificaciones.implementacion.CanalCorreo;
import notificaciones.implementacion.CanalSMS;
import notificaciones.implementacion.CanalSalida;

import java.util.List;
import java.util.function.Function;

/**
 * Punto de entrada. Combina cada tipo de notificación con cada canal
 * SIN una clase por pareja: la combinación se arma al crear el objeto.
 */
public class Principal {

    public static void main(String[] args) {
        System.out.println("=== Sistema de notificaciones de soporte técnico - Patrón Bridge ===\n");

        // [1] Las 4 combinaciones pedidas, una por una
        System.out.println("[1] Cuatro combinaciones independientes (2 tipos × 2 canales)");
        CanalSalida correo = new CanalCorreo();
        CanalSalida consola = new CanalConsola();

        enviar(new NotificacionBasica(correo),   "laura.mendez", "Tu solicitud SW-0001 fue resuelta");
        enviar(new NotificacionBasica(consola),  "tecnico.guardia", "Se registró la solicitud HW-0010 en LAB-2");
        enviar(new NotificacionUrgente(correo),  "coordinacion", "Sin internet en todo el LAB-5");
        enviar(new NotificacionUrgente(consola), "tecnico.guardia", "El servidor del LAB-1 no responde");

        // [2] Agregar un canal nuevo: 1 clase nueva → funciona con TODOS los tipos
        System.out.println("[2] Se agrega CanalSMS (1 clase nueva) y funciona con los 2 tipos sin modificarlos");
        CanalSalida sms = new CanalSMS();
        enviar(new NotificacionBasica(sms),  "carlos.ruiz", "Tu equipo LAB-1/PC-07 ya está listo");
        enviar(new NotificacionUrgente(sms), "ana.torres", "Corto eléctrico reportado en la mesa 3 del LAB-6, desconectar los equipos y evacuar el área hasta que llegue mantenimiento y avisar a protección civil del campus");

        // [3] Todas las combinaciones generadas con un ciclo: ninguna clase "BasicaCorreo", "UrgenteSMS"...
        System.out.println("[3] Matriz completa de combinaciones (armadas en tiempo de ejecución)");
        List<Function<CanalSalida, Notificacion>> tipos = List.of(NotificacionBasica::new, NotificacionUrgente::new);
        List<CanalSalida> canales = List.of(correo, consola, sms);
        int combinaciones = 0;
        for (Function<CanalSalida, Notificacion> crearTipo : tipos) {
            for (CanalSalida canal : canales) {
                Notificacion notificacion = crearTipo.apply(canal);
                combinaciones++;
                System.out.printf("    %d) %-7s + %-7s → %s%n", combinaciones,
                        notificacion.obtenerTipo(), notificacion.obtenerNombreCanal(),
                        notificacion.getClass().getSimpleName() + "(" + canal.getClass().getSimpleName() + ")");
            }
        }
        int clases = tipos.size() + canales.size();
        System.out.println("    Clases concretas usadas: " + tipos.size() + " notificaciones + " + canales.size()
                + " canales = " + clases);
        System.out.println("    Combinaciones posibles:  " + tipos.size() + " × " + canales.size() + " = " + combinaciones);
        System.out.println("    Sin Bridge (herencia) se necesitaría una clase por pareja: " + combinaciones
                + " clases, y con 5 tipos × 5 canales serían 25 (con Bridge: 10).\n");

        // [4] Validaciones
        System.out.println("[4] Entradas inválidas");
        try {
            new NotificacionUrgente(null);
        } catch (IllegalArgumentException e) {
            System.out.println("    ✘ " + e.getMessage());
        }
        try {
            new NotificacionBasica(correo).enviar("  ", "Prueba");
        } catch (IllegalArgumentException e) {
            System.out.println("    ✘ " + e.getMessage());
        }
    }

    private static void enviar(Notificacion notificacion, String destinatario, String evento) {
        System.out.println("  ▶ " + notificacion.obtenerTipo() + " por " + notificacion.obtenerNombreCanal() + ":");
        System.out.println(notificacion.enviar(destinatario, evento));
        System.out.println();
    }
}
