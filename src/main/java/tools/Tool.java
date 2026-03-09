package tools;


import com.openai.models.chat.completions.ChatCompletionTool;

public interface Tool {
    ChatCompletionTool getDefinition();
    String execute(String input);
    
}
