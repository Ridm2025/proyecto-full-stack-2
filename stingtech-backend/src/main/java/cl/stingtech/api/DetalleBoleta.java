package cl.stingtech.api;
import jakarta.persistence.*;
@Entity @Table(name="detalle_boleta") public class DetalleBoleta {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @ManyToOne(optional=false) @JoinColumn(name="boleta_id") Boleta boleta;
 @ManyToOne(optional=false) @JoinColumn(name="producto_id") Producto producto;
 String nombreProducto; int cantidad; long precioUnitario;
 protected DetalleBoleta(){}
}
