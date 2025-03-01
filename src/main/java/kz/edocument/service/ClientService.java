package kz.edocument.service;

import kz.edocument.model.Client;
import kz.edocument.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;


@Service
@RequiredArgsConstructor
public class ClientService {
    private final ClientRepository clientRepository;

    public Mono<Client> createReactive(Client client) {
        return Mono.fromCallable(() -> clientRepository.save(client)).subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<Client> getByUserIdAndApiKeyReactive(Long userId, String apiKey) {
        return Mono.fromCallable(() -> clientRepository.findByUserIdAndOrganization_ApiKey(userId, apiKey).orElse(null)).subscribeOn(Schedulers.boundedElastic());
    }
}
