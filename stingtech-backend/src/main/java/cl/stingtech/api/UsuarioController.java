package cl.stingtech.api;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.security.Principal;
@RestController @RequestMapping("/api/v1/usuarios") public class UsuarioController {
 private final UsuarioService s; UsuarioController(UsuarioService s){this.s=s;}
 @GetMapping List<Dtos.UsuarioSalida> listar(){return s.listar();}
 @GetMapping("/{id}") Dtos.UsuarioSalida ver(@PathVariable Long id){return s.ver(id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) Dtos.UsuarioSalida crear(Principal p,@Valid @RequestBody Dtos.UsuarioEntrada d){return s.guardar(null,d,p.getName());}
 @PutMapping("/{id}") Dtos.UsuarioSalida editar(Principal p,@PathVariable Long id,@Valid @RequestBody Dtos.UsuarioEntrada d){return s.guardar(id,d,p.getName());}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void eliminar(Principal p,@PathVariable Long id){s.eliminar(id,p.getName());}
}
