# Bridge — Sistema de notificaciones de soporte técnico

Implementación en Java del patrón estructural **Bridge (GoF)** en el sistema de notificaciones del **Sistema de Gestión de Soporte Técnico para Laboratorios de Informática**. Se combinan **tipos de notificación** (básica y urgente) con **canales de salida** (correo, consola y SMS) sin crear una clase por cada combinación.

---

## 1. Problema

El sistema de soporte avisa a usuarios y técnicos cuando pasa algo con una solicitud:

- **Tipos de notificación:** **básica** (informativa, por ejemplo «tu solicitud fue resuelta») y **urgente** (asunto con ⚠, texto en mayúsculas y plazo de respuesta de 4 h).
- **Canales de salida:** **correo** institucional, **consola** del técnico de guardia y, más adelante, **SMS**.

Con herencia, la forma ingenua sería crear una clase por cada pareja: `BasicaCorreo`, `BasicaConsola`, `UrgenteCorreo`, `UrgenteConsola`... Con 2 tipos y 2 canales ya son 4 clases. Al agregar SMS serían 6, y con 5 tipos y 5 canales serían **25 clases** con código repetido. Es la **explosión de clases**: cada dimensión nueva **multiplica** el número de clases.

## 2. Caso de uso: «Notificar un evento de soporte por el canal elegido»

| Elemento | Descripción |
|---|---|
| Actor | Sistema de soporte técnico |
| Flujo principal | 1. Ocurre un evento («Sin internet en todo el LAB-5»). 2. El sistema elige el **tipo** de notificación según su importancia y el **canal** según el destinatario. 3. Crea la notificación pasándole el canal: `new NotificacionUrgente(new CanalCorreo())`. 4. La notificación arma el asunto y el cuerpo con su formato y **delega** la entrega al canal. 5. El canal entrega el mensaje con su propio formato. |
| Flujo alterno | Si no se da un canal (`null`) o el destinatario está vacío, se lanza `IllegalArgumentException`. |
| Resultado | Cualquier tipo funciona con cualquier canal, sin clases especiales por pareja. |

## 3. Patrón aplicado: Bridge

**Definición:** desacopla una **abstracción** de su **implementación** para que ambas puedan variar de forma independiente. En lugar de una sola jerarquía con herencia, se crean **dos jerarquías** unidas por una **referencia**: el puente.

### Roles: abstracción e implementación

| Rol GoF | Clase del proyecto | Carpeta | Responsabilidad |
|---|---|---|---|
| **Abstracción** | `Notificacion` (clase abstracta) | `abstraccion/` | Define **QUÉ** se notifica y con qué formato. Guarda la referencia `canal` y le **delega** la entrega. |
| **Abstracción refinada** | `NotificacionBasica`, `NotificacionUrgente` | `abstraccion/` | Cada tipo arma el asunto y el cuerpo a su manera. |
| **Implementador** | `CanalSalida` (interfaz) | `implementacion/` | Define **CÓMO** se entrega un mensaje (operación de bajo nivel `entregar`). |
| **Implementadores concretos** | `CanalCorreo`, `CanalConsola`, `CanalSMS` | `implementacion/` | Cada canal entrega con su formato: correo con Para/Asunto, consola con hora, SMS de máx. 160 caracteres. |
| **Cliente** | `Principal` | raíz | Arma cada combinación al crear el objeto. |

### El puente: composición y delegación

```java
public abstract class Notificacion {

    protected final CanalSalida canal;           // ← EL PUENTE (referencia a la implementación)

    protected Notificacion(CanalSalida canal) {
        this.canal = canal;
    }

    public final String enviar(String destinatario, String evento) {
        // La abstracción decide QUÉ decir...
        String asunto = construirAsunto(evento);
        String cuerpo = construirCuerpo(evento);
        // ...y DELEGA en la implementación CÓMO entregarlo
        return canal.entregar(destinatario, asunto, cuerpo);
    }
}
```

La combinación se elige **en tiempo de ejecución**, al crear el objeto:

