package kz.edocument.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.List;

@Data
@Builder
@Schema(description = "Информация о сесcии Verigram")

@Setter
@RequiredArgsConstructor
@AllArgsConstructor
public class VerigramSessionDto {
    @JsonProperty("session_id")
    private String sessionId;

    @JsonProperty("person_id")
    private String personId;

    @JsonProperty("consumer_id")
    private String consumerId;

    @JsonProperty("api_version")
    private String apiVersion;

    @JsonProperty("test_session")
    private boolean testSession;

    @JsonProperty("service_name")
    private String serviceName;

    @JsonProperty("created_at")
    private OffsetDateTime createdAt;

    @JsonProperty("updated_at")
    private OffsetDateTime updatedAt;

    @JsonProperty("session_states")
    private List<String> sessionStates;

    @JsonProperty("result")
    private VerigramResultDto result;

    @JsonProperty("session_status")
    private String sessionStatus;

    @JsonProperty("tags")
    private List<String> tags;

    @JsonProperty("error")
    private String error;

    @JsonProperty("error_msg")
    private String errorMessage;
}
