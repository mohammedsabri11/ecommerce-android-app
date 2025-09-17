package com.birinci.automasyon.user.fragments;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.android.volley.Request;
import com.birinci.automasyon.user.adapters.AlternativeProductAdapter;
import com.birinci.automasyon.BaseFragment;
import com.birinci.automasyon.IResult;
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

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class SearchFragment extends BaseFragment implements IResult {
    RecyclerView recyclerView;

    String product = null;


    public SearchFragment() {
        // Required empty public constructor
    }

    public SearchFragment thisFragment() {
        return this;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_search, container, false);
        recyclerView = view.findViewById(R.id.recycler_product_alternative);
        recyclerView.setHasFixedSize(true);

        product = getArguments().getString("product");

        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getContext(), RecyclerView.VERTICAL, false);
        linearLayoutManager.setStackFromEnd(false);
        recyclerView.setLayoutManager(linearLayoutManager);
        LoadProducts(product);
        return view;
    }


    public void LoadProducts(String productSearch) {

        // Server serverOperation=   ServerOperation.getInstance(getActivity());
        // serverOperation.mResultCallBack=RadiologyFragment();

/*        Server server = new Server(getActivity());laceholder
        server.mResultCallBack = SearchFragment();
        server.post(getParam(productSearch), Url.URL_ALTERNATIVE_PRODUCT, 2);*/
        Server.getInstance(getActivity()).post(Request.Method.POST,getParam(productSearch), Url.URL_ALTERNATIVE_PRODUCT, 2);
        Server.getInstance(getContext()).mResultCallBack = this;

        showProgressDialog(getContext(), "Wait For Result");
    }

    private Map<String, String> getParam(String productSearch) {

        Map<String, String> parm = new HashMap<String, String>();
        parm.put("product", productSearch);
        parm.put("op", "SearchProduct");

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
            // declare json object to get profile 

            List<Product> productList = new ArrayList<>();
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

            AlternativeProductAdapter productAdapter = new AlternativeProductAdapter(getActivity(), productList);
            //productAdapter.productInterface=ScanFragment();
            recyclerView.setAdapter(productAdapter);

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
        Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();

    }

}