```java
new NotificacionBasica(new CanalCorreo());
new NotificacionBasica(new CanalConsola());
new NotificacionUrgente(new CanalCorreo());
new NotificacionUrgente(new CanalConsola());
```

| | Con herencia (sin Bridge) | Con Bridge |
|---|---|---|
| 2 tipos × 2 canales | 4 clases | 2 + 2 = **4** clases |
| 2 tipos × 3 canales (se agrega SMS) | 6 clases | 2 + 3 = **5** clases |
| 5 tipos × 5 canales | 25 clases | 5 + 5 = **10** clases |
| Agregar un canal nuevo | 1 clase **por cada tipo** | **1** clase, sin tocar las notificaciones |

En la demostración, `CanalSMS` se agregó **sin modificar** `NotificacionBasica` ni `NotificacionUrgente`, y funcionó con ambas.

### Costo de añadir esta separación en un sistema simple

Bridge no es gratis. En un sistema **simple** puede ser más de lo que se necesita:

- **Más clases y una capa extra.** Para enviar un correo hay que pasar por `Notificacion` → `CanalSalida` → `CanalCorreo`. Si el sistema solo tuviera **un tipo y un canal**, una sola clase `EnviarCorreo` sería más clara.
- **Más difícil de leer al inicio.** Para entender qué hace `enviar()` hay que revisar dos jerarquías y ver qué canal se pasó en el constructor.
- **Hay que diseñar bien la interfaz del implementador desde el principio.** `entregar(destinatario, asunto, cuerpo)` debe servir para **todos** los canales. Si un canal nuevo necesita otro dato (por ejemplo, un archivo adjunto), hay que cambiar la interfaz y **todos** los canales.
- **El cliente debe armar la combinación.** Alguien tiene que decidir qué canal pasar. Si no se cuida, esa decisión se repite en muchas partes del código; ahí ayudaría una fábrica.
- **Solo conviene cuando hay dos dimensiones que realmente cambian.** Si los canales o los tipos nunca van a crecer, la separación es complejidad sin beneficio. En este proyecto sí se justifica porque el sistema ya tiene 2 tipos y 3 canales, y es probable que crezcan: WhatsApp, Teams, notificaciones de recordatorio, etc.

## 4. Estructura de carpetas

```
Patrones-estructurales-GoF-Bridge-Puente-/
├── pom.xml                          # Configuración Maven (Java 17), opcional
├── README.md                        # Este documento
├── .gitignore
├── src/main/java/notificaciones/
│   ├── Principal.java               # Demostración: 4 combinaciones, canal nuevo, matriz completa
│   ├── abstraccion/
│   │   ├── Notificacion.java            # ABSTRACCIÓN (tiene el puente)
│   │   ├── NotificacionBasica.java      # Abstracción refinada
│   │   └── NotificacionUrgente.java     # Abstracción refinada
│   └── implementacion/
│       ├── CanalSalida.java             # IMPLEMENTADOR (interfaz)
│       ├── CanalCorreo.java             # Implementador concreto
│       ├── CanalConsola.java            # Implementador concreto
│       └── CanalSMS.java                # Implementador concreto (agregado después)
└── docs/
    ├── flujo_agentico.md            # Flujo de trabajo asistido por IA
    ├── infografia_patron.png        # Infografía del patrón
    └── uml/
        ├── diagrama_clases.svg      # Diagrama de clases con los roles del patrón
        └── diagrama_secuencia.svg   # Diagrama de secuencia del caso de uso
```

## 5. Requisitos

- **Java JDK 17** o superior (probado con OpenJDK 21).
- Opcional: **Apache Maven 3.8+**. El proyecto no tiene dependencias externas.

## 6. Instrucciones para ejecutar

Clonar el repositorio:

```bash
git clone https://github.com/cuh512510640-sys/Patrones-estructurales-GoF-Bridge-Puente-.git
cd Patrones-estructurales-GoF-Bridge-Puente-
```

**Opción A: solo con el JDK**

Linux / macOS / Git Bash:
```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out notificaciones.Principal
```

Windows (PowerShell):
```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out notificaciones.Principal
```

**Opción B: con Maven**
```bash
mvn compile
java -cp target/classes notificaciones.Principal
```

