package com.birinci.automasyon.admin;


import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.birinci.automasyon.BaseActivity;
import com.birinci.automasyon.IResult;
import com.birinci.automasyon.R;
import com.birinci.automasyon.Server;
import com.birinci.automasyon.Url;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class AddProductActivity extends BaseActivity implements View.OnClickListener, IResult {
    private static final int MY_PERMISSIONS_REQUESTS = 0;
    private static final int PICK_FILE_REQUEST = 222;
    ImageView imageViewSite;
    EditText editTextProductName, editTextDescription, editTextSerialNumber;
    String Name = "", about = "", imageName = "", SerialNumber, productQr = "";
    ProgressBar progressBar;
    Bitmap bitmap = null;
    boolean IS_NO_ERROR;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);
        getSupportActionBar().hide();

        init();
    }

    private void init() {
        imageViewSite = findViewById(R.id.imageViewSite);
        editTextProductName = findViewById(R.id.editTextProductName);
        editTextDescription = findViewById(R.id.editTextDescription);
        editTextSerialNumber = findViewById(R.id.editTextSerialNumber);
        progressBar = findViewById(R.id.progressBar2);

        findViewById(R.id.buttonChooseImage).setOnClickListener(this);

        findViewById(R.id.buttonSave).setOnClickListener(this);


    }

    private void selectImage() {
        requestPermissions();
        Intent intent = new Intent(Intent.ACTION_PICK,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "اختيار صورة!"), PICK_FILE_REQUEST);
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
        }
    }


    private void requestPermissions() {
        List<String> requiredPermissions = new ArrayList<>();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requiredPermissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requiredPermissions.add(Manifest.permission.READ_EXTERNAL_STORAGE);
        }


        if (!requiredPermissions.isEmpty()) {
            ActivityCompat.requestPermissions(this,
                    requiredPermissions.toArray(new String[]{}),
                    MY_PERMISSIONS_REQUESTS);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_CANCELED) {
            return;
        } else if (resultCode == Activity.RESULT_OK) {
            if (requestCode == PICK_FILE_REQUEST) {
                if (data != null) {
                    Uri uri = data.getData();
                    try {
                        bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), uri);
                        imageViewSite.setImageBitmap(bitmap);

                    } catch (IOException e) {
                        e.printStackTrace();
                        Toast.makeText(AddProductActivity.this, getResources().getString(R.string.error_select_image), Toast.LENGTH_SHORT).show();

                    }
                }

            }

        }
    }

    private void addPProduct() {
        /*Server server = new Server(AddProductActivity.this);
        server.post(getPar(), Url.URL_PRODUCT, 2);*/
    }

    protected Map<String, String> getPar() {
        Map<String, String> parms = new HashMap<String, String>();
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream);
        String image = Base64.encodeToString(byteArrayOutputStream.toByteArray(), Base64.DEFAULT);
        imageName = String.valueOf(Calendar.getInstance().getTimeInMillis());
        parms.put("image", image);
        parms.put("Name", Name);
        parms.put("about", about);
        parms.put("productQr", productQr);

        parms.put("name", imageName);
        parms.put("op", "AddProduct");
        return parms;
    }

    private void isEmpty(String value, EditText view, String error) {

        if (value.isEmpty()) {

            view.setError(error);
            // put the focus on  view cell again
            view.requestFocus();

            IS_NO_ERROR = false;
        }


    }

    private void isEmpty(String value, TextView view, String error) {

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


        isEmpty(Name, editTextProductName, getResources().getString(R.string.error_empty_product_name));
        isEmpty(about, editTextDescription, getResources().getString(R.string.error_empty_product_description));
        isEmpty(SerialNumber, editTextSerialNumber, getResources().getString(R.string.error_empty_serial_number));


    }

    @Override
    public void onServerSuccess(int REQUEST_ID, JSONObject jsonObject) {

        try {
            showSuccessDialog(jsonObject.getString("msg"));
        } catch (JSONException e) {
            e.printStackTrace();
        }
        progressBar.setVisibility(View.GONE);
    }

    @Override
    public void onServerError(int REQUEST_ID, String error) {

        progressBar.setVisibility(View.GONE);
        showFaildDialog(error);
    }

    public void isEmpty(String value, Spinner view, String error) {

        if (value.isEmpty()) {
            ((TextView) view.getSelectedView()).setError(error);
            view.requestFocus();
            IS_NO_ERROR = false;
        }

    }
}



