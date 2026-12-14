
package ryf.tienda.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CompraRequestDTO(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100)
        String nombreDestinatario,

        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 150)
        String apellidosDestinatario,

        @NotBlank(message = "El teléfono es obligatorio")
        @Pattern(
            regexp = "^[0-9+ ]{9,15}$",
            message = "El teléfono no tiene un formato válido"
        )
        String telefonoContacto,

        @NotBlank(message = "La dirección es obligatoria")
        @Size(max = 200)
        String direccion,

        @NotBlank(message = "El código postal es obligatorio")
        @Pattern(
            regexp = "^[0-9]{5}$",
            message = "El código postal debe tener 5 números"
        )
        String codigoPostal,

        @NotBlank(message = "La localidad es obligatoria")
        @Size(max = 100)
        String localidad,

        @NotBlank(message = "La provincia es obligatoria")
        @Size(max = 100)
        String provincia,

        @NotBlank(message = "El país es obligatorio")
        @Size(max = 100)
        String pais

) {}
