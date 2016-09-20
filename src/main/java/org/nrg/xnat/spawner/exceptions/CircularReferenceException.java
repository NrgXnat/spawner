/*
 * spawner: org.nrg.xnat.spawner.exceptions.CircularReferenceException
 * XNAT http://www.xnat.org
 * Copyright (c) 2016, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnat.spawner.exceptions;

import org.nrg.framework.exceptions.NrgServiceException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST, reason = "A circular reference was found in the requested element.")
public class CircularReferenceException extends NrgServiceException {
    public CircularReferenceException(final String elementId) {
        super("A circular reference was found in the requested element: " + elementId);
        _elementId = elementId;
    }

    public String getElementId() {
        return _elementId;
    }

    private final String _elementId;
}
