/*
 * spawner: org.nrg.xnat.spawner.configuration.DependenciesConfig
 * XNAT http://www.xnat.org
 * Copyright (c) 2016, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnat.spawner.configuration;

import org.nrg.xdat.security.XDATUserMgmtServiceImpl;
import org.nrg.xdat.security.services.RoleHolder;
import org.nrg.xdat.security.services.UserManagementServiceI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// This is strictly to let IDEA's Spring context mapping work properly. Don't load this for ANYTHING!
@Configuration
public class DependenciesConfig {
    @Bean
    public UserManagementServiceI userManagementService() {
        return new XDATUserMgmtServiceImpl();
    }

    @Bean
    public RoleHolder roleHolder() {
        return new RoleHolder();
    }
}
