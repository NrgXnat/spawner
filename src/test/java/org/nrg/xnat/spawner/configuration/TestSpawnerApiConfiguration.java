package org.nrg.xnat.spawner.configuration;

import org.nrg.framework.test.OrmTestConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@ComponentScan("org.nrg.xnat.spawner.controllers")
@Import({SpawnerConfig.class, OrmTestConfiguration.class, SerializerConfiguration.class})
public class TestSpawnerApiConfiguration {
}
