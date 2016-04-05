package org.nrg.xnat.spawner.tests;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.nrg.xnat.spawner.configuration.BasicTestConfiguration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import javax.inject.Inject;
import javax.inject.Named;
import java.io.IOException;

import static junit.framework.TestCase.assertNotNull;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = BasicTestConfiguration.class)
public class BasicJsonTests {
    @Test
    public void processMockJson() throws IOException {
        final Resource siteAdminJson = _loader.getResource("classpath:site-admin.json");
        final JsonNode tree = _mapper.readTree(siteAdminJson.getInputStream());
        assertNotNull(tree);
    }

    @Inject
    @Named("jsonObjectMapper")
    private ObjectMapper _mapper;

    @Inject
    private ResourceLoader _loader;
}
