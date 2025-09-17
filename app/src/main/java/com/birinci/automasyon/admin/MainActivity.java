package com.birinci.automasyon.admin;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import com.birinci.automasyon.Constant;
import com.birinci.automasyon.OnFragment;
import com.birinci.automasyon.Product;
import com.birinci.automasyon.R;
import com.birinci.automasyon.SessionManager;
import com.birinci.automasyon.SplashActivity;
import com.birinci.automasyon.admin.fragment.AddAdminFragment;
import com.birinci.automasyon.admin.fragment.AddProductAlternativeFragment;
import com.birinci.automasyon.admin.fragment.AddProductFragment;
import com.birinci.automasyon.admin.fragment.AddProductFragment1;
import com.birinci.automasyon.admin.fragment.AdminFragment;
import com.birinci.automasyon.admin.fragment.HomeFragment;
import com.birinci.automasyon.admin.fragment.ProductFragment;
import com.birinci.automasyon.admin.fragment.ProducteAlternativeFragment;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

public class MainActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener, OnFragment {
    private static final int MY_PERMISSIONS_REQUESTS = 0;
    public static Context contextOfApplication;
    FragmentManager fragmentManager;
    NavigationView navigationView;
    public static Context getContextOfApplication() {
        return contextOfApplication;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        contextOfApplication = getApplicationContext();
       /* FloatingActionButton fab = (FloatingActionButton) findViewById(R.id.fab);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Snackbar.make(view, "Replace with your own action", Snackbar.LENGTH_LONG)
                        .setAction("Action", null).show();
            }
        });
*/
        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();

      navigationView = (NavigationView) findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);
        fragmentManager = getSupportFragmentManager();

        fragmentManager.beginTransaction().replace(R.id.contentFrame, new HomeFragment()).commit();

    }
    private void hideItem()
    {
      //  navigationView = (NavigationView) findViewById(R.id.nav_view);
        if (SessionManager.getInstance(this).getKeyUserType().equals("admin")) {
            Menu nav_Menu = navigationView.getMenu();
            nav_Menu.findItem(R.id.nav_admin_list).setVisible(false);
            nav_Menu.findItem(R.id.nav_admin_add).setVisible(false);
        }
       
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

 /*   @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }*/

    /*@Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.notification_main) {
            return true;
        }

        return super.onOptionsItemSelected(item);
    }*/

    @SuppressWarnings("StatementWithEmptyBody")
    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        // Handle navigation view item clicks here.
        int id = item.getItemId();
     /*   ragment fragment;
        Bundle args= new Bundle();

        args.putString("EMRID",EMRID);//putInt(ARG_SECTION_NUMBER, sectionNumber);
        int id = item.getItemId();
        switch (id){
            case R.id.nav_home:
                fragment=new ProfileFragment();
                fragment.setArguments(args);
                fragmentManager.beginTransaction().replace(R.id.frameLayoutPatientContentFrame,fragment ).commit();

                break;*/
    if (id == R.id.nav_home) {

        fragmentManager.beginTransaction().replace(R.id.contentFrame, new HomeFragment()).commit();

    }
    else  if (id == R.id.nav_list) {
            // Handle the camera action
            fragmentManager.beginTransaction().replace(R.id.contentFrame, new ProductFragment()).commit();

        } else if (id == R.id.nav_add) {
            requestPermissions();

        } else if (id == R.id.nav_admin_list) {
            fragmentManager.beginTransaction().replace(R.id.contentFrame, new AdminFragment()).commit();

        } else if (id == R.id.nav_admin_add) {
            fragmentManager.beginTransaction().replace(R.id.contentFrame, new AddAdminFragment()).commit();

        }else if (id == R.id.nav_website) {
            
            startWebSiteFromFragment();
        } else if (id == R.id.nav_log_out) {
            SessionManager.getInstance(getApplicationContext()).logout();
            Intent intent = new Intent(getApplicationContext(), SplashActivity.class);
            //start MainActivity
            startActivity(intent);
            //close this Activity
            finish();
        } 

        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }

    private void requestPermissions() {
        List<String> requiredPermissions = new ArrayList<>();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requiredPermissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requiredPermissions.add(Manifest.permission.READ_EXTERNAL_STORAGE);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            requiredPermissions.add(Manifest.permission.CAMERA);
        }


        if (!requiredPermissions.isEmpty()) {
            ActivityCompat.requestPermissions(this,
                    requiredPermissions.toArray(new String[]{}),
                    MY_PERMISSIONS_REQUESTS);
        } else
            fragmentManager.beginTransaction().replace(R.id.contentFrame, new AddProductFragment1()).commit();

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case MY_PERMISSIONS_REQUESTS: {
                if (grantResults.length > 0
                        && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    fragmentManager.beginTransaction().replace(R.id.contentFrame, new AddProductFragment1()).commit();
                } else {
                    // FIXME: Handle this case the user denied to grant the permissions
                    // finish();camera_gallery_permision
                    Toast.makeText(this, getResources().getString(R.string.camera_gallery_permision), Toast.LENGTH_SHORT).show();

                }
                break;
            }
            default:
                // TODO: Take care of this case later
                break;
        }
    }


    @Override
    public void onItemClick(String ButtonId) {
        fragmentManager.beginTransaction().replace(R.id.contentFrame, new ProductFragment()).commit();
    }
    public void startWebSiteFromFragment() {
        String url = "https://birinciotomasyon.com";
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setData(Uri.parse(url));
        startActivity(i);
    }
  
    @Override
    public void onItemClick(Product product, int jobId) {
        Fragment fragment = null;
        Bundle args = new Bundle();

        if (jobId == Constant.ADD_ALTERNATIVE_PRODUCT) {
            //args.putSerializable("product", product);
            fragment = new AddProductAlternativeFragment();
           // fragment.setArguments(args);
        } else if (jobId == Constant.VIEW_ALTERNATIVE_PRODUCT_LIST) {
           // args.putSerializable("product", product);
            fragment = new ProducteAlternativeFragment();
            //fragment.setArguments(args);
        }
        if (fragment != null) {
            args.putSerializable("product", product);
         
            fragment.setArguments(args);
            fragmentManager.beginTransaction().replace(R.id.contentFrame, fragment).commit();
        }

    }
}

