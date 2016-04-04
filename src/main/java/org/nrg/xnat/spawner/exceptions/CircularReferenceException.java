package org.nrg.xnat.spawner.exceptions;

import org.nrg.framework.exceptions.NrgServiceException;

public class CircularReferenceException extends NrgServiceException {
    /**
     * {@inheritDoc}
     */
    public CircularReferenceException() {
        super();
    }

    /**
     * {@inheritDoc}
     */
    public CircularReferenceException(final String message) {
        super(message);
    }

    /**
     * {@inheritDoc}
     */
    public CircularReferenceException(final Throwable cause) {
        super(cause);
    }

    /**
     * {@inheritDoc}
     */
    public CircularReferenceException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
