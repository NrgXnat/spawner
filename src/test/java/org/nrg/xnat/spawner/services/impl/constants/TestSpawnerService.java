package org.nrg.xnat.spawner.services.impl.constants;

import org.nrg.xnat.spawner.entities.SpawnerElement;
import org.nrg.xnat.spawner.exceptions.InvalidElementIdException;
import org.nrg.xnat.spawner.services.impl.AbstractSpawnerService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TestSpawnerService extends AbstractSpawnerService {
    @Override
    public List<String> getAvailableSpawnerElementIds() {
        return new ArrayList<>(CONSTANT_ELEMENTS.keySet());
    }

    @Override
    public SpawnerElement retrieve(final String elementId) {
        return CONSTANT_ELEMENTS.get(elementId);
    }

    public static final String SIMPLE_YAML_RESOLVED = "This isn't really YAML, just a string with references:\n" +
                                                      " * This is from SIMPLE_YAML_ONE\n" +
                                                      " * This is from SIMPLE_YAML_TWO\n" +
                                                      " * This is from SIMPLE_YAML_THREE\n";

    public static final String SIMPLE_ID_ROOT = "SIMPLE_ROOT";

    private static final String SIMPLE_ID_ONE   = "SIMPLE_ONE";
    private static final String SIMPLE_ID_TWO   = "SIMPLE_TWO";
    private static final String SIMPLE_ID_THREE = "SIMPLE_THREE";

    private static final String SIMPLE_YAML_ROOT  = "This isn't really YAML, just a string with references:\n" +
                                                    " * #{SIMPLE_ONE}\n" +
                                                    " * #{SIMPLE_TWO}\n" +
                                                    " * #{SIMPLE_THREE}\n";
    private static final String SIMPLE_YAML_ONE   = "This is from SIMPLE_YAML_ONE";
    private static final String SIMPLE_YAML_TWO   = "This is from SIMPLE_YAML_TWO";
    private static final String SIMPLE_YAML_THREE = "This is from SIMPLE_YAML_THREE";

    public static final String COMPLEX_YAML_RESOLVED = "This isn't really YAML, just a string with references:\n" +
                                                       " * This is from COMPLEX_YAML_ONE, it includes COMPLEX_ONE_ONE, COMPLEX_ONE_TWO, and COMPLEX_ONE_THREE\n" +
                                                       " * This is from COMPLEX_YAML_TWO, it includes COMPLEX_TWO_ONE, COMPLEX_TWO_TWO, and COMPLEX_TWO_THREE\n" +
                                                       " * This is from COMPLEX_YAML_THREE, it includes COMPLEX_THREE_ONE, COMPLEX_THREE_TWO, and COMPLEX_THREE_THREE\n";

    public static final String COMPLEX_ID_ROOT = "COMPLEX_ROOT";

    private static final String COMPLEX_ID_ONE         = "COMPLEX_ONE";
    private static final String COMPLEX_ID_TWO         = "COMPLEX_TWO";
    private static final String COMPLEX_ID_THREE       = "COMPLEX_THREE";
    private static final String COMPLEX_ID_ONE_ONE     = "COMPLEX_ONE_ONE";
    private static final String COMPLEX_ID_ONE_TWO     = "COMPLEX_ONE_TWO";
    private static final String COMPLEX_ID_ONE_THREE   = "COMPLEX_ONE_THREE";
    private static final String COMPLEX_ID_TWO_ONE     = "COMPLEX_TWO_ONE";
    private static final String COMPLEX_ID_TWO_TWO     = "COMPLEX_TWO_TWO";
    private static final String COMPLEX_ID_TWO_THREE   = "COMPLEX_TWO_THREE";
    private static final String COMPLEX_ID_THREE_ONE   = "COMPLEX_THREE_ONE";
    private static final String COMPLEX_ID_THREE_TWO   = "COMPLEX_THREE_TWO";
    private static final String COMPLEX_ID_THREE_THREE = "COMPLEX_THREE_THREE";

    private static final String COMPLEX_YAML_ROOT        = "This isn't really YAML, just a string with references:\n" +
                                                           " * #{COMPLEX_ONE}\n" +
                                                           " * #{COMPLEX_TWO}\n" +
                                                           " * #{COMPLEX_THREE}\n";
    private static final String COMPLEX_YAML_ONE         = "This is from COMPLEX_YAML_ONE, it includes #{COMPLEX_ONE_ONE}, #{COMPLEX_ONE_TWO}, and #{COMPLEX_ONE_THREE}";
    private static final String COMPLEX_YAML_TWO         = "This is from COMPLEX_YAML_TWO, it includes #{COMPLEX_TWO_ONE}, #{COMPLEX_TWO_TWO}, and #{COMPLEX_TWO_THREE}";
    private static final String COMPLEX_YAML_THREE       = "This is from COMPLEX_YAML_THREE, it includes #{COMPLEX_THREE_ONE}, #{COMPLEX_THREE_TWO}, and #{COMPLEX_THREE_THREE}";
    private static final String COMPLEX_YAML_ONE_ONE     = "COMPLEX_ONE_ONE";
    private static final String COMPLEX_YAML_ONE_TWO     = "COMPLEX_ONE_TWO";
    private static final String COMPLEX_YAML_ONE_THREE   = "COMPLEX_ONE_THREE";
    private static final String COMPLEX_YAML_TWO_ONE     = "COMPLEX_TWO_ONE";
    private static final String COMPLEX_YAML_TWO_TWO     = "COMPLEX_TWO_TWO";
    private static final String COMPLEX_YAML_TWO_THREE   = "COMPLEX_TWO_THREE";
    private static final String COMPLEX_YAML_THREE_ONE   = "COMPLEX_THREE_ONE";
    private static final String COMPLEX_YAML_THREE_TWO   = "COMPLEX_THREE_TWO";
    private static final String COMPLEX_YAML_THREE_THREE = "COMPLEX_THREE_THREE";

    private static final Map<String, SpawnerElement> CONSTANT_ELEMENTS = new HashMap<String, SpawnerElement>() {{
        try {
            put(SIMPLE_ID_ROOT, new SpawnerElement(SIMPLE_ID_ROOT, SIMPLE_YAML_ROOT));
            put(SIMPLE_ID_ONE, new SpawnerElement(SIMPLE_ID_ONE, SIMPLE_YAML_ONE));
            put(SIMPLE_ID_TWO, new SpawnerElement(SIMPLE_ID_TWO, SIMPLE_YAML_TWO));
            put(SIMPLE_ID_THREE, new SpawnerElement(SIMPLE_ID_THREE, SIMPLE_YAML_THREE));
            put(COMPLEX_ID_ROOT, new SpawnerElement(COMPLEX_ID_ROOT, COMPLEX_YAML_ROOT));
            put(COMPLEX_ID_ONE, new SpawnerElement(COMPLEX_ID_ONE, COMPLEX_YAML_ONE));
            put(COMPLEX_ID_TWO, new SpawnerElement(COMPLEX_ID_TWO, COMPLEX_YAML_TWO));
            put(COMPLEX_ID_THREE, new SpawnerElement(COMPLEX_ID_THREE, COMPLEX_YAML_THREE));
            put(COMPLEX_ID_ONE_ONE, new SpawnerElement(COMPLEX_ID_ONE_ONE, COMPLEX_YAML_ONE_ONE));
            put(COMPLEX_ID_ONE_TWO, new SpawnerElement(COMPLEX_ID_ONE_TWO, COMPLEX_YAML_ONE_TWO));
            put(COMPLEX_ID_ONE_THREE, new SpawnerElement(COMPLEX_ID_ONE_THREE, COMPLEX_YAML_ONE_THREE));
            put(COMPLEX_ID_TWO_ONE, new SpawnerElement(COMPLEX_ID_TWO_ONE, COMPLEX_YAML_TWO_ONE));
            put(COMPLEX_ID_TWO_TWO, new SpawnerElement(COMPLEX_ID_TWO_TWO, COMPLEX_YAML_TWO_TWO));
            put(COMPLEX_ID_TWO_THREE, new SpawnerElement(COMPLEX_ID_TWO_THREE, COMPLEX_YAML_TWO_THREE));
            put(COMPLEX_ID_THREE_ONE, new SpawnerElement(COMPLEX_ID_THREE_ONE, COMPLEX_YAML_THREE_ONE));
            put(COMPLEX_ID_THREE_TWO, new SpawnerElement(COMPLEX_ID_THREE_TWO, COMPLEX_YAML_THREE_TWO));
            put(COMPLEX_ID_THREE_THREE, new SpawnerElement(COMPLEX_ID_THREE_THREE, COMPLEX_YAML_THREE_THREE));
        } catch (InvalidElementIdException ignored) {
            // This just won't happen here.
        }
    }};
}
