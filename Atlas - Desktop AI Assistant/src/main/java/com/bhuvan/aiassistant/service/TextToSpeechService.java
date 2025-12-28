package com.genuinecoder.aiassistant.service;

import com.sun.speech.freetts.Voice;
import com.sun.speech.freetts.VoiceManager;

public class TextToSpeechService {

    private static final String VOICE_NAME = "kevin16"; // built-in male voice
    private final Voice voice;

    public TextToSpeechService() {
        // Use built-in voice directory (no MBROLA)
        System.setProperty("freetts.voices",
                "com.sun.speech.freetts.en.us.cmu_us_kal.KevinVoiceDirectory");

        VoiceManager vm = VoiceManager.getInstance();
        voice = vm.getVoice(VOICE_NAME);

        if (voice == null) {
            System.err.println("Voice not found: " + VOICE_NAME);
            throw new IllegalStateException("Voice not found: " + VOICE_NAME);
        }

        voice.allocate();

        voice.setRate(100);    // adjust clarity
        voice.setPitch(100);   // adjust tone
        voice.setVolume(1.0f); // adjust loudness

        System.out.println("Voice tuned: rate=140, pitch=125, volume=1.0");
        ; // 1.0 = max volume
    }

    public void speak(String text) {
        if (text != null && !text.trim().isEmpty()) {
            voice.speak(text);
        }
    }
}
