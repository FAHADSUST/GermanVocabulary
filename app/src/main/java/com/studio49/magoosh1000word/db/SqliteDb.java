package com.studio49.magoosh1000word.db;

import android.content.Context;
import android.database.Cursor;

import net.sqlcipher.database.SQLiteDatabase;
import net.sqlcipher.database.SQLiteDatabaseHook;
import net.sqlcipher.database.SQLiteOpenHelper;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Created by fahad_000 on 7/8/2015.
 */
public class SqliteDb extends SQLiteOpenHelper {

    SQLiteDatabase db;

    public SqliteDb(Context context) {
        super(context, DbConfig.DB_NAME, null, DbConfig.DB_VERSION, new SQLiteDatabaseHook() {
            @Override
            public void postKey(SQLiteDatabase database) {
                database.rawQuery("PRAGMA cipher_migrate", null).close();
            }

            @Override
            public void preKey(SQLiteDatabase database) {

            }
        });

    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        createTable(db, DbConfig.TABLE_NAMES, DbConfig.TABLE_ITEM, DbConfig.TABLE_TYPE, DbConfig.TABLE_PROPERTY);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int old_version, int current_version) {
        if (old_version >= current_version)
            return;
    }


    public void open(){

        if (db != null && db.isOpen()) return;
        db = this.getWritableDatabase(DbConfig.DB_PASSWORD);

    }

    public void close(){
        if (db == null || !db.isOpen()) return;
        db.close();

    }


    public void executeQuery(String query){
        if (db != null && db.isOpen()) db.execSQL(query);
    }

    public int getRowCount(String TableName, String keyValue, String whereCon){


        String selectQuery = "SELECT " + keyValue + " FROM " + TableName + " " + whereCon + "";
        Cursor cursor = null;
        try {
            if (db != null && db.isOpen()) {
                cursor = db.rawQuery(selectQuery, null);
                if (cursor.moveToFirst()) {
                    try {
                        int result = cursor.getInt(0);
                        return result;
                    } catch (Exception e) {
                        return 0;
                    }
                }
            }
        } catch (Exception exception) {

        } finally {
            if (cursor != null && !cursor.isClosed()) cursor.close();
        }


        return 0;
    }

    public void insertRecordIntoTable(String TableName, String key[] , String value ){

        String keyString = getArrayToSingleString(key, 2);
        String insertTableQuery = "INSERT OR REPLACE INTO " + TableName + " (" + keyString + ") VALUES " + value + "";
        if (db != null && db.isOpen()) db.execSQL(insertTableQuery);
    }

    public void insertRecordIntoTable(SQLiteDatabase db, String TableName, String key[] , String value ){

        String keyString = getArrayToSingleString(key, 2);
        String insertTableQuery = "INSERT OR REPLACE INTO " + TableName + " (" + keyString + ") VALUES " + value + "";
        if (db != null && db.isOpen()) db.execSQL(insertTableQuery);
    }

    public ArrayList<HashMap<String, String>> selectColumns(String TableName, String selectKeyArray[], String WhereCondition, String Distinct, String Ordering) {

        String selectKey = getArrayToSingleString(selectKeyArray,2);
        ArrayList<HashMap<String, String>> wordList = new ArrayList<HashMap<String, String>>();

        String selectQuery = "SELECT "+Distinct+" "+selectKey+" FROM "+TableName+" "+WhereCondition+" "+Ordering+"";
        Cursor cursor = null;

        try {
            if (db != null && db.isOpen()) {
                cursor = db.rawQuery(selectQuery, null);
                if (cursor.moveToFirst()) {
                    do {
                        HashMap<String, String> map = new HashMap<String, String>();
                        for (int i = 0; i < selectKeyArray.length; i++) {
                            map.put(selectKeyArray[i], cursor.getString(i));
                        }
                        wordList.add(map);
                    } while (cursor.moveToNext());
                }
            }
        } catch (Exception exception) {

        } finally {
            if (cursor != null && !cursor.isClosed()) cursor.close();
        }


        return wordList;
    }


