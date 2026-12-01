package cl.stingtech.api;
import java.time.Instant;
import java.nio.charset.StandardCharsets;
import javax.crypto.spec.SecretKeySpec;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.stereotype.Service;
@Service public class JwtService {
 private final JwtEncoder encoder; private final JwtDecoder decoder;
 JwtService(@Value("${app.jwt-secret}") String secret){if(secret.getBytes(StandardCharsets.UTF_8).length<32)throw new IllegalArgumentException("Define JWT_SECRET de al menos 32 bytes");var key=new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),"HmacSHA256");encoder=new NimbusJwtEncoder(new ImmutableSecret<>(key));var d=NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();d.setJwtValidator(JwtValidators.createDefaultWithIssuer("stingtech"));decoder=d;}
 String crear(Usuario u,String tipo,long segundos){var now=Instant.now();var claims=JwtClaimsSet.builder().issuer("stingtech").subject(u.correo).issuedAt(now).expiresAt(now.plusSeconds(segundos)).id(java.util.UUID.randomUUID().toString()).claim("tipo",tipo).claim("rol",u.rol.name()).claim("vs",u.versionSesion).build();return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims)).getTokenValue();}
 Jwt leer(String token,String tipo){var jwt=decoder.decode(token);if(!tipo.equals(jwt.getClaimAsString("tipo")))throw new JwtException("Tipo inválido");return jwt;}
 boolean coincide(Jwt j,Usuario u){Object v=j.getClaims().get("vs");return v instanceof Number n&&n.longValue()==u.versionSesion;}
}
