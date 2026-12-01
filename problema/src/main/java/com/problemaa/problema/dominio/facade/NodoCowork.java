package com.problemaa.problema.dominio.facade;

import com.problemaa.problema.dominio.adapter.PasarelaPago;
import com.problemaa.problema.dominio.adapter.ResultadoPago;
import com.problemaa.problema.dominio.adapter.SolicitudPago;
import com.problemaa.problema.dominio.builder.ReservaBuilder;
import com.problemaa.problema.dominio.chain.ManejadorValidacion;
import com.problemaa.problema.dominio.chain.SolicitudValidacion;
import com.problemaa.problema.dominio.decorator.CatalogoServicios;
import com.problemaa.problema.dominio.decorator.ConceptoPrecio;
import com.problemaa.problema.dominio.decorator.PrecioBase;
import com.problemaa.problema.dominio.factorymethod.CatalogoEspacios;
import com.problemaa.problema.dominio.factorymethod.Espacio;
import com.problemaa.problema.dominio.observer.EventoReserva;
import com.problemaa.problema.dominio.observer.ObservadorReserva;
import com.problemaa.problema.dominio.observer.ResumenOperaciones;
import com.problemaa.problema.dominio.observer.TipoEvento;
import com.problemaa.problema.dominio.singleton.ParametrosNodo;
import com.problemaa.problema.dominio.soporte.ConsultaDisponibilidad;
import com.problemaa.problema.dominio.soporte.DatosReserva;
import com.problemaa.problema.dominio.soporte.Franja;
import com.problemaa.problema.dominio.soporte.PagoRechazadoException;
import com.problemaa.problema.dominio.soporte.RecursoNoEncontradoException;
import com.problemaa.problema.dominio.soporte.ReglaNegocioException;
import com.problemaa.problema.dominio.soporte.RepositorioReservas;
import com.problemaa.problema.dominio.soporte.ResultadoDisponibilidad;
import com.problemaa.problema.dominio.state.Reserva;
import com.problemaa.problema.dominio.strategy.CatalogoTarifas;
import com.problemaa.problema.dominio.strategy.Tarifa;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Facade (P6). El único punto que usa la capa web. Esconde el catálogo,
 * la validación, la tarifa, los extras, el pago y los avisos.
 */
public class NodoCowork {

    private final CatalogoEspacios espacios;
    private final RepositorioReservas repositorio;
    private final ManejadorValidacion validacion;
    private final CatalogoTarifas tarifas;
    private final CatalogoServicios servicios;
    private final ConsultaDisponibilidad consulta;
    private final PasarelaPago pasarela;
    private final ResumenOperaciones resumen;
    private final List<ObservadorReserva> observadores = new ArrayList<>();

    public NodoCowork(CatalogoEspacios espacios, RepositorioReservas repositorio,
            ManejadorValidacion validacion, CatalogoTarifas tarifas, CatalogoServicios servicios,
            ConsultaDisponibilidad consulta, PasarelaPago pasarela, ResumenOperaciones resumen) {
        this.espacios = espacios;
        this.repositorio = repositorio;
        this.validacion = validacion;
        this.tarifas = tarifas;
        this.servicios = servicios;
        this.consulta = consulta;
        this.pasarela = pasarela;
        this.resumen = resumen;
    }

    public void registrarEspacio(Espacio espacio) {
        espacios.registrar(espacio);
    }

    public void suscribir(ObservadorReserva observador) {
        observadores.add(observador);
    }

    public List<Espacio> listarEspacios() {
        return espacios.listar();
    }

