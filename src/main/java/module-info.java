module org.example.wordlejavafx {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.wordlejavafx to javafx.fxml;
    exports org.example.wordlejavafx;
}