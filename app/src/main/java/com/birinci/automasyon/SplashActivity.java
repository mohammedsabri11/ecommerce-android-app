package com.birinci.automasyon;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import com.birinci.automasyon.admin.MainActivity;
import com.birinci.automasyon.user.HomeActivity;
import com.birinci.automasyon.user.SignUpActivity;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity implements View.OnClickListener {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        getSupportActionBar().hide();
        setContentView(R.layout.activity_splash);


        findViewById(R.id.buttonCreateAccount).setOnClickListener(this);
        //  findViewById(R.id.buttonLogIn2).setOnClickListener(this);
        findViewById(R.id.textViewLogIn).setOnClickListener(this);

    }


    @Override
    // loginActivity onStart  method
    //check if user is logged in,  start Activity MainActivity
    protected void onStart() {
        super.onStart();
        //check session if user is logged if it logged on start Activity MainActivity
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
        }
    }


    @Override
    public void onClick(View v) {


     /*   if (v.getId() == R.id.buttonLogIn1) {
           //if user click on create Account,this will start SignUpActivity 
            Intent intent = new Intent(SplashActivity.this, AdminSignUpActivity.class);
            startActivity(intent);


        } else */
        if (v.getId() == R.id.buttonCreateAccount) {

            Intent intent = new Intent(SplashActivity.this, SignUpActivity.class);
            startActivity(intent);


        } else if (v.getId() == R.id.textViewLogIn) {

            Intent intent = new Intent(SplashActivity.this, LogInActivity.class);
            startActivity(intent);


        }

    }


}





