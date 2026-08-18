package re.dgnl.Session04_HW_03.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import re.dgnl.Session04_HW_03.model.IncidentReport;

public interface IncidentRepository extends JpaRepository<IncidentReport, Long> {
}
