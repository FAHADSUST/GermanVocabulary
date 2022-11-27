package com.studio49.magoosh1000word;

import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.support.design.widget.NavigationView;
import android.support.v4.app.Fragment;
import android.support.v4.view.GravityCompat;
import android.support.v4.widget.DrawerLayout;
import android.support.v7.app.ActionBarDrawerToggle;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.util.Log;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.LinearLayout;

import com.studio49.magoosh1000word.db.DbConfig;
import com.studio49.magoosh1000word.db.SqliteDb;

import net.sqlcipher.database.SQLiteDatabase;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;


public class NavigationActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener{

    public static boolean isAppRunning;


    Context context;

    WordListFragment wordListFragment;

    Toolbar toolbar;

    public static SqliteDb sqliteDb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.AppTheme_NoActionBar);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        context = NavigationActivity.this;

        SQLiteDatabase.loadLibs(this);
        sqliteDb = new SqliteDb(getApplicationContext());
        sqliteDb.open();

        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.setDrawerListener(toggle);
        toggle.syncState();

        NavigationView navigationView = (NavigationView) findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        wordListFragment = new WordListFragment();
        getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, wordListFragment).commit();

    }

    @Override
    public void onBackPressed() {
        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }


    Fragment fragment = null;


    @SuppressWarnings("StatementWithEmptyBody")
    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        // Handle navigation view item clicks here.
        int id = item.getItemId();

        fragment = null;

        if (id == R.id.nav_camera) {
            fragment = wordListFragment;
            wordListFragment.listAdapter.sortAsc();
            toolbar.setTitle(item.getTitle());
        } else if (id == R.id.nav_gallery) {
            fragment = wordListFragment;
            wordListFragment.listAdapter.sortDesc();
            toolbar.setTitle("Magoosh Dsc");
        } else if (id == R.id.nav_slideshow) {
            fragment = wordListFragment;
            wordListFragment.listAdapter.sortByID();
            toolbar.setTitle("Magoosh ID");
        } else if (id == R.id.nav_manage) {
            AlertDialog.Builder alertDialog = new AlertDialog.Builder(NavigationActivity.this);
            alertDialog.setTitle("PASSWORD");
            alertDialog.setMessage("Enter Password");

            final EditText input = new EditText(NavigationActivity.this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.MATCH_PARENT);
            input.setLayoutParams(lp);
            alertDialog.setView(input);

            alertDialog.setPositiveButton("YES",
                    new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog,int which) {
                            String a = input.getText().toString();
                            fragment = wordListFragment;
                            wordListFragment.listAdapter.filterByStart(a);
                            toolbar.setTitle(a.toUpperCase());
                        }
                    });
            alertDialog.setNegativeButton("NO",
                    new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int which) {

                        }
                    });

            alertDialog.show();

        } else if (id == R.id.nav_barrons) {
            fragment = wordListFragment;
            wordListFragment.listAdapter.filterByBarrons();
            toolbar.setTitle("Barrons");
        } else if (id == R.id.nav_magoosh_only) {
            fragment = wordListFragment;
            wordListFragment.listAdapter.filterByMagoosh();
            toolbar.setTitle("Magoosh Only");
        }else if (id == R.id.nav_magoosh_basic) {
            fragment = wordListFragment;
            wordListFragment.listAdapter.filterByMagooshBasic();
            toolbar.setTitle("Magoosh Basic");
        }else if (id == R.id.nav_magoosh_advance) {
            fragment = wordListFragment;
            wordListFragment.listAdapter.filterByMagooshAdvance();
            toolbar.setTitle("Magoosh Advance");
        }else if (id == R.id.nav_barrons_only) {
            fragment = wordListFragment;
            wordListFragment.listAdapter.filterOnlyBarrons();
            toolbar.setTitle("Barrons Only");
        }else if (id == R.id.nav_magoosh_advance_basic) {
            fragment = wordListFragment;
            wordListFragment.listAdapter.filterByMagooshAdvanceAndBasic();
            toolbar.setTitle("Magoosh Adv + Basic");
        }else if (id == R.id.nav_magoosh_advance_basic_barrons) {
            fragment = wordListFragment;
            wordListFragment.listAdapter.filterByMagooshAdvanceAndBasicAndBarrons();
            toolbar.setTitle("Magoosh Adv + Basic + Barrons");
        }else if (id == R.id.nav_magoosh_common) {
            fragment = wordListFragment;
            wordListFragment.listAdapter.filterByMagooshCommon();
            toolbar.setTitle("Magoosh Common");
        }else if (id == R.id.nav_magoosh_hard) {
            AlertDialog.Builder alertDialog = new AlertDialog.Builder(NavigationActivity.this);
            alertDialog.setTitle("Type");
            alertDialog.setMessage("Enter Type(1=ALL, 2=Basic, 3=Advance, 4=common), Level(2=Hard, 3= Rev, 4= )");

            final EditText input = new EditText(NavigationActivity.this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.MATCH_PARENT);
            input.setLayoutParams(lp);
            //input.setInputType(Number);
            alertDialog.setView(input);


            alertDialog.setPositiveButton("YES",
                    new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog,int which) {
                            String a = input.getText().toString();
                            fragment = wordListFragment;
                            wordListFragment.listAdapter.filterByHardAnd(a);
                            toolbar.setTitle(a.toUpperCase());
                        }
                    });
            alertDialog.setNegativeButton("NO",
                    new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int which) {

                        }
                    });

            alertDialog.show();

        }else if (id == R.id.nav_magoosh_sear) {
            AlertDialog.Builder alertDialog = new AlertDialog.Builder(NavigationActivity.this);
            alertDialog.setTitle("Meaning");
            alertDialog.setMessage("Meaning search");

            final EditText input = new EditText(NavigationActivity.this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.MATCH_PARENT);
            input.setLayoutParams(lp);
            alertDialog.setView(input);


            alertDialog.setPositiveButton("YES",
                    new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog,int which) {
                            String a = input.getText().toString();
                            fragment = wordListFragment;
                            wordListFragment.listAdapter.searchByMeaning(a);
                            toolbar.setTitle(a.toUpperCase());
                        }
                    });
            alertDialog.setNegativeButton("NO",
                    new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int which) {

                        }
                    });

            alertDialog.show();

        }

        if(fragment!=null)getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, fragment).commit();

        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }


    @Override
    protected void onPause() {
        super.onPause();

    }

    @Override
    protected void onResume() {
        super.onResume();

    }




    @Override
    protected void onDestroy() {
        super.onDestroy();
        isAppRunning = false;
        createDuplicateDb();
    }

    public static void createDuplicateDb(){
        File f=new File("/data/data/com.studio49.magoosh1000word/databases/"+ DbConfig.DB_NAME);
        FileInputStream fis=null;
        FileOutputStream fos=null;

        try
        {
            fis=new FileInputStream(f);
            fos=new FileOutputStream("/sdcard/"+"/dup_"+DbConfig.DB_NAME);
            while(true)
            {
                int i=fis.read();
                if(i!=-1)
                {fos.write(i);}
                else
                {break;}
            }
            fos.flush();
            if(BuildConfig.DEBUG) Log.e("sqlitedb_dupli", "DB dump OK");
        }
        catch(Exception e)
        {
            e.printStackTrace();
            Log.e("sqlitedb_dupli", "DB dump ERROR");
        }
        finally
        {
            try
            {
                fos.close();
                fis.close();
            }
            catch(Exception ioe)
            {}
        }
    }


}
