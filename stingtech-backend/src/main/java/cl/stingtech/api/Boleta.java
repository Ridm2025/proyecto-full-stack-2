package cl.stingtech.api;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;
@Entity @Table(name="boleta") public class Boleta {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @ManyToOne(optional=false) @JoinColumn(name="usuario_id") Usuario usuario;
 @Column(nullable=false) Instant fecha=Instant.now();
 String nombre,apellido,correo,direccion,comuna,region,entrega;
 long total;
 boolean anulada;
 @OneToMany(mappedBy="boleta",cascade=CascadeType.ALL,orphanRemoval=true) List<DetalleBoleta> detalles=new ArrayList<>();
 protected Boleta(){}
}
