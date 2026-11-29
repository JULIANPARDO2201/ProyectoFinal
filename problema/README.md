# NodoCowork — reservas de espacios de coworking

Caso A del curso Modelos de Programación. Servicio web para consultar espacios, reservar con servicios adicionales, cobrar con la tarifa que corresponda, confirmar, cancelar, pagar por una pasarela externa simulada y ver un resumen armado con los avisos del sistema.

La información vive **en memoria**. Al detener el servidor se borra.

## Cómo ejecutarlo

Hace falta **JDK 17 o superior** (el proyecto está compilado para Java 21; en esta máquina se probó con Java 22).

Desde la carpeta donde está el `pom.xml` (`Problema_A/problema`):

```bash
./mvnw spring-boot:run
```

En Windows: `.\mvnw.cmd spring-boot:run`.

Cuando la consola diga `Tomcat started on port 8080`, el servicio está listo en `http://localhost:8080`. Para detenerlo: `Ctrl + C`.

Las pruebas automáticas:

```bash
./mvnw test
```

El paquete Java es `com.problemaa.problema` porque así quedó el esqueleto de Spring Initializr. No se renombró: las clases nuevas cuelgan de ese paquete, en `dominio`, `config` y `web`.

## Reglas de negocio

Horario de atención (está en `ParametrosNodo`, una sola instancia para toda la aplicación):

| Día | Horario |
|---|---|
| Lunes a viernes | 08:00 a 18:00 |
| Sábado | 09:00 a 13:00 |
| Domingo | cerrado |

- La reserva empieza y termina el mismo día, dentro de ese horario.
- Dos franjas que solo se tocan en el borde no chocan: 09:00–11:00 y 11:00–13:00 pueden convivir.
- Una reserva **cancelada** libera la franja. Una **pendiente**, **confirmada** o **finalizada** la ocupa.
- El precio del espacio se cobra al minuto, en pesos enteros (se trunca). Los servicios adicionales se suman después y no entran en el descuento.
- **Por día** la franja tiene que cubrir todo el horario de ese día (entre semana, 08:00–18:00; sábado, 09:00–13:00) y se cobra la tarifa del día, no la de las horas.
- **Membresía:** si el cliente es `MIEMBRO` y la modalidad es `HORA`, paga el 70 % de la tarifa por hora.
- **Promoción:** modalidad `PROMOCION`, paga el 80 % de la tarifa por hora.
- El auditorio dura mínimo 2 horas. Un cliente `OCASIONAL` necesita al menos 10 asistentes en el auditorio; un `MIEMBRO` no.
- El escritorio admite 1 persona.
- La sala `SAL-01` está bloqueada por mantenimiento el **24 de diciembre de 2026, de 08:00 a 12:00**, en el calendario externo.
- Para que la pasarela rechace un pago, la referencia debe ser `FALLA` o terminar en `000`. Cualquier otra (por ejemplo `TRX-1001`) se aprueba.
- Medios de pago: `TARJETA` o `EFECTIVO`.
- Servicios adicionales: `proyector` (+15.000), `cafe` (+8.000), `grabacion` (+40.000), `tecnico` (+50.000).

Espacios de ejemplo, creados en `NodocoworkConfig` (no dentro de las clases de dominio):

| Código | Nombre | Tipo | Capacidad | Hora | Día | Mínimo |
|---|---|---|---|---|---|---|
| ESC-01 | Escritorio ventana norte | Escritorio | 1 | 8.000 | 50.000 | 1 h |
| ESC-02 | Escritorio pasillo | Escritorio | 1 | 8.000 | 50.000 | 1 h |
| SAL-01 | Sala Andes | Sala | 8 | 35.000 | 200.000 | 1 h |
| AUD-01 | Auditorio Nodo | Auditorio | 80 | 120.000 | 700.000 | 2 h |

## Tabla de patrones

