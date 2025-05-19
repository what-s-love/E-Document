package kz.edocument.security;

import kz.edocument.service.OrganizationService;
import kz.edocument.security.PasswordEncoder;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.function.Function;

@Component
public class AuthenticationManager implements ReactiveAuthenticationManager {
    private final OrganizationService organizationService;
//    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthenticationManager(
            OrganizationService organizationService,
//            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.organizationService = organizationService;
//        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Mono<Authentication> authenticate(Authentication authentication) {
        if (authentication instanceof OrganizationAuthentication auth) {
            return Mono
                    .fromSupplier(() -> auth)
                    .flatMap(a -> organizationService
                            .getOrganizationByApiKeyReactive(a.getPrincipal().toString())
                            .filter(organization -> passwordEncoder.isMatches(a.getCredentials().toString(), organization.getApiSecret()))
                            .doOnNext(organization -> a.setOrganizationId(organization.getId()))
                            .map(organization -> a))
                    .doOnNext(a -> a.setAuthenticated(true))
                    .switchIfEmpty(Mono.error(new BadCredentialsException("Bad credentials")))
                    .map(Function.identity());
        }

/*
        if (authentication instanceof UsernamePasswordAuthenticationToken auth) {
            return Mono
                    .fromSupplier(() -> auth)
                    .flatMap(a -> userRepository
                            .findByLogin(auth.getPrincipal().toString())
                            .filter(user -> passwordEncoder.isMatches(a.getCredentials().toString(), user.getPassword())))
                    .switchIfEmpty(Mono.error(new BadCredentialsException("Bad credentials")))
                    .map(user -> UsernamePasswordAuthenticationToken.authenticated(
                            user.getLogin(),
                            user.getPassword(),
                            List.of(new SimpleGrantedAuthority(user.getRole().name()))));
        }
*/

        return Mono.error(new AuthenticationCredentialsNotFoundException("Credentials not found"));
    }
}
