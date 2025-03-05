package kz.edocument.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.OffsetDateTime;

@Data
@Builder
@Schema(description = "Результат запроса к Verigram")

@Setter
@RequiredArgsConstructor
@AllArgsConstructor
public class VerigramResultDto {
    @JsonProperty("created_at")
    private OffsetDateTime createdAt;

    @JsonProperty("created_by")
    private String createdBy;

    @JsonProperty("service_status")
    private String serviceStatus;

    @JsonProperty("service_name")
    private String serviceName;

    @JsonProperty("document")
    private VerigramDocumentDto document;
}
