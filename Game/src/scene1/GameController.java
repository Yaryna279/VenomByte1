package scene1;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.media.AudioClip;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.util.Duration;

public class GameController {

    @FXML
    private ImageView ch;

    @FXML
    private Label textLabel;

    @FXML
    private Button nextButton;
    
    @FXML
    private AudioClip smsSound;
    
    @FXML
    private AudioClip clickSound;

    @FXML
    void initialize() {
    	String soundPath = getClass().getResource("/scene1/sms.mp3").toExternalForm();
        smsSound = new AudioClip(soundPath);
        String soundPath1 = getClass().getResource("/menu/click.mp3").toExternalForm();
        clickSound = new AudioClip(soundPath1);
        
        nextButton.setVisible(false);
        ch.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                ch.fitWidthProperty().bind(newScene.widthProperty());
                ch.fitHeightProperty().bind(newScene.heightProperty());

                textLabel.layoutXProperty().bind(newScene.widthProperty().multiply(0.35));
                textLabel.layoutYProperty().bind(newScene.heightProperty().multiply(0.25));

                nextButton.layoutXProperty().bind(newScene.widthProperty().multiply(0.60));
                nextButton.layoutYProperty().bind(newScene.heightProperty().multiply(0.50));
            }
        });

        String story = "Хм...\nТак хочеться пограти в ігри, я їх\nобожнюю😊\nЯку обрати цього разу?";
        textLabel.setText("");
        Timeline timeline = new Timeline();
        for (int i = 0; i < story.length(); i++) {
            final int index = i;
            KeyFrame kf = new KeyFrame(Duration.millis(44 * i), e -> {
                textLabel.setText(story.substring(0, index + 1));
                if (index == story.length() - 1) {
                    nextButton.setVisible(true);
                }
            });
            timeline.getKeyFrames().add(kf);
        }
        timeline.play();

        nextButton.setOnAction(event -> {
            try {
            	clickSound.play();
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/scene2/Scene2.fxml"));
                Parent newRoot = loader.load();
                Stage stage = (Stage) nextButton.getScene().getWindow();

                Scene newScene = new Scene(newRoot);
                stage.setScene(newScene);
                stage.setFullScreen(true);
                stage.setFullScreenExitHint("");
                smsSound.play();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}