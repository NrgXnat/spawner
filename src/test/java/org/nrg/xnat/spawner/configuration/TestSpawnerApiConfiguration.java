package org.nrg.xnat.spawner.configuration;

import org.nrg.framework.orm.hibernate.HibernateEntityPackageList;
import org.nrg.framework.test.OrmTestConfiguration;
import org.nrg.xnat.spawner.entities.SpawnerElement;
import org.nrg.xnat.spawner.services.SpawnerResourceLocator;
import org.nrg.xnat.spawner.services.impl.SpawnerWorker;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@ComponentScan({"org.nrg.xnat.spawner.rest", "org.nrg.xnat.spawner.services.impl.hibernate", "org.nrg.xnat.spawner.repositories"})
@Import({OrmTestConfiguration.class, SerializerConfiguration.class})
public class TestSpawnerApiConfiguration {
    @Bean
    public HibernateEntityPackageList spawnerServiceEntities() {
        return new HibernateEntityPackageList(SpawnerElement.class.getPackage().getName());
    }

    @Bean
    public SpawnerWorker spawnerWorker() {
        return new SpawnerWorker();
    }

    @Bean
    public SpawnerResourceLocator spawnerResourceLocator() {
        return new SpawnerResourceLocator();
    }
}
