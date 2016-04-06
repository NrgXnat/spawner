package org.nrg.xnat.spawner.configuration;

import com.fasterxml.jackson.core.util.DefaultIndenter;
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import org.nrg.framework.orm.hibernate.HibernateEntityPackageList;
import org.nrg.framework.test.OrmTestConfiguration;
import org.nrg.xnat.spawner.entities.SpawnerElement;
import org.nrg.xnat.spawner.services.impl.SpawnerWorker;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@ComponentScan({"org.nrg.xnat.spawner.services.impl.hibernate", "org.nrg.xnat.spawner.repositories"})
@Import({OrmTestConfiguration.class, SerializerConfiguration.class})
public class HibernateSpawnerServiceTestConfiguration {
    @Bean
    public HibernateEntityPackageList spawnerServiceEntities() {
        return new HibernateEntityPackageList(SpawnerElement.class.getPackage().getName());
    }

    @Bean
    public SpawnerWorker spawnerWorker() {
        return new SpawnerWorker();
    }
}
