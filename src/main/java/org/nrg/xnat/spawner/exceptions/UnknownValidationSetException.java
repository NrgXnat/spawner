package org.nrg.xnat.spawner.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class UnknownValidationSetException extends Throwable {
    public UnknownValidationSetException() {
        super("No validation set requested!");
    }
    public UnknownValidationSetException(final String set, final String id) {
        super("Unknown validation set requested: " + set + "." + id);
    }
}
