/*
* This program is free software: you can redistribute it and/or modify
* it under the terms of the GNU General Public License as published by
* the Free Software Foundation, either version 3 of the License, or
* (at your option) any later version.
* 
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
* GNU General Public License for more details.
* 
* You should have received a copy of the GNU General Public License
* along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package generative_sampler;

/**
 * Starts a separate thread to play a pattern or queue of patterns stored in 
 * PatternStorerSaver1, then shows a screen of controls for that thread. If the 
 * program is sending to a MidiPort, the thread can't be restarted after starting
 * it. 
 * @author Trick's Music Boxes
 */



import static generative_sampler.guitarSamplerAABA.guitarPerm.font;
import java.io.File;
import java.util.Set;
import javafx.concurrent.Task;
import javafx.concurrent.Worker;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.stage.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import javafx.scene.control.*;
import javafx.geometry.*;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Sequencer;
import javax.sound.midi.Soundbank;
import javax.sound.midi.Synthesizer;
import org.jfugue.Pattern;
import org.jfugue.Player;




public class PlayerBox {
    private final Stage jwstage = new Stage();
    static Player pps_player;
    static Pattern pattern_to_play;
    static File font;
    static Synthesizer synth;
    static Soundbank soundbank;
    Sequencer myseq;

    
    public PlayerBox(Pattern p, File font) {
        nowshow ("Now Playing", "Pattern Player", jwstage, p, font);   
     }
    /**
     * Launches the player thread and builds a stage with controls for that 
     * thread. 
     * @param message
     * @param title
     * @param stage 
     */
    private void nowshow (String message, String title, Stage stage, 
                          Pattern p, File f) {
        pattern_to_play  = p;
        font = f;

        try {
            System.out.println("Getting Synth");
            synth = MidiSystem.getSynthesizer();
            System.out.println("Opening Synth");
            synth.open();
            soundbank = synth.getDefaultSoundbank();
            synth.unloadAllInstruments(soundbank);
            soundbank = MidiSystem.getSoundbank(font);
            Boolean did_it_load = synth.loadAllInstruments(soundbank);
            System.out.println("did it load: " + did_it_load);
            myseq = Player.getSequencerConnectedToSynthesizer(synth);
            System.out.println(myseq.getDeviceInfo());
            pps_player = new Player(myseq);
        }
        catch (Exception e) {
            System.out.println(e);
            System.out.println("I could not initialize Synth");
            return;
        }        

        LauncherThread starter_thread = new LauncherThread();
        Thread PlayerStarterThread = new Thread((Runnable) starter_thread.worker);
        PlayerStarterThread.start();
        
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle(title);
        stage.setMinWidth(450);
        stage.setOnCloseRequest(new EventHandler<WindowEvent>() {
            @Override
            public void handle(WindowEvent we) {
                if (pps_player.isPlaying()) {
                    pps_player.close(); 
                }
                synth.close();
                myseq.close();
//                Set<Thread> threadSet = Thread.getAllStackTraces().keySet();
//                for (Thread t : threadSet) {
//                    System.out.println(t.getName());
//                }
                
//                PlayerStarterThread.interrupt();
//                starter_thread.worker.cancel();
//                //resume_thread.worker.cancel();
//                starter_thread.stop_me();
//                //resume_thread.stop_me();
//                System.out.println("Starter Thread: " + PlayerStarterThread.isAlive());
//                //System.out.println("Resume Thread: " + PlayerResumeThread.isAlive());

            }
            
        });
        Label lbl = new Label();
        lbl.setText(message);
        
        Button btnPause = new Button();
        btnPause.setText("Pause");
        btnPause.setOnAction(new EventHandler<ActionEvent>() {
            @Override public void handle(ActionEvent e) {
            if (pps_player.isPlaying()) {
                pps_player.pause();
            }
            }
        });
        
        Button btnPlay = new Button("Play");
        btnPlay.setOnAction(new EventHandler<ActionEvent>() {
            @Override public void handle(ActionEvent e) {
                if (!pps_player.isPlaying()) {
                    LauncherThread resume_thread = new LauncherThread();
                    Thread PlayerResumeThread = new Thread((Runnable) resume_thread.worker);
                    PlayerResumeThread.setName("Resume");
                    PlayerResumeThread.start();
                }

            }
        });
        
        Button btnStop = new Button("Stop");
        btnStop.setOnAction(new EventHandler<ActionEvent>() {
            @Override public void handle(ActionEvent e) {
            if (pps_player.isPlaying()){
                pps_player.stop();
                starter_thread.stop_me();
                //resume_thread.stop_me();
            }
            
            }
        });
        
        VBox pane = new VBox(30);
        pane.getChildren().addAll(lbl, btnPause, btnPlay, btnStop);
        pane.setAlignment(Pos.CENTER);
        //pane.setStyle("-fx-font: 11px \"Lucida Sans Unicode\"; -fx-padding: 10; -fx-background-color: beige;");
        
        Scene jwscene = new Scene(pane);
        stage.setScene(jwscene);
        //DEBUG
        //System.out.println("about to show and wait stage");
        stage.showAndWait();
    }

    public void initialize_player() {
        try {
            System.out.println("Getting Synth");
            synth = MidiSystem.getSynthesizer();
            System.out.println("Opening Synth");
            synth.open();
            soundbank = synth.getDefaultSoundbank();
            synth.unloadAllInstruments(soundbank);
            soundbank = MidiSystem.getSoundbank(font);
            Boolean did_it_load = synth.loadAllInstruments(soundbank);
            System.out.println("did it load: " + did_it_load);
            Sequencer myseq = Player.getSequencerConnectedToSynthesizer(synth);
            System.out.println(myseq.getDeviceInfo());
            pps_player = new Player(myseq);
        }
        catch (Exception e) {
            System.out.println(e);
            System.out.println("I could not initialize Synth");
            return;
        } 
    }
    
    
    /**
     * The launcher for the player thread. 
     */
    public class LauncherThread {
        public Worker worker;
        //boolean resume = false;
        //String playerstate;
        public  LauncherThread() {
            worker = new Task<String>() {
                @Override
                protected String call() throws Exception {
                    if (pps_player.isPaused()) pps_player.resume();
                    else {
                        System.out.println("about to play pattern");
//                        System.out.println(pattern_to_play.getMusicString());
//                        System.out.println(pps_player.getSequencePosition());
                        initialize_player();
                        pps_player.play(pattern_to_play);
                        
                    }
                                   
                    while (true) {
                        if (!pps_player.isPlaying()) {
                            break;
                        }
                    }
                    return "done";
                }
            };
            
        }
        
        public void stop_me() {
            worker.cancel();
        }
    }   
}
