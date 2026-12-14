package ryf.tienda.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ryf.tienda.Model.Mensaje;

public interface MensajeRepository extends JpaRepository<Mensaje, Long> {
    
}
