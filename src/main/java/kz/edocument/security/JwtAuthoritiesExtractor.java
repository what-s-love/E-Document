package kz.edocument.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Slf4j
public class JwtAuthoritiesExtractor implements Converter<Jwt, Collection<GrantedAuthority>> {
  @SuppressWarnings("unchecked")
  @Override
  public Collection<GrantedAuthority> convert(Jwt jwt) {
    log.debug("Processing JWT: {}", jwt.getTokenValue());
    log.debug("JWT claims: {}", jwt.getClaims());
    Collection<String> authorities = (Collection<String>) jwt.getClaims().getOrDefault("authorities", Collections.emptyList());
    List<GrantedAuthority> result = new ArrayList<>(authorities.size());
    for (String s : authorities) {
      result.add(new SimpleGrantedAuthority(s));
    }
    return result;
  }
}
