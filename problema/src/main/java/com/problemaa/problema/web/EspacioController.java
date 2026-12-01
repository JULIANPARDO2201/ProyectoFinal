package com.problemaa.problema.web;

import com.problemaa.problema.dominio.facade.NodoCowork;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/espacios")
public class EspacioController {

    private final NodoCowork nodo;

    public EspacioController(NodoCowork nodo) {
        this.nodo = nodo;
    }

    // GET /api/espacios
    // Al exponer: este metodo NO tiene reglas de negocio; solo traduce HTTP <-> dominio.
    // 1) @GetMapping: Spring atiende GET a /api/espacios (el prefijo esta en @RequestMapping).
    // 2) nodo.listarEspacios(): pide al Facade (NodoCowork) los Espacio del dominio.
    // 3) .stream(): recorre esa lista como un flujo.
    // 4) .map(EspacioDto::desde): cada Espacio del dominio se convierte en EspacioDto
    //    (contrato JSON publico; no devolvemos la clase del dominio).
    // 5) .toList(): arma la lista final; Spring la serializa a JSON automaticamente.
    @GetMapping
    public List<EspacioDto> listar() {
        return nodo.listarEspacios().stream().map(EspacioDto::desde).toList();
    }

    @GetMapping("/{codigo}/disponibilidad")
    public DisponibilidadDto disponibilidad(
            @PathVariable String codigo,
            @RequestParam LocalDate fecha,
            @RequestParam LocalTime inicio,
            @RequestParam LocalTime fin) {
        return DisponibilidadDto.desde(nodo.consultarDisponibilidad(codigo, fecha, inicio, fin));
    }
}
