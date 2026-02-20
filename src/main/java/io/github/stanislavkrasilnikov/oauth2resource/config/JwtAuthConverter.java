package io.github.stanislavkrasilnikov.oauth2resource.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class JwtAuthConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    private final JwtGrantedAuthoritiesConverter defaultConverter = new JwtGrantedAuthoritiesConverter();

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        Collection<GrantedAuthority> scopeAuthorities = defaultConverter.convert(jwt);
        Collection<GrantedAuthority> roleAuthorities = extractRealmRoles(jwt);
        return Stream.concat(scopeAuthorities.stream(), roleAuthorities.stream())
                .collect(Collectors.toList());
    }

    private Collection<GrantedAuthority> extractRealmRoles(Jwt jwt) {
        Object realmAccess = jwt.getClaim("realm_access");
        if (realmAccess == null || !(realmAccess instanceof Map)) {
            return Collections.emptyList();
        }
        Object roles = ((Map<?, ?>) realmAccess).get("roles");
        if (roles == null || !(roles instanceof List)) {
            return Collections.emptyList();
        }
        return ((List<?>) roles).stream()
                .filter(String.class::isInstance)
                .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                .collect(Collectors.toList());
    }

}
