package org.nrg.xnat.spawner.configuration;

import org.nrg.framework.test.OrmTestConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@ComponentScan({"org.nrg.xnat.spawner.services.impl.constants", "org.nrg.xnat.spawner.repositories"})
@Import(OrmTestConfiguration.class)
public class SpawnerServiceTestConfiguration {
}
