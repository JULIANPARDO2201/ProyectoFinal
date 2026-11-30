package com.problemaa.problema.config;

import com.problemaa.problema.dominio.adapter.AdaptadorPasarela;
import com.problemaa.problema.dominio.observer.AvisoAdministrador;
import com.problemaa.problema.dominio.proxy.Calendario;
import com.problemaa.problema.dominio.proxy.CalendarioExterno;
import com.problemaa.problema.dominio.proxy.CalendarioProxy;
import com.problemaa.problema.dominio.factorymethod.CatalogoEspacios;
import com.problemaa.problema.dominio.decorator.CatalogoServicios;
import com.problemaa.problema.dominio.strategy.CatalogoTarifas;
import com.problemaa.problema.dominio.decorator.ConCafe;
import com.problemaa.problema.dominio.decorator.ConGrabacion;
import com.problemaa.problema.dominio.decorator.ConProyector;
import com.problemaa.problema.dominio.decorator.ConTecnico;
import com.problemaa.problema.dominio.soporte.ConsultaDisponibilidad;
import com.problemaa.problema.dominio.observer.CorreoSimulado;
import com.problemaa.problema.dominio.factorymethod.CreadorAuditorio;
import com.problemaa.problema.dominio.factorymethod.CreadorEscritorio;
import com.problemaa.problema.dominio.factorymethod.CreadorSala;
import com.problemaa.problema.dominio.decorator.EnvolvedorServicio;
import com.problemaa.problema.dominio.chain.ManejadorValidacion;
import com.problemaa.problema.dominio.facade.NodoCowork;
import com.problemaa.problema.dominio.adapter.PasarelaLegacy;
import com.problemaa.problema.dominio.adapter.PasarelaPago;
import com.problemaa.problema.dominio.chain.ReglasHorario;
import com.problemaa.problema.dominio.soporte.RepositorioReservas;
import com.problemaa.problema.dominio.observer.ResumenOperaciones;
import com.problemaa.problema.dominio.strategy.TarifaMembresia;
import com.problemaa.problema.dominio.strategy.TarifaPorDia;
import com.problemaa.problema.dominio.strategy.TarifaPorHora;
import com.problemaa.problema.dominio.strategy.TarifaPromocion;
import com.problemaa.problema.dominio.chain.ValidadorAforo;
import com.problemaa.problema.dominio.chain.ValidadorDisponibilidad;
import com.problemaa.problema.dominio.chain.ValidadorHorario;
import com.problemaa.problema.dominio.chain.ValidadorMembresia;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.problemaa.problema.dominio.factorymethod.Auditorio;
import com.problemaa.problema.dominio.factorymethod.Escritorio;

/**
 * Ensamblaje. Aquí se crean los objetos del dominio y los datos de ejemplo.
 * Cambiar una tarifa, un extra o un eslabón de la cadena es tocar esta clase,
 * no la lógica que ya funciona.
 */
@Configuration
public class NodocoworkConfig {

    @Bean
    public RepositorioReservas repositorioReservas() {
        return new RepositorioReservas();
    }

    @Bean
    public ReglasHorario reglasHorario() {
        return new ReglasHorario();
    }

    @Bean
    public Calendario calendario() {
        return new CalendarioProxy(new CalendarioExterno());
    }

    @Bean
    public ConsultaDisponibilidad consultaDisponibilidad(
            RepositorioReservas repositorio, Calendario calendario, ReglasHorario reglas) {
        return new ConsultaDisponibilidad(repositorio, calendario, reglas);
    }

    @Bean
    public ManejadorValidacion cadenaValidacion(ReglasHorario reglas, ConsultaDisponibilidad consulta) {
        ValidadorHorario horario = new ValidadorHorario(reglas);
        horario.encadenar(new ValidadorAforo())
                .encadenar(new ValidadorDisponibilidad(consulta))
                .encadenar(new ValidadorMembresia());
        return horario;
    }

    @Bean
    public CatalogoTarifas catalogoTarifas() {
        // Membresía: el miembro paga el 70 % de la tarifa por hora.
        // Promoción: se paga el 80 % de la tarifa por hora.
        return new CatalogoTarifas(
                new TarifaPorHora(),
                new TarifaPorDia(),
                new TarifaMembresia(70),
                new TarifaPromocion(80));
    }

    @Bean
    public CatalogoServicios catalogoServicios() {
        Map<String, EnvolvedorServicio> extras = new LinkedHashMap<>();
        extras.put("proyector", ConProyector::new);
        extras.put("cafe", ConCafe::new);
        extras.put("grabacion", ConGrabacion::new);
        extras.put("tecnico", ConTecnico::new);
        return new CatalogoServicios(extras);
    }

    @Bean
    public PasarelaPago pasarelaPago() {
        return new AdaptadorPasarela(new PasarelaLegacy());
    }

    @Bean
    public ResumenOperaciones resumenOperaciones() {
        return new ResumenOperaciones();
    }

    @Bean
    public AvisoAdministrador avisoAdministrador() {
        return new AvisoAdministrador();
    }

    @Bean
    public CorreoSimulado correoSimulado() {
        return new CorreoSimulado();
    }

    @Bean
    public CatalogoEspacios catalogoEspacios() {
        return new CatalogoEspacios();
    }

    @Bean
    public NodoCowork nodoCowork(
            CatalogoEspacios catalogo,
            RepositorioReservas repositorio,
            ManejadorValidacion validacion,
            CatalogoTarifas tarifas,
            CatalogoServicios servicios,
            ConsultaDisponibilidad consulta,
            PasarelaPago pasarela,
            ResumenOperaciones resumen,
            AvisoAdministrador aviso,
            CorreoSimulado correo) {
        NodoCowork nodo = new NodoCowork(
                catalogo, repositorio, validacion, tarifas, servicios, consulta, pasarela, resumen);
        // Datos de ejemplo: 4 espacios, 3 tipos. Viven aquí, no dentro del dominio.
        nodo.registrarEspacio(new CreadorEscritorio().publicar("ESC-01", "Escritorio ventana norte"));
        nodo.registrarEspacio(new CreadorEscritorio().publicar("ESC-02", "Escritorio pasillo"));
        nodo.registrarEspacio(new CreadorSala().publicar("SAL-01", "Sala Andes"));
        nodo.registrarEspacio(new CreadorAuditorio().publicar("AUD-01", "Auditorio Nodo"));
        nodo.suscribir(resumen);
        nodo.suscribir(aviso);
        nodo.suscribir(correo);
        return nodo;
    }
}
