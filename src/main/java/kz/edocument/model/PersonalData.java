package kz.edocument.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "PERSONAL_DATA")
public class PersonalData {
    @Id
    @Column(name = "ID", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotNull
    @Column(name = "CLIENT_ID", nullable = false)
    private Long clientId;
    @NotNull
    @Column(name = "SESSION_ID_VERIGRAM", nullable = false)
    private String sessionIdVerigram;
    @Column(name = "FACE_PHOTO", columnDefinition = "TEXT")
    private String facePhoto;
    @NotEmpty
    @Column(name = "DOC_TYPE", nullable = false)
    private String docType;
    @NotNull
    @Column(name = "DOC_PDF", nullable = false, columnDefinition = "TEXT")
    private String pdf;
    @NotEmpty
    @Column(name = "IIN", nullable = false)
    private String iin;
    @NotNull
    @Column(name = "DATA", nullable = false, columnDefinition = "TEXT")
    private String data;
    @NotNull
    @Column(name = "CREATED_AT", nullable = false)
    private LocalDateTime createdAt;
    @OneToOne
    @JoinColumn(name = "SESSION_ID", nullable = false)
    private Session session;
}
