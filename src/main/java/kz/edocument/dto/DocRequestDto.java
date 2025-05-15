package kz.edocument.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@Builder
@Schema(description = "Полученные от клиента данные")
public class DocRequestDto {
    @NotNull(message = "Необходим уникальный 6-значный код документа")
    @Size(min = 6, max = 6, message = "Код должен содержать 6 знаков")
    @Pattern(regexp = "\\d{6}", message = "Код должен состоять только из цифр")
    @Schema(description = "Уникальный код документа", example = "657819")
    @JsonProperty("code")
    private String code;
    @NotNull(message = "Поле user_id является обязательным")
    @Schema(description = "ID пользователя внешней системы", example = "1122")
    @JsonProperty("user_id")
    private Long userId;
}
