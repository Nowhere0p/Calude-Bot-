
import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.core.JsonValue;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionCreateParams;
import com.openai.models.chat.completions.ChatCompletionMessageToolCall;
import com.openai.models.chat.completions.ChatCompletionTool;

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

/*-------------  Initialize OpenAI Client ----------------*/
        OpenAIClient client = OpenAIOkHttpClient.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .build();

        ChatCompletion response = client.chat().completions().create(
                ChatCompletionCreateParams.builder()
                        .model("anthropic/claude-haiku-4.5")
                        .addUserMessage(prompt)
                        .tools(toolRegistry.getDefinitions())
                        .build()
        );

        if (response.choices().isEmpty()) {
            throw new RuntimeException("no choices in response");
        }
        for(var choice : response.choices()) {
            if(choice.message().toolCalls().isPresent()) {
                var toolCalls = choice.message().toolCalls().get();
                for(var toolCall : toolCalls) {
                    handleToolExecution(toolCall);
                }
            }
        }

        // You can use print statements as follows for debugging, they'll be visible when running tests.
        System.err.println("Logs from your program will appear here!");

        // TODO: Uncomment the line below to pass the first stage
        System.out.print(response.choices().get(0).message().content().orElse(""));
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
