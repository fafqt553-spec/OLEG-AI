# OLEG AI

A Fabric companion mod for **Minecraft Java 1.21.4**.

## Implemented so far

- Persistent humanoid companion entity named Олег
- `/oleg summon` — spawn Oleg beside you
- `/oleg follow` and `/oleg stay` — toggle following
- `/oleg status` — show anger, follow mode and AI configuration
- Feeding Oleg bread, cooked beef or cooked pork reduces anger
- Hitting Oleg increases anger; at 100% he becomes hostile
- Oleg's anger is saved in entity data
- `/oleg ask <message>` — Russian AI chat through Groq
- Push-to-talk voice capture through Simple Voice Chat (default V, configurable in Minecraft Controls)
- Russian speech-to-text through Groq Whisper; recognized speech is sent to OLEG's AI dialogue
- Spoken AI replies through the installed Russian Windows speech voice (when available)

## Requirements

- Minecraft Java 1.21.4
- Fabric Loader
- Fabric API
- Simple Voice Chat 2.6.0 or newer (Minecraft 1.21.4 build)
- Java 21
- Single-player world
- Internet connection and a Groq API key for AI chat

## Configure AI chat

1. Start Minecraft once with the mod installed.
2. Open `.minecraft/config/oleg-ai.json`.
3. Put your Groq key in the `apiKey` field. Never share or commit this key.
4. Restart the world.

Get a key from https://console.groq.com/.

In game, use:

```text
/oleg summon
/oleg ask Привет, Олег!
/oleg follow
/oleg stay
/oleg status
```

The AI chat uses Groq's OpenAI-compatible chat completions endpoint. Provider rate limits and model availability can change.

## Build

Run `gradle build` with Java 21 and Gradle 8.11.1. The JAR is created in `build/libs/`.

## Current limitations

Push-to-talk is currently only a registered keybind; microphone capture, Simple Voice Chat integration, speech-to-text and spoken TTS are not implemented yet. Oleg can follow, talk through the text AI command, react to food and player attacks, but does not yet mine blocks, collect resources or carry out autonomous gathering tasks.
