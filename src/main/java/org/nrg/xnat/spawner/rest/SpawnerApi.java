package org.nrg.xnat.spawner.rest;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.apache.commons.lang3.StringUtils;
import org.nrg.framework.annotations.XapiRestController;
import org.nrg.xdat.rest.AbstractXnatRestApi;
import org.nrg.xnat.spawner.entities.SpawnerElement;
import org.nrg.xnat.spawner.exceptions.InvalidElementIdException;
import org.nrg.xnat.spawner.services.SpawnerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.inject.Inject;
import java.io.IOException;
import java.util.List;

@Api(description = "XNAT Spawner API")
@XapiRestController
@RequestMapping(value = "/spawner")
public class SpawnerApi extends AbstractXnatRestApi {

    @ApiOperation(value = "Get list of element IDs in the system.", notes = "The spawner element IDs function returns a list of all the IDs of spawner elements in the XNAT system.", response = String.class, responseContainer = "List")
    @ApiResponses({@ApiResponse(code = 200, message = "An array of spawner element IDs"), @ApiResponse(code = 500, message = "Unexpected error")})
    @RequestMapping(value = "ids", produces = "application/json", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<List<String>> getAvailableSpawnerElementIds() {
        final List<String> elementIds = _service.getAvailableSpawnerElementIds();
        if (_log.isDebugEnabled()) {
            _log.debug("Found " + elementIds.size() + " spawner element IDs.");
        }
        return new ResponseEntity<>(elementIds, HttpStatus.OK);
    }

    @ApiOperation(value = "Get list of spawner elements in the system.", notes = "The spawner element IDs function returns a list of all the IDs of spawner elements in the XNAT system.", response = String.class, responseContainer = "List")
    @ApiResponses({@ApiResponse(code = 200, message = "An array of spawner element IDs"), @ApiResponse(code = 500, message = "Unexpected error")})
    @RequestMapping(value = "elements", produces = "application/json", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<List<SpawnerElement>> getAvailableSpawnerElements() {
        final List<SpawnerElement> elements = _service.getAll();
        if (_log.isDebugEnabled()) {
            _log.debug("Found " + elements.size() + " spawner elements.");
        }
        return new ResponseEntity<>(elements, HttpStatus.OK);
    }

    @ApiOperation(value = "Get specified spawner element.", notes = "Retrieves the spawner element with the indicated ID.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Valid request"), @ApiResponse(code = 404, message = "Not found"), @ApiResponse(code = 500, message = "Unexpected error")})
    @RequestMapping(value = "elements/{elementId}", produces = "text/x-yaml", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<SpawnerElement> getSpawnerElement(@PathVariable("elementId") final String elementId) {
        final SpawnerElement element = _service.retrieve(elementId);
        if (element == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        if (_log.isDebugEnabled()) {
            _log.debug("Found spawner element with ID: " + elementId + ", returning.");
        }
        return new ResponseEntity<>(element, HttpStatus.OK);
    }

    @ApiOperation(value = "Updates the specified spawner element.", notes = "Updates the spawner element with the submitted data.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Valid request"), @ApiResponse(code = 404, message = "Not found"), @ApiResponse(code = 500, message = "Unexpected error")})
    @RequestMapping(value = "elements/{elementId}", produces = "text/x-yaml", method = RequestMethod.PUT)
    @ResponseBody
    public ResponseEntity<String> updateSpawnerElement(@PathVariable("elementId") final String elementId, @RequestBody final String yaml) {
        final SpawnerElement element = _service.retrieve(elementId);
        if (element == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        if (_log.isDebugEnabled()) {
            _log.debug("Found spawner element with ID: " + elementId + ", deleting.");
        }
        element.setYaml(yaml);
        _service.update(element);
        return new ResponseEntity<>(yaml, HttpStatus.OK);
    }

    @ApiOperation(value = "Get specified spawner element.", notes = "Retrieves the spawner element with the indicated ID.", response = Void.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Valid request"), @ApiResponse(code = 404, message = "Not found"), @ApiResponse(code = 500, message = "Unexpected error")})
    @RequestMapping(value = "elements/{elementId}", produces = "text/x-yaml", method = RequestMethod.DELETE)
    @ResponseBody
    public ResponseEntity<Void> deleteSpawnerElement(@PathVariable("elementId") final String elementId) {
        final SpawnerElement element = _service.retrieve(elementId);
        if (element == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        if (_log.isDebugEnabled()) {
            _log.debug("Found spawner element with ID: " + elementId + ", deleting.");
        }
        _service.delete(element);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @ApiOperation(value = "Create a new spawner element.", notes = "The primary users function returns a list of all users of the XNAT system.", response = String.class, responseContainer = "List")
    @ApiResponses({@ApiResponse(code = 200, message = "An array of users"), @ApiResponse(code = 400, message = "Bad request, likely an invalid, missing, or duplicated element ID."), @ApiResponse(code = 500, message = "Unexpected error")})
    @RequestMapping(value = "elements", consumes = {"text/plain", "text/x-yaml"}, produces = "text/x-yaml", method = RequestMethod.POST)
    @ResponseBody
    public ResponseEntity<String> setSpawnerElement(@RequestBody final String yaml) throws IOException, InvalidElementIdException {
        final SpawnerElement element = _service.parse(yaml);
        if (StringUtils.isBlank(element.getElementId())) {
            throw new InvalidElementIdException("The submitted data does not compose a valid YAML element: it must start with \"elementId:\":");
        }
        if (_log.isDebugEnabled()) {
            _log.debug("Found spawner element ID: " + element.getElementId());
        }
        _service.create(element);
        return new ResponseEntity<>(element.getYaml(), HttpStatus.OK);
    }

    @ApiOperation(value = "Resolves the specified spawner element.", notes = "This method retrieves the spawner element with the indicated ID, then resolves all of the referenced child elements as well, and renders a fully resolved YAML document that describes a complete interface.", response = String.class)
    @ApiResponses({@ApiResponse(code = 200, message = "Valid request"), @ApiResponse(code = 404, message = "Not found"), @ApiResponse(code = 500, message = "Unexpected error")})
    @RequestMapping(value = "resolve/{elementId}", produces = "text/x-yaml", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<String> resolve(@PathVariable("elementId") final String elementId) {
        final SpawnerElement element = _service.retrieve(elementId);
        if (element == null) {
            return new ResponseEntity<>("The element with ID " + elementId + " was not found.", HttpStatus.NOT_FOUND);
        }
        if (_log.isDebugEnabled()) {
            _log.debug("Found spawner element with ID: " + elementId + ", returning.");
        }
        return new ResponseEntity<>(element.getYaml(), HttpStatus.OK);
    }

    private static final Logger _log = LoggerFactory.getLogger(SpawnerApi.class);

    @Inject
    private SpawnerService _service;
}
