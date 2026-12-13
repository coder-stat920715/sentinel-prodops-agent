package com.prodops.sentinel.seed;

import com.prodops.sentinel.domain.Domain;
import com.prodops.sentinel.entity.IncidentEntity;
import com.prodops.sentinel.repository.IncidentRepository;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;

@Configuration
public class DemoDataInitializer {
    @Bean
    ApplicationRunner seed(IncidentRepository repo) {
        return args -> {
            if (repo.count() > 0) return;
            String[][] rows = {{"DEMO-1", "claims-service", "P1"}, {"DEMO-2", "billing-service", "P2"}, {"DEMO-3", "quote-service", "P2"}};
            for (var r : rows) {
                var e = new IncidentEntity();
                e.id = r[0]; e.serviceName = r[1]; e.severity = Domain.Severity.valueOf(r[2]); e.owner = "Asha";
                repo.save(e);
            }
        };
    }
}
