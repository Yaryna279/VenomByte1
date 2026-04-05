package menu;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Stage;

public class Contr1 {

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private Button start;

    @FXML
    private ImageView bg;

    private static MediaPlayer mediaPlayer;
    private AudioClip clickSound;

    @FXML
    void initialize() {
    	if (mediaPlayer == null) {
            String musicFile = getClass().getResource("/menu/music.mp3.mp3").toExternalForm();
            Media media = new Media(musicFile);
            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            mediaPlayer.play();
        }
        String soundPath = getClass().getResource("/menu/click.mp3").toExternalForm();
        clickSound = new AudioClip(soundPath);

        start.setOnAction(event -> {
            try {
            	clickSound.play();
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/scene1/Game.fxml"));
                Parent newRoot = loader.load();
                Stage stage = (Stage) start.getScene().getWindow();
                // Ставимо нову сцену
                Scene newScene = new Scene(newRoot);
                stage.setScene(newScene);
                stage.setFullScreen(true); // fullscreen

                // Плавний швидкий fade-in
                newRoot.setOpacity(0);
                javafx.animation.FadeTransition fade = new javafx.animation.FadeTransition(javafx.util.Duration.millis(999), newRoot);
                fade.setFromValue(0.5);
                fade.setToValue(1);
                fade.play();

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        bg.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                bg.fitWidthProperty().bind(newScene.widthProperty());
                bg.fitHeightProperty().bind(newScene.heightProperty());
            }
        });
    }
}