| Problema | Patrón | Clases | Archivos |
|---|---|---|---|
| P1. La reserva tiene muchos datos y varios son opcionales (notas, servicios, referencia de pago) | Builder (creacional) | `ReservaBuilder`, `Reserva` | `dominio/ReservaBuilder.java`, `dominio/Reserva.java` |
| P2. Cada tipo de espacio tiene capacidad, tarifa y reglas propias, y pueden aparecer más tipos | Factory Method (creacional) | `CreadorEspacio`, `CreadorEscritorio`, `CreadorSala`, `CreadorAuditorio`, `Espacio` y sus hijas | `dominio/Creador*.java`, `dominio/Espacio.java`, `dominio/Escritorio.java`, `dominio/SalaReuniones.java`, `dominio/Auditorio.java` |
| P3. El consecutivo y el horario tienen que ser únicos en toda la aplicación | Singleton (creacional) | `ParametrosNodo` | `dominio/ParametrosNodo.java` |
| P4. Los servicios adicionales se combinan y cada uno cambia precio y descripción | Decorator (estructural) | `ConceptoPrecio`, `PrecioBase`, `ExtraServicio`, `ConProyector`, `ConCafe`, `ConGrabacion`, `ConTecnico` | `dominio/ConceptoPrecio.java`, `dominio/ExtraServicio.java`, `dominio/Con*.java` |
| P5. La pasarela externa cobra en centavos y responde un texto que no es nuestro modelo | Adapter (estructural) | `PasarelaPago`, `AdaptadorPasarela`, `PasarelaLegacy` | `dominio/PasarelaPago.java`, `dominio/AdaptadorPasarela.java`, `dominio/PasarelaLegacy.java` |
| P6. Quien llama a la API no debe conocer disponibilidad, tarifa, validación, pago ni avisos | Facade (estructural) | `NodoCowork` | `dominio/NodoCowork.java` |
| P7. Preguntar al calendario externo es lento y la misma franja se consulta más de una vez | Proxy (estructural) | `Calendario`, `CalendarioExterno`, `CalendarioProxy` | `dominio/Calendario.java`, `dominio/CalendarioExterno.java`, `dominio/CalendarioProxy.java` |
| P9. La tarifa se calcula distinto según el caso y tiene que poder cambiarse | Strategy (comportamiento) | `Tarifa`, `TarifaPorHora`, `TarifaPorDia`, `TarifaMembresia`, `TarifaPromocion`, `CatalogoTarifas` | `dominio/Tarifa*.java`, `dominio/CatalogoTarifas.java` |
| P10. Antes de crear la reserva hay varias validaciones que pueden reordenarse | Chain of Responsibility (comportamiento) | `ManejadorValidacion`, `ValidadorHorario`, `ValidadorAforo`, `ValidadorDisponibilidad`, `ValidadorMembresia` | `dominio/ManejadorValidacion.java`, `dominio/Validador*.java` |
| P11. La reserva cambia de estado y no todas las transiciones son válidas | State (comportamiento) | `EstadoReserva`, `EstadoPendiente`, `EstadoConfirmada`, `EstadoCancelada`, `EstadoFinalizada`, `Reserva` | `dominio/Estado*.java`, `dominio/Reserva.java` |
| P12. Varias partes deben enterarse cuando la reserva cambia | Observer (comportamiento) | `ObservadorReserva`, `ResumenOperaciones`, `AvisoAdministrador`, `CorreoSimulado`, `NodoCowork` | `dominio/ObservadorReserva.java`, `dominio/ResumenOperaciones.java`, `dominio/AvisoAdministrador.java`, `dominio/CorreoSimulado.java` |

Son 11 patrones, con el reparto pedido: 3 creacionales, 4 estructurales y 4 de comportamiento. Ninguno está de adorno: en `POST /api/reservas` colaboran la fábrica (el espacio ya fue creado por ella), el singleton (asigna `NC-1`), la cadena, la estrategia, el decorador, el builder, el proxy (dentro de la cadena) y el observer. Confirmar y pagar pasan por el estado, el adaptador y otra vez el observer.

