package org.nrg.xnat.spawner.repositories;

import org.hibernate.Query;
import org.nrg.framework.orm.hibernate.AbstractHibernateDAO;
import org.nrg.xnat.spawner.entities.SpawnerElement;
import org.springframework.stereotype.Repository;

import java.util.List;

@SuppressWarnings("unchecked")
@Repository
public class SpawnerElementRepository extends AbstractHibernateDAO<SpawnerElement> {
    public List<String> getAvailableSpawnerElementIds() {
        @SuppressWarnings("JpaQlInspection")
        final Query query = getSession().createQuery("select distinct elementId from SpawnerElement");
        return (List<String>) query.list();
    }
}
