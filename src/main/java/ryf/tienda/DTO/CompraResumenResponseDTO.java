
package ryf.tienda.DTO;

import java.math.BigDecimal;

public record CompraResumenResponseDTO(

        Long idProducto,
        String tituloProducto,
        String descripcionProducto,
        BigDecimal precio,

        String nombreDestinatario,
        String apellidosDestinatario,
        String telefonoContacto,
        String direccion,
        String codigoPostal,
        String localidad,
        String provincia,
        String pais,

        BigDecimal total

) {}
