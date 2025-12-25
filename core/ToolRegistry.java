package core;

import java.util.*;
import java.util.function.Supplier;
import tool.Tool;

public class ToolRegistry {
    private final LinkedHashMap<String, Supplier<Tool>> toolFactoryRegistry = new LinkedHashMap<>();

    public void register(String toolName, Supplier<Tool> toolFactory) {
        Objects.requireNonNull(toolName, "Tool name cannot be null");
        Objects.requireNonNull(toolFactory, "Tool factory cannot be null");
        toolFactoryRegistry.put(toolName, toolFactory);
    }

    public List<String> toolNames() {
        return Collections.unmodifiableList(new ArrayList<>(toolFactoryRegistry.keySet()));
    }

    public Tool create(String requestedToolName) {
        Supplier<Tool> matchingToolFactory = toolFactoryRegistry.get(requestedToolName);
        if (matchingToolFactory == null) {
            throw new IllegalArgumentException("Unknown tool: '" + requestedToolName + "'");
        }
        return matchingToolFactory.get();
    }
}