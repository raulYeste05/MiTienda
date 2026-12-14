
package ryf.tienda.Services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import ryf.tienda.Model.ImagenProducto;
import ryf.tienda.Model.Producto;
import ryf.tienda.Repository.ImagenProductoRepository;
import ryf.tienda.Repository.ProductoRepository;

@Service
public class ImagenProductoService {

    private final ImagenProductoRepository imagenProductoRepository;
    private final ProductoRepository productoRepository;

    private final Path carpetaImagenes = Paths.get(
            "C:/Users/rauly/Documents/tienda/tienda/src/main/java/ryf/tienda/Images/Productos").toAbsolutePath()
            .normalize();

    private static final int MAX_IMAGENES = 5;
    private static final long MAX_TAMANO = 5 * 1024 * 1024;

    public ImagenProductoService(
            ImagenProductoRepository imagenProductoRepository,
            ProductoRepository productoRepository) {

        this.imagenProductoRepository = imagenProductoRepository;
        this.productoRepository = productoRepository;
    }

    // Guardar imágenes de un producto
    @Transactional
    public List<String> guardarImagenes(
            Long idProducto,
            List<MultipartFile> archivos,
            String emailUsuario,
            boolean esAdmin) {

        Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        comprobarPropietario(producto, emailUsuario, esAdmin);

        if (archivos == null || archivos.isEmpty()) {
            throw new RuntimeException("Debes seleccionar alguna imagen");
        }

        long imagenesActuales = imagenProductoRepository.countByProducto_Id(idProducto);

        if (imagenesActuales + archivos.size() > MAX_IMAGENES) {
            throw new RuntimeException(
                    "Un producto puede tener un máximo de 5 imágenes");
        }

        List<Path> archivosCreados = new ArrayList<>();
        List<String> urls = new ArrayList<>();

        try {

            Files.createDirectories(carpetaImagenes);

            for (MultipartFile archivo : archivos) {

                validarImagen(archivo);

                String extension = archivo.getContentType().equals("image/png")
                        ? ".png"
                        : ".jpg";

                // Obtener un nombre limpio del producto
                String nombreProducto = limpiarNombre(producto.getTitulo());

                // Crear un nombre único para cada fotografía
                int numeroImagen = (int) imagenProductoRepository.countByProducto_Id(idProducto) + 1;

                String nombreArchivo = nombreProducto + "_" + idProducto + "_" + numeroImagen + extension;

                Path rutaArchivo = carpetaImagenes.resolve(nombreArchivo).normalize();

                // Evitar sobrescribir una fotografía que ya exista
                while (Files.exists(rutaArchivo)) {
                    numeroImagen++;

                    nombreArchivo = nombreProducto + "_" + idProducto + "_" + numeroImagen + extension;

                    rutaArchivo = carpetaImagenes.resolve(nombreArchivo).normalize();
                }

                Files.copy(archivo.getInputStream(), rutaArchivo);

                archivosCreados.add(rutaArchivo);

                String url = "/Images/productos/" + nombreArchivo;

                ImagenProducto imagen = ImagenProducto.builder()
                        .url(url)
                        .producto(producto)
                        .build();

                imagenProductoRepository.save(imagen);

                urls.add(url);
            }

            return urls;

        } catch (IOException | RuntimeException e) {

            // Si falla la operación, eliminar los archivos creados
            for (Path archivo : archivosCreados) {
                try {
                    Files.deleteIfExists(archivo);
                } catch (IOException ignored) {
                }
            }

            throw new RuntimeException(
                    "No se pudieron guardar las imágenes: " + e.getMessage(), e);
        }
    }

    // Validar el archivo recibido
    private void validarImagen(MultipartFile archivo) throws IOException {

        if (archivo == null || archivo.isEmpty()) {
            throw new RuntimeException("La imagen está vacía");
        }

        if (archivo.getSize() > MAX_TAMANO) {
            throw new RuntimeException(
                    "Cada imagen puede ocupar como máximo 5 MB");
        }

        String tipo = archivo.getContentType();

        if (tipo == null ||
                (!tipo.equals("image/jpeg") && !tipo.equals("image/png"))) {
            throw new RuntimeException(
                    "Solo se permiten imágenes JPG, JPEG o PNG");
        }

        // Comprobar que el contenido sea realmente una imagen
        if (ImageIO.read(archivo.getInputStream()) == null) {
            throw new RuntimeException("El archivo no es una imagen válida");
        }
    }

    // Eliminar una imagen
    @Transactional
    public void eliminarImagen(
            Long idImagen,
            String emailUsuario,
            boolean esAdmin) {

        ImagenProducto imagen = imagenProductoRepository.findById(idImagen)
                .orElseThrow(() -> new RuntimeException("Imagen no encontrada"));

        Producto producto = imagen.getProducto();

        comprobarPropietario(producto, emailUsuario, esAdmin);

        String prefijo = "/Images/productos/";

        if (imagen.getUrl() != null &&
                imagen.getUrl().startsWith(prefijo)) {

            String nombreArchivo = imagen.getUrl().substring(prefijo.length());

            Path rutaArchivo = carpetaImagenes.resolve(nombreArchivo)
                    .normalize();

            if (rutaArchivo.startsWith(carpetaImagenes)) {
                try {
                    Files.deleteIfExists(rutaArchivo);
                } catch (IOException e) {
                    throw new RuntimeException(
                            "No se pudo eliminar el archivo de imagen", e);
                }
            }
        }

        imagenProductoRepository.delete(imagen);
    }


    @Transactional
    public void eliminarImagenesProducto(Long idProducto) {

        // Obtener todas las imágenes asociadas al producto
        List<ImagenProducto> imagenes =
                imagenProductoRepository.findByProducto_Id(idProducto);

        String prefijo = "/Images/productos/";

        for (ImagenProducto imagen : imagenes) {

            String url = imagen.getUrl();

            // Comprobar que la URL pertenece a las imágenes de productos
            if (url != null && url.startsWith(prefijo)) {

                // Obtener el nombre del archivo
                String nombreArchivo = url.substring(prefijo.length());

                Path rutaArchivo = carpetaImagenes
                        .resolve(nombreArchivo)
                        .normalize();

                // Evitar que se pueda salir de la carpeta
                if (rutaArchivo.startsWith(carpetaImagenes)) {

                    try {

                        Files.deleteIfExists(rutaArchivo);

                    } catch (IOException e) {

                        throw new RuntimeException(
                                "No se pudo eliminar la imagen: " + nombreArchivo, e
                        );
                    }
                }
            }
        }

        // Eliminar los registros de las imágenes de MySQL
        imagenProductoRepository.deleteAll(imagenes);
    }



    private String limpiarNombre(String nombre) {

    return nombre.toLowerCase()
            .trim()
            .replaceAll("[^a-z0-9áéíóúñ]", "-")
            .replaceAll("[áàäâ]", "a")
            .replaceAll("[éèëê]", "e")
            .replaceAll("[íìïî]", "i")
            .replaceAll("[óòöô]", "o")
            .replaceAll("[úùüû]", "u")
            .replaceAll("ñ", "n")
            .replaceAll("-+", "-")
            .replaceAll("^-|-$", "");
}


    // Comprobar propietario o administrador
    private void comprobarPropietario(
            Producto producto,
            String emailUsuario,
            boolean esAdmin) {

        boolean esPropietario = producto.getUsuario().getEmail().equals(emailUsuario);

        if (!esPropietario && !esAdmin) {
            throw new RuntimeException(
                    "No tienes permiso para gestionar estas imágenes");
        }
    }
}
