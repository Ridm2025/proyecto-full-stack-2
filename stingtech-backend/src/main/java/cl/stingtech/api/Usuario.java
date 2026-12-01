package cl.stingtech.api;
import jakarta.persistence.*;
@Entity @Table(name="usuario") public class Usuario {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @Column(nullable=false) String nombre;
 @Column(nullable=false,unique=true) String correo;
 @Column(nullable=false) String password;
 @Enumerated(EnumType.STRING) @Column(nullable=false) Rol rol;
 @Column(nullable=false) long versionSesion;
 protected Usuario(){} Usuario(String nombre,String correo,String password,Rol rol){this.nombre=nombre;this.correo=correo;this.password=password;this.rol=rol;}
}
