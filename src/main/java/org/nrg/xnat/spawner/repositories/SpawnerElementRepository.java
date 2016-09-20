/*
 * spawner: org.nrg.xnat.spawner.repositories.SpawnerElementRepository
 * XNAT http://www.xnat.org
 * Copyright (c) 2016, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnat.spawner.repositories;

import org.hibernate.Query;
import org.nrg.framework.exceptions.NrgServiceError;
import org.nrg.framework.exceptions.NrgServiceRuntimeException;
import org.nrg.framework.orm.hibernate.AbstractHibernateDAO;
import org.nrg.xnat.spawner.entities.SpawnerElement;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@SuppressWarnings({"unchecked", "JpaQlInspection"})
@Repository
public class SpawnerElementRepository extends AbstractHibernateDAO<SpawnerElement> {
    public List<String> getNamespaces() {
        final Query query = getSession().createQuery("select distinct namespace from SpawnerElement order by namespace");
        return (List<String>) query.list();
    }

    public List<String> getNamespaceElementIds(final String namespace) {
        final Query query = getSession().createQuery("select distinct elementId from SpawnerElement where namespace = :namespace order by elementId");
        query.setString("namespace", namespace);
        return (List<String>) query.list();
    }

    public List<SpawnerElement> getNamespaceElements(final String namespace) {
        final Query query = getSession().createQuery("from SpawnerElement where namespace = :namespace order by elementId");
        query.setString("namespace", namespace);
        return (List<SpawnerElement>) query.list();
    }

    public SpawnerElement getElement(final String namespace, final String elementId) {
        final Map<String, Object> properties = new HashMap<>();
        properties.put("namespace", namespace);
        properties.put("elementId", elementId);
        final List<SpawnerElement> values = findByProperties(properties);
        if (values == null || values.size() == 0) {
            return null;
        }
        if (values.size() > 1) {
            throw new NrgServiceRuntimeException(NrgServiceError.ConfigurationError, "Something weird happened because two elements have the same namespace (" + namespace + ") and element ID (" + elementId + "). This shouldn't be allowed by the database.");
        }
        return values.get(0);
    }
}
