package com.studio49.magoosh1000word.db;


public class DbConfig {

    public static final String DB_NAME = "gre_word.db";
    public static final int DB_VERSION = 100;
    public static final String DB_PASSWORD = "suduitumi";
    public static final int MAX_DATA_INSERT = 400;


    public static final String[] SynoName = {"id", "wordID", "text"};
    public static final String[] SynoType = {"INTEGER", "INTEGER", "TEXT"};
    public static final String[] SynoProperty = {" PRIMARY KEY", "", "", ""};

    public static final String[] MneName = {"id", "wordID", "text"};
    public static final String[] MneNameInsert = { "wordID", "text"};
    public static final String[] MneType = {"INTEGER", "INTEGER", "TEXT"};
    public static final String[] MneProperty = {" PRIMARY KEY", "", "", ""};


    public static final String TABLE_SYNO = "Book";
    public static final String TABLE_MNE = "Mne";
    public static String[] TABLE_NAMES = {TABLE_SYNO, TABLE_MNE};
    public static String[][] TABLE_ITEM = {SynoName, MneName};
    public static String[][] TABLE_TYPE ={SynoType, MneType};
    public static String[][] TABLE_PROPERTY ={SynoProperty, MneProperty};

}
