package il.ac.tau.cs.software1.bigram;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;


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

    ///////////////////////////////////////////////////////////////////////////
    // Questions 1 - 5: implement these
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public String[] buildVocabularyIndex(String fileName) throws IOException { // Question 1
        String[] temp = new String[MAX_VOCABULARY_SIZE];
        int wordcounter = 0;
        String line;
        String splitBy = "\\s+";

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            while ((line = reader.readLine()) != null && wordcounter < MAX_VOCABULARY_SIZE) {
                String[] tokens = line.split(splitBy);
                for (String token : tokens) {
                    if (wordcounter == MAX_VOCABULARY_SIZE) {
                        break;
                    }
                    String normal = normalizeWord(token);
                    if (normal != null && findIndex(temp, normal) == ELEMENT_NOT_FOUND) {
                        temp[wordcounter] = normal;
                        wordcounter++;
                    }
                }
            }
        }
        return Arrays.copyOf(temp, wordcounter);
    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
        int n = vocabulary.length;
        int[][] counter = new int[n][n];
        String line;
        String[] tokens;
        String splitBy = "\\s+";

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            while ((line = reader.readLine()) != null) {
                int prev = ELEMENT_NOT_FOUND;
                tokens = line.split(splitBy);
                for (String token : tokens) {
                    if (!token.isEmpty()) {
                        String normal = normalizeWord(token);
                        int curr = findIndex(vocabulary, normal);
                        if (prev != ELEMENT_NOT_FOUND && curr != ELEMENT_NOT_FOUND) {
                            counter[prev][curr]++;
                        }
                        prev = curr;
                    }
                }
            }
        }

        return counter;
    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException { // Question 3

        try (BufferedWriter vocWriter = new BufferedWriter(new FileWriter(fileName + VOC_FILE_SUFFIX)); BufferedWriter countsWriter = new BufferedWriter(new FileWriter(fileName + COUNTS_FILE_SUFFIX))) {

            int len = this.mVocabulary.length;
            vocWriter.write(len + " words");
            vocWriter.newLine();

            for(int i = 0; i < len; i++)
            {
                vocWriter.write(i + "," + this.mVocabulary[i]);
                vocWriter.newLine();
            }

            len = this.mBigramCounts.length;
            int insidelen = 0;

            for(int i = 0; i < len; i++)
            {
                insidelen = this.mBigramCounts[i].length;
                for(int j = 0; j < insidelen; j++)
                {
                    if(this.mBigramCounts[i][j] > 0)
                    {
                        countsWriter.write(i + "," + j + ":" + this.mBigramCounts[i][j]);
                        countsWriter.newLine();
                    }
                }
            }

            
        }
    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
        String vocab = fileName + VOC_FILE_SUFFIX;
        String counts = fileName + COUNTS_FILE_SUFFIX;
        try(BufferedReader vocabReader = new BufferedReader(new FileReader(vocab)); BufferedReader countsReader = new BufferedReader(new FileReader(counts)))
        {
            String firstline = vocabReader.readLine();
            int size = Integer.parseInt(firstline.split(" ")[0]);

            this.mVocabulary = new String[size];
            this.mBigramCounts = new int[size][size];


            String currLine = vocabReader.readLine();
            while(currLine != null)
            {
                int commaind = currLine.indexOf(",");

                int ind = Integer.parseInt(currLine.substring(0, commaind));
                String word = currLine.substring(commaind + 1);
                this.mVocabulary[ind] = word;
                currLine = vocabReader.readLine();
            }

            currLine = countsReader.readLine();
            while(currLine != null)
            {
                String[] parts = currLine.split("[,:]");
                int i = Integer.parseInt(parts[0]);
                int j = Integer.parseInt(parts[1]);
                int count = Integer.parseInt(parts[2]);
                this.mBigramCounts[i][j] = count;
                currLine = countsReader.readLine();
            }
        }
    }

    /*
     * @pre: sentence is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: each two words in the sentence are separated with a single space
     * @post: if sentence is probable, according to the model, $ret = true, else, $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        
        String[] words;
        if (!sentence.isEmpty()) {

                words = sentence.split(" ");
                if (words.length == 1) {
                    if(getWordIndex(words[0]) != ELEMENT_NOT_FOUND)
                    {
                        return true;
                    }
                    return false;
                }
                for (int i = 0; i < words.length - 1; i++) {
                    if (getBigramCount(words[i], words[i + 1]) == 0) {
                        return false;
                    }
                }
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
