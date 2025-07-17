package kz.edocument.service;

import kz.edocument.dto.AdminResponseSessionDto;
import kz.edocument.repository.SessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminService {
    private final SessionRepository sessionRepository;

    public Page<AdminResponseSessionDto> getSessions(
            String iin, Long userId, LocalDateTime startDate, LocalDateTime endDate, int page, int size) {
        log.info("Из панели администратора поступил запрос по сессиям с параметрами: " +
                        "iin={}, userId={}, startDate={}, endDate={}, page={}, size={}",
                iin, userId, startDate, endDate, page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        return sessionRepository.findSessions(iin, userId, startDate, endDate, pageable);
    }
}
