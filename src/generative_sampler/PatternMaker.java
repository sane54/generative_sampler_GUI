/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package generative_sampler;

import java.util.ArrayList;
import java.util.Random;
import org.jfugue.Instrument;
import org.jfugue.Note;
import org.jfugue.Pattern;
import org.jfugue.Tempo;
import org.jfugue.Voice;

/**
 *
 * @author witzg
 */
public class PatternMaker {
        static int length;
        static int tempo;
        static String form;
        static int voices;

        
        
    public PatternMaker(int t, int l, String f, int v){
        length = l;
        tempo = t;
        form = f;
        voices = v;
    }
    
    public Pattern make_pattern() {
        int[] test = {1, 1, 2, 1};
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
        int[] sonata = {1, 1, 2, 1, 3, 4, 4, 5, 5, 6, 5, 7, 8,
                        1, 1, 2, 1, 3, 4, 4, 5, 5, 6, 5, 9, 10,
                        2, 11, 12, 13, 1, 2, 15, 16, 17, 18,
                        1, 1, 2, 1, 3, 4, 4, 5, 5, 6, 5, 7, 8, 
                        9, 10, 19, 20, 9, 10};
        int[] short_sonata = {1, 1, 2, 1, 3, 4, 4, 5, 5, 6, 5, 7, 8};
        int side_limit = 127;            
        ArrayList<Integer> inst_array = new ArrayList();
        ArrayList<Pattern> pattern_array = new ArrayList();
        byte Rbyte;
        Random generator = new Random();
        int bars = length;
        int patterns = 12;
        if (form.equals("Sonata"))patterns = 24;
        byte voices_limit = (byte)voices;
        for (int i = 0; i < voices_limit; i++)
            inst_array.add(i);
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
                float total_dur = 0;
                while (total_dur < bars) {
                    Rbyte = (byte)(generator.nextInt(side_limit));
                    float note_dur =(float)(generator.nextInt(duration_limit) + 1)*duration_unit;
                    Rnote = new Note(Rbyte, note_dur);
                    Rnote.setDecimalDuration(note_dur);
                    if (total_dur + Rnote.getDecimalDuration() > bars)
                        Rnote.setDecimalDuration((float)(bars - total_dur));
                    apattern.addElement(Rnote);
                    total_dur+=Rnote.getDecimalDuration();
                    System.out.println(total_dur);
                }
            }//end for;                     
            pattern_array.add(apattern);
        }
        if (form.equals("Test")) 
            for (int a : test) {
                jpattern.add(pattern_array.get(a-1));
            }
        else if (form.equals("Scherzo")) 
            for (int a : scherzo1) {
                jpattern.add(pattern_array.get(a-1));
            }
        else if (form.equals("Scherzo2")) 
            for (int a : scherzo2) {
                jpattern.add(pattern_array.get(a-1));
            }
        else if (form.equals("Rondo")) 
            for (int a : rondo) {
                jpattern.add(pattern_array.get(a-1));
            }
        else if (form.equals("Sonata")) 
            for (int a : sonata) {
                jpattern.add(pattern_array.get(a-1));
            }
        else if (form.equals("Short Sonata")) 
            for (int a : short_sonata) {
                jpattern.add(pattern_array.get(a-1));
            }
        System.out.println(jpattern.getMusicString());
        return jpattern;
    }
}