> En Windows, si los acentos o el símbolo ⚠ se ven mal, ejecute antes `chcp 65001`
> o use `java -Dstdout.encoding=UTF-8 -cp out notificaciones.Principal`.

### Resultado de la ejecución

(La hora de los mensajes de consola depende del momento de ejecución.)

```
=== Sistema de notificaciones de soporte técnico - Patrón Bridge ===

[1] Cuatro combinaciones independientes (2 tipos × 2 canales)
  ▶ Básica por Correo:
      Para:    laura.mendez@cuh.edu.mx
      Asunto:  Aviso de soporte técnico
      Mensaje: Tu solicitud SW-0001 fue resuelta.

  ▶ Básica por Consola:
      [01:00] @tecnico.guardia | Aviso de soporte técnico | Se registró la solicitud HW-0010 en LAB-2.

  ▶ Urgente por Correo:
      Para:    coordinacion@cuh.edu.mx
      Asunto:  ⚠ URGENTE - atender de inmediato
      Mensaje: SIN INTERNET EN TODO EL LAB-5. Responder en máximo 4 h.

  ▶ Urgente por Consola:
      [01:00] @tecnico.guardia | ⚠ URGENTE - atender de inmediato | EL SERVIDOR DEL LAB-1 NO RESPONDE. Responder en máximo 4 h.

[2] Se agrega CanalSMS (1 clase nueva) y funciona con los 2 tipos sin modificarlos
  ▶ Básica por SMS:
      SMS a carlos.ruiz (62 car.): Aviso de soporte técnico: Tu equipo LAB-1/PC-07 ya está listo.

  ▶ Urgente por SMS:
      SMS a ana.torres (160 car.): ⚠ URGENTE - atender de inmediato: CORTO ELÉCTRICO REPORTADO EN LA MESA 3 DEL LAB-6, DESCONECTAR LOS EQUIPOS Y EVACUAR EL ÁREA HASTA QUE LLEGUE MANTENIMIENTO ...

[3] Matriz completa de combinaciones (armadas en tiempo de ejecución)
    1) Básica  + Correo  → NotificacionBasica(CanalCorreo)
    2) Básica  + Consola → NotificacionBasica(CanalConsola)
    3) Básica  + SMS     → NotificacionBasica(CanalSMS)
    4) Urgente + Correo  → NotificacionUrgente(CanalCorreo)
    5) Urgente + Consola → NotificacionUrgente(CanalConsola)
    6) Urgente + SMS     → NotificacionUrgente(CanalSMS)
    Clases concretas usadas: 2 notificaciones + 3 canales = 5
    Combinaciones posibles:  2 × 3 = 6
    Sin Bridge (herencia) se necesitaría una clase por pareja: 6 clases, y con 5 tipos × 5 canales serían 25 (con Bridge: 10).

[4] Entradas inválidas
    ✘ La notificación necesita un canal de salida
    ✘ El destinatario es obligatorio
```

Qué demuestra cada parte:

| Parte | Demuestra |
|---|---|
| [1] | Las **4 combinaciones** pedidas (2 tipos × 2 canales), cada una armada por separado |
| [2] | Agregar un **canal nuevo** (SMS) con 1 sola clase; funciona con ambos tipos sin modificarlos |
| [3] | La **matriz completa**: 6 combinaciones con solo 5 clases concretas; ninguna clase especial por pareja |
| [4] | Validaciones: canal nulo y destinatario vacío |

## 7. Diagramas UML

| Diagrama | Archivo |
|---|---|
| Clases (roles del patrón) | [`docs/uml/diagrama_clases.svg`](docs/uml/diagrama_clases.svg) |
| Secuencia del caso de uso | [`docs/uml/diagrama_secuencia.svg`](docs/uml/diagrama_secuencia.svg) |

![Diagrama de clases](docs/uml/diagrama_clases.svg)

![Diagrama de secuencia](docs/uml/diagrama_secuencia.svg)

## 8. Documentación adicional

- [Flujo agéntico](docs/flujo_agentico.md)
- [Infografía del patrón](docs/infografia_patron.png)
