# Flujo agéntico — Bridge

Este documento describe el flujo de trabajo asistido por inteligencia artificial que se usó para construir el caso de uso y la validación humana que hizo el equipo.

## 1. Objetivo

Construir, con apoyo de un agente de IA, un **sistema de notificaciones** en Java que aplique el patrón **Bridge**: combinar tipos de notificación (básica y urgente) con canales de salida (correo y consola), separando la abstracción de la implementación para que ambas varíen sin crear una clase por cada combinación.

## 2. Entradas

| Entrada | Descripción |
|---|---|
| Instrucciones de la actividad | Caso de uso, criterios de aceptación y entregables publicados en Classroom |
| SRS v0.1 del proyecto personal | Sistema de soporte técnico: avisos a usuarios y técnicos sobre las solicitudes |
| Infografía de referencia | Material adjunto por el docente sobre Bridge |
| Proyectos anteriores de patrones | Mismas convenciones de estructura, README, UML y documentación |
| Convenciones del equipo | Nombres, variables y mensajes en español; código organizado en carpetas; Java 17 |

## 3. Agentes y herramientas utilizadas

| Herramienta | Uso en el flujo |
|---|---|
| **Claude (asistente de IA, modo agente)** | Diseño de las dos jerarquías y del puente, generación de código, diagramas, infografía, documentación y publicación en GitHub |
| **OpenJDK 21 (javac / java)** | Compilación y ejecución del programa |
| **Graphviz** | Generación del diagrama de clases en SVG |
| **Matplotlib (Python)** | Generación del diagrama de secuencia en SVG y de la infografía PNG |
| **Git / GitHub** | Control de versiones y publicación del repositorio |

## 4. Pasos del flujo

```
[Instrucciones] → 1. Análisis → 2. Diseño de las dos jerarquías → 3. Código → 4. Ejecución → 5. UML (SVG) → 6. Infografía y documentación → 7. Revisión humana → 8. Publicación
```

1. **Análisis del problema.** Se identificaron las dos dimensiones que cambian: el **tipo** de notificación (qué y con qué formato) y el **canal** (cómo se entrega). Se ubicó el caso en el sistema de soporte técnico del proyecto personal.
2. **Diseño de las dos jerarquías.** El agente propuso:
   - Una **abstracción** `Notificacion` con el campo `canal` (el puente) y el método `enviar()`, que delega en `canal.entregar(...)`.
   - Dos **abstracciones refinadas**: básica y urgente.
   - Un **implementador** `CanalSalida` con tres canales concretos: correo, consola y SMS. SMS se agregó para demostrar que un canal nuevo no obliga a cambiar las notificaciones.
3. **Generación del código.** El agente escribió las clases en las carpetas `abstraccion` e `implementacion` y el `Principal`, que arma las combinaciones en tiempo de ejecución.
4. **Ejecución y demostración.** Se compiló con `javac` y se ejecutó `Principal`. La salida muestra las 4 combinaciones pedidas, el canal SMS agregado, la matriz completa de 6 combinaciones con 5 clases y las validaciones. Se alargó el texto del SMS urgente para que se viera el recorte a 160 caracteres.
5. **Diagramas UML en SVG.** El agente generó `diagrama_clases.svg`, con las dos jerarquías agrupadas y el puente resaltado, y `diagrama_secuencia.svg`, con la delegación en dos combinaciones y las otras dos resumidas.
6. **Infografía y documentación.** El agente elaboró `infografia_patron.png` y redactó el `README.md`, con los roles, la tabla de herencia contra Bridge y el costo de la separación en un sistema simple, y este documento.
7. **Revisión humana** (ver sección 6).
8. **Publicación.** Se hizo commit y se subió al repositorio de GitHub; la URL se entregó en Classroom.

## 5. Archivos generados

| Archivo | Contenido |
|---|---|
| `src/main/java/notificaciones/abstraccion/Notificacion.java` | Abstracción con el puente |
| `src/main/java/notificaciones/abstraccion/NotificacionBasica.java` | Abstracción refinada |
| `src/main/java/notificaciones/abstraccion/NotificacionUrgente.java` | Abstracción refinada |
| `src/main/java/notificaciones/implementacion/CanalSalida.java` | Implementador (interfaz) |
| `src/main/java/notificaciones/implementacion/CanalCorreo.java`, `CanalConsola.java`, `CanalSMS.java` | Implementadores concretos |
| `src/main/java/notificaciones/Principal.java` | Demostración ejecutable |
| `pom.xml` | Configuración Maven opcional |
| `README.md` | Documentación principal |
| `docs/uml/diagrama_clases.svg` | Diagrama de clases |
| `docs/uml/diagrama_secuencia.svg` | Diagrama de secuencia |
| `docs/infografia_patron.png` | Infografía: definición, funcionamiento, cuándo usarlo, ventajas y limitaciones |
| `docs/flujo_agentico.md` | Este documento |

## 6. Validación humana

El equipo revisó y aprobó cada resultado del agente antes de publicarlo:

| Punto revisado | Cómo se validó | Resultado |
|---|---|---|
| La abstracción tiene referencia al implementador y delega por composición | Revisión de `Notificacion`: campo `canal` y llamada a `canal.entregar(...)` en `enviar()` | ✅ Aprobado |
| Al menos dos abstracciones y dos implementaciones | `NotificacionBasica`, `NotificacionUrgente`; `CanalCorreo`, `CanalConsola` (y `CanalSMS`) | ✅ Aprobado |
| Cuatro combinaciones sin clase por pareja | Salida [1] y [3]; se buscó en el código que no existan clases como `UrgenteCorreo` | ✅ Aprobado |
| README explica roles y costo de la separación | Lectura y discusión en equipo de la sección 3 del README | ✅ Aprobado |
| Nombres, variables y mensajes en español | Revisión manual de todo el código | ✅ Aprobado |
| Diagramas UML coinciden con el código | Se comparó cada clase, método y relación con el código fuente | ✅ Aprobado |
| Infografía | El equipo revisó el contenido y ajustó la redacción | ✅ Aprobado |

**Decisiones tomadas por el equipo (no por el agente):** usar el sistema de soporte técnico como contexto, definir el formato de cada tipo de notificación (por ejemplo, el plazo de 4 h en las urgentes), agregar SMS como tercer canal y aprobar la versión final antes de subirla.
