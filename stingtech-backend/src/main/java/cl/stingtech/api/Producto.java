package cl.stingtech.api;
import jakarta.persistence.*;
@Entity @Table(name="producto") public class Producto {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @Column(nullable=false) String nombre;
 @ManyToOne(optional=false) @JoinColumn(name="categoria_id") Categoria categoria;
 @Column(nullable=false) long precio;
 @Column(nullable=false) int stock;
 boolean oferta; String emoji;
 protected Producto(){}
 void actualizar(Dtos.ProductoEntrada d,Categoria c){nombre=d.nombre().trim();categoria=c;precio=d.precio();stock=d.stock();oferta=d.oferta();emoji=d.emoji()==null?"💻":d.emoji();}
}