    /*public WordModel selectBookByBookID(String TableName, int bookID, String Distinct, String Ordering) {



        String selectQuery = "SELECT * FROM "+TableName+" where bookId = "+bookID+" "+Ordering+"";
        Cursor cursor = null;

        try {
            if (db != null && db.isOpen()) {
                cursor = db.rawQuery(selectQuery, null);
                if (cursor.moveToFirst()) {
                    do {

                        WordModel wordModel = new WordModel(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getString(3),
                                cursor.getString(4), cursor.getInt(5), cursor.getString(6), cursor.getString(7), cursor.getString(8), cursor.getString(9), cursor.getString(10), cursor.getString(11), cursor.getString(12), cursor.getFloat(13), cursor.getInt(14), cursor.getInt(15), cursor.getString(16), cursor.getLong(17));
                        return wordModel;
                    } while (cursor.moveToNext());
                }
            }
        } catch (Exception exception) {

        } finally {
            if (cursor != null && !cursor.isClosed()) cursor.close();
        }


        return null;
    }*/

    /*public ArrayList<WordModel> selectColumnsOfBook(String TableName, String WhereCondition, String Distinct, String Ordering) {

        ArrayList<WordModel> radioItemArrayList = new ArrayList<WordModel>();

        String selectQuery = "SELECT * FROM "+TableName+" "+WhereCondition+" "+Ordering+"";
        Cursor cursor = null;

        try {
            if (db != null && db.isOpen()) {
                cursor = db.rawQuery(selectQuery, null);
                if (cursor.moveToFirst()) {
                    do {

                        WordModel bookItem = new WordModel(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getString(3),
                                cursor.getString(4), cursor.getInt(5), cursor.getString(6), cursor.getString(7), cursor.getString(8), cursor.getString(9), cursor.getString(10), cursor.getString(11), cursor.getString(12), cursor.getFloat(13), cursor.getInt(14), cursor.getInt(15), cursor.getString(16), cursor.getLong(17));
                        radioItemArrayList.add(bookItem);
                    } while (cursor.moveToNext());
                }
            }
        } catch (Exception exception) {

        } finally {
            if (cursor != null && !cursor.isClosed()) cursor.close();
        }


        return radioItemArrayList;
    }*/


    /*public ArrayList<WordModel> selectColumnsOfBook(SQLiteDatabase db, String TableName, String WhereCondition, String Distinct, String Ordering) {

        ArrayList<WordModel> radioItemArrayList = new ArrayList<WordModel>();

        String selectQuery = "SELECT * FROM "+TableName+" "+WhereCondition+" "+Ordering+"";
        Cursor cursor = null;

        try {
            if (db != null && db.isOpen()) {
                cursor = db.rawQuery(selectQuery, null);
                if (cursor.moveToFirst()) {
                    do {

                        WordModel bookItem = new WordModel(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getString(3),
                                cursor.getString(4), cursor.getInt(5), cursor.getString(6), cursor.getString(7), cursor.getString(8), cursor.getString(9), cursor.getString(10), cursor.getString(11), cursor.getString(12), cursor.getFloat(13), cursor.getInt(14), cursor.getInt(15), cursor.getString(16), cursor.getLong(17));
                        radioItemArrayList.add(bookItem);
                    } while (cursor.moveToNext());
                }
            }
        } catch (Exception exception) {

        } finally {
            if (cursor != null && !cursor.isClosed()) cursor.close();
        }


        return radioItemArrayList;
    }*/



    public ArrayList<HashMap<String, String>> selectColumnsWithDiffColumnName(String TableName, String selectKeyArray[], String returnKeyArray[] , String WhereCondition, String Distinct, String Ordering) {

        String selectKey = getArrayToSingleString(selectKeyArray,2);
        ArrayList<HashMap<String, String>> wordList = new ArrayList<HashMap<String, String>>();

        String selectQuery = "SELECT "+Distinct+" "+selectKey+" FROM "+TableName+" "+WhereCondition+" "+Ordering+"";
        Cursor cursor = null;


        try {
            if (db != null && db.isOpen()) {
                cursor = db.rawQuery(selectQuery, null);
                if (cursor.moveToFirst()) {
                    do {
                        HashMap<String, String> map = new HashMap<String, String>();
                        for (int i = 0; i < selectKeyArray.length; i++) {
                            map.put(returnKeyArray[i], cursor.getString(i));
                        }
                        wordList.add(map);
                    } while (cursor.moveToNext());
                }
            }
        } catch (Exception exception) {

        } finally {
            if (cursor != null && !cursor.isClosed()) cursor.close();
        }


        return wordList;
    }

