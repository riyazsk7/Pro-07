package app.cinelight;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.widget.*;
import org.json.*;
import java.io.InputStream;
import java.util.*;

public class MainActivity extends Activity {
    private LinearLayout rows;
    private JSONArray catalog = new JSONArray();

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(Color.parseColor("#101828"));
        page.setFitsSystemWindows(true);
        page.setPadding(dp(16), dp(16), dp(16), 0);
        page.addView(text("CineLight", 30, "#FFC857"));
        EditText search = new EditText(this);
        search.setHint("Search movies");
        search.setSingleLine();
        page.addView(search);
        rows = new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(rows);
        page.addView(scroll);
        setContentView(page);
        try (InputStream in = getAssets().open("catalog.json")) {
            Scanner s = new Scanner(in, "UTF-8").useDelimiter("\\A");
            catalog = new JSONArray(s.next());
        } catch (Exception e) {
            Toast.makeText(this, "catalog.json could not be read", Toast.LENGTH_LONG).show();
        }
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence c, int a, int b, int d) {}
            public void onTextChanged(CharSequence c, int a, int b, int d) { show(c.toString()); }
            public void afterTextChanged(Editable e) {}
        });
        show("");
    }

    private void show(String query) {
        rows.removeAllViews();
        Map<String, LinearLayout> shelves = new LinkedHashMap<>();
        for (int i = 0; i < catalog.length(); i++) {
            JSONObject m = catalog.optJSONObject(i);
            String title = m.optString("title");
            if (!title.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))) continue;
            String name = m.optString("row");
            LinearLayout shelf = shelves.get(name);
            if (shelf == null) {
                rows.addView(text(name, 18, "#FFFFFF"));
                HorizontalScrollView h = new HorizontalScrollView(this);
                shelf = new LinearLayout(this);
                h.addView(shelf);
                rows.addView(h);
                shelves.put(name, shelf);
            }
            TextView card = text(title, 16, "#FFFFFF");
            card.setGravity(Gravity.BOTTOM);
            GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.parseColor(m.optString("color", "#444444")), Color.BLACK});
            bg.setCornerRadius(dp(12));
            card.setBackground(bg);
            card.setFocusable(true);
            card.setOnClickListener(v -> startActivity(new Intent(this, PlayerActivity.class)
                .putExtra("url", m.optString("url"))));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(220), dp(130));
            p.setMargins(0, 0, dp(12), dp(12));
            shelf.addView(card, p);
        }
        if (shelves.isEmpty()) rows.addView(text("No movies match. Try another title.", 16, "#FFFFFF"));
    }

    private TextView text(String value, int size, String color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(Color.parseColor(color));
        t.setPadding(dp(8), dp(8), dp(8), dp(8));
        return t;
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }
}
