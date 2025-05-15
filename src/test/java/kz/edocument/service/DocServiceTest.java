package kz.edocument.service;

import kz.edocument.dto.DocRequestDto;
import kz.edocument.dto.VerigramDocumentDto;
import kz.edocument.dto.VerigramResultDto;
import kz.edocument.dto.VerigramSessionDto;
import kz.edocument.enums.SessionStatus;
import kz.edocument.exception.OrganizationNotFoundException;
import kz.edocument.model.Client;
import kz.edocument.model.Organization;
import kz.edocument.model.PersonalData;
import kz.edocument.model.Session;
import kz.edocument.repository.PersonalDataRepository;
import kz.edocument.security.OrganizationAuthentication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;
import java.util.Base64;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocServiceTest {

    @Mock
    private OrganizationService organizationService;
    @Mock
    private ClientService clientService;
    @Mock
    private SessionService sessionService;
    @Mock
    private VerigramService verigramService;
    @Mock
    private PdfService pdfService;
    @Mock
    private PersonalDataRepository dataRepository;

    @InjectMocks
    private DocService docService;

    private OrganizationAuthentication auth;
    private DocRequestDto requestDto;
    private Organization organization;
    private Client client;
    private Session session;
    private VerigramSessionDto verigramResponse;
    private VerigramDocumentDto documentDto;
    private PersonalData personalData;

    @BeforeEach
    void setUp() {
        auth = new OrganizationAuthentication("test-api-key", "test-api-secret");

        requestDto = DocRequestDto.builder()
                .userId(123L)
                .code("123456")
                .build();

        organization = Organization.builder()
                .id(1L)
                .name("Test Organization")
                .apiKey("test-api-key")
                .build();

        client = Client.builder()
                .id(2L)
                .userId(123L)
                .organization(organization)
                .createdAt(LocalDateTime.now())
                .build();

        session = Session.builder()
                .id(3L)
                .userId(123L)
                .code("123456")
                .status(SessionStatus.NEW.toString())
                .organization(organization)
                .createdAt(LocalDateTime.now())
                .build();

        documentDto = VerigramDocumentDto.builder()
                .docType("Passport")
                .iin("123456789012")
                .facePicture(Base64.getEncoder().encodeToString("image-data".getBytes()))
                .build();


        verigramResponse = VerigramSessionDto.builder()
                .sessionId("verigram-session-id")
                .result(VerigramResultDto.builder().document(documentDto).build())
                .build();

        personalData = PersonalData.builder()
                .clientId(client.getId())
                .session(session)
                .sessionIdVerigram(verigramResponse.getSessionId())
                .facePhoto(documentDto.getFacePicture())
                .docType(documentDto.getDocType())
                .iin(documentDto.getIin())
                .createdAt(LocalDateTime.now())
                .build();
    }

/*
    @Test
    void fetchDataAsync_VerigramFailed() {
        // Mocking the necessary services
        when(organizationService.getOrganizationByApiKeyReactive(requestDto.getApiKey())).thenReturn(Mono.just(organization));
        when(clientService.getByUserIdAndApiKeyReactive(requestDto.getUserId(), requestDto.getApiKey())).thenReturn(Mono.just(client));
        when(sessionService.createReactive(any(Session.class))).thenReturn(Mono.just(session));

        when(verigramService.fetchDataAsync(requestDto, client.getId()))
                .thenReturn(Mono.just(VerigramSessionDto.builder()
                        .sessionStatus(SessionStatus.FAILED.getStatus())
                        .sessionId(session.getId().toString())
                        .errorMessage("Access code not found or not active")
                        .result(null)
                        .build()));


        when(sessionService.changeStatusReactive(any(Session.class), eq(SessionStatus.FAILED)))
                .thenReturn(Mono.empty());

        StepVerifier.create(docService.fetchDocumentAsync(requestDto))
                .expectNextMatches(response -> response.getSessionStatus().equals(SessionStatus.FAILED.getStatus())
                        && response.getSessionId().equals(session.getId().toString())
                        && response.getMessage().contains("Access code not found or not active"))
                .verifyComplete();

        verify(organizationService).getOrganizationByApiKeyReactive(requestDto.getApiKey());
        verify(clientService).getByUserIdAndApiKeyReactive(requestDto.getUserId(), requestDto.getApiKey());
        verify(sessionService).createReactive(any(Session.class));
        verify(verigramService).fetchDataAsync(requestDto, client.getId());
        verify(pdfService).createPdf(documentDto);
        verify(dataRepository).save(any(PersonalData.class));
    }
*/

    @Test
    void fetchDataAsync_OrganizationNotFound() {
        when(organizationService.getOrganizationByApiKeyReactive(auth.getPrincipal().toString())).thenReturn(Mono.empty());

        StepVerifier.create(docService.fetchDocumentAsync(requestDto, auth))
                .expectError(OrganizationNotFoundException.class)
                .verify();

        verify(organizationService).getOrganizationByApiKeyReactive(auth.getPrincipal().toString());
        verifyNoMoreInteractions(clientService, sessionService, verigramService, pdfService, dataRepository);
    }

/*
    @Test
    void fetchDataAsync_VerigramError() {
        when(organizationService.getOrganizationByApiKeyReactive(requestDto.getApiKey())).thenReturn(Mono.just(organization));
        when(clientService.getByUserIdAndApiKeyReactive(requestDto.getUserId(), requestDto.getApiKey())).thenReturn(Mono.just(client));
        when(sessionService.createReactive(any(Session.class))).thenReturn(Mono.just(session));
        when(verigramService.fetchDataAsync(requestDto, client.getId())).thenReturn(Mono.error(new VerigramException("Verigram error", session)));
        when(sessionService.changeStatusReactive(session, SessionStatus.FAILED)).thenReturn(Mono.empty());

        StepVerifier.create(docService.fetchDocumentAsync(requestDto))
                .expectNextMatches(response -> response.getSessionStatus().equals(SessionStatus.FAILED.getStatus())
                        && response.getSessionId().equals(session.getId().toString())
                        && response.getMessage().contains("Verigram error"))
                .verifyComplete();

        verify(sessionService).changeStatusReactive(session, SessionStatus.FAILED);
    }
*/
}