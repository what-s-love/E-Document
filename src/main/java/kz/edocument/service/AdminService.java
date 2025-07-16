package kz.edocument.service;

import kz.edocument.dto.AdminResponseSessionDto;
import kz.edocument.repository.SessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final SessionRepository sessionRepository;

    public Page<AdminResponseSessionDto> getSessions(
            String iin, Long userId, LocalDateTime startDate, LocalDateTime endDate, int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        return sessionRepository.findSessions(iin, userId, startDate, endDate, pageable);
    }
}
