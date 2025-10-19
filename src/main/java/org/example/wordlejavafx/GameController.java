package org.example.wordlejavafx;

import java.util.*;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.input.KeyCode;

public class GameController {
    // Referencias del juego
    @FXML
    private StackPane app;
    @FXML
    private Label round;
    @FXML
    private Label score;
    @FXML
    private GridPane board;
    @FXML
    private GridPane keyboard;
    @FXML
    private Label message;

    // Referencias del modal
    @FXML
    private StackPane overlay;
    @FXML
    private Label modalTitle;
    @FXML
    private Label modalMessage;
    @FXML
    private Button modalButton;

    // Las palabras siempre seran de 5 letras
    private static final int WORD_LENGTH = 5;
    // Numero de intentos para intentar acertar
    private static final int MAX_ATTEMPTS = 5;
    // Total de rondas que tiene una partida
    private static final int MAX_ROUNDS = 10;
    // Puntuacion maxima 10 pts cada vez que falle se restara 2
    private static final int[] SCORE_BY_TRY = {10, 8, 6, 4, 2};

    // Array con las palabras a adivinar
    private final List<String> wordsDev = Arrays.asList(
            "BUCLE", "REDIS", "ASYNC", "TOKEN", "LINUX", "TABLE", "BYTES", "REGEX",
            "NGINX", "INPUT", "INDEX", "MODAL", "PIXEL", "PROXY", "DEBUG", "ERROR",
            "STACK", "ARRAY", "HOOKS", "AWAIT", "TYPES", "BREAK", "WHILE", "CLASS",
            "FLOAT", "CONST", "MYSQL", "JULIA", "SWIFT", "CACHE", "SHELL", "COBOL",
            "MACRO", "UNION", "VALUE", "CLAVE", "DATOS", "DOBLE", "CAMPO", "THROW",
            "CATCH", "SUPER", "SCOPE", "FIELD", "FINAL", "TIPOS", "TABLA", "CLASE",
            "QUEUE", "TUPLE", "GRAPH", "TREES", "QUICK", "RADIX", "SPLIT", "MATCH",
            "MUTEX", "LOCKS", "HILOS", "ACTOR", "FIBER", "SPAWN", "TRACE", "FATAL",
            "FALLO", "FETCH", "HTTPS", "ROUTE", "QUERY", "WHERE", "GROUP", "ORDER",
            "LIMIT", "INNER", "OUTER", "CLONE", "MERGE", "RESET", "STASH", "BLAME",
            "TRUNK", "APPLY", "BUILD", "BATCH", "PATCH", "IMAGE", "MAVEN", "CMAKE",
            "CARGO", "OAUTH", "SALTS", "NUMPY", "SCIPY", "TORCH", "KERAS", "REACT",
            "REDUX", "MACOS", "AZURE", "MONGO", "KAFKA", "SPARK", "BABEL", "IONIC",
            "ASTRO", "REMIX", "SOLID", "THREE", "UNITY", "GODOT", "AXIOS", "PORTS",
            "MOCHA", "SPOCK", "ROBOT", "LABEL", "STYLE"
    );

    // Array con las 10 palabras para la partida
    private String[] listWordsToGuess = new String[MAX_ROUNDS];
    private int roundWordIndex = 0;
    // Palabra para adivinar en la ronda
    private String wordToGuess;
    // Ronda acutal en la partida
    private int currentRound;
    // Contar los intentos usados para adivinar
    private int countAttempt;
    // Posicion en la que estamos escribiendp
    private int cursor;
    // Array con las letras actuales que puso el jugador
    private char[] currentLetters = new char[WORD_LENGTH];
    // Puntuacion obtenida por el usuario
    private int totalScore = 0;
    // La ronda se está jugando
    private boolean inGame = false;

    // Definimos el teclado
    private static final String[] KEYBOARD = new String[] {
            "QWERTYUIOP",
            "ASDFGHJKLÑ",
            "ZXCVBNM⌫⏎"
    };

    // Guardamos la referencia de todas las teclas para poder pintarlas
    private List<Button> keyButtons = new ArrayList<>();

