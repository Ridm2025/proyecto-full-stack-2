package cl.stingtech.api;
import jakarta.persistence.*;
@Entity @Table(name="categoria") public class Categoria {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @Column(nullable=false,unique=true) String nombre;
 protected Categoria(){} Categoria(String nombre){this.nombre=nombre;}
}
