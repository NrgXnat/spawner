package org.nrg.xnat.spawner.services;

import org.nrg.framework.utilities.AbstractXnatResourceLocator;

import java.util.List;

@SuppressWarnings("unused")
public class SpawnerResourceLocator extends AbstractXnatResourceLocator {
    public SpawnerResourceLocator() {
        super(SpawnerService.DEFAULT_SPAWNER_LOCATOR_PATTERN);
    }

    public SpawnerResourceLocator(final String pattern) {
        super(pattern);
    }

    public SpawnerResourceLocator(final List<String> patterns) {
        super(patterns);
    }
}