## Principios SOLID

| Principio | Dónde se ve |
|---|---|
| **SRP** | `Reserva` guarda la reserva y delega el estado; no calcula el precio ni envía correos. Cada validador mira una sola regla. `EspacioController` solo traduce HTTP. `ManejadorErrores` solo traduce excepciones. `ResumenOperaciones` solo acumula cifras. `PasarelaLegacy` solo habla el formato externo. |
| **OCP** | Un espacio nuevo es una subclase de `Espacio`, un `Creador` nuevo y una línea en `NodocoworkConfig`. Un extra nuevo es una subclase de `ExtraServicio` y una entrada en el mapa de `catalogoServicios()`. Una tarifa nueva es una clase que implementa `Tarifa` y una entrada en `CatalogoTarifas`. No hay que abrir `NodoCowork` ni los controladores. |
| **LSP** | Cualquier `Espacio` se reserva igual: el auditorio no rompe el contrato, solo responde distinto a `getDuracionMinimaMinutos()` y `minimoAsistentesOcasional()`. Cualquier `EstadoReserva` acepta confirmar, cancelar y pagar; si la transición no toca, lanza `TransicionInvalidaException` en lugar de hacer otra cosa. Cualquier `ConceptoPrecio` (base o extra) se puede envolver con otro extra. |
| **ISP** | `Calendario` solo consulta. `PasarelaPago` solo cobra. `ObservadorReserva` solo recibe el aviso. `Tarifa` solo nombra y calcula. `ConceptoPrecio` solo describe y da el precio. Nadie implementa métodos que no usa. |
| **DIP** | `NodoCowork` depende de `PasarelaPago` y de `Calendario`, no de `PasarelaLegacy` ni de `CalendarioExterno`. El controlador depende de `NodoCowork`, no de los patrones internos. Las implementaciones concretas se arman en `NodocoworkConfig` y entran por el constructor. |

## Tabla de rutas

| Método | Ruta | Éxito | Errores |
|---|---|---|---|
| GET | `/api/espacios` | 200 y la lista | |
| GET | `/api/espacios/{codigo}/disponibilidad?fecha&inicio&fin` | 200 y si está libre | 400 si falta un parámetro o la fecha es inválida; 404 si el espacio no existe |
| POST | `/api/reservas` | 201 y la reserva | 400 regla de negocio o JSON mal formado; 404 espacio inexistente; 409 franja ocupada o bloqueada por el calendario externo |
| GET | `/api/reservas/{id}` | 200 y la reserva | 404 si no existe |
| POST | `/api/reservas/{id}/confirmar` | 200 y estado `CONFIRMADA` | 404; 409 si el estado no permite confirmar |
| POST | `/api/reservas/{id}/cancelar` | 200 y estado `CANCELADA` | 404; 409 si ya está cancelada o finalizada |
| POST | `/api/reservas/{id}/pago` | 200 y estado `FINALIZADA` | 400 si la pasarela rechaza, el medio no existe o falta la referencia; 404; 409 si no está confirmada o ya terminó |
| GET | `/api/resumen` | 200 y las cifras | |

Todo error del cliente sale como `{"error": "mensaje"}`.

## Diagrama de clases del dominio

