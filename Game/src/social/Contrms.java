package social;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Hyperlink;
import javafx.scene.image.ImageView;
import javafx.scene.media.AudioClip;
import javafx.stage.Stage;
import javafx.util.Duration;

public class Contrms {

    @FXML
    private ImageView cv;

    @FXML
    private Label setText;

    @FXML
    private Label text;

    @FXML
    private Button go;

    @FXML
    private Button ignor;

    @FXML
    private Hyperlink link;
    
    @FXML
    private AudioClip clickSound;

    @FXML
    void initialize() {
    	String soundPath = getClass().getResource("/menu/click.mp3").toExternalForm();
        clickSound = new AudioClip(soundPath);
        go.setVisible(false);
        ignor.setVisible(false);
        text.setVisible(false);
        link.setVisible(false);

        cv.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                cv.fitWidthProperty().bind(newScene.widthProperty());
                cv.fitHeightProperty().bind(newScene.heightProperty());

                setText.layoutXProperty().bind(newScene.widthProperty().multiply(0.17));
                setText.layoutYProperty().bind(newScene.heightProperty().multiply(0.17));

                go.layoutXProperty().bind(newScene.widthProperty().multiply(0.17));
                go.layoutYProperty().bind(newScene.heightProperty().multiply(0.40));

                ignor.layoutXProperty().bind(newScene.widthProperty().multiply(0.37));
                ignor.layoutYProperty().bind(newScene.heightProperty().multiply(0.40));

                text.layoutXProperty().bind(newScene.widthProperty().multiply(0.20));
                text.layoutYProperty().bind(newScene.heightProperty().multiply(0.55));

                link.layoutXProperty().bind(newScene.widthProperty().multiply(0.17));
                link.layoutYProperty().bind(newScene.heightProperty().multiply(0.40));
            }
        });

        startTextAnimation();
    }

    // 🔹 універсальний метод друку тексту
    private void animateText(Label label, String content, Runnable onFinish) {
        label.setText("");
        Timeline timeline = new Timeline();

        for (int i = 0; i < content.length(); i++) {
            final int index = i;
            KeyFrame kf = new KeyFrame(Duration.millis(40 * i), e -> {
                label.setText(content.substring(0, index + 1));
            });
            timeline.getKeyFrames().add(kf);
        }

        timeline.play();

        if (onFinish != null) {
            timeline.setOnFinished(e -> onFinish.run());
        }
    }

    // 🔹 перший текст
    private void startTextAnimation() {
        String story = "Привіт, бачила тебе у грі Змійка!\nМожливо будемо друзями?";

        animateText(setText, story, () -> {
            go.setVisible(true);
            ignor.setVisible(true);
        });
    }

    // 🔹 кнопка Ignore
    @FXML
    private void handleIgnor() {
    	clickSound.play();
        text.setText("Це правильне рішення, тому що ти не наражаєшся\nна небезпеку. Тепер гляньмо\nяких наслідків вдалося уникнути.");
        text.setVisible(true);

        go.setStyle("-fx-border-color: red; -fx-border-width: 3;");
        ignor.setStyle("-fx-border-color: green; -fx-border-width: 3;");
    }

    // 🔹 кнопка Go (з анімацією + поява ссилки)
    @FXML
    private void handleGo() {
    	clickSound.play();
    	ignor.setVisible(false);
        text.setVisible(false);
        go.setVisible(false);
        String message = "Дуже рада знайомству з тобою.\nЧула новину про оновлення у грі.\nПерейди за посиланням:";

        animateText(setText, message, () -> {
            link.setVisible(true);
        });
    }

    // 🔹 перехід на іншу сцену
    @FXML
    private void handleLink() {
        SnakeGame game = new SnakeGame();
        Stage stage = (Stage) link.getScene().getWindow();
        try {
			game.start(stage);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    }
}