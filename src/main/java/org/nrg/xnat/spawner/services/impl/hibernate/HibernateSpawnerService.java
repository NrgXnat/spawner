package org.nrg.xnat.spawner.services.impl.hibernate;

import org.nrg.xnat.spawner.entities.SpawnerElement;
import org.nrg.xnat.spawner.exceptions.CircularReferenceException;
import org.nrg.xnat.spawner.exceptions.InvalidElementIdException;
import org.nrg.xnat.spawner.services.impl.AbstractSpawnerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HibernateSpawnerService extends AbstractSpawnerService {
    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public List<String> getAvailableSpawnerElementIds() {
        final List<String> elementIds = getDao().getAvailableSpawnerElementIds();
        if (_log.isDebugEnabled()) {
            _log.debug("Fetching available spawner element IDs, found " + elementIds.size() + " total.");
        }
        return elementIds;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public SpawnerElement retrieve(final String elementId) {
        if (_log.isDebugEnabled()) {
            _log.debug("Retrieving element " + elementId);
        }
        return getDao().findByUniqueProperty("elementId", elementId);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public String fetch(final String elementId) throws InvalidElementIdException, CircularReferenceException {
        if (_log.isDebugEnabled()) {
            _log.debug("Fetching element " + elementId);
        }
        return super.fetch(elementId);
    }

    private static final Logger _log = LoggerFactory.getLogger(HibernateSpawnerService.class);
}
