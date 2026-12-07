package cl.duoc.machan.dto;

import cl.duoc.machan.model.EstadoBoleta;
import cl.duoc.machan.model.EstadoPago;
import cl.duoc.machan.model.MetodoPago;
import java.time.LocalDateTime;
import java.util.List;

/** Respuesta completa de una boleta/orden (incluye despacho y estado del pago). */
public record BoletaResponse(
        Long id,
        LocalDateTime fecha,
        String cliente,
        String emailCliente,
        Long subtotal,
        Long descuento,
        Long costoDespacho,
        Long total,
        String cupon,
        EstadoBoleta estado,
        EstadoPago estadoPago,
        MetodoPago metodoPago,
        String tarjetaUltimos4,
        String direccionDespacho,
        String comunaDespacho,
        List<DetalleBoletaResponse> detalles) {
}
