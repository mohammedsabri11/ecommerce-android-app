package com.birinci.automasyon.admin.fragment;


import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.birinci.automasyon.BaseFragment;
import com.birinci.automasyon.Constant;
import com.birinci.automasyon.IResult;
import com.birinci.automasyon.OnFragment;
import com.birinci.automasyon.Product;
import com.birinci.automasyon.admin.adapters.ProductAdapter;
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

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


public class ProductFragment extends BaseFragment implements IResult, ProductAdapter.ProductInterface,SearchView.OnQueryTextListener, MenuItem.OnActionExpandListener {
    private RecyclerView recyclerView;
    private OnFragment fComm;
    private ProductAdapter productAdapter;
    private List<Product> productList;
    private TextView emptyView;
    private int position;
    private ProgressBar loadingPB;
    public ProductFragment() {
        // Required empty public constructor
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mContext = getActivity();
        setHasOptionsMenu(true);
       // populateList();
        LoadProducts();
    }
    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.search_menu, menu);
        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        searchView.setOnQueryTextListener(this);
        searchView.setQueryHint("Search");

        super.onCreateOptionsMenu(menu, inflater);

        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public boolean onQueryTextSubmit(String query) {
        return true;
    }

    @Override
    public boolean onQueryTextChange(String newText) {
        if (newText == null || newText.trim().isEmpty()) {
            resetSearch();
            return false;
        }

        List<Product> filteredValues = new ArrayList<Product>(productList);
        for (Product value : productList) {
            if (!value.getName().toLowerCase().contains(newText.toLowerCase())) {
                filteredValues.remove(value);
            }
        }
        productAdapter = new ProductAdapter(getActivity(), filteredValues);
        productAdapter.productInterface = ProductFragment();
        recyclerView.setAdapter(productAdapter);
        

        return false;
    }

    public void resetSearch() {
        productAdapter = new ProductAdapter(getActivity(), productList);
        productAdapter.productInterface = ProductFragment();
        recyclerView.setAdapter(productAdapter);
    }

    @Override
    public boolean onMenuItemActionExpand(MenuItem item) {
        return true;
    }

    @Override
    public boolean onMenuItemActionCollapse(MenuItem item) {
        return true;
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

    public ProductFragment ProductFragment() {
        return this;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment

        View view = inflater.inflate(R.layout.fragment_product, container, false);
        initView(view);
       
      
        productList = new ArrayList<>();
      

        return view;
    }
    private View initView(View view) {
        recyclerView = view.findViewById(R.id.recycler_view_product);
        recyclerView.setHasFixedSize(true);

        loadingPB = view.findViewById(R.id.idPBLoading);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getContext(), RecyclerView.VERTICAL, false);
        linearLayoutManager.setStackFromEnd(false);
        recyclerView.setLayoutManager(linearLayoutManager);
      
        emptyView = (TextView) view.findViewById(R.id.empty_view);
        emptyView.setOnClickListener(v ->LoadProducts() );
        return view; 
    }
    
    public void LoadProducts() {

        // Server serverOperation=   ServerOperation.getInstance(getActivity());
        // serverOperation.mResultCallBack=RadiologyFragment();
      //  Server.getInstance(getContext(), ProductFragment()).mResultCallBack = ProductFragment();
     //  Server.getInstance(getActivity(), ProductFragment()).post(Request.Method.GET,getParam(), Url.URL_PRODUCT, Constant.LOAD_PRODUCT_LIST);
        Server.getInstance(getActivity()).post(Request.Method.GET,getParam(), Url.URL_PRODUCT+"?op=GetProducts", Constant.LOAD_PRODUCT_LIST);

        Server.getInstance(getContext()).mResultCallBack = ProductFragment();
        Server.getInstance(getContext()).mResultCallBack = this;
        //   Server.getInstance(getActivity()).mResultCallBack = ProductFragment();
       // server.
      //  loadingPB.setVisibility(View.VISIBLE);
       // showProgressDialog(getContext(), "Waiting ...");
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
                        Server.getInstance(getActivity()).mResultCallBack = ProductFragment();
                        /*Server server = new Server(getActivity());
                        server.mResultCallBack = ProductFragment();
                        server.post(parm, Url.URL_PRODUCT, Constant.DELETE_PRODUCT);*/
                        showProgressDialog(getActivity(), getResources().getString(R.string.do_operation_message));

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
    public void productDeletionConfirm(Product product){  
       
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
                        Server.getInstance(getActivity()).mResultCallBack = ProductFragment();
                        /*Server server = new Server(getActivity());
                        server.mResultCallBack = ProductFragment();
                        server.post(parm, Url.URL_PRODUCT, Constant.DELETE_PRODUCT);*/
                        showProgressDialog(getActivity(), getResources().getString(R.string.do_operation_message));

                    }
                });

        alertDialogBuilder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                dialog.dismiss();
            }
        });

        AlertDialog alertDialog = alertDialogBuilder.create();
        alertDialog.show(); }
    private Map<String, String> getParam() {

        Map<String, String> parm = new HashMap<String, String>();
        parm.put("op", "GetProducts");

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
    @Override
    //implemented interface method onServerSuccess
    //it return  data as json  object
    public void onServerSuccess(int REQUEST_ID, JSONObject jsonObject) {
        //implemented interface method onServerSuccess
        //it return  data as json  object
        
        try {
            // check if result for delete Product 
            if (REQUEST_ID == Constant.DELETE_PRODUCT) {
                hideProgressDialog();
               /* productList.remove(position);
                productAdapter = new ProductAdapter(getActivity(), productList);
                productAdapter.productInterface = ProductFragment();
                recyclerView.setAdapter(productAdapter);*/
                productAdapter.removeAt(position);
                showSuccessDialog(jsonObject.getString("msg"));
                return;
            }
            loadingPB.setVisibility(View.GONE);
       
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
            productAdapter = new ProductAdapter(getActivity(), productList);
            productAdapter.productInterface = ProductFragment();
            recyclerView.setAdapter(productAdapter);
            productAdapter.imageLoader=  Server.getInstance(getActivity()).getImageLoader();

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onServerError(int REQUEST_ID, String error) {
        //implemented interface method onServerError
        //it return  data as String to display
        //   showFaildDialog(error);
    
       

        if (REQUEST_ID == Constant.DELETE_PRODUCT) {
            hideProgressDialog();
            showFaildDialog(error);
            return;
        } else{
            loadingPB.setVisibility(View.GONE);
            isEmpty();
            emptyView.setText(error);
            Toast.makeText(getActivity(), error, Toast.LENGTH_SHORT).show();
        }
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