    public ResultadoDisponibilidad consultarDisponibilidad(String codigo, LocalDate fecha,
            LocalTime inicio, LocalTime fin) {
        if (codigo == null || codigo.isBlank()) {
            throw new ReglaNegocioException("Debe indicar el codigo del espacio");
        }
        Espacio espacio = espacios.buscar(codigo);
        return consulta.consultar(espacio, new Franja(fecha, inicio, fin));
    }
    
    
    //Con synchronized, si un hilo está dentro de crearReserva, confirmar, cancelar o pagar, los demás esperan a que termine.
    public synchronized Reserva crearReserva(DatosReserva datos) {
        if (datos.getCodigoEspacio() == null || datos.getCodigoEspacio().isBlank()) {
            throw new ReglaNegocioException("Debe indicar el codigo del espacio");
        }
        //.trim() quita los espacios en blanco al inicio y al final del texto.
        Espacio espacio = espacios.buscar(datos.getCodigoEspacio().trim());
        String tipo = normalizar(datos.getTipoCliente());
        String modalidad = normalizar(datos.getModalidad());

        //condicion ? valorSiEsVerdadero : valorSiEsFalso
        String nombre = datos.getNombreCliente() == null ? "" : datos.getNombreCliente().trim();
        String correo = datos.getCorreoCliente() == null ? "" : datos.getCorreoCliente().trim();
        List<String> extras = normalizarServicios(datos.getServicios());
        Franja franja = new Franja(datos.getFecha(), datos.getInicio(), datos.getFin());

        SolicitudValidacion solicitud = new SolicitudValidacion(
                espacio, franja, datos.getAsistentes(), tipo, modalidad, nombre, correo);
        validacion.manejar(solicitud);

        Tarifa tarifa = tarifas.para(tipo, modalidad);
        PrecioBase base = new PrecioBase(espacio, tarifa, franja);
        ConceptoPrecio concepto = servicios.aplicar(base, extras);

        Reserva reserva = new ReservaBuilder()
                .conEspacio(espacio)
                .conFranja(franja)
                .conAsistentes(datos.getAsistentes())
                .conServicios(extras)
                .conNotas(datos.getNotas())
                .conCliente(nombre, correo, tipo)
                .conModalidad(modalidad)
                .conId(ParametrosNodo.obtenerInstancia().siguienteCodigo())
                .conPrecio(base.precio(), concepto)
                .construir();

        repositorio.guardar(reserva);
        notificar(TipoEvento.CREADA, reserva);
        return reserva;
    }

    public Reserva buscarReserva(String id) {
        return repositorio.buscar(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Reserva no encontrada: " + id));
    }

    public synchronized Reserva confirmar(String id) {
        Reserva reserva = buscarReserva(id);
        reserva.confirmar();
        notificar(TipoEvento.CONFIRMADA, reserva);
        return reserva;
    }

    public synchronized Reserva cancelar(String id) {
        Reserva reserva = buscarReserva(id);
        reserva.cancelar();
        notificar(TipoEvento.CANCELADA, reserva);
        return reserva;
    }

    public synchronized Reserva pagar(String id, String medio, String referenciaCliente) {
        Reserva reserva = buscarReserva(id);
        reserva.validarQuePuedePagar();
        if (referenciaCliente == null || referenciaCliente.isBlank()) {
            throw new ReglaNegocioException("Debe indicar la referencia del pago");
        }
        ResultadoPago resultado = pasarela.cobrar(new SolicitudPago(
                reserva.getId(), reserva.getTotal(), medio, referenciaCliente.trim()));
        if (!resultado.isAprobado()) {
            throw new PagoRechazadoException(
                    "La pasarela rechazo el pago (" + resultado.getDetalle() + "). La reserva sigue CONFIRMADA");
        }
        reserva.registrarReferenciaPago(resultado.getReferencia());
        reserva.pagar();
        notificar(TipoEvento.FINALIZADA, reserva);
        return reserva;
    }

    public ResumenOperaciones.Snapshot resumen() {
        return resumen.snapshot();
    }

    private void notificar(TipoEvento tipo, Reserva reserva) {
        EventoReserva evento = new EventoReserva(tipo, reserva);
        for (ObservadorReserva observador : observadores) {
            observador.actualizar(evento);
        }
    }

    private static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        //Locale.ROOT es una constante de Java que representa un locale “neutro”: sin país y sin idioma concreto.
        return texto.trim().toUpperCase(Locale.ROOT);
    }

    private static List<String> normalizarServicios(List<String> servicios) {
        List<String> limpios = new ArrayList<>();
        if (servicios == null) {
            return limpios;
        }
        for (String servicio : servicios) {
            if (servicio == null) {
                limpios.add("");
            } else {
                limpios.add(servicio.trim().toLowerCase(Locale.ROOT));
            }
        }
        return limpios;
    }
}
