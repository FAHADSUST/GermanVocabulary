/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.studio49.magoosh1000word;

/**
 *
 * @author fahad_000
 */
public class WordModel {

    int wordID;
    String title;
    String meaning;
    String banglaMeaning;
    String[] sentence;
    String[] mnemonic;
    String genres;
    String[] synonyms;
    String[] antonyms;
    String[] greSynonyms;
    int fav;
    int level;

    public WordModel() {
    }

    public WordModel(int wordID, String title, String meaning, String banglaMeaning, String[] sentence, String[] mnemonic, String genres, String[] synonyms, String[] antonyms, String[] greSynonyms) {
        this.wordID = wordID;
        this.title = title;
        this.meaning = meaning;
        this.banglaMeaning = banglaMeaning;
        this.sentence = sentence;
        this.mnemonic = mnemonic;
        this.genres = genres;
        this.synonyms = synonyms;
        this.antonyms = antonyms;
        this.greSynonyms = greSynonyms;
    }

    public int getWordID() {
        return wordID;
    }

    public void setWordID(int wordID) {
        this.wordID = wordID;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMeaning() {
        return meaning;
    }

    public void setMeaning(String meaning) {
        this.meaning = meaning;
    }

    public String getBanglaMeaning() {
        return banglaMeaning;
    }

    public void setBanglaMeaning(String banglaMeaning) {
        this.banglaMeaning = banglaMeaning;
    }

    public String[] getSentence() {
        return sentence;
    }

    public void setSentence(String[] sentence) {
        this.sentence = sentence;
    }

    public String[] getMnemonic() {
        return mnemonic;
    }

    public void setMnemonic(String[] mnemonic) {
        this.mnemonic = mnemonic;
    }

    public String getGenres() {
        return genres;
    }

    public void setGenres(String genres) {
        this.genres = genres;
    }

    public String[] getSynonyms() {
        return synonyms;
    }

    public void setSynonyms(String[] synonyms) {
        this.synonyms = synonyms;
    }

    public String[] getAntonyms() {
        return antonyms;
    }

    public void setAntonyms(String[] antonyms) {
        this.antonyms = antonyms;
    }

    public String[] getGreSynonyms() {
        return greSynonyms;
    }

    public void setGreSynonyms(String[] greSynonyms) {
        this.greSynonyms = greSynonyms;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }
}
