package com.birinci.automasyon.admin.fragment;


import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import com.android.volley.Request;
import com.birinci.automasyon.BaseFragment;
import com.birinci.automasyon.Constant;
import com.birinci.automasyon.IResult;
import com.birinci.automasyon.R;
import com.birinci.automasyon.Server;
import com.birinci.automasyon.Url;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AddAdminFragment extends BaseFragment implements View.OnClickListener, IResult {
    EditText fname, lname, email, password, confirmPassword;

    String sFName, sLName, sEmail, sPassword, sConfirmPassword;
    boolean IS_NO_ERROR;
   

    //   OnFragment fComm;

    public AddAdminFragment() {
        // Required empty public constructor
    }

    public AddAdminFragment thisFragment() {
        return this;
    }
   /* @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        Activity a;
        if (context instanceof Activity)
            fComm = (MainActivity) context;
    }*/


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment

        View view = inflater.inflate(R.layout.fragment_add_admin, container, false);

        view = init(view);
        return view;
    }

    private View init(View view) {
        fname = view.findViewById(R.id.editTextFName);
        lname = view.findViewById(R.id.editTextLName);
        email = view.findViewById(R.id.editTextEmail);
        password = view.findViewById(R.id.editTextPassword);
        confirmPassword = view.findViewById(R.id.editTextConfirmPassword);
        view.findViewById(R.id.buttonRegister).setOnClickListener(this);
        //findViewById(R.id.textViewLogIn).setOnClickListener(this);
        return view;
    }


    private void register() {

        Server.getInstance(getActivity()).post(Request.Method.POST,getPar(), Url.URL_User, Constant.ADD_ADMIN);
        Server.getInstance(getContext()).mResultCallBack = this;
     /*   Server server = new Server(getContext());
        server.mResultCallBack = AddAdminFragment();
        server.post(getPar(), Url.URL_User, 2);*/
        showProgressDialog(getContext(), getResources().getString(R.string.do_operation_message));
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.buttonRegister) {
            isValidate();

            if (IS_NO_ERROR)

            {

                register();
            }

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


    private Map<String, String> getPar() {
        Map<String, String> parms = new HashMap<String, String>();
        parms.put("Fname", sFName);
        parms.put("Lname", sLName);
        parms.put("email", sEmail);
        parms.put("password", sPassword);
        parms.put("user_group", "admin");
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
         

            showSuccessDialog(jsonObject.getString("msg"));
            reset();


        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onServerError(int REQUEST_ID, String error) {
        hideProgressDialog();
      
        showFaildDialog(error);
    }

    @Override
    public void onDismiss(DialogInterface dialogInterface) {
    
            //create new intent to start MainActivity if sign up user is success
            // Intent intent = new Intent(getContext(), );
            //start MainActivity
            // startActivity(intent);
            //close this Activity
            //  finish();
        reset();
    }

    private void reset() {
        IS_NO_ERROR = true;
        fname.setText("");
        lname.setText("");
        confirmPassword.setText("");
        email.setText("");
        password.setText("");
    }

}


