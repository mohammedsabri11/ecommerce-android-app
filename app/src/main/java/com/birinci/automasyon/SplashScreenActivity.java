package com.birinci.automasyon;

import android.content.Intent;
import android.os.Bundle;

import com.birinci.automasyon.admin.MainActivity;
import com.birinci.automasyon.user.HomeActivity;

import androidx.appcompat.app.AppCompatActivity;

public class SplashScreenActivity extends AppCompatActivity {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (SessionManager.getInstance(getApplicationContext()).isLoggedIn()) {
            //create new intent to start MainActivity 
            if (SessionManager.getInstance(getApplicationContext()).getKeyUserType().equals("admin")) {
                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                //start MainActivity
                startActivity(intent);
                //close this Activity
                finish();
            } else if (SessionManager.getInstance(getApplicationContext()).getKeyUserType().equals("user")) {
                Intent intent = new Intent(getApplicationContext(), HomeActivity.class);
                //start MainActivity
                startActivity(intent);
                //close this Activity
                finish();
            }
        } else {
            startActivity(new Intent(SplashScreenActivity.this, SplashActivity.class));

            // close splash activity
            finish();
        }


    }


}





