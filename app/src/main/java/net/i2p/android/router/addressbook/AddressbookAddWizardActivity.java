package net.i2p.android.router.addressbook;

import android.app.Dialog;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import net.i2p.android.router.R;
import net.i2p.android.router.util.NamingServiceUtil;
import net.i2p.data.Destination;
import net.i2p.android.wizard.model.AbstractWizardModel;
import net.i2p.android.wizard.ui.AbstractWizardActivity;

public class AddressbookAddWizardActivity extends AbstractWizardActivity {
    @Override
    protected AbstractWizardModel onCreateModel() {
        return new AddressbookAddWizardModel(this);
    }

    @Override
    protected DialogFragment onGetFinishWizardDialog() {
        return FinishWizardDialogFragment.newInstance();
    }

    public static class SaveState extends ViewModel {
        final MutableLiveData<Integer> message = new MutableLiveData<>();
        boolean saving;
        Destination existing;
        Bundle entry;
    }

    private SaveState state;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        state = new ViewModelProvider(this).get(SaveState.class);
        state.message.observe(this, message -> {
            if (message == null) return;
            if (message == R.string.book_duplicate) {
                new AlertDialog.Builder(this).setMessage(message)
                        .setNegativeButton(android.R.string.cancel, null)
                        .setPositiveButton(R.string.book_replace, (d, which) -> save(state.existing))
                        .setOnDismissListener(d -> {
                            if (!isChangingConfigurations()) state.message.setValue(null);
                        }).show();
            } else {
                state.message.setValue(null);
                Toast.makeText(getApplicationContext(), message, Toast.LENGTH_LONG).show();
                if (message == R.string.book_saved) finish();
            }
        });
    }

    private void save(Destination expected) {
        SaveState pending = state;
        if (pending.saving) return;
        pending.saving = true;
        if (expected == null) pending.entry = mWizardModel.save();
        NamingServiceUtil.saveWizard(getApplicationContext(), AddressbookFragment.PRIVATE_BOOK,
                pending.entry, expected, (message, existing) -> {
                    pending.saving = false;
                    pending.existing = existing;
                    pending.message.setValue(message);
                });
    }

    public static class FinishWizardDialogFragment extends DialogFragment {
        public static FinishWizardDialogFragment newInstance() {
            return new FinishWizardDialogFragment();
        }

        @NonNull
        @Override
        public Dialog onCreateDialog(Bundle savedInstanceState) {
            return new AlertDialog.Builder(requireActivity())
                    .setMessage(R.string.book_add_prompt)
                    .setPositiveButton(R.string.book_add, (dialog, which) ->
                            ((AddressbookAddWizardActivity) requireActivity()).save(null))
                    .setNegativeButton(android.R.string.cancel, null)
                    .create();
        }
    }
}
