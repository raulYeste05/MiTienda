
package ryf.tienda.Config;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class ImagenConfig implements WebMvcConfigurer {

    private final Path carpetaPerfiles = Paths.get(
        "C:/Users/rauly/Documents/tienda/tienda/src/main/java/ryf/tienda/Images/Perfiles"
    );

    private final Path carpetaProductos = Paths.get(
        "C:/Users/rauly/Documents/tienda/tienda/src/main/java/ryf/tienda/Images/Productos"
    );

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {

        // Fotografías de perfil
        registry.addResourceHandler("/Images/perfiles/**")
                .addResourceLocations(carpetaPerfiles.toUri().toString());

        // Fotografías de productos
        registry.addResourceHandler("/Images/productos/**")
                .addResourceLocations(carpetaProductos.toUri().toString());
    }
}
