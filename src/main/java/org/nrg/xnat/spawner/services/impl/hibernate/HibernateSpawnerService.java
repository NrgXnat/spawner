package org.nrg.xnat.spawner.services.impl.hibernate;

import org.nrg.framework.orm.hibernate.AbstractHibernateEntityService;
import org.nrg.xnat.spawner.entities.SpawnerElement;
import org.nrg.xnat.spawner.exceptions.InvalidElementIdException;
import org.nrg.xnat.spawner.repositories.SpawnerElementRepository;
import org.nrg.xnat.spawner.services.SpawnerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class HibernateSpawnerService extends AbstractHibernateEntityService<SpawnerElement, SpawnerElementRepository> implements SpawnerService {

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public List<String> getAvailableSpawnerElementIds() {
        return getDao().getAvailableSpawnerElementIds();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public SpawnerElement retrieve(final String elementId) {
        return getDao().findByUniqueProperty("elementId", elementId);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public String fetch(final String elementId) throws InvalidElementIdException {
        final SpawnerElement root = retrieve(elementId);
        if (root == null) {
            return null;
        }
        final Map<String, SpawnerElement> elements = resolve(root);
        if (_log.isDebugEnabled()) {
            _log.debug("Found a total of " + elements.size() + " referenced via root element " + root.getElementId());
        }

    }

    private Map<String, SpawnerElement> resolve(final SpawnerElement element) throws InvalidElementIdException {
        final Map<String, SpawnerElement> elements = new HashMap<>();
        elements.put(element.getElementId(), element);
        if (_log.isDebugEnabled()) {
            _log.debug("Resolving element " + element.getElementId());
        }
        resolveChildren(elements, element);
        return elements;
    }

    private void resolveChildren(final Map<String, SpawnerElement> elements, final SpawnerElement element) throws InvalidElementIdException {
        final List<String> references = extractReferencedIds(element.getYaml());
        if (_log.isDebugEnabled()) {
            _log.debug("Found " + references.size() + " references in the element " + element.getElementId());
        }
        for (final String elementId : references) {
            if (!elements.containsKey(elementId)) {
                if (_log.isDebugEnabled()) {
                    _log.debug("Processing new element " + elementId);
                }
                final SpawnerElement item = retrieve(elementId);
                if (item != null) {
                    elements.put(elementId, item);
                } else {
                    throw new InvalidElementIdException("The element " + element.getElementId() + " references an unknown element " + elementId);
                }
                resolveChildren(elements, element);
            }
        }
    }

    private List<String> extractReferencedIds(final String yaml) {
        final List<String> matches = new ArrayList<>();
        final Matcher matcher = ELEMENT_REFERENCE.matcher(yaml);
        while (matcher.find()) {
            matches.add(matcher.group(1));
        }
        return matches;
    }

    private static final Logger _log = LoggerFactory.getLogger(HibernateSpawnerService.class);
    private static final Pattern ELEMENT_REFERENCE = Pattern.compile("%[(]([0-9a-zA-Z_-]+)[)]");
}
