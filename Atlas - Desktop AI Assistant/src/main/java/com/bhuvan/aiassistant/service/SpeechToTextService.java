package com.genuinecoder.aiassistant.service;

import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.vosk.Model;
import org.vosk.Recognizer;

import javax.sound.sampled.*;
import java.io.File;

@Service
public class SpeechToTextService {

    private static final int SAMPLE_RATE = 16000;
    private static final int SILENCE_LIMIT = 30;
    private static final int BUFFER_SIZE = 2048;

    private Model model;
    private boolean modelLoaded = false;

    public SpeechToTextService() {
        new Thread(() -> {
            try {
                String modelPath = "D:\\ai\\javafx-ai-assistant\\src\\main\\resources\\model\\vosk-model-en-in-0.5";

                model = new Model(modelPath);
                modelLoaded = true;
                System.out.println("🎤 Speech model loaded successfully.");
            } catch (Exception e) {
                System.out.println("❌ Failed to load model: " + e.getMessage());
            }
        }).start();
    }

    public boolean isModelLoaded() {
        return modelLoaded;
    }

    public void listenFor(int silenceFrames, SpeechCallback callback) {
        if (!modelLoaded) {
            callback.onResult("⚠ Model not ready yet.");
            return;
        }

        new Thread(() -> {
            try {
                AudioFormat format = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
                DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);
                TargetDataLine mic = (TargetDataLine) AudioSystem.getLine(info);

                mic.open(format);
                mic.start();

                Recognizer recognizer = new Recognizer(model, SAMPLE_RATE);
                byte[] buffer = new byte[BUFFER_SIZE];

                System.out.println("🎙 Listening...");

                int silenceCounter = 0;
                while (silenceCounter < silenceFrames) {
                    int bytesRead = mic.read(buffer, 0, buffer.length);

                    if (bytesRead > 0) {
                        if (recognizer.acceptWaveForm(buffer, bytesRead)) {
                            silenceCounter = 0;
                        } else {
                            silenceCounter++;
                        }
                    }
                }

                mic.stop();
                mic.close();

                String json = recognizer.getFinalResult();
                JSONObject result = new JSONObject(json);
                String text = result.optString("text", "").trim();

                if (text.isEmpty()) {
                    callback.onResult("❌ Could not detect speech.");
                } else {
                    callback.onResult(text);
                }

            } catch (Exception e) {
                callback.onResult("❌ Error: " + e.getMessage());
            }

        }).start();
    }

    public interface SpeechCallback {
        void onResult(String text);
    }
}
