package net.i2p.android.wizard.model;

import java.util.Locale;

//import android.support.v4.app.Fragment;
import androidx.fragment.app.Fragment;

import net.i2p.I2PAppContext;
import net.i2p.android.wizard.ui.I2PDestinationFragment;
import net.i2p.data.Base32;
import net.i2p.data.DataFormatException;
import net.i2p.data.Destination;
import net.i2p.crypto.Blinding;

/**
 * A page asking for an I2P Destination.
 * This could be a B64, B32 or Addressbook domain.
 */
public class I2PDestinationPage extends SingleTextFieldPage {
    private static final int BASE32_HASH_LENGTH = 52;   // 1 + Hash.HASH_LENGTH * 8 / 5
    private String mFeedback;
    private final boolean allowPort;

    public I2PDestinationPage(ModelCallbacks callbacks, String title) {
        this(callbacks, title, true);
    }

    public I2PDestinationPage(ModelCallbacks callbacks, String title, boolean allowPort) {
        super(callbacks, title);
        this.allowPort = allowPort;
    }

    @Override
    public Fragment createFragment() {
        return I2PDestinationFragment.create(getKey());
    }

    @Override
    public boolean isValid() {
        String data = mData.getString(SIMPLE_DATA_KEY, "").trim();
        if (data.contains(":")) {
            if (!allowPort) {
                mFeedback = "Enter the destination without a port";
                return false;
            }
            data = data.split(":", 2)[0].trim();
        }
        String host = data.toLowerCase(Locale.US);
        if (host.endsWith(".b32.i2p")) {
            String key = host.substring(0, host.length() - 8);
            mFeedback = "Invalid Base32 address";
            if (key.length() != BASE32_HASH_LENGTH && key.length() < 56)
                return false;
            byte[] bytes = Base32.decode(key);
            if (bytes == null || !Base32.encode(bytes).equals(key))
                return false;
            if (key.length() != BASE32_HASH_LENGTH) {
                try {
                    Blinding.decode(I2PAppContext.getGlobalContext(), host);
                } catch (IllegalArgumentException invalid) {
                    return false;
                }
            }
        } else if (host.endsWith(".i2p")) {
            if (host.startsWith(".") || host.contains("..") || host.matches(".*[\\s/].*")) {
                mFeedback = "Invalid I2P name";
                return false;
            }
        } else if (data.length() >= 516) { /* B64 */
            try {
                new Destination().fromBase64(data);
            } catch (DataFormatException dfe) {
                mFeedback = "Invalid B64";
                return false;
            }
        } else {
            mFeedback = "Not a valid I2P Destination";
            return false;
        }
        mFeedback = "";
        return true;
    }

    @Override
    public boolean showFeedback() {
        return true;
    }

    @Override
    public String getFeedback() {
        return mFeedback;
    }
}
