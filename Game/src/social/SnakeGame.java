package social;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javafx.animation.AnimationTimer;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ProgressBar;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.AudioClip;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.control.TextField;
import javafx.scene.control.ScrollPane;
import javafx.scene.text.TextFlow;
import javafx.scene.text.TextAlignment;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.geometry.Insets;
import javafx.util.Duration;

public class SnakeGame {
	
	//змінні
	static int speed = 5;
	static int width = 60;
	static int height =60;
	static int foodcolour = 0;
	static int foodX = 0;
	static int foodY = 0;
	static int squaresize = 65;
	static double screenWidth = 0;
	static double screenHeight = 0;
	static List<Square> snake = new ArrayList();
	static Directions direction = Directions.right;
	static boolean gameOver = false;
	static Random random = new Random();
	static int score = 0;
	static Scene scene = null;
	static VBox endgame = null;
	static VBox startScreen = null;
	static AnimationTimer gameTimer = null;
	static StackPane error = null;
	static Timeline errorTimer = null;
	static Text endtext = null;
	private AudioClip clickSound;
	
	//сегмент змії
	public static class Square{
		int x;
		int y;
		public Square(int x, int y){
			this.x=x;
			this.y=y;
		}
	}
	
	//напрямки руху
	public enum Directions{
		up, down, right, left;
	}
	
