package com.example.recipe_app;

import android.app.Dialog;
import android.content.Context;
import android.widget.GridView;

public class IconPickerDialog {

    private Context context;
    private int[] icons = {
            R.drawable.ic_cake,
            R.drawable.ic_drink,
            R.drawable.ic_snaks,
            R.drawable.ic_bread
    };

    public interface IconPickerListener {
        void onIconSelected(int iconResId);
    }

    public IconPickerDialog(Context context) {
        this.context = context;
    }

    public void show(IconPickerListener listener) {
        Dialog dialog = new Dialog(context);
        dialog.setContentView(R.layout.dialog_icon_picker);

        GridView gridView = dialog.findViewById(R.id.gridIcons);
        IconAdapter adapter = new IconAdapter(context, icons);
        gridView.setAdapter(adapter);

        gridView.setOnItemClickListener((parent, view, position, id) -> {
            int icon = icons[position];
            listener.onIconSelected(icon);
            dialog.dismiss();
        });

        dialog.show();
    }
}
