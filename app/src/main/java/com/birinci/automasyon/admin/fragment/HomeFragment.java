package com.birinci.automasyon.admin.fragment;


import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.birinci.automasyon.BaseFragment;
import com.birinci.automasyon.R;

public class HomeFragment extends BaseFragment {


    public HomeFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        TextView scan = view.findViewById(R.id.go_web);
        scan.setOnClickListener(v -> startWebSiteFromFragment());
        return view;
    }

    public void startWebSiteFromFragment() {
        String url = "https://birinciotomasyon.com";
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setData(Uri.parse(url));
        startActivity(i);
    }


}


