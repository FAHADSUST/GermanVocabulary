package com.studio49.magoosh1000word;

import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.view.MenuItemCompat;
import android.support.v7.widget.SearchView;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.Toast;

import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.GZIPInputStream;


public class WordListFragment extends Fragment implements SearchView.OnQueryTextListener {
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public String[] genreList = {"wordModel", "Bhoot_Stories-Asian_FM"};

    HashMap<String, ArrayList<WordModel>> allWordModelMap = new HashMap<>();

    public WordListAdapter listAdapter;
    ListView expListView;
    public static ArrayList<WordModel> wordArrayList;
    public static ArrayList<WordModel> barronWordDataList;
    public static HashMap<String, WordModel> wordModelHashMap;

    Gson gson;

    //SwipeRefreshLayout mSwipeRefreshLayout;


    public WordListFragment() {

    }

    // TODO: Rename and change types and number of parameters
    public static WordListFragment newInstance(String param1, String param2) {
        WordListFragment fragment = new WordListFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View rootView = inflater.inflate(R.layout.fragment_year_month_list, container, false);

        //mSwipeRefreshLayout = (SwipeRefreshLayout) rootView.findViewById(R.id.activity_main_swipe_refresh_layout);
        //mSwipeRefreshLayout.setColorSchemeResources(R.color.orange, R.color.green, R.color.blue);

        expListView = (ListView) rootView.findViewById(R.id.lvExp);

        gson = new Gson();
        wordModelHashMap = new HashMap<>();

        prepareListData();

        listAdapter = new WordListAdapter(getActivity(), wordArrayList, barronWordDataList);

        // setting list adapter
        expListView.setAdapter(listAdapter);



        expListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {

            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long l) {
                Intent intent = new Intent(getActivity(), OnlyDetailsOfWord.class);
                intent.putExtra("position", position);
                intent.putExtra("wordID", wordArrayList.get(position).getWordID());
                getActivity().startActivity(intent);
            }
        });


        return rootView;
    }


    private void prepareListData() {

        String wordData = Utils.readRawTextFile(getActivity(), R.raw.gre_word_list_with_syn_antyn);
        wordArrayList = new ArrayList<>(Arrays.asList(gson.fromJson(wordData, WordModel[].class)));

        Collections.sort(wordArrayList, new Comparator<WordModel>() {
            @Override
            public int compare(WordModel o, WordModel t1) {
                return (int) (o.getTitle().compareTo(t1.getTitle()));
            }
        });

        ArrayList<WordModel> wordModelArrayListDup = new ArrayList<>();
        for(int i=0; i<wordArrayList.size(); i++)
        {
            String[] wordName =  wordArrayList.get(i).getTitle().split(" ");

            if(wordModelHashMap.get(wordName[0].trim()) == null)
            {
                wordModelArrayListDup.add(wordArrayList.get(i));
            }

            wordModelHashMap.put(wordName[0].trim(), wordArrayList.get(i));
        }

        ArrayList<String> basicLineList = Utils.readRawTextFileInString(getActivity(), R.raw.basic_mag);

        Set<String> dupDel  = new HashSet<>();

        for(int i=0;i<basicLineList.size();i++)
        {
            if(basicLineList.get(i).length()>0 && basicLineList.get(i).contains(":"))
            {
                String word = basicLineList.get(i).split(":")[0].trim();
                word = word.split(" ")[0].trim();

                if(WordListFragment.wordModelHashMap.containsKey(word) && !dupDel.contains(word))
                {
                    WordListFragment.wordModelHashMap.get(word).setLevel(1);
                    dupDel.add(word);
                }
            }
        }

        ArrayList<String> advanceLineList = Utils.readRawTextFileInString(getActivity(), R.raw.advance_mag);

        for(int i=0;i<advanceLineList.size();i++)
        {
            if(advanceLineList.get(i).length()>0 && advanceLineList.get(i).contains(":"))
            {
                String word = advanceLineList.get(i).split(":")[0].trim();
                word = word.split(" ")[0].trim();

                if(WordListFragment.wordModelHashMap.containsKey(word) && !dupDel.contains(word))
                {
                    WordListFragment.wordModelHashMap.get(word).setLevel(2);
                    dupDel.add(word);
                }
            }
        }

        wordArrayList.clear();
        wordArrayList = wordModelArrayListDup;


        String barronData = Utils.readRawTextFile(getActivity(), R.raw.barron_333);
        barronWordDataList = new ArrayList<>(Arrays.asList(gson.fromJson(barronData, WordModel[].class)));

        for(int i=0; i<barronWordDataList.size(); i++)
        {
            barronWordDataList.get(i).setWordID(3000+barronWordDataList.get(i).getWordID());

            WordModel barronWord = wordModelHashMap.get(barronWordDataList.get(i).getTitle().trim());
            if(barronWord != null)
            {
                barronWord.setMeaning(barronWordDataList.get(i).getMeaning() + "; " +barronWord.getMeaning());
                barronWord.setBanglaMeaning(barronWordDataList.get(i).getBanglaMeaning() + "; " +barronWord.getBanglaMeaning());

                String[] newMnemonic = new String[barronWord.getMnemonic().length + 1];
                for(int j=0; j<newMnemonic.length; j++)
                {
                    if(j==0){
                        newMnemonic[j] = barronWordDataList.get(i).getMnemonic()[0];
                    }else{
                        newMnemonic[j] = barronWord.getMnemonic()[j-1];
                    }
                }
                barronWord.setMnemonic(newMnemonic);
                barronWord.setGenres("Barrons");
            }
        }

    }

    public void filterByCategory(String title) {
        String title2 = title.replaceAll(" ", "_");

        wordArrayList = allWordModelMap.get(title2);

        if(wordArrayList!= null && wordArrayList.size() > 0) {
            listAdapter.setWordModel(wordArrayList);
            listAdapter.notifyDataSetChanged();
        }else{
            Toast.makeText(getActivity(), title+ " coming soon", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();


    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        // What i have added is this
        setHasOptionsMenu(true);
    }

    @Override
    public void onCreateOptionsMenu (Menu menu, MenuInflater inflater) {

        inflater.inflate(R.menu.fragment_search, menu); // removed to not double the menu items
        MenuItem item = menu.findItem(R.id.action_search);
        if(((NavigationActivity) getActivity()) != null)
        {
            SearchView sv = new SearchView(((NavigationActivity) getActivity()).getSupportActionBar().getThemedContext());
            MenuItemCompat.setShowAsAction(item, MenuItemCompat.SHOW_AS_ACTION_COLLAPSE_ACTION_VIEW | MenuItemCompat.SHOW_AS_ACTION_IF_ROOM);
            MenuItemCompat.setActionView(item, sv);
            sv.setOnQueryTextListener(this);
            sv.setIconifiedByDefault(false);
            sv.setOnSearchClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Log.e("tagfahad", "Clicked: ");
                }
            });

            MenuItemCompat.setOnActionExpandListener(item, new MenuItemCompat.OnActionExpandListener() {
                @Override
                public boolean onMenuItemActionCollapse(MenuItem item) {
                    return true;  // Return true to collapse action view
                }

                @Override
                public boolean onMenuItemActionExpand(MenuItem item) {
                    return true;  // Return true to expand action view
                }
            });
        }
        super.onCreateOptionsMenu(menu,inflater);
    }

    @Override
    public boolean onQueryTextSubmit(String query) {
        Log.e("tagfahad", "Submitted: "+query);
        return true;
    }

    public static String searchText = "";
    @Override
    public boolean onQueryTextChange(String newText) {
        searchText = newText;
        listAdapter.filter(newText);
        return false;
    }

    public static String decode(String base64Encoded) throws IOException {

        byte[]  compressed = Base64.decode(base64Encoded, Base64.DEFAULT);
        ByteArrayInputStream bis = new ByteArrayInputStream(compressed);
        GZIPInputStream gis = new GZIPInputStream(bis);
        BufferedReader br = new BufferedReader(new InputStreamReader(gis, "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while((line = br.readLine()) != null) {
            sb.append(line);
        }
        br.close();
        gis.close();
        bis.close();
        return sb.toString();
    }

}
