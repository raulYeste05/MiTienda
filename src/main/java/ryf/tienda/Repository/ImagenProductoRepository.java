
package ryf.tienda.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ryf.tienda.Model.ImagenProducto;
import java.util.List;

public interface ImagenProductoRepository extends JpaRepository<ImagenProducto, Long> {

    long countByProducto_Id(Long idProducto);

    List<ImagenProducto> findByProducto_Id(Long idProducto);

}
