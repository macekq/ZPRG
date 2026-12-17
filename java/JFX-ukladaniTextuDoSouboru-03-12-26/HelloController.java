package com.example.demo;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javafx.scene.control.Alert;

public class HelloController {
    private final String cestaKeSlozce = "C:\\Users\\l.macura.st\\Desktop\\03-12-26-ukol";
    private String filePath = "";

    @FXML private MenuItem SaveAsButton;
    @FXML private MenuItem SaveButton;
    @FXML private Label charCountLabel;
    @FXML private Label charCountNoSpacesLabel;
    @FXML private Label lineCountLabel;
    @FXML private MenuBar menuBar;
    @FXML private TextArea textArea;
    @FXML private Label wordCountLabel;

    private void alert(String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText(message);
        a.showAndWait();
    }
    private void zapisDoSouboru(Path soubor, String textKulozeni) {
        try {
            Path slozka = soubor.getParent();
            if (slozka != null) {
                Files.createDirectories(slozka);
            }
            Files.writeString(soubor, textKulozeni);
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR,
                    "Soubor se nepodařilo uložit: " + e.getMessage()).showAndWait();
        }
    }

    private FileChooser vytvorChooser(String titulek) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(titulek);
        chooser.setInitialDirectory(new File(System.getProperty("user.home")));
        return chooser;
    }

    static int pocetSlov(String text) {
        if (text == null || text.isBlank()) return 0;
        return text.strip().split("\\s+").length;
    }

    private boolean zpracujVlozenaData() {
        String text = textArea.getText();
        int pocetMezer = 0;
        int pocetRadku = text.isEmpty() ? 0 : 1;

        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == ' ') pocetMezer++;
            if (text.charAt(i) == '\n') pocetRadku++;
        }

        charCountLabel.setText("pocet znaku: " + text.length());
        lineCountLabel.setText("pocet radku: " + pocetRadku);
        charCountNoSpacesLabel.setText("pocet mezer: " + pocetMezer);
        wordCountLabel.setText("pocet slov: " + pocetSlov(text));

        return text.isEmpty() ? true : false;
    }
    @FXML
    void onDelete(ActionEvent actionEvent) {
        System.out.println("delete button");
        this.textArea.setText("");
    }
    @FXML
    void OnAbout(ActionEvent event) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText("About");
        a.setContentText("tohle je překrásná aplikace vytvořena pomocí JavaFX\nAutorem je pan Lukáš Macura\naplikace slouží k čtení, zapisování a ukládání textu do souborů");
        a.showAndWait();
    }

    @FXML
    void OnCloseApp(ActionEvent event) {
        Platform.exit();
    }

    @FXML
    void OnOpenFile(ActionEvent event) {

        Window okno = menuBar.getScene().getWindow();
        FileChooser chooser = vytvorChooser("vybrat soubor");
        chooser.setInitialFileName("vyberte soubor");

        File soubor = chooser.showOpenDialog(okno);
        System.out.println(soubor.getAbsolutePath());

        if(soubor == null) {
            System.err.println(soubor.getAbsolutePath() + " je null");
        }else{

            try {
                String obsah = Files.readString(soubor.toPath());
                System.out.println(obsah);

                textArea.setText(obsah);

                this.filePath = soubor.getAbsolutePath();
            } catch (IOException e) {
                System.err.println(e + " | " + e.getMessage());
            }
        }
        zpracujVlozenaData();
    }

    @FXML
    void OnSaveFile(ActionEvent event) {
        zpracujVlozenaData();
        if(this.filePath == "") {
            zapisDoSouboru(Path.of(this.cestaKeSlozce, "soubor.txt"), textArea.getText());
        }else{
            zapisDoSouboru(Path.of(this.filePath), textArea.getText());
        }
    }

    @FXML
    void OnSaveFileAs(ActionEvent event) {
        zpracujVlozenaData();

        Window okno = menuBar.getScene().getWindow();
        FileChooser chooser = vytvorChooser("ulozit soubor");
        chooser.setInitialFileName("soubor.txt");

        File soubor = chooser.showSaveDialog(okno);

        zapisDoSouboru(soubor.toPath(), textArea.getText());
    }

}