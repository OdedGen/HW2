package il.ac.tau.cs.software1.bigram;

import java.io.IOException;
import java.util.Locale;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.Writer;
import java.lang.annotation.ElementType;
import java.io.BufferedWriter;

public class BigramModel {
    public static final int MAX_VOCABULARY_SIZE = 14500;
    public static final String VOC_FILE_SUFFIX = ".voc";
    public static final String COUNTS_FILE_SUFFIX = ".counts";
    public static final String SOME_NUM = "some_num";
    public static final int ELEMENT_NOT_FOUND = -1;

    String[] mVocabulary;
    int[][] mBigramCounts;

    // DO NOT CHANGE THIS !!!
    public void initModel(String fileName) throws IOException {
        mVocabulary = buildVocabularyIndex(fileName);
        mBigramCounts = buildCountsArray(fileName, mVocabulary);
    }

    ///////////////////////////////////////////////////////////////////////////
    // Helper methods - already implemented for you. Use them!
    ///////////////////////////////////////////////////////////////////////////

    /*
     * Converts a single token (a whitespace-free piece of text from the file)
     * into the form in which it is stored in the vocabulary:
     *   - a token with at least one English letter  -> the token in lowercase
     *   - a token made only of digits (an integer)  -> SOME_NUM
     *   - anything else is not a legal word         -> null
     *
     * @pre: token != null
     */
    public static String normalizeWord(String token) {
        boolean hasLetter = false;
        boolean allDigits = !token.isEmpty();
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                hasLetter = true;
            }
            if (c < '0' || c > '9') {
                allDigits = false;
            }
        }
        if (hasLetter) {
            return token.toLowerCase(Locale.ROOT);
        }
        if (allDigits) {
            return SOME_NUM;
        }
        return null;
    }

    /*
     * @pre: vocabulary != null
     * @post: $ret = the index of word in vocabulary, or ELEMENT_NOT_FOUND if
     * word is null or does not appear in it
     */
    public static int findIndex(String[] vocabulary, String word) {
        if (word == null) {
            return ELEMENT_NOT_FOUND;
        }
        for (int i = 0; i < vocabulary.length; i++) {
            if (word.equals(vocabulary[i])) {
                return i;
            }
        }
        return ELEMENT_NOT_FOUND;
    }

    public static String[] readFile(String fileName) throws IOException {
        File file = new File(fileName);
        BufferedReader br = new BufferedReader(new FileReader(file));
        String[] lines = br.lines().toArray(String[]::new);
        br.close();
        return lines;
    }

    

    ///////////////////////////////////////////////////////////////////////////
    // Questions 1 - 5: implement these
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public String[] buildVocabularyIndex(String fileName) throws IOException { // Question 1
        String[] lines = readFile(fileName);
        int cnt = 0;
        int len = lines.length;
        String[] Vocab = new String[MAX_VOCABULARY_SIZE];
        for (int i=0; i < len ; i++){
            String[] tokens = lines[i].split("\\s+");
            int n = tokens.length;
            for(int j=0; j<n;j++){
                String token = normalizeWord(tokens[j]);
                if(token != null && findIndex(Vocab, token) == ELEMENT_NOT_FOUND){
                    Vocab[cnt] = token;
                    cnt++;
                    if (cnt == MAX_VOCABULARY_SIZE){
                        return Vocab;
                    }
                }

            }


        }
        String[] newVocab = new String[cnt];
        for (int i = 0; i < cnt; i++){
            newVocab[i] = Vocab[i];
        }
        return newVocab;
    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
        String[] lines = readFile(fileName);
        int len = vocabulary.length;
        int range = lines.length;
        int[][] array = new int[len][len];
        for(int i=0; i<range; i++){
            String words[] = lines[i].split("\\s+");
            int wordcount = words.length;
            for(int j=0; j<wordcount-1;j++){
                String first = normalizeWord(words[j]);
                String second = normalizeWord(words[j+1]);
                if(first!= null && second!=null){
                int idxf = findIndex(vocabulary, first);
                int idxs = findIndex(vocabulary, second);
                if(idxs != ELEMENT_NOT_FOUND && idxf != ELEMENT_NOT_FOUND){
                    array[idxf][idxs]++;
                }}


                
            }





        }
        return array;
    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException { // Question 3
        int words = mVocabulary.length;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName + VOC_FILE_SUFFIX))){
            writer.write(words + " words" + System.lineSeparator());
            for(int i=0;i<words;i++){
                writer.write(i +","+ mVocabulary[i] + System.lineSeparator());
            }
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName + COUNTS_FILE_SUFFIX))){
            for(int i = 0; i <words;i++){
                for(int j =0;j<words;j++){
                    if(mBigramCounts[i][j] != 0){
                        writer.write(i+","+j+":"+mBigramCounts[i][j]+System.lineSeparator());
                    }
                }
            }}

    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
        String[] linesVoc = readFile(fileName+VOC_FILE_SUFFIX);
        int words = linesVoc.length -1;
        String[] nVoc = new String[words];
        for(int i =0; i< words; i++){
            nVoc[i] = linesVoc[i+1].substring(linesVoc[i+1].indexOf(",")+1);
        }
        mVocabulary = nVoc;
        String[] linesCounts = readFile(fileName+COUNTS_FILE_SUFFIX);
        int[][] bCounts = new int[words][words];
        int len = linesCounts.length;
        for(int i =0; i< len; i++){
            int first = Integer.parseInt(linesCounts[i].substring(0, linesCounts[i].indexOf(",")));
            int second = Integer.parseInt(linesCounts[i].substring(linesCounts[i].indexOf(",")+1, linesCounts[i].indexOf(":")));
            int count = Integer.parseInt(linesCounts[i].substring(linesCounts[i].indexOf(":")+1));
            bCounts[first][second] = count;  

        }
        mBigramCounts = bCounts;

    }

    /*
     * @pre: sentence is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: each two words in the sentence are separated with a single space
     * @post: if sentence is probable, according to the model, $ret = true, else, $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        if(sentence.isEmpty()){
            return true;
        }
        String[] words = sentence.split(" ");
        int len = words.length;
        if(len==1){if(findIndex(mVocabulary, words[0])!= ELEMENT_NOT_FOUND){
            return true;}
            return false;
        }        for(int i = 0; i< len-1;i++){
            int idxOne = findIndex(mVocabulary,words[i]);
            int idxTwo = findIndex(mVocabulary, words[i+1]);
            if(idxOne == ELEMENT_NOT_FOUND || idxTwo== ELEMENT_NOT_FOUND){
                return false;
            }
            if(mBigramCounts[idxOne][idxTwo] != 0){
                continue;
            }
            return false;
        }


        return true;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Queries on the model - already implemented for you.
    // They start working once Questions 1 - 2 are done.
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @pre: word is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = -1 if word is not in vocabulary, otherwise $ret = the index of word in vocabulary
     */
    public int getWordIndex(String word) {
        return findIndex(mVocabulary, word);
    }

    /*
     * @pre: word1, word2 are in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the count for the bigram <word1, word2>. if one of the words does not
     * exist in the vocabulary, $ret = 0
     */
    public int getBigramCount(String word1, String word2) {
        int index1 = getWordIndex(word1);
        int index2 = getWordIndex(word2);
        if (index1 == ELEMENT_NOT_FOUND || index2 == ELEMENT_NOT_FOUND) {
            return 0;
        }
        return mBigramCounts[index1][index2];
    }

    /*
     * @pre: word is in lowercase, and is in mVocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the word with the lowest vocabulary index that appears most frequently after word
     * (if a bigram starting with word was never seen, $ret will be null)
     */
    public String getMostFrequentProceeding(String word) {
        int[] row = mBigramCounts[getWordIndex(word)];
        int best = ELEMENT_NOT_FOUND;
        for (int i = 0; i < row.length; i++) {
            if (row[i] > 0 && (best == ELEMENT_NOT_FOUND || row[i] > row[best])) {
                best = i;
            }
        }
        return best == ELEMENT_NOT_FOUND ? null : mVocabulary[best];
    }

    /*
     * @pre: arr1.length = arr2.length
     * @post: if arr1 or arr2 are only filled with zeros, $ret = -1, otherwise calculates CosineSim
     */
    public static double calcCosineSim(int[] arr1, int[] arr2) {
        double dot = 0;
        double norm1 = 0;
        double norm2 = 0;
        for (int i = 0; i < arr1.length; i++) {
            dot += (double) arr1[i] * arr2[i];
            norm1 += (double) arr1[i] * arr1[i];
            norm2 += (double) arr2[i] * arr2[i];
        }
        if (norm1 == 0 || norm2 == 0) {
            return -1;
        }
        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /*
     * @pre: word is in vocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = w implies that w is the word with the largest cosineSimilarity(vector for word, vector for w)
     * among all the other words in vocabulary (the lowest index wins a tie)
     */
    public String getClosestWord(String word) {
        int wordIndex = getWordIndex(word);
        int best = ELEMENT_NOT_FOUND;
        double bestSim = 0;
        for (int i = 0; i < mVocabulary.length; i++) {
            if (i == wordIndex) {
                continue;
            }
            double sim = calcCosineSim(mBigramCounts[wordIndex], mBigramCounts[i]);
            if (best == ELEMENT_NOT_FOUND || sim > bestSim) {
                best = i;
                bestSim = sim;
            }
        }
        // A vocabulary with a single word: the closest word is the word itself
        return best == ELEMENT_NOT_FOUND ? word : mVocabulary[best];
    }
}