    // Cuando el programa arranca iniciamos todo para poder jugar
    @FXML
    public void initialize() {
        // Crear el tablero con la palabra y el teclado
        createBoard();
        createKeyBoard();

        // Cuando la escena este lista registramos los posibles entradas del teclado físico
        Platform.runLater(() -> {
            Scene scene = app.getScene();
            if (scene == null) return;

            // Detectar si se presiona la tecla de enter o la de retroceso
            scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
                if (!inGame) return;
                if (e.getCode() == KeyCode.ENTER) {
                    submit();
                } else if (e.getCode() == KeyCode.BACK_SPACE) {
                    delete();
                }
            });

            // Detectar la letra escrita por teclado
            scene.addEventFilter(KeyEvent.KEY_TYPED, e -> {
                if (!inGame) return;
                char letter = e.getCharacter().toUpperCase().charAt(0);
                if (isValidLetter(letter)) {
                    writeLetter(letter);
                }
            });
        });

        // Creamos la lista con las palabras a adivinar y empezamos la ronda
        createListWordsToGuess();
        currentRound = 1;
        startRound();
        // Permitir poder recibir eventos del teclado
        app.requestFocus();
    }

    // Comprobar que la letra es válida para jugar
    private boolean isValidLetter(char letter) {
        if ((letter >= 'A' && letter <= 'Z') || letter == 'Ñ') {
            return true;
        } else {
            return false;
        }
    }

    // Crear el tablero de 5 x 5
    private void createBoard() {
        for (int rowIndex = 0; rowIndex < MAX_ATTEMPTS; rowIndex++) {
            for (int columnIndex = 0; columnIndex < WORD_LENGTH; columnIndex++) {
                // Creamos las casillas para las letras
                Label box = new Label("");
                box.getStyleClass().add("box");
                box.setMinSize(100, 100);

                // Añadimos la casilla a su columna y fila correspondiente
                board.add(box, columnIndex, rowIndex);
            }
        }
    }

    // Crear el teclado virtual
    private void createKeyBoard() {
        for (int rowIndex = 0; rowIndex < KEYBOARD.length; rowIndex++) {
            String rowLetters = KEYBOARD[rowIndex];
            int columnIndex = 0;

            for (int letterIndex = 0; letterIndex < rowLetters.length(); letterIndex++) {
                char letter = rowLetters.charAt(letterIndex);

                // Creamos la tecla
                Button key = createKey(String.valueOf(letter), letter);
                // Añadimos la tecla a su columna y fila correspondiente
                keyboard.add(key, columnIndex, rowIndex);
                columnIndex++;

                // Guardamos la referencia de la tecla en la lista
                keyButtons.add(key);
            }
        }
    }

    // Creamos la tecla para el teclado virtual
    private Button createKey(String value, char letter) {
        Button key = new Button(value);
        key.getStyleClass().add("key");

        // Evitar que las teclas virtuales capten el foco del teclado físico
        key.setFocusTraversable(false);

        if (letter == '⏎') {
            key.setOnAction(e -> submit());
        } else if (letter == '⌫') {
            key.setOnAction(e -> delete());
        } else {
            key.setOnAction(e -> writeLetter(letter));
        }

        key.setMinSize(100, 75);
        return key;
    }

    // Creamos las 10 palabras a adivinar de manera aleatoria
    private void createListWordsToGuess() {
        List<String> listWords = new ArrayList<>(wordsDev);
        Collections.shuffle(listWords, new Random());

        for (int wordIndex = 0; wordIndex < MAX_ROUNDS; wordIndex++) {
            String word = listWords.get(wordIndex);
            listWordsToGuess[wordIndex] = word;
        }
        roundWordIndex = 0;
    }

    // Pasar a la siguiente palabra de la lista
    private String nextWordToGuess() {
        String nextWord = listWordsToGuess[roundWordIndex++];
        System.out.println("La palabra a adivinar es: " + nextWord);
        return nextWord;
    }

    // Empezar la ronda
    private void startRound() {
        inGame = true;
        countAttempt = 0;
        cursor = 0;
        Arrays.fill(currentLetters, ' ');
        // Seleccionar la palabra para adivinar
        wordToGuess = nextWordToGuess();
        // Limpiar y actualuzar informacion de la partida
        clearBoard();
        clearKeyboard();
        updateInfo();
    }

    // Escribir una nueva letra si todavia no se escribieron las 5 letras
    private void writeLetter(char letter) {
        if (cursor == WORD_LENGTH) return;
        currentLetters[cursor++] = letter;
        getBox(countAttempt, cursor -1).setText(Character.toString(letter));
        hideMessage();
    }

    // Borrar ultima letra escrita si es que existe
    private void delete() {
        if (cursor == 0) return;
        cursor--;
        currentLetters[cursor] = ' ';
        getBox(countAttempt, cursor).setText(" ");
        hideMessage();
    }

    // Funcion para enviar el intento y saber si acerto u no
    private void submit() {
        // Comprobar que tenga 5 letras
        if (cursor < WORD_LENGTH) {
            showMessage("La palabra debe tener 5 letras.");
            return;
        }

        // Palabra actual
        String word = new String(currentLetters);

        // Solo permitir las palabras de 5 letras sobre programacion
        if (!wordsDev.contains(word)) {
            showMessage("Palabra no valida, RECUERDA: Solo valen palabras sobre programación de 5 letras.");
            return;
        }

        // Verificamos el intento de manera visual, pintando tablero y teclado
        checkAttempt(word);

        // Si el usuario adivina calculamos los puntos obtenidos, paramos el juego y mostramos el modal.
        if (word.equals(wordToGuess)) {
            int score = SCORE_BY_TRY[countAttempt];
            totalScore += score;
            inGame = false;
            showModal("¡HAS ADIVINADO!", "La palabra era " + wordToGuess + ". Sumas un total de " + score + " puntos.",
                    currentRound < MAX_ROUNDS ? "Siguiente ronda" : "Ver resultado final", this::nextRoundOrFinish);
            return;
        }

        // Si el usuario no adivino, incrementamos el numero de intentos y limpiamos las letras que puso
        countAttempt++;
        cursor = 0;
        Arrays.fill(currentLetters, ' ');

        // Si el usuario no adivino y agoto sus intentos
        if (countAttempt >= MAX_ATTEMPTS) {
            inGame = false;
            showModal(
                    "CASI ADIVINAS PERO NO",
                    "La palabra era " + wordToGuess + ". No sumas puntos en está ronda.",
                    currentRound < MAX_ROUNDS ? "Siguiente ronda" : "Ver resultado final", this::nextRoundOrFinish);
        }
    }

    // Mostrar el resultado en el tablero
    private void checkAttempt(String word) {
        // Estado de las letras 5 letras de la palabra del usuario para saber como pintarlas
        int[] letterState = new int[WORD_LENGTH];

        // Contamos las letras de la soluccion para tener control de las letras repetidas
        int[] solutionLetters = new int[27];
        for (int letterIndex = 0; letterIndex < WORD_LENGTH; letterIndex++) {
            char letter = wordToGuess.charAt(letterIndex);
            int letterValue;
            if (letter == 'Ñ') {
                letterValue = 26;
            } else {
                letterValue = letter - 'A';
            }
            solutionLetters[letterValue]++;
        }
        
        // Marcar como correcta
        for (int letterIndex = 0; letterIndex < WORD_LENGTH; letterIndex++) {
            char letter = word.charAt(letterIndex);
            if (letter == wordToGuess.charAt(letterIndex)) {
                letterState[letterIndex] = 2;
                int letterValue;
                if (letter == 'Ñ') {
                    letterValue = 26;
                } else {
                    letterValue = letter - 'A';
                }
                solutionLetters[letterValue]--;
            }
        }

        // Marcar como existente porque no está en la posición exacta
        for (int letterIndex = 0; letterIndex < WORD_LENGTH; letterIndex++) {
            // Si la letra esta marcada como correcta continuamos a la siguiente
            if (letterState[letterIndex] != 0) continue;
            char letter = word.charAt(letterIndex);
            int letterValue;
            if (letter == 'Ñ') {
                letterValue = 26;
            } else {
                letterValue = letter - 'A';
            }
            if (solutionLetters[letterValue] > 0) {
                letterState[letterIndex] = 1;
                solutionLetters[letterValue]--;
            }
        }

        // Pintar el tablero y el teclodo
        for (int letterIndex = 0; letterIndex < WORD_LENGTH; letterIndex++) {
            Label box = getBox(countAttempt, letterIndex);
            box.getStyleClass().removeAll("correct", "exist", "not-exist");

            char letter = word.charAt(letterIndex);
            if (letterState[letterIndex] == 2) {
                box.getStyleClass().add("correct");
                markKey(letter, "correct");
            } else if (letterState[letterIndex] == 1) {
                box.getStyleClass().add("exist");
                markKey(letter, "exist");
            } else {
                box.getStyleClass().add("not-exist");
                markKey(letter, "not-exist");
            }
        }
    }

    // Pintar las teclas del teclado
    private void markKey(char letter, String style) {
        // Obtener la tecla a pintar
        Button key = null;
        for (Button keyButton : keyButtons) {
            String textButton = keyButton.getText();
            if (textButton.charAt(0) == letter) {
                key = keyButton;
                break;
            }
        }
        if (key == null) return;

        boolean isCorrect = key.getStyleClass().contains("correct");
        boolean isExist = key.getStyleClass().contains("exist");

        if (style.equals("correct")) {
            key.getStyleClass().removeAll("correct", "exist", "not-exist");
            key.getStyleClass().add("correct");
        } else if (style.equals("exist")) {
            // Si la tecla estuvo acertada prevalece
            if (!isCorrect) {
                key.getStyleClass().removeAll("correct", "exist", "not-exist");
                key.getStyleClass().add("exist");
            }
        } else if (style.equals("not-exist")) {
            // Si la tecla estuvo marcada como existente o acertada prevalecen
            if (!isExist && !isCorrect) {
                key.getStyleClass().removeAll("correct", "exist", "not-exist");
                key.getStyleClass().add("not-exist");
            }
        }
    }

    // Devuelver la casilla del tablero
    private Label getBox(int row, int col) {
        int box = row * WORD_LENGTH + col;
        return (Label) board.getChildren().get(box);
    }

    // Mostramos el mensaje de error
    private void showMessage(String text) {
        message.setText(text);
        message.setVisible(true);
    }

    // Ocultamos el mensaje de error
    private void hideMessage() {
        message.setVisible(false);
        message.setText("");
    }

    // Actualizar los datos informativos sobre la ronda actual y los puntos obtenidos
    private void updateInfo() {
        round.setText("Ronda:" + currentRound + "/" + MAX_ROUNDS);
        score.setText("Puntos:" + totalScore);
    }

    // Limpiamos el tablero para la próxima ronda
    private void clearBoard() {
        for (int rowIndex = 0; rowIndex < MAX_ATTEMPTS; rowIndex++) {
            for (int columnIndex = 0; columnIndex < WORD_LENGTH; columnIndex++) {
                Label box = getBox(rowIndex, columnIndex);
                box.setText("");
                box.getStyleClass().removeAll("correct", "exist", "not-exist");
            }
        }
    }

    // Eliminamos los estilos de las letras para la proxima ronda
    private void clearKeyboard() {
        for (Button key : keyButtons) {
            key.getStyleClass().removeAll("correct", "exist", "not-exist");
        }
    }

    private void nextRoundOrFinish() {
        // Si todavía no se jugarón las 10 rondas seguir jugando
        if (currentRound < MAX_ROUNDS) {
            currentRound++;
            startRound();
        } else {
            // Si se jugarón las 10 mostrar modal de final de partida
            showModal(
                    "Resultado Final",
                    "Ha consegido un total de " + totalScore + " puntos.",
                    "Jugar de nuevo", this::playAgain);
        }
    }

    // Reseateamos los valores principales para jugar una nueva partida
    private void playAgain() {
        currentRound = 1;
        totalScore = 0;
        createListWordsToGuess();
        startRound();
    }

    // Abrir y cerrar el modal
    private void showModal(String title, String message, String button, Runnable onClose) {
        modalTitle.setText(title);
        modalMessage.setText(message);
        modalButton.setText(button);
        modalButton.setOnAction(e -> {
            closeModal();
            onClose.run();
        });
        overlay.setVisible(true);
    }

    @FXML
    private void closeModal() {
        overlay.setVisible(false);
    }
}