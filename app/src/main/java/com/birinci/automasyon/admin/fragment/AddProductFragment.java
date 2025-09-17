package com.birinci.automasyon.admin.fragment;


import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.birinci.automasyon.BaseFragment;
import com.birinci.automasyon.Constant;
import com.birinci.automasyon.IResult;
import com.birinci.automasyon.admin.MainActivity;
import com.birinci.automasyon.OnFragment;
import com.birinci.automasyon.R;
import com.birinci.automasyon.Server;
import com.birinci.automasyon.Url;
import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;


public class AddProductFragment extends BaseFragment implements View.OnClickListener, IResult {
    private final ActivityResultLauncher<ScanOptions> fragmentLauncher = registerForActivityResult(new ScanContract(),
            result -> {
                if (result.getContents() == null) {
                    Toast.makeText(getContext(), "Cancelled from fragment", Toast.LENGTH_LONG).show();
                } else {
                    productQr = result.getContents();
                    // textViewProductBaracode.setText(result.getContents());
                    // LoadProducts();
                    //Toast.makeText(getContext(), "Scanned from fragment: " + result.getContents(), Toast.LENGTH_LONG).show();
                }
            });
    ImageView imageViewSite, imageViewQrCode;
    EditText editTextProductName, editTextDescription, editTextSerialNumber;
    //  TextView textViewProductBaracode;
    String Name = "", about = "", imageName = "", SerialNumber = "", productQr = "";
    Bitmap bitmap = null;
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
    boolean IS_NO_ERROR;
    OnFragment fComm;
 
    public AddProductFragment() {
        // Required empty public constructor
    }

    public AddProductFragment thisFragment() {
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

        View view = inflater.inflate(R.layout.activity_add_product, container, false);

        imageViewSite = view.findViewById(R.id.imageViewSite);
        editTextProductName = view.findViewById(R.id.editTextProductName);
        editTextDescription = view.findViewById(R.id.editTextDescription);
        editTextSerialNumber = view.findViewById(R.id.editTextSerialNumber);
        imageViewQrCode = (ImageView) view.findViewById(R.id.qrCode);
        //  textViewProductBaracode= view.findViewById(R.id.textViewProductBaracode);
        view.findViewById(R.id.buttonChooseImage).setOnClickListener(this);

//        view.findViewById(R.id.textViewProductBaracode).setOnClickListener(this);
        view.findViewById(R.id.buttonSave).setOnClickListener(this);
        view.findViewById(R.id.add_remove_icon).setOnClickListener(this);
        return view;
    }

    public void scanFromFragment() {
        fragmentLauncher.launch(new ScanOptions());
    }

    public void generateBarcodeFromFragment() {
        try {
            SerialNumber = editTextSerialNumber.getText().toString();
            if (!SerialNumber.isEmpty()) {
                BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
                Bitmap bitmap = barcodeEncoder.encodeBitmap(SerialNumber, BarcodeFormat.QR_CODE, 400, 400);
                productQr = SerialNumber;
                imageViewQrCode.setImageBitmap(bitmap);
            } else
                Toast.makeText(getContext(), "enter product serial number first", Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            Toast.makeText(getContext(), e.getMessage(), Toast.LENGTH_LONG).show();

        }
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
            if (bitmap != null && IS_NO_ERROR) {

                addPProduct();

            }
        } else if (v.getId() == R.id.add_remove_icon) {
            generateBarcodeFromFragment();
        }
    }

    private void addPProduct() {

 /*       Server server = new Server(getContext());
        server.mResultCallBack = AddProductFragment();
        server.post(getPar(), Url.URL_PRODUCT, 2);*/
        Server.getInstance(getActivity()).post(Request.Method.POST,getPar(), Url.URL_PRODUCT, Constant.ADD_PRODUCT);
        Server.getInstance(getContext()).mResultCallBack = this;
        showProgressDialog(getContext(), getResources().getString(R.string.do_operation_message));
    }

    protected Map<String, String> getPar() {
        Map<String, String> parms = new HashMap<String, String>();
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream);
        String image = Base64.encodeToString(byteArrayOutputStream.toByteArray(), Base64.DEFAULT);
        imageName = String.valueOf(Calendar.getInstance().getTimeInMillis());
        parms.put("image", image);
        parms.put("ProductName", Name);
        parms.put("Description", about);
        parms.put("SerialNumber", SerialNumber);
        parms.put("productQr", productQr);
        parms.put("name", imageName);
        parms.put("op", "AddProduct");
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

        if (productQr.isEmpty()) {
            IS_NO_ERROR = false;
            Toast.makeText(getContext(), getResources().getString(R.string.error_empty_baracode), Toast.LENGTH_SHORT).show();

        }
        //isEmpty(productQr, textViewProductBaracode, getResources().getString(R.string.error_empty_baracode));
        isEmpty(Name, editTextProductName, getResources().getString(R.string.error_empty_product_name));
        isEmpty(about, editTextDescription, getResources().getString(R.string.error_empty_product_description));
        isEmpty(SerialNumber, editTextSerialNumber, getResources().getString(R.string.error_empty_serial_number));


    }

    @Override
    public void onServerSuccess(int REQUEST_ID, JSONObject jsonObject) {
        hideProgressDialog();
   
        try {

            showSuccessDialog(jsonObject.getString("msg"));
            //   Toast.makeText(getContext(),jsonObject.getString("msg"),Toast.LENGTH_SHORT).show();
        } catch (JSONException e) {
            e.printStackTrace();
        }

    }

    @Override
    public void onServerError(int REQUEST_ID, String error) {
       
        hideProgressDialog();

        // Toast.makeText(getContext(),error,Toast.LENGTH_SHORT).show();

        showFaildDialog(error);
    }

    @Override
    public void onDismiss(DialogInterface dialogInterface) {

   
            fComm.onItemClick("hi");
        
    }

}


