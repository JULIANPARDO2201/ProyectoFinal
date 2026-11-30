package com.problemaa.problema.web;

import com.problemaa.problema.dominio.facade.NodoCowork;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/resumen")
public class ResumenController {

    private final NodoCowork nodo;

    public ResumenController(NodoCowork nodo) {
        this.nodo = nodo;
    }

    @GetMapping
    public ResumenDto resumen() {
        return ResumenDto.desde(nodo.resumen());
    }
}
