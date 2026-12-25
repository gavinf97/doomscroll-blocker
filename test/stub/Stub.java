package stub;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

/** Stand-in for apps the emulator doesn't have. */
public class Stub extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        TextView t = new TextView(this);
        t.setTextSize(40);
        t.setPadding(80, 400, 80, 0);
        t.setText("Stand-in for\n" + getPackageName());
        setContentView(t);
    }
}
