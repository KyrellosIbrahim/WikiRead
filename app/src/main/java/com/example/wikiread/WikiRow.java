package com.example.wikiread;

import android.content.ContentValues;
import android.net.Uri;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.TextView;

public class WikiRow extends Fragment {

    private static final String ARG_ID = "wiki_id";
    private static final String ARG_NAME = "wiki_name";
    private static final String ARG_URL = "wiki_url";

    private int wikiId;
    private String wikiName;
    private String wikiUrl;
    private WebView wv;
    private Button backButton;
    private TextView tv;

    public WikiRow() {
        // Required empty constructor
    }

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
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.webview_wiki, container, false);

        backButton = view.findViewById(R.id.button_back);
        tv = view.findViewById(R.id.textview_wiki_title);
        wv = view.findViewById(R.id.webview_wiki);

        backButton.setOnClickListener(v -> {
            getParentFragmentManager().popBackStack();
        });

        wv.getSettings().setJavaScriptEnabled(true);
        wv.setWebViewClient(new WebViewClient());
        wv.loadUrl(wikiUrl);

        // Mark as read when opened
        markAsRead();

        return view;
    }

    private void markAsRead() {
        ContentValues values = new ContentValues();
        values.put(WikiReadProvider.COL_HAS_READ, 1);

        getContext().getContentResolver().update(
                Uri.parse(WikiReadProvider.CONTENT_URI),
                values,
                "_id=?",
                new String[]{String.valueOf(wikiId)}
        );
    }
}