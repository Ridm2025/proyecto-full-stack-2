package cl.stingtech.api;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.security.Principal;
@RestController @RequestMapping("/api/v1/ordenes") public class OrdenController {
 private final OrdenService s; OrdenController(OrdenService s){this.s=s;}
 @GetMapping List<Dtos.OrdenSalida> listar(){return s.listar();}
 @GetMapping("/{id}") Dtos.OrdenSalida detalle(@PathVariable Long id){return s.ver(id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) Dtos.OrdenSalida comprar(Principal p,@Valid @RequestBody Dtos.Compra d){return s.comprar(p.getName(),d);}
 @PutMapping("/{id}/anular") Dtos.OrdenSalida anular(@PathVariable Long id){return s.anular(id);}
}
