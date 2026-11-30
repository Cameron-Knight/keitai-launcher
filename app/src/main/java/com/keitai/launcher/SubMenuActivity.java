package com.keitai.launcher;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** Numbered sub-menu list (1–9, 0), used for Data BOX, LifeKit, Tools, Settings and Apps. */
public class SubMenuActivity extends KeitaiActivity {
    private String id;
    private List<Menus.Entry> entries = new ArrayList<>();
    private ListView list;
    private Adapter adapter;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        id = getIntent().getStringExtra("id");
        if (id == null) id = "settings";
        setContentView(R.layout.activity_list);
        applyChrome(Menus.title(id), false);
        setSoftKeys("", "Select", "Back");

        list = findViewById(R.id.list);
        list.setSelector(cursorDrawable());
        adapter = new Adapter();
        list.setAdapter(adapter);
        list.setOnItemClickListener((p, v, pos, i) -> Actions.run(this, entries.get(pos).action));
        load();
        list.requestFocus();
        list.setSelection(0);
    }

    @Override protected void onResume() {
        super.onResume();
        int keep = list.getSelectedItemPosition();
        load();
        if (keep >= 0 && keep < entries.size()) list.setSelection(keep);
    }

    private void load() {
        entries = Menus.sub(this, id);
        adapter.notifyDataSetChanged();
        if ("apps".equals(id)) ((TextView) findViewById(R.id.header)).setText("Apps (" + entries.size() + ")");
    }

    @Override protected void onSoftCenter() {
        int pos = list.getSelectedItemPosition();
        if (pos >= 0 && pos < entries.size()) Actions.run(this, entries.get(pos).action);
    }

    @Override public boolean onKeyDown(int code, KeyEvent e) {
        int idx = -1;
        if (code >= KeyEvent.KEYCODE_1 && code <= KeyEvent.KEYCODE_9) idx = code - KeyEvent.KEYCODE_1;
        else if (code == KeyEvent.KEYCODE_0) idx = 9;
        if (idx >= 0 && idx < entries.size()) {
            list.setSelection(idx);
            Actions.run(this, entries.get(idx).action);
            return true;
        }
        return super.onKeyDown(code, e);
    }

    private final class Adapter extends BaseAdapter {
        @Override public int getCount() { return entries.size(); }
        @Override public Object getItem(int i) { return entries.get(i); }
        @Override public long getItemId(int i) { return i; }

        @Override public View getView(int pos, View v, ViewGroup parent) {
            if (v == null) v = getLayoutInflater().inflate(R.layout.item_row, parent, false);
            TextView num = v.findViewById(R.id.num);
            if (pos < 10) {
                num.setText(pos == 9 ? "0" : String.valueOf(pos + 1));
                GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                        new int[]{pal.headerTop, pal.headerBottom});
                g.setCornerRadius(4 * dp);
                num.setBackground(g);
                num.setTextColor(pal.headerText);
            } else {
                num.setText("");
                num.setBackground(null);
            }
            TextView label = v.findViewById(R.id.label);
            label.setText(entries.get(pos).label);
            label.setTextColor(pal.text);
            return v;
        }
    }
}
