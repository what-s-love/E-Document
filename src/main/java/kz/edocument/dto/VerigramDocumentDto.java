package kz.edocument.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Data
@Builder
@Schema(description = "Полученные от Verigram данные документа")

@Setter
@RequiredArgsConstructor
@AllArgsConstructor
public class VerigramDocumentDto {
    @JsonProperty("face_picture")
    private String facePicture; // Фото в Base64
    @JsonProperty("first_name")
    private String firstName;
    @JsonProperty("last_name")
    private String lastName;
    @JsonProperty("middle_name")
    private String middleName;
    @JsonProperty("patronymic")
    private String patronymic;
    @JsonProperty("id_number")
    private String idNumber;
    @JsonProperty("doc_number")
    private String docNumber;
    @JsonProperty("iin")
    private String iin;
    @JsonProperty("birth_date")
    private String birthDate;
    @JsonProperty("birth_place")
    private String birthPlace;
    @JsonProperty("doc_type")
    private String docType;
    @JsonProperty("issue_date")
    private String issueDate;
    @JsonProperty("issuer")
    private String issuer;
    @JsonProperty("due_date")
    private String dueDate;
    @JsonProperty("ethnicity")
    private String ethnicity;
    @JsonProperty("gender")
    private String gender;
    @JsonProperty("mrz_country")
    private String mrzCountry;
    @JsonProperty("mrz_first_name")
    private String mrzFirstName;
    @JsonProperty("mrz_last_name")
    private String mrzLastName;
}
