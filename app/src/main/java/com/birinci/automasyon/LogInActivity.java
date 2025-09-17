package com.birinci.automasyon;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import com.android.volley.Request;
import com.birinci.automasyon.admin.MainActivity;
import com.birinci.automasyon.user.HomeActivity;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class LogInActivity extends BaseActivity implements View.OnClickListener, IResult {
    EditText editTextEmail, editTextPassword;
    String sEmail, sPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        getSupportActionBar().hide();
        setContentView(R.layout.activity_log_in);
        //intalise Views UserName,Password,buttonLogIn1,
        // buttonLogIn2,textViewRegister
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = (EditText) findViewById(R.id.editTextPassword);

        findViewById(R.id.buttonLogIn1).setOnClickListener(this);

        findViewById(R.id.textViewRegister).setOnClickListener(this);

    }


    /*   @Override
       // loginActivity onStart  method
       //check if user is logged in,  start Activity MainActivity
       protected void onStart() {
           super.onStart();
           //check session if user is logged if it logged on start Activity MainActivity
           if (SessionManager.getInstance(getApplicationContext()).isLoggedIn()) {
              //create new intent to start MainActivity 
               if (SessionManager.getInstance(getApplicationContext()).getKeyUserType() .equals("admin")) {
                   Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                   //start MainActivity
                   startActivity(intent);
                   //close this Activity
                   finish();
               }else  if (SessionManager.getInstance(getApplicationContext()).getKeyUserType()  .equals("user")) {
                   Intent intent = new Intent(getApplicationContext(), HomeActivity.class);
                   //start MainActivity
                   startActivity(intent);
                   //close this Activity
                   finish();
               }
           }
       }
       */
    // logIn User  that intalise server 
    // constract request to  send http url
    // and the respone will be return to 
    //onServerError and onServerSuccess
    //
    public void logInUser() {
     /*   Server server = new Server(LogInActivity.this, 2);
        server.post(getPar(), Url.URL_User, 2);*/
        Server.getInstance(LogInActivity.this).post(Request.Method.POST,getPar(), Url.URL_User, 2);

        showProgressDialog(LogInActivity.this, "Waiting ...");
    }

    // getPar that constract request 
    // url parameters
    private Map<String, String> getPar() {
        Map<String, String> parm = new HashMap<String, String>();
        parm.put("email", sEmail);
        parm.put("password", sPassword);

        parm.put("op", "login");
        return parm;
    }


    @Override
    public void onClick(View v) {


        if (v.getId() == R.id.textViewRegister) {
            //if user click on create Account,this will start SignUpActivity 
            Intent intent = new Intent(LogInActivity.this, SplashActivity.class);
            startActivity(intent);


        } else if (v.getId() == R.id.buttonLogIn1) {

            sEmail = editTextEmail.getText().toString();
            sPassword = editTextPassword.getText().toString();
            if (sEmail.isEmpty()) {
                // show error msg to the user
                editTextEmail.setError(getResources().getString(R.string.error_empty_email));
                // put the focus on editTextUserName Field 
                editTextEmail.requestFocus();
                return;
            } else if (sPassword.isEmpty()) {
                editTextPassword.setError(getResources().getString(R.string.error_empty_password));
                // put the focus on editTextPassword Field 
                editTextPassword.requestFocus();
                return;
            }


            logInUser();


        }

    }

    @Override
    //implemented interface method onServerSuccess
    //it return  data as json  object
    public void onServerSuccess(int REQUEST_ID, JSONObject jsonObject) {
        //implemented interface method onServerSuccess
        //it return  data as json  object
        hideProgressDialog();
        try {
            // declare json object to get profile 
            JSONObject object = jsonObject.getJSONObject("profile");

            String id = object.getString("id"); //extract id
            String fname = object.getString("first_name"); //extract name
            String lname = object.getString("last_name"); //extract name
            String email = object.getString("email");//extract email
            String user_group = object.getString("user_group");//extract user_group
            //Save Session User name, id, username, email, 
            // user_group to use it in profile

            SessionManager.getInstance(LogInActivity.this).UserLogin(id, fname, lname, email, user_group);

            if (user_group.equals("admin")) {
                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                //start MainActivity
                startActivity(intent);
                //close this Activity
                finish();
            } else if (user_group.equals("user")) {
                Intent intent = new Intent(getApplicationContext(), HomeActivity.class);
                //start MainActivity
                startActivity(intent);
                //close this Activity
                finish();
            }
            //create new intent to start MainActivity if login user is success


        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onServerError(int REQUEST_ID, String error) {
        //implemented interface method onServerError
        //it return  data as String to display
        hideProgressDialog();
        showFaildDialog(error);
    }


}





