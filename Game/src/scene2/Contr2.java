package scene2;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.media.AudioClip;
import javafx.stage.Stage;
import javafx.util.Duration;

public class Contr2 {

    @FXML
    private ImageView ch2;

    @FXML
    private ImageView sms;
    
    @FXML
    private Button see;
    
    @FXML
    private Label textLabel;
    
    @FXML
    private AudioClip clickSound;

    @FXML
    void initialize() {
    	String soundPath = getClass().getResource("/menu/click.mp3").toExternalForm();
        clickSound = new AudioClip(soundPath);
    	see.setVisible(false);
        ch2.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                ch2.fitWidthProperty().bind(newScene.widthProperty());
                ch2.fitHeightProperty().bind(newScene.heightProperty());
                sms.setFitWidth(600);
                sms.setFitHeight(600); 
                sms.setPreserveRatio(true);
                double offsetRight = 50;
                double offsetTop = 50;

                sms.layoutXProperty().bind(newScene.widthProperty()
                        .subtract(sms.getFitWidth())
                        .subtract(offsetRight));
                sms.setLayoutY(offsetTop);
                sms.setTranslateY(-sms.getFitHeight());

                // Анімація падіння
                TranslateTransition tt = new TranslateTransition(Duration.seconds(0.8), sms);
                tt.setToY(0);
                tt.setOnFinished(e -> startTextAnimation());
                tt.play();
            }
        });
    }
        private void startTextAnimation() {
        String story = "О, сповіщення\nМабуть, цікавівше буде з кимось\nпоспілкуватися?)";
        textLabel.setText("");
        Timeline timeline = new Timeline();
        for (int i = 0; i < story.length(); i++) {
            final int index = i;
            KeyFrame kf = new KeyFrame(Duration.millis(40 * i), e -> {
                textLabel.setText(story.substring(0, index + 1));
                if (index == story.length() - 1) {
                    see.setVisible(true);
                }
            });
            timeline.getKeyFrames().add(kf);
        }
        timeline.play();
        
        see.setOnAction(event -> {
            try {
            	clickSound.play();
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/social/Social1.fxml"));
                Parent newRoot = loader.load();
                Stage stage = (Stage) see.getScene().getWindow();

                Scene newScene = new Scene(newRoot);
                stage.setScene(newScene);
                stage.setFullScreen(true);
                newRoot.setOpacity(0);
                javafx.animation.FadeTransition fade = new javafx.animation.FadeTransition(javafx.util.Duration.millis(999), newRoot);
                fade.setFromValue(0.5);
                fade.setToValue(1);
                fade.play();                
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}