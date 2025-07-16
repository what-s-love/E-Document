package kz.edocument.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import kz.edocument.dto.AdminResponseSessionDto;
import kz.edocument.dto.PaginatedResponse;
import kz.edocument.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin")
@Tag(name = "Admin Panel", description = "Endpoints for biometrics-admin requests")
public class AdminController {
    private final AdminService adminService;

    @GetMapping("/sessions")
    @Operation(summary = "Получение сессий сервисе E-Document", description = "Все параметры запроса не обязательны, доступна фильтрация и пагинация")
    public ResponseEntity<PaginatedResponse<AdminResponseSessionDto>> getSessions(
            @Parameter(description = "Фильтрация сессий по ИИН из PersonalData успешных сессий")
            @RequestParam(required = false)
            String iin,
            @Parameter(description = "Фильтрация по идентификатору пользователя, поступившему с запросом организации")
            @RequestParam(required = false)
            Long userId,
            @Parameter(description = "Фильтрация сессий по дате 'от'")
            @RequestParam(defaultValue = "#{T(java.time.LocalDateTime).of(T(java.time.LocalDate).now().withDayOfMonth(1), T(java.time.LocalTime).MIN)}")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startDate,
            @Parameter(description = "Фильтрация сессий по дате 'до'")
            @RequestParam(defaultValue = "#{T(java.time.LocalDateTime).now()}")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime endDate,
            @Parameter(description = "Номер страницы")
            @RequestParam(defaultValue = "0")
            int page,
            @Parameter(description = "Кол. записей на странице")
            @RequestParam(defaultValue = "20")
            int size) {


        Page<AdminResponseSessionDto> sessions = adminService.getSessions(
                iin, userId, startDate, endDate, page, size);

        PaginatedResponse<AdminResponseSessionDto> response = PaginatedResponse.<AdminResponseSessionDto>builder()
                .content(sessions.getContent())
                .currentPage(page)
                .totalPages(sessions.getTotalPages())
                .totalItems(sessions.getTotalElements()).build();

        return ResponseEntity.ok(response);
    }
}
