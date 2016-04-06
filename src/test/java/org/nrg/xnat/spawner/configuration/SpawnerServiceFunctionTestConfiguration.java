package org.nrg.xnat.spawner.configuration;

import org.nrg.xnat.spawner.services.impl.SpawnerWorker;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@ComponentScan("org.nrg.xnat.spawner.services.impl.constants")
@Import(SerializerConfiguration.class)
public class SpawnerServiceFunctionTestConfiguration {
    @Bean
    public SpawnerWorker spawnerWorker() {
        return new SpawnerWorker();
    }
}
