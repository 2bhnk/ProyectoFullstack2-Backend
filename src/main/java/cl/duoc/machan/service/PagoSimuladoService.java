package cl.duoc.machan.service;

import cl.duoc.machan.exception.ApiException;
import cl.duoc.machan.model.EstadoPago;
import cl.duoc.machan.model.MetodoPago;
import org.springframework.stereotype.Service;

/**
 * Pasarela de pago simulada para la demostración del examen.
 *
 * Reglas:
 *  - TRANSFERENCIA: se aprueba (no se pide tarjeta).
 *  - TARJETA: debe traer 16 dígitos.
 *  - Tarjeta terminada en 0000 o el número de prueba 4000000000000002: RECHAZADA.
 *  - Cualquier otra tarjeta: APROBADA.
 *
 * Nunca se persiste el número completo: el servicio devuelve solo los últimos 4 dígitos.
 */
@Service
public class PagoSimuladoService {

    public record ResultadoPago(EstadoPago estado, String ultimos4) {
    }

    public ResultadoPago procesar(MetodoPago metodoPago, String numeroTarjeta) {
        if (metodoPago == MetodoPago.TRANSFERENCIA) {
            return new ResultadoPago(EstadoPago.APROBADO, null);
        }

        if (numeroTarjeta == null || !numeroTarjeta.matches("^\\d{16}$")) {
            throw ApiException.badRequest("Para pagar con tarjeta debes ingresar 16 dígitos.");
        }

        String ultimos4 = numeroTarjeta.substring(12);
        boolean rechazada = numeroTarjeta.endsWith("0000")
                || "4000000000000002".equals(numeroTarjeta);

        return new ResultadoPago(rechazada ? EstadoPago.RECHAZADO : EstadoPago.APROBADO, ultimos4);
    }
}