```mermaid
classDiagram
    class Espacio {
        <<abstract>>
        +getTipo() String
        +getCapacidad() int
        +getTarifaHora() int
        +getTarifaDia() int
    }
    class Escritorio
    class SalaReuniones
    class Auditorio
    class CreadorEspacio {
        <<abstract>>
        +publicar() Espacio
        #crear()* Espacio
    }
    class CreadorEscritorio
    class CreadorSala
    class CreadorAuditorio
    class ReservaBuilder {
        +conEspacio() ReservaBuilder
        +conPrecio() ReservaBuilder
        +construir() Reserva
    }
    class Reserva {
        +confirmar()
        +cancelar()
        +pagar()
    }
    class EstadoReserva {
        <<interface>>
        +confirmar(reserva)
        +cancelar(reserva)
        +pagar(reserva)
    }
    class EstadoPendiente
    class EstadoConfirmada
    class EstadoCancelada
    class EstadoFinalizada
    class Tarifa {
        <<interface>>
        +calcular(espacio, franja) int
    }
    class TarifaPorHora
    class TarifaPorDia
    class TarifaMembresia
    class TarifaPromocion
    class ConceptoPrecio {
        <<interface>>
        +descripcion() String
        +precio() int
    }
    class PrecioBase
    class ExtraServicio {
        <<abstract>>
    }
    class ConProyector
    class ConCafe
    class ConGrabacion
    class ConTecnico
    class ManejadorValidacion {
        <<abstract>>
        +encadenar(siguiente) ManejadorValidacion
        +manejar(solicitud)
    }
    class ValidadorHorario
    class ValidadorAforo
    class ValidadorDisponibilidad
    class ValidadorMembresia
    class Calendario {
        <<interface>>
        +consultar() ResultadoCalendario
    }
    class CalendarioExterno
    class CalendarioProxy
    class PasarelaPago {
        <<interface>>
        +cobrar() ResultadoPago
    }
    class PasarelaLegacy
    class AdaptadorPasarela
    class ObservadorReserva {
        <<interface>>
        +actualizar(evento)
    }
    class ResumenOperaciones
    class AvisoAdministrador
    class CorreoSimulado
    class NodoCowork {
        +crearReserva() Reserva
        +confirmar() Reserva
        +pagar() Reserva
        +resumen() Snapshot
    }
    class ParametrosNodo {
        +obtenerInstancia()$ ParametrosNodo
        +siguienteCodigo() String
    }

    Espacio <|-- Escritorio
    Espacio <|-- SalaReuniones
    Espacio <|-- Auditorio
    CreadorEspacio <|-- CreadorEscritorio
    CreadorEspacio <|-- CreadorSala
    CreadorEspacio <|-- CreadorAuditorio
    CreadorEscritorio ..> Escritorio : crea
    CreadorSala ..> SalaReuniones : crea
    CreadorAuditorio ..> Auditorio : crea
    ReservaBuilder ..> Reserva : crea
    Reserva *-- EstadoReserva : crea el inicial
    EstadoReserva <|.. EstadoPendiente
    EstadoReserva <|.. EstadoConfirmada
    EstadoReserva <|.. EstadoCancelada
    EstadoReserva <|.. EstadoFinalizada
    Tarifa <|.. TarifaPorHora
    Tarifa <|.. TarifaPorDia
    Tarifa <|.. TarifaMembresia
    Tarifa <|.. TarifaPromocion
    ConceptoPrecio <|.. PrecioBase
    ConceptoPrecio <|.. ExtraServicio
    ExtraServicio <|-- ConProyector
    ExtraServicio <|-- ConCafe
    ExtraServicio <|-- ConGrabacion
    ExtraServicio <|-- ConTecnico
    ExtraServicio o-- ConceptoPrecio : envuelve
    ManejadorValidacion <|-- ValidadorHorario
    ManejadorValidacion <|-- ValidadorAforo
    ManejadorValidacion <|-- ValidadorDisponibilidad
    ManejadorValidacion <|-- ValidadorMembresia
    ManejadorValidacion o-- ManejadorValidacion : siguiente
    Calendario <|.. CalendarioExterno
    Calendario <|.. CalendarioProxy
    CalendarioProxy o-- Calendario : envuelve
    PasarelaPago <|.. AdaptadorPasarela
    AdaptadorPasarela o-- PasarelaLegacy : traduce
    ObservadorReserva <|.. ResumenOperaciones
    ObservadorReserva <|.. AvisoAdministrador
    ObservadorReserva <|.. CorreoSimulado
    NodoCowork o-- Tarifa : recibe el catalogo
    NodoCowork o-- ManejadorValidacion : recibe la cadena
    NodoCowork o-- PasarelaPago : recibe
    NodoCowork o-- ObservadorReserva : avisa a
    NodoCowork ..> ReservaBuilder : usa
    NodoCowork ..> ParametrosNodo : pide el consecutivo
```

