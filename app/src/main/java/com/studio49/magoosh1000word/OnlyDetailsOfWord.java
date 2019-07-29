package com.studio49.magoosh1000word;

import android.content.DialogInterface;
import android.os.Build;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ExpandableListView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;
import com.studio49.magoosh1000word.db.DbConfig;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class OnlyDetailsOfWord extends AppCompatActivity {

    TextView title;
    TextView meaning;
    TextView banglaMeaning;
    TextView counter;
    Button pronounceBtn;
    int position;

    ExpandableListAdapter listAdapter;
    ExpandableListView expListView;
    List<String> listDataHeader;
    HashMap<String, List<String>> listDataChild;

    int wordID;
    Gson gson;

    static List<WordModel> wordArrayList = new ArrayList<>();

    TextToSpeech t1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_only_details_of_word);

        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeButtonEnabled(true);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.colorPrimary, this.getTheme()));
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.colorPrimary));
        }

        gson = new Gson();


        position = getIntent().getIntExtra("position", -1);
        wordID = getIntent().getIntExtra("wordID", -1);

        prepareListData();

        for(int i=0; i<wordArrayList.size();i++)
        {
            if(wordID == wordArrayList.get(i).getWordID())
            {
                position = i;
            }
        }


        title = (TextView) findViewById(R.id.titleTxt);
        meaning = (TextView) findViewById(R.id.meaningTxt);
        banglaMeaning = (TextView) findViewById(R.id.banglaMeaningTxt);
        counter = (TextView) findViewById(R.id.counterTxt);
        pronounceBtn = (Button) findViewById(R.id.pronounceBtn);
        t1=new TextToSpeech(getApplicationContext(), new TextToSpeech.OnInitListener() {
            @Override
            public void onInit(int status) {
                if(status != TextToSpeech.ERROR) {
                    t1.setLanguage(Locale.US);
                }
            }
        });

        expListView = (ExpandableListView) findViewById(R.id.lvExp);

        prepareExpListData(wordArrayList.get(position));


        title.setText(wordArrayList.get(position).getTitle());
        meaning.setText(wordArrayList.get(position).getMeaning());
        banglaMeaning.setText(wordArrayList.get(position).getBanglaMeaning());
        counter.setText(String.valueOf(position));


        listAdapter = new ExpandableListAdapter(this, listDataHeader, listDataChild);
        expListView.setAdapter(listAdapter);


        expListView.expandGroup(0);
        expListView.expandGroup(1);
        expListView.expandGroup(2);

        pronounceBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                t1.speak(title.getText().toString().split(" ")[0].trim(), TextToSpeech.QUEUE_FLUSH, null);
            }
        });

        expListView.setOnChildClickListener(new ExpandableListView.OnChildClickListener() {
            @Override
            public boolean onChildClick(ExpandableListView parent, View v, int groupPosition, int childPosition, long id) {

                if(groupPosition == 1 || groupPosition == 2)
                {
                    String wordString = listDataChild.get(listDataHeader.get(groupPosition)).get(childPosition);

                    String word = wordString.split(" ")[0].trim();

                    if(WordListFragment.wordModelHashMap.containsKey(word))
                    {
                        WordModel wordModel = WordListFragment.wordModelHashMap.get(word);

                        showMneMonicAndSynonyms(word, wordModel);
                    }
                }

                return false;
            }
        });
    }

    private void showMneMonicAndSynonyms(String word, WordModel wordModel) {

        String msg = "";

        ArrayList<HashMap<String, String>> resMapList = NavigationActivity.sqliteDb.selectColumns(DbConfig.TABLE_MNE, DbConfig.MneName, " Where wordID = " + wordModel.getWordID() , "", "");

        if(resMapList!=null && resMapList.size()>0 && resMapList.get(0).get("text") != null && !resMapList.get(0).get("text").isEmpty())
        {
            msg += "1. " +resMapList.get(0).get("text") + "\n";

            if(resMapList!=null && resMapList.size()>1 && resMapList.get(1).get("text") != null && !resMapList.get(1).get("text").isEmpty())
            {
                msg += "2. " +mnemonicList.add(resMapList.get(1).get("text")) + "\n";
            }
        }

        if(wordModel.getMnemonic() != null) {
            int size =  (wordModel.getMnemonic().length>3)? 3: wordModel.getMnemonic().length;
            for (int i = 0; i <size; i++) {
                msg += (i+1) + ". " +wordModel.getMnemonic()[i].replaceAll("Powered by Mnemonic Dictionary", "") + "\n";
            }
        }



        if(wordModel.getGreSynonyms() != null) {

            msg += " \n\n Synonyms\n";
            for (int i = 0; i < wordModel.getGreSynonyms().length; i++) {
                msg += wordModel.getGreSynonyms()[i].split(" ")[0] + ", ";
            }
        }



        if(wordModel.getAntonyms() != null) {
            msg += " \n\n Antonyms\n";

            for (int i = 0; i < wordModel.getAntonyms().length; i++) {
                msg += wordModel.getAntonyms()[i].split(" ")[0] + ", ";
            }
        }

        LayoutInflater inflater = this.getLayoutInflater();
        View layout = inflater.inflate(R.layout.alert_text_view, null);
        TextView textView = (TextView) layout.findViewById(R.id.textView);
        textView.setText(msg + "\n\n" + String.valueOf(wordModel.getLevel()));
        AlertDialog dlg = new AlertDialog.Builder(this)
                .setView(layout)
                .setTitle(word)
                .setCancelable(false)
                .setPositiveButton("Ok", new DialogInterface.OnClickListener() {

                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // TODO Auto-generated method stub
                    }
                }).create();
        dlg.show();

    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_details_view, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        switch (id){
            case R.id.action_mnem:
                Toast.makeText(getApplicationContext(),"Mne",Toast.LENGTH_LONG).show();
                addMnemonic();
                return true;
            case R.id.action_meaning:
                Toast.makeText(getApplicationContext(),"Item 2 Selected",Toast.LENGTH_LONG).show();
                return true;
            case R.id.action_hard:
                Toast.makeText(getApplicationContext(),"Add to hard",Toast.LENGTH_LONG).show();
                NavigationActivity.sqliteDb.insertRecordIntoTable(DbConfig.TABLE_HARD, DbConfig.HardName, "("+wordID+" , 2)");
                return true;
            case R.id.action_need_revision:
                Toast.makeText(getApplicationContext(),"Need Revised",Toast.LENGTH_LONG).show();
                NavigationActivity.sqliteDb.insertRecordIntoTable(DbConfig.TABLE_HARD, DbConfig.HardName, "("+wordID+" , 3)");
                return true;
            case R.id.action_final:
                Toast.makeText(getApplicationContext(),"Final",Toast.LENGTH_LONG).show();
                NavigationActivity.sqliteDb.insertRecordIntoTable(DbConfig.TABLE_HARD, DbConfig.HardName, "("+wordID+" , 4)");
                return true;
            case R.id.action_remove:
                Toast.makeText(getApplicationContext(),"Final",Toast.LENGTH_LONG).show();
                NavigationActivity.sqliteDb.insertRecordIntoTable(DbConfig.TABLE_HARD, DbConfig.HardName, "("+wordID+" , 0)");
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    private void addMnemonic() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(OnlyDetailsOfWord.this);
        alertDialog.setMessage("Add Mnemonic");

        final EditText input = new EditText(OnlyDetailsOfWord.this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT);
        input.setLayoutParams(lp);
        alertDialog.setView(input);

        alertDialog.setPositiveButton("YES",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog,int which) {
                        String a = input.getText().toString();
                        if(!a.isEmpty()) {
                            NavigationActivity.sqliteDb.insertRecordIntoTable(DbConfig.TABLE_MNE, DbConfig.MneNameInsert, "("+wordID+" , '"+a +"')");
                        }
                    }
                });
        alertDialog.setNegativeButton("NO",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {

                    }
                });

        alertDialog.show();
    }

    private void prepareListData() {

        //String wordData = Utils.readRawTextFile(this, R.raw.gre_word_list_with_syn_antyn);
        //wordArrayList = Arrays.asList(gson.fromJson(wordData, WordModel[].class));

        wordArrayList = WordListFragment.wordArrayList;
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    List<String> mnemonicList = new ArrayList<String>();

    private void prepareExpListData(WordModel wordModel) {
        listDataHeader = new ArrayList<String>();
        listDataChild = new HashMap<String, List<String>>();

        listDataHeader.add("Mnemonic");
        listDataHeader.add("Gre-Synonyms");
        listDataHeader.add("Gre-Antonyms");
        listDataHeader.add("Sntonyms");
        listDataHeader.add("Sentence");
        listDataHeader.add("Mne");


        // Adding child data
        List<String> sentenceList = new ArrayList<String>();

        if(wordModel.getSentence() != null) {
            for (int i = 0; i < wordModel.getSentence().length; i++) {
                sentenceList.add(wordModel.getSentence()[i]);
            }
        }

        ArrayList<HashMap<String, String>> resMapList = NavigationActivity.sqliteDb.selectColumns(DbConfig.TABLE_MNE, DbConfig.MneName, " Where wordID = " + wordID , "", "");

        if(resMapList!=null && resMapList.size()>0 && resMapList.get(0).get("text") != null && !resMapList.get(0).get("text").isEmpty())
        {
            mnemonicList.add(resMapList.get(0).get("text"));

            if(resMapList!=null && resMapList.size()>1 && resMapList.get(1).get("text") != null && !resMapList.get(1).get("text").isEmpty())
            {
                mnemonicList.add(resMapList.get(1).get("text"));
            }
        }

        if(wordModel.getMnemonic() != null) {
            int size =  (wordModel.getMnemonic().length>3)? 3: wordModel.getMnemonic().length;
            for (int i = 0; i <size; i++) {
                mnemonicList.add(wordModel.getMnemonic()[i].replaceAll("Powered by Mnemonic Dictionary", ""));
            }
        }

        List<String> greSynonymsList = new ArrayList<String>();

        if(wordModel.getGreSynonyms() != null) {
            for (int i = 0; i < wordModel.getGreSynonyms().length; i++) {
                WordModel wordModel1 = WordListFragment.wordModelHashMap.get(wordModel.getGreSynonyms()[i].trim());
                greSynonymsList.add(wordModel.getGreSynonyms()[i] + " (" + wordModel1.getMeaning()+"; " + wordModel1.getBanglaMeaning()+")");
            }
        }

        List<String> greAntonyms = new ArrayList<String>();

        if(wordModel.getAntonyms() != null) {
            for (int i = 0; i < wordModel.getAntonyms().length; i++) {
                WordModel wordModel1 = WordListFragment.wordModelHashMap.get(wordModel.getAntonyms()[i].trim());
                greAntonyms.add(wordModel.getAntonyms()[i] + " (" + wordModel1.getMeaning()+"; " + wordModel1.getBanglaMeaning()+")");
            }
        }

        List<String> synonymsList = new ArrayList<String>();

        if(wordModel.getSynonyms() != null) {
            for (int i = 0; i < wordModel.getSynonyms().length; i++) {
                synonymsList.add(wordModel.getSynonyms()[i]);
            }
        }


        List<String> mn2 = new ArrayList<String>();

        for(int i=0; i<resMapList.size(); i++)
        {
            if(resMapList!=null && resMapList.get(i).get("text") != null && !resMapList.get(i).get("text").isEmpty())
            {
                mn2.add(resMapList.get(i).get("text"));
            }
        }

        listDataChild.put(listDataHeader.get(0), mnemonicList);
        listDataChild.put(listDataHeader.get(1), greSynonymsList);
        listDataChild.put(listDataHeader.get(2), greAntonyms);
        listDataChild.put(listDataHeader.get(3), sentenceList); // Header, Child data
        listDataChild.put(listDataHeader.get(4), synonymsList);
        listDataChild.put(listDataHeader.get(5), mn2);
    }
}
