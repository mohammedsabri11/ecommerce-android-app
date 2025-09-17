package com.birinci.automasyon.admin.fragment;


import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.android.volley.Request;
import com.birinci.automasyon.admin.adapters.AdminsAdapter;
import com.birinci.automasyon.BaseFragment;
import com.birinci.automasyon.Constant;
import com.birinci.automasyon.IResult;
import com.birinci.automasyon.OnFragment;
import com.birinci.automasyon.R;
import com.birinci.automasyon.Server;
import com.birinci.automasyon.Url;
import com.birinci.automasyon.User;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


public class AdminFragment extends BaseFragment implements IResult, AdminsAdapter.UserInterface {
    RecyclerView recyclerView;
    OnFragment fComm;
    AdminsAdapter adminsAdapter;
    int position;
    List<User> userList;

    public AdminFragment() {
        // Required empty public constructor
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof OnFragment)
            fComm = (OnFragment) context;
    }

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        if (activity instanceof OnFragment)
            fComm = (OnFragment) activity;
    }

    public AdminFragment thisFragment() {
        return this;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment

        View view = inflater.inflate(R.layout.fragment_user, container, false);
        recyclerView = view.findViewById(R.id.recycler_view_user);
        recyclerView.setHasFixedSize(true);

        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getContext(), RecyclerView.VERTICAL, false);
        linearLayoutManager.setStackFromEnd(false);
        recyclerView.setLayoutManager(linearLayoutManager);
        LoadAdmins();

        // List<Radiology> radiologiesList = getAllRadiology(EMRID);

        return view;
    }

    public void LoadAdmins() {

        /*Server server = new Server(getActivity());
        server.mResultCallBack = AdminFragment();
        server.post(getParam(), Url.URL_User, Constant.LOAD_ADMIN_LIST);*/
        Server.getInstance(getActivity()).post(Request.Method.GET,getParam(), Url.URL_User+"?op=LoadAdmins", Constant.LOAD_ADMIN_LIST);
        Server.getInstance(getContext()).mResultCallBack = this;
        showProgressDialog(getContext(), getResources().getString(R.string.Loading_message));
    }

    public void deletAdmin(User user) {
        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(getContext());

        String mess = getResources().getString(R.string.confirm_deletion_user_message) + " : " + user.getName();
        alertDialogBuilder.setMessage(mess);
        alertDialogBuilder.setTitle(getResources().getString(R.string.confirm_deletion));
        alertDialogBuilder.setIcon(getResources().getDrawable(R.drawable.ic_error_black_24dp));
        alertDialogBuilder.setPositiveButton("Yes ",
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface arg0, int arg1) {
                        Map<String, String> parm = new HashMap<String, String>();
                        parm.put("AdminId", user.getId());

                        parm.put("op", "deleteAdmin");
                        showProgressDialog(getContext(), getResources().getString(R.string.do_operation_message));
                       /* Server server = new Server(getActivity());
                        server.mResultCallBack = thisFragment();
                        server.post(parm, Url.URL_User, Constant.DELETE_ADMIN);*/
                        Server.getInstance(getActivity()).post(Request.Method.POST,parm, Url.URL_User, Constant.DELETE_ADMIN);
                        Server.getInstance(getContext()).mResultCallBack = thisFragment();


                    }
                });

        alertDialogBuilder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                dialog.dismiss();
            }
        });

        AlertDialog alertDialog = alertDialogBuilder.create();
        alertDialog.show();

    }

    private Map<String, String> getParam() {

        Map<String, String> parm = new HashMap<String, String>();
        parm.put("op", "LoadAdmins");

        return parm;
    }


    @Override
    //implemented interface method onServerSuccess
    //it return  data as json  object
    public void onServerSuccess(int REQUEST_ID, JSONObject jsonObject) {
        //implemented interface method onServerSuccess
        //it return  data as json  object
        hideProgressDialog();
        try {
            // check if result for delete Product 
            if (REQUEST_ID == Constant.DELETE_ADMIN) {
                userList.remove(position);
                adminsAdapter = new AdminsAdapter(getActivity(), userList);
                adminsAdapter.userInterface = this;
                recyclerView.setAdapter(adminsAdapter);
                showSuccessDialog(jsonObject.getString("msg"));
                return;
            }
            userList = new ArrayList<>();
            JSONArray products = jsonObject.getJSONArray("users");

            for (int i = 0; i < products.length(); i++) {

                JSONObject radiology = products.getJSONObject(i);
                String id = radiology.getString("id");
                String first_name = radiology.getString("first_name");
                String last_name = radiology.getString("last_name");
                String status = radiology.getString("email");

                User user = new User(id, first_name + last_name, status);
                userList.add(user);
            }

            adminsAdapter = new AdminsAdapter(getActivity(), userList);
            adminsAdapter.userInterface = this;
            recyclerView.setAdapter(adminsAdapter);

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onServerError(int REQUEST_ID, String error) {
        //implemented interface method onServerError
        //it return  data as String to display
        //   showFaildDialog(error);

        hideProgressDialog();
        if (REQUEST_ID == Constant.DELETE_ADMIN) {
            showFaildDialog(error);
        } else
            Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();


    }


    @Override
    public void onButtonClick(User user, int position) {
        this.position = position;
        deletAdmin(user);

    }

}



