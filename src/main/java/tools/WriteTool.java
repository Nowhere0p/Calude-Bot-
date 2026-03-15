package tools;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.openai.core.JsonValue;
import com.openai.models.FunctionDefinition;
import com.openai.models.FunctionParameters;
import com.openai.models.chat.completions.ChatCompletionTool;

public class WriteTool implements Tool {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @JsonPropertyDescription("path of file to write to")
    public String file_path;
    
    @JsonPropertyDescription("the content to write to a file")
    public String content;
    
    
    /*
    {
  "type": "function",
  "function": {
    "name": "Write",
    "description": "Write content to a file",
    "parameters": {
      "type": "object",
      "required": ["file_path", "content"],
      "properties": {
        "file_path": {
          "type": "string",
          "description": "The path of the file to write to"
        },
        "content": {
          "type": "string",
          "description": "The content to write to the file"
        }
      }
    }
  }
}
    */
    @Override
    public ChatCompletionTool getDefinition() {
       return ChatCompletionTool.builder()
                .type(JsonValue.from("function"))
                .function(FunctionDefinition.builder()
                            .name("Write")
                            .description("Write content to a file")
                            .parameters(
                                FunctionParameters.builder()
                                .putAdditionalProperty("type",JsonValue.from("object"))
                                .putAdditionalProperty("required",JsonValue.from(List.of("file_path","content")))
                                .additionalProperties(Map.of("file_path",
                                                JsonValue.from(
                                                    Map.of("type","string",
                                                    "description","The path of the file to write to")
                                                    ),
                                                    "content",
                                                    JsonValue.from(
                                                        Map.of("type","string"
                                                            ,"description","The content to write to the file"
                                                        )
                                                    )
                                                )
                                            )
                            
                                        .build())
                                .build())       
                            .build();
    }

    @Override
    public String execute(String input) {
      try {
            var jsonNode = objectMapper.readTree(input);
          var filePath = jsonNode.get("file_path");
            var content = jsonNode.get("content");
            if(filePath==null || content ==null ){
                return "ERROR : `file_path`  or `content` is not provided ";
            }
            FileOutputStream out = new FileOutputStream(filePath.asText());
            out.write(content.asText().getBytes());
            out.close();
            return "Successfully wrote requested content to " + file_path;
        } catch (IOException e) {
            throw new RuntimeException("Failed to execute WriteFile tool: " + e.getMessage(), e);
        }
    }
}