    public int updateRecordIntoTable(String TableName, String key[], String value[], String WhereCondition){



        String updateSetKeyValue = convertUpdateKeyValueToString(key, value);
        String updatequery = "UPDATE " + TableName + " SET " + updateSetKeyValue + " " + WhereCondition;
        if (db != null && db.isOpen())
        {
            db.execSQL(updatequery);
            return 1;
        }
        else return 0;

    }

    public void deleteRecordFromTable(String TableName, String WhereCon){

        String deleteQuery = "DELETE FROM " + TableName + " " + WhereCon + "";
        if (db != null && db.isOpen()) db.execSQL(deleteQuery);

    }


    public void createTable(SQLiteDatabase db, String[] TableName, String[][] tableItem, String[][] tableType, String[][] tableProperty){

        String[] keyWithType = new String[TableName.length];
        for (int k = 0; k < TableName.length; k++) {
            for (int l = 0; l < tableItem[k].length; l++) {
                if (l != 0) {
                    keyWithType[k] = keyWithType[k] + ", " + tableItem[k][l] + " " + tableType[k][l] + tableProperty[k][l];
                } else {
                    keyWithType[k] = tableItem[k][l] + " " + tableType[k][l] + tableProperty[k][l];
                }
            }
        }
        for (int i = 0; i < TableName.length; i++) {
            String createTableQuery = "CREATE TABLE " + TableName[i] + " (" + keyWithType[i] + ")";
            if (db != null && db.isOpen()) db.execSQL(createTableQuery);
        }


    }

    public void deleteTables(String[] TableName){

        for (int i = 0; i < TableName.length; i++) {
            String dropTableQuery = "DROP TABLE IF EXISTS " + TableName[i];
            if (db != null && db.isOpen()) db.execSQL(dropTableQuery);
        }

    }

    public void clearTables(String TableName){

        SQLiteDatabase db = this.getReadableDatabase(DbConfig.DB_PASSWORD);
        String resultTableQuery = "DELETE From "+TableName;
        if (db != null && db.isOpen()) db.execSQL(resultTableQuery);

    }

    public Set<Integer>  allByTable(String TableName, String KeyValue){


        Set<Integer> resMap = new HashSet<>();
        String selectQuery = "SELECT id FROM " + TableName + " WHERE " + KeyValue + "";
        Cursor cursor = null;
        try {
            if (db != null && db.isOpen()) {
                cursor = db.rawQuery(selectQuery, null);
                if (cursor.moveToFirst()) {
                    do {

                        resMap.add(cursor.getInt(0));
                    } while (cursor.moveToNext());
                }
            }

            return resMap;

        } catch (Exception exception) {

        } finally {
            if (cursor != null && !cursor.isClosed()) cursor.close();
        }


        return resMap;

    }

    public int typeInTable(String TableName, String KeyValue){


        String selectQuery = "SELECT type FROM " + TableName + " WHERE " + KeyValue + "";
        Cursor cursor = null;
        try {
            if (db != null && db.isOpen()) {
                cursor = db.rawQuery(selectQuery, null);
                if (cursor.moveToFirst()) {
                    return cursor.getInt(0);
                }
            }

        } catch (Exception exception) {

        } finally {
            if (cursor != null && !cursor.isClosed()) cursor.close();
        }


        return 0;

    }

    public int existInTable(String TableName, String KeyValue){


        String selectQuery = "SELECT * FROM " + TableName + " WHERE " + KeyValue + "";
        Cursor cursor = null;
        try {
            if (db != null && db.isOpen()) {
                cursor = db.rawQuery(selectQuery, null);
                if (cursor.moveToFirst()) {
                    return 1;
                }
            }

        } catch (Exception exception) {

        } finally {
            if (cursor != null && !cursor.isClosed()) cursor.close();
        }


        return 0;

    }

    private String convertUpdateKeyValueToString(String[] key1, String[] value1) {
        // TODO Auto-generated method stub
        String temp="";
        for(int i=0;i<key1.length;i++){
            temp=temp+key1[i]+" = "+"'"+value1[i]+"'";
            if(i!=key1.length-1){
                temp=temp+", ";
            }
        }
        return temp;
    }

    public String getArrayToSingleString(String[] key1, int withCottetion) {
        // TODO Auto-generated method stub
        String key = "";
        if(withCottetion==1){
            for(int i=0;i<key1.length;i++){
                key1[i]=key1[i].replaceAll("'","''");
                if(i!=0){
                    key=key+", '"+key1[i]+"'";
                }else{
                    key="'"+key1[i]+"'";
                }
            }
        }else if(withCottetion==2){
            for(int i=0;i<key1.length;i++){
                if(i!=0){
                    key=key+", "+key1[i];
                }else{
                    key=key1[i];
                }
            }
        }
        return key;
    }


