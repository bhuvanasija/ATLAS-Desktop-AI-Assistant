package com.genuinecoder.aiassistant.gui;

import com.genuinecoder.aiassistant.service.SpeechToTextService;
import com.genuinecoder.aiassistant.service.TextToSpeechService;
import com.genuinecoder.aiassistant.util.CommandProcessor;
import com.genuinecoder.aiassistant.util.ContextUtil;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.util.Duration;
import org.springframework.ai.chat.client.ChatClient;
import java.util.function.Consumer;


import java.net.URL;
import java.util.ResourceBundle;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MainApplicationController implements Initializable {

    private final Logger log = Logger.getLogger(MainApplicationController.class.getName());

    @FXML private TextArea aiResponseArea;
    @FXML private TextArea textAreaInput;
    @FXML private ImageView imageView;
    @FXML private Button speakButton;
    @FXML private Button listenButton;

    private final TextToSpeechService ttsService = new TextToSpeechService();
    private final SpeechToTextService sttService = new SpeechToTextService();

    private Image idleGif, listeningGif, thinkingGif, happyGif, talkingGif;

    private static final String IDLE_GIF = "/animations/idle.gif";
    private static final String LISTENING_GIF = "/animations/listeningfinal001.gif";
    private static final String THINKING_GIF = "/animations/thinkingfinal001.gif";
    private static final String HAPPY_GIF = "/animations/happyfinal001.gif";
    private static final String TALKING_GIF = "/animations/talkingfinal001.gif";


    private final StringBuilder conversationHistory = new StringBuilder();
    private Timer thinkingTimer;
    private boolean aiResponseStarted = false;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        log.log(Level.INFO, "Desktop AI Assistant Loaded!");

        // --- Safe GIF loading ---
        idleGif      = loadGifSafe(IDLE_GIF);
        listeningGif = loadGifSafe(LISTENING_GIF);
        thinkingGif  = loadGifSafe(THINKING_GIF);
        happyGif     = loadGifSafe(HAPPY_GIF);
        talkingGif   = loadGifSafe(TALKING_GIF);

        setCharacterState(idleGif);

        // --- TextArea styles ---
        if (!aiResponseArea.getStyleClass().contains("ai-text-area"))
            aiResponseArea.getStyleClass().add("ai-text-area");
        if (!textAreaInput.getStyleClass().contains("user-text-area"))
            textAreaInput.getStyleClass().add("user-text-area");

        setAiPlaceholder("Puchiye Kya Puchna Chate Hai Aap..?");

        listenButton.setOnAction(e -> startListening());
        speakButton.setOnAction(e -> startTalking());

        textAreaInput.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER && !event.isShiftDown()) {
                event.consume();
                handleButtonSendAction(null);
            }
        });
    }

    /** Loads GIF safely and prevents NPEs if resource missing */
    private Image loadGifSafe(String resourcePath) {
        try {
            URL res = getClass().getResource(resourcePath);
            if (res == null) {
                log.log(Level.WARNING, "⚠ Missing animation resource: " + resourcePath);
                return null;
            }
            // backgroundLoading=true reduces memory pressure
            return new Image(res.toExternalForm(), 0, 0, true, true, true);
        } catch (Exception e) {
            log.log(Level.SEVERE, "Failed to load GIF: " + resourcePath, e);
            return null;
        }
    }

    private void startListening() {

        if (!sttService.isModelLoaded()) {
            textAreaInput.setText("⚠ Model loading... try again in 5 seconds.");
            return;
        }

        setCharacterState(listeningGif);
        textAreaInput.setText("🎤 Listening...");

        sttService.listenFor(60, finalText -> {
            Platform.runLater(() -> {
                setCharacterState(idleGif);

                if (finalText == null || finalText.isBlank()) {
                    textAreaInput.setText("❌ Didn't catch anything, try again!");
                    return;
                }

                textAreaInput.setText(finalText);
                handleButtonSendAction(null);
            });
        });
    }







    private void startTalking() {
        final String text = aiResponseArea.getText() == null || aiResponseArea.getText().isEmpty()
                ? "No response to speak."
                : aiResponseArea.getText();
        setCharacterState(talkingGif);
        new Thread(() -> {
            ttsService.speak(text);
            Platform.runLater(() -> setCharacterState(idleGif));
        }).start();
    }

    @FXML
    public void handleButtonSendAction(ActionEvent actionEvent) {
        String textPrompt = textAreaInput.getText();
        if (textPrompt == null || textPrompt.isEmpty()) return;
        textAreaInput.clear();
        aiResponseStarted = false;
        startThinkingAnimation();
        processTextOnlyPrompt(textPrompt);
    }

    @FXML
    public void handleNewChatAction() {
        conversationHistory.setLength(0);
        stopThinkingAnimation();
        aiResponseStarted = false;
        setAiPlaceholder("Puchiye Kya Puchna Chate Hai Aap..?");
        textAreaInput.clear();
        setCharacterState(idleGif);
    }



    private void processTextOnlyPrompt(String textPrompt) {
        log.log(Level.INFO, "Processing LLM input...");
        String commandResult = CommandProcessor.executeCommand(textPrompt);
        if (commandResult != null) {
            Platform.runLater(() -> {
                stopThinkingAnimation();
                aiResponseStarted = true; // <-- prevent overwrite
                updateAiResponse(commandResult, false);
            });
            return;
        }

        var chatClient = ContextUtil.getApplicationContext().getBean(ChatClient.class);
        conversationHistory.append("\nUser: ").append(textPrompt).append("\nAI: ");
        chatClient.prompt()
                .user(conversationHistory.toString())
                .stream()
                .content()
                .doOnComplete(() -> Platform.runLater(() -> {
                    setCharacterState(happyGif);
                    fadeInResponse();
                    stopThinkingAnimation();
                }))
                .subscribe(token -> Platform.runLater(() -> appendAiResponse(token)));
    }

    private void updateAiResponse(String response, boolean speak) {
        stopThinkingAnimation();
        aiResponseArea.getStyleClass().removeAll("ai-text-area-placeholder");
        if (!aiResponseArea.getStyleClass().contains("ai-text-area"))
            aiResponseArea.getStyleClass().add("ai-text-area");
        aiResponseArea.setText(response);
        fadeInResponse();
        setCharacterState(happyGif);
        if (speak) ttsService.speak(response);
    }

    private void appendAiResponse(String text) {
        if (!aiResponseStarted) {
            aiResponseArea.clear();
            aiResponseArea.getStyleClass().removeAll("ai-text-area-placeholder");
            if (!aiResponseArea.getStyleClass().contains("ai-text-area"))
                aiResponseArea.getStyleClass().add("ai-text-area");
            aiResponseStarted = true;
        }
        aiResponseArea.appendText(text);
        aiResponseArea.positionCaret(aiResponseArea.getText().length());
    }

    private void fadeInResponse() {
        FadeTransition fade = new FadeTransition(Duration.millis(600), aiResponseArea);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    private void setCharacterState(Image img) {
        Platform.runLater(() -> imageView.setImage(img));
    }

    private void setAiPlaceholder(String text) {
        aiResponseArea.getStyleClass().removeAll("ai-text-area");
        if (!aiResponseArea.getStyleClass().contains("ai-text-area-placeholder"))
            aiResponseArea.getStyleClass().add("ai-text-area-placeholder");
        aiResponseArea.setText(text);
    }

    private void startThinkingAnimation() {
        stopThinkingAnimation();
        final String baseText = "Ummmm Kya Bolu";
        AtomicInteger dotCount = new AtomicInteger(0);
        setCharacterState(thinkingGif);
        thinkingTimer = new Timer(true);
        thinkingTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> {
                    if (dotCount.get() >= 3) dotCount.set(0);
                    String dots = ".".repeat(dotCount.incrementAndGet());
                    if (!aiResponseStarted) {
                        aiResponseArea.getStyleClass().removeAll("ai-text-area");
                        if (!aiResponseArea.getStyleClass().contains("ai-text-area-placeholder"))
                            aiResponseArea.getStyleClass().add("ai-text-area-placeholder");
                        aiResponseArea.setText(baseText + dots);
                    }
                });
            }
        }, 0, 1000);
    }

    private void stopThinkingAnimation() {
        if (thinkingTimer != null) {
            thinkingTimer.cancel();
            thinkingTimer = null;
        }
    }
}