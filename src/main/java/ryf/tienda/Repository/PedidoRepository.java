
package ryf.tienda.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ryf.tienda.Model.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    // Obtener los pedidos de un usuario, del más reciente al más antiguo
    List<Pedido> findByUsuario_IdOrderByFechaDesc(Long idUsuario);

    // Buscar un pedido comprobando que pertenece al usuario
    Optional<Pedido> findByIdAndUsuario_Id(Long idPedido, Long idUsuario);
}
