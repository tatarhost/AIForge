# AI Forge

**Minecraft Java Edition 1.21.1 · Fabric**

This build adds two custom workbench interfaces:

- **AI Workbench:** a 3×3 ingredient input grid and a prompt field for describing a new item.
- **AI Upgrade Station:** one item input slot and a prompt field for describing requested changes.

Prompts are sent to the server and validated against the currently open workbench screen. The current build includes the UI and prompt transport only; the Groq generation backend is not active yet. The intended model remains `qwen/qwen3.8-27b`.

## Install

1. Install Fabric Loader for Minecraft 1.21.1 and a matching Fabric API.
2. Put `ai-forge-1.0.2.jar` in your Minecraft `mods` directory.
3. Launch Minecraft 1.21.1.

## Build

GitHub Actions builds the mod with Java 21 and Gradle 8.12. Each successful run uploads a JAR artifact and publishes the matching versioned GitHub Release.
