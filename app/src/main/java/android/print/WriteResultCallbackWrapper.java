package android.print;

import android.print.PrintDocumentAdapter.WriteResultCallback;

/**
 * Wrapper to bypass package-private constructor of WriteResultCallback.
 */
public abstract class WriteResultCallbackWrapper extends WriteResultCallback {
    public WriteResultCallbackWrapper() {
        super();
    }
}
