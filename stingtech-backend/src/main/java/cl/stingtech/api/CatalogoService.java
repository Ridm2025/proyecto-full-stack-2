package cl.stingtech.api;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import java.util.List;
import static cl.stingtech.api.ApiErrores.error;
@Service @Transactional public class CatalogoService {
 private final ProductoRepo productos; private final CategoriaRepo categorias; private final DetalleRepo detalles;
 CatalogoService(ProductoRepo p,CategoriaRepo c,DetalleRepo d){productos=p;categorias=c;detalles=d;}
 @Transactional(readOnly=true) public List<Dtos.ProductoSalida> productos(){return productos.findAll().stream().map(Dtos.ProductoSalida::de).toList();}
 @Transactional(readOnly=true) public Dtos.ProductoSalida producto(Long id){return Dtos.ProductoSalida.de(productos.findById(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Producto no encontrado")));}
 public Dtos.ProductoSalida guardar(Long id,Dtos.ProductoEntrada d){var p=id==null?new Producto():productos.bloquear(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Producto no encontrado"));var c=categorias.findByNombreIgnoreCase(d.categoria().trim()).orElseThrow(()->error(HttpStatus.BAD_REQUEST,"Categoría inexistente"));p.actualizar(d,c);return Dtos.ProductoSalida.de(productos.save(p));}
 public void eliminar(Long id){var p=productos.bloquear(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Producto no encontrado"));if(detalles.existsByProductoId(id))throw error(HttpStatus.CONFLICT,"Producto asociado a una boleta");productos.delete(p);}
 @Transactional(readOnly=true) public List<Dtos.CategoriaSalida> categorias(){return categorias.findAll().stream().map(Dtos.CategoriaSalida::de).toList();}
 public Dtos.CategoriaSalida categoria(Long id,Dtos.CategoriaEntrada d){var c=id==null?new Categoria(d.nombre().trim()):categorias.findById(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Categoría no encontrada"));c.nombre=d.nombre().trim();return Dtos.CategoriaSalida.de(categorias.save(c));}
 public void eliminarCategoria(Long id){var c=categorias.findById(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Categoría no encontrada"));if(productos.existsByCategoriaId(id))throw error(HttpStatus.CONFLICT,"Categoría con productos");categorias.delete(c);}
}
