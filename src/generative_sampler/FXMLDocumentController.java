package generative_sampler;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */


import java.io.File;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.scene.control.CheckBox;
import org.jfugue.Pattern;

/**
 *
 * @author Owner
 */

//implements Initializable
public class FXMLDocumentController  {
    Stage ctrlStage = new Stage();
    static File file;
    
    @FXML
    private Font x1;
    @FXML
    private Font x2;

    @FXML
    private Button fileChooserButton;
    @FXML
    private Button runButton = new Button();
    @FXML
    private ComboBox<String> formChooser = new ComboBox();
    @FXML
    private TextField tempoField = new TextField(); 
    @FXML
    private TextField lengthField = new TextField();
    @FXML
    private TextField voicesField = new TextField();
    @FXML
    private CheckBox loopMode = new CheckBox();
    
    @FXML
    Button PlayButton = new Button();
    
    @FXML
    Button PauseButton = new Button();
    
    @FXML
    Button StopButton = new Button();
    
    @FXML
    private void handleFileChooserButtonAction(ActionEvent event) {
        final FileChooser fileChooser = new FileChooser();
        String dirLoc = 
          "C:\\Users\\witzg\\OneDrive\\Documents\\Soundfonts\\guitarsoundfont\\";
        File sf_dir = new File(dirLoc);
        fileChooser.setInitialDirectory(sf_dir);
        file = fileChooser.showOpenDialog(ctrlStage);
        fileChooserButton.textProperty().set(file.getName());
        //INCLUDE - MUST BE .SF2 extension
    }
    
    
    @FXML
    public void handleRunButton (ActionEvent event) {
        
        if (file == null) return;

        int tempo = 240;
        int length = 1;
        int voices = 1;
        String form = "Test";
        boolean loop = false;



//        System.out.println("tempo " + tempoField.getText() + " length  " + lengthField.getText()
//                            + " form " + formChooser.getValue());

        if (!"".equals(tempoField.getText())) tempo = (Integer.parseInt(tempoField.getText()));
        if (!"".equals(lengthField.getText())) length = (Integer.parseInt(lengthField.getText()));
        if (!"".equals(lengthField.getText())) voices = (Integer.parseInt(voicesField.getText()));
        if (formChooser.getValue() != null )form = (formChooser.getValue());
        if (loopMode.isSelected()) loop = true; 
           
        PatternMaker maker = new PatternMaker(tempo, length, form, voices);
        if (loop) {
            PlayerBox_loop loopme = new PlayerBox_loop(file, tempo, length, voices, form);
        }
        else {
            Pattern jpattern = maker.make_pattern();
            PlayerBox playme = new PlayerBox(jpattern, file);            
        }

    }
 
    
}
