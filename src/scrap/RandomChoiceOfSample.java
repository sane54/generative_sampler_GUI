package generative_sampler;


import java.io.File;
import java.util.Random;
import org.jfugue.*;
import javax.sound.midi.Sequencer;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Soundbank;
import javax.sound.midi.Synthesizer;



public class RandomChoiceOfSample {
    static class perm implements Runnable {

        private Thread tperm;

        
        
        public perm(){
        }

        public void start (){
           System.out.println("Starting permutations " );
           if (tperm == null) {
              tperm = new Thread (this);
              tperm.start ();
           }
        }

        public void run() {
            // initialize permutation
            System.out.println("I'm running " );
            
            int side_limit = 120;
            int[] a  = new int[side_limit];
            byte Rbyte;
            int indec;
            int offset;
            Random generator = new Random();
            int bars = 20 + 10 * generator.nextInt(6);            
            for (int i = 0; i < side_limit; i++)
                a[i] = i;
            byte voices_limit;
            //Byte voice_counter = 0;
            while (true) {
                voices_limit = (byte)(generator.nextInt(10) + 1);
                System.out.println("voice_limit: " + voices_limit);
                int duration_limit = generator.nextInt(3) + 1; //6
                System.out.println("duration_limit: " + duration_limit);
                float duration_divisor = 2*(generator.nextInt(16) + 1);
                System.out.println("duration_divisor: " + duration_divisor);
                float duration_unit = 1/duration_divisor;
                //duration_unit = 1;
                System.out.println("duration_unit: " + duration_unit);
//                for (int i = 0; i < side_limit; i++) {
//                    System.out.print(a[i] + ", ");
//                }
//                System.out.println();
                Pattern jpattern = new Pattern();
                jpattern.addElement(new Tempo((generator.nextInt(8)+ 1)*120));
                for (byte voice_counter = 0; voice_counter < voices_limit; voice_counter++) {
                    jpattern.addElement(new Voice(voice_counter));

                    //instbyte =0;
                    Note Rnote;

                    //offset = (generator.nextInt( 4 ))*12;
                    for (int i = 1; i < bars; i++) {
                        byte instbyte = (byte)generator.nextInt(31);
                        if (instbyte == 62 || instbyte == 63 || instbyte == 61)
                            instbyte = 59;
                        if (generator.nextInt(6) == 0) instbyte = 1;
                        //instbyte = 1;
                        //instbyte = 9;
                        jpattern.addElement(new Instrument(instbyte));
                        indec = a[generator.nextInt(side_limit)];
                        //DEBUG
                        //System.out.println (indec);
                        Rbyte = (byte)indec;
                        //Rnote = new Note(Rbyte, 3.00);
                        Rnote = new Note(Rbyte, ((float)generator.nextInt(duration_limit) + 1)*duration_unit);
                        jpattern.addElement(Rnote);
                        //DEBUG
                        //System.out.println (jpattern.getMusicString());
                    }//end for
                    jpattern.add("Rwwwwwwww");
                }
            System.out.println(jpattern.getMusicString());
            Synthesizer synth;
            Player player;
            Soundbank soundbank;
            String dir_string = "/home/pi/Desktop/soundfonts/";
            if (System.getProperty("os.name").contains("Windows")) {
            dir_string = 
                "C:\\Users\\witzg\\OneDrive\\Documents\\best_soundfonts\\";
            }
            File sf_dir = new File(dir_string);
            String[] sflist= sf_dir.list();
            try {
                System.out.println("Getting Synth");
                synth = MidiSystem.getSynthesizer();
                System.out.println("Opening Synth");
                synth.open();
                soundbank = synth.getDefaultSoundbank();
                Integer file_index = generator.nextInt(sflist.length);
                String file_path = dir_string + sflist[file_index];
                System.out.println(file_path);
                File sbfile = new File(file_path);
                synth.unloadAllInstruments(soundbank);
                soundbank = MidiSystem.getSoundbank(sbfile);
                Boolean did_it_load = synth.loadAllInstruments(soundbank);
                System.out.println("did it load: " + did_it_load);
                Sequencer myseq = Player.getSequencerConnectedToSynthesizer(synth);
                System.out.println(myseq.getDeviceInfo());
                player = new Player(myseq);
                //Sequencer testseq = Player.getSequencerConnectedToSynthesizer(synth);
                //Player test_player = new Player(testseq);
                //test_player.play("A4s A4s A4s A4s A4s A4s A4s A4s G4i G4i D4q E3h C3wwww A2wwww");
                //test_player.play("A4s A4s A4s A4s A4s A4s A4s A4s G4i G4i D4q E3h C3wwww A2wwww");
            }
            catch (Exception e) {
                System.out.println(e);
                System.out.println("I could not initialize Synth");
                return;
            }
                player.play(jpattern);
                player.close();
            } //end while
        }//end method Run
    }//end class Perm
}//end PermutationsLex_thread_queue2.java




