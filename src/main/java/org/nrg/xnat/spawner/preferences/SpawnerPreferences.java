/*
 * spawner: org.nrg.xnat.spawner.preferences.SpawnerPreferences
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnat.spawner.preferences;

import org.nrg.framework.annotations.XnatMixIn;
import org.nrg.framework.beans.ProxiedBeanMixIn;
import org.nrg.framework.services.NrgEventService;
import org.nrg.prefs.annotations.NrgPreference;
import org.nrg.prefs.annotations.NrgPreferenceBean;
import org.nrg.prefs.exceptions.InvalidPreferenceName;
import org.nrg.prefs.services.NrgPreferenceService;
import org.nrg.xdat.preferences.EventTriggeringAbstractPreferenceBean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

@NrgPreferenceBean(toolId = SpawnerPreferences.SPAWNER_TOOL_ID,
                   toolName = "XNAT Spawner Preferences",
                   description = "Manages preferences for the Spawner configuration.")
@XnatMixIn(ProxiedBeanMixIn.class)
public class SpawnerPreferences extends EventTriggeringAbstractPreferenceBean {
    public static final String SPAWNER_TOOL_ID = "spawner";

    @Autowired
    public SpawnerPreferences(final NrgPreferenceService preferenceService, final NrgEventService eventService) {
        super(preferenceService, eventService);
    }

    @NrgPreference(defaultValue = "true")
    public boolean getPurgeAndRefreshOnStartup() {
        return getBooleanValue("purgeAndRefreshOnStartup");
    }

    @SuppressWarnings("unused")
    public void setPurgeAndRefreshOnStartup(final boolean purgeAndRefreshOnStartup) {
        try {
            setBooleanValue(purgeAndRefreshOnStartup, "purgeAndRefreshOnStartup");
        } catch (InvalidPreferenceName invalidPreferenceName) {
            _log.error("Invalid preference name 'purgeAndRefreshOnStartup': something is very wrong here.");
        }
    }

    private static final Logger _log = LoggerFactory.getLogger(SpawnerPreferences.class);
}
