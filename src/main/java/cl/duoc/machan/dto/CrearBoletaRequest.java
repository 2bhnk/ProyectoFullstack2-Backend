package cl.duoc.machan.dto;

import cl.duoc.machan.model.MetodoPago;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Solicitud de creación de boleta (checkout del carrito con despacho y pago). */
public record CrearBoletaRequest(
        @NotEmpty(message = "El carrito no puede estar vacío") List<@Valid ItemBoletaRequest> items,

        String cupon,

        @NotBlank(message = "La dirección de despacho es obligatoria")
        @Size(max = 250, message = "La dirección no puede superar 250 caracteres")
        String direccionDespacho,

        @NotBlank(message = "La comuna de despacho es obligatoria")
        @Size(max = 120, message = "La comuna no puede superar 120 caracteres")
        String comunaDespacho,

        @NotNull(message = "El método de pago es obligatorio")
        MetodoPago metodoPago,

        /**
         * Número de tarjeta de 16 dígitos. Solo se guardan los últimos 4.
         * Para TRANSFERENCIA puede omitirse. Los números terminados en 0000 se
         * consideran pago rechazado (simulación para la demostración).
         */
        @Pattern(regexp = "^\\d{16}$", message = "El número de tarjeta debe tener 16 dígitos")
        String numeroTarjeta) {
}
