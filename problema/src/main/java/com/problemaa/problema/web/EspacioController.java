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
