package org.htw.prog2.aufgabe1;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.HashSet;

public class SeqFile {
    private boolean valid;
    private String firstSequence;
    private int numberOfSequences;
    private HashSet<String> sequences;

    /**
     * Reads the specified FASTA file and stores sequences. In case the file does not exist or is not a valid FASTA
     * file, the Constructor does not throw an Exception. Instead, isValid() on the resulting object will return false.
     * @param filename
     */
    public SeqFile(String filename) {
        this.firstSequence = null;
        this.numberOfSequences = 0;
        this.sequences = new HashSet<>();
        this.valid = false;
        readFile(filename);
    }
    
    /**
     * Reads the specified FASTA file.
     * @param filename The path to the FASTA file
     * @return false if the file could not be parsed (wrong format, does not exist), true otherwise.
     */
    private boolean readFile(String filename) {

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            StringBuilder seq = new StringBuilder();
            String line;

            line = br.readLine();
            if(!line.startsWith(">")) {
                this.valid = false;
                return false;
            }
            int state = 0; // 0 = sequence name, 1 = sequence string
            while(true) {
                if(state == 0) {
                    if (seq.length() > 0) {
                        addSequence(seq);
                    }
                    seq = new StringBuilder();
                    if(!br.ready()) {
                        break;
                    }
                    state = 1;
                } if(state == 1) {
                    if(!br.ready()) {
                        state = 0;
                        continue;
                    }
                    line = br.readLine().trim();
                    if(line.startsWith(">")) {
                        state = 0;
                    }
                    else {
                        seq.append(line.trim());
                    }
                }


            }

            while ((line = br.readLine()) != null) {
                if (line.startsWith(">")) {
                    this.valid = true;
                    if (seq.length() > 0) {
                        addSequence(seq);
                    }

                } else {
                    if (!this.valid) return false;
                    seq.append(line);
                }
            }
            if (this.valid && seq.length() > 0) {
                addSequence(seq);
            }
            return this.valid;
        } catch (Exception e) {
            this.valid = false;
            return false;
        }
    }

    /**
     * Adds the sequence in the passed StringBuilder to the internal hash set and also sets the first sequence if it
     * is still empty.
     * @param seq SequenceBuilder to get the sequence from.
     * @return The length of the added sequence.
     */
    private int addSequence(StringBuilder seq) {
        String seqString = seq.toString();

        if (this.numberOfSequences == 0) {
            this.firstSequence = seqString;
        }

        this.sequences.add(seqString);
        this.numberOfSequences++;

        int length = seq.length();
        seq.setLength(0);
        return length;
    }

    /**
     *
     * @return The number of sequences read from the FASTA file, or 0 if isValid() is false.
     */
    public int getNumberOfSequences() {
        return this.numberOfSequences;
    }

    /**
     *
     * @return The sequences read from the FASTA file, or an empty HashSet if isValid() is false.
     */
    public HashSet<String> getSequences() {
        return this.sequences;
    }

    /**
     *
     * @return The first sequence read from the FASTA file, or an empty String if isValid() is false.
     */
    public String getFirstSequence() {
        if (!this.valid || this.firstSequence == null) {
            return "";
        }
        return this.firstSequence;
    }

    /**
     *
     * @return true if the FASTA file was read successfully, false otherwise.
     */
    public boolean isValid() {
        return this.valid;
    }
}
