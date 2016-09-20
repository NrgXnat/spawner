/*
 * spawner: org.nrg.xnat.spawner.validation.Validated
 * XNAT http://www.xnat.org
 * Copyright (c) 2016, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.xnat.spawner.validation;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

public class Validated {
    private final boolean _valid;
    private final String _message;

    public static final Validated SUCCESS = new Validated();

    private Validated() {
        _valid = true;
        _message = "";
    }

    public Validated(final boolean valid, final String message) {
        _valid = valid;
        _message = message;
    }

    public boolean isValid() {
        return _valid;
    }

    public String getMessage() {
        return _message;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof Validated)) {
            return false;
        }

        final Validated validated = (Validated) o;

        return new EqualsBuilder()
                .append(_valid, validated._valid)
                .append(_message, validated._message)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(_valid)
                .append(_message)
                .toHashCode();
    }
}
