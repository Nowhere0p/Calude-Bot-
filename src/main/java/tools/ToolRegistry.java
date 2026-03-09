package tools;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.openai.models.chat.completions.ChatCompletionTool;

public class ToolRegistry {
    private final Map<String, Tool> tools = new HashMap<>();

    public void addTool(Tool tool) {
        tools.put(tool.getDefinition().function().name(), tool);
    }

    public List<ChatCompletionTool> getDefinitions() {
        return tools.values().stream().map(Tool::getDefinition).toList();
    }
    public Tool getTool(String name) {
        return tools.get(name);
    }
    public boolean hasTool(String name) {
        return tools.containsKey(name);
    }

}
