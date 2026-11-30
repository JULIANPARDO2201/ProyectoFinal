package com.problemaa.problema.web;

import com.problemaa.problema.dominio.facade.NodoCowork;
import com.problemaa.problema.dominio.state.Reserva;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final NodoCowork nodo;

    public ReservaController(NodoCowork nodo) {
        this.nodo = nodo;
    }

    @PostMapping
    public ResponseEntity<ReservaDto> crear(@RequestBody ReservaSolicitud solicitud) {
        Reserva reserva = nodo.crearReserva(solicitud.aDatos());
        ReservaDto dto = ReservaDto.desde(reserva);
        return ResponseEntity.created(URI.create("/api/reservas/" + dto.id())).body(dto);
    }

    @GetMapping("/{id}")
    public ReservaDto consultar(@PathVariable String id) {
        return ReservaDto.desde(nodo.buscarReserva(id));
    }

    @PostMapping("/{id}/confirmar")
    public ReservaDto confirmar(@PathVariable String id) {
        return ReservaDto.desde(nodo.confirmar(id));
    }

    @PostMapping("/{id}/cancelar")
    public ReservaDto cancelar(@PathVariable String id) {
        return ReservaDto.desde(nodo.cancelar(id));
    }

    @PostMapping("/{id}/pago")
    public ReservaDto pagar(@PathVariable String id, @RequestBody PagoSolicitud pago) {
        String medio = pago == null ? null : pago.medio();
        String referencia = pago == null ? null : pago.referencia();
        return ReservaDto.desde(nodo.pagar(id, medio, referencia));
    }
}
