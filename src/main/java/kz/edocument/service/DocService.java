package kz.edocument.service;

import jakarta.annotation.PostConstruct;
import kz.edocument.dto.DocRequestDto;
import kz.edocument.dto.DocResponseDto;
import kz.edocument.dto.VerigramDocumentDto;
import kz.edocument.enums.SessionStatus;
import kz.edocument.exception.OrganizationNotFoundException;
import kz.edocument.exception.VerigramException;
import kz.edocument.model.Client;
import kz.edocument.model.PersonalData;
import kz.edocument.model.Session;
import kz.edocument.repository.PersonalDataRepository;
import kz.edocument.security.OrganizationAuthentication;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.LocalDateTime;
import java.util.Base64;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocService {
    private final SessionService sessionService;
    private final VerigramService verigramService;
    private final ClientService clientService;
    private final PersonalDataRepository dataRepository;
    private final OrganizationService organizationService;
    private final PdfService pdfService;

    @PostConstruct
    public void init() {
        log.info("DocService создан!");
    }

    public Mono<DocResponseDto> fetchDocumentAsync(DocRequestDto requestDto, OrganizationAuthentication auth) {
        log.info("Начало метода fetchDataAsync");
        log.info("Запрос на получение документа от organization_id={} для пользователя c user_id={}", auth.getOrganizationId(), requestDto.getUserId());

        return Mono.defer(() ->
                organizationService.getOrganizationByApiKeyReactive(auth.getPrincipal().toString())
                        .switchIfEmpty(Mono.error(new OrganizationNotFoundException("Organization with ApiKey not found")))
                        .flatMap(organization ->
                                clientService.getByUserIdAndApiKeyReactive(requestDto.getUserId(), auth.getPrincipal().toString())
                                        .switchIfEmpty(clientService.createReactive(
                                                Client.builder()
                                                        .userId(requestDto.getUserId())
                                                        .organization(organization)
                                                        .createdAt(LocalDateTime.now())
                                                        .build()))
                                        .flatMap(client ->
                                                sessionService.createReactive(
                                                                Session.builder()
                                                                        .userId(requestDto.getUserId())
                                                                        .code(requestDto.getCode())
                                                                        .status(SessionStatus.NEW.toString())
                                                                        .organization(organization)
                                                                        .createdAt(LocalDateTime.now())
                                                                        .build())
                                                        .flatMap(newSession ->
                                                                {
                                                                    return verigramService.fetchDataAsync(requestDto, client.getId())
                                                                            .flatMap(verigramResponse -> {
                                                                                if (verigramResponse.getError() != null) {
                                                                                    return Mono.error(new VerigramException(verigramResponse.getError(), newSession));
                                                                                } else if (verigramResponse.getErrorMessage() != null) {
                                                                                    return Mono.error(new VerigramException(verigramResponse.getErrorMessage(), newSession));
                                                                                }

                                                                                return sessionService.changeStatusReactive(newSession, SessionStatus.SUCCESS)
                                                                                        .then(Mono.defer(() -> {
                                                                                            VerigramDocumentDto document = verigramResponse.getResult().getDocument();

                                                                                            byte[] pdfBytes = pdfService.createDocument(document, newSession);
                                                                                            String base64Pdf = Base64.getEncoder().encodeToString(pdfBytes);

                                                                                            PersonalData personalData = PersonalData.builder()
                                                                                                    .clientId(client.getId())
                                                                                                    .session(newSession)
                                                                                                    .sessionIdVerigram(verigramResponse.getSessionId())
                                                                                                    .facePhoto(document.getFacePicture())
                                                                                                    .docType(document.getDocType())
                                                                                                    .pdf(base64Pdf)
                                                                                                    .iin(document.getIin())
                                                                                                    .data(document.toString())
                                                                                                    .createdAt(LocalDateTime.now())
                                                                                                    .build();

                                                                                            return Mono.fromCallable(() -> dataRepository.save(personalData))
                                                                                                    .subscribeOn(Schedulers.boundedElastic())
                                                                                                    .map(savedData -> DocResponseDto.builder()
                                                                                                            .sessionStatus(SessionStatus.SUCCESS.getStatus())
                                                                                                            .sessionId(newSession.getId().toString())
                                                                                                            .message("Запрос успешно выполнен")
                                                                                                            .docType(document.getDocType())
                                                                                                            .document(base64Pdf)
                                                                                                            .build());
                                                                                        })
                                                                                        .onErrorResume(ex -> {
                                                                                            log.error("Ошибка обработки полученных данных: {}", ex.getMessage(), ex);
                                                                                            return sessionService.changeStatusReactive(newSession, SessionStatus.FAILED)
                                                                                                    .then(Mono.just(DocResponseDto.builder()
                                                                                                            .sessionStatus(SessionStatus.FAILED.getStatus())
                                                                                                            .sessionId(newSession.getId().toString())
                                                                                                            .message("Ошибка обработки полученных данных")
                                                                                                            .docType(verigramResponse.getResult().getDocument().getDocType())
                                                                                                            .document(null)
                                                                                                            .build()));
                                                                                        }));
                                                                            })
                                                                            .onErrorResume(ex -> {
                                                                                log.error("Ошибка в fetchDataAsync: {}", ex.getMessage(), ex);
                                                                                return sessionService.changeStatusReactive(newSession, SessionStatus.FAILED)
                                                                                        .then(Mono.just(DocResponseDto.builder()
                                                                                                .sessionStatus(SessionStatus.FAILED.getStatus())
                                                                                                .sessionId(newSession.getId().toString())
                                                                                                .message("Ошибка получения электронного документа")
                                                                                                .document(null)
                                                                                                .build()));
                                                                            });
                                                                }
                                                        )
                                        )
                        )
        );
    }
}
