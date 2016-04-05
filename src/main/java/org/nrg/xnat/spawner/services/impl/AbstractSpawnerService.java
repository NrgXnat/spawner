package org.nrg.xnat.spawner.services.impl;

import org.apache.commons.lang3.text.StrSubstitutor;
import org.nrg.framework.orm.hibernate.AbstractHibernateEntityService;
import org.nrg.framework.utilities.TreeNode;
import org.nrg.xnat.spawner.entities.SpawnerElement;
import org.nrg.xnat.spawner.exceptions.CircularReferenceException;
import org.nrg.xnat.spawner.exceptions.InvalidElementIdException;
import org.nrg.xnat.spawner.repositories.SpawnerElementRepository;
import org.nrg.xnat.spawner.services.SpawnerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class AbstractSpawnerService extends AbstractHibernateEntityService<SpawnerElement, SpawnerElementRepository> implements SpawnerService {
    @Override
    public String fetch(final String elementId) throws InvalidElementIdException, CircularReferenceException {
        final SpawnerElement root = retrieve(elementId);
        if (root == null) {
            return null;
        }
        final TreeNode<SpawnerElement> tree = resolve(root);
        if (_log.isDebugEnabled()) {
            _log.debug("Found a total of " + tree.size() + " elements referenced via root element " + root.getElementId());
        }
        return compose(tree);
    }

    private TreeNode<SpawnerElement> resolve(final SpawnerElement element) throws InvalidElementIdException, CircularReferenceException {
        final String elementId = element.getElementId();
        if (_log.isDebugEnabled()) {
            _log.debug("Resolving element " + elementId);
        }
        final TreeNode<SpawnerElement> treeNode = new TreeNode<>(element);
        validate(treeNode);

        final List<String> references = extractReferencedIds(element.getYaml());
        if (_log.isDebugEnabled()) {
            _log.debug("Found " + references.size() + " references in the element " + elementId);
        }
        for (final String childId : references) {
            if (_log.isDebugEnabled()) {
                _log.debug("Processing new element " + childId);
            }
            final SpawnerElement child = retrieve(childId);
            if (child == null) {
                throw new InvalidElementIdException("The element " + elementId + " references an unknown element " + childId);
            }
            treeNode.addChild(resolve(child));
        }
        return treeNode;
    }

    private String compose(final TreeNode<SpawnerElement> treeNode) {
        final Map<String, String> children = new HashMap<>();
        for (final TreeNode<SpawnerElement> child : treeNode.getChildren()) {
            final String childText = compose(child);
            children.put(child.getData().getElementId(), childText);
        }
        final StrSubstitutor substitutor = new StrSubstitutor(children, "#{", "}");
        return substitutor.replace(treeNode.getData().getYaml());
    }

    private void validate(final TreeNode<SpawnerElement> treeNode) throws CircularReferenceException {
        final List<TreeNode<SpawnerElement>> ancestry = treeNode.getAncestry();
        if (ancestry.contains(treeNode)) {
            Collections.reverse(ancestry);
            final StringBuilder message = new StringBuilder();
            final String elementId = treeNode.getData().getElementId();
            message.append("The element ").append(elementId).append(" is its own ancestor, which indicates a circular reference: ");
            for (final TreeNode<SpawnerElement> node : ancestry) {
                final String nodeId = node.getData().getElementId();
                if (elementId.equals(nodeId)) {
                    message.append("*").append(nodeId).append("*").append("->");
                } else {
                    message.append(nodeId).append("->");
                }
            }
            message.append("*").append(elementId).append("*");
            throw new CircularReferenceException(message.toString());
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

    private static final Logger  _log              = LoggerFactory.getLogger(AbstractSpawnerService.class);
    private static final Pattern ELEMENT_REFERENCE = Pattern.compile("#[{]([0-9a-zA-Z_-]+)[}]");
}
