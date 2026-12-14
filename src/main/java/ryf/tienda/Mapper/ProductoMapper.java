
package ryf.tienda.Mapper;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

import ryf.tienda.DTO.ImagenProductoResponseDTO;
import ryf.tienda.DTO.ProductoRequestDTO;
import ryf.tienda.DTO.ProductoResponseDTO;
import ryf.tienda.Model.ImagenProducto;
import ryf.tienda.Model.Producto;

@Component
public class ProductoMapper {

    public Producto toEntity(ProductoRequestDTO requestDTO) {

        Producto producto = new Producto();

        producto.setTitulo(requestDTO.getTitulo());
        producto.setDescripcion(requestDTO.getDescripcion());
        producto.setPrecio(requestDTO.getPrecio());
        producto.setUbicacion(requestDTO.getUbicacion());

        return producto;
    }

    public ProductoResponseDTO toResponseDTO(Producto producto) {

        ProductoResponseDTO responseDTO = new ProductoResponseDTO();

        responseDTO.setId(producto.getId());
        responseDTO.setTitulo(producto.getTitulo());
        responseDTO.setDescripcion(producto.getDescripcion());
        responseDTO.setPrecio(producto.getPrecio());
        responseDTO.setFechaPublicacion(producto.getFechaPublicacion());
        responseDTO.setEstado(producto.getEstado().toString());
        responseDTO.setUbicacion(producto.getUbicacion());
        responseDTO.setIdUsuario(producto.getUsuario().getId());
        responseDTO.setIdCategoria(producto.getCategoria().getId());

        // Convertir las imágenes en objetos con ID y URL
        responseDTO.setImagenes(
            producto.getImagenes() == null
                ? new ArrayList<>()
                : producto.getImagenes().stream()
                    .map(this::imagenToResponseDTO)
                    .toList()
        );

        return responseDTO;
    }

    // Obtener todos los productos
    public List<ProductoResponseDTO> toResponseDTOList(List<Producto> productos) {

        List<ProductoResponseDTO> responses = new ArrayList<>();

        for (Producto producto : productos) {
            responses.add(toResponseDTO(producto));
        }

        return responses;
    }

    // Convertir una imagen a su DTO de respuesta
    public ImagenProductoResponseDTO imagenToResponseDTO(ImagenProducto imagen) {

        return ImagenProductoResponseDTO.builder()
                .id(imagen.getId())
                .url(imagen.getUrl())
                .build();
    }
}
