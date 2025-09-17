package com.birinci.automasyon.admin.fragment;


import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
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
import com.birinci.automasyon.admin.MainActivity;
import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;


public class AddProductFragment1 extends BaseFragment implements View.OnClickListener, IResult {
    
    ImageView imageViewSite;
    EditText editTextProductName, editTextDescription, editTextSerialNumber;
    //  TextView textViewProductBaracode;
    String productId="",productAlName="",Name = "", about = "", imageName = "",image="", SerialNumber = "", productQr = "";
    Bitmap bitmap = null;
    Spinner productSpinner;
    ArrayAdapter<Product> productArrayAdapter;
    List<Product> productList;
    boolean IS_NO_ERROR;
    OnFragment fComm;
    private AdapterView.OnItemSelectedListener productSpinner_listener = new AdapterView.OnItemSelectedListener() {
        @Override
        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
            //healthCenterID=medicalCenterList.get(position).getORGId();
            if (position != 0) {
                productId = productList.get(position).getId();
                productAlName= productList.get(position).getName();
            } else
                productId = "";
            

        }


        @Override
        public void onNothingSelected(AdapterView<?> parent) {

        }
    };

    private final ActivityResultLauncher<Intent> launcher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK
                        && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    try {
                        Context applicationContext = MainActivity.getContextOfApplication();
                        bitmap = MediaStore.Images.Media.getBitmap(applicationContext.getContentResolver(), uri);
                        imageViewSite.setImageBitmap(bitmap);

                    } catch (IOException e) {
                        e.printStackTrace();
                        Toast.makeText(getContext(), getResources().getString(R.string.error_select_image), Toast.LENGTH_SHORT).show();

                    }
                    //use photoUri here
                }
            }
    );

   
    public AddProductFragment1() {
        // Required empty public constructor
    }

    public AddProductFragment1 thisFragment() {
        return this;
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        Activity a;
        if (context instanceof Activity)
            fComm = (MainActivity) context;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment

        View view = inflater.inflate(R.layout.fragment_add_product, container, false);

        imageViewSite = view.findViewById(R.id.imageViewSite);
        editTextProductName = view.findViewById(R.id.editTextProductName);
        editTextDescription = view.findViewById(R.id.editTextDescription);
        editTextSerialNumber = view.findViewById(R.id.editTextSerialNumber);
        productSpinner = (Spinner) view.findViewById(R.id.spinnerAlternativeProducts);
        productList = new ArrayList<>();
        productList.add(new Product("", getResources().getString(R.string.select_product), "", ""));
        productArrayAdapter = new ArrayAdapter<Product>(getContext(), R.layout.simple_spinner_dropdown_item, productList);
        productArrayAdapter.setDropDownViewResource(R.layout.simple_spinner_dropdown_item);
        productSpinner.setAdapter(productArrayAdapter);
        productSpinner.setOnItemSelectedListener(productSpinner_listener);
        LoadProducts();
       
        //  textViewProductBaracode= view.findViewById(R.id.textViewProductBaracode);
        view.findViewById(R.id.buttonChooseImage).setOnClickListener(this);

//        view.findViewById(R.id.textViewProductBaracode).setOnClickListener(this);
        view.findViewById(R.id.buttonSave).setOnClickListener(this);
       // view.findViewById(R.id.add_remove_icon).setOnClickListener(this);
        return view;
    }
    public void LoadProducts() {

  /*      Server server = new Server(getActivity());
        server.mResultCallBack = thisFragment();*/
        
        Map<String, String> parm = new HashMap<String, String>();
        parm.put("op", "GetProducts");
   /*     server.post(parm, Url.URL_PRODUCT, Constant.LOAD_PRODUCT_LIST);*/
        Server.getInstance(getActivity()).post(Request.Method.GET,parm, Url.URL_PRODUCT+"?op=GetProducts", Constant.LOAD_PRODUCT_LIST);
        Server.getInstance(getContext()).mResultCallBack = this;
        // showProgressDialog(getContext(), "Waiting ...");
    }
  
    public Bitmap generateBarcodeFromFragment() {
        Bitmap bitmap=null;
        try {
           
                BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
                bitmap = barcodeEncoder.encodeBitmap(SerialNumber, BarcodeFormat.QR_CODE, 400, 400);
                productQr = SerialNumber;
                //imageViewQrCode.setImageBitmap(bitmap);
          
        } catch (Exception e) {
            Toast.makeText(getContext(), e.getMessage(), Toast.LENGTH_LONG).show();

        }
        return bitmap;
    }

    private void selectImage() {

        Intent intent = new Intent(Intent.ACTION_PICK,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        // startActivityForResult(Intent.createChooser(intent, "اختيار صورة!"), PICK_FILE_REQUEST);
        //  Intent.createChooser(intent, "اختيار صورة!"), PICK_FILE_REQUEST
        launcher.launch(Intent.createChooser(intent, "Choose Image!"));
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.buttonChooseImage) {
            selectImage();
        } else if (v.getId() == R.id.buttonSave) {
            isValidate();
            if ( IS_NO_ERROR) {

                operationConfirm();

            }
        } 
    }

    private void addPProduct() {

       /* Server server = new Server(getContext());
        server.mResultCallBack = AddProductFragment();
        server.post(getPar(), Url.URL_ALTERNATIVE_PRODUCT, 2);*/
        Server.getInstance(getActivity()).post(Request.Method.POST,getPar(), Url.URL_PRODUCT, Constant.ADD_PRODUCT);
        Server.getInstance(getContext()).mResultCallBack = this;
        showProgressDialog(getContext(), getResources().getString(R.string.do_operation_message));
    }

    protected Map<String, String> getPar() {
        Map<String, String> parms = new HashMap<String, String>();

        if (bitmap != null) {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream);
            image = Base64.encodeToString(byteArrayOutputStream.toByteArray(), Base64.DEFAULT);
            imageName = String.valueOf(Calendar.getInstance().getTimeInMillis())+".jpg";
        }else
            image="";
            
        parms.put("image", image);
        parms.put("ProductName", Name);
        parms.put("Description", about);
        parms.put("SerialNumber", SerialNumber);
        parms.put("productQr", productQr);
        parms.put("name", imageName);
        parms.put("op", "AddProduct2");
        parms.put("productId", productId);
        return parms;
    }

    private void isEmpty(String value, TextView view, String error) {

        if (value.isEmpty()) {

            view.setError(error);
            // put the focus on  view cell again
            view.requestFocus();

            IS_NO_ERROR = false;
        }


    }

    private void isEmpty(String value, EditText view, String error) {

        if (value.isEmpty()) {

            view.setError(error);
            // put the focus on  view cell again
            view.requestFocus();

            IS_NO_ERROR = false;
        }


    }

    private void isValidate() {
        IS_NO_ERROR = true;
        Name = editTextProductName.getText().toString();
        about = editTextDescription.getText().toString();
        SerialNumber = editTextSerialNumber.getText().toString();
        productQr=SerialNumber;
        if (productQr.isEmpty()) {
            IS_NO_ERROR = false;
            Toast.makeText(getContext(), getResources().getString(R.string.error_empty_baracode), Toast.LENGTH_SHORT).show();

        }
        //isEmpty(productQr, textViewProductBaracode, getResources().getString(R.string.error_empty_baracode));
        isEmpty(Name, editTextProductName, getResources().getString(R.string.error_empty_product_name));
        if (about.isEmpty()) {
           // String  m=  getResources().getString(R.string.no_description).toString();
            about=getResources().getString(R.string.no_description);
        }
        if (productId.isEmpty()) {
            // String  m=  getResources().getString(R.string.no_description).toString();
            productAlName=getResources().getString(R.string.no_product_al_set);
        }
        // isEmpty(about, editTextDescription, getResources().getString(R.string.error_empty_product_description));
        
        isEmpty(SerialNumber, editTextSerialNumber, getResources().getString(R.string.error_empty_serial_number));


    }

    @Override
    public void onServerSuccess(int REQUEST_ID, JSONObject jsonObject) {
        hideProgressDialog();
        
        try {

            //showSuccessDialog(jsonObject.getString("msg"));
            if (REQUEST_ID == Constant.ADD_PRODUCT) {
               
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

            //   Toast.makeText(getContext(),jsonObject.getString("msg"),Toast.LENGTH_SHORT).show();
        } catch (JSONException e) {
            e.printStackTrace();
        }

    }
    public void operationConfirm() {

        final Dialog dialog;
        dialog = new Dialog(getContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        dialog.setContentView(R.layout.add_product_confirm);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        ImageView imageViewQrCode = (ImageView)  dialog.findViewById(R.id.productQrCode);
        imageViewQrCode.setImageBitmap(generateBarcodeFromFragment());
        ImageView productImage = (ImageView)  dialog.findViewById(R.id.productImage);
        if (bitmap != null) {
            productImage.setImageBitmap(bitmap);   
        }else
            productImage.setImageDrawable(getResources().getDrawable(R.drawable.image_placeholder,null));
      //  TextView textViewMessage = (TextView) dialog.findViewById(R.id.details);
        ((TextView) dialog.findViewById(R.id.pName)).setText(Name);
        ((TextView) dialog.findViewById(R.id.pSerial_Number)).setText(SerialNumber);
        ((TextView) dialog.findViewById(R.id.pDesc)).setText(about);
        ((TextView) dialog.findViewById(R.id.pAlName)).setText(productAlName);
        /*String details=getResources().getString(R.string.commponent_name)+" :\n"+Name
                +"\n\n" +getResources().getString(R.string.Serial_Number)+" :\n"+SerialNumber
                +"\n\n"+getResources().getString(R.string.commponent_desc)+" :\n"+about
                +"\n\n"+getResources().getString(R.string.product_alternative_2)+" :\n"+productAlName;
               
        textViewMessage.setText(details);*/
        dialog.setCancelable(true);
        dialog.findViewById(R.id.buttonSave).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addPProduct();
                dialog.dismiss();
            }
        });
        dialog.findViewById(R.id.buttonBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //startActivity(new Intent(BaseActivity.this,MainActivity.class));
                dialog.dismiss();
            }
        });
       // dialog.setOnDismissListener(this);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
        Window window = dialog.getWindow();
        window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

    }

    @Override
    public void onServerError(int REQUEST_ID, String error) {
    
        hideProgressDialog();

        // Toast.makeText(getContext(),error,Toast.LENGTH_SHORT).show();
        if (REQUEST_ID ==  Constant.ADD_PRODUCT) {
            showFaildDialog(error);
        }
       
    }

    @Override
    public void onDismiss(DialogInterface dialogInterface) {

       
            fComm.onItemClick("hi");
        
    }

}