Cómo leer las flechas: `*--` es composición (la clase hace `new` y se queda el objeto; `Reserva` crea su `EstadoPendiente`). `o--` es agregación (lo recibe por el constructor; el proxy recibe el calendario real, el adaptador recibe la pasarela legacy, la fachada recibe la cadena y la pasarela). `..>` es dependencia (lo crea en un método o lo usa y no lo guarda). `<|--` es herencia y `<|..` es realizar una interfaz.

## Diagrama de componentes

```mermaid
flowchart LR
    CL["Cliente HTTP<br/>Postman o curl"]
    subgraph APP["Aplicacion Spring Boot"]
        WEB["Componente web<br/>controladores, DTO y ManejadorErrores"]
        CFG["Componente de configuracion<br/>NodocoworkConfig<br/>datos de ejemplo"]
        DOM["Componente de dominio<br/>NodoCowork y los patrones<br/>sin Spring"]
    end
    EXT["Pasarela legacy<br/>formato centavos y texto"]
    CAL["Calendario externo simulado"]
    CL -->|"HTTP + JSON"| WEB
    WEB -->|"NodoCowork"| DOM
    CFG -.->|"crea y conecta"| DOM
    DOM -->|"PasarelaPago"| EXT
    DOM -->|"Calendario"| CAL
```

El dominio no importa Spring. La configuración lo ensambla. La web solo llama a la fachada. La pasarela legacy y el calendario externo están simulados dentro del proceso, pero el dominio habla con ellos por una interfaz (`PasarelaPago`, `Calendario`), así que podrían cambiarse sin tocar la fachada.

## Qué hace el código, paso a paso

### 1. Arranque

`ProblemaApplication` arranca Spring. Spring busca `@Configuration` y `@RestController` dentro de `com.problemaa.problema`.

`NodocoworkConfig` es el ensamblaje, el mismo papel que tenía el `main` en los ejercicios de consola:

1. Crea el repositorio en memoria, las reglas de horario, el proxy del calendario, la cadena de validación, el catálogo de tarifas, el catálogo de extras y el adaptador de la pasarela.
2. Crea la fachada `NodoCowork` y le pasa esas piezas por el constructor.
3. Publica los cuatro espacios con los creadores (`CreadorEscritorio`, `CreadorSala`, `CreadorAuditorio`). En la consola aparece `[Fabrica] ESCRITORIO listo: ESC-01 ...`.
4. Suscribe tres observadores: el resumen, el aviso de administrador y el correo simulado.

### 2. Listar espacios (`GET /api/espacios`)

`EspacioController` llama a `nodo.listarEspacios()` y convierte cada `Espacio` en un `EspacioDto`. No hay reglas en el controlador. El escritorio, la sala y el auditorio responden cada uno su capacidad y su tarifa porque son subclases: eso es el producto del Factory Method.

### 3. Consultar disponibilidad

`GET /api/espacios/SAL-01/disponibilidad?fecha=2026-12-01&inicio=09:00&fin=12:00`

1. El controlador arma la llamada y no decide nada.
2. La fachada busca el espacio. Si no existe, `RecursoNoEncontradoException` y el manejador responde 404.
3. `ConsultaDisponibilidad` revisa el horario con `ReglasHorario`. Si el día está cerrado o la franja se sale, responde `disponible: false` con el motivo (consultar no es un error: la pregunta es válida).
4. Revisa si alguna reserva no cancelada ocupa esa franja.
5. Pregunta al `Calendario`. El objeto que recibe es el **proxy**. La primera vez no hay caché: imprime `cache miss`, espera un instante y llama a `CalendarioExterno`. La segunda vez, con la misma clave `codigo|fecha|inicio|fin`, responde `origenCalendario: "cache"` y no vuelve a llamar al externo.

