
import java.util.*;

import com.fasterxml.jackson.core.JsonFactoryBuilder;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.core.JsonField;
import com.openai.core.JsonValue;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionAssistantMessageParam;
import com.openai.models.chat.completions.ChatCompletionCreateParams;
import com.openai.models.chat.completions.ChatCompletionMessageParam;
import com.openai.models.chat.completions.ChatCompletionMessageToolCall;
import com.openai.models.chat.completions.ChatCompletionUserMessageParam;

import tools.FileReadTool;
import tools.Tool;
import tools.ToolRegistry;

public class Main {
    static ToolRegistry toolRegistry;
    public static void main(String[] args) {
        if (args.length < 2 || !"-p".equals(args[0])) {
            System.err.println("Usage: program -p <prompt>");
            System.exit(1);
        }

      List<ChatCompletionMessageParam> messages = new ArrayList<>();
        messages.add(ChatCompletionMessageParam
            .ofUser(ChatCompletionUserMessageParam.builder()
            .role(JsonValue.from("user"))
            .content(args[1])
        .build()));

        String apiKey = System.getenv("OPENROUTER_API_KEY");
        String baseUrl = System.getenv("OPENROUTER_BASE_URL");
        if (baseUrl == null || baseUrl.isEmpty()) {
            baseUrl = "https://openrouter.ai/api/v1";
        }

        if (apiKey == null || apiKey.isEmpty()) {
            throw new RuntimeException("OPENROUTER_API_KEY is not set");
        }
/*-------------  Handle Tool Registration ----------------*/
        toolRegistry = new ToolRegistry();
        toolRegistry.addTool(new FileReadTool());

/*-------------  Initialize OpenAI Client ----------------*/
        OpenAIClient client = OpenAIOkHttpClient.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .build();
    while (true) {
        
        ChatCompletion response = client.chat().completions().create(
                ChatCompletionCreateParams.builder()
                        .model("anthropic/claude-haiku-4.5")
                        .messages(messages)
                        .tools(toolRegistry.getDefinitions())
                        .build()
        );
      

        if (response.choices().isEmpty()) {
            throw new RuntimeException("no choices in response");
        }    
        var choice =response.choices().get(0);
        var toolsOpt= choice.message().toolCalls();
      
        if(toolsOpt.isPresent() && !toolsOpt.get().isEmpty()) {
            var toolCalls = toolsOpt.get();
            for(var toolCall : toolCalls) {
                handleToolExecution(toolCall);
            }
        } else {
             System.out.print(choice.message().content().orElse(""));
            break;
        }

          messages.add(ChatCompletionMessageParam
            .ofAssistant(ChatCompletionAssistantMessageParam.builder()
            .role(JsonValue.from("assistant"))
            .content(response.choices().get(0).message().content().orElse(null))
            .toolCalls(toolsOpt.get())
        .build()));

        }
    }
        
       
    private static void handleToolExecution(ChatCompletionMessageToolCall toolCall) {
            String toolName = toolCall.function()._name().asStringOrThrow();
            if(!toolRegistry.hasTool(toolName)) {
                System.err.println("No tool found with name: " + toolName);
                return;
            }
            Tool tool = toolRegistry.getTool(toolName);
            String result = tool.execute(toolCall.function().arguments());    
        }
}
