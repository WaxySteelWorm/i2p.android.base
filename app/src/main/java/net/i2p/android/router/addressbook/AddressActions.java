package net.i2p.android.router.addressbook;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import net.i2p.android.router.R;
import net.i2p.android.router.util.NamingServiceUtil;

final class AddressActions {
    private final Activity activity;
    private final String book;
    private final AddressEntry entry;
    private final String host;

    AddressActions(Activity activity, String book, AddressEntry entry) {
        this.activity = activity;
        this.book = book;
        this.entry = entry;
        host = entry.getHostName();
    }

    void show() {
        String[] choices = {activity.getString(R.string.book_copy_name),
                activity.getString(R.string.book_copy_destination),
                activity.getString(R.string.book_edit), activity.getString(R.string.book_delete)};
        new AlertDialog.Builder(activity)
                .setTitle(activity.getString(R.string.book_target, host, book))
                .setItems(choices, (dialog, which) -> {
                    switch (which) {
                        case 0: copy(host); break;
                        case 1: copy(entry.getDestination().toBase64()); break;
                        case 2: edit(); break;
                        case 3: confirmDelete(); break;
                    }
                }).show();
    }

    private void copy(String value) {
        ClipboardManager clipboard = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
        clipboard.setPrimaryClip(ClipData.newPlainText(host, value));
    }

    private void edit() {
        EditText input = new EditText(activity);
        input.setHint(R.string.book_edit);
        input.setMaxLines(5);
        input.setText(entry.getDestination().toBase64());
        input.setSelectAllOnFocus(true);
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(activity.getString(R.string.book_target, host, book))
                .setView(input)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.book_replace, null).show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(button -> {
            button.setEnabled(false);
            input.setEnabled(false);
            NamingServiceUtil.save(activity.getResources(), book, host, input.getText().toString(),
                    entry.getDestination(), (message, ignored) -> {
                        if (!dialog.isShowing()) return;
                        if (message == R.string.book_saved) {
                            dialog.dismiss();
                            Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
                        } else {
                            button.setEnabled(true);
                            input.setEnabled(true);
                            input.requestFocus();
                            input.setError(activity.getString(message));
                        }
                    });
        });
    }

    private void confirmDelete() {
        new AlertDialog.Builder(activity)
                .setMessage(activity.getString(R.string.book_confirm_delete, host, book))
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.book_delete, (d, which) ->
                        NamingServiceUtil.delete(activity.getResources(), book, host, entry.getDestination(),
                                (message, ignored) -> Toast.makeText(activity.getApplicationContext(),
                                        message, Toast.LENGTH_LONG).show()))
                .show();
    }
}
