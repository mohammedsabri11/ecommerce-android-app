package com.birinci.automasyon.admin.fragment;


import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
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
import com.birinci.automasyon.admin.adapters.AlternativeProductAdminAdapter;
import com.bumptech.glide.Glide;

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


public class ProducteAlternativeFragment extends BaseFragment implements IResult, AlternativeProductAdminAdapter.ProductInterface {
    private RecyclerView recyclerView;
    private OnFragment fComm;
    private String productId, AlternativeId;
    private List<Product> productList;
    private int position;
    private ProgressBar loadingPB;
    private TextView emptyView;
    public ProducteAlternativeFragment() {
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

    public ProducteAlternativeFragment thisFragment() {
        return this;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment

        View view = inflater.inflate(R.layout.fragment_product_alternative, container, false);
        emptyView = (TextView) view.findViewById(R.id.empty_view);
        emptyView.setOnClickListener(v ->LoadProducts() );
        recyclerView = view.findViewById(R.id.recycler_product_alternative);
        recyclerView.setHasFixedSize(true);
        Product product = (Product) getArguments().getSerializable("product");

        productId = product.getId();

        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getContext(), RecyclerView.VERTICAL, false);
        linearLayoutManager.setStackFromEnd(false);
        recyclerView.setLayoutManager(linearLayoutManager);
        productList = new ArrayList<>();

        TextView productName = view.findViewById(R.id.name);
        productName.setText(product.getName());
        TextView productAbout = view.findViewById(R.id.description);
        productAbout.setText(product.getAbout());
        loadingPB = view.findViewById(R.id.idPBLoading);
        ImageView ProductImageView = view.findViewById(R.id.imageViewProductImage);
       if (!product.getImageName() .equals("default") ) {
           Glide.with(getContext()).load(Url.URL_LOAD_IMAGE + product.getImageName()) .fitCenter().into(ProductImageView);

       }else
           ProductImageView.setImageDrawable(getResources().getDrawable(R.drawable.image_placeholder,null));

        ImageButton add = view.findViewById(R.id.imageButtonAdd);
        add.setOnClickListener(v -> AddAlternativeProduct(product));
        LoadProducts();


        return view;
    }

    public void LoadProducts() {

        // Server serverOperation=   ServerOperation.getInstance(getActivity());
        // serverOperation.mResultCallBack=RadiologyFragment();
    //    showProgressDialog(getContext(), getResources().getString(R.string.Loading_message));
    /*    Server server = new Server(getActivity());
        server.mResultCallBack = ProducteAlternativeFragment();
        server.post(getParam(), Url.URL_ALTERNATIVE_PRODUCT, Constant.LOAD_ALTERNATIVE_PRODUCT_LIST);*/
        Server.getInstance(getActivity()).post(Request.Method.GET,getParam(), Url.URL_ALTERNATIVE_PRODUCT+"?op=GetProductsAlternative&productId="+productId, Constant.LOAD_ALTERNATIVE_PRODUCT_LIST);

        Server.getInstance(getContext()).mResultCallBack = this;
        loadingPB.setVisibility(View.VISIBLE);
    }

    private Map<String, String> getParam() {

        Map<String, String> parm = new HashMap<String, String>();
        parm.put("op", "GetProductsAlternative");
        parm.put("productId", productId);
        return parm;
    }
    public void isEmpty() {
        if (productList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
        }
        else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
        }
    }
    public void deleteProduct(Product product) {
        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(getContext());

        String mess = getResources().getString(R.string.confirm_deletion_message) + " : " + product.getName() + " " + getResources().getString(R.string.from_product_alternative);
        alertDialogBuilder.setMessage(mess);
        alertDialogBuilder.setTitle(getResources().getString(R.string.confirm_deletion));
        alertDialogBuilder.setIcon(getResources().getDrawable(R.drawable.ic_error_black_24dp));
        alertDialogBuilder.setPositiveButton(getResources().getString(R.string.Yes),
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface arg0, int arg1) {
                        Map<String, String> parm = new HashMap<String, String>();
                        parm.put("productId", productId);
                        parm.put("AlternativeId", product.getId());
                        parm.put("op", "deleteProductAlternative");
                        Server.getInstance(getActivity()).post(Request.Method.POST,parm, Url.URL_ALTERNATIVE_PRODUCT, Constant.DELETE_ALTERNATIVE_PRODUCT);
                        Server.getInstance(getContext()).mResultCallBack = thisFragment();
                       /* Server server = new Server(getActivity());
                        server.mResultCallBack = thisFragment();
                        server.post(parm, Url.URL_ALTERNATIVE_PRODUCT, Constant.DELETE_ALTERNATIVE_PRODUCT);*/
                        showProgressDialog(getContext(), getResources().getString(R.string.do_operation_message));

                    }
                });

        alertDialogBuilder.setNegativeButton(getResources().getString(R.string.no), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                dialog.dismiss();
            }
        });

        AlertDialog alertDialog = alertDialogBuilder.create();
        alertDialog.show();

    }

    @Override
    //implemented interface method onServerSuccess
    //it return  data as json  object
    public void onServerSuccess(int REQUEST_ID, JSONObject jsonObject) {
        //implemented interface method onServerSuccess
        //it return  data as json  object
      
        try {
            // declare json object to get profile 
            if (REQUEST_ID == Constant.DELETE_ALTERNATIVE_PRODUCT) {
                hideProgressDialog();
                productList.remove(position);
                AlternativeProductAdminAdapter alternativeProductAdminAdapter = new AlternativeProductAdminAdapter(getActivity(), productList);
                alternativeProductAdminAdapter.productInterface = thisFragment();
                recyclerView.setAdapter(alternativeProductAdminAdapter);
                showSuccessDialog(jsonObject.getString("msg"));
                return;
            }
            loadingPB.setVisibility(View.GONE);
            productList = new ArrayList<>();
            JSONArray products = jsonObject.getJSONArray("products");

            for (int i = 0; i < products.length(); i++) {

                JSONObject radiology = products.getJSONObject(i);


                String id = radiology.getString("id");
                String name = radiology.getString("name");
                String serialNumber = radiology.getString("serialNumber");
                String description = radiology.getString("description");
                String imageURL = radiology.getString("image_name");


                Product product = new Product(id, name, serialNumber, description, imageURL);
                productList.add(product);


            }
            isEmpty();
         
            AlternativeProductAdminAdapter alternativeProductAdminAdapter = new AlternativeProductAdminAdapter(getActivity(), productList);
            alternativeProductAdminAdapter.productInterface = thisFragment();
            recyclerView.setAdapter(alternativeProductAdminAdapter);

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onServerError(int REQUEST_ID, String error) {
        //implemented interface method onServerError
        //it return  data as String to display
        //   showFaildDialog(error);
      
        if (REQUEST_ID == Constant.DELETE_ALTERNATIVE_PRODUCT) {
            hideProgressDialog();
            showFaildDialog(error);
        } else
        {    loadingPB.setVisibility(View.GONE);
            isEmpty();
            emptyView.setText(error);
            Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onButtonClick(Product product, int op, int position) {

        this.position = position;
        deleteProduct(product);

    }

    public void AddAlternativeProduct(Product product) {

        fComm.onItemClick(product, Constant.ADD_ALTERNATIVE_PRODUCT);


    }
}



