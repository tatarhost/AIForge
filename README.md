# AI Forge

**Minecraft Java Edition 1.21.1 · Fabric**

AI Forge adds an AI workbench. It analyses the ingredients supplied by the player, asks Groq for a balanced utility-item specification, creates a pixel-art PNG and a vanilla item-model JSON locally, then validates the result before giving it to the player.

## AI model

The default Groq model is **`qwen/qwen3.8-27b`**. The mod uses Groq's OpenAI-compatible Chat Completions endpoint with JSON output and medium reasoning effort.

After launching Minecraft, set your private key in `config/aiforge.properties`:

```properties
groq_api_key=YOUR_GROQ_API_KEY
groq_model=qwen/qwen3.8-27b
groq_endpoint=https://api.groq.com/openai/v1/chat/completions
```

Do not commit your API key.

## Install

1. Install Fabric Loader for Minecraft 1.21.1 and a matching Fabric API.
2. Download `ai-forge-1.0.0.jar` from [GitHub Releases](https://github.com/tatarhost/AIForge/releases).
3. Put the JAR in your Minecraft `mods` directory.
4. Launch Minecraft and configure the Groq key.

## Source and build

The source project is stored in the `source-parts/` directory as four lossless Base64 fragments. The GitHub Actions workflow concatenates them, verifies the reconstructed archive's SHA-256, extracts the project and builds it with Java 21 and Gradle 8.12.

Archive SHA-256: `3a9d0225e7affad6ee6119c2c910a7bb3f4ff4b03cfc015e882affca9a80955a`.

Every successful build uploads a workflow artifact and publishes the mod JAR to the `v1.0.0` GitHub Release.

## Safety and balance

AI output is treated as untrusted design data. Only the local allow-list of supported utility effects is accepted. The mod does not execute AI-generated Java, shell commands or arbitrary scripts. Item properties are bounded by ingredient value and validated before issue.
