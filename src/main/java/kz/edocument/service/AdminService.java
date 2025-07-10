package kz.edocument.service;

import kz.edocument.dto.AdminQuerySessionDto;
import kz.edocument.repository.SessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final SessionRepository sessionRepository;

    public Flux<AdminQuerySessionDto> getSessionsByIin(String iin) {
        return Flux.fromIterable(sessionRepository.findByData_Iin(iin));
    }
}
