package com.birinci.automasyon.admin.fragment;


import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.android.volley.Request;
import com.birinci.automasyon.BaseFragment;
import com.birinci.automasyon.Constant;
import com.birinci.automasyon.IResult;
import com.birinci.automasyon.OnFragment;
import com.birinci.automasyon.Product;
import com.birinci.automasyon.R;
import com.birinci.automasyon.Server;
import com.birinci.automasyon.Url;
import com.birinci.automasyon.admin.adapters.ProductAdapter;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.appcompat.app.AlertDialog;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


public class ProductFragment2 extends BaseFragment implements IResult, ProductAdapter.ProductInterface {
    //RecyclerView recyclerView;
    OnFragment fComm;
    ProductAdapter productAdapter;
    List<Product> productList;
    boolean status = false;
    int position;
    // creating a variable for our page and limit as 2
    // as our api is having highest limit as 2 so
    // we are setting a limit = 2
    int page = 0, limit = 2;
    private RecyclerView recyclerView;
    private ProgressBar loadingPB;
    private NestedScrollView nestedSV;

    public ProductFragment2() {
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

    public ProductFragment2 thisFragment() {
        return this;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment

        View view = inflater.inflate(R.layout.activity_main2, container, false);
        productList = new ArrayList<>();

        // initializing our views.
        recyclerView = view.findViewById(R.id.idRVUsers);
        loadingPB = view.findViewById(R.id.idPBLoading);
        nestedSV = view.findViewById(R.id.idNestedSV);


        // LoadProducts();
        // calling a method to load our api.
        getDataFromAPI(page, limit);

        // adding on scroll change listener method for our nested scroll view.
        nestedSV.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
            @Override
            public void onScrollChange(NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                // on scroll change we are checking when users scroll as bottom.
                if (scrollY == v.getChildAt(0).getMeasuredHeight() - v.getMeasuredHeight()) {
                    // in this method we are incrementing page number,
                    // making progress bar visible and calling get data method.
                    page++;
                    loadingPB.setVisibility(View.VISIBLE);
                    getDataFromAPI(page, limit);
                }
            }
        });
        // List<Radiology> radiologiesList = getAllRadiology(EMRID);

        return view;
    }

    private void getDataFromAPI(int page, int limit) {
        if (page > limit) {
            // checking if the page number is greater than limit.
            // displaying toast message in this case when page>limit.
            Toast.makeText(getContext(), "That's all the data..", Toast.LENGTH_SHORT).show();

            // hiding our progress bar.
            loadingPB.setVisibility(View.GONE);
            return;
        }

        // Server serverOperation=   ServerOperation.getInstance(getActivity());
        // serverOperation.mResultCallBack=RadiologyFragment();

       /* Server server = new Server(getActivity());
        server.mResultCallBack = thisFragment();
        server.post(getParam(page), Url.URL_PRODUCT, 2);*/
        // showProgressDialog(getContext(),"Waiting ...");
        Server.getInstance(getActivity()).post(Request.Method.GET,getParam(page), Url.URL_PRODUCT+"?op=GetProducts&page="+String.valueOf(page), Constant.LOAD_PRODUCT_LIST);
        Server.getInstance(getContext()).mResultCallBack = this;

    }

    public void deleteProduct(Product product) {
        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(getContext());

        String mess = getResources().getString(R.string.confirm_deletion_message);
        alertDialogBuilder.setMessage(mess);
        alertDialogBuilder.setTitle(getResources().getString(R.string.confirm_deletion));
        alertDialogBuilder.setIcon(getResources().getDrawable(R.drawable.ic_error_black_24dp));
        alertDialogBuilder.setPositiveButton("Yes ",
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface arg0, int arg1) {
                        Map<String, String> parm = new HashMap<String, String>();
                        parm.put("ID", product.getId());

                        parm.put("op", "deleteProduct");
                        Server.getInstance(getActivity()).post(Request.Method.POST,parm, Url.URL_PRODUCT, Constant.DELETE_PRODUCT);
                        Server.getInstance(getContext()).mResultCallBack = thisFragment();
                       /* Server server = new Server(getActivity());
                        server.mResultCallBack = ProductFragment();
                        server.post(parm, Url.URL_PRODUCT, 255);*/
                        showProgressDialog(getContext(), getResources().getString(R.string.do_operation_message));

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

    private Map<String, String> getParam(int mPage) {

        Map<String, String> parm = new HashMap<String, String>();
        parm.put("op", "GetProducts");
        parm.put("page", String.valueOf(mPage));
        return parm;
    }


    @Override
    //implemented interface method onServerSuccess
    //it return  data as json  object
    public void onServerSuccess(int REQUEST_ID, JSONObject jsonObject) {
        //implemented interface method onServerSuccess
        //it return  data as json  object
        // 
        try {
            // check if result for delete Product 
            if (REQUEST_ID ==  Constant.DELETE_PRODUCT) {
                hideProgressDialog();
                productList.remove(position);
                productAdapter = new ProductAdapter(getActivity(), productList);
                productAdapter.productInterface = thisFragment();
                recyclerView.setAdapter(productAdapter);
                showSuccessDialog(jsonObject.getString("msg"));
                return;
            }

            JSONArray products = jsonObject.getJSONArray("products");

            for (int i = 0; i < products.length(); i++) {

                JSONObject product = products.getJSONObject(i);

                Product productModel = new Product(product.getString("id"), product.getString("name"), product.getString("serialNumber"), product.getString("description"), product.getString("image_name"));
                productList.add(productModel);
                // passing array list to our adapter class.
                productAdapter = new ProductAdapter(getActivity(), productList);
                productAdapter.productInterface = thisFragment();
                // setting layout manager to our recycler view.
                recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

                // setting adapter to our recycler view.
                recyclerView.setAdapter(productAdapter);
            }

            /*productAdapter = new ProductAdapter(getActivity(), productList);
            productAdapter.productInterface=ProductFragment();
            recyclerView.setAdapter(productAdapter);*/

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onServerError(int REQUEST_ID, String error) {
        //implemented interface method onServerError
        //it return  data as String to display
        //   showFaildDialog(error);
        status = false;
        //  

        if (REQUEST_ID == 255) {
            hideProgressDialog();
            showFaildDialog(error);
            return;
        } else
            Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();

    }

  



    @Override
    public void onButtonClick(Product product, int op, int position) {

        switch (op) {

            case Constant.DELETE_PRODUCT:
                this.position = position;
                deleteProduct(product);

                break;
                
            case Constant.VIEW_ALTERNATIVE_PRODUCT_LIST:
                fComm.onItemClick(product, Constant.VIEW_ALTERNATIVE_PRODUCT_LIST);
                break;
                
            default:
                break;
        }
    }

}



