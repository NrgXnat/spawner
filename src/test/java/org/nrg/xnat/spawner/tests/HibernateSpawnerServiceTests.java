/*
 * spawner: org.nrg.xnat.spawner.tests.HibernateSpawnerServiceTests
 * XNAT http://www.xnat.org
 * Copyright (c) 2016, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnat.spawner.tests;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.nrg.xnat.spawner.configuration.HibernateSpawnerServiceTestConfiguration;
import org.nrg.xnat.spawner.entities.SpawnerElement;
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

import static junit.framework.TestCase.*;
import static org.hamcrest.CoreMatchers.allOf;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.Is.is;
import static org.hamcrest.core.IsInstanceOf.instanceOf;
import static org.hamcrest.core.IsNull.notNullValue;
import static org.hamcrest.text.IsEqualIgnoringWhiteSpace.equalToIgnoringWhiteSpace;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = HibernateSpawnerServiceTestConfiguration.class)
@Rollback
@Transactional
public class HibernateSpawnerServiceTests {
    @Test
    public void testSpawnerElementInitialization() throws InvalidElementIdException, IOException, CircularReferenceException {
        final List<String> namespaces = _service.getNamespaces();
        assertNotNull(namespaces);
        assertEquals(2, namespaces.size());
        assertTrue(namespaces.contains(SpawnerElement.DEFAULT_NAMESPACE));
        assertTrue(namespaces.contains("siteAdmin"));
        
        final List<String> defaultElementIds = _service.getDefaultElementIds();
        assertTrue(defaultElementIds.contains("siteId"));
        assertTrue(defaultElementIds.contains("siteUrl"));
        assertTrue(defaultElementIds.contains("siteDescription"));
        assertTrue(defaultElementIds.contains("landingPage"));
        assertTrue(defaultElementIds.contains("homePage"));
        assertTrue(defaultElementIds.contains("siteInfo"));
        assertTrue(defaultElementIds.contains("siteAdminEmail"));
        assertTrue(defaultElementIds.contains("adminInfo"));
        assertTrue(defaultElementIds.contains("siteSetup"));
        assertTrue(defaultElementIds.contains("xnatSetup"));
        assertTrue(defaultElementIds.contains("siteAdmin"));

        final List<String> namespaceDefaultElementIds = _service.getNamespacedElementIds(SpawnerElement.DEFAULT_NAMESPACE);
        final List<String> namespaceSiteAdminElementIds = _service.getNamespacedElementIds("siteAdmin");

        assertEquals(defaultElementIds, namespaceDefaultElementIds);
        assertEquals(defaultElementIds, namespaceSiteAdminElementIds);
        assertEquals(namespaceDefaultElementIds, namespaceSiteAdminElementIds);
        
        final SpawnerElement defaultSiteAdminElement = _service.retrieve("siteAdmin");
        final SpawnerElement namespaceDefaultSiteAdminElement = _service.retrieve(SpawnerElement.DEFAULT_NAMESPACE, "siteAdmin");
        final SpawnerElement namespaceSiteAdminSiteAdminElement = _service.retrieve("siteAdmin", "siteAdmin");

        assertNotNull(defaultSiteAdminElement);
        assertEquals(defaultSiteAdminElement.getNamespace(), SpawnerElement.DEFAULT_NAMESPACE);
        assertEquals(defaultSiteAdminElement.getLabel(), "Administer XNAT");
        assertEquals(defaultSiteAdminElement.getDescription(), "Administrative functions to configuring and managing XNAT.");

        assertNotNull(namespaceDefaultSiteAdminElement);
        assertEquals(namespaceDefaultSiteAdminElement.getNamespace(), SpawnerElement.DEFAULT_NAMESPACE);
        assertEquals(namespaceDefaultSiteAdminElement.getLabel(), "Administer XNAT");
        assertEquals(namespaceDefaultSiteAdminElement.getDescription(), "Administrative functions to configuring and managing XNAT.");

        assertNotNull(namespaceSiteAdminSiteAdminElement);
        assertEquals(namespaceSiteAdminSiteAdminElement.getNamespace(), "siteAdmin");
        assertEquals(namespaceSiteAdminSiteAdminElement.getLabel(), "Administer XNAT");
        assertEquals(namespaceSiteAdminSiteAdminElement.getDescription(), "Administrative functions to configuring and managing XNAT.");

        assertEquals(defaultSiteAdminElement, namespaceDefaultSiteAdminElement);
        assertFalse(defaultSiteAdminElement.equals(namespaceSiteAdminSiteAdminElement));
        assertFalse(namespaceDefaultSiteAdminElement.equals(namespaceSiteAdminSiteAdminElement));

        final String defaultSiteAdminYaml = _service.resolve("siteAdmin");
        assertThat(defaultSiteAdminYaml, is(allOf(notNullValue(), instanceOf(String.class), equalToIgnoringWhiteSpace(SITE_ADMIN_YAML))));

        final String namespacedSiteAdminYaml = _service.resolve("siteAdmin", "siteAdmin");
        assertThat(namespacedSiteAdminYaml, is(allOf(notNullValue(), instanceOf(String.class), equalToIgnoringWhiteSpace(SITE_ADMIN_YAML), equalToIgnoringWhiteSpace(defaultSiteAdminYaml))));
    }

    private static final String SITE_ADMIN_YAML = "siteAdmin:\n" + "    label: Administer XNAT\n" + "    description: Administrative functions to configuring and managing XNAT.\n" + "    type: page\n" + "    contains: tabs\n" + "    contents:\n" + "        xnatSetup:\n" + "            label: XNAT Setup\n" + "            type: tabGroup\n" + "            tabs:\n" + "                siteSetup:\n" + "                    label: Site Setup\n" + "                    type: tab\n" + "                    contents:\n" + "                        siteInfo:\n" + "                            label: Site Information\n" + "                            type: panel\n" + "                            controls:\n" + "                               siteId:\n" + "                                   label: Site ID\n" + "                                   type: text\n" + "                                   id: site-id\n" + "                                   description: Identifies your XNAT site.\n" + "                                   placeholder: Enter your XNAT site ID...\n" + "                                   url: /xapi/services/prefs/siteId/{siteId}\n" + "                                   default: XNAT\n" + "                                   validation:\n" + "                                       required: true\n" + "                                       type: xnat-id\n" + "                               siteUrl:\n" + "                                   label: Site Url\n" + "                                   type: url\n" + "                                   description: The root URL for the site. This is passed to external services.\n" + "                                   placeholder: Enter the URL for your XNAT site...\n" + "                                   value: https://cnda.wustl.edu\n" + "                                   validation:\n" + "                                       required: true\n" + "                               siteDescription:\n" + "                                   label: Site Description\n" + "                                   type: composite\n" + "                                   selection: radio\n" + "                                   url: /data/services/prefs/{desc}\n" + "                                   children:\n" + "                                       siteDescriptionPage:\n" + "                                           id: desc-page\n" + "                                           label: Page\n" + "                                           type: site.path\n" + "                                           description: The page to display for the site description, e.g. /screens/site_description.vm.\n" + "                                           value: /screens/site_description.vm\n" + "                                           placeholder: Enter a page for your site description...\n" + "                                           validation:\n" + "                                               required: true\n" + "                                       siteDescriptionMarkdown:\n" + "                                           id: desc-markdown\n" + "                                           label: Text (Markdown)\n" + "                                           type: markdown\n" + "                                           tooltip: XNAT allows you to use GitHub-flavored Markdown to create and format your own site description. [&gt;&gt; View Tutorial](http://foobar)\n" + "                                           description: Compose a site description without referencing a template or site page.\n" + "                                           validation:\n" + "                                               required: true\n" + "                               landingPage:\n" + "                                   label: Landing Page\n" + "                                   type: site.path\n" + "                                   description: The page to display when the user logs in.\n" + "                                   value: /screens/QuickSearch.vm\n" + "                                   placeholder: Enter the default landing page...\n" + "                                   overrides:\n" + "                                       target: homePage\n" + "                                       type: checkbox\n" + "                                       position: right\n" + "                                       description: Use this as my home page.\n" + "                                       hideTarget: false\n" + "                                   validation:\n" + "                                       required: true\n" + "                               homePage:\n" + "                                   label: Home Page\n" + "                                   type: site.path\n" + "                                   description: The page to display when the user clicks the home link.\n" + "                                   value: /screens/AdminUsers.vm\n" + "                                   placeholder: Enter the default home page...\n" + "                                   validation:\n" + "                                       required: true\n" + "                        adminInfo:\n" + "                            label: Admin Information\n" + "                            type: panel\n" + "                            controls:\n" + "                                siteAdminEmail:\n" + "                                    label: Site Admin Email\n" + "                                    type: email\n" + "                                    placeholder: Administrator email address...\n" + "                                    url: /xapi/services/prefs/siteAdminEmail/{siteAdminEmail}\n" + "                                    validation:\n" + "                                        required: true\n" + "\n";

    @Inject
    private SpawnerService _service;
}
