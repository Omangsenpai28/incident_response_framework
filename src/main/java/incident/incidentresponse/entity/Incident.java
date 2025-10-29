package incident.incidentresponse.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
public class Incident {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String description;
    @Enumerated(EnumType.STRING)
    private IncidentType type;
    @Enumerated(EnumType.STRING)
    private IncidentStatus status = IncidentStatus.REPORTED;
    @Enumerated(EnumType.STRING)
    private Priority priority = Priority.LOW;
    private int riskScore = 0;
    private String suspectIp;
    @Lob
    private String threatIntel;
    private String reportedBy;
    private String assignedTo;
    private LocalDateTime reportedDate = LocalDateTime.now();
    private LocalDateTime detectedAt;
    private LocalDateTime acknowledgedAt;
    private LocalDateTime resolvedAt;
    private LocalDateTime updatedDate;
}