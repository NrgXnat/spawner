package org.nrg.xnat.spawner.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidElementIdException extends Exception {
    /**
     * {@inheritDoc}
     */
    public InvalidElementIdException(final String message) {
        super(message);
    }
}
