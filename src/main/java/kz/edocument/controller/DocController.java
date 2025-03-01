package kz.edocument.controller;

import io.swagger.v3.oas.annotations.Operation;
import kz.edocument.dto.DocRequestDto;
import kz.edocument.dto.DocResponseDto;
import kz.edocument.service.DocService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("api")
public class DocController {
    private final DocService docService;

    @Operation(summary = "Получение электронного документа", description = "Требуемые данные передаются в теле запроса")
    @PostMapping("edoc")
    public Mono<ResponseEntity<DocResponseDto>> getDocAsPdfBase64(@RequestBody DocRequestDto requestDto) {
        return docService.fetchDocumentAsync(requestDto)
                .map(ResponseEntity::ok);
    }
}
