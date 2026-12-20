package balikbayan.box.bt_client;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

public class ProgressDialog extends DialogFragment {

    private AlertDialog dialog;
    private Context context;
    private OnEventListener listener;

    private CircularProgressBar view;
    private String str;

    public ProgressDialog(Context context, OnEventListener listener) {
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {

        view = new CircularProgressBar(context);

        AlertDialog.Builder builder = getBuilder(view);

        dialog = builder.create();
        dialog.setCanceledOnTouchOutside(false);

        return dialog;
    }

    @Override
    public void onStart() {
        super.onStart();
        view.setText(str);
    }

    private AlertDialog.Builder getBuilder(View view) {

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setView(view);

        builder.setNegativeButton("cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                listener.onCancel();
            }
        });

        return builder;
    }

    public void setInitText(String str) {
        this.str = str;
    }

    public void setText(String str) {
        view.setText(str);
    }

    public void setProgress(int i) {
        view.setProgress(i);
        view.invalidate();
    }

    public interface OnEventListener {
        void onCancel();
    }
}