El 24 de diciembre de 2026, de 08:00 a 12:00, el externo dice que `SAL-01` no está libre.

### 4. Crear una reserva (`POST /api/reservas`)

Este es el caso en el que los patrones trabajan juntos. Ejemplo de miembro, sala, 3 horas, proyector y café.

1. Spring convierte el JSON en `ReservaSolicitud` y el controlador llama a `nodo.crearReserva(...)`.
2. La fachada busca `SAL-01` y normaliza `MIEMBRO` y `HORA`.
3. **Cadena de responsabilidad.** Pasa una `SolicitudValidacion` por cuatro eslabones, armados en la configuración:
   - `ValidadorHorario`: martes 1 de diciembre de 2026, 09:00–12:00, dentro de 08:00–18:00, y la sala pide mínimo 1 hora.
   - `ValidadorAforo`: 4 asistentes y la sala admite 8.
   - `ValidadorDisponibilidad`: no hay otra reserva y el proxy dice que el externo está libre. Si chocara, lanza `ConflictoReservaException` y la web responde **409**.
   - `ValidadorMembresia`: el tipo y la modalidad existen, hay nombre y correo, y el mínimo de ocasional del auditorio no aplica a una sala.
4. **Strategy.** `CatalogoTarifas` busca la clave `MIEMBRO|HORA` y devuelve `TarifaMembresia`. La fórmula (70 % de la tarifa por hora) vive en esa clase, no en un `if` de la fachada. 35.000 × 180 / 60 = 105.000; el 70 % es **73.500**. Ese número es el `subtotal`.
5. **Decorator.** `PrecioBase` queda envuelto por `ConProyector` y ese resultado por `ConCafe`. Cada uno suma su recargo y alarga la descripción. Total: 73.500 + 15.000 + 8.000 = **96.500**. Descripción: `Sala Andes, tarifa membresia (180 min) + proyector + cafe`.
6. **Builder.** `ReservaBuilder` recibe espacio, franja, asistentes, servicios, notas, cliente, modalidad, el id y el precio, y solo al final `construir()` crea la `Reserva`. Las notas y los servicios se pueden omitir. El constructor de `Reserva` no es público.
7. **Singleton.** El id sale de `ParametrosNodo.obtenerInstancia().siguienteCodigo()`. La primera reserva del proceso es `NC-1`. Si alguien hiciera `new ParametrosNodo()` tendría otro contador y podrían repetirse ids; el constructor privado lo impide.
8. Se guarda en `RepositorioReservas` (un mapa en memoria).
9. **Observer.** La fachada avisa `CREADA`. El resumen suma una reserva creada. En la consola del servidor aparecen el aviso de administrador y el correo simulado.
10. La reserva nace en estado **PENDIENTE** (`EstadoPendiente`, que `Reserva` crea). El controlador devuelve **201** y el `ReservaDto`.

Si el cliente manda un domingo, la cadena corta en el horario y la respuesta es **400** con `{"error":"..."}`. El dominio no conoce el código HTTP: eso lo hace `ManejadorErrores`.

### 5. Consultar, confirmar y cancelar

`GET /api/reservas/NC-1` busca en el mapa. Si no está, 404.

`POST /api/reservas/NC-1/confirmar` llama a `reserva.confirmar()`, y la reserva se lo pasa a su estado:

- `EstadoPendiente` cambia a `EstadoConfirmada` y la consola muestra `[Estado] NC-1: PENDIENTE -> CONFIRMADA`.
- `EstadoConfirmada`, `EstadoCancelada` y `EstadoFinalizada` lanzan `TransicionInvalidaException`. La web responde **409**.

Cancelar sigue el mismo camino. Solo se puede cancelar desde pendiente o confirmada. Al cancelar, `bloqueaAgenda()` pasa a falso y la franja queda libre.

