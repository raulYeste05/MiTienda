package ryf.tienda.Services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import net.coobird.thumbnailator.Thumbnails;

@Service
public class ImagenPerfilService {

    private final Path carpetaImagenes =
            Paths.get("C:/Users/rauly/Documents/tienda/tienda/src/main/java/ryf/tienda/Images/Perfiles");

    // Crear la carpeta si no existe
    public void crearCarpetaSiNoExiste() throws IOException {

        Files.createDirectories(carpetaImagenes);
    }

    // Guardar la fotografía del usuario
    public String guardarImagen(MultipartFile imagen, Long idUsuario)
            throws IOException {

        crearCarpetaSiNoExiste();

        String nombreArchivo = "foto_" + idUsuario + ".jpg";

        Path rutaImagen = carpetaImagenes.resolve(nombreArchivo);

        // Convertir la imagen a formato JPG
        Thumbnails.of(imagen.getInputStream())
                .size(500, 500)
                .outputFormat("jpg")
                .outputQuality(0.85)
                .toFile(rutaImagen.toFile());

        return "/Images/perfiles/" + nombreArchivo;
    }
}