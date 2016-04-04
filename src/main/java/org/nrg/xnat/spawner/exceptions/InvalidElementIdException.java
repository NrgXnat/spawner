package org.nrg.xnat.spawner.exceptions;

public class InvalidElementIdException extends Exception {
    /**
     * {@inheritDoc}
     */
    public InvalidElementIdException() {
        super();
    }

    /**
     * {@inheritDoc}
     */
    public InvalidElementIdException(final String message) {
        super(message);
    }

    /**
     * {@inheritDoc}
     */
    public InvalidElementIdException(final Throwable cause) {
        super(cause);
    }

    /**
     * {@inheritDoc}
     */
    public InvalidElementIdException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
