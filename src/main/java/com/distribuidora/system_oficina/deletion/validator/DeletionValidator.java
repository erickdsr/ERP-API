package com.distribuidora.system_oficina.deletion.validator;

import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class DeletionValidator {

    public boolean allowsPhysicalDeletion(Map<String, Long> dependencies) {
        return dependencies.values().stream().noneMatch(count -> count > 0);
    }
}
