package android.print;

import android.print.PrintDocumentAdapter.LayoutResultCallback;

/**
 * Wrapper to bypass package-private constructor of LayoutResultCallback.
 */
public abstract class LayoutResultCallbackWrapper extends LayoutResultCallback {
    public LayoutResultCallbackWrapper() {
        super();
    }
}
