package kz.edocument.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import kz.edocument.dto.AdminQuerySessionDto;
import kz.edocument.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin")
@Tag(name = "Admin Panel", description = "Endpoints for biometrics-admin requests")
public class AdminController {
    private final AdminService adminService;

    @GetMapping("/sessions")
    public Flux<AdminQuerySessionDto> getSessionsByIin(@RequestParam String iin) {
        return adminService
                .getSessionsByIin(iin);
    }
}
