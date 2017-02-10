/*
 * spawner: org.nrg.xnat.spawner.configuration.HibernateSpawnerServiceTestConfiguration
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnat.spawner.configuration;

import org.nrg.framework.orm.hibernate.HibernateEntityPackageList;
import org.nrg.framework.test.OrmTestConfiguration;
import org.nrg.xnat.spawner.entities.SpawnerElement;
import org.nrg.xnat.spawner.services.SpawnerResourceLocator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@ComponentScan({"org.nrg.xnat.spawner.components", "org.nrg.xnat.spawner.repositories", "org.nrg.xnat.spawner.services.impl.hibernate"})
@Import({OrmTestConfiguration.class, BasicTestConfiguration.class})
public class HibernateSpawnerServiceTestConfiguration {
    @Bean
    public HibernateEntityPackageList spawnerServiceEntities() {
        return new HibernateEntityPackageList(SpawnerElement.class.getPackage().getName());
    }

    @Bean
    public SpawnerResourceLocator spawnerResourceLocator() {
        return new SpawnerResourceLocator();
    }
}
