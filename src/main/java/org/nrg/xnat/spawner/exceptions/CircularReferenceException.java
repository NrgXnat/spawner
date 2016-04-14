package org.nrg.xnat.spawner.exceptions;

import org.nrg.framework.exceptions.NrgServiceException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class CircularReferenceException extends NrgServiceException {
    public CircularReferenceException(final String message) {
        super(message);
    }
}
