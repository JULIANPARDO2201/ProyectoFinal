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

@SpringBootTest
@AutoConfigureMockMvc
class FlujoNodoCoworkTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void recorreLasSeisFuncionalidades() throws Exception {
        mockMvc.perform(get("/api/espacios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].codigo").value("ESC-01"))
                .andExpect(jsonPath("$[0].tipo").value("ESCRITORIO"))
                .andExpect(jsonPath("$[2].tipo").value("SALA"))
                .andExpect(jsonPath("$[3].tipo").value("AUDITORIO"))
                .andExpect(jsonPath("$[3].capacidad").value(80));

        mockMvc.perform(get("/api/espacios/SAL-01/disponibilidad")
                        .param("fecha", "2026-12-01")
                        .param("inicio", "09:00")
                        .param("fin", "12:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.disponible").value(true))
                .andExpect(jsonPath("$.origenCalendario").value("calendario-externo"));

        mockMvc.perform(get("/api/espacios/SAL-01/disponibilidad")
                        .param("fecha", "2026-12-01")
                        .param("inicio", "09:00")
                        .param("fin", "12:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.origenCalendario").value("cache"));

        String reserva = """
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

        mockMvc.perform(post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reserva))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("NC-1"))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.subtotal").value(73500))
                .andExpect(jsonPath("$.total").value(96500))
                .andExpect(jsonPath("$.descripcionPrecio").value(
                        "Sala Andes, tarifa membresia (180 min) + proyector + cafe"));

        mockMvc.perform(get("/api/espacios/SAL-01/disponibilidad")
                        .param("fecha", "2026-12-01")
                        .param("inicio", "09:00")
                        .param("fin", "12:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.disponible").value(false));

        mockMvc.perform(post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reserva))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").exists());

        mockMvc.perform(get("/api/reservas/NC-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreCliente").value("Ana Gomez"));

        mockMvc.perform(get("/api/reservas/NC-99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());

        mockMvc.perform(post("/api/reservas/NC-1/pago")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"medio\":\"TARJETA\",\"referencia\":\"TRX-1001\"}"))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/reservas/NC-1/confirmar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CONFIRMADA"));

        mockMvc.perform(post("/api/reservas/NC-1/pago")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"medio\":\"TARJETA\",\"referencia\":\"FALLA\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());

        mockMvc.perform(get("/api/reservas/NC-1"))
                .andExpect(jsonPath("$.estado").value("CONFIRMADA"));

        mockMvc.perform(post("/api/reservas/NC-1/pago")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"medio\":\"TARJETA\",\"referencia\":\"TRX-1001\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("FINALIZADA"))
                .andExpect(jsonPath("$.referenciaPago").value("TRX-1001"));

        mockMvc.perform(post("/api/reservas/NC-1/confirmar"))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/reservas/NC-1/pago")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"medio\":\"TARJETA\",\"referencia\":\"TRX-1001\"}"))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/resumen"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservasCreadas").value(1))
                .andExpect(jsonPath("$.reservasConfirmadas").value(1))
                .andExpect(jsonPath("$.reservasFinalizadas").value(1))
                .andExpect(jsonPath("$.ingresos").value(96500));

        mockMvc.perform(post("/api/reservas")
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

        mockMvc.perform(post("/api/reservas")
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

        mockMvc.perform(post("/api/reservas")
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

        mockMvc.perform(post("/api/reservas")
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

        mockMvc.perform(post("/api/reservas")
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

        mockMvc.perform(post("/api/reservas")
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

        mockMvc.perform(post("/api/reservas/NC-2/cancelar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADA"));

        mockMvc.perform(post("/api/reservas/NC-2/confirmar"))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/espacios/SAL-01/disponibilidad")
                        .param("fecha", "2026-12-02")
                        .param("inicio", "08:00")
                        .param("fin", "18:00"))
                .andExpect(jsonPath("$.disponible").value(true));

        mockMvc.perform(post("/api/reservas")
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

        mockMvc.perform(post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }
}
