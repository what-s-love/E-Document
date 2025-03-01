package kz.edocument.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
    @Schema(description = "Уникальный код документа", example = "657819")
    @JsonProperty("code")
    private Integer code;
    @NotNull(message = "Поле user_id является обязательным")
    @Schema(description = "ID пользователя внешней системы", example = "1122")
    @JsonProperty("user_id")
    private Long userId;
    @NotBlank(message = "Поле API_key является обязательным")
    @Schema(description = "API_key ", example = "9876f21c-1234-5678-9012-pacm41foo46d")
    @JsonProperty("api_key")
    private String apiKey;
    @NotBlank(message = "Поле API_secret является обязательным")
    @Schema(description = "API_secret", example = "f9aa1996bcg7b556boo772420e9e0e94")
    @JsonProperty("api_secret")
    private String apiSecret;
}
