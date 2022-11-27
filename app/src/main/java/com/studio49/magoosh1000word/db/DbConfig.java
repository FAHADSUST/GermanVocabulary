package com.studio49.magoosh1000word.db;


public class DbConfig {

    public static final String DB_NAME = "german_word.db";
    public static final int DB_VERSION = 100;
    public static final String DB_PASSWORD = "suduitumi";
    public static final int MAX_DATA_INSERT = 400;


    public static final String[] SynoName = {"id", "wordID", "text"};
    public static final String[] SynoType = {"INTEGER", "INTEGER", "TEXT"};
    public static final String[] SynoProperty = {" PRIMARY KEY", "", ""};

    public static final String[] MneName = {"id", "wordID", "text"};
    public static final String[] MneNameInsert = { "wordID", "text"};
    public static final String[] MneType = {"INTEGER", "INTEGER", "TEXT"};
    public static final String[] MneProperty = {" PRIMARY KEY", "", ""};

    public static final String[] HardName = {"id", "type"};
    public static final String[] HardType = {"INTEGER", "INTEGER"};
    public static final String[] HARDProperty = {" PRIMARY KEY", ""};


    public static final String TABLE_SYNO = "Book";
    public static final String TABLE_MNE = "Mne";
    public static final String TABLE_HARD = "Hard";
    public static String[] TABLE_NAMES = {TABLE_SYNO, TABLE_MNE, TABLE_HARD};
    public static String[][] TABLE_ITEM = {SynoName, MneName, HardName};
    public static String[][] TABLE_TYPE ={SynoType, MneType, HardType};
    public static String[][] TABLE_PROPERTY ={SynoProperty, MneProperty, HARDProperty};

}
