package com.example.finalproject;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

public class Tab2Fragment extends Fragment {
    private TextView detailTitle, detailDescription;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tab2, container, false);
        detailTitle = view.findViewById(R.id.detailTitle);
        detailDescription = view.findViewById(R.id.detailDescription);
        return view;
    }

    public void updateDetails(String title, String description) {
        if (detailTitle != null && detailDescription != null) {
            detailTitle.setText(title);
            detailDescription.setText(description);
        }
    }
}