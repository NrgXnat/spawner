/*
 * spawner: org.nrg.xnat.spawner.rest.SpawnerApi
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnat.spawner.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeType;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.core.*;
import com.fasterxml.jackson.dataformat.yaml.YAMLParser;
import io.swagger.annotations.*;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringEscapeUtils;
import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.hibernate.exception.ConstraintViolationException;
import org.nrg.framework.annotations.XapiRestController;
import org.nrg.framework.services.SerializerService;
import org.nrg.xapi.rest.AbstractXapiRestController;
import org.nrg.xapi.rest.XapiRequestMapping;
import org.nrg.xdat.security.services.RoleHolder;
import org.nrg.xdat.security.services.UserManagementServiceI;
import org.nrg.xnat.spawner.entities.SpawnerElement;
import org.nrg.xnat.spawner.exceptions.*;
import org.nrg.xnat.spawner.services.SpawnerService;
import org.nrg.xnat.spawner.validation.SpawnerValidationService;
import org.nrg.xnat.spawner.validation.Validated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.nrg.xdat.security.helpers.AccessLevel.Admin;

@Api(description = "XNAT Spawner API")
@XapiRestController
@RequestMapping(value = "/spawner")
public class SpawnerApi extends AbstractXapiRestController {
    @Autowired
    public SpawnerApi(final UserManagementServiceI userManagementService, final RoleHolder roleHolder, final SpawnerService service, final SerializerService serializer, final SpawnerValidationService validationService) {
        super(userManagementService, roleHolder);
        _service = service;
        _serializer = serializer;
        _validationService = validationService;
    }

    @ApiOperation(value = "Get list of available element namespaces in the system.", notes = "The spawner element namespaces provide organizational separation of spawner elements. This call returns a list of the namespaces in the XNAT system.", response = String.class, responseContainer = "List")
    @ApiResponses({@ApiResponse(code = 200, message = "A list of spawner element namespaces."),
                   @ApiResponse(code = 500, message = "An unexpected error occurred.")})
    @XapiRequestMapping(value = "namespaces", produces = "application/json", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<List<String>> getNamespaces() {
        final List<String> elementIds = _service.getNamespaces();
        _log.debug("Found {} spawner element IDs.", elementIds.size());
        return new ResponseEntity<>(elementIds, HttpStatus.OK);
    }

    @ApiOperation(value = "Get list of element IDs in the system's default namespace.", notes = "The spawner element IDs function returns a list of all the IDs of spawner elements in the default namespace of the XNAT system.", response = String.class, responseContainer = "List")
    @ApiResponses({@ApiResponse(code = 200, message = "A list of spawner element IDs in the default namespace."),
                   @ApiResponse(code = 500, message = "An unexpected error occurred.")})
    @XapiRequestMapping(value = "ids", produces = "application/json", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<List<String>> getDefaultElementIds() {
        return getNamespacedElementIds(SpawnerElement.DEFAULT_NAMESPACE);
    }

    @ApiOperation(value = "Get list of element IDs in the specified namespace.", notes = "The spawner element IDs function returns a list of all the IDs of spawner elements in the specified namespace of the XNAT system.", response = String.class, responseContainer = "List")
    @ApiResponses({@ApiResponse(code = 200, message = "A list of spawner element IDs for the specified namespace."),
                   @ApiResponse(code = 204, message = "Namespace not found or no elements exist."),
                   @ApiResponse(code = 500, message = "An unexpected error occurred.")})
    @XapiRequestMapping(value = "ids/{namespace}", produces = "application/json", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<List<String>> getNamespacedElementIds(@PathVariable final String namespace) {
        final List<String> elementIds = _service.getNamespacedElementIds(namespace);
        if (_log.isDebugEnabled()) {
            _log.debug("Found {} spawner element IDs in the {}.", elementIds.size(), getFormattedNamespace(namespace));
        }
        return new ResponseEntity<>(elementIds, HttpStatus.OK);
    }

    @ApiOperation(value = "Get list of spawner elements in the system's default namespace.", notes = "The default namespace spawner element function returns a list of all of the spawner elements in the default namespace of the XNAT system.", response = SpawnerElement.class, responseContainer = "List")
    @ApiResponses({@ApiResponse(code = 200, message = "A list of spawner elements from the default namespace."),
                   @ApiResponse(code = 500, message = "An unexpected error occurred.")})
    @XapiRequestMapping(value = "elements", produces = "application/json", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<List<SpawnerElement>> getDefaultElements() {
        return getNamespacedElements(SpawnerElement.DEFAULT_NAMESPACE);
    }

    @ApiOperation(value = "Get list of spawner elements in the specified namespace.", notes = "The namespaced spawner element function returns a list of all of the spawner elements in the specified namespace of the XNAT system.", response = SpawnerElement.class, responseContainer = "List")
    @ApiResponses({@ApiResponse(code = 200, message = "A list of spawner elements from the specified namespace."),
                   @ApiResponse(code = 204, message = "Namespace not found or no elements exist."),
                   @ApiResponse(code = 500, message = "An unexpected error occurred.")})
    @XapiRequestMapping(value = "elements/{namespace}", produces = "application/json", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<List<SpawnerElement>> getNamespacedElements(@PathVariable("namespace") final String namespace) {
        final List<SpawnerElement> elements = _service.getNamespacedElements(namespace);
        if (elements == null || elements.size() == 0) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        if (_log.isDebugEnabled()) {
            _log.debug("Found {} spawner element IDs in the {}.", elements.size(), getFormattedNamespace(namespace));
        }
        return new ResponseEntity<>(elements, HttpStatus.OK);
    }

    @ApiOperation(value = "Refreshes the spawner elements in the specified namespace from the corresponding element definition file.", notes = "The refresh spawner namespace updates all of the spawner elements in the specified element definition file of the XNAT system. This will not delete or update any elements that are not specified in the element definition file")
    @ApiResponses({@ApiResponse(code = 200, message = "The spawner elements in the specified namespace were successfully refreshed."),
                   @ApiResponse(code = 404, message = "Namespace not found"),
                   @ApiResponse(code = 500, message = "An unexpected error occurred.")})
    @XapiRequestMapping(value = "elements/{namespace}", produces = "application/json", method = RequestMethod.PUT, restrictTo = Admin)
    @ResponseBody
    public ResponseEntity<Void> refreshNamespacedElements(@PathVariable("namespace") final String namespace) throws InvalidElementIdException {
        _service.refreshNamespace(namespace);
        if (_log.isInfoEnabled()) {
            _log.info("User {} deleted all of the existing spawner elements in the namespace {}.", getSessionUser().getLogin(), getFormattedNamespace(namespace));
        }
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @ApiOperation(value = "Purges the existing spawner elements in the specified namespace and refreshes the elements from the corresponding element definition file.", notes = "The refresh spawner namespace updates all of the spawner elements in the specified element definition file of the XNAT system. Any elements that are not specified in the element definition file will be purged from the system.")
    @ApiResponses({@ApiResponse(code = 200, message = "The spawner elements in the specified namespace were successfully purged and refreshed."),
                   @ApiResponse(code = 404, message = "Namespace not found"),
                   @ApiResponse(code = 500, message = "An unexpected error occurred.")})
    @XapiRequestMapping(value = "elements/{namespace}", produces = "application/json", method = RequestMethod.POST, restrictTo = Admin)
    @ResponseBody
    public ResponseEntity<Void> purgeAndRefreshNamespacedElements(@PathVariable("namespace") final String namespace) throws InvalidElementIdException {
        _service.purgeAndRefreshNamespace(namespace);
        if (_log.isInfoEnabled()) {
            _log.info("User {} deleted all of the existing spawner elements in the namespace {}.", getSessionUser().getLogin(), getFormattedNamespace(namespace));
        }
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @ApiOperation(value = "Deletes all spawner elements in the specified namespace.", notes = "The delete spawner namespace deletes all of the spawner elements in the specified namespace of the XNAT system.")
    @ApiResponses({@ApiResponse(code = 200, message = "The spawner elements in the specified namespace were successfully deleted."),
                   @ApiResponse(code = 404, message = "Namespace not found"),
                   @ApiResponse(code = 500, message = "An unexpected error occurred.")})
    @XapiRequestMapping(value = "elements/{namespace}", produces = "application/json", method = RequestMethod.DELETE, restrictTo = Admin)
    @ResponseBody
    public ResponseEntity<Void> deleteNamespacedElements(@PathVariable("namespace") final String namespace) {
        _service.deleteNamespace(namespace);
        if (_log.isInfoEnabled()) {
            _log.info("User {} deleted all of the existing spawner elements in the namespace {}.", getSessionUser().getLogin(), getFormattedNamespace(namespace));
        }
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @ApiOperation(value = "Get the specified spawner element from the default namespace.", notes = "Retrieves the spawner element with the indicated ID from the default namespace.", response = SpawnerElement.class)
    @ApiResponses({@ApiResponse(code = 200, message = "The spawner element with the specified ID from the default namespace."),
                   @ApiResponse(code = 204, message = "Element ID doesn't exist or has no content."),
                   @ApiResponse(code = 500, message = "An unexpected error occurred.")})
    @XapiRequestMapping(value = "element/{elementId}", produces = "application/json", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<SpawnerElement> getDefaultElement(@PathVariable("elementId") final String elementId) {
        return getNamespacedElement(SpawnerElement.DEFAULT_NAMESPACE, elementId);
    }

    @ApiOperation(value = "Get the specified spawner element from the specified namespace.", notes = "Retrieves the spawner element with the indicated ID from the specified namespace.", response = SpawnerElement.class)
    @ApiResponses({@ApiResponse(code = 200, message = "The spawner element with the specified ID from the default namespace."),
                   @ApiResponse(code = 204, message = "Namespace or element ID doesn't exist or has no content."),
                   @ApiResponse(code = 500, message = "An unexpected error occurred.")})
    @XapiRequestMapping(value = "element/{namespace}/{elementId}", produces = "application/json", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<SpawnerElement> getNamespacedElement(@PathVariable("namespace") String namespace, @PathVariable("elementId") final String elementId) {
        final SpawnerElement element = _service.retrieve(namespace, elementId);
        if (element == null) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        if (_log.isDebugEnabled()) {
            _log.debug("Found spawner element with ID {} in the namespace {}.", elementId, getFormattedNamespace(namespace));
        }
        return new ResponseEntity<>(element, HttpStatus.OK);
    }

    @ApiOperation(value = "Updates the specified spawner element.", notes = "Updates the spawner element in the default namespace with the submitted data. This method returns the parsed and validated YAML content of the spawner element on success.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "The specified element was successfully updated."),
                   @ApiResponse(code = 403, message = "Access denied"),
                   @ApiResponse(code = 404, message = "Namespace or element ID not found"),
                   @ApiResponse(code = 500, message = "An unexpected error occurred.")})
    @XapiRequestMapping(value = "element/{elementId}", produces = "text/x-yaml", method = RequestMethod.PUT, restrictTo = Admin)
    @ResponseBody
    public ResponseEntity<String> updateDefaultElement(@PathVariable("elementId") final String elementId, @RequestBody final String yaml) {
        return updateNamespacedElement(SpawnerElement.DEFAULT_NAMESPACE, elementId, yaml);
    }

    @ApiOperation(value = "Updates the specified spawner element.", notes = "Updates the spawner element in the specified namespace with the submitted data. This method returns the parsed and validated YAML content of the spawner element on success.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "The specified element was successfully updated."),
                   @ApiResponse(code = 403, message = "Access denied"),
                   @ApiResponse(code = 404, message = "Namespace or element ID not found"),
                   @ApiResponse(code = 500, message = "An unexpected error occurred.")})
    @XapiRequestMapping(value = "element/{namespace}/{elementId}", produces = "text/x-yaml", method = RequestMethod.PUT, restrictTo = Admin)
    @ResponseBody
    public ResponseEntity<String> updateNamespacedElement(@PathVariable("namespace") String namespace, @PathVariable("elementId") final String elementId, @RequestBody final String yaml) {
        final SpawnerElement element = _service.retrieve(namespace, elementId);
        if (element == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        if (_log.isDebugEnabled()) {
            _log.debug("Found spawner element with ID {} in the namespace {}, updating.", elementId, getFormattedNamespace(namespace));
        }
        element.setYaml(yaml);
        _service.update(element);
        return new ResponseEntity<>(yaml, HttpStatus.OK);
    }

    @ApiOperation(value = "Deletes the specified spawner element.", notes = "Deletes the spawner element in the default namespace.")
    @ApiResponses({@ApiResponse(code = 200, message = "The specified element was successfully deleted."),
                   @ApiResponse(code = 403, message = "Access denied"),
                   @ApiResponse(code = 404, message = "Namespace or element ID not found"),
                   @ApiResponse(code = 500, message = "An unexpected error occurred.")})
    @XapiRequestMapping(value = "element/{elementId}", produces = "text/x-yaml", method = RequestMethod.DELETE, restrictTo = Admin)
    @ResponseBody
    public ResponseEntity<Void> deleteDefaultElement(@PathVariable("elementId") final String elementId) {
        return deleteNamespacedElement(SpawnerElement.DEFAULT_NAMESPACE, elementId);
    }

    @ApiOperation(value = "Deletes the specified spawner element.", notes = "Deletes the spawner element in the specified namespace.")
    @ApiResponses({@ApiResponse(code = 200, message = "The specified element was successfully deleted."),
                   @ApiResponse(code = 403, message = "Access denied"),
                   @ApiResponse(code = 404, message = "Namespace or element ID not found"),
                   @ApiResponse(code = 500, message = "An unexpected error occurred.")})
    @XapiRequestMapping(value = "element/{namespace}/{elementId}", produces = "text/x-yaml", method = RequestMethod.DELETE, restrictTo = Admin)
    @ResponseBody
    public ResponseEntity<Void> deleteNamespacedElement(@PathVariable("namespace") String namespace, @PathVariable("elementId") final String elementId) {
        final SpawnerElement element = _service.retrieve(elementId);
        if (element == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        if (_log.isDebugEnabled()) {
            _log.debug("Found spawner element with ID {} in the namespace {}, deleting.", elementId, getFormattedNamespace(namespace));
        }
        _service.delete(element);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @ApiOperation(value = "Create a new spawner element in the default namespace.", notes = "Creates a new spawner element in the default namespace from the submitted YAML. This method returns the parsed and validated YAML content of the spawner element on success.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "The new spawner element was successfully created."),
                   @ApiResponse(code = 400, message = "Bad request, likely an invalid, missing, or duplicated element ID."),
                   @ApiResponse(code = 403, message = "Access denied"),
                   @ApiResponse(code = 500, message = "An unexpected error occurred.")})
    @XapiRequestMapping(value = "element", consumes = {"text/plain", "text/x-yaml"}, produces = "text/x-yaml", method = RequestMethod.POST, restrictTo = Admin)
    @ResponseBody
    public ResponseEntity<String> createDefaultElement(@RequestBody final String yaml) throws IOException, InvalidElementIdException, InvalidYamlElementException {
        return createNamespacedElement(SpawnerElement.DEFAULT_NAMESPACE, yaml);
    }

    @ApiOperation(value = "Create a new spawner element in the specified namespace.", notes = "Creates a new spawner element in the specified namespace from the submitted YAML. This method returns the parsed and validated YAML content of the spawner element on success.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "The new spawner element was successfully created."),
                   @ApiResponse(code = 400, message = "Bad request, likely an invalid, missing, or duplicated element ID."),
                   @ApiResponse(code = 403, message = "Access denied"),
                   @ApiResponse(code = 500, message = "An unexpected error occurred.")})
    @XapiRequestMapping(value = "element/{namespace}", consumes = {"text/plain", "text/x-yaml"}, produces = "text/x-yaml", method = RequestMethod.POST, restrictTo = Admin)
    @ResponseBody
    public ResponseEntity<String> createNamespacedElement(@PathVariable("namespace") String namespace, @RequestBody final String yaml) throws IOException, InvalidElementIdException, InvalidYamlElementException {
        final SpawnerElement element = _service.parse(yaml);
        if (StringUtils.isBlank(element.getElementId())) {
            throw new InvalidYamlElementException(yaml);
        }
        element.setNamespace(namespace);
        if (_log.isDebugEnabled()) {
            _log.debug("Trying to create new spawner element with ID {} in the namespace {}.", element.getElementId(), getFormattedNamespace(namespace));
        }
        final SpawnerElement created;
        try {
            created = _service.create(element);
        } catch (ConstraintViolationException cve) {
            return new ResponseEntity<>("Save failed because spawner element with id='" + element.getElementId() + "' already exists. Try updating with PUT instead.", HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<>(created.getYaml(), HttpStatus.OK);
    }

    @ApiOperation(value = "Resolves the specified spawner element from the default namespace.", notes = "This method retrieves the spawner element with the indicated ID from the default namespace, then resolves all of the referenced child elements as well, and renders a fully resolved YAML document that describes a complete interface.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "The specified element was successfully located and resolved."),
                   @ApiResponse(code = 204, message = "Element ID doesn't exist or has no content."),
                   @ApiResponse(code = 500, message = "An unexpected error occurred.")})
    @XapiRequestMapping(value = "resolve/{elementId}", produces = "application/json", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<JsonNode> resolveDefaultElement(@PathVariable("elementId") final String elementId) throws CircularReferenceException, IOException {
        return resolveNamespacedElement(SpawnerElement.DEFAULT_NAMESPACE, elementId);
    }

    @ApiOperation(value = "Resolves the specified spawner element from the specified namespace.", notes = "This method retrieves the spawner element with the indicated ID from the specified namespace, then resolves all of the referenced child elements as well, and renders a fully resolved YAML document that describes a complete interface.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "The specified element was successfully located and resolved."),
                   @ApiResponse(code = 204, message = "Namespace or element ID doesn't exist or has no content."),
                   @ApiResponse(code = 500, message = "An unexpected error occurred.")})
    @XapiRequestMapping(value = "resolve/{namespace}/{elementId}", produces = "application/json", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<JsonNode> resolveNamespacedElement(@PathVariable("namespace") String namespace, @PathVariable("elementId") final String elementId) throws CircularReferenceException, IOException {
        final SpawnerElement element = _service.retrieve(namespace, elementId);
        if (element == null) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        _log.debug("Found spawner element with ID {}, returning.", elementId);
        try {
            return new ResponseEntity<>(_serializer.deserializeYaml(_service.resolve(namespace, elementId)), HttpStatus.OK);
        } catch (InvalidElementIdException e) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
    }

    @ApiOperation(value = "Resolves the 'root' element in the specified spawner namespace as XML.", notes = "This method retrieves elements from the specified spawner namespace and renders an XML representation of a fully resolved YAML document that describes a complete interface.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "The specified namespace was successfully located and resolved."),
            @ApiResponse(code = 204, message = "Namespace doesn't exist or has no content."),
            @ApiResponse(code = 500, message = "An unexpected error occurred.")})
    @XapiRequestMapping(value = "resolve-xml/{namespace}", produces = "text/xml", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<String> resolveNamespaceXml(@PathVariable("namespace") String namespace) throws CircularReferenceException, IOException {

        // look for an element named 'root' as the main entry point
        String rootElement = "root";
        SpawnerElement element = _service.retrieve(namespace, rootElement);
        final String XML_HEADER = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n";

        if (element == null) {
            // if there's not a 'root' element found, look for an element that matches the file name.
            rootElement = StringUtils.substringAfterLast(namespace, ":");
            element = _service.retrieve(namespace, rootElement);
            // give up if an entry element is not found
            if (element == null) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
        }

        _log.debug("Found spawner namespace {}, returning.", element);

        try {
            // ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
            String resolvedYaml = _service.resolve(namespace, rootElement);
            JsonNode yamlJSON = _serializer.deserializeYaml(resolvedYaml);

            XmlMapper xmlMapper = new XmlMapper();

            String xml = xmlMapper.writer().withRootName("xml").writeValueAsString(yamlJSON);

            //String nsYaml = StringEscapeUtils.escapeHtml4(resolvedYaml);
            //String jsonClean = StringEscapeUtils.escapeJson(yamlJSON.toString());

            String resolvedXml = "";
            resolvedXml += XML_HEADER;
            resolvedXml += "<spawner>\n";
            resolvedXml += xml;
            //resolvedXml += ("<yaml>" + nsYaml + "</yaml>");
            //resolvedXml += ("<json>" + yamlJSON.toString() + "</json>\n");
            resolvedXml += "</spawner>";

            return new ResponseEntity<>(resolvedXml, HttpStatus.OK);

        } catch (InvalidElementIdException e) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
    }

    @ApiOperation(value = "Resolves the specified spawner element from the specified namespace as XML.", notes = "This method retrieves the spawner element with the indicated ID from the specified namespace, then resolves all of the referenced child elements as well, and renders an XML representation of a fully resolved YAML document that describes a complete interface.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "The specified element was successfully located and resolved."),
            @ApiResponse(code = 204, message = "Namespace or element ID doesn't exist or has no content."),
            @ApiResponse(code = 500, message = "An unexpected error occurred.")})
    @XapiRequestMapping(value = "resolve-xml/{namespace}/{elementId}", produces = "text/xml", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<String> resolveNamespacedElementXml(@PathVariable("namespace") String namespace, @PathVariable("elementId") final String elementId) throws CircularReferenceException, IOException {

        final SpawnerElement element = _service.retrieve(namespace, elementId);
        final String XML_HEADER = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n";

        if (element == null) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }

        _log.debug("Found spawner element with ID {}, returning.", elementId);

        try {
            // ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
            String elementYaml = _service.resolve(namespace, elementId);
            JsonNode yamlJSON = _serializer.deserializeYaml(elementYaml);

            XmlMapper xmlMapper = new XmlMapper();

            String xml = xmlMapper.writer().withRootName("xml").writeValueAsString(yamlJSON);
            //String jsonClean = StringEscapeUtils.escapeHtml4(yamlJSON.toString());

            String resolvedXml = "";
            resolvedXml += XML_HEADER;
            resolvedXml += "<spawner>\n";
            resolvedXml += xml;
            //resolvedXml += ("<yaml>\n" + StringEscapeUtils.escapeHtml4(elementYaml) + "\n</yaml>\n");
            //resolvedXml += ("<json>\n" + yamlJSON.toString() + "\n</json>\n");
            resolvedXml += "\n</spawner>";

            return new ResponseEntity<>(resolvedXml, HttpStatus.OK);

        } catch (InvalidElementIdException e) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
    }

    @ApiOperation(value = "Returns all available validation methods.", notes = "This call returns a map keyed by the validation set and ID.", response = String.class, responseContainer = "Map")
    @ApiResponses({@ApiResponse(code = 200, message = "Value was successfully validated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 404, message = "The specified validation method was not found."),
                   @ApiResponse(code = 500, message = "An unexpected error occurred.")})
    @XapiRequestMapping(value = "validate/list", produces = MediaType.APPLICATION_JSON_VALUE, method = RequestMethod.GET)
    public ResponseEntity<Map<String, List<String>>> validateList() {
        _log.debug("User {} is requesting the validation list", getSessionUser().getUsername());
        return new ResponseEntity<>(_validationService.getValidations(), HttpStatus.OK);
    }

    @ApiOperation(value = "Returns all available validation methods.", notes = "This call returns a map keyed by the validation set and ID.", response = String.class, responseContainer = "Map")
    @ApiResponses({@ApiResponse(code = 200, message = "Value was successfully validated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 404, message = "The specified validation method was not found."),
                   @ApiResponse(code = 500, message = "An unexpected error occurred.")})
    @XapiRequestMapping(value = "validate/list/{set}", produces = MediaType.APPLICATION_JSON_VALUE, method = RequestMethod.GET)
    public ResponseEntity<List<String>> validateListSet(@ApiParam(value = "The set of validations to retrieve", required = true) @PathVariable("set") final String set) {
        _log.debug("User {} is requesting the validation list", getSessionUser().getUsername());
        final List<String> validations = new ArrayList<>(_validationService.getValidationSet(set).keySet());
        return new ResponseEntity<>(validations, HttpStatus.OK);
    }

    @ApiOperation(value = "Validates the value in the request body with the indicated validation method.", notes = "Applies the given validation method to the value in the request body.", response = Validated.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Value was successfully validated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 404, message = "The specified validation method was not found."),
                   @ApiResponse(code = 500, message = "An unexpected error occurred.")})
    @XapiRequestMapping(value = "validate/{validation}", consumes = MediaType.TEXT_PLAIN_VALUE, produces = MediaType.APPLICATION_JSON_VALUE, method = RequestMethod.POST)
    public ResponseEntity<Validated> validateValidation(@ApiParam(value = "The validation method to be applied to the input value.", required = true) @PathVariable("validation") final String validation, @RequestBody final String value) throws UnknownValidationSetException {
        _log.debug("User {} is using the validation {} to validate the value: {}", getSessionUser().getUsername(), validation, value);
        return new ResponseEntity<>(_validationService.validate(validation, value), HttpStatus.OK);
    }

    @ApiOperation(value = "Validates the value in the request body with the indicated validation method.", notes = "Applies the given validation method to the value in the request body.", response = Validated.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Value was successfully validated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 404, message = "The specified validation method was not found."),
                   @ApiResponse(code = 500, message = "An unexpected error occurred.")})
    @XapiRequestMapping(value = "validate/{set}/{validation}", consumes = MediaType.TEXT_PLAIN_VALUE, produces = MediaType.APPLICATION_JSON_VALUE, method = RequestMethod.POST)
    public ResponseEntity<Validated> validateSetValidation(@ApiParam(value = "The validation set to reference.", required = true) @PathVariable("set") final String set, @ApiParam(value = "The validation method to be applied to the input value.", required = true) @PathVariable("validation") final String validation, @RequestBody final String value) throws UnknownValidationSetException {
        _log.debug("User {} is using the validation {} to validate the value: {}", getSessionUser().getUsername(), validation, value);
        return new ResponseEntity<>(_validationService.validate(set, validation, value), HttpStatus.OK);
    }

    @ApiOperation(value = "Validates the value in the request body with the indicated validation method.", notes = "Applies the given validation method to the value in the request body.", response = String.class, responseContainer = "Map")
    @ApiResponses({@ApiResponse(code = 200, message = "Value was successfully validated."),
                   @ApiResponse(code = 401, message = "Must be authenticated to access the XNAT REST API."),
                   @ApiResponse(code = 404, message = "The specified validation method was not found."),
                   @ApiResponse(code = 500, message = "An unexpected error occurred.")})
    @XapiRequestMapping(value = "validate/batch", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE, method = RequestMethod.POST)
    public ResponseEntity<Map<String, Validated>> validateBatch(@ApiParam("This is a map of element IDs, with each element ID corresponding to a map containing a value property, validation property, and optional set property. Both set and validation can specified with the validation property by using the form \"validation\": \"set:validation\".") @RequestBody final Map<String, Map<String, String>> elements) throws UnknownValidationSetException, InvalidValidationValueException {
        _log.debug("User {} is using the batch validation method to validate {} elements from IDs: {}", getSessionUser().getUsername(), elements.size(), elements.keySet());

        final Map<String, Validated> validations = new HashMap<>();
        for (final String id : elements.keySet()) {
            final Map<String, String> values = elements.get(id);
            final String              value  = values.get("value");
            if (StringUtils.isBlank(value)) {
                throw new InvalidValidationValueException(id);
            }
            final String validation;
            final String set;
            if (values.get("validation").contains(":")) {
                final String[] atoms = values.get("validation").split(":", 2);
                set = atoms[0];
                validation = atoms[1];
            } else {
                set = values.containsKey("set") ? values.get("set") : SpawnerValidationService.STANDARD_SET;
                validation = values.get("validation");
            }
            validations.put(id, _validationService.validate(set, validation, value));
        }

        return new ResponseEntity<>(validations, HttpStatus.OK);
    }

    @ExceptionHandler(InvalidYamlElementException.class)
    public ResponseEntity<String> handleInvalidYamlElementException(final InvalidYamlElementException exception) {
        return new ResponseEntity<>("An invalid YAML element was submitted. The invalid YAML was: " + exception.getInvalidElement(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(InvalidElementIdException.class)
    public ResponseEntity<String> handleInvalidElementIdException(final InvalidElementIdException exception) {
        return new ResponseEntity<>("An invalid element ID was requested. The invalid ID was: " + exception.getNamespace() + "/" + exception.getInvalidElementId(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(CircularReferenceException.class)
    public ResponseEntity<String> handleCircularReferenceException(final CircularReferenceException exception) {
        return new ResponseEntity<>("A circular reference was found in the requested element: " + exception.getElementId(), HttpStatus.BAD_REQUEST);
    }

    private String getFormattedNamespace(final String namespace) {
        return namespace.equals(SpawnerElement.DEFAULT_NAMESPACE) ? "default namespace" : namespace + " namespace";
    }

    private static final Logger _log = LoggerFactory.getLogger(SpawnerApi.class);

    private final SpawnerService           _service;
    private final SerializerService        _serializer;
    private final SpawnerValidationService _validationService;
}
