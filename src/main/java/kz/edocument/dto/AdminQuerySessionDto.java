package kz.edocument.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
@Schema(description = "Возвращаемые в панель администратора данные")
public class AdminQuerySessionDto {
    @JsonProperty("id")
    @Schema(description = "Идентификатор сессии", example = "123456")
    private Long sessionId;
    @JsonProperty("user_id")
    @Schema(description = "Идентификатор пользователя", example = "112233")
    private Long userId;
    @JsonProperty("created_at")
    @Schema(description = "Время создания сессии", example = "2025-05-05 05:05:05")
    private LocalDateTime createdAt;
    @JsonProperty("status")
    @Schema(description = "Статус сессии", example = "SUCCESS")
    private String status;
    @JsonProperty("session_id_verigram")
    @Schema(description = "Статус сессии Verigram", example = "...")
    private String sessionIdVerigram;
    @JsonProperty("iin")
    @Schema(description = "ИИН пользователя", example = "...")
    private String iin;
    @JsonProperty("doc_type")
    @Schema(description = "Тип полученного документа", example = "1")
    private String docType;
    @JsonProperty("organization_name")
    @Schema(description = "Наименование организации", example = "Fonbet")
    private String organizationName;

    public AdminQuerySessionDto(Long sessionId,
                                Long userId,
                                LocalDateTime createdAt,
                                String status,
                                String sessionIdVerigram,
                                String iin,
                                String docType,
                                String organizationName) {
        this.sessionId = sessionId;
        this.userId = userId;
        this.createdAt = createdAt;
        this.status = status;
        this.sessionIdVerigram = sessionIdVerigram;
        this.iin = iin;
        this.docType = docType;
        this.organizationName = organizationName;
    }
}
