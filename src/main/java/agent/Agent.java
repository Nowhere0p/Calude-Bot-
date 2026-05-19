package agent; 
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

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
        // if (args.length < 2 || !"-p".equals(args[0])) {
        //     System.err.println("Usage: program -p <prompt>");
        //     System.exit(1);
        // }

        String prompt ="";

        String apiKey = System.getenv("OPENROUTER_API_KEY");
        String baseUrl = System.getenv("OPENROUTER_BASE_URL");
        if (baseUrl == null || baseUrl.isEmpty()) {
            baseUrl = "https://openrouter.ai/api/v1";
        }

        if (apiKey == null || apiKey.isEmpty()) {
            throw new RuntimeException("OPENROUTER_API_KEY is not set");
            // apiKey = "<--secret key--->";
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
     
      Scanner sc = new Scanner(System.in);

List<ChatCompletionMessageParam> messages = new ArrayList<>();

messages.add(
    ChatCompletionMessageParam.ofDeveloper(
        com.openai.models.chat.completions.ChatCompletionDeveloperMessageParam
            .builder()
            .content(
                "You are an expert about cars. " +
                "Only answer car-related questions."
            )
            .build()
    )
);

while (true) {

        System.out.print("You: ");

        prompt = sc.nextLine();

        if (prompt.equalsIgnoreCase("exit")) {
            break;
        }

        messages.add(
            ChatCompletionMessageParam.ofUser(
                com.openai.models.chat.completions.ChatCompletionUserMessageParam
                    .builder()
                    .content(prompt)
                    .build()
            )
        );

      var builder = ChatCompletionCreateParams.builder()
            .model("baidu/cobuddy:free")
            // .tools(toolRegistry.getDefinitions())
            ;

    for (var msg : messages) {
        builder.addMessage(msg);
    }

    var stream = client.chat()
            .completions()
            .createStreaming(builder.build());

    System.out.print("\nAssistant: ");

    StringBuilder fullResponse = new StringBuilder();

    stream.stream().forEach(chunk -> {

        if (chunk.choices().isEmpty()) {
            return;
        }

        var delta = chunk.choices().get(0).delta();

        delta.content().ifPresent(content -> {
            System.out.print(content);
            System.out.flush();

            fullResponse.append(content);
        });
    });

    System.out.println();

    messages.add(
        ChatCompletionMessageParam.ofAssistant(
            com.openai.models.chat.completions
                .ChatCompletionAssistantMessageParam
                .builder()
                .content(fullResponse.toString())
                .build()
        )
      );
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
