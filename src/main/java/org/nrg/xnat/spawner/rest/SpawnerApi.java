package org.nrg.xnat.spawner.rest;

import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.exception.ConstraintViolationException;
import org.nrg.framework.annotations.XapiRestController;
import org.nrg.framework.services.SerializerService;
import org.nrg.xdat.rest.AbstractXapiRestController;
import org.nrg.xdat.security.services.RoleHolder;
import org.nrg.xdat.security.services.UserManagementServiceI;
import org.nrg.xnat.spawner.entities.SpawnerElement;
import org.nrg.xnat.spawner.exceptions.CircularReferenceException;
import org.nrg.xnat.spawner.exceptions.InvalidElementIdException;
import org.nrg.xnat.spawner.exceptions.InvalidYamlElementException;
import org.nrg.xnat.spawner.services.SpawnerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@Api(description = "XNAT Spawner API")
@XapiRestController
@RequestMapping(value = "/spawner")
public class SpawnerApi extends AbstractXapiRestController {
    @Autowired
    public SpawnerApi(final UserManagementServiceI userManagementService, final RoleHolder roleHolder, final SpawnerService service, final SerializerService serializer) {
        super(userManagementService, roleHolder);
        _service = service;
        _serializer = serializer;
    }

    @ApiOperation(value = "Get list of available element namespaces in the system.", notes = "The spawner element namespaces provide organizational separation of spawner elements. This call returns a list of the namespaces in the XNAT system.", response = String.class, responseContainer = "List")
    @ApiResponses({@ApiResponse(code = 200, message = "A list of spawner element namespaces."), @ApiResponse(code = 500, message = "Unexpected error")})
    @RequestMapping(value = "namespaces", produces = "application/json", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<List<String>> getNamespaces() {
        final List<String> elementIds = _service.getNamespaces();
        if (_log.isDebugEnabled()) {
            _log.debug("Found " + elementIds.size() + " spawner element IDs.");
        }
        return new ResponseEntity<>(elementIds, HttpStatus.OK);
    }

    @ApiOperation(value = "Get list of element IDs in the system's default namespace.", notes = "The spawner element IDs function returns a list of all the IDs of spawner elements in the default namespace of the XNAT system.", response = String.class, responseContainer = "List")
    @ApiResponses({@ApiResponse(code = 200, message = "A list of spawner element IDs in the default namespace."), @ApiResponse(code = 500, message = "Unexpected error")})
    @RequestMapping(value = "ids", produces = "application/json", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<List<String>> getDefaultElementIds() {
        return getNamespacedElementIds(SpawnerElement.DEFAULT_NAMESPACE);
    }

    @ApiOperation(value = "Get list of element IDs in the specified namespace.", notes = "The spawner element IDs function returns a list of all the IDs of spawner elements in the specified namespace of the XNAT system.", response = String.class, responseContainer = "List")
    @ApiResponses({@ApiResponse(code = 200, message = "A list of spawner element IDs for the specified namespace."), @ApiResponse(code = 404, message = "Namespace not found"), @ApiResponse(code = 500, message = "Unexpected error")})
    @RequestMapping(value = "ids/{namespace}", produces = "application/json", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<List<String>> getNamespacedElementIds(@PathVariable final String namespace) {
        final List<String> elementIds = _service.getNamespacedElementIds(namespace);
        if (_log.isDebugEnabled()) {
            _log.debug("Found " + elementIds.size() + " spawner element IDs in the " + (getFormattedNamespace(namespace)) + ".");
        }
        return new ResponseEntity<>(elementIds, HttpStatus.OK);
    }

    @ApiOperation(value = "Get list of spawner elements in the system's default namespace.", notes = "The default namespace spawner element function returns a list of all of the spawner elements in the default namespace of the XNAT system.", response = SpawnerElement.class, responseContainer = "List")
    @ApiResponses({@ApiResponse(code = 200, message = "A list of spawner elements from the default namespace."), @ApiResponse(code = 500, message = "Unexpected error")})
    @RequestMapping(value = "elements", produces = "application/json", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<List<SpawnerElement>> getDefaultElements() {
        return getNamespacedElements(SpawnerElement.DEFAULT_NAMESPACE);
    }

    @ApiOperation(value = "Get list of spawner elements in the specified namespace.", notes = "The namespaced spawner element function returns a list of all of the spawner elements in the specified namespace of the XNAT system.", response = SpawnerElement.class, responseContainer = "List")
    @ApiResponses({@ApiResponse(code = 200, message = "A list of spawner elements from the specified namespace."), @ApiResponse(code = 404, message = "Namespace not found"), @ApiResponse(code = 500, message = "Unexpected error")})
    @RequestMapping(value = "elements/{namespace}", produces = "application/json", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<List<SpawnerElement>> getNamespacedElements(@PathVariable("namespace") final String namespace) {
        final List<SpawnerElement> elements = _service.getNamespacedElements(namespace);
        if (_log.isDebugEnabled()) {
            _log.debug("Found " + elements.size() + " spawner elements in the " + (getFormattedNamespace(namespace)) + ".");
        }
        return new ResponseEntity<>(elements, HttpStatus.OK);
    }

    @ApiOperation(value = "Refreshes the spawner elements in the specified namespace from the corresponding element definition file.", notes = "The refresh spawner namespace updates all of the spawner elements in the specified element definition file of the XNAT system. This will not delete or update any elements that are not specified in the element definition file", response = Void.class)
    @ApiResponses({@ApiResponse(code = 200, message = "The spawner elements in the specified namespace were successfully refreshed."), @ApiResponse(code = 404, message = "Namespace not found"), @ApiResponse(code = 500, message = "Unexpected error")})
    @RequestMapping(value = "elements/{namespace}", produces = "application/json", method = RequestMethod.PUT)
    @ResponseBody
    public ResponseEntity<Void> refreshNamespacedElements(@PathVariable("namespace") final String namespace) throws InvalidElementIdException {
        final HttpStatus status = isPermitted();
        if (status != null) {
            return new ResponseEntity<>(status);
        }
        _service.refreshNamespace(namespace);
        if (_log.isInfoEnabled()) {
            _log.info("User {} deleted all of the existing spawner elements in the namespace {}.", getSessionUser().getLogin(), getFormattedNamespace(namespace));
        }
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @ApiOperation(value = "Purges the existing spawner elements in the specified namespace and refreshes the elements from the corresponding element definition file.", notes = "The refresh spawner namespace updates all of the spawner elements in the specified element definition file of the XNAT system. Any elements that are not specified in the element definition file will be purged from the system.", response = Void.class)
    @ApiResponses({@ApiResponse(code = 200, message = "The spawner elements in the specified namespace were successfully purged and refreshed."), @ApiResponse(code = 404, message = "Namespace not found"), @ApiResponse(code = 500, message = "Unexpected error")})
    @RequestMapping(value = "elements/{namespace}", produces = "application/json", method = RequestMethod.POST)
    @ResponseBody
    public ResponseEntity<Void> purgeAndRefreshNamespacedElements(@PathVariable("namespace") final String namespace) throws InvalidElementIdException {
        final HttpStatus status = isPermitted();
        if (status != null) {
            return new ResponseEntity<>(status);
        }
        _service.purgeAndRefreshNamespace(namespace);
        if (_log.isInfoEnabled()) {
            _log.info("User {} deleted all of the existing spawner elements in the namespace {}.", getSessionUser().getLogin(), getFormattedNamespace(namespace));
        }
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @ApiOperation(value = "Deletes all spawner elements in the specified namespace.", notes = "The delete spawner namespace deletes all of the spawner elements in the specified namespace of the XNAT system.", response = Void.class)
    @ApiResponses({@ApiResponse(code = 200, message = "The spawner elements in the specified namespace were successfully deleted."), @ApiResponse(code = 404, message = "Namespace not found"), @ApiResponse(code = 500, message = "Unexpected error")})
    @RequestMapping(value = "elements/{namespace}", produces = "application/json", method = RequestMethod.DELETE)
    @ResponseBody
    public ResponseEntity<Void> deleteNamespacedElements(@PathVariable("namespace") final String namespace) {
        final HttpStatus status = isPermitted();
        if (status != null) {
            return new ResponseEntity<>(status);
        }
        _service.deleteNamespace(namespace);
        if (_log.isInfoEnabled()) {
            _log.info("User {} deleted all of the existing spawner elements in the namespace {}.", getSessionUser().getLogin(), getFormattedNamespace(namespace));
        }
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @ApiOperation(value = "Get the specified spawner element from the default namespace.", notes = "Retrieves the spawner element with the indicated ID from the default namespace.", response = SpawnerElement.class)
    @ApiResponses({@ApiResponse(code = 200, message = "The spawner element with the specified ID from the default namespace."), @ApiResponse(code = 404, message = "Not found"), @ApiResponse(code = 500, message = "Unexpected error")})
    @RequestMapping(value = "element/{elementId}", produces = "application/json", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<SpawnerElement> getDefaultElement(@PathVariable("elementId") final String elementId) {
        return getNamespacedElement(SpawnerElement.DEFAULT_NAMESPACE, elementId);
    }

    @ApiOperation(value = "Get the specified spawner element from the specified namespace.", notes = "Retrieves the spawner element with the indicated ID from the specified namespace.", response = SpawnerElement.class)
    @ApiResponses({@ApiResponse(code = 200, message = "The spawner element with the specified ID from the default namespace."), @ApiResponse(code = 404, message = "Namespace or element ID not found"), @ApiResponse(code = 500, message = "Unexpected error")})
    @RequestMapping(value = "element/{namespace}/{elementId}", produces = "application/json", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<SpawnerElement> getNamespacedElement(@PathVariable("namespace") String namespace, @PathVariable("elementId") final String elementId) {
        final SpawnerElement element = _service.retrieve(namespace, elementId);
        if (element == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        if (_log.isDebugEnabled()) {
            _log.debug("Found spawner element with ID " + elementId + " in the " + getFormattedNamespace(namespace) + ".");
        }
        return new ResponseEntity<>(element, HttpStatus.OK);
    }

    @ApiOperation(value = "Updates the specified spawner element.", notes = "Updates the spawner element in the default namespace with the submitted data. This method returns the parsed and validated YAML content of the spawner element on success.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "The specified element was successfully updated."), @ApiResponse(code = 403, message = "Access denied"), @ApiResponse(code = 404, message = "Namespace or element ID not found"), @ApiResponse(code = 500, message = "Unexpected error")})
    @RequestMapping(value = "element/{elementId}", produces = "text/x-yaml", method = RequestMethod.PUT)
    @ResponseBody
    public ResponseEntity<String> updateDefaultElement(@PathVariable("elementId") final String elementId, @RequestBody final String yaml) {
        return updateNamespacedElement(SpawnerElement.DEFAULT_NAMESPACE, elementId, yaml);
    }

    @ApiOperation(value = "Updates the specified spawner element.", notes = "Updates the spawner element in the specified namespace with the submitted data. This method returns the parsed and validated YAML content of the spawner element on success.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "The specified element was successfully updated."), @ApiResponse(code = 403, message = "Access denied"), @ApiResponse(code = 404, message = "Namespace or element ID not found"), @ApiResponse(code = 500, message = "Unexpected error")})
    @RequestMapping(value = "element/{namespace}/{elementId}", produces = "text/x-yaml", method = RequestMethod.PUT)
    @ResponseBody
    public ResponseEntity<String> updateNamespacedElement(@PathVariable("namespace") String namespace, @PathVariable("elementId") final String elementId, @RequestBody final String yaml) {
        final HttpStatus status = isPermitted();
        if (status != null) {
            return new ResponseEntity<>(status);
        }
        final SpawnerElement element = _service.retrieve(namespace, elementId);
        if (element == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        if (_log.isDebugEnabled()) {
            _log.debug("Found spawner element with ID " + elementId + " in the " + getFormattedNamespace(namespace) + ", deleting.");
        }
        element.setYaml(yaml);
        _service.update(element);
        return new ResponseEntity<>(yaml, HttpStatus.OK);
    }

    @ApiOperation(value = "Deletes the specified spawner element.", notes = "Deletes the spawner element in the default namespace.", response = Void.class)
    @ApiResponses({@ApiResponse(code = 200, message = "The specified element was successfully deleted."), @ApiResponse(code = 403, message = "Access denied"), @ApiResponse(code = 404, message = "Namespace or element ID not found"), @ApiResponse(code = 500, message = "Unexpected error")})
    @RequestMapping(value = "element/{elementId}", produces = "text/x-yaml", method = RequestMethod.DELETE)
    @ResponseBody
    public ResponseEntity<Void> deleteDefaultElement(@PathVariable("elementId") final String elementId) {
        return deleteNamespacedElement(SpawnerElement.DEFAULT_NAMESPACE, elementId);
    }

    @ApiOperation(value = "Deletes the specified spawner element.", notes = "Deletes the spawner element in the specified namespace.", response = Void.class)
    @ApiResponses({@ApiResponse(code = 200, message = "The specified element was successfully deleted."), @ApiResponse(code = 403, message = "Access denied"), @ApiResponse(code = 404, message = "Namespace or element ID not found"), @ApiResponse(code = 500, message = "Unexpected error")})
    @RequestMapping(value = "element/{namespace}/{elementId}", produces = "text/x-yaml", method = RequestMethod.DELETE)
    @ResponseBody
    public ResponseEntity<Void> deleteNamespacedElement(@PathVariable("namespace") String namespace, @PathVariable("elementId") final String elementId) {
        final HttpStatus status = isPermitted();
        if (status != null) {
            return new ResponseEntity<>(status);
        }
        final SpawnerElement element = _service.retrieve(elementId);
        if (element == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        if (_log.isDebugEnabled()) {
            _log.debug("Found spawner element with ID " + elementId + " in the " + getFormattedNamespace(namespace) + ", deleting.");
        }
        _service.delete(element);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @ApiOperation(value = "Create a new spawner element in the default namespace.", notes = "Creates a new spawner element in the default namespace from the submitted YAML. This method returns the parsed and validated YAML content of the spawner element on success.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "The new spawner element was successfully created."), @ApiResponse(code = 400, message = "Bad request, likely an invalid, missing, or duplicated element ID."), @ApiResponse(code = 403, message = "Access denied"), @ApiResponse(code = 500, message = "Unexpected error")})
    @RequestMapping(value = "element", consumes = {"text/plain", "text/x-yaml"}, produces = "text/x-yaml", method = RequestMethod.POST)
    @ResponseBody
    public ResponseEntity<String> createDefaultElement(@RequestBody final String yaml) throws IOException, InvalidElementIdException, InvalidYamlElementException {
        return createNamespacedElement(SpawnerElement.DEFAULT_NAMESPACE, yaml);
    }

    @ApiOperation(value = "Create a new spawner element in the specified namespace.", notes = "Creates a new spawner element in the specified namespace from the submitted YAML. This method returns the parsed and validated YAML content of the spawner element on success.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "The new spawner element was successfully created."), @ApiResponse(code = 400, message = "Bad request, likely an invalid, missing, or duplicated element ID."), @ApiResponse(code = 403, message = "Access denied"), @ApiResponse(code = 500, message = "Unexpected error")})
    @RequestMapping(value = "element/{namespace}", consumes = {"text/plain", "text/x-yaml"}, produces = "text/x-yaml", method = RequestMethod.POST)
    @ResponseBody
    public ResponseEntity<String> createNamespacedElement(@PathVariable("namespace") String namespace, @RequestBody final String yaml) throws IOException, InvalidElementIdException, InvalidYamlElementException {
        final SpawnerElement element = _service.parse(yaml);
        if (StringUtils.isBlank(element.getElementId())) {
            throw new InvalidYamlElementException(yaml);
        }
        element.setNamespace(namespace);
        if (_log.isDebugEnabled()) {
            _log.debug("Trying to create new spawner element with ID " + element.getElementId() + " in the " + getFormattedNamespace(namespace) + ".");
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
    @ApiResponses({@ApiResponse(code = 200, message = "The specified element was successfully located and resolved."), @ApiResponse(code = 404, message = "Element ID not found."), @ApiResponse(code = 500, message = "Unexpected error.")})
    @RequestMapping(value = "resolve/{elementId}", produces = "application/json", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<JsonNode> resolveDefaultElement(@PathVariable("elementId") final String elementId) throws CircularReferenceException, InvalidElementIdException, IOException {
        return resolveNamespacedElement(SpawnerElement.DEFAULT_NAMESPACE, elementId);
    }

    @ApiOperation(value = "Resolves the specified spawner element from the specified namespace.", notes = "This method retrieves the spawner element with the indicated ID from the specified namespace, then resolves all of the referenced child elements as well, and renders a fully resolved YAML document that describes a complete interface.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "The specified element was successfully located and resolved."), @ApiResponse(code = 404, message = "Namespace or element ID not found."), @ApiResponse(code = 500, message = "Unexpected error.")})
    @RequestMapping(value = "resolve/{namespace}/{elementId}", produces = "application/json", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<JsonNode> resolveNamespacedElement(@PathVariable("namespace") String namespace, @PathVariable("elementId") final String elementId) throws CircularReferenceException, InvalidElementIdException, IOException {
        final SpawnerElement element = _service.retrieve(namespace, elementId);
        if (element == null) {
            throw new InvalidElementIdException(getFormattedNamespace(namespace), elementId);
        }
        if (_log.isDebugEnabled()) {
            _log.debug("Found spawner element with ID: " + elementId + ", returning.");
        }
        return new ResponseEntity<>(_serializer.deserializeYaml(_service.resolve(namespace, elementId)), HttpStatus.OK);
    }

    @ExceptionHandler(InvalidYamlElementException.class)
    public ResponseEntity<String> handleInvalidYamlElementException(final InvalidYamlElementException exception) {
        return new ResponseEntity<>("An invalid YAML element was submitted. The invalid YAML was: " + exception.getInvalidElement(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(InvalidElementIdException.class)
    public ResponseEntity<String> handleInvalidElementIdException(final InvalidElementIdException exception) {
        return new ResponseEntity<>("An invalid element ID was requested. The invalid ID was: " + exception.getNamespace() + "/" + exception.getInvalidElementId(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(CircularReferenceException.class)
    public ResponseEntity<String> handleCircularReferenceException(final CircularReferenceException exception) {
        return new ResponseEntity<>("A circular reference was found in the requested element: " + exception.getElementId(), HttpStatus.BAD_REQUEST);
    }

    private String getFormattedNamespace(final String namespace) {
        return namespace.equals(SpawnerElement.DEFAULT_NAMESPACE) ? "default namespace" : namespace + " namespace";
    }

    private static final Logger _log = LoggerFactory.getLogger(SpawnerApi.class);

    private final SpawnerService    _service;
    private final SerializerService _serializer;
}
