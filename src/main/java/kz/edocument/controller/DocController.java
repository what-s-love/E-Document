package kz.edocument.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import jakarta.validation.Valid;
import kz.edocument.dto.DocRequestDto;
import kz.edocument.dto.DocResponseDto;
import kz.edocument.security.OrganizationAuthentication;
import kz.edocument.security.OrganizationCredentialsHeader;
import kz.edocument.service.DocService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("api")
public class DocController {
    private final DocService docService;

    @PostMapping("edoc")
    @Operation(summary = "Получение электронного документа", description = "Требуемые данные передаются в теле запроса")
    @Parameter(in = ParameterIn.HEADER, name = OrganizationCredentialsHeader.HEADER_API_KEY, description = "API KEY организации")
    @Parameter(in = ParameterIn.HEADER, name = OrganizationCredentialsHeader.HEADER_API_SECRET, description = "API SECRET организации")
    public Mono<ResponseEntity<DocResponseDto>> getDocAsPdfBase64(
            @Valid @RequestBody DocRequestDto requestDto,
            @Parameter(hidden = true) Mono<OrganizationAuthentication> organizationAuthentication) {

        return organizationAuthentication.flatMap(auth -> docService.fetchDocumentAsync(requestDto, auth))
                .map(ResponseEntity::ok);
    }
}
