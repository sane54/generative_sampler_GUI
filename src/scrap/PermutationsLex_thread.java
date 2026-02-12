package generative_sampler;


import java.io.File;
import java.util.Random;
import org.jfugue.*;
import javax.sound.midi.Sequencer;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Soundbank;
import javax.sound.midi.Synthesizer;



public class PermutationsLex_thread {

    public static void swap(int[] a, int i, int j) {
        int temp = a[i];
        a[i] = a[j];
        a[j] = temp;
    }
    public static boolean hasNext(int[] a) {
        int N = a.length;
        // find rightmost element a[k] that is smaller than element to its right
        int k; 
        for (k = N-2; k >= 0; k--)
            if (a[k] < a[k+1]) break;
        if (k == -1) return false;
        // find rightmost element a[j] that is larger than a[k]
        int j = N-1;
        while (a[k] > a[j])
            j--;
        swap(a, j, k);
        for (int r = N-1, s = k+1; r > s; r--, s++)
            swap(a, r, s);
        return true;
    }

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
            int side_limit = 88;
            int[] a  = new int[side_limit];
            byte Rbyte;
            int indec;
            int offset;
            Random generator = new Random();            
            for (int i = 0; i < side_limit; i++)
                a[i] = i;
            while (hasNext(a)) {
//                for (int i = 0; i < side_limit; i++) {
//                    System.out.print(a[i] + ", ");
//                }
//                System.out.println();
                Pattern jpattern = new Pattern();
                jpattern.addElement(new Tempo(440));
                byte instbyte = 1;
                Note Rnote;
                jpattern.addElement(new Instrument(instbyte));
                //offset = (generator.nextInt( 4 ))*12;
                for (int i = 1; i < 12; i++) {
                    indec = a[88 - (i)];
                    //DEBUG
                    //System.out.println (indec);
                    Rbyte = (byte)indec;
                    Rnote = new Note(Rbyte, 3.00);
                    jpattern.addElement(Rnote);
                    //DEBUG
                    //System.out.println (jpattern.getMusicString());
                }//end for
                //jpattern.add(" Cmaj7w ");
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




