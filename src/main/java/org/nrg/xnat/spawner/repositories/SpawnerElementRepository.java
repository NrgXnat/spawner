/*
 * spawner: org.nrg.xnat.spawner.repositories.SpawnerElementRepository
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnat.spawner.repositories;

import org.apache.commons.collections.CollectionUtils;
import org.nrg.framework.exceptions.NrgServiceError;
import org.nrg.framework.exceptions.NrgServiceRuntimeException;
import org.nrg.framework.generics.GenericUtils;
import org.nrg.framework.orm.hibernate.AbstractHibernateDAO;
import org.nrg.xnat.spawner.entities.SpawnerElement;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class SpawnerElementRepository extends AbstractHibernateDAO<SpawnerElement> {
    public List<String> getNamespaces() {
        return GenericUtils.convertToTypedList(getSession().createQuery(QUERY_DISTINCT_NAMESPACES).list(), String.class);
    }

    public List<String> getNamespaceElementIds(final String namespace) {
        return GenericUtils.convertToTypedList(getSession().createQuery(QUERY_DISTINCT_ELEMENT_IDS_FOR_NAMESPACE).setString(PARAM_NAMESPACE, namespace).list(), String.class);
    }

    public List<SpawnerElement> getNamespaceElements(final String namespace) {
        return GenericUtils.convertToTypedList(getSession().createQuery(QUERY_ELEMENT_IDS_FOR_NAMESPACE).setString(PARAM_NAMESPACE, namespace).list(), SpawnerElement.class);
    }

    public SpawnerElement getElement(final String namespace, final String elementId) {
        final Map<String, Object> properties = new HashMap<>();
        properties.put(PARAM_NAMESPACE, namespace);
        properties.put(PARAM_ELEMENT_ID, elementId);
        final List<SpawnerElement> values = findByProperties(properties);
        if (CollectionUtils.isEmpty(values)) {
            return null;
        }
        if (values.size() > 1) {
            throw new NrgServiceRuntimeException(NrgServiceError.ConfigurationError, "Something weird happened because two elements have the same namespace (" + namespace + ") and element ID (" + elementId + "). This shouldn't be allowed by the database.");
        }
        return values.get(0);
    }

    private static final String QUERY_DISTINCT_NAMESPACES                = "select distinct namespace from SpawnerElement order by namespace";
    private static final String QUERY_DISTINCT_ELEMENT_IDS_FOR_NAMESPACE = "select distinct elementId from SpawnerElement where namespace = :namespace order by elementId";
    private static final String QUERY_ELEMENT_IDS_FOR_NAMESPACE          = "from SpawnerElement where namespace = :namespace order by elementId";
    private static final String PARAM_NAMESPACE                          = "namespace";
    private static final String PARAM_ELEMENT_ID                         = "elementId";
}
