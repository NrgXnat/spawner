/*
 * spawner: org.nrg.xnat.spawner.exceptions.InvalidYamlElementException
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnat.spawner.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST, reason = "An invalid YAML element was submitted.")
public class InvalidYamlElementException extends Exception {
    public InvalidYamlElementException(final String invalidElement) {
        super("An invalid YAML element was submitted: " + invalidElement);
        _invalidElement = invalidElement;
    }

    public String getInvalidElement() {
        return _invalidElement;
    }

    private final String _invalidElement;
}
