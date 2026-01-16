package malick.devweb.sett_back.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.function.Function;

@Component
public class JwtUtil {

  @Value("${spring.security.jwt.secret:VotreCleSecreteSuperSecure1234567890!@#$%^&*()}")
  private String jwtSecret;

  @Value("${spring.security.jwt.expiration-ms:86400000}") // 24 heures par défaut
  private long jwtExpirationMs;

  @Value("${spring.security.jwt.refresh-expiration-ms:604800000}") // 7 jours par défaut
  private long jwtRefreshExpirationMs;

  private Key getSigningKey() {
    return Keys.hmacShaKeyFor(jwtSecret.getBytes());
  }

  public String generateToken(Authentication authentication) {
    UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();
    return generateTokenFromUsername(userPrincipal.getUsername());
  }

  public String generateTokenFromUsername(String username) {
    Date expiryDate = new Date(System.currentTimeMillis() + jwtExpirationMs);

    return Jwts.builder()
        .setSubject(username)
        .setIssuedAt(new Date())
        .setExpiration(expiryDate)
        .signWith(getSigningKey(), SignatureAlgorithm.HS256)
        .compact();
  }

  public String generateRefreshToken(Authentication authentication) {
    UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();
    return generateRefreshTokenFromUsername(userPrincipal.getUsername());
  }

  public String generateRefreshTokenFromUsername(String username) {
    Date expiryDate = new Date(System.currentTimeMillis() + jwtRefreshExpirationMs);

    return Jwts.builder()
        .setSubject(username)
        .setIssuedAt(new Date())
        .setExpiration(expiryDate)
        .signWith(getSigningKey(), SignatureAlgorithm.HS256)
        .compact();
  }

  public String getUsernameFromToken(String token) {
    return getClaimFromToken(token, Claims::getSubject);
  }

  public Date getExpirationDateFromToken(String token) {
    return getClaimFromToken(token, Claims::getExpiration);
  }

  public <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver) {
    final Claims claims = getAllClaimsFromToken(token);
    return claimsResolver.apply(claims);
  }

  private Claims getAllClaimsFromToken(String token) {
    return Jwts.parserBuilder()
        .setSigningKey(getSigningKey())
        .build()
        .parseClaimsJws(token)
        .getBody();
  }

  public Boolean isTokenExpired(String token) {
    final Date expiration = getExpirationDateFromToken(token);
    return expiration.before(new Date());
  }

  public Boolean validateToken(String token, UserDetails userDetails) {
    final String username = getUsernameFromToken(token);
    return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
  }

  public Boolean validateToken(String token) {
    try {
      Jwts.parserBuilder()
          .setSigningKey(getSigningKey())
          .build()
          .parseClaimsJws(token);
      return true;
    } catch (MalformedJwtException e) {
      System.err.println("Token JWT mal formé: " + e.getMessage());
    } catch (ExpiredJwtException e) {
      System.err.println("Token JWT expiré: " + e.getMessage());
    } catch (UnsupportedJwtException e) {
      System.err.println("Token JWT non supporté: " + e.getMessage());
    } catch (IllegalArgumentException e) {
      System.err.println("Chaîne JWT vide: " + e.getMessage());
    }
    return false;
  }
}
