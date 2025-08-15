package com.example.compose715.product

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import cn.wzbos.android.rudolph.annotations.Route
import com.example.compose715.Greeting
import com.example.compose715.R
import com.example.compose715.ui.theme.Compose715Theme

@Route(value = "/comp/productDetail")
class ProductDetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Compose715Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { _ ->
//                    WebViewPage(
//                        modifier = Modifier.padding(innerPadding),
//                        linkUrl = "https://www.baidu.com"
//                    )
                    TextMulStyle()
                }
//                Surface(
//                    modifier = Modifier.fillMaxSize(),
//                    color = MaterialTheme.colorScheme.primary
//                ) {
//                    WebViewPage(
//                        linkUrl = "https://www.baidu.com"
//                    )
//                }
            }
        }
    }

}

@Composable
fun TieTuImage(modifier: Modifier = Modifier) {
    Row(modifier = Modifier.padding(top = 50.dp)) {
        Text(text = "TieTuImage", color = Color.Red)
        Image(
            painter = painterResource(R.drawable.ic_launcher_background),
            contentDescription = stringResource(R.string.app_name),
            modifier = modifier
                .size(60.dp)
                .clip(CircleShape)
        )
        Spacer(Modifier.width(20.dp))
        Button(onClick = {
            Log.i("test", "123123")
        }, modifier = Modifier
            .height(50.dp)
            .width(100.dp)) {
            Text(text = "编辑弹窗")
        }
    }
}

@Composable
fun TextMulStyle() {
    Column(modifier = Modifier.fillMaxSize()) {
        TieTuImage()
        Spacer(Modifier.height(40.dp))
        Text(text = "Hello World \n" + "Goobye World")
    }
}

@Composable
fun WebViewPage(modifier: Modifier = Modifier, linkUrl: String) {
    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = "linK--> $linkUrl!",
            modifier = modifier
        )
        AndroidView(modifier = modifier.weight(1f), factory = {
            val webView = WebView(it)
            webView.settings.javaScriptEnabled = true
            webView.settings.javaScriptCanOpenWindowsAutomatically = true
            webView.settings.domStorageEnabled = true
            webView.settings.loadsImagesAutomatically = true
            webView.settings.mediaPlaybackRequiresUserGesture = false
            webView.webViewClient = WebViewClient()
            webView.loadUrl(linkUrl)
            webView
        })
    }
}