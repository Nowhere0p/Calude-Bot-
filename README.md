## My Implementation – Build Your Own Claude Code

This repository contains my Java implementation of the **"Build Your Own Claude Code"** challenge from CodeCrafters.

In this project, I built a simplified version of an AI coding assistant similar to **Claude Code**, which uses Large Language Models (LLMs) to understand code and perform actions through tool calls.

### What this project demonstrates

* Building an LLM-powered coding assistant
* Implementing OpenAI-compatible tool calling
* Designing an agent loop that interacts with tools
* Integrating multiple tools into an AI assistant

### How it works

The entry point of the program is located at:

`src/main/java/Main.java`

The assistant processes requests, communicates with an LLM API, and executes tool calls based on the model’s responses.

### Running the project

1. Make sure **Maven (`mvn`)** is installed.
2. Run the program using:

```
./your_program.sh
```

3. Submit the solution to CodeCrafters:

```
codecrafters submit
```

### Learning outcomes

Through this challenge, I explored how modern AI coding assistants work internally, including how they:

* interpret user prompts,
* decide when to call tools,
* and iterate through an agent loop to complete tasks.

This repository represents my progress and solutions for the **CodeCrafters Claude Code challenge**.