	public void start(Stage snakeStage) throws Exception {
		try{
			String soundPath = getClass().getResource("/menu/click.mp3").toExternalForm();
	        clickSound = new AudioClip(soundPath);
			//розрахунок розмірів на основі екрану
			Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
			screenWidth = screenBounds.getWidth();
			screenHeight = screenBounds.getHeight();
			width = (int) (screenWidth / squaresize);
			height = (int) (screenHeight / squaresize);

			//фішинг-анкета
			VBox phishing = new VBox();
			phishing.setSpacing(20);
			phishing.setAlignment(Pos.CENTER);
			phishing.setStyle("-fx-background-color: linear-gradient(from 30.303% 0.0% to 29.1667% 100.0%, #5f9aff 0.0%, #ffffff 100.0%)");
			phishing.setPrefSize(screenWidth, screenHeight);
			phishing.setMinSize(screenWidth, screenHeight);
			Text ank = new Text("Заповніть анкету.");
			ank.setFont(new Font("", 25));
			TextFlow anketa = new TextFlow(ank);
			anketa.setTextAlignment(TextAlignment.CENTER);
			anketa.setMaxWidth(400);
			anketa.setStyle("-fx-border-color: black; -fx-border-width: 2px; -fx-background-color: lightgrey;");
			TextField surname = new TextField();
			surname.setPromptText("Прізвище, ім'я, по батькові");
			surname.setMaxWidth(300);
			surname.setPrefHeight(40);
			surname.setStyle("-fx-border-color: black; -fx-border-width: 2px;");
			TextField name = new TextField();
			name.setPromptText("Вік");
			name.setMaxWidth(300);
			name.setPrefHeight(40);
			name.setStyle("-fx-border-color: black; -fx-border-width: 2px;");
			TextField age = new TextField();
			age.setPromptText("Адреса");
			age.setMaxWidth(300);
			age.setPrefHeight(40);
			age.setStyle("-fx-border-color: black; -fx-border-width: 2px;");
			TextField email = new TextField();
			email.setPromptText("Номер телефону");
			email.setMaxWidth(300);
			email.setPrefHeight(40);
			email.setStyle("-fx-border-color: black; -fx-border-width: 2px;");
			TextField phone = new TextField();
			phone.setPromptText("Електронна пошта");
			phone.setMaxWidth(300);
			phone.setPrefHeight(40);
			phone.setStyle("-fx-border-color: black; -fx-border-width: 2px;");
			Button submit = new Button("Надіслати");
			submit.setStyle("-fx-border-color: black; -fx-border-width: 2px; -fx-text-fill: black; -fx-font-size: 25px;");
			
			// ❗ Доданий warning
			Text warning = new Text("Заповніть усі поля анкети!");
			warning.setFont(new Font("", 20));
			warning.setFill(Color.BLACK);
			warning.setTextAlignment(TextAlignment.CENTER);
			warning.setVisible(false); // спочатку приховане

			// додаємо warning під усі поля анкети
			phishing.getChildren().addAll(anketa, surname, name, age, email, phone, submit, warning);

			ScrollPane scrollPane = new ScrollPane(phishing);
			scrollPane.setFitToWidth(true);
			scene = new Scene(scrollPane, screenWidth, screenHeight);
			
			//завантаження гри
			VBox loading = new VBox();
			loading.setSpacing(30);
			loading.setAlignment(Pos.CENTER);
			ProgressBar progressBar = new ProgressBar(0);
			progressBar.setPrefHeight(40);
			progressBar.setMaxWidth(300);
			Text loadingComplete = new Text("Гра відкриється автоматично після завантаження.");
			loadingComplete.setFont(new Font("", 40));
			loading.getChildren().addAll(progressBar, loadingComplete);
			loading.setStyle("-fx-background-color: white;");
			
			Timeline loadingtime = new Timeline(
				new KeyFrame(Duration.seconds(1.5), new KeyValue(progressBar.progressProperty(), 1))
			);
			loadingtime.setOnFinished(e->{
				scene.setRoot(startScreen);
			});
			
			// ❗ Submit перевірка на заповненість
			submit.setOnAction(e -> {
				clickSound.play();
			    boolean allFilled = !surname.getText().isEmpty() &&
			                        !name.getText().isEmpty() &&
			                        !age.getText().isEmpty() &&
			                        !email.getText().isEmpty() &&
			                        !phone.getText().isEmpty();

			    if(allFilled){
			        warning.setVisible(false);
			        scene.setRoot(loading);
			        progressBar.setProgress(0);
			        loadingtime.stop();
			        loadingtime.play();
			    } else {
			        warning.setVisible(true);
			    }
			});

			//старт
			startScreen = new VBox();
			startScreen.setSpacing(40);
			startScreen.setStyle("-fx-background-color: black;");
			startScreen.setAlignment(Pos.CENTER);
			Text enter = new Text("Зіграймо!");
			enter.setFill(Color.WHITE);
			enter.setFont(new Font("", 70));
			Button play = new Button("Почати гру");
			play.setBackground(null);
			play.setStyle("-fx-border-color: white; -fx-border-width: 2px; -fx-text-fill: white; -fx-font-size: 30px;");
			startScreen.getChildren().addAll(enter, play);
			
			//гра
			newFood();
			VBox root = new VBox();
			root.setStyle("-fx-background-color: black;");
			Canvas canvas = new Canvas(width * squaresize, height * squaresize);
			GraphicsContext gc = canvas.getGraphicsContext2D();
			root.getChildren().add(canvas);
			
			gameTimer = new AnimationTimer(){
				long lastTick = 0;
				public void handle(long now){
					if(lastTick == 0){
						lastTick = now;
						movement(gc);
						return;
					}
					if(now-lastTick>1000000000/speed){
						lastTick=now;
						movement(gc);
					}
				}
			};
			
			play.setOnAction(e->{
				clickSound.play();
				scene.setRoot(root);
				gameTimer.start();
			});
				
			//керування
			scene.addEventFilter(KeyEvent.KEY_PRESSED, key->{
				if(key.getCode()==KeyCode.UP && direction!=Directions.down){
					direction = Directions.up;
				}
				if(key.getCode()==KeyCode.DOWN && direction!=Directions.up){
					direction = Directions.down;
				}
				if(key.getCode()==KeyCode.LEFT && direction!=Directions.right){
					direction = Directions.left;
				}
				if(key.getCode()==KeyCode.RIGHT && direction!=Directions.left){
					direction = Directions.right;
				}
			});
			
			//початкова змія
			snake.add(new Square(width/2, height/2));
			snake.add(new Square(width/2, height/2));
			snake.add(new Square(width/2, height/2));

			//кінець
			endgame = new VBox();
			endgame.setSpacing(40);
			endgame.setAlignment(Pos.CENTER);
			endgame.setStyle("-fx-background-color: black;");
			endtext = new Text("Упс, ти програв! \n Твій рахунок: "+score);
			endtext.setFill(Color.WHITE);
			endtext.setFont(new Font("", 70));
			Button restart = new Button("Почати знову");
			restart.setBackground(null);
			restart.setStyle("-fx-border-color: white; -fx-border-width: 2px; -fx-text-fill: white; -fx-font-size: 30px;");
			endgame.getChildren().addAll(endtext, restart);

			restart.setOnAction(e->{
				gameTimer.stop();
				gameOver = false;
				score = 0;
				snake.clear();
				direction = Directions.right;
				snake.add(new Square(width/2, height/2));
				snake.add(new Square(width/2, height/2));
				snake.add(new Square(width/2, height/2));
				newFood();
				VBox newStartScreen = new VBox();
				newStartScreen.setSpacing(40);
				newStartScreen.setStyle("-fx-background-color: black;");
				newStartScreen.setAlignment(Pos.CENTER);
				Text newEnter = new Text("Зіграймо!");
				newEnter.setFill(Color.WHITE);
				newEnter.setFont(new Font("", 70));
				Button newPlay = new Button("Почати гру");
				newPlay.setBackground(null);
				newPlay.setStyle("-fx-border-color: white; -fx-border-width: 2px; -fx-text-fill: white; -fx-font-size: 30px;");
				newStartScreen.getChildren().addAll(newEnter, newPlay);
				newPlay.setOnAction(e2->{
					scene.setRoot(root);
					gameTimer.start();
				});
				scene.setRoot(newStartScreen);
			});

			//взлам
			FlowPane errorBackground = new FlowPane();
			errorBackground.setStyle("-fx-background-color: red;");
			errorBackground.setHgap(15);
			errorBackground.setVgap(15);
			for(int i=0; i<500; i++){
				Text errorText = new Text("Error");
				errorText.setFont(new Font("", 30));
				errorText.setOpacity(0.2);
				errorBackground.getChildren().add(errorText);
			}
		
			//текст взламу
			Text part1 = new Text("Ваш комп'ютер взламано! \n");
			part1.setFont(new Font("", 50));
			part1.setFill(Color.WHITE);
			Text part2 = new Text("Цей пристрій тепер належить нам. \n Усі ваші файли зашифровано. \n У нас повний контроль над усією системою. \n Якщо ви не хочете втратити свої файли і пристрій \n сплатіть 100 доларів криптовалютою на цей гаманець: \n ***** ***** ***** ***** \n У вас є 24 години. \n В іншому випадку ваші файли й пристрій будуть знищені. \n ");
			part2.setFont(new Font("", 30));
			part2.setFill(Color.WHITE);
			Text part3 = new Text("Час пішов...\n");
			part3.setFont(new Font("", 50));
			part3.setFill(Color.WHITE);
			Text timer = new Text("24:00:00");
			timer.setFont(new Font("Monospaced", 70));
			timer.setFill(Color.BLACK);
			TextFlow letter = new TextFlow(part1, part2, part3, timer);
			letter.setTextAlignment(TextAlignment.CENTER);

			final int[] seconds = {24 * 3600};
			Timeline time = new Timeline(new KeyFrame(javafx.util.Duration.seconds(1), e->{
				seconds[0]--;
				int hrs = seconds[0] / 3600;
				int mins = (seconds[0] % 3600) / 60;
				int secs = seconds[0] % 60;
				timer.setText(String.format("%02d:%02d:%02d", hrs, mins, secs));
			}));
			time.setCycleCount(Timeline.INDEFINITE);
			errorTimer = time;

			VBox textContainer = new VBox();
			textContainer.setPadding(new Insets(40, 0, 0, 0));
			textContainer.setAlignment(Pos.TOP_CENTER);
			textContainer.setSpacing(20);
			HBox buttonContainer = new HBox();
			buttonContainer.setSpacing(20);
			buttonContainer.setAlignment(Pos.TOP_CENTER);
			Button pay = new Button("Переказати кошти");
			pay.setBackground(null);
			pay.setStyle("-fx-border-color: white; -fx-border-width: 2px; -fx-text-fill: white; -fx-font-size: 35px;");
			Button dontPay = new Button("Звернутися до майстра");
			dontPay.setBackground(null);
			dontPay.setStyle("-fx-border-color: white; -fx-border-width: 2px; -fx-text-fill: white; -fx-font-size: 35px;");
			buttonContainer.getChildren().addAll(pay, dontPay);
			textContainer.getChildren().addAll(letter, buttonContainer);
		
			// StackPane: фон знизу, текст зверху
			error = new StackPane();
			error.getChildren().addAll(errorBackground, textContainer);

			snakeStage.setScene(scene);
			snakeStage.setTitle("Змійка");
			snakeStage.setFullScreen(true);
			snakeStage.setFullScreenExitHint("");
			snakeStage.show();
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	
	//рух
	public static void movement(GraphicsContext gc){
		for(int i = snake.size()-1; i>=1; i--){
			snake.get(i).x=snake.get(i-1).x;
			snake.get(i).y=snake.get(i-1).y;
		}
		switch(direction){
			case up:
				snake.get(0).y--;
				if(snake.get(0).y<0){
					gameOver = true;
				}
				break;
			case down:
				snake.get(0).y++;
				if(snake.get(0).y>height){
					gameOver = true;
				}
				break;
			case left:
				snake.get(0).x--;
				if(snake.get(0).x<0){
					gameOver = true;
				}
				break;
			case right:
				snake.get(0).x++;
				if(snake.get(0).x>width){
					gameOver = true;
				}
		}
		if(foodX == snake.get(0).x && foodY == snake.get(0).y){
			snake.add(new Square(-1, -1));
			score++;
			newFood();
		}
		for(int i=1; i<snake.size(); i++){
			if(snake.get(0).x == snake.get(i).x && snake.get(0).y == snake.get(i).y){
				gameOver = true;
			}
		}
		gc.setFill(Color.BLACK);
		gc.fillRect(0, 0, width * squaresize, height * squaresize);
		Color fc = Color.YELLOW;
		switch(foodcolour){
			case 1: fc = Color.BLUE;
				break;
			case 2: fc = Color.YELLOW;
				break;
		}
		gc.setFill(fc);
		gc.fillOval(foodX*squaresize, foodY*squaresize, squaresize, squaresize);
		for(int i = 0; i < snake.size(); i++){
		    Square s = snake.get(i);
		    if(i == 0){
		        gc.setFill(Color.LIGHTGREY);
		    } else {
		        gc.setFill(Color.WHITE);
		    }
		    gc.fillRect(s.x*squaresize, s.y*squaresize, squaresize-1, squaresize-1);
		}
		gc.setFill(Color.WHITE);
		gc.setFont(new Font("", 30));
		gc.fillText("Для керування використовуй кнопки.*\nРахунок:"+score, 10, 30);
		if(gameOver && scene != null){
			endtext.setText("Упс, ти програв! \nТвій рахунок: "+score);
			scene.setRoot(endgame);
		}
		if(score == 2 && scene != null){
			scene.setRoot(error);
			gameTimer.stop();
			if(errorTimer != null){
				errorTimer.play();
			}
		}
	}
	
	public static void newFood(){
		start: while(true){
			foodX = random.nextInt(width);
			foodY = random.nextInt(height);
			for(Square s: snake){
				if(s.x==foodX && s.y==foodY){
					continue start;
				}
			}
			foodcolour = random.nextInt(5);
			break;
		}
	}
}