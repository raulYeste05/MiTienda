
package ryf.tienda.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ryf.tienda.Model.DetallePedido;

public interface DetallePedidoRepository
        extends JpaRepository<DetallePedido, Long> {

    // Obtener todos los detalles de un pedido
    List<DetallePedido> findByPedido_Id(Long idPedido);
}
