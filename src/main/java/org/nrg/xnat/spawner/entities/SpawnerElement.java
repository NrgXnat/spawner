package org.nrg.xnat.spawner.entities;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.nrg.framework.exceptions.NrgServiceError;
import org.nrg.framework.exceptions.NrgServiceRuntimeException;
import org.nrg.framework.orm.hibernate.AbstractHibernateEntity;
import org.nrg.xnat.spawner.exceptions.InvalidElementIdException;

import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.*;
import java.io.IOException;
import java.util.regex.Pattern;

@Entity
@Table(uniqueConstraints = {@UniqueConstraint(columnNames = "elementId"), @UniqueConstraint(columnNames = "elementId")}, indexes = @Index(columnList = "elementId"))
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE, region = "nrg")
public class SpawnerElement extends AbstractHibernateEntity {
    public SpawnerElement() {
        //
    }

    public SpawnerElement(final String elementId, final String yaml) throws InvalidElementIdException {
        setElementId(elementId);
        setYaml(yaml);
    }

    public String getElementId() {
        return _elementId;
    }

    public void setElementId(final String elementId) throws InvalidElementIdException {
        if (!ELEMENT_ID_REGEX.matcher(elementId).matches()) {
            throw new InvalidElementIdException("The element ID is invalid: " + elementId);
        }
        _elementId = elementId;
    }

    public String getLabel() {
        return _label;
    }

    public void setLabel(final String label) {
        _label = label;
    }

    @Column(columnDefinition = "varchar(1024)")
    public String getDescription() {
        return _description;
    }

    public void setDescription(final String description) {
        _description = description;
    }

    @Column(columnDefinition = "TEXT")
    public String getYaml() {
        return _yaml;
    }

    public void setYaml(final String yaml) {
        _yaml = yaml;
    }

    @Transient
    @SuppressWarnings("WeakerAccess")
    public JsonNode asNode() {
        try {
            return _yamlObjectMapper.readTree(_yaml);
        } catch (IOException e) {
            throw new NrgServiceRuntimeException(NrgServiceError.Unknown, "An error occurred trying to deserialize YAML for element ID: " + _elementId, e);
        }
    }

    @Transient
    @SuppressWarnings("unused")
    public String asJson() {
        try {
            final JsonNode node = asNode();
            return _jsonObjectMapper.writeValueAsString(node);
        } catch (IOException e) {
            throw new NrgServiceRuntimeException(NrgServiceError.Unknown, "An error occurred trying to deserialize YAML for element ID: " + _elementId, e);
        }
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof SpawnerElement)) {
            return false;
        }

        final SpawnerElement that = (SpawnerElement) o;

        return new EqualsBuilder().append(_elementId, that._elementId).append(_yaml, that._yaml).isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37).append(_elementId).append(_yaml).toHashCode();
    }

    private static final Pattern ELEMENT_ID_REGEX = Pattern.compile("^[0-9a-zA-Z_-]+$");

    @Inject
    @Named("yamlObjectMapper")
    private ObjectMapper _yamlObjectMapper;

    @Inject
    @Named("jsonObjectMapper")
    private ObjectMapper _jsonObjectMapper;

    private String _elementId;
    private String _label;
    private String _description;
    private String _yaml;
}
