package com.studio49.magoosh1000word;

import android.os.Bundle;
import android.support.design.widget.FloatingActionButton;
import android.support.design.widget.Snackbar;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentPagerAdapter;
import android.support.v4.view.ViewPager;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ExpandableListView;
import android.widget.TextView;

import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class DetailsViewActivity extends AppCompatActivity {

    private SectionsPagerAdapter mSectionsPagerAdapter;

    private ViewPager mViewPager;

    static int position;
    int wordID;
    Gson gson;

    static List<WordModel> wordArrayList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details_view);

        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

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

        mSectionsPagerAdapter = new SectionsPagerAdapter(getSupportFragmentManager());

        // Set up the ViewPager with the sections adapter.
        mViewPager = (ViewPager) findViewById(R.id.container);
        mViewPager.setAdapter(mSectionsPagerAdapter);

        FloatingActionButton fab = (FloatingActionButton) findViewById(R.id.fab);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Snackbar.make(view, "Replace with your own action", Snackbar.LENGTH_LONG)
                        .setAction("Action", null).show();
            }
        });

    }

    private void prepareListData() {

        String wordData = Utils.readRawTextFile(this, R.raw.gre_word_list_with_syn_antyn);
        wordArrayList = Arrays.asList(gson.fromJson(wordData, WordModel[].class));
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_details_view, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.action_settings) {
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    /**
     * A placeholder fragment containing a simple view.
     */
    public static class PlaceholderFragment extends Fragment {

        private static final String ARG_SECTION_NUMBER = "section_number";

        TextView title;
        TextView meaning;
        TextView banglaMeaning;
        TextView counter;
        int position;
        
        ExpandableListAdapter listAdapter;
        ExpandableListView expListView;
        List<String> listDataHeader;
        HashMap<String, List<String>> listDataChild;

        public PlaceholderFragment() {
        }

        /**
         * Returns a new instance of this fragment for the given section
         * number.
         */
        public static PlaceholderFragment newInstance(int sectionNumber) {
            PlaceholderFragment fragment = new PlaceholderFragment();
            Bundle args = new Bundle();
            args.putInt(ARG_SECTION_NUMBER, sectionNumber);
            fragment.setArguments(args);
            fragment.position = DetailsViewActivity.position;
            return fragment;
        }

        @Override
        public View onCreateView(LayoutInflater inflater, ViewGroup container,
                                 Bundle savedInstanceState) {
            View rootView = inflater.inflate(R.layout.fragment_details_view, container, false);

            title = (TextView) rootView.findViewById(R.id.titleTxt);
            meaning = (TextView) rootView.findViewById(R.id.meaningTxt);
            banglaMeaning = (TextView) rootView.findViewById(R.id.banglaMeaningTxt);
            counter = (TextView) rootView.findViewById(R.id.counterTxt);

            expListView = (ExpandableListView) rootView.findViewById(R.id.lvExp);

            prepareExpListData(wordArrayList.get(position));


            title.setText(wordArrayList.get(position).getTitle());
            meaning.setText(wordArrayList.get(position).getMeaning());
            banglaMeaning.setText(wordArrayList.get(position).getBanglaMeaning());
            counter.setText(String.valueOf(position));


            listAdapter = new ExpandableListAdapter(getActivity(), listDataHeader, listDataChild);
            expListView.setAdapter(listAdapter);

            return rootView;
        }

        private void prepareExpListData(WordModel wordModel) {
            listDataHeader = new ArrayList<String>();
            listDataChild = new HashMap<String, List<String>>();

            listDataHeader.add("Sentence");
            listDataHeader.add("Mnemonic");
            listDataHeader.add("Gre-Synonyms");
            listDataHeader.add("Gre-Antonyms");
            listDataHeader.add("Sntonyms");

            // Adding child data
            List<String> sentenceList = new ArrayList<String>();
            for(int i=0; i<wordModel.getSentence().length;i++)
            {
                sentenceList.add(wordModel.getSentence()[i]);
            }

            List<String> mnemonicList = new ArrayList<String>();
            for(int i=0; i<wordModel.getMnemonic().length;i++)
            {
                mnemonicList.add(wordModel.getMnemonic()[i]);
            }

            List<String> greSynonymsList = new ArrayList<String>();
            for(int i=0; i<wordModel.getGreSynonyms().length;i++)
            {
                WordModel wordModel1 = WordListFragment.wordModelHashMap.get(wordModel.getGreSynonyms()[i].trim());
                greSynonymsList.add(wordModel.getGreSynonyms()[i] + " (" + wordModel1.getMeaning()+"; " + wordModel1.getBanglaMeaning()+")");
            }

            List<String> greAntonyms = new ArrayList<String>();
            for(int i=0; i<wordModel.getAntonyms().length;i++)
            {
                WordModel wordModel1 = WordListFragment.wordModelHashMap.get(wordModel.getAntonyms()[i].trim());
                greAntonyms.add(wordModel.getAntonyms()[i] + " (" + wordModel1.getMeaning()+"; " + wordModel1.getBanglaMeaning()+")");
            }

            List<String> synonymsList = new ArrayList<String>();
            for(int i=0; i<wordModel.getSynonyms().length;i++)
            {
                synonymsList.add(wordModel.getSynonyms()[i]);
            }

            listDataChild.put(listDataHeader.get(0), sentenceList); // Header, Child data
            listDataChild.put(listDataHeader.get(1), mnemonicList);
            listDataChild.put(listDataHeader.get(2), greSynonymsList);
            listDataChild.put(listDataHeader.get(3), greAntonyms);
            listDataChild.put(listDataHeader.get(4), synonymsList);
        }
    }

    /**
     * A {@link FragmentPagerAdapter} that returns a fragment corresponding to
     * one of the sections/tabs/pages.
     */
    public class SectionsPagerAdapter extends FragmentPagerAdapter {

        public SectionsPagerAdapter(FragmentManager fm) {
            super(fm);
        }

        @Override
        public Fragment getItem(int position) {
            // getItem is called to instantiate the fragment for the given page.
            // Return a PlaceholderFragment (defined as a static inner class below).
            return PlaceholderFragment.newInstance(position + 1);
        }

        @Override
        public int getCount() {
            // Show 3 total pages.
            return wordArrayList.size();
        }
    }
}