Después del cambio, los observadores reciben `CONFIRMADA` o `CANCELADA`.

### 6. Pagar

`POST /api/reservas/NC-1/pago` con cuerpo `{"medio":"TARJETA","referencia":"TRX-1001"}`.

1. El estado dice si se puede cobrar. En pendiente, cancelada o finalizada lanza la excepción de transición (**409**) **antes** de llamar a la pasarela, para no cobrar algo que no se puede pagar.
2. **Adapter.** `AdaptadorPasarela` traduce: 96.500 pesos → 9.650.000 centavos, `TARJETA` → `TC`. Llama a `PasarelaLegacy.ejecutar`, que devuelve `APROBADO|TRX-1001` o `RECHAZADO`. El adaptador convierte eso en `ResultadoPago`. La fachada nunca ve centavos ni los códigos `TC`/`EF`.
3. Si la referencia es `FALLA` o termina en `000`, el pago se rechaza (**400**) y la reserva **sigue CONFIRMADA**.
4. Si se aprueba, se guarda la referencia y `EstadoConfirmada.pagar()` pasa a `FINALIZADA`.
5. El observer del resumen suma el total a `ingresos`.

### 7. Resumen

`GET /api/resumen` lee la foto de `ResumenOperaciones`. No recorre las reservas: las cifras salen de los avisos. Después del ejemplo de arriba (una reserva creada, confirmada y pagada):

```json
{"reservasCreadas":1,"reservasConfirmadas":1,"reservasCanceladas":0,"reservasFinalizadas":1,"ingresos":96500}
```

## Precios que debe mostrar Postman

Reinicia el servidor antes de esta secuencia si ya creaste reservas: los ids vuelven a empezar en `NC-1` y la agenda queda vacía.

| Caso | Cálculo | Total |
|---|---|---|
| SAL-01, 01-dic-2026 09:00–12:00, miembro, hora, proyector y café | 105.000 × 0,70 = 73.500; más 23.000 | **96.500** |
| SAL-01, 02-dic-2026 08:00–18:00, ocasional, día, sin extras | tarifa día de la sala | **200.000** |
| ESC-01, 01-dic-2026 10:00–11:00, ocasional, promoción | 8.000 × 0,80 | **6.400** |
| AUD-01, 2 horas, miembro, hora, sin extras | 240.000 × 0,70 | **168.000** |

## Guía de Postman

1. Abre Postman y crea una colección `NodoCowork`.
2. En cada petición, la URL base es `http://localhost:8080`.
3. En las que llevan cuerpo, pestaña **Body → raw → JSON**.
4. El mismo recorrido está en `pruebas.http`, por si usas la extensión REST Client.

Hazlas **en este orden**, con el servidor recién arrancado.

**1. Listar espacios.** `GET /api/espacios`. Código 200. Deben salir ESC-01, ESC-02, SAL-01 y AUD-01.

**2. Ver si la sala está libre.** `GET /api/espacios/SAL-01/disponibilidad?fecha=2026-12-01&inicio=09:00&fin=12:00`. Código 200. `"disponible": true` y `"origenCalendario": "calendario-externo"`. Repite la misma petición: el origen pasa a `"cache"`. En la consola del servidor, la primera vez dice `cache miss` y `[Calendario externo]`; la segunda, `respuesta desde cache`.

**3. Crear la reserva.** `POST /api/reservas`

```json
{
  "codigoEspacio": "SAL-01",
  "fecha": "2026-12-01",
  "inicio": "09:00",
  "fin": "12:00",
  "asistentes": 4,
  "servicios": ["proyector", "cafe"],
  "notas": "Reunion de planeacion",
  "nombreCliente": "Ana Gomez",
  "correoCliente": "ana@correo.com",
  "tipoCliente": "MIEMBRO",
  "modalidad": "HORA"
}
```

Código **201**. `"id": "NC-1"`, `"estado": "PENDIENTE"`, `"subtotal": 73500`, `"total": 96500`. En la consola: `[Administrador]` y `[Correo]`.

