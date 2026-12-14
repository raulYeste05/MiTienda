package ryf.tienda.Model;

import java.math.BigDecimal;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;



@Getter 
@Setter 
@AllArgsConstructor 
@NoArgsConstructor
@Builder 
@Table (name = "DetallePedido")

@Entity
public class DetallePedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private BigDecimal precio;

    private Integer cantidad;

    private String descripcion;

    
    @ManyToOne
    @JoinColumn (name = "id_pedido" , nullable = false)
    private Pedido pedido;

    @ManyToOne
    @JoinColumn (name = "id_producto" , nullable = false)
    private Producto producto;
}
