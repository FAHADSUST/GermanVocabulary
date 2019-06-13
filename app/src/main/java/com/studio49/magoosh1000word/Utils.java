package com.studio49.magoosh1000word;

import android.content.Context;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public class Utils {

    public static String readRawTextFile(Context ctx, int resId)
    {
        InputStream inputStream = ctx.getResources().openRawResource(resId);

        InputStreamReader inputreader = new InputStreamReader(inputStream);
        BufferedReader buffreader = new BufferedReader(inputreader);
        String line;
        StringBuilder text = new StringBuilder();

        try {
            while (( line = buffreader.readLine()) != null) {
                text.append(line);
                text.append('\n');
            }
        } catch (IOException e) {
            return null;
        }
        return text.toString();
    }


    public static String readFileAsString(String filePath) {

        StringBuilder stringBuilder = new StringBuilder();
        String line;
        BufferedReader in = null;

        try {
            FileReader fileReader = new FileReader(new File(filePath));
            in = new BufferedReader(fileReader);
            while ((line = in.readLine()) != null) stringBuilder.append(line);



            in.close();
            fileReader.close();

            return stringBuilder.toString();

        } catch (FileNotFoundException e) {

        } catch (IOException e) {

        }catch (Exception e){}
        finally {

        }

        return "";
    }
}
