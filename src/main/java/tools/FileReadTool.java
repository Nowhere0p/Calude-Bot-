package tools;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openai.core.JsonValue;
import com.openai.models.FunctionDefinition;
import com.openai.models.FunctionParameters;
import com.openai.models.chat.completions.ChatCompletionTool;

public class FileReadTool implements Tool {
    private static final ObjectMapper objectMapper = new ObjectMapper();
	
    /*
    {
  "type": "function",
  "function": {
    "name": "Read",
    "description": "Read and return the contents of a file",
    "parameters": {
      "type": "object",
      "properties": {
        "file_path": {
          "type": "string",
          "description": "The path to the file to read"
        }
      },
      "required": ["file_path"]
    }
  }
}
    */
	@Override
	public   ChatCompletionTool getDefinition() {
		return ChatCompletionTool.builder()
                .type(JsonValue.from("function"))
                .function(FunctionDefinition.builder()
                        .name("Read")
                        .description("Read and return the contents of a file")
                        .parameters(
                            FunctionParameters.builder()
                                .putAdditionalProperty("type", JsonValue.from("object"))
                                .putAdditionalProperty("properties", JsonValue.from(Map.of(
                                    "file_path", Map.of(
                                        "type", "string",
                                        "description", "The path to the file to read"
                                        )
                                    )
                                )
                            )
                        .putAdditionalProperty("required", JsonValue.from(List.of("file_path")))
                        .build()
                        ).build()
                    ).build();
		
	}
    public String execute(String input) {
        try {
            var jsonNode = objectMapper.readTree(input);
            String filePath = jsonNode.get("file_path").asText();
            String content = Files.readString(Paths.get(filePath));
            // System.out.println(content);
            return content;
        } catch (Exception e) {
            return "Error reading file: " + e.getMessage();
        }
    }
}