    /*public void insertBookItemList(List<WordModel> BookList)
    {
        if (BookList.size() > 0) {
            for (int i = 0; i < BookList.size(); i += DbConfig.MAX_DATA_INSERT) {
                if (i + DbConfig.MAX_DATA_INSERT <= BookList.size()) {
                    insertRecordIntoTable(DbConfig.TABLE_SYNO, DbConfig.SynoName, WordModel.getBunchInsertionIntoTableValue(BookList.subList(i, i + DbConfig.MAX_DATA_INSERT)));
                } else if (i < BookList.size()) {
                    insertRecordIntoTable(DbConfig.TABLE_SYNO, DbConfig.SynoName, WordModel.getBunchInsertionIntoTableValue(BookList.subList(i, BookList.size())));
                }
            }
        }
    }

    public void insertBookItemList(SQLiteDatabase db, List<WordModel> BookList)
    {
        if (BookList.size() > 0) {
            for (int i = 0; i < BookList.size(); i += DbConfig.MAX_DATA_INSERT) {
                if (i + DbConfig.MAX_DATA_INSERT <= BookList.size()) {
                    insertRecordIntoTable(db, DbConfig.TABLE_SYNO, DbConfig.SynoName, WordModel.getBunchInsertionIntoTableValue(BookList.subList(i, i + DbConfig.MAX_DATA_INSERT)));
                } else if (i < BookList.size()) {
                    insertRecordIntoTable(db, DbConfig.TABLE_SYNO, DbConfig.SynoName, WordModel.getBunchInsertionIntoTableValue(BookList.subList(i, BookList.size())));
                }
            }
        }
    }*/

    public int getIsFavouriteBook(int bookId) {


        String selectQuery = "SELECT favourite FROM "+DbConfig.TABLE_SYNO +" where bookId="+bookId;
        Cursor cursor = null;
        int favourite = 0 ;

        try {
            if (db != null && db.isOpen()) {
                cursor = db.rawQuery(selectQuery, null);
                if (cursor.moveToFirst()) {
                    do {

                        favourite = cursor.getInt(0);
                        break;
                    } while (cursor.moveToNext());
                }
            }
        } catch (Exception exception) {

        } finally {
            if (cursor != null && !cursor.isClosed()) cursor.close();
        }

        return favourite;
    }

    public List<String> selectDistictAuthorColumnsOfBook(String TableName, String WhereCondition, String Distinct, String Ordering) {

        List<String> radioItemArrayList = new ArrayList<String>();

        String selectQuery = "SELECT DISTINCT author FROM "+TableName+" "+WhereCondition+" "+Ordering+"";
        Cursor cursor = null;

        try {
            if (db != null && db.isOpen()) {
                cursor = db.rawQuery(selectQuery, null);
                if (cursor.moveToFirst()) {
                    do {

                        radioItemArrayList.add(cursor.getString(0));
                    } while (cursor.moveToNext());
                }
            }
        } catch (Exception exception) {

        } finally {
            if (cursor != null && !cursor.isClosed()) cursor.close();
        }


        return radioItemArrayList;
    }


    public void copyDirectory(File sourceLocation , File targetLocation)
            throws IOException {

        if (sourceLocation.isDirectory()) {
            if (!targetLocation.exists() && !targetLocation.mkdirs()) {
                throw new IOException("Cannot create dir " + targetLocation.getAbsolutePath());
            }

            String[] children = sourceLocation.list();
            for (int i=0; i<children.length; i++) {
                copyDirectory(new File(sourceLocation, children[i]),
                        new File(targetLocation, children[i]));
            }
        } else {

            // make sure the directory we plan to store the recording in exists
            File directory = targetLocation.getParentFile();
            if (directory != null && !directory.exists() && !directory.mkdirs()) {
                throw new IOException("Cannot create dir " + directory.getAbsolutePath());
            }

            InputStream in = new FileInputStream(sourceLocation);
            OutputStream out = new FileOutputStream(targetLocation);

            // Copy the bits from instream to outstream
            byte[] buf = new byte[1024];
            int len;
            while ((len = in.read(buf)) > 0) {
                out.write(buf, 0, len);
            }
            in.close();
            out.close();
        }
    }
}

