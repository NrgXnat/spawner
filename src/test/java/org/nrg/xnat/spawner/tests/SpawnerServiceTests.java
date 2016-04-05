package org.nrg.xnat.spawner.tests;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.nrg.xnat.spawner.configuration.SpawnerServiceTestConfiguration;
import org.nrg.xnat.spawner.exceptions.CircularReferenceException;
import org.nrg.xnat.spawner.exceptions.InvalidElementIdException;
import org.nrg.xnat.spawner.services.SpawnerService;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import javax.inject.Inject;

import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertNotNull;
import static org.nrg.xnat.spawner.services.impl.constants.TestSpawnerService.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = SpawnerServiceTestConfiguration.class)
@Rollback
@Transactional
public class SpawnerServiceTests {
    @Test
    public void testSimpleResolution() throws CircularReferenceException, InvalidElementIdException {
        final String fetched = _service.fetch(SIMPLE_ID_ROOT);
        assertNotNull(fetched);
        assertEquals(SIMPLE_YAML_RESOLVED, fetched);
    }

    @Test
    public void testComplexResolution() throws CircularReferenceException, InvalidElementIdException {
        final String fetched = _service.fetch(COMPLEX_ID_ROOT);
        assertNotNull(fetched);
        assertEquals(COMPLEX_YAML_RESOLVED, fetched);
    }

    @Inject
    private SpawnerService _service;
}
