package com.problemaa.problema;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * Recorre F1 a F6 y varios errores. En la consola imprime qué está revisando
 * cada paso, para que ./mvnw test no diga solo "ok" sin contexto.
 */
@SpringBootTest
@AutoConfigureMockMvc
class FlujoNodoCoworkTest {

    @Autowired
    private MockMvc mockMvc;

    private int paso;

    @Test
    void recorreLasSeisFuncionalidades() throws Exception {
        paso = 0;
        System.out.println();
        System.out.println("============================================================");
        System.out.println("  PRUEBAS AUTOMATICAS NODOCOWORK (F1 a F6 + errores)");
        System.out.println("============================================================");

        revisar("F1 Listar espacios",
                "GET /api/espacios",
                "Deben existir 4 espacios de ejemplo: 2 escritorios, 1 sala y 1 auditorio",
                "200 OK con ESC-01, ESC-02, SAL-01, AUD-01",
                get("/api/espacios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].codigo").value("ESC-01"))
                .andExpect(jsonPath("$[0].tipo").value("ESCRITORIO"))
                .andExpect(jsonPath("$[2].tipo").value("SALA"))
                .andExpect(jsonPath("$[3].tipo").value("AUDITORIO"))
                .andExpect(jsonPath("$[3].capacidad").value(80));
        ok("Hay 4 espacios; el auditorio admite 80 personas");

        revisar("F1 Disponibilidad (primera vez = calendario externo)",
                "GET /api/espacios/SAL-01/disponibilidad?fecha=2026-12-01&inicio=09:00&fin=12:00",
                "La sala debe estar libre y la respuesta debe venir del calendario externo (Proxy cache miss)",
                "200, disponible=true, origenCalendario=calendario-externo",
                get("/api/espacios/SAL-01/disponibilidad")
                        .param("fecha", "2026-12-01")
                        .param("inicio", "09:00")
                        .param("fin", "12:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.disponible").value(true))
                .andExpect(jsonPath("$.origenCalendario").value("calendario-externo"));
        ok("Libre; origen = calendario-externo (el Proxy consulto al externo)");

        revisar("F1 Disponibilidad (segunda vez = cache del Proxy)",
                "Misma URL que el paso anterior",
                "La misma franja ya se pregunto: el Proxy debe responder desde cache",
                "200, origenCalendario=cache",
                get("/api/espacios/SAL-01/disponibilidad")
                        .param("fecha", "2026-12-01")
                        .param("inicio", "09:00")
                        .param("fin", "12:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.origenCalendario").value("cache"));
        ok("Misma consulta; origen = cache (no volvio a llamar al externo)");

        String reservaAna = """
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
                """;

        revisar("F2 Crear reserva (miembro + proyector + cafe)",
                "POST /api/reservas con SAL-01, 09:00-12:00, MIEMBRO, HORA, extras proyector y cafe",
                "Debe crear NC-1 en PENDIENTE. Subtotal membresia 73500 + extras 23000 = 96500",
                "201 Created, id=NC-1, estado=PENDIENTE, total=96500",
                post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reservaAna))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("NC-1"))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.subtotal").value(73500))
                .andExpect(jsonPath("$.total").value(96500))
                .andExpect(jsonPath("$.descripcionPrecio").value(
                        "Sala Andes, tarifa membresia (180 min) + proyector + cafe"));
        ok("Reserva NC-1 creada; Factory+Builder+Strategy+Decorator+Chain+Observer colaboraron");

        revisar("F1 Tras crear, la franja ya no esta libre",
                "GET disponibilidad SAL-01 09:00-12:00 otra vez",
                "La reserva pendiente bloquea la agenda",
                "200, disponible=false",
                get("/api/espacios/SAL-01/disponibilidad")
                        .param("fecha", "2026-12-01")
                        .param("inicio", "09:00")
                        .param("fin", "12:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.disponible").value(false));
        ok("La misma franja ahora aparece ocupada");

        revisar("F2 Solapamiento (misma solicitud otra vez)",
                "POST /api/reservas con el mismo JSON de Ana",
                "No puede haber dos reservas activas en la misma sala y franja",
                "409 Conflict + {\"error\":...}",
                post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reservaAna))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").exists());
        ok("Rechazada por solapamiento (409). La segunda solicitud no se creo");

        revisar("F3 Consultar reserva existente",
                "GET /api/reservas/NC-1",
                "Debe devolver los datos de Ana",
                "200, nombreCliente=Ana Gomez",
                get("/api/reservas/NC-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreCliente").value("Ana Gomez"));
        ok("NC-1 encontrada");

        revisar("F3 Consultar reserva inexistente",
                "GET /api/reservas/NC-99",
                "Un id que no existe debe responder 404",
                "404 + {\"error\":...}",
                get("/api/reservas/NC-99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
        ok("NC-99 no existe (404)");

        revisar("F5 Pagar estando PENDIENTE (transicion invalida)",
                "POST /api/reservas/NC-1/pago con TARJETA / TRX-1001",
                "State: una pendiente no se puede pagar; primero hay que confirmar",
                "409 Conflict",
                post("/api/reservas/NC-1/pago")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"medio\":\"TARJETA\",\"referencia\":\"TRX-1001\"}"))
                .andExpect(status().isConflict());
        ok("Pago rechazado por estado (409). Sigue PENDIENTE");

        revisar("F4 Confirmar reserva",
                "POST /api/reservas/NC-1/confirmar",
                "State: PENDIENTE -> CONFIRMADA; Observer avisa",
                "200, estado=CONFIRMADA",
                post("/api/reservas/NC-1/confirmar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CONFIRMADA"));
        ok("NC-1 quedo CONFIRMADA");

        revisar("F5 Pago rechazado por la pasarela (Adapter)",
                "POST /api/reservas/NC-1/pago con referencia FALLA",
                "La pasarela legacy rechaza FALLA; la reserva NO debe cambiar de estado",
                "400 Bad Request + error; estado sigue CONFIRMADA",
                post("/api/reservas/NC-1/pago")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"medio\":\"TARJETA\",\"referencia\":\"FALLA\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
        ok("Pasarela rechazo el cobro (400)");

        revisar("F5 Verificar que sigue CONFIRMADA tras el rechazo",
                "GET /api/reservas/NC-1",
                "Un pago fallido no debe pasar a FINALIZADA",
                "estado=CONFIRMADA",
                get("/api/reservas/NC-1"))
                .andExpect(jsonPath("$.estado").value("CONFIRMADA"));
        ok("Sigue CONFIRMADA (el State no avanzo)");

        revisar("F5 Pago aceptado",
                "POST /api/reservas/NC-1/pago con TRX-1001",
                "Adapter traduce pesos->centavos; State: CONFIRMADA -> FINALIZADA",
                "200, estado=FINALIZADA, referenciaPago=TRX-1001",
                post("/api/reservas/NC-1/pago")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"medio\":\"TARJETA\",\"referencia\":\"TRX-1001\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("FINALIZADA"))
                .andExpect(jsonPath("$.referenciaPago").value("TRX-1001"));
        ok("NC-1 FINALIZADA y cobrada");

        revisar("F4 Confirmar una FINALIZADA (no permitido)",
                "POST /api/reservas/NC-1/confirmar",
                "State: finalizada no acepta confirmar",
                "409 Conflict",
                post("/api/reservas/NC-1/confirmar"))
                .andExpect(status().isConflict());
        ok("Confirmar finalizada = 409");

        revisar("F5 Pagar una FINALIZADA (no permitido)",
                "POST /api/reservas/NC-1/pago otra vez",
                "State: finalizada no acepta pagar de nuevo",
                "409 Conflict",
                post("/api/reservas/NC-1/pago")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"medio\":\"TARJETA\",\"referencia\":\"TRX-1001\"}"))
                .andExpect(status().isConflict());
        ok("Pagar finalizada = 409");

        revisar("F6 Resumen alimentado por Observer",
                "GET /api/resumen",
                "1 creada, 1 confirmada, 1 finalizada, ingresos = 96500",
                "200 con esas cifras",
                get("/api/resumen"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservasCreadas").value(1))
                .andExpect(jsonPath("$.reservasConfirmadas").value(1))
                .andExpect(jsonPath("$.reservasFinalizadas").value(1))
                .andExpect(jsonPath("$.ingresos").value(96500));
        ok("El resumen refleja los avisos del Observer");

        revisar("Error: domingo (fuera de horario)",
                "POST reserva ESC-01 el 2026-12-06 (domingo)",
                "Chain: ValidadorHorario debe cortar; domingo cerrado",
                "400 Bad Request",
                post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "codigoEspacio": "ESC-01",
                                  "fecha": "2026-12-06",
                                  "inicio": "10:00",
                                  "fin": "11:00",
                                  "asistentes": 1,
                                  "nombreCliente": "Luis",
                                  "correoCliente": "luis@correo.com",
                                  "tipoCliente": "OCASIONAL",
                                  "modalidad": "HORA"
                                }
                                """))
                .andExpect(status().isBadRequest());
        ok("Domingo rechazado (400)");

        revisar("Error: auditorio con duracion menor al minimo",
                "POST AUD-01 solo 1 hora (exige 2)",
                "Chain: ValidadorHorario / duracion minima del espacio",
                "400 Bad Request",
                post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "codigoEspacio": "AUD-01",
                                  "fecha": "2026-12-01",
                                  "inicio": "10:00",
                                  "fin": "11:00",
                                  "asistentes": 10,
                                  "nombreCliente": "Luis",
                                  "correoCliente": "luis@correo.com",
                                  "tipoCliente": "OCASIONAL",
                                  "modalidad": "HORA"
                                }
                                """))
                .andExpect(status().isBadRequest());
        ok("Auditorio 1 hora rechazado (400)");

        revisar("Error: aforo del escritorio (2 personas en capacidad 1)",
                "POST ESC-01 con asistentes=2",
                "Chain: ValidadorAforo",
                "400 Bad Request",
                post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "codigoEspacio": "ESC-01",
                                  "fecha": "2026-12-01",
                                  "inicio": "14:00",
                                  "fin": "15:00",
                                  "asistentes": 2,
                                  "nombreCliente": "Luis",
                                  "correoCliente": "luis@correo.com",
                                  "tipoCliente": "OCASIONAL",
                                  "modalidad": "HORA"
                                }
                                """))
                .andExpect(status().isBadRequest());
        ok("Aforo excedido rechazado (400)");

        revisar("Error: espacio inexistente",
                "POST con codigoEspacio=NO-EXISTE",
                "Debe responder 404",
                "404 Not Found",
                post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "codigoEspacio": "NO-EXISTE",
                                  "fecha": "2026-12-01",
                                  "inicio": "14:00",
                                  "fin": "15:00",
                                  "asistentes": 1,
                                  "nombreCliente": "Luis",
                                  "correoCliente": "luis@correo.com",
                                  "tipoCliente": "OCASIONAL",
                                  "modalidad": "HORA"
                                }
                                """))
                .andExpect(status().isNotFound());
        ok("Espacio inexistente = 404");

        revisar("Error: mantenimiento del calendario externo",
                "POST SAL-01 el 2026-12-24 08:00-12:00",
                "Esa franja esta bloqueada en CalendarioExterno",
                "409 Conflict",
                post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "codigoEspacio": "SAL-01",
                                  "fecha": "2026-12-24",
                                  "inicio": "08:00",
                                  "fin": "12:00",
                                  "asistentes": 4,
                                  "nombreCliente": "Luis",
                                  "correoCliente": "luis@correo.com",
                                  "tipoCliente": "MIEMBRO",
                                  "modalidad": "HORA"
                                }
                                """))
                .andExpect(status().isConflict());
        ok("Bloqueo externo = 409");

        revisar("F2 Reserva por dia completo",
                "POST SAL-01 2026-12-02 08:00-18:00, modalidad DIA",
                "Strategy TarifaPorDia: total = 200000, id NC-2",
                "201, total=200000, id=NC-2",
                post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "codigoEspacio": "SAL-01",
                                  "fecha": "2026-12-02",
                                  "inicio": "08:00",
                                  "fin": "18:00",
                                  "asistentes": 4,
                                  "nombreCliente": "Marta",
                                  "correoCliente": "marta@correo.com",
                                  "tipoCliente": "OCASIONAL",
                                  "modalidad": "DIA"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(200000))
                .andExpect(jsonPath("$.id").value("NC-2"));
        ok("NC-2 creada por dia a 200000");

        revisar("F4 Cancelar NC-2",
                "POST /api/reservas/NC-2/cancelar",
                "State: PENDIENTE -> CANCELADA; libera la agenda",
                "200, estado=CANCELADA",
                post("/api/reservas/NC-2/cancelar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADA"));
        ok("NC-2 CANCELADA");

        revisar("F4 Confirmar una CANCELADA (no permitido)",
                "POST /api/reservas/NC-2/confirmar",
                "State: cancelada no vuelve a confirmada",
                "409 Conflict",
                post("/api/reservas/NC-2/confirmar"))
                .andExpect(status().isConflict());
        ok("Confirmar cancelada = 409");

        revisar("F1 Tras cancelar, la franja del dia vuelve a estar libre",
                "GET disponibilidad SAL-01 2026-12-02 08:00-18:00",
                "Cancelada no bloquea agenda",
                "disponible=true",
                get("/api/espacios/SAL-01/disponibilidad")
                        .param("fecha", "2026-12-02")
                        .param("inicio", "08:00")
                        .param("fin", "18:00"))
                .andExpect(jsonPath("$.disponible").value(true));
        ok("Franja liberada tras cancelar");

        revisar("F2 Tarifa promocion (80% de la hora)",
                "POST ESC-01 1 hora, modalidad PROMOCION",
                "8000 * 0.80 = 6400",
                "201, total=6400",
                post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "codigoEspacio": "ESC-01",
                                  "fecha": "2026-12-01",
                                  "inicio": "10:00",
                                  "fin": "11:00",
                                  "asistentes": 1,
                                  "nombreCliente": "Sofia",
                                  "correoCliente": "sofia@correo.com",
                                  "tipoCliente": "OCASIONAL",
                                  "modalidad": "PROMOCION"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subtotal").value(6400))
                .andExpect(jsonPath("$.total").value(6400));
        ok("Promocion aplicada: 6400");

        revisar("Error: JSON mal formado",
                "POST /api/reservas con cuerpo \"{\"",
                "Spring no puede leer el JSON; ManejadorErrores responde 400",
                "400 + {\"error\":...}",
                post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
        ok("JSON roto = 400");

        System.out.println();
        System.out.println("============================================================");
        System.out.println("  TODAS LAS REVISIONES PASARON (" + paso + " pasos)");
        System.out.println("============================================================");
        System.out.println();
    }

    private ResultActions revisar(
            String titulo,
            String solicitud,
            String queSeEspera,
            String resultadoEsperado,
            MockHttpServletRequestBuilder request) throws Exception {
        paso++;
        System.out.println();
        System.out.println("--- Paso " + paso + ": " + titulo);
        System.out.println("    Solicitud : " + solicitud);
        System.out.println("    Revisando : " + queSeEspera);
        System.out.println("    Esperado  : " + resultadoEsperado);
        return mockMvc.perform(request);
    }

    private void ok(String detalle) {
        System.out.println("    Resultado : OK — " + detalle);
    }
}
