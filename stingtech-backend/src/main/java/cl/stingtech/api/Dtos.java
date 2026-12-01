package cl.stingtech.api;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;
public class Dtos {
 public record Login(@NotBlank @Email String correo,@NotBlank String password){}
 public record Registro(@NotBlank @Size(max=100) String nombre,@NotBlank @Email @Size(max=180) String correo,@NotBlank @Size(min=8,max=72) String password){}
 public record UsuarioEntrada(@NotBlank @Size(max=100) String nombre,@NotBlank @Email @Size(max=180) String correo,@Size(min=8,max=72) String password,@NotNull Rol rol){}
 public record UsuarioSalida(Long id,String nombre,String correo,Rol rol){static UsuarioSalida de(Usuario u){return new UsuarioSalida(u.id,u.nombre,u.correo,u.rol);}}
 public record CategoriaEntrada(@NotBlank @Size(max=100) String nombre){}
 public record CategoriaSalida(Long id,String nombre){static CategoriaSalida de(Categoria c){return new CategoriaSalida(c.id,c.nombre);}}
 public record ProductoEntrada(@NotBlank @Size(max=150) String nombre,@NotBlank @Size(max=100) String categoria,@Min(1) @Max(100000000) long precio,@Min(0) @Max(1000000) int stock,boolean oferta,@Size(max=30) String emoji){}
 public record ProductoSalida(Long id,String nombre,String categoria,long precio,int stock,boolean oferta,String emoji){static ProductoSalida de(Producto p){return new ProductoSalida(p.id,p.nombre,p.categoria.nombre,p.precio,p.stock,p.oferta,p.emoji);}}
 public record DatosCompra(@NotBlank @Size(max=100) String nombre,@NotBlank @Size(max=100) String apellido,@NotBlank @Email @Size(max=180) String correo,@NotBlank @Size(max=200) String direccion,@NotBlank @Size(max=100) String comuna,@NotBlank @Size(max=100) String region,@NotBlank @Pattern(regexp="domicilio|retiro") String entrega){}
 public record Item(@NotNull Long id,@Min(1) @Max(1000000) int cantidad){}
 public record Compra(@NotNull @Valid DatosCompra datos,@NotEmpty @Size(max=100) List<@NotNull @Valid Item> items){}
 public record DetalleSalida(Long productoId,String nombre,int cantidad,long precioUnitario,long subtotal){}
 public record OrdenSalida(Long id,Instant fecha,DatosCompra datos,long total,boolean anulada,List<DetalleSalida> items){static OrdenSalida de(Boleta b){return new OrdenSalida(b.id,b.fecha,new DatosCompra(b.nombre,b.apellido,b.correo,b.direccion,b.comuna,b.region,b.entrega),b.total,b.anulada,b.detalles.stream().map(d->new DetalleSalida(d.producto.id,d.nombreProducto,d.cantidad,d.precioUnitario,d.precioUnitario*d.cantidad)).toList());}}
}
