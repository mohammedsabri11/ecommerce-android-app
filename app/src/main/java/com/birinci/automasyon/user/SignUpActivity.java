package com.birinci.automasyon.user;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import com.android.volley.Request;
import com.birinci.automasyon.BaseActivity;
import com.birinci.automasyon.Constant;
import com.birinci.automasyon.IResult;
import com.birinci.automasyon.LogInActivity;
import com.birinci.automasyon.R;
import com.birinci.automasyon.Server;
import com.birinci.automasyon.Url;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class SignUpActivity extends BaseActivity implements View.OnClickListener, IResult {
    EditText fname, lname, email, password, confirmPassword;

    String sFName, sLName, sEmail, sPassword, sConfirmPassword;
    boolean IS_NO_ERROR;
    boolean status = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);
//        getSupportActionBar().hide();
        init();
    }


    private void init() {
        fname = findViewById(R.id.editTextFName);
        lname = findViewById(R.id.editTextLName);
        email = findViewById(R.id.editTextEmail);
        password = findViewById(R.id.editTextPassword);
        confirmPassword = findViewById(R.id.editTextConfirmPassword);
        findViewById(R.id.buttonRegister).setOnClickListener(this);
        findViewById(R.id.textViewLogIn).setOnClickListener(this);

    }


    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.buttonRegister) {
            isValidate();

            if (IS_NO_ERROR)

            {

                register();
            }

        } else if (view.getId() == R.id.textViewLogIn) {
            Intent intent = new Intent(SignUpActivity.this, LogInActivity.class);
            startActivity(intent);
            finish();
        }
    }

    private void isValidate() {
        IS_NO_ERROR = true;
        sFName = fname.getText().toString();
        sLName = lname.getText().toString();
        sConfirmPassword = confirmPassword.getText().toString();
        sEmail = email.getText().toString();
        sPassword = password.getText().toString();

        isEmpty(sFName, fname, getResources().getString(R.string.error_empty_fname));
        isEmpty(sLName, lname, getResources().getString(R.string.error_empty_lname));
        isEmpty(sEmail, email, getResources().getString(R.string.error_empty_email));
        emailValidator(sEmail);
        isEmpty(sPassword, password, getResources().getString(R.string.error_empty_password));
        isEmpty(sConfirmPassword, confirmPassword, getResources().getString(R.string.error_match_password));

        passwordValidator(sPassword);

    }


    private void isEmpty(String value, EditText view, String error) {

        if (value.isEmpty()) {

            view.setError(error);
            // put the focus on  view cell again
            view.requestFocus();

            IS_NO_ERROR = false;
        }


    }

    private void passwordValidator(String sPassword) {
        if (!sPassword.matches("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#&()â€“[{}]:;',?/*~$^+=<>]).{8,20}$")) {
            password.setError(getResources().getString(R.string.error_weak_password));
            // put the focus on editTextPassword cell
            password.requestFocus();
            IS_NO_ERROR = false;
            // et
        }
        if (!(sPassword.equals(sConfirmPassword))) {
            confirmPassword.setError(getResources().getString(R.string.error_weak_password));
            // put the focus on editTextPassword cell
            confirmPassword.requestFocus();
            password.requestFocus();
            IS_NO_ERROR = false;
        }


    }


    private void register() {
        Server.getInstance(SignUpActivity.this).post(Request.Method.POST,getPar(), Url.URL_User, 2);


      /*  Server server = new Server(SignUpActivity.this, 2);
        server.post(getPar(), Url.URL_User, 2);*/
        showProgressDialog(SignUpActivity.this, "Waiting ...");
    }

    private Map<String, String> getPar() {
        Map<String, String> parms = new HashMap<String, String>();


        parms.put("Fname", sFName);
        parms.put("Lname", sLName);
        parms.put("email", sEmail);
        parms.put("password", sPassword);
        parms.put("user_group", "user");
        parms.put("op", "SignUp");
        return parms;
    }


    public void emailValidator(String sEmail) {
        Pattern pattern;
        Matcher matcher;
        final String EMAIL_PATTERN = "^[_A-Za-z0-9-]+(\\.[_A-Za-z0-9-]+)*@[A-Za-z0-9]+(\\.[A-Za-z0-9]+)*(\\.[A-Za-z]{2,})$";
        pattern = Pattern.compile(EMAIL_PATTERN);
        matcher = pattern.matcher(sEmail);
        // return matcher.matches();
        if (!matcher.matches() || sEmail.length() < 5) {


            email.setError(getResources().getString(R.string.error_error_email));
            // put the focus on  view cell again
            email.requestFocus();

            IS_NO_ERROR = false;


        }
    }

    @Override
    public void onServerSuccess(int REQUEST_ID, JSONObject jsonObject) {

        hideProgressDialog();
        try {

            // Toast.makeText(getApplicationContext(), jsonObject.getString("msg"), Toast.LENGTH_LONG).show();
            //  String id = jsonObject.getString("id");

            //SessionManager.getInstance(SignUpActivity.this).UserLogin(id,sName,sEmail,"user");
            status = true;

            showSuccessDialog(jsonObject.getString("msg"));


        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onServerError(int REQUEST_ID, String error) {
        hideProgressDialog();
        status = false;
        showFaildDialog(error);
    }

    @Override
    public void onDismiss(DialogInterface dialogInterface) {
        if (status) {
            //create new intent to start MainActivity if sign up user is success
            Intent intent = new Intent(SignUpActivity.this, LogInActivity.class);
            //start MainActivity
            startActivity(intent);
            //close this Activity
            finish();
        }
    }
}








