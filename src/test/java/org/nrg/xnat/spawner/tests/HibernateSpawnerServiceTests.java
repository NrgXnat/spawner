package org.nrg.xnat.spawner.tests;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.nrg.xnat.spawner.configuration.HibernateSpawnerServiceTestConfiguration;
import org.nrg.xnat.spawner.exceptions.CircularReferenceException;
import org.nrg.xnat.spawner.exceptions.InvalidElementIdException;
import org.nrg.xnat.spawner.services.SpawnerService;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import javax.inject.Inject;
import java.io.IOException;
import java.util.List;

import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertNotNull;
import static junit.framework.TestCase.assertTrue;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = HibernateSpawnerServiceTestConfiguration.class)
@Rollback
@Transactional
public class HibernateSpawnerServiceTests {
    @Test
    public void testSpawnerElementInitialization() throws InvalidElementIdException, IOException, CircularReferenceException {
        final List<String> elementIds = _service.getAvailableSpawnerElementIds();
        assertTrue(elementIds.contains("siteId"));
        assertTrue(elementIds.contains("siteUrl"));
        assertTrue(elementIds.contains("siteDescription"));
        assertTrue(elementIds.contains("landingPage"));
        assertTrue(elementIds.contains("homePage"));
        assertTrue(elementIds.contains("siteInfo"));
        assertTrue(elementIds.contains("siteAdminEmail"));
        assertTrue(elementIds.contains("adminInfo"));
        assertTrue(elementIds.contains("siteSetup"));
        assertTrue(elementIds.contains("xnatSetup"));
        assertTrue(elementIds.contains("siteAdmin"));

        final String siteAdminYaml = _service.fetch("siteAdmin");
        assertNotNull(siteAdminYaml);
        assertEquals(SITE_ADMIN_YAML.trim(), siteAdminYaml.trim());
    }

    private static final String SITE_ADMIN_YAML = "siteAdmin:\n" + "    label: Administer XNAT\n" + "    type: page\n" + "    contains: tabs\n" + "    contents:\n" + "        xnatSetup:\n" + "            label: XNAT Setup\n" + "            type: tabGroup\n" + "            tabs:\n" + "                siteSetup:\n" + "                    label: Site Setup\n" + "                    type: tab\n" + "                    contents:\n" + "                        siteInfo:\n" + "                            label: Site Information\n" + "                            type: panel\n" + "                            controls:\n" + "                               siteId:\n" + "                                   label: Site ID\n" + "                                   type: text\n" + "                                   id: site-id\n" + "                                   description: Identifies your XNAT site.\n" + "                                   placeholder: Enter your XNAT site ID...\n" + "                                   url: /xapi/services/prefs/siteId/{siteId}\n" + "                                   default: XNAT\n" + "                                   validation:\n" + "                                       required: true\n" + "                                       type: xnat-id\n" + "                               siteUrl:\n" + "                                   label: Site Url\n" + "                                   type: url\n" + "                                   description: The root URL for the site. This is passed to external services.\n" + "                                   placeholder: Enter the URL for your XNAT site...\n" + "                                   value: https://cnda.wustl.edu\n" + "                                   validation:\n" + "                                       required: true\n" + "                               siteDescription:\n" + "                                   label: Site Description\n" + "                                   type: composite\n" + "                                   selection: radio\n" + "                                   url: /data/services/prefs/{desc}\n" + "                                   children:\n" + "                                       siteDescriptionPage:\n" + "                                           id: desc-page\n" + "                                           label: Page\n" + "                                           type: site.path\n" + "                                           description: The page to display for the site description, e.g. /screens/site_description.vm.\n" + "                                           value: /screens/site_description.vm\n" + "                                           placeholder: Enter a page for your site description...\n" + "                                           validation:\n" + "                                               required: true\n" + "                                       siteDescriptionMarkdown:\n" + "                                           id: desc-markdown\n" + "                                           label: Text (Markdown)\n" + "                                           type: markdown\n" + "                                           tooltip: XNAT allows you to use GitHub-flavored Markdown to create and format your own site description. [&gt;&gt; View Tutorial](http://foobar)\n" + "                                           description: Compose a site description without referencing a template or site page.\n" + "                                           validation:\n" + "                                               required: true\n" + "                               landingPage:\n" + "                                   label: Landing Page\n" + "                                   type: site.path\n" + "                                   description: The page to display when the user logs in.\n" + "                                   value: /screens/QuickSearch.vm\n" + "                                   placeholder: Enter the default landing page...\n" + "                                   overrides:\n" + "                                       target: homePage\n" + "                                       type: checkbox\n" + "                                       position: right\n" + "                                       description: Use this as my home page.\n" + "                                       hideTarget: false\n" + "                                   validation:\n" + "                                       required: true\n" + "                               homePage:\n" + "                                   label: Home Page\n" + "                                   type: site.path\n" + "                                   description: The page to display when the user clicks the home link.\n" + "                                   value: /screens/AdminUsers.vm\n" + "                                   placeholder: Enter the default home page...\n" + "                                   validation:\n" + "                                       required: true\n" + "                        adminInfo:\n" + "                            label: Admin Information\n" + "                            type: panel\n" + "                            controls:\n" + "                                siteAdminEmail:\n" + "                                    label: Site Admin Email\n" + "                                    type: email\n" + "                                    placeholder: Administrator email address...\n" + "                                    url: /xapi/services/prefs/siteAdminEmail/{siteAdminEmail}\n" + "                                    validation:\n" + "                                        required: true\n" + "\n";

    @Inject
    private SpawnerService _service;
}
