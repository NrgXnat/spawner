package org.nrg.xnat.spawner.rest;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.nrg.xdat.rest.AbstractXnatRestApi;
import org.nrg.xnat.spawner.services.SpawnerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import javax.inject.Inject;
import java.util.List;

@Api(description = "XNAT Spawner API")
@RestController
@RequestMapping(value = "/spawner")
public class SpawnerApi extends AbstractXnatRestApi {

    @ApiOperation(value = "Get list of users.", notes = "The primary users function returns a list of all users of the XNAT system.", response = String.class, responseContainer = "List")
    @ApiResponses({@ApiResponse(code = 200, message = "An array of users"), @ApiResponse(code = 500, message = "Unexpected error")})
    @RequestMapping(produces = {"application/json", "application/xml"}, method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<List<String>> getAvailableSpawnerElements() {
        final List<String> elementIds = _service.getAvailableSpawnerElementIds();
        if (_log.isDebugEnabled()) {
            _log.debug("Found " + elementIds.size() + " spawner element IDs.");
        }
        return new ResponseEntity<>(elementIds, HttpStatus.OK);
    }

    private static final Logger _log = LoggerFactory.getLogger(SpawnerApi.class);

    @Inject
    private SpawnerService _service;
}
