package com.bookmebusiness.customerapp
import android.webkit.JavascriptInterface
import android.content.Context
import android.widget.Toast
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.commons.logging.Log


class WebAppInterface(private val mContext: Context) {
    @JavascriptInterface
        fun showToast(toast: String) {
        Toast.makeText(mContext, toast, Toast.LENGTH_SHORT).show()
    }

    @JavascriptInterface
    fun sendNotificationToServer(message: String) {
        // Call your native code to register the message with your backend
        // or trigger the push notification logic
        // ...
    }
}

