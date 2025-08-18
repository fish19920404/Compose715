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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
fun ShowAlertDialog(showDialog: Boolean, title: String, onDismiss: () -> Unit) {
    if (showDialog) {
        AlertDialog(onDismissRequest = onDismiss, title = {
            Text(text = "提示${title}")
        }, text = {
            Text(text = "确定要handle？")
        }, confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "确定")
            }
        }, dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "取消")
            }
        })
    }
}

@Composable
fun TieTuImage(modifier: Modifier = Modifier) {
    var showDialog by remember { mutableStateOf(false) }
    var countValue by remember { mutableIntStateOf(0) }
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
            countValue++
        }) {
            Text(text = "点击次数：$countValue")
        }
        Button(
            onClick = {
                Log.i("test", "123123")
                showDialog = true
            }, modifier = Modifier
                .height(50.dp)
                .width(100.dp)
        ) {
            Text(text = "编辑弹窗")
        }
    }
    if (showDialog) {
        AlertDialog(onDismissRequest = { showDialog = false }, title = {
            Text(text = "提示")
        }, text = {
            Text(text = "确定要删除吗？")
        }, confirmButton = {
            TextButton(onClick = { showDialog = false }) {
                Text(text = "确定")
            }
        }, dismissButton = {
            TextButton(onClick = { showDialog = false }) {
                Text(text = "取消")
            }
        })
    }
}

@Composable
fun TextMulStyle() {
    val inputName by remember {
        mutableStateOf("")
    }
    var inputSex by remember {
        mutableIntStateOf(1)
    }
    var nameEditStatus by remember {
        mutableStateOf(false)
    }
    var sexEditStatus by remember {
        mutableStateOf(false)
    }
    var title by remember {
        mutableStateOf("")
    }
    Column(modifier = Modifier.fillMaxSize()) {
        TieTuImage()
        Spacer(Modifier.height(40.dp))
        Text(text = "Hello World \n" + "Goobye World")

        Row(modifier = Modifier.padding(top = 20.dp)) {
            Text(
                text = "我是 $inputName",
                style = MaterialTheme.typography.titleLarge
            )
            Button(onClick = {
                nameEditStatus = true
                title = "姓名"
            }) {
                Text(text = "姓名编辑")
            }
        }

        Row(modifier = Modifier.padding(top = 20.dp)) {
            Text(
                text = if (inputSex == 1) "男" else "女",
                style = MaterialTheme.typography.titleLarge
            )
            Button(onClick = {
                sexEditStatus = true
                title = "性别"
            }) {
                Text(text = "性别编辑")
            }
        }

        if (nameEditStatus) {
            ShowAlertDialog(nameEditStatus, title, {
                nameEditStatus = false
            })
        }
        if (sexEditStatus) {
            ShowSexDialog(inputSex, sexEditStatus, title, { res ->
                sexEditStatus = false
                inputSex = res
            })
        }
    }
}

@Composable
fun ShowSexDialog(
    curSelectIndex: Int,
    showDialog: Boolean,
    title: String,
    onDismiss: (value: Int) -> Unit
) {
    if (showDialog) {
        Dialog(
            onDismissRequest = { onDismiss(curSelectIndex) },
            properties = DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = true
            )
        ) {
            Box(
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(24.dp)
                    .fillMaxWidth()
                    .height(300.dp)
            ) {
                Text("我是${title}")
                Spacer(Modifier.height(20.dp))
                RadioButtonSex(curSelectIndex, { res ->
                    Log.i("test", "res:$res")
                    onDismiss(res)
                })
            }
        }
    }
}

@Composable
fun RadioButtonSex(selectedIndex: Int, onSelect: (value: Int) -> Unit) {

    Log.i("RadioButtonSex render", "-----selectedIndex: $selectedIndex")
    val cities = listOf(
        1 to "男",
        2 to "女",
    )
    Column {
        cities.forEachIndexed { index, city ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(
                    selected = selectedIndex == city.first,
                    onClick = {
                        onSelect(city.first)
                    }
                )
                Text(text = city.second)
            }
        }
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