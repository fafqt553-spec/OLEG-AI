package dev.oleg;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public final class OlegSpeech {
    private OlegSpeech() {}

    public static void speak(String text) {
        if (!System.getProperty("os.name", "").toLowerCase().contains("win")) return;
        String safe = text == null ? "" : text.substring(0, Math.min(text.length(), 900));
        String script = "$ErrorActionPreference='SilentlyContinue'; " +
                "Add-Type -AssemblyName System.Speech; " +
                "$s=New-Object System.Speech.Synthesis.SpeechSynthesizer; " +
                "$v=$s.GetInstalledVoices() | Where-Object { $_.VoiceInfo.Culture.Name -eq 'ru-RU' } | Select-Object -First 1; " +
                "if ($v) { $s.SelectVoice($v.VoiceInfo.Name) }; " +
                "$s.Speak('" + safe.replace("'", "''") + "'); $s.Dispose();";
        String encoded = Base64.getEncoder().encodeToString(script.getBytes(StandardCharsets.UTF_16LE));
        try {
            new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-EncodedCommand", encoded)
                    .redirectErrorStream(true)
                    .start();
        } catch (Exception e) {
            OlegCompanion.LOGGER.warn("Could not start Windows speech synthesis.", e);
        }
    }
}
