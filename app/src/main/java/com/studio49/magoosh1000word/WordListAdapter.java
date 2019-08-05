package com.studio49.magoosh1000word;


import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.studio49.magoosh1000word.db.DbConfig;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class WordListAdapter extends BaseAdapter {

	private Context context;
	private ArrayList<WordModel> wordModel = null;
	private ArrayList<WordModel> barronsWord = null;
	private static List<WordModel> wordModel2  = null;

	static ArrayList<WordModel> wordModel3 = new ArrayList<WordModel>();
	ArrayList<CompareObject> SuggestionListAfterFilter = new ArrayList<CompareObject>();

	LayoutInflater mInflater;

	public WordListAdapter(Context context, ArrayList<WordModel> wordModel, ArrayList<WordModel> barronsWord){

		this.wordModel = wordModel;
		this.barronsWord = barronsWord;
		this.wordModel2 = new ArrayList<WordModel>(wordModel);
		this.wordModel3 = new ArrayList<WordModel>(wordModel);

		this.context = context;
	}

	@Override
	public int getCount() {
		return wordModel.size();
	}

	@Override
	public Object getItem(int position) {		
		return wordModel.get(position);
	}

	@Override
	public long getItemId(int position) {
		return position;
	}

	@Override
	public View getView(int position, View convertView, ViewGroup parent) {
		if (convertView == null) {
            mInflater = (LayoutInflater)
                    context.getSystemService(Activity.LAYOUT_INFLATER_SERVICE);
            convertView = mInflater.inflate(R.layout.one_page_song_item, null);
        }

		final PakHolder pakHolder = new PakHolder(convertView);

		pakHolder.position = position;
		pakHolder.title = (TextView) convertView.findViewById(R.id.titleTxt);
		pakHolder.meaning = (TextView) convertView.findViewById(R.id.meaningTxt);
		pakHolder.banglaMeaning = (TextView) convertView.findViewById(R.id.banglaMeaningTxt);
		pakHolder.counter = (TextView) convertView.findViewById(R.id.counterTxt);
		pakHolder.level = (TextView) convertView.findViewById(R.id.counterTxt2);



		pakHolder.title.setText(wordModel.get(position).getTitle());
		pakHolder.meaning.setText(wordModel.get(position).getMeaning());
		pakHolder.banglaMeaning.setText(wordModel.get(position).getBanglaMeaning());
		pakHolder.counter.setText(String.valueOf(position));
		pakHolder.level.setText(String.valueOf(wordModel.get(position).getLevel()) + ", ");


		if (!SuggestionListAfterFilter.isEmpty()) {
			String PakTitle = wordModel.get(position).getTitle();


			SpannableStringBuilder sb = new SpannableStringBuilder(PakTitle);
			String searchTextView = "";

			if(WordListFragment.searchText.length() > 0)
			{
				if(WordListFragment.searchText.charAt(0)=='(' || WordListFragment.searchText.charAt(0)==')' || WordListFragment.searchText.charAt(0)=='[' || WordListFragment.searchText.charAt(0)==']')
				{
					searchTextView = "\\"+WordListFragment.searchText;
				}else{
					searchTextView = WordListFragment.searchText;
				}
			}
			Pattern p = Pattern.compile(searchTextView, Pattern.CASE_INSENSITIVE);
			Matcher m = p.matcher(PakTitle);
			while (m.find()){

				sb.setSpan(new ForegroundColorSpan(Color.rgb(173, 20, 58)), m.start(), m.end(), Spannable.SPAN_INCLUSIVE_INCLUSIVE);
			}


			pakHolder.title.setText(sb);
		} else {
			pakHolder.title.setText(wordModel.get(position).getTitle());
		}

		int type = NavigationActivity.sqliteDb.typeInTable(DbConfig.TABLE_HARD, " id = " + wordModel.get(position).getWordID());
		if(wordModel.get(position).getGenres()!= null && wordModel.get(position).getGenres().equals("Barrons")) {
			convertView.setBackgroundColor(Color.GRAY);
		}else{
			if(type == 4)
			{
				convertView.setBackgroundColor(Color.CYAN);
			}else if(type == 3)
			{
				convertView.setBackgroundColor(Color.GREEN);
			}
			else if(type==2) {
				convertView.setBackgroundColor(Color.YELLOW);
			}else{
				convertView.setBackgroundColor(Color.WHITE);
			}
		}

		return convertView;
	}

	public void filterByCategory(String title) {
		title = title.replaceAll(" ", "_");

	}

	public static class PakHolder {
		TextView title;
		TextView meaning;
		TextView banglaMeaning;
		TextView counter;
		TextView level;
		int position;


		View rowView;
		boolean isDownloading;

		public PakHolder(View rowView) {
			this.rowView = rowView;
		}

		public void setIsDownloading(boolean isDownload) {
			isDownloading = isDownload;
		}

		public boolean getIsDownloading() {
			return isDownloading;
		}
	}

	public void setWordModel(List<WordModel> wordModel)
	{
		this.wordModel = new ArrayList<WordModel>(wordModel);
		wordModel2 = new ArrayList<WordModel>(wordModel);
		wordModel3 = new ArrayList<WordModel>(wordModel);
	}

	public void sortByID() {

		Collections.sort(wordModel, new Comparator<WordModel>() {
			@Override
			public int compare(WordModel o, WordModel t1) {
				return (int) (o.getWordID()-t1.getWordID());
			}
		});

		notifyDataSetChanged();
	}

	public void filterOnlyBarrons() {
		wordModel.clear();
		for (WordModel wp : barronsWord) {
			wordModel.add(wp);
		}

		Collections.sort(wordModel, new Comparator<WordModel>() {
			@Override
			public int compare(WordModel o, WordModel t1) {
				return (int) (o.getTitle().compareTo(t1.getTitle()));
			}
		});

		notifyDataSetChanged();
	}

	public void sortAsc() {
		wordModel.clear();
		for (WordModel wp : wordModel2) {
			wordModel.add(wp);
		}

		Collections.sort(wordModel, new Comparator<WordModel>() {
			@Override
			public int compare(WordModel o, WordModel t1) {
				return (int) (o.getTitle().compareTo(t1.getTitle()));
			}
		});

		notifyDataSetChanged();
	}

	public void sortDesc() {

		wordModel.clear();
		for (WordModel wp : wordModel2) {
			wordModel.add(wp);
		}

		Collections.sort(wordModel, new Comparator<WordModel>() {
			@Override
			public int compare(WordModel o, WordModel t1) {
				return (int) (t1.getTitle().compareTo(o.getTitle()));
			}
		});

		notifyDataSetChanged();
	}

	public void filterByBarrons() {

		wordModel.clear();
		for (WordModel wp : wordModel2) {
			if (wp.getGenres().equals("Barrons")) {
				wordModel.add(wp);
			}
		}

		notifyDataSetChanged();
	}

	public void filterByMagoosh() {

		wordModel.clear();
		for (WordModel wp : wordModel2) {
			if (!wp.getGenres().equals("Barrons")) {
				wordModel.add(wp);
			}
		}

		notifyDataSetChanged();
	}

	public void filterByMagooshBasic() {

		ArrayList<String> lineList = Utils.readRawTextFileInString(context, R.raw.basic_mag);
		wordModel.clear();

		Set<String> dupDel  = new HashSet<>();

		for(int i=0;i<lineList.size();i++)
		{
			if(lineList.get(i).length()>0 && lineList.get(i).contains(":"))
			{
				String word = lineList.get(i).split(":")[0].trim();
				word = word.split(" ")[0].trim();

				if(WordListFragment.wordModelHashMap.containsKey(word) && !dupDel.contains(word))
				{
					wordModel.add(WordListFragment.wordModelHashMap.get(word));
					dupDel.add(word);
				}
			}
		}

		notifyDataSetChanged();
	}


	public void searchByMeaning(String charText) {
		SuggestionListAfterFilter.clear();

		charText = charText.toLowerCase(Locale.getDefault());
		wordModel.clear();
		if (charText.length() == 0) {
			wordModel.addAll(wordModel2);
		} else {
			for (WordModel wp : wordModel2) {

				String data = wp.getMeaning().toLowerCase(Locale.getDefault());

				if (data.contains(charText)) {

					wordModel.add(wp);

				}

			}

			Collections.sort(wordModel, new Comparator<WordModel>() {
				@Override
				public int compare(WordModel o, WordModel t1) {
					return (int) (o.getTitle().compareTo(t1.getTitle()));
				}
			});

		}

		notifyDataSetChanged();
	}

	public void filterByMagooshAdvanceAndBasic() {


		ArrayList<String> basicLineList = Utils.readRawTextFileInString(context, R.raw.basic_mag);
		wordModel.clear();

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
					wordModel.add(WordListFragment.wordModelHashMap.get(word));
					dupDel.add(word);
				}
			}
		}

		ArrayList<String> advanceLineList = Utils.readRawTextFileInString(context, R.raw.advance_mag);

		for(int i=0;i<advanceLineList.size();i++)
		{
			if(advanceLineList.get(i).length()>0 && advanceLineList.get(i).contains(":"))
			{
				String word = advanceLineList.get(i).split(":")[0].trim();
				word = word.split(" ")[0].trim();

				if(WordListFragment.wordModelHashMap.containsKey(word) && !dupDel.contains(word))
				{
					WordListFragment.wordModelHashMap.get(word).setLevel(2);
					wordModel.add(WordListFragment.wordModelHashMap.get(word));
					dupDel.add(word);
				}
			}
		}

		Collections.sort(wordModel, new Comparator<WordModel>() {
			@Override
			public int compare(WordModel o, WordModel t1) {
				return (int) (o.getTitle().compareTo(t1.getTitle()));
			}
		});

		notifyDataSetChanged();
	}


	public void filterByHardAnd(String a) {


		if(a.length()<2 && Utils.checkInt(a) == -1) return;

		int type = Utils.checkInt(a)/10;
		int level = Utils.checkInt(a)%10;

		String whereCond = "";
		if(level == 1 || level ==2 || level==3)
		{
			whereCond = " type = " + level;;
		}

		Set<Integer>  idSets = NavigationActivity.sqliteDb.allByTable(DbConfig.TABLE_HARD, whereCond);

		Set<String> dupDel  = new HashSet<>();

		wordModel.clear();
		//Enter Type(1=ALL, 2=Basic, 3=Advance, 4=common)

		if(type == 1 || type == 2) {


			ArrayList<String> basicLineList = Utils.readRawTextFileInString(context, R.raw.basic_mag);

			for (int i = 0; i < basicLineList.size(); i++) {

				if (basicLineList.get(i).length() > 0 && basicLineList.get(i).contains(":")) {
					String word = basicLineList.get(i).split(":")[0].trim();
					word = word.split(" ")[0].trim();

					if (WordListFragment.wordModelHashMap.containsKey(word) && !dupDel.contains(word) && idSets.contains(WordListFragment.wordModelHashMap.get(word).getWordID())) {
						WordListFragment.wordModelHashMap.get(word).setLevel(1);
						wordModel.add(WordListFragment.wordModelHashMap.get(word));
						dupDel.add(word);
					}
				}
			}
		}

		if(type == 1 || type == 3) {

			ArrayList<String> advanceLineList = Utils.readRawTextFileInString(context, R.raw.advance_mag);

			for (int i = 0; i < advanceLineList.size(); i++) {
				if (advanceLineList.get(i).length() > 0 && advanceLineList.get(i).contains(":")) {
					String word = advanceLineList.get(i).split(":")[0].trim();
					word = word.split(" ")[0].trim();

					if (WordListFragment.wordModelHashMap.containsKey(word) && !dupDel.contains(word) && idSets.contains(WordListFragment.wordModelHashMap.get(word).getWordID())) {
						WordListFragment.wordModelHashMap.get(word).setLevel(2);
						wordModel.add(WordListFragment.wordModelHashMap.get(word));
						dupDel.add(word);
					}
				}
			}
		}

		if(type == 4) {
			ArrayList<String> basicLineList = Utils.readRawTextFileInString(context, R.raw.basic_mag);
			ArrayList<String> advanceLineList = Utils.readRawTextFileInString(context, R.raw.advance_mag);

			wordModel.addAll(wordModel2);

			for (int i = 0; i < basicLineList.size(); i++) {

				if (basicLineList.get(i).length() > 0 && basicLineList.get(i).contains(":")) {
					String word = basicLineList.get(i).split(":")[0].trim();
					word = word.split(" ")[0].trim();

					if ((WordListFragment.wordModelHashMap.containsKey(word) && !dupDel.contains(word)) || idSets.contains(WordListFragment.wordModelHashMap.get(word).getWordID())) {
						WordListFragment.wordModelHashMap.get(word).setLevel(1);
						wordModel.remove(WordListFragment.wordModelHashMap.get(word));
						dupDel.add(word);
					}
				}
			}

			for (int i = 0; i < advanceLineList.size(); i++) {
				if (advanceLineList.get(i).length() > 0 && advanceLineList.get(i).contains(":")) {
					String word = advanceLineList.get(i).split(":")[0].trim();
					word = word.split(" ")[0].trim();

					if ((WordListFragment.wordModelHashMap.containsKey(word) && !dupDel.contains(word)) || !idSets.contains(WordListFragment.wordModelHashMap.get(word).getWordID())) {
						WordListFragment.wordModelHashMap.get(word).setLevel(2);
						wordModel.remove(WordListFragment.wordModelHashMap.get(word));
						dupDel.add(word);
					}
				}
			}
		}

		Collections.sort(wordModel, new Comparator<WordModel>() {
			@Override
			public int compare(WordModel o, WordModel t1) {
				return (int) (o.getTitle().compareTo(t1.getTitle()));
			}
		});

		notifyDataSetChanged();
	}

	public void filterByMagooshCommon() {

		wordModel.clear();
		wordModel.addAll(wordModel2);

		ArrayList<String> basicLineList = Utils.readRawTextFileInString(context, R.raw.basic_mag);

		Set<String> dupDel  = new HashSet<>();

		for(int i=0;i<basicLineList.size();i++)
		{
			if(basicLineList.get(i).length()>0 && basicLineList.get(i).contains(":"))
			{
				String word = basicLineList.get(i).split(":")[0].trim();
				word = word.split(" ")[0].trim();

				if(WordListFragment.wordModelHashMap.containsKey(word))
				{
					WordListFragment.wordModelHashMap.get(word).setLevel(1);
					wordModel.remove(WordListFragment.wordModelHashMap.get(word));
					dupDel.add(word);
				}
			}
		}

		ArrayList<String> advanceLineList = Utils.readRawTextFileInString(context, R.raw.advance_mag);

		for(int i=0;i<advanceLineList.size();i++)
		{
			if(advanceLineList.get(i).length()>0 && advanceLineList.get(i).contains(":"))
			{
				String word = advanceLineList.get(i).split(":")[0].trim();
				word = word.split(" ")[0].trim();

				if(WordListFragment.wordModelHashMap.containsKey(word) )
				{
					WordListFragment.wordModelHashMap.get(word).setLevel(2);
					wordModel.remove(WordListFragment.wordModelHashMap.get(word));
					dupDel.add(word);
				}
			}
		}

		Collections.sort(wordModel, new Comparator<WordModel>() {
			@Override
			public int compare(WordModel o, WordModel t1) {
				return (int) (o.getTitle().compareTo(t1.getTitle()));
			}
		});

		notifyDataSetChanged();
	}

	public void filterByMagooshAdvanceAndBasicAndBarrons() {

		ArrayList<String> basicLineList = Utils.readRawTextFileInString(context, R.raw.basic_mag);
		wordModel.clear();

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
					wordModel.add(WordListFragment.wordModelHashMap.get(word));
					dupDel.add(word);
				}
			}
		}

		ArrayList<String> advanceLineList = Utils.readRawTextFileInString(context, R.raw.advance_mag);

		for(int i=0;i<advanceLineList.size();i++)
		{
			if(advanceLineList.get(i).length()>0 && advanceLineList.get(i).contains(":"))
			{
				String word = advanceLineList.get(i).split(":")[0].trim();
				word = word.split(" ")[0].trim();

				if(WordListFragment.wordModelHashMap.containsKey(word) && !dupDel.contains(word))
				{
					WordListFragment.wordModelHashMap.get(word).setLevel(2);
					wordModel.add(WordListFragment.wordModelHashMap.get(word));
					dupDel.add(word);
				}
			}
		}

		for (WordModel wp : barronsWord) {
			if(!dupDel.contains(wp.getTitle())) {
				wordModel.add(wp);
				dupDel.add(wp.getTitle());
			}
		}

		Collections.sort(wordModel, new Comparator<WordModel>() {
			@Override
			public int compare(WordModel o, WordModel t1) {
				return (int) (o.getTitle().compareTo(t1.getTitle()));
			}
		});

		notifyDataSetChanged();
	}

	public void filterByMagooshAdvance() {

		ArrayList<String> lineList = Utils.readRawTextFileInString(context, R.raw.advance_mag);
		wordModel.clear();
		Set<String> dupDel  = new HashSet<>();

		for(int i=0;i<lineList.size();i++)
		{
			if(lineList.get(i).length()>0 && lineList.get(i).contains(":"))
			{
				String word = lineList.get(i).split(":")[0].trim();
				word = word.split(" ")[0].trim();

				if(WordListFragment.wordModelHashMap.containsKey(word) && !dupDel.contains(word))
				{
					wordModel.add(WordListFragment.wordModelHashMap.get(word));
					dupDel.add(word);
				}
			}
		}

		notifyDataSetChanged();
	}

	public void filterByStart(String charText) {

		SuggestionListAfterFilter.clear();

		charText = charText.toLowerCase(Locale.getDefault());
		wordModel.clear();
		if (charText.length() == 0) {
			wordModel.addAll(wordModel2);
		} else {
			for (WordModel wp : wordModel2) {

				//get The Pak Title from the PakItem Object
				String data = wp.getTitle().toLowerCase(Locale.getDefault());
				data = data.toLowerCase();

				//check if PakTitle contains substring of User searchText
				if (data.startsWith(charText)) {

					int sub_pos = data.indexOf(charText);
					int second_sub_pos = data.indexOf(charText, sub_pos + 1);

					int sub_distance = 1000;
					if (second_sub_pos != -1) {
						sub_distance = second_sub_pos - sub_pos;
					}


					int sub_amount = 0;
					ArrayList<Integer> sub_occurance = new ArrayList<Integer>();
					// find all sub string occurrences forward
					for (int pos = -1; (pos = data.indexOf(charText, pos + 1)) != -1; ) {

						sub_amount++;
						sub_occurance.add(pos);

					} // prints "4", "13", "22"


					wordModel.add(wp);

				}

			}

			Collections.sort(wordModel, new Comparator<WordModel>() {
				@Override
				public int compare(WordModel o, WordModel t1) {
					return (int) (o.getTitle().compareTo(t1.getTitle()));
				}
			});

		}

		notifyDataSetChanged();
	}

	public void filter(String charText) {

		SuggestionListAfterFilter.clear();

		charText = charText.toLowerCase(Locale.getDefault());
		wordModel.clear();
		if (charText.length() == 0) {
			wordModel.addAll(wordModel2);
		} else {
			for (WordModel wp : wordModel2) {

				//get The Pak Title from the PakItem Object
				String data = wp.getTitle().toLowerCase(Locale.getDefault());
				data = data.toLowerCase();

				//check if PakTitle contains substring of User searchText
				if (data.contains(charText)) {

					int sub_pos = data.indexOf(charText);
					int second_sub_pos = data.indexOf(charText, sub_pos + 1);

					int sub_distance = 1000;
					if (second_sub_pos != -1) {
						sub_distance = second_sub_pos - sub_pos;
					}


					int sub_amount = 0;
					ArrayList<Integer> sub_occurance = new ArrayList<Integer>();
					// find all sub string occurrences forward
					for (int pos = -1; (pos = data.indexOf(charText, pos + 1)) != -1; ) {

						sub_amount++;
						sub_occurance.add(pos);

					} // prints "4", "13", "22"


					SuggestionListAfterFilter.add(new CompareObject(wp, sub_pos, sub_occurance, sub_distance));

				}

			}

			//Apply sorting on the SuggestionList
			Collections.sort(SuggestionListAfterFilter, CompareObject.myComparator2);
			for (CompareObject str : SuggestionListAfterFilter) {
				wordModel.add(str.getWordModel());

			}


		}

		notifyDataSetChanged();
	}


	public static class CompareObject {

		private WordModel wordModel;
		private int sub_pos;
		private int sub_distance;
		private ArrayList<Integer> sub_occurance;

		public CompareObject(WordModel wordModel, int sub_pos,  ArrayList<Integer> sub_occurance, int sub_distance) {
			this.wordModel = wordModel;
			this.sub_pos = sub_pos;
			this.sub_occurance = sub_occurance;
			this.sub_distance = sub_distance;

		}

		public ArrayList<Integer> getSub_occurance() {
			return sub_occurance;
		}

		public void setSub_occurance(ArrayList<Integer> sub_occurance) {
			this.sub_occurance = sub_occurance;
		}

		public int getSub_distance() {
			return sub_distance;
		}

		public void setSub_distance(int sub_distance) {
			this.sub_distance = sub_distance;
		}


		public WordModel getWordModel() {
			return wordModel;
		}

		public void setWordModel(WordModel pakitem) {
			this.wordModel = pakitem;
		}

		public int getSub_pos() {
			return sub_pos;
		}

		public void setSub_pos(int sub_pos) {
			this.sub_pos = sub_pos;
		}


		@Override
		public String toString() {
			return "CompareObject{" +
					"pakitem=" + wordModel +
					", sub_pos=" + sub_pos +
					", sub_distance=" + sub_distance +
					", sub_occurance=" + sub_occurance +
					'}';
		}

		/*Comparator for sorting the list by pakTitle Properties no*/
		public static Comparator<CompareObject> myComparator2 = new Comparator<CompareObject>() {

			@Override
			public int compare(CompareObject s1, CompareObject s2) {

				String name1 = s1.getWordModel().getTitle().toLowerCase(Locale.ENGLISH);
				String name2 = s2.getWordModel().getTitle().toLowerCase(Locale.ENGLISH);


				int sub_pos1 = s1.getSub_pos();
				int sub_pos2 = s2.getSub_pos();


				int subs1 = s1.getSub_occurance().size();
				int subs2 = s2.getSub_occurance().size();

				int subs_dis1 = s1.getSub_distance();
				int subs_dis2 = s2.getSub_distance();


				if (sub_pos1 == sub_pos2 && subs1 == subs2 && subs_dis1 == subs_dis2) {
					return name1.compareTo(name2);
				}
				if (sub_pos1 == sub_pos2 && subs1 == subs2) {
					return (int) (subs_dis1 - subs_dis2);
				}
				if (sub_pos1 == sub_pos2) {
					return (int) (subs2 - subs1);
				}

				return (int) (sub_pos1 - sub_pos2);


			}
		};


	}

}