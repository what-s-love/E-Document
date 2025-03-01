package kz.edocument.service;

import kz.edocument.model.Organization;
import kz.edocument.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
@RequiredArgsConstructor
public class OrganizationService {
    private final OrganizationRepository organizationRepository;

    public Mono<Organization> getOrganizationByApiKeyReactive(String apiKey) {
        return Mono.fromCallable(() -> organizationRepository.findByApiKey(apiKey).orElse(null))
                .subscribeOn(Schedulers.boundedElastic());
    }
}
