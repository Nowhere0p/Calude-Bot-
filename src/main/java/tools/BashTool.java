package tools;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Map;

import javax.management.RuntimeErrorException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openai.core.JsonValue;
import com.openai.models.FunctionDefinition;
import com.openai.models.FunctionParameters;
import com.openai.models.chat.completions.ChatCompletionTool;

public class BashTool implements Tool {

    /*
    {
  "type": "function",
  "function": {
    "name": "Bash",
    "description": "Execute a shell command",
    "parameters": {
      "type": "object",
      "required": ["command"],
      "properties": {
        "command": {
          "type": "string",
          "description": "The command to execute"
        }
      }
    }
  }
}
    
    */
private static final ObjectMapper objectMapper=new ObjectMapper();
    @Override
    public ChatCompletionTool getDefinition() {
        
        return ChatCompletionTool.builder()
            .type(JsonValue.from("function"))
            .function(FunctionDefinition.builder()
            .name("bash")
            .description("Execute a shell command")
            .parameters(FunctionParameters.builder()
            .putAdditionalProperty("type", JsonValue.from("object"))
            .putAdditionalProperty("required", JsonValue.from(List.of("command")))
            .putAllAdditionalProperties(
                Map.of("properties",JsonValue.from(
                    Map.of("command",
                    Map.of("type","string","description","The command to execute")))))
            .build())
            .build())
        .build(); 
    }

    @Override
    public String execute(String input) {
    try{
        var jsonNode = objectMapper.readTree(input);
        var command = jsonNode.get("command");
        if(command == null){
            return "Error: No command provided to execute";
        }
        String res = bashExecution(command.asText());
        return res;
        }catch(IOException e){
            throw new RuntimeException("Failed to execute Bash Tool : "+ e.getMessage(),e);
        }
    }
    
    private String bashExecution(String command){
        try{
        Runtime rt =Runtime.getRuntime();
        Process process = rt.exec(new String[]{"/bin/bash","-c",command});
        process.waitFor();
        InputStream inpStream=process.getInputStream();
        InputStream errorStream=process.getErrorStream();
        BufferedReader brInp = new BufferedReader(new InputStreamReader(inpStream));
        BufferedReader brErr = new BufferedReader(new InputStreamReader(errorStream));
        StringBuilder result =new StringBuilder("");
        String s=null;
        while ((s = brInp.readLine()) !=null) {
            result.append(s +'\n');
        }
        while((s=brErr.readLine())!=null){
            result.append(s + '\n');
        }
        inpStream.close();
        errorStream.close();
        return result.toString(); 
        }catch(IOException  | InterruptedException e ){
            throw new RuntimeException("Error while executing the bash command : "+ e.getMessage(),e);
        }
    }
}
