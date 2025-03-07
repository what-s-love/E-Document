package kz.edocument.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@Schema(description = "Возвращаемые внешней системе данные")
public class DocResponseDto {
    @JsonProperty("session_status")
    @Schema(description = "Итоговый статус сессии", example = "Failed")
    private String sessionStatus;
    @JsonProperty("session_id")
    @Schema(description = "Идентификатор сессии", example = "10001")
    private String sessionId;
    @JsonProperty("message")
    @Schema(description = "Дополнительная информация о сессии", example = "Error: Organization with ApiKey not found")
    private String message;
    @JsonProperty("doc_type")
    @Schema(description = "Тип документа, представленный в PDF")
    private String docType;
    @JsonProperty("document")
    @Schema(description = "PDF с данными в формате base64")
    private String document;
}
