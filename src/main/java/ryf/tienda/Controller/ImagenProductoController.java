
package ryf.tienda.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import ryf.tienda.Services.ImagenProductoService;

@RestController
@RequestMapping("/api/productos")
public class ImagenProductoController {

    private final ImagenProductoService imagenProductoService;

    public ImagenProductoController(
            ImagenProductoService imagenProductoService) {

        this.imagenProductoService = imagenProductoService;
    }

    // Subir imágenes de un producto
    @PostMapping(
        value = "/{idProducto}/imagenes",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<List<String>> subirImagenes(
            @PathVariable Long idProducto,
            @RequestParam("imagenes") List<MultipartFile> archivos,
            Authentication authentication) {

        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        List<String> urls = imagenProductoService.guardarImagenes(
                idProducto,
                archivos,
                authentication.getName(),
                esAdmin
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(urls);
    }

    // Eliminar una imagen
    @DeleteMapping("/imagenes/{idImagen}")
    public ResponseEntity<Void> eliminarImagen(
            @PathVariable Long idImagen,
            Authentication authentication) {

        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        imagenProductoService.eliminarImagen(
                idImagen,
                authentication.getName(),
                esAdmin
        );

        return ResponseEntity.noContent().build();
    }
}
