package com.birinci.automasyon.admin.fragment;


import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import com.android.volley.Request;
import com.birinci.automasyon.BaseFragment;
import com.birinci.automasyon.Constant;
import com.birinci.automasyon.IResult;
import com.birinci.automasyon.OnFragment;
import com.birinci.automasyon.Product;
import com.birinci.automasyon.R;
import com.birinci.automasyon.Server;
import com.birinci.automasyon.Url;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AddProductAlternativeFragment2 extends BaseFragment implements IResult {

    List<Product> productList;
    String productId, AlternativeId;
    OnFragment fComm;
    Product product = null;
  
    Spinner productSpinner;
    ArrayAdapter<Product> productArrayAdapter;
    private AdapterView.OnItemSelectedListener productSpinner_listener = new AdapterView.OnItemSelectedListener() {
        @Override
        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
            //healthCenterID=medicalCenterList.get(position).getORGId();
            if (position != 0) {
                AlternativeId = productList.get(position).getId();
            } else
                AlternativeId = "";

        }


        @Override
        public void onNothingSelected(AdapterView<?> parent) {

        }
    };


    public AddProductAlternativeFragment2() {
        // Required empty public constructor
    }

    public AddProductAlternativeFragment2 thisFragment() {
        return this;
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof OnFragment)
            fComm = (OnFragment) context;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_assign_alternative, container, false);
        TextView productName = view.findViewById(R.id.textTextProductID);
        productSpinner = (Spinner) view.findViewById(R.id.spinnerProducts);


        product = (Product) getArguments().getSerializable("product");
        productName.setText(product.getName());
        productId = product.getId();
        LoadProducts();
        productList = new ArrayList<>();
        productArrayAdapter = new ArrayAdapter<Product>(getContext(), R.layout.simple_spinner_dropdown_item, productList);
        productArrayAdapter.setDropDownViewResource(R.layout.simple_spinner_dropdown_item);
        productSpinner.setAdapter(productArrayAdapter);
        productSpinner.setOnItemSelectedListener(productSpinner_listener);
        Button buttonSave = view.findViewById(R.id.buttonSave);

        buttonSave.setOnClickListener(v -> saveProducts());
        return view;
    }

    public void saveProducts() {
        if (!isEmpty(productSpinner, "please selcet Alternative product")) {
            Map<String, String> parm = new HashMap<String, String>();
            parm.put("productId", productId);
            parm.put("AlternativeId", AlternativeId);
            parm.put("op", "AssignAlternative");
            Server.getInstance(getActivity()).post(Request.Method.POST,parm, Url.URL_ALTERNATIVE_PRODUCT, Constant.ADD_ALTERNATIVE_PRODUCT);
            Server.getInstance(getContext()).mResultCallBack = this;
         /*   Server server = new Server(getActivity());
            server.mResultCallBack = SearchFragment();
            server.post(parm, Url.URL_ALTERNATIVE_PRODUCT, 255);*/
            showProgressDialog(getContext(), getResources().getString(R.string.do_operation_message));
        }

    }

    public boolean isEmpty(Spinner view, String error) {

        if (AlternativeId.isEmpty() || AlternativeId == null) {
            ((TextView) view.getSelectedView()).setError(error);
            view.requestFocus();
            return true;
        }
        return false;
    }

    public void LoadProducts() {

        Map<String, String> parm = new HashMap<String, String>();
        parm.put("productId", productId);
        parm.put("op", "GetProducts");

        /*Server server = new Server(getActivity());
        server.mResultCallBack = SearchFragment();
        server.post(parm, Url.URL_ALTERNATIVE_PRODUCT, 2);*/
        Server.getInstance(getActivity()).post(Request.Method.GET,parm, Url.URL_ALTERNATIVE_PRODUCT+"?op=GetProducts&productId"+productId, Constant.LOAD_ALTERNATIVE_PRODUCT_LIST);
        Server.getInstance(getContext()).mResultCallBack = this;
        showProgressDialog(getContext(), "Waiting ...");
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
            if (REQUEST_ID ==  Constant.ADD_ALTERNATIVE_PRODUCT) {
                
                showSuccessDialog(jsonObject.getString("msg"));
                return;
            }

            productList = new ArrayList<>();
            productList.add(new Product("", "select Product", "", ""));
            JSONArray products = jsonObject.getJSONArray("products");

            for (int i = 0; i < products.length(); i++) {

                JSONObject radiology = products.getJSONObject(i);


                String id = radiology.getString("id");
                String name = radiology.getString("name");

                String description = radiology.getString("description");
                String imageURL = radiology.getString("image_name");


                Product product = new Product(id, name, description, imageURL);
                productList.add(product);


            }
            productArrayAdapter = new ArrayAdapter<Product>(getContext(), R.layout.simple_spinner_dropdown_item, productList);
            productArrayAdapter.setDropDownViewResource(R.layout.simple_spinner_dropdown_item);
            productSpinner.setAdapter(productArrayAdapter);
            productSpinner.setOnItemSelectedListener(productSpinner_listener);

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
        //  Toast.makeText(getContext(),error,Toast.LENGTH_SHORT).show();

    }

    @Override
    public void onDismiss(DialogInterface dialogInterface) {
       
            fComm.onItemClick(product, 34);
        
    }
}


