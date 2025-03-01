package kz.edocument.service;

import kz.edocument.enums.SessionStatus;
import kz.edocument.model.Session;
import kz.edocument.repository.SessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
@RequiredArgsConstructor
public class SessionService {
    private final SessionRepository sessionRepository;

    public Mono<Session> createReactive(Session newSession) {
        return Mono.fromCallable(() -> sessionRepository.save(newSession))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<Void> changeStatusReactive(Session session, SessionStatus sessionStatus) {
        return Mono.fromRunnable(() -> sessionRepository.updateStatusById(sessionStatus.toString(), session.getId()))
                .subscribeOn(Schedulers.boundedElastic())
                .then();
    }
}
