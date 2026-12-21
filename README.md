# AI Forge

**Minecraft Java Edition 1.21.1 · Fabric**

AI Forge adds an AI workbench that analyses the ingredients supplied by the player and proposes balanced utility artifacts. Groq generates the item specification; the mod validates it locally, renders a pixel-art PNG and a vanilla item-model JSON, then runs checks before issuing the item.

## AI model

The default Groq model is **`qwen/qwen3.8-27b`**. It is called through the Groq OpenAI-compatible Chat Completions API, with JSON mode, hidden reasoning output and medium reasoning effort. To change the model, edit `groq_model` in `config/aiforge.properties`.

## Install

1. Install Fabric Loader for Minecraft 1.21.1 and a matching Fabric API.
2. Download `ai-forge-1.0.0.jar` from [Releases](https://github.com/tatarhost/AIForge/releases).
3. Put the JAR in the Minecraft `mods` directory and launch the game.
4. Set your private Groq key in `config/aiforge.properties`:

```properties
groq_api_key=YOUR_GROQ_API_KEY
groq_model=qwen/qwen3.8-27b
groq_endpoint=https://api.groq.com/openai/v1/chat/completions
```

Never commit or share your API key.

## Source

The complete Gradle source project, including Java sources, Minecraft resources and its own build configuration, is stored in [AIForge-source.tar.gz](https://github.com/tatarhost/AIForge/blob/main/AIForge-source.tar.gz). The release workflow extracts it and builds with Java 21 and Gradle 8.12.

## Safety and balance

AI responses are treated as untrusted design data. Only the local allow-list of utility effects is accepted. The mod does not execute AI-generated Java, commands or scripts. Item properties are bounded by the ingredient budget and validated before issue.
