package kz.edocument.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "SESSIONS")
public class Session {
    @Id
    @Column(name = "ID", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotNull
    @Column(name = "USER_ID", nullable = false)
    private Long userId;
    @NotNull
    @Column(name = "CODE", nullable = false)
    private Integer code;
    @Column(name = "STATUS")
    private String status;
    @NotNull
    @Column(name = "CREATED_AT", nullable = false)
    private LocalDateTime createdAt;
    @OneToOne(mappedBy = "session")
    private PersonalData data;
    @ManyToOne
    @JoinColumn(name = "ORGANIZATION_ID")
    private Organization organization;
}
