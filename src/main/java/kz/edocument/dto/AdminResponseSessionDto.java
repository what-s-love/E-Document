package kz.edocument.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.TimeZone;

@Getter
@Setter
@Schema(description = "Возвращаемые в панель администратора данные")
public class AdminResponseSessionDto {
    @Schema(description = "Идентификатор сессии", example = "123456")
    private Long sessionId;
    @Schema(description = "Идентификатор пользователя", example = "112233")
    private Long userId;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSX", timezone = "Asia/Almaty")
    @Schema(description = "Время создания сессии", example = "2025-05-05 05:05:05")
    private OffsetDateTime createdAt;
    @Schema(description = "Статус сессии", example = "SUCCESS")
    private String status;
    @Schema(description = "Статус сессии Verigram", example = "...")
    private String sessionIdVerigram;
    @Schema(description = "ИИН пользователя", example = "...")
    private String iin;
    @Schema(description = "Тип полученного документа", example = "1")
    private String docType;
    @Schema(description = "Наименование организации", example = "Fonbet")
    private String organizationName;

    public AdminResponseSessionDto(Long sessionId,
                                   Long userId,
                                   LocalDateTime createdAt,
                                   String status,
                                   String sessionIdVerigram,
                                   String iin,
                                   String docType,
                                   String organizationName) {
        this.sessionId = sessionId;
        this.userId = userId;
        this.createdAt = createdAt.atZone(ZoneId.of("Asia/Almaty")).toOffsetDateTime();
        this.status = status;
        this.sessionIdVerigram = sessionIdVerigram;
        this.iin = iin;
        this.docType = docType;
        this.organizationName = organizationName;
    }
}
