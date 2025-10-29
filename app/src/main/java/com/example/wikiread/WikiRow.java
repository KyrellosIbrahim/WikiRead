package com.example.wikiread;

import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import com.example.wikiread.placeholder.PlaceholderContent;

public class WikiRow extends Fragment {

    public WikiRow() {
    }

    private static final String ARG_ID = "wiki_id";
    private static final String ARG_NAME = "wiki_name";
    private static final String ARG_URL = "wiki_url";

    private int wikiId;
    private String wikiName;
    private String wikiUrl;
    private WebView wv;
    public static WikiRow newInstance(int id, String name, String url) {
        WikiRow fragment = new WikiRow();
        Bundle args = new Bundle();
        args.putInt(ARG_ID, id);
        args.putString(ARG_NAME, name);
        args.putString(ARG_URL, url);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getArguments() != null) {
            wikiId = getArguments().getInt(ARG_ID);
            wikiName = getArguments().getString(ARG_NAME);
            wikiUrl = getArguments().getString(ARG_URL);
        }
    }
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_wiki_row_list, container, false);

        wv = view.findViewById(R.id.web_view);
        wv.getSettings().setJavaScriptEnabled(true);
        wv.setWebViewClient(new WebViewClient());
        wv.loadUrl(wikiUrl);

        markAsRead();

        return view;
    }

    private void markAsRead() {
        ContentValues values = new ContentValues();
        values.put(WikiReadProvider.COL_HAS_READ, 1);

        getContext().getContentResolver().update(
                Uri.parse(WikiReadProvider.CONTENT_URI),
                values,
                "_ID=?",
                new String[]{String.valueOf(wikiId)}
        );
    }
}