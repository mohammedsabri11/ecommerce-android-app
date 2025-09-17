package com.birinci.automasyon.user.fragments;


import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.telephony.PhoneNumberUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.birinci.automasyon.BaseFragment;
import com.birinci.automasyon.user.HomeActivity;
import com.birinci.automasyon.ImageFilePath;
import com.birinci.automasyon.OnSendFragment;
import com.birinci.automasyon.R;

import java.io.IOException;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;


public class SendProductFragment extends BaseFragment implements View.OnClickListener {
    private static final int MY_PERMISSIONS_REQUESTS = 0;
    private static final int PICK_FILE_REQUEST = 222;
    ImageView imageViewSite;
    EditText editTextMessage;
    String message, selectedImagePath;
    Uri uri;
    Bitmap bitmap = null;
    /*  @Override
      public void onActivityResult(int requestCode, int resultCode, Intent data) {
          super.onActivityResult(requestCode, resultCode, data);
          if (resultCode == Activity.RESULT_CANCELED) {
              return;
          }else if (resultCode == Activity.RESULT_OK) {
              if (requestCode == PICK_FILE_REQUEST) {
                  if (data != null) {
                      Uri uri = data.getData();
                      try {
                          Context applicationContext=MainActivity.getContextOfApplication();
                          bitmap = MediaStore.Images.Media.getBitmap(applicationContext.getContentResolver(), uri);
                          imageViewSite.setImageBitmap(bitmap);
  
                      } catch (IOException e) {
                          e.printStackTrace();
                          Toast.makeText(getContext(), getResources().getString(R.string.error_select_image), Toast.LENGTH_SHORT).show();
  
                      }
                  }
  
              }
  
          }
      }*/
    private final ActivityResultLauncher<Intent> launcher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK
                        && result.getData() != null) {
                    uri = result.getData().getData();
                    try {
                        Context applicationContext = HomeActivity.getContextOfApplication();
                        bitmap = MediaStore.Images.Media.getBitmap(applicationContext.getContentResolver(), uri);
                        imageViewSite.setImageBitmap(bitmap);
                        selectedImagePath = ImageFilePath.getPath(applicationContext, uri);
                        Toast.makeText(getContext(), "hi:" + selectedImagePath, Toast.LENGTH_SHORT).show();
                        Toast.makeText(getContext(), uri.getPath(), Toast.LENGTH_SHORT).show();

                    } catch (IOException e) {
                        e.printStackTrace();
                        Toast.makeText(getContext(), getResources().getString(R.string.error_select_image), Toast.LENGTH_SHORT).show();

                    }
                    //use photoUri here
                }
            }
    );
    boolean IS_NO_ERROR;
    OnSendFragment fComm;

    public SendProductFragment() {
        // Required empty public constructor
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof OnSendFragment)
            fComm = (OnSendFragment) context;
    }

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        if (activity instanceof OnSendFragment)
            fComm = (OnSendFragment) activity;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment

        View view = inflater.inflate(R.layout.fragment_send, container, false);

        imageViewSite = view.findViewById(R.id.imageViewSite);
        editTextMessage = view.findViewById(R.id.editTextMessage);

        view.findViewById(R.id.buttonChooseImage).setOnClickListener(this);


        view.findViewById(R.id.buttonSave).setOnClickListener(this);

        return view;
    }

    private void selectImage() {

        Intent intent = new Intent(Intent.ACTION_PICK,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        // startActivityForResult(Intent.createChooser(intent, "اختيار صورة!"), PICK_FILE_REQUEST);
        //  Intent.createChooser(intent, "اختيار صورة!"), PICK_FILE_REQUEST
        launcher.launch(intent);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.buttonChooseImage) {
            selectImage();
        } else if (v.getId() == R.id.buttonSave) {
            isValidate();
            if (bitmap != null && IS_NO_ERROR) {

                send();

            }
        }
    }

    private void send() {
        //  Context applicationContext=HomeActivity.getContextOfApplication();
        // sendWhatsApp(uri);
        //HomeActivity. shareFileOnWhatsapp(applicationContext,uri,"sample text you want to send along with the image");
        fComm.shareFileOnWhatsapp(uri, "sample text you want to send along with the image");
        // showProgressDialog(getContext(),"Waiting ...");
    }

    public void sendWhatsApp(Uri imgUri) {
        // Mize customer service number
        // String smsNumber = "966567700003";
        String phoneNumber = "+905314854504";
        // first check if the user has whatsApp or not by calling isWhatsappInstalled boolean method which return either T or F
        boolean isWhatsappInstalled = whatsappInstalledOrNot("com.whatsapp");

        // if WhatsApp installed==TRUE
        if (isWhatsappInstalled) {
            //Toast.makeText(this, "WhatsApp  Installed",
            // Toast.LENGTH_SHORT).show();
            phoneNumber = phoneNumber.replace("+", "");
            Intent sendIntent = new Intent("android.intent.action.SEND");

            sendIntent.setComponent(new ComponentName("com.whatsapp", "com.whatsapp.ContactPicker"));
            sendIntent.setType("image");
            sendIntent.putExtra(Intent.EXTRA_STREAM, imgUri);
            sendIntent.putExtra("jid", PhoneNumberUtils.stripSeparators(phoneNumber) + "@s.whatsapp.net");//phone number without "+" prefix
            sendIntent.putExtra(Intent.EXTRA_TEXT, "sample text you want to send along with the image");
            sendIntent.setPackage("com.whatsapp");
           /* sendIntent.setType("image/*");
            sendIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);*/
            startActivity(sendIntent);
        }
        // Else WhatsApp installed==FALSE take the User to Play Store (WhatsApp installing page in android Market)
        else {
            Uri uri = Uri.parse("market://details?id=com.whatsapp");
            Intent goToMarket = new Intent(Intent.ACTION_VIEW, uri);
            // Show msg to the user
            Toast.makeText(getContext(), "WhatsApp not Installed",
                    Toast.LENGTH_SHORT).show();
            // Open the market
            startActivity(goToMarket);
        }
    }

    public boolean whatsappInstalledOrNot(String uri) {
        // check whatsApp installation

        boolean app_installed = false;
        try {
            PackageManager pm = getContext().getPackageManager();
            pm.getPackageInfo(uri, PackageManager.GET_ACTIVITIES);
            app_installed = true;
        } catch (PackageManager.NameNotFoundException e) {
            app_installed = false;
        }
        return app_installed;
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
        message = editTextMessage.getText().toString();


        isEmpty(message, editTextMessage, getResources().getString(R.string.message_error));


    }


}


