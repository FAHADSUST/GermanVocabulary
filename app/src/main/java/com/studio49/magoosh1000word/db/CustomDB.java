package com.studio49.magoosh1000word.db;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;

/**
 * Created by fahad_000 on 6/16/2017.
 */

public class CustomDB {

    private static final String APP_LIST_TAG = "AppListTag";
    static Gson gson = new Gson();
    private static final String SONG_LIST_TAG = "SongListTag";
    private static final String ALBUM_LIST_TAG = "AlbumListTag";
    private static final String VERSION_TAG = "version";
    private static final String MY_PREFS_NAME = "magoosh1000word";



    

    public static boolean putStringValueFromSharedPreference(String key, String value, Context context){
        if(context == null) return false;

        SharedPreferences.Editor editor = context.getSharedPreferences(MY_PREFS_NAME, context.MODE_PRIVATE).edit();
        editor.putString(key, value);
        editor.commit();

        return true;
    }

    public static String getStringValueFromSharedPreference(String key, Context context){
        SharedPreferences prefs = context.getSharedPreferences(MY_PREFS_NAME, context.MODE_PRIVATE);
        String value = prefs.getString(key, null);
        return value;
    }

    public static void removeStringValueFromSharedPreference(String key, Context context){
        SharedPreferences.Editor editor = context.getSharedPreferences(MY_PREFS_NAME, context.MODE_PRIVATE).edit();
        editor.remove(key);
        editor.apply();
    }

    public static String getVersion(Context context) {
        return getStringValueFromSharedPreference(VERSION_TAG, context);
    }

    public static void putVersion(String value, Context context) {
        if(context == null) return;
        putStringValueFromSharedPreference(VERSION_TAG, value, context);
    }
}
