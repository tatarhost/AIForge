# AI Forge

**Minecraft Java Edition 1.21.1 · Fabric**

## AI features

- **AI Workbench:** put materials into the 3×3 grid, press Generate, choose one of three AI-designed item variants, then confirm.
- **AI Upgrade Station:** insert an existing item, describe the requested changes, generate three variants and apply one.
- **AI Settings:** available from both workbench screens. Enter your own API key, model and OpenAI-compatible chat-completions URL; test the connection and save.
- Default provider is Groq, endpoint `https://api.groq.com/openai/v1/chat/completions`, model `qwen/qwen3.8-27b`.

The API request is made by the player's Minecraft client. The API key is stored locally in `config/aiforge-client.properties` and is not sent to the Minecraft server or included in the mod JAR/GitHub source. The settings file contains the key as plain text, so keep your Minecraft config folder private.

The selected variant is sent to the server, which validates the item identifier, consumes one item from each occupied creation slot (or one target item for an upgrade), and gives a custom-named item with description and stats in its lore. The AI text describes item properties; this version does not add new Java game mechanics, custom textures or new item registry entries.

## Install

1. Install Fabric Loader for Minecraft 1.21.1 and a matching Fabric API.
2. Put `ai-forge-1.0.3.jar` in your Minecraft `mods` directory.
3. Open either AI station, press **ИИ НАСТРОЙКИ**, enter your API key, endpoint and model, then test the connection.
4. In AI Workbench, place materials in the 3×3 grid and generate three variants.

## Build

GitHub Actions builds the mod with Java 21 and Gradle 8.12. Each successful run uploads the JAR and publishes the matching GitHub Release.
