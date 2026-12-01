package cl.stingtech.api;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.Map;
@RestControllerAdvice public class ApiErrores {
 @ExceptionHandler(ResponseStatusException.class) ResponseEntity<?> estado(ResponseStatusException e){return ResponseEntity.status(e.getStatusCode()).body(Map.of("message",e.getReason()==null?"Solicitud inválida":e.getReason()));}
 @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<?> validacion(MethodArgumentNotValidException e){var err=e.getBindingResult().getFieldErrors().stream().findFirst();return ResponseEntity.badRequest().body(Map.of("message",err.map(x->x.getField()+": "+x.getDefaultMessage()).orElse("Datos inválidos")));}
 @ExceptionHandler(DataIntegrityViolationException.class) ResponseEntity<?> conflicto(){return ResponseEntity.status(409).body(Map.of("message","Registro duplicado o relacionado con otros datos"));}
 static ResponseStatusException error(HttpStatus s,String m){return new ResponseStatusException(s,m);}
}
