package cl.stingtech.api;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;
@RestController @RequestMapping("/api/v1") public class CatalogoController {
 private final CatalogoService s; CatalogoController(CatalogoService s){this.s=s;}
 @GetMapping("/productos") List<Dtos.ProductoSalida> listar(){return s.productos();}
 @GetMapping("/productos/{id}") Dtos.ProductoSalida ver(@PathVariable Long id){return s.producto(id);}
 @PostMapping("/productos") @ResponseStatus(HttpStatus.CREATED) Dtos.ProductoSalida crear(@Valid @RequestBody Dtos.ProductoEntrada d){return s.guardar(null,d);}
 @PutMapping("/productos/{id}") Dtos.ProductoSalida editar(@PathVariable Long id,@Valid @RequestBody Dtos.ProductoEntrada d){return s.guardar(id,d);}
 @DeleteMapping("/productos/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void eliminar(@PathVariable Long id){s.eliminar(id);}
 @GetMapping("/categorias") List<Dtos.CategoriaSalida> categorias(){return s.categorias();}
 @GetMapping("/categorias/{id}") Dtos.CategoriaSalida categoria(@PathVariable Long id){return s.categorias().stream().filter(c->c.id().equals(id)).findFirst().orElseThrow(()->ApiErrores.error(HttpStatus.NOT_FOUND,"Categoría no encontrada"));}
 @PostMapping("/categorias") @ResponseStatus(HttpStatus.CREATED) Dtos.CategoriaSalida crearCategoria(@Valid @RequestBody Dtos.CategoriaEntrada d){return s.categoria(null,d);}
 @PutMapping("/categorias/{id}") Dtos.CategoriaSalida editarCategoria(@PathVariable Long id,@Valid @RequestBody Dtos.CategoriaEntrada d){return s.categoria(id,d);}
 @DeleteMapping("/categorias/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void eliminarCategoria(@PathVariable Long id){s.eliminarCategoria(id);}
}
