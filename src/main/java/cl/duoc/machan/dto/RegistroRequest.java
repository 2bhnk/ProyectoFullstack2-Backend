package cl.duoc.machan.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Solicitud de registro de cliente. El rol siempre es CLIENTE por seguridad.
 * Incluye los datos personales exigidos por el caso: RUN, apellidos y dirección.
 */
public record RegistroRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 120, message = "El nombre no puede superar 120 caracteres") String nombre,

        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 120, message = "Los apellidos no pueden superar 120 caracteres") String apellidos,

        @NotBlank(message = "El RUN es obligatorio")
        @Pattern(regexp = "^\\d{7,8}-[\\dkK]$", message = "El RUN debe tener el formato 12345678-9") String run,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "Correo no válido") String email,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres") String password,

        @NotBlank(message = "La dirección es obligatoria")
        @Size(max = 250, message = "La dirección no puede superar 250 caracteres") String direccion) {
}
