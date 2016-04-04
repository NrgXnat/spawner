package org.nrg.xnat.spawner.services;

import org.nrg.framework.orm.hibernate.BaseHibernateService;
import org.nrg.xnat.spawner.entities.SpawnerElement;
import org.nrg.xnat.spawner.exceptions.CircularReferenceException;
import org.nrg.xnat.spawner.exceptions.InvalidElementIdException;

import java.util.List;

public interface SpawnerService extends BaseHibernateService<SpawnerElement> {
    /**
     * This retrieves the ID of all available spawner elements defined in the system.
     *
     * @return A list containing all of the available spawner elements.
     */
    List<String> getAvailableSpawnerElementIds();

    /**
     * Returns the element with the indicated ID.
     *
     * @param elementId The ID of the element to retrieve.
     * @return The requested element if it exists, null otherwise.
     */
    SpawnerElement retrieve(final String elementId);

    /**
     * Fetches a fully resolved spawner element from the system. Fetching an element differs from simply {@link
     * #retrieve(String) retrieving} an element, since all references to dependent elements are resolved, meaning that
     * fetching an element implies fetching the requested element <em>and</em> all elements referenced by the requested
     * element <em>and</em> all elements referenced by those elements and so on, until the UI element is fully resolved.
     * Circular references result in a {@link CircularReferenceException}.
     *
     * @param elementId The ID of the element to resolve and return.
     * @return The fully resolved spawner element.
     * @throws CircularReferenceException When an element is referenced more than once within the same branch.
     */
    String fetch(final String elementId) throws CircularReferenceException, InvalidElementIdException;
}
