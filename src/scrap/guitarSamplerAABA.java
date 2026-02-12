package generative_sampler;


import java.io.File;
import java.util.ArrayList;
import java.util.Random;
import javafx.util.Pair;
import org.jfugue.*;
import javax.sound.midi.Sequencer;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Soundbank;
import javax.sound.midi.Synthesizer;



public class guitarSamplerAABA {
    static class guitarPerm implements Runnable {

        private Thread tperm;
        static int length;
        static int tempo;
        static String form;
        static File font;
        static int voices;
        static boolean loopme = false;
        static PlayerBox playme;
        
        public guitarPerm(int t, int l, String f, File sf, int v, boolean b){
            length = l;
            tempo = t;
            form = f;
            font = sf;
            voices = v;
            loopme = b;
        }

        public void start (){
           System.out.println("Starting permutations " );
           if (tperm == null) {
              tperm = new Thread (this);
              tperm.start ();
           }
        }

        public void stop() {
            if (tperm != null) {
                tperm.interrupt();
                tperm = null;
            }
        }
        
        
        public void run() {
            int[] scherzo1 = {1, 2, 1, 2, 3, 4, 3, 4, 
                              1, 2, 1, 2, 3, 4, 3, 4,
                              5, 6, 5, 6, 7, 8, 7, 8,
                              1, 2, 1, 2, 3, 4, 3, 4,
                              9, 10, 11, 12, 9, 10, 11, 12,
                              9, 10, 11, 12, 9, 10, 11, 12,
                              1, 2, 1, 2, 3, 4, 3, 4,
                              5, 6, 5, 6, 7, 8, 7, 8};              
            int[] scherzo2 = {1, 1, 2, 1, 1, 1, 2, 1, 
                              5, 5, 6, 6, 1, 1, 2, 1,
                              5, 5, 6, 6, 7, 8, 7, 8,
                              1, 1, 2, 1, 3, 4, 3, 4,
                              9, 10, 11, 12, 10, 10, 11, 11,
                              9, 9, 11, 12, 9, 9, 12, 12,
                              1, 1, 2, 1, 1, 1, 2, 1,
                              5, 5, 6, 6, 7, 8, 7, 8,
                              3, 4, 3, 4}; 
            int[] rondo    = {1, 1, 2, 2, 1, 1, 2, 2, 
                              5, 6, 6, 5, 1, 1, 2, 2,
                              7, 8, 7, 8, 3, 4, 3, 4,
                              5, 6, 6, 5, 1, 1, 2, 2,
                              9, 10, 11, 12, 10, 10, 11, 11,
                              9, 9, 11, 12, 7, 8, 7, 8,
                              1, 1, 2, 2, 1, 1, 2, 2,
                              5, 6, 6, 5, 1, 1, 2, 2,
                              3, 4, 3, 4}; 
            int side_limit = 127;            
            ArrayList<Integer> inst_array = new ArrayList();
            ArrayList<Pattern> pattern_array = new ArrayList();
            byte Rbyte;
            int indec;
            Random generator = new Random();
            int bars = length;
            int patterns = 12;
            byte voices_limit = (byte)voices;
            for (int i = 0; i < voices_limit; i++)
                inst_array.add(i);
            while (true) {
                int duration_limit = generator.nextInt(7) + 1; //6
                System.out.println("duration_limit: " + duration_limit);
                float duration_divisor = 2*(generator.nextInt(16) + 1);
                System.out.println("duration_divisor: " + duration_divisor);
                float duration_unit = 1/duration_divisor;
                duration_unit = (float) 0.0625;
                System.out.println("duration_unit: " + duration_unit);
                Pattern jpattern = new Pattern();
                Note Rnote;
                for (int j = 0; j < patterns; j++) {
                    Pattern apattern = new Pattern();
                    apattern.addElement(new Tempo(tempo));
                    for (byte voice_counter = 0; 
                            voice_counter < voices_limit; voice_counter++) {
                        apattern.addElement(new Voice(voice_counter));
                        byte instbyte = voice_counter;
                        apattern.addElement(new Instrument(instbyte));
                        float i_inc = 0;
                        float total_dur = 0;
                        while (total_dur < bars) {
                            Rbyte = (byte)(generator.nextInt(side_limit));
                            Rnote = new Note(Rbyte, ((float)generator.nextInt(duration_limit) + 1)*duration_unit);
                            if (total_dur + Rnote.getDecimalDuration() > bars)
                                Rnote.setDecimalDuration((float)(bars - total_dur));
                            apattern.addElement(Rnote);
                            total_dur+=Rnote.getDecimalDuration();
                            System.out.println(total_dur);
                        }//end for;
                    }                     
                    pattern_array.add(apattern);
                }
                if (form.equals("Scherzo")) 
                    for (int a : scherzo1) {
                        jpattern.add(pattern_array.get(a-1));
                    }
                if (form.equals("Rondo")) 
                    for (int a : rondo) {
                        jpattern.add(pattern_array.get(a-1));
                    }
                if (form.equals("Sonata")) 
                    for (int a : scherzo2) {
                        jpattern.add(pattern_array.get(a-1));
                    }             
                System.out.println(jpattern.getMusicString());
                Synthesizer synth;
                Player player;
                Soundbank soundbank;
                String dir_string = "/home/pi/Desktop/soundfonts/";
                if (System.getProperty("os.name").contains("Windows")) {
                dir_string = 
                    "C:\\Users\\witzg\\OneDrive\\Documents\\Soundfonts\\guitarsoundfont\\";
                }
                File sf_dir = new File(dir_string);
                String[] sflist= sf_dir.list();

                try {
                    System.out.println("Getting Synth");
                    synth = MidiSystem.getSynthesizer();
                    System.out.println("Opening Synth");
                    synth.open();
                    soundbank = synth.getDefaultSoundbank();
                    synth.unloadAllInstruments(soundbank);
                    Integer file_index = generator.nextInt(sflist.length);
                    String file_path = dir_string + sflist[file_index];
                    System.out.println(file_path);
                    File sbfile = new File(file_path);
                    soundbank = MidiSystem.getSoundbank(font);
                    Boolean did_it_load = synth.loadAllInstruments(soundbank);
                    System.out.println("did it load: " + did_it_load);
                    Sequencer myseq = Player.getSequencerConnectedToSynthesizer(synth);
                    System.out.println(myseq.getDeviceInfo());
                    player = new Player(myseq);
                }
                catch (Exception e) {
                    System.out.println(e);
                    System.out.println("I could not initialize Synth");
                    return;
                }
//                player.play(jpattern);
//                player.close();

                if (!loopme) break;
            } //end while
        }//end method Run
    }//end class Perm
}//end PermutationsLex_thread_queue2.java




