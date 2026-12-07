package cl.duoc.machan.dto;

import cl.duoc.machan.model.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Alta/edición de usuarios desde el panel de administración. */
public record UsuarioAdminRequest(
        @NotBlank(message = "El nombre es obligatorio") String nombre,
        @Size(max = 120, message = "Los apellidos no pueden superar 120 caracteres") String apellidos,
        @Pattern(regexp = "^\\d{7,8}-[\\dkK]$", message = "El RUN debe tener el formato 12345678-9") String run,
        @NotBlank(message = "El correo es obligatorio") @Email(message = "Correo no válido") String email,
        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres") String password,
        @Size(max = 250, message = "La dirección no puede superar 250 caracteres") String direccion,
        @NotNull(message = "El rol es obligatorio") Rol rol) {
}
