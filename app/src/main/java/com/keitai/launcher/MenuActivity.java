package com.keitai.launcher;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.TextView;

/** docomo-style 3×4 main menu. Arrow keys move, centre selects, keypad jumps straight in. */
public class MenuActivity extends KeitaiActivity {
    private GridView grid;
    private TextView header;
    private int cellH;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_menu);
        applyChrome("MENU", false);
        setSoftKeys("", "Select", "Back");

        header = findViewById(R.id.header);
        grid = findViewById(R.id.grid);
        grid.setSelector(cursorDrawable());
        final Adapter adapter = new Adapter();
        grid.setAdapter(adapter);
        grid.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { showHeader(pos); }
            @Override public void onNothingSelected(AdapterView<?> p) { header.setText("MENU"); }
        });
        grid.setOnItemClickListener((p, v, pos, id) -> Actions.run(this, Menus.MAIN[pos].action));
        cellH = (int) (80 * dp);
        final View box = findViewById(R.id.grid_box);
        box.post(() -> {
            // Rows fill the space on the S22; on tall screens cap them so the grid keeps
            // keitai proportions and sits centred instead of stretching.
            int avail = box.getHeight() - grid.getPaddingTop() - grid.getPaddingBottom();
            int colW = box.getWidth() / 3;
            cellH = Math.max((int) (60 * dp), Math.min(avail / 4, (int) (colW * 1.15f)));
            ViewGroup.LayoutParams lp = grid.getLayoutParams();
            lp.height = cellH * 4 + grid.getPaddingTop() + grid.getPaddingBottom();
            grid.setLayoutParams(lp);
            adapter.notifyDataSetChanged();
        });
        grid.requestFocus();
        grid.setSelection(0);
        showHeader(0);
    }

    private void showHeader(int pos) {
        if (pos >= 0 && pos < Menus.MAIN.length) header.setText(Menus.KEYS[pos] + "  " + Menus.MAIN[pos].label);
    }

    @Override protected void onSoftCenter() {
        int pos = grid.getSelectedItemPosition();
        if (pos >= 0) Actions.run(this, Menus.MAIN[pos].action);
    }

    @Override public boolean onKeyDown(int code, KeyEvent e) {
        int idx = gridIndexForKey(code);
        if (idx >= 0) {
            grid.setSelection(idx);
            showHeader(idx);
            Actions.run(this, Menus.MAIN[idx].action);
            return true;
        }
        return super.onKeyDown(code, e);
    }

    private final class Adapter extends BaseAdapter {
        @Override public int getCount() { return Menus.MAIN.length; }
        @Override public Object getItem(int i) { return Menus.MAIN[i]; }
        @Override public long getItemId(int i) { return i; }

        @Override public View getView(int pos, View v, ViewGroup parent) {
            if (v == null) v = getLayoutInflater().inflate(R.layout.item_menu, parent, false);
            v.setLayoutParams(new AbsListView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, cellH));

            int chip = Math.max((int) (46 * dp), Math.min((int) (cellH * 0.52f), (int) (74 * dp)));
            View chipView = v.findViewById(R.id.chip);
            chipView.getLayoutParams().width = chip;
            chipView.getLayoutParams().height = chip;
            View wrap = (View) chipView.getParent();
            wrap.getLayoutParams().width = chip + (int) (12 * dp);
            wrap.getLayoutParams().height = chip + (int) (8 * dp);

            Menus.Item it = Menus.MAIN[pos];
            ((IconChipView) v.findViewById(R.id.chip)).set(it.color, it.icon);

            TextView num = v.findViewById(R.id.num);
            num.setText(Menus.KEYS[pos]);
            GradientDrawable badge = new GradientDrawable();
            badge.setShape(GradientDrawable.OVAL);
            badge.setColor(pal.text);
            num.setBackground(badge);
            num.setTextColor(pal.screenBg);

            TextView label = v.findViewById(R.id.label);
            label.setText(it.label);
            label.setTextColor(pal.text);
            label.setTextSize(cellH > 120 * dp ? 14 : 12);
            return v;
        }
    }
}
