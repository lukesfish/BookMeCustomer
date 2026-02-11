package com.bookmebusiness.customerapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

import android.app.Activity
import android.content.Context
import android.net.*
import android.view.KeyEvent
import android.view.MotionEvent

import android.webkit.*
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi

import com.bookmebusiness.customerapp.R
import java.net.HttpURLConnection
import java.net.URL
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.view.View
import android.widget.ImageView
//import com.squareup.picasso.Picasso
import android.net.Uri
import android.util.Log
import android.webkit.WebView
import android.webkit.WebViewClient
import android.Manifest

import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
// ... other imports
//SET PERMSISSION TO GET NOTIFICATEION


class MainActivity : AppCompatActivity() {
    // 1. Register the Activity Result Launcher in the Activity or Fragment's initialization
    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                // Permission is granted. You can proceed with actions that require the permission.
                Toast.makeText(this, "Notification permission granted", Toast.LENGTH_SHORT).show()
                // Example: subscribe to a notification topic or enable notification features
            } else {
                // Permission is denied. Handle the logic here.
                Toast.makeText(this, "Notification permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    private fun requestNotificationPermission() {
        // Only needed for Android Tiramisu (API 33) or above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                // Check if the permission is already granted
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    // Permission is already granted. Proceed with your logic.
                    Toast.makeText(this, "Permission already granted", Toast.LENGTH_SHORT).show()
                }

                // Check if we should show a rationale for the permission request
                shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) -> {
                    // Explain to the user why the permission is needed (optional)
                    // Then, request the permission
                    Toast.makeText(this, "Rationale needed (explain why)", Toast.LENGTH_LONG).show()
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }

                // Request the permission for the first time or if "Don't ask again" wasn't checked
                else -> {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            // For devices below Android 13 (Tiramisu), notifications are enabled by default
            Toast.makeText(this, "Notifications enabled by default on this OS version", Toast.LENGTH_SHORT).show()
        }
    }
    private fun checkForInternet(context: Context): Boolean {

        // register activity with the connectivity manager service
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        // if the android version is equal to M
        // or greater we need to use the
        // NetworkCapabilities to check what type of
        // network has the internet connection
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

            // Returns a Network object corresponding to
            // the currently active default data network.
            val network = connectivityManager.activeNetwork ?: return false

            // Representation of the capabilities of an active network.
            val activeNetwork = connectivityManager.getNetworkCapabilities(network) ?: return false

            return when {
                // Indicates this network uses a Wi-Fi transport,
                // or WiFi has network connectivity
                activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true

                // Indicates this network uses a Cellular transport. or
                // Cellular has network connectivity
                activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true

                // else return false
                else -> false
            }
        } else {
            // if the android version is below M
            @Suppress("DEPRECATION") val networkInfo =
                connectivityManager.activeNetworkInfo ?: return false
            @Suppress("DEPRECATION")
            return networkInfo.isConnected
        }
    }



    //START FILE UPLOADER

    private lateinit var webView: WebView
    private var fileUploadCallback: ValueCallback<Array<Uri>>? = null

    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    private val fileUploadActivityResultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val results = result.data?.let { WebChromeClient.FileChooserParams.parseResult(result.resultCode, it) }
            fileUploadCallback?.onReceiveValue(results)
        } else {
            fileUploadCallback?.onReceiveValue(null)
        }
        fileUploadCallback = null
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        //val requestPermissionButton: Button = findViewById(R.id.request_permission_button)
        val requestPermissionButton: Button = findViewById(R.id.buttonCheck)
        requestPermissionButton.setOnClickListener {
            // 2. Call the permission check and request logic
            requestNotificationPermission()
        }
        // register the UI element button
        val checkButton: Button = findViewById(R.id.buttonCheck)
        val imgView: ImageView = findViewById<View>(R.id.imageView) as ImageView


        var b1: Button
        var b2:ImageView

        if (checkForInternet(this)) {
            Toast.makeText(this, "Internet Connection Available. BookMe Business is now Loading...", Toast.LENGTH_LONG).show()

            b1=findViewById(R.id.buttonCheck);
            // b1.setVisibility(View.GONE);
            b2=findViewById(R.id.imageView);
            // b2.setVisibility(View.GONE);

            b1.postDelayed(
                Runnable { b1.setVisibility(View.GONE); },
                7000
            )
            b2.postDelayed(
                Runnable { b2.setVisibility(View.GONE); },
                7000
            )
            val mWebView:WebView = findViewById<View>(R.id.WebView) as WebView

            mWebView.loadUrl("https://www.business.bookmebusiness.com/customer-android/dashboard2.php?v=up")

            //picasso image format
            val imageUrl = "https://business.bookmebusiness.com/img/logos/ios/no-background.jpg" // Replace with your image URL
// push notification binding
           // val mWebView: WebView = findViewById(R.id.WebView)
            mWebView.addJavascriptInterface(WebAppInterface(this), "Android")

        } else {
            Toast.makeText(this, "BookMe Business is Checking For Connections. Please Wait...", Toast.LENGTH_LONG).show()
            b1=findViewById(R.id.buttonCheck);
            b1.setVisibility(View.VISIBLE);
            b2=findViewById(R.id.imageView);
            b2.setVisibility(View.VISIBLE);
        }

        checkButton.setOnClickListener {
            if (checkForInternet(this)) {
                Toast.makeText(this, "Internet Connection Available. BookMe Business is now Loading...", Toast.LENGTH_LONG).show()

                b1=findViewById(R.id.buttonCheck);
                // b1.setVisibility(View.GONE);
                b2=findViewById(R.id.imageView);
                // b2.setVisibility(View.GONE);

                b1.postDelayed(
                    Runnable { b1.setVisibility(View.GONE); },
                    7000
                )
                b2.postDelayed(
                    Runnable { b2.setVisibility(View.GONE); },
                    7000
                )
                val mWebView:WebView = findViewById<View>(R.id.WebView) as WebView
                // 4. Load your HTML (either from assets or a URL)
               // mWebView.loadUrl("file:///android_asset/index.html") // Or webView.loadUrl("https://your-website.com")
                mWebView.loadUrl("https://www.business.bookmebusiness.com/customer-android/dashboard2.php?v=up")
// push notification binding
                // val mWebView: WebView = findViewById(R.id.WebView)
                mWebView.addJavascriptInterface(WebAppInterface(this), "Android")

            } else {
                Toast.makeText(this, "No Internet Connection to Load BookMe Business", Toast.LENGTH_LONG).show()
                b1=findViewById(R.id.buttonCheck);
                b1.setVisibility(View.VISIBLE);
                b2=findViewById(R.id.imageView);
                b2.setVisibility(View.VISIBLE);
            }
        }

        webView = findViewById(R.id.WebView)
        webView!!.settings.loadWithOverviewMode = true
        // Enable JavaScript and file access in the WebView
        webView.settings.javaScriptEnabled = true
        webView.settings.allowFileAccess = true
        webView.settings.domStorageEnabled = true
        webView!!.scrollBarStyle = WebView.SCROLLBARS_OUTSIDE_OVERLAY
        webView!!.isScrollbarFadingEnabled = false
        // webView!!.settings.builtInZoomControls = true
        webView!!.settings.pluginState = WebSettings.PluginState.ON
        // webView!!.settings.setSupportZoom(true)
        webView!!.settings.setCacheMode(WebSettings.LOAD_DEFAULT)
        // Enable file upload from the WebView
       /* webView.webChromeClient = object : WebChromeClient() {
            @RequiresApi(Build.VERSION_CODES.LOLLIPOP)


            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: FileChooserParams?
            ): Boolean {
                fileUploadCallback = filePathCallback ?: return false
                val intent = fileChooserParams?.createIntent()
                fileUploadActivityResultLauncher.launch(intent)
                return true
            }

        }*/

        // Set up a WebViewClient to handle page navigation and downloads

        webView.webViewClient = object : WebViewClient() {
            @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                // Handle page navigation within the WebView
                view?.loadUrl(request?.url.toString())
                return true
            }

            @RequiresApi(Build.VERSION_CODES.HONEYCOMB)
            override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
                // Handle downloads from the WebView
                val url = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    request?.url.toString()
                } else {
                    TODO("VERSION.SDK_INT < LOLLIPOP")
                }
                if (url?.endsWith(".jpg") == true || url?.endsWith(".png") == true || url?.endsWith(".gif") == true) {
                    val connection = URL(url).openConnection() as HttpURLConnection
                    connection.connect()
                    val inputStream = connection.inputStream
                    return WebResourceResponse("image/*", "UTF-8", inputStream)
                }
                return super.shouldInterceptRequest(view, request)
            }
        }

        // Load the website in the WebView


        val mWebView:WebView = findViewById<View>(R.id.WebView) as WebView
        mWebView.loadUrl("https://www.business.bookmebusiness.com/customer-android/dashboard2.php?v=up")
// push notification binding
        // val mWebView: WebView = findViewById(R.id.WebView)
        mWebView.addJavascriptInterface(WebAppInterface(this), "Android")

        //ALLOW GO BACK BUTTON FUNCTIONALITY ON APP
        mWebView.canGoBack()
        mWebView.setOnKeyListener(View.OnKeyListener { _, keyCode, event ->

            if(keyCode == KeyEvent.KEYCODE_BACK
                && event.action == MotionEvent.ACTION_UP
                && mWebView.canGoBack()) {
                mWebView.goBack()
                return@OnKeyListener true
            }
            false
        })
    }
}
