package com.birinci.automasyon.user;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import com.birinci.automasyon.OnSendFragment;
import com.birinci.automasyon.R;
import com.birinci.automasyon.SessionManager;
import com.birinci.automasyon.SplashActivity;
import com.birinci.automasyon.user.fragments.HomeFragment;
import com.birinci.automasyon.user.fragments.ScanFragment;
import com.birinci.automasyon.user.fragments.SearchFragment;
import com.birinci.automasyon.user.fragments.SendProductFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

public class HomeActivity extends AppCompatActivity implements OnSendFragment {
    private static final int MY_PERMISSIONS_CAMERA_REQUESTS = 0;
    private static final int MY_PERMISSIONS_STORAGE_REQUESTS = 23;
    public static Context contextOfApplication;
    EditText searchField;
    FragmentManager fragmentManager;
    private BottomNavigationView.OnNavigationItemSelectedListener mOnNavigationItemSelectedListener
            = new BottomNavigationView.OnNavigationItemSelectedListener() {

        @Override
        public boolean onNavigationItemSelected(@NonNull MenuItem item) {
            switch (item.getItemId()) {
                case R.id.navigation_search:
                    fragmentManager.beginTransaction().replace(R.id.contentFrame, new SearchFragment()).commit();
                    return true;
                case R.id.navigation_scan:
                    requestPermissions();
                    // fragmentManager.beginTransaction().replace(R.id.contentFrame, new ScanFragment()).commit();
                    return true;
                case R.id.navigation_home:
                    fragmentManager.beginTransaction().replace(R.id.contentFrame, new HomeFragment()).commit();

                    return true;
                case R.id.navigation_send:
                    // fragmentManager.beginTransaction().replace(R.id.contentFrame, new SendProductFragment()).commit();
                    requestPermissions2();
                    return true;
            }
            return false;
        }
    };

    public static Context getContextOfApplication() {
        return contextOfApplication;
    }

    @Override
    public void shareFileOnWhatsapp(Uri fileUri, String message) {
        try {
            String number = "905314854504";
            // String number = mobile.replace("+", "").replace(" ", "");
            //  number = "91" + number;
            Intent intentShareFile = new Intent(Intent.ACTION_SEND);
            intentShareFile.setType("*/*");
            intentShareFile.putExtra(Intent.EXTRA_STREAM, fileUri);
            intentShareFile.putExtra(Intent.EXTRA_SUBJECT,
                    "Share");

            intentShareFile.putExtra(Intent.EXTRA_TEXT, message);
            intentShareFile.putExtra("jid", number + "@s.whatsapp.net");
            intentShareFile.setPackage("com.whatsapp");
            startActivity(Intent.createChooser(intentShareFile, "Share"));
        } catch (Exception e) {
            Log.e("SHARE", "Exception occured sharing file", e);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        // This is important, otherwise the result will not be passed to the fragment
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home2);
        contextOfApplication = getApplicationContext();
        fragmentManager = getSupportFragmentManager();
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        searchField = findViewById(R.id.searchEditText);
        ImageButton search = findViewById(R.id.searchButton);

        search.setOnClickListener(v -> searchFromFragment());
        fragmentManager.beginTransaction().replace(R.id.contentFrame, new HomeFragment()).commit();
        BottomNavigationView navigation = (BottomNavigationView) findViewById(R.id.navigation);
        navigation.setOnNavigationItemSelectedListener(mOnNavigationItemSelectedListener);
    }

    public void searchFromFragment() {
        String product;
        product = searchField.getText().toString();
        if (!product.isEmpty()) {
           
            Fragment fragmentA = (SearchFragment)fragmentManager.findFragmentByTag("searchFrag");
            if (fragmentA == null) {
                // not exist
                Bundle args = new Bundle();

                args.putString("product", product);
                Fragment fragment = new SearchFragment();
                fragment.setArguments(args);
                fragmentManager.beginTransaction().replace(R.id.contentFrame, fragment,"searchFrag").commit();
            } else {
                // fragment exist
                ((SearchFragment) fragmentA).LoadProducts(product);
               // fragmentA. LoadProducts(productSearch);
            }
           
        }
       
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main2, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.logout) {
            SessionManager.getInstance(getApplicationContext()).logout();
            Intent intent = new Intent(getApplicationContext(), SplashActivity.class);
            //start MainActivity
            startActivity(intent);
            //close this Activity
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void requestPermissions() {
        List<String> requiredPermissions = new ArrayList<>();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            requiredPermissions.add(Manifest.permission.CAMERA);
        }


        if (!requiredPermissions.isEmpty()) {
            ActivityCompat.requestPermissions(this,
                    requiredPermissions.toArray(new String[]{}),
                    MY_PERMISSIONS_CAMERA_REQUESTS);
        } else
            fragmentManager.beginTransaction().replace(R.id.contentFrame, new ScanFragment()).commit();

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case MY_PERMISSIONS_CAMERA_REQUESTS: {
                if (grantResults.length > 0
                        && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    fragmentManager.beginTransaction().replace(R.id.contentFrame, new ScanFragment()).commit();
                } else {
                    // FIXME: Handle this case the user denied to grant the permissions
                    // finish();
                    Toast.makeText(this, "the application need A Permission to access your CAMERA", Toast.LENGTH_SHORT).show();
                    fragmentManager.beginTransaction().replace(R.id.contentFrame, new HomeFragment()).commit();
                }
                break;
            }
            case MY_PERMISSIONS_STORAGE_REQUESTS: {
                if (grantResults.length > 0
                        && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    fragmentManager.beginTransaction().replace(R.id.contentFrame, new SendProductFragment()).commit();
                } else {
                    // FIXME: Handle this case the user denied to grant the permissions
                    // finish();
                    Toast.makeText(this, "the application need A Permission to access your CAMERA", Toast.LENGTH_SHORT).show();
                    fragmentManager.beginTransaction().replace(R.id.contentFrame, new HomeFragment()).commit();
                }
                break;
            }
            default:
                // TODO: Take care of this case later
                break;
        }
    }

    private void requestPermissions2() {
        List<String> requiredPermissions = new ArrayList<>();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requiredPermissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requiredPermissions.add(Manifest.permission.READ_EXTERNAL_STORAGE);
        }


        if (!requiredPermissions.isEmpty()) {
            ActivityCompat.requestPermissions(this,
                    requiredPermissions.toArray(new String[]{}),
                    MY_PERMISSIONS_STORAGE_REQUESTS);
        } else
            fragmentManager.beginTransaction().replace(R.id.contentFrame, new SendProductFragment()).commit();

    }

}
