package com.example.finalproject;

import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class Tab1Fragment extends Fragment {
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private ArrayList<Book> bookList = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tab1, container, false);
        recyclerView = view.findViewById(R.id.recyclerView);
        progressBar = view.findViewById(R.id.progressBar);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        new FetchBooksTask().execute("https://openlibrary.org/search.json?q=android&limit=10");
        return view;
    }

    private class FetchBooksTask extends AsyncTask<String, Void, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            progressBar.setVisibility(View.VISIBLE);
        }

        @Override
        protected String doInBackground(String... urls) {
            StringBuilder result = new StringBuilder();
            try {
                URL url = new URL(urls[0]);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(15000);
                conn.setRequestMethod("GET");

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    String line;
                    while ((line = reader.readLine()) != null) {
                        result.append(line);
                    }
                    reader.close();
                    return result.toString();
                } else {
                    return "ERROR_SERVER_CODE: " + responseCode;
                }
            } catch (Exception e) {
                return "ERROR_EXCEPTION: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            progressBar.setVisibility(View.GONE);

            if (s == null || s.startsWith("ERROR_")) {
                Toast.makeText(getContext(), "مشكلة في الاتصال: " + s, Toast.LENGTH_LONG).show();
                if (getActivity() != null) {
                    ((MainActivity) getActivity()).showNotification("خطأ في الشبكة", "تعذر جلب البيانات");
                }
                return;
            }

            try {
                JSONObject jsonObject = new JSONObject(s);
                JSONArray docs = jsonObject.getJSONArray("docs");
                bookList.clear();

                for (int i = 0; i < docs.length(); i++) {
                    JSONObject doc = docs.getJSONObject(i);

                    String title = doc.optString("title", "بدون عنوان");

                    String author = "مؤلف غير معروف";
                    if (doc.has("author_name")) {
                        author = doc.getJSONArray("author_name").optString(0, "مؤلف غير معروف");
                    }

                    bookList.add(new Book(title, "هذا الكتاب المميز بعنوان: " + title + " وتأليف الكاتب: " + author));
                }

                BookAdapter adapter = new BookAdapter(bookList, book -> {
                    if (getActivity() != null) {
                        ((MainActivity) getActivity()).passDataToTab2(book);
                        ((MainActivity) getActivity()).switchToTab(1);
                    }
                });
                recyclerView.setAdapter(adapter);

                if (!bookList.isEmpty() && getActivity() != null) {
                    ((MainActivity) getActivity()).passDataToTab2(bookList.get(0));
                    ((MainActivity) getActivity()).showNotification("تم التحميل بنجاح", "تم جلب قائمة الكتب حية من الشبكة");
                }

            } catch (Exception e) {
                Toast.makeText(getContext(), "خطأ في قراءة البيانات البديلة: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

}