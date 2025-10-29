package incident.incidentresponse.repository;

import incident.incidentresponse.entity.IncidentType;
import incident.incidentresponse.entity.Playbook;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PlaybookRepository extends JpaRepository<Playbook, Long> {
    Optional<Playbook> findByType(IncidentType type);
}