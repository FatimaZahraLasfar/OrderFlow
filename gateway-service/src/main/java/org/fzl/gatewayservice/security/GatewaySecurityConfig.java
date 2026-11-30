package org.fzl.gatewayservice.security;
import org.springframework.context.annotation.*; import org.springframework.http.HttpMethod; import org.springframework.security.config.web.server.ServerHttpSecurity; import org.springframework.security.web.server.SecurityWebFilterChain; import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter; import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter; import org.springframework.security.core.authority.SimpleGrantedAuthority; import java.util.*;
@Configuration public class GatewaySecurityConfig { @Bean SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http){JwtAuthenticationConverter converter=new JwtAuthenticationConverter();converter.setJwtGrantedAuthoritiesConverter(jwt->{Object claim=jwt.getClaims().get("realm_access");if(!(claim instanceof Map<?,?> m)||!(m.get("roles") instanceof Collection<?> roles))return List.of();return roles.stream().map(Object::toString).map(r->(org.springframework.security.core.GrantedAuthority)new SimpleGrantedAuthority("ROLE_"+r)).toList();});return http.csrf(ServerHttpSecurity.CsrfSpec::disable).authorizeExchange(ex->ex
.pathMatchers("/actuator/health").permitAll()
.pathMatchers(HttpMethod.GET,"/api/products/**","/api/categories/**").hasAnyRole("ADMIN","CUSTOMER","INVENTORY_MANAGER","ORDER_MANAGER")
.pathMatchers("/api/products/**","/api/categories/**").hasAnyRole("ADMIN","INVENTORY_MANAGER")
.pathMatchers("/api/customers/**").hasAnyRole("ADMIN","ORDER_MANAGER")
.pathMatchers("/api/orders/**").hasAnyRole("ADMIN","CUSTOMER","ORDER_MANAGER")
.pathMatchers("/api/analytics/**").hasAnyRole("ADMIN","ORDER_MANAGER")
.anyExchange().authenticated()).oauth2ResourceServer(o->o.jwt(j->j.jwtAuthenticationConverter(new ReactiveJwtAuthenticationConverterAdapter(converter)))).build();}}