**4. Error de solapamiento.** Envía otra vez el mismo JSON. Código **409** y `{"error":"El espacio ya tiene una reserva en esa franja"}`.

**5. Error de horario.** Cambia la fecha a `2026-12-06` (domingo), el espacio a `ESC-01`, un asistente y quita los servicios. Código **400**. El mensaje dice que el domingo está cerrado.

**6. Consultar.** `GET /api/reservas/NC-1` → 200. `GET /api/reservas/NC-99` → 404.

**7. Pagar demasiado pronto.** `POST /api/reservas/NC-1/pago` con `{"medio":"TARJETA","referencia":"TRX-1001"}`. Código **409**: una pendiente no se paga.

**8. Confirmar.** `POST /api/reservas/NC-1/confirmar` sin cuerpo. Código 200 y `"estado": "CONFIRMADA"`. En la consola: `[Estado] NC-1: PENDIENTE -> CONFIRMADA`.

**9. Pago rechazado.** El mismo pago, pero `"referencia": "FALLA"`. Código **400**. `GET /api/reservas/NC-1` sigue en `CONFIRMADA`.

**10. Pago aceptado.** Otra vez con `"referencia": "TRX-1001"`. Código 200, `"estado": "FINALIZADA"`, `"referenciaPago": "TRX-1001"`. En la consola el adaptador muestra los pesos convertidos a centavos y el medio `TC`.

**11. Resumen.** `GET /api/resumen`. Creadas 1, confirmadas 1, finalizadas 1, ingresos 96500.

**12. Reserva por día y cancelación.** `POST /api/reservas` con SAL-01, fecha `2026-12-02`, inicio `08:00`, fin `18:00`, 4 asistentes, cliente ocasional, modalidad `DIA`. Total 200000, id `NC-2`. Luego `POST /api/reservas/NC-2/cancelar`. Estado `CANCELADA`. Si consultas la disponibilidad de esa franja, vuelve a estar libre. Confirmar `NC-2` después responde 409.

Las horas en la respuesta salen con segundos (`09:00:00`). En la petición puedes escribir `09:00` o `09:00:00`.

## Qué tocar si en la sustentación piden un cambio pequeño

- **Servicio "impresión".** Crear `ConImpresion extends ExtraServicio` y agregar `extras.put("impresion", ConImpresion::new);` en `catalogoServicios()`. No se toca la fachada ni el controlador.
- **Tarifa de estudiante, 20 % de descuento.** Crear una clase que implemente `Tarifa` y registrarla en `CatalogoTarifas` para la combinación que corresponda. El cálculo no se mete en `NodoCowork`.
- **Otro observador.** Una clase con `actualizar(EventoReserva)` y `nodo.suscribir(...)` en la configuración.

## Aporte del grupo

| Integrante | Qué hizo |
|---|---|
| Completar con los nombres del grupo antes de entregar | Dominio, configuración, API y este documento |

Cada persona del grupo tiene que poder explicar cualquier clase y hacer en vivo el cambio de la sección anterior.

## Reflexión

El patrón que más sirvió fue la fachada, junto con el estado. La fachada deja los controladores en tres o cuatro líneas: si la regla cambia, se cambia el dominio y Postman sigue llamando la misma ruta. El estado evitó un `if` por cada acción de la reserva; confirmar una cancelada simplemente no está permitido en esa clase.

El más difícil fue el proxy, porque la disponibilidad también depende de las reservas locales. Si se cacheara la respuesta completa ("libre" o "ocupado"), una reserva nueva dejaría la caché mintiendo. Por eso el proxy solo recuerda la respuesta del calendario externo, y el choque con otras reservas se mira siempre en el repositorio.

Sin base de datos, al apagar el servidor se pierde todo. Si hubiera más tiempo, el dominio dejaría una interfaz de repositorio y la implementación con H2 viviría fuera, para no meter JPA dentro de los patrones.
