package com.example.wikiread;

import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;

import com.google.android.material.snackbar.Snackbar;

import java.time.LocalDate;

public class WikiAddFragment extends Fragment {
    private EditText fandomET;
    private Button addButton;
    private ListView lv;
    private SimpleCursorAdapter adapter;

    public WikiAddFragment() {
        // Required empty public constructor
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_wiki_add, container, false);
    }

    private String generateURL(String fandomName) {
        String sanitized = fandomName
                .strip()
                .toLowerCase()
                .replaceAll("[^a-z0-9\\s]", "")
                .replaceAll("\\s+", "");
        return "https://" + sanitized + ".fandom.com/";
    }

    private void addWiki(String fandomName) {
        if(fandomName.isEmpty()) {
            Snackbar.make(getView(), "Please enter a fandom name", Snackbar.LENGTH_SHORT).show();
            return;
        }
        // prep data for insertion
        String url = generateURL(fandomName);
        LocalDate dateAdded = LocalDate.now();

        ContentValues values = new ContentValues();
        values.put(WikiReadProvider.COL_NAME, fandomName);
        values.put(WikiReadProvider.COL_URL, url);
        values.put(WikiReadProvider.COL_DATE_ADDED, dateAdded.toString());
        values.put(WikiReadProvider.COL_HAS_READ, 0); // 0 means not read

        Uri uri = getContext().getContentResolver().insert(Uri.parse(WikiReadProvider.CONTENT_URI), values);

        if(uri == null) {
            Snackbar.make(getView(), "This fandom is already in your reading list!", Snackbar.LENGTH_SHORT).show();
        } else {
            fandomET.setText("");
            Snackbar.make(getView(), "Added " + fandomName + " to your reading list!", Snackbar.LENGTH_SHORT).show();
            refreshList();
        }
    }

    private void refreshList() {
        Cursor newCursor = getContext().getContentResolver().query(
                Uri.parse(WikiReadProvider.CONTENT_URI),
                null,
                WikiReadProvider.COL_HAS_READ + "=?",
                new String[]{"0"},
                WikiReadProvider.COL_DATE_ADDED + " DESC"
        );
        adapter.swapCursor(newCursor);
    }

    private void openWebView(int id, String name, String url) {
        // TODO: implement web view opener
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshList();
    }
}