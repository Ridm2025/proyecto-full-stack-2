package cl.stingtech.api;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.http.MediaType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:stingtest;MODE=MySQL;DB_CLOSE_DELAY=-1","spring.datasource.username=sa","spring.datasource.password=","spring.jpa.hibernate.ddl-auto=create-drop","app.jwt-secret=local-test-key-only-1234567890123456789","app.demo=true"})
@AutoConfigureMockMvc
class IntegracionTest {
 @Autowired MockMvc mvc; @Autowired ObjectMapper json;
 private static final String ROOT="/api/v1";
 private MvcResult login(String rol)throws Exception{return mvc.perform(post(ROOT+"/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"correo\":\""+rol+"@stingtech.cl\",\"password\":\"StingDemo2026!\"}")).andExpect(status().isOk()).andReturn();}
 private Cookie cookie(MvcResult result,String nombre){return result.getResponse().getHeaders("Set-Cookie").stream().filter(s->s.startsWith(nombre+"=")).map(s->new Cookie(nombre,s.substring(nombre.length()+1,s.indexOf(';')))).findFirst().orElseThrow();}
 private JsonNode body(MvcResult r)throws Exception{return json.readTree(r.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8));}
 @Test void rolesYRenovacion()throws Exception{
  var sesion=login("vendedor");var access=cookie(sesion,"sting_access");var refresh=cookie(sesion,"sting_refresh");
  mvc.perform(get(ROOT+"/auth/me").cookie(access)).andExpect(status().isOk()).andExpect(jsonPath("$.rol").value("VENDEDOR"));
  mvc.perform(get(ROOT+"/ordenes").cookie(access)).andExpect(status().isOk());
  mvc.perform(delete(ROOT+"/productos/1").cookie(access)).andExpect(status().isForbidden());
  mvc.perform(get(ROOT+"/usuarios").cookie(access)).andExpect(status().isForbidden());
  mvc.perform(get(ROOT+"/ordenes")).andExpect(status().isUnauthorized());
  var renovada=mvc.perform(post(ROOT+"/auth/refresh").cookie(refresh)).andExpect(status().isOk()).andReturn();
  mvc.perform(get(ROOT+"/auth/me").cookie(cookie(renovada,"sting_access"))).andExpect(status().isOk());
  mvc.perform(post(ROOT+"/auth/logout").cookie(access)).andExpect(status().isNoContent());
  mvc.perform(post(ROOT+"/auth/refresh").cookie(refresh)).andExpect(status().isUnauthorized());
 }
 @Test void crudCompraStockYAnulacion()throws Exception{
  var admin=cookie(login("admin"),"sting_access");var cliente=cookie(login("cliente"),"sting_access");
  String producto="{\"nombre\":\"Producto prueba\",\"categoria\":\"Componentes\",\"precio\":12345,\"stock\":5,\"oferta\":false,\"emoji\":\"PC\"}";
  var creado=body(mvc.perform(post(ROOT+"/productos").cookie(admin).contentType(MediaType.APPLICATION_JSON).content(producto)).andExpect(status().isCreated()).andReturn());long id=creado.get("id").asLong();
  mvc.perform(put(ROOT+"/productos/"+id).cookie(admin).contentType(MediaType.APPLICATION_JSON).content(producto.replace("12345","10000"))).andExpect(status().isOk()).andExpect(jsonPath("$.precio").value(10000));
  String compra="{\"datos\":{\"nombre\":\"Ana\",\"apellido\":\"Test\",\"correo\":\"ana@example.com\",\"direccion\":\"Calle 123\",\"comuna\":\"Santiago\",\"region\":\"Metropolitana\",\"entrega\":\"retiro\"},\"items\":[{\"id\":"+id+",\"cantidad\":2}]}";
  var orden=body(mvc.perform(post(ROOT+"/ordenes").cookie(cliente).contentType(MediaType.APPLICATION_JSON).content(compra)).andExpect(status().isCreated()).andExpect(jsonPath("$.total").value(20000)).andReturn());long oid=orden.get("id").asLong();
  mvc.perform(get(ROOT+"/productos/"+id)).andExpect(jsonPath("$.stock").value(3));
  mvc.perform(post(ROOT+"/ordenes").cookie(cliente).contentType(MediaType.APPLICATION_JSON).content(compra.replace("\"cantidad\":2","\"cantidad\":4"))).andExpect(status().isConflict());
  mvc.perform(get(ROOT+"/productos/"+id)).andExpect(jsonPath("$.stock").value(3));
  mvc.perform(get(ROOT+"/ordenes").cookie(cliente)).andExpect(status().isForbidden());
  mvc.perform(put(ROOT+"/ordenes/"+oid+"/anular").cookie(admin)).andExpect(status().isOk()).andExpect(jsonPath("$.anulada").value(true));
  mvc.perform(get(ROOT+"/productos/"+id)).andExpect(jsonPath("$.stock").value(5));
  mvc.perform(delete(ROOT+"/productos/"+id).cookie(admin)).andExpect(status().isConflict());
  var otro=body(mvc.perform(post(ROOT+"/productos").cookie(admin).contentType(MediaType.APPLICATION_JSON).content(producto)).andExpect(status().isCreated()).andReturn()).get("id").asLong();
  mvc.perform(delete(ROOT+"/productos/"+otro).cookie(admin)).andExpect(status().isNoContent());
  mvc.perform(get(ROOT+"/productos/"+otro)).andExpect(status().isNotFound());
 }
 @Test void registroNoEscalaRolYSwagger()throws Exception{
  String correo="registro-test@example.com";
  mvc.perform(post(ROOT+"/auth/registro").contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Test\",\"correo\":\""+correo+"\",\"password\":\"12345678abc\",\"rol\":\"ADMIN\"}")).andExpect(status().isCreated()).andExpect(jsonPath("$.rol").value("CLIENTE"));
  mvc.perform(get("/v3/api-docs")).andExpect(status().isOk()).andExpect(jsonPath("$.paths").exists());
 }
}
