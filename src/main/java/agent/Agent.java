package agent; 
import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionCreateParams;
import com.openai.models.chat.completions.ChatCompletionMessageParam;
import com.openai.models.chat.completions.ChatCompletionMessageToolCall;
import com.openai.models.chat.completions.ChatCompletionToolMessageParam;

import tools.BashTool;
import tools.FileReadTool;
import tools.Tool;
import tools.ToolRegistry;
import tools.WriteTool;

public class Agent {
    static ToolRegistry toolRegistry;
    public static void runAgent(String[] args) {
        if (args.length < 2 || !"-p".equals(args[0])) {
            System.err.println("Usage: program -p <prompt>");
            System.exit(1);
        }

        String prompt = args[1];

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
        toolRegistry.addTool(new WriteTool());
        toolRegistry.addTool(new BashTool());

/*-------------  Initialize OpenAI Client ----------------*/
        OpenAIClient client = OpenAIOkHttpClient.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .build();
        var paramBuilder = ChatCompletionCreateParams.builder()
                        .model("anthropic/claude-haiku-4.5")
                        .addUserMessage(prompt)
                        .tools(toolRegistry.getDefinitions());
    while (true) {
        
        ChatCompletion response = client.chat().completions().create(
               paramBuilder.build()
        );
      

        if (response.choices().isEmpty()) {
            throw new RuntimeException("no choices in response");
        }    
        var choice =response.choices().get(0);
        var assistantMessage = choice.message();
        paramBuilder.addMessage(assistantMessage);
        var toolsOpt= assistantMessage.toolCalls();
      
        if(toolsOpt.isPresent() && !toolsOpt.get().isEmpty()) {
            var toolCalls = toolsOpt.get();
            for(var toolCall : toolCalls) {
               var result = handleToolExecution(toolCall);
               var toolResponseMessage = ChatCompletionMessageParam.ofTool(ChatCompletionToolMessageParam.builder()
                                        .toolCallId(toolCall.id())
                                        .content(result)
                                        .build());
                paramBuilder.addMessage(toolResponseMessage);
        }
        } else {
             System.out.print(assistantMessage.content().orElse(""));
            break;
        }

          

        }
    }
        
       
    private static String handleToolExecution(ChatCompletionMessageToolCall toolCall) {
            String toolName = toolCall.function()._name().asStringOrThrow();
            if(!toolRegistry.hasTool(toolName)) {
                System.err.println("No tool found with name: " + toolName);
                return "Error: No tool found with name: " + toolName;
            }
            Tool tool = toolRegistry.getTool(toolName);
            String result = tool.execute(toolCall.function().arguments());    
            return result;
        }
}

/*----- LLM RESPONSE -----

{
  "choices": [
    {
      "index": 0,
      "message": {
        "role": "assistant",
        "content": null,
        "tool_calls": [
          {
            "id": "call_abc123",
            "type": "function",
            "function": {
              "name": "Read",
              "arguments": "{\"file_path\": \"/path/to/file.txt\"}"
            }
          }
        ]
      },
      "finish_reason": "tool_calls"
    }
  ]
}
*/
