package com.example.wikiread;

import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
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
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_wiki_add, container, false);

        // Initialize views
        fandomET = view.findViewById(R.id.edittext_fandom_name);
        addButton = view.findViewById(R.id.button_add_wiki);
        lv = view.findViewById(R.id.listview_wikis);

        // Setup ListView
        setupListView();

        // Setup button click listener
        addButton.setOnClickListener(v -> {
            String fandomName = fandomET.getText().toString().trim();
            addWiki(fandomName);
        });

        // Handle item clicks to open WebView
        lv.setOnItemClickListener((parent, v, position, id) -> {
            Cursor cursor = (Cursor) adapter.getItem(position);

            int wikiId = cursor.getInt(cursor.getColumnIndexOrThrow("_id"));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(WikiReadProvider.COL_NAME));
            String url = cursor.getString(cursor.getColumnIndexOrThrow(WikiReadProvider.COL_URL));

            openWebView(wikiId, name, url);
        });

        return view;
    }

    private void setupListView() {
        // Query only unread wikis
        Cursor cursor = getContext().getContentResolver().query(
                Uri.parse(WikiReadProvider.CONTENT_URI),
                null,
                WikiReadProvider.COL_HAS_READ + "=?",
                new String[]{"0"},
                WikiReadProvider.COL_DATE_ADDED + " DESC"
        );

        // Define which columns to display
        String[] columns = {
                WikiReadProvider.COL_NAME,
                WikiReadProvider.COL_URL,
                WikiReadProvider.COL_DATE_ADDED
        };

        // Define which views to bind them to
        int[] views = {
                R.id.textview_fandom_name,
                R.id.textview_url,
                R.id.textview_date
        };

        adapter = new SimpleCursorAdapter(
                getContext(),
                R.layout.fragment_wiki_row,
                cursor,
                columns,
                views,
                0
        );

        // Optional: Add custom formatting for date
        adapter.setViewBinder((view, cursor1, columnIndex) -> {
            if (view.getId() == R.id.textview_date) {
                String date = cursor1.getString(columnIndex);
                ((TextView) view).setText("Added: " + date);
                return true;
            }
            return false;
        });

        lv.setAdapter(adapter);
    }

    private String generateURL(String fandomName) {
        String sanitized = fandomName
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
            Snackbar.make(getView(), "This fandom is already in your reading list!", Snackbar.LENGTH_LONG).show();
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
        adapter.changeCursor(newCursor);
    }

    private void openWebView(int id, String name, String url) {
        WikiRow webViewFragment = WikiRow.newInstance(id, name, url);
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, webViewFragment)
                .addToBackStack(null)
                .commit();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshList();
    }
}