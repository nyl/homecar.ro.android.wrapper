package com.nyl.carsolidaritatea

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Money
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.fragment.app.FragmentActivity
import com.nyl.carsolidaritatea.auth.BiometricAuthManager
import com.nyl.carsolidaritatea.auth.CredentialStorageManager
import com.nyl.carsolidaritatea.model.Account
import com.nyl.carsolidaritatea.model.Imprumut
import com.nyl.carsolidaritatea.model.ImprumutTransaction
import com.nyl.carsolidaritatea.model.Transaction
import com.nyl.carsolidaritatea.ui.screens.*
import com.nyl.carsolidaritatea.ui.theme.CARSolidaritateaTheme
import kotlinx.coroutines.delay
import org.json.JSONArray

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WebView.setWebContentsDebuggingEnabled(true)
        setContent {
            CARSolidaritateaTheme(darkTheme = false) {
                HomeCarWrapper()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun HomeCarWrapper() {
    val context = LocalContext.current
    val activity = context as FragmentActivity
    val biometricManager = remember { BiometricAuthManager(context) }
    val credentialStorage = remember { CredentialStorageManager(context) }

    val loginUrl = "https://www.homecar.ro/#p_login"
    val dashboardUrl = DashboardConstants.DASHBOARD_URL
    val profileUrl = ProfileConstants.PROFILE_URL
    val loansUrl = "https://www.homecar.ro/#p_lista"
    val portalUrl = "https://cargorj.ro/"
    
    var webView: WebView? by remember { mutableStateOf(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isInitialLoad by remember { mutableStateOf(true) }
    var isSynchronized by remember { mutableStateOf(false) }
    var canGoBack by remember { mutableStateOf(false) }
    
    // UI State
    var showNativeLogin by remember { mutableStateOf(false) }
    var showNativeProfile by remember { mutableStateOf(false) }
    var showNativeDashboard by remember { mutableStateOf(false) }
    var showNativeLoans by remember { mutableStateOf(false) }
    var showNativePortal by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loginError by remember { mutableStateOf<String?>(null) }
    var isLoggingIn by remember { mutableStateOf(false) }
    var pageTitle by remember { mutableStateOf("CAR Solidaritatea") }
    var selectedTab by remember { mutableIntStateOf(0) }

    val showFingerprint = remember(isSynchronized, showNativeLogin) {
        biometricManager.isBiometricAuthAvailable() && credentialStorage.hasStoredCredentials()
    }

    // Dashboard Data
    var associationName by remember { mutableStateOf("") }
    var lastUpdate by remember { mutableStateOf("") }
    var dashboardAccounts by remember { mutableStateOf<List<Account>>(emptyList()) }
    var imprumuturi by remember { mutableStateOf<List<Imprumut>>(emptyList()) }

    // Profile State
    var profileAccount by remember { mutableStateOf("") }
    var profileBeneficiary by remember { mutableStateOf("") }
    var profileEmail by remember { mutableStateOf("") }
    var isChangingPassword by remember { mutableStateOf(false) }

    // Unified Polling for Session, Navigation and Data Sync
    LaunchedEffect(webView, isLoading, selectedTab) {
        while (true) {
            if (webView != null && !isLoading) {
                webView?.evaluateJavascript(
                    "(function() { " +
                    "   var res = {acc: '', ben: '', eml: '', url: window.location.href, title: '', isLogin: false, dash: {assoc: '', update: '', accounts: []}, loans: []}; " +
                    "   try { " +
                    "       var cleanText = function(el) { return (el ? el.innerText : '').trim(); }; "+
                    "       if (window.zk && zk.Widget) { " +
                    "           var getVal = function(id) { " +
                    "               var w = zk.Widget.\$('\$'+id); " +
                    "               return w ? (w.getValue ? w.getValue() : (w.getLabel ? w.getLabel() : '')) : ''; " +
                    "           }; " +
                    "           res.acc = getVal('account'); " +
                    "           res.ben = getVal('fullName'); " +
                    "           res.eml = getVal('email'); " +
                    "           if (zk.Widget.\$('\$logWin')) res.isLogin = true; " +
                    "       } " +
                    "       var labels = document.querySelectorAll('.z-label'); " +
                    "       for (var i=0; i<labels.length; i++) { " +
                    "           var txt = cleanText(labels[i]); " +
                    "           var tl = txt.toLowerCase(); " +
                    "           if (tl.indexOf('profil utilizator') !== -1) res.title = txt; " +
                    "           if (tl.indexOf('autentificare') === 0) res.isLogin = true; " +
                    "           if (!res.acc || !res.ben || !res.eml) { " +
                    "               var row = labels[i].closest('tr'); " +
                    "               if (row) { " +
                    "                   if (tl === 'cont:') { " +
                    "                       var vals = row.querySelectorAll('.z-label'); " +
                    "                       for (var j=0; j<vals.length; j++) if (vals[j] !== labels[i]) res.acc = cleanText(vals[j]); " +
                    "                   } else if (tl === 'beneficiar:') { " +
                    "                       var vals = row.querySelectorAll('.z-label'); " +
                    "                       for (var j=0; j<vals.length; j++) if (vals[j] !== labels[i]) res.ben = cleanText(vals[j]); " +
                    "                   } else if (tl === 'email:') { " +
                    "                       var inp = row.querySelector('input'); " +
                    "                       if (inp) res.eml = inp.value.trim(); " +
                    "                   } " +
                    "               } " +
                    "           } " +
                    "       } " +
                    "       var dashContent = document.getElementById('listaContent') || document.body; " +
                    "       var assocHeader = dashContent.querySelector('.collapsible_car h3'); " +
                    "       if (assocHeader) res.dash.assoc = cleanText(assocHeader); " +
                    "       var updateInfo = dashContent.querySelector('.collapsible_car h'); " +
                    "       if (updateInfo) res.dash.update = updateInfo.innerText.replace(/\\s+/g, ' ').trim(); " +
                    "       var fise = dashContent.querySelectorAll('.collapsible_fisa'); " +
                    "       fise.forEach(function(f, idx) { " +
                    "           var h3s = f.querySelectorAll('h3'); " +
                    "           var titleHtml = h3s[0] ? h3s[0].innerHTML : ''; " +
                    "           var title = titleHtml.split('<br>')[0].replace(/<[^>]*>?/gm, '').trim(); " +
                    "           var fisaNumOrDate = f.querySelector('font') ? cleanText(f.querySelector('font')) : ''; " +
                    "           var balance = h3s[1] ? cleanText(h3s[1]).replace('Sold:', '').trim() : ''; " +
                    "           var isImprumut = title.toLowerCase().includes('împrumut'); " +
                    "           var txs = []; " +
                    "           var next = f.nextElementSibling; " +
                    "           if (next && next.classList.contains('content')) { " +
                    "               var txBtns = next.querySelectorAll('button.collapsible'); " +
                    "               txBtns.forEach(function(tb) { " +
                    "                   var tds = tb.querySelectorAll('td'); " +
                    "                   if (tds.length < 3) return; " +
                    "                   var txData = { date: cleanText(tds[0]), number: '', description: '', value: cleanText(tds[2]) }; " +
                    "                   var numEl = tds[1]; " +
                    "                   if(numEl) { " +
                    "                       txData.number = numEl.innerHTML.split('<br>')[0].replace(/<[^>]*>?/gm, '').trim(); " +
                    "                       var fontEl = numEl.querySelector('font'); " +
                    "                       txData.description = fontEl ? cleanText(fontEl) : ''; " +
                    "                   } " +
                    "                   if (isImprumut) { " +
                    "                       var detailContent = tb.nextElementSibling; " +
                    "                       if (detailContent && detailContent.classList.contains('content')) { " +
                    "                           var rows = detailContent.querySelectorAll('tr'); " +
                    "                           var details = {}; " +
                    "                           rows.forEach(function(r) { " +
                    "                               var rowTds = r.querySelectorAll('td'); " +
                    "                               if (rowTds.length >= 2) { " +
                    "                                   var label = cleanText(rowTds[0]).toLowerCase(); " +
                    "                                   var val = cleanText(rowTds[rowTds.length - 1]); " +
                    "                                   if (label.includes('împrumut încasat') || label.includes('împrumut acordat')) details.incasat = val; " +
                    "                                   if (label.includes('dobânda încasată') || label.includes('dobânda calculată')) details.dobanda = val; " +
                    "                                   if (label.includes('sold împrumut')) details.soldImprumut = val; " +
                    "                                   if (label.includes('sold dobândă')) details.soldDobanda = val; " +
                    "                               } " +
                    "                           }); " +
                    "                           Object.assign(txData, details); " +
                    "                       } " +
                    "                   } " +
                    "                   txs.push(txData); " +
                    "               }); " +
                    "           } " +
                    "           if (isImprumut) { " +
                    "              res.loans.push({id: idx+'', name: title, numberAndDate: fisaNumOrDate.replace('din', '').trim(), balance: balance, transactions: txs}); " +
                    "           } else { " +
                    "              res.dash.accounts.push({id: idx+'', type: title, fisa: fisaNumOrDate.replace('Fișa:', '').trim(), balance: balance, transactions: txs}); " +
                    "           } " +
                    "       }); " +
                    "   } catch(e) { console.log('JS Err: ' + e.message); } " +
                    "   return JSON.stringify({acc: res.acc, ben: res.ben, eml: res.eml, url: window.location.href, title: res.title, isLogin: res.isLogin, dash: res.dash, loans: res.loans}); " +
                    "})()", { data ->
                        if (data != "null" && data != null) {
                            try {
                                val cleanData = data.replace("^\"|\"$".toRegex(), "").replace("\\\\", "\\").replace("\\\"", "\"")
                                val json = org.json.JSONObject(cleanData)
                                
                                val acc = json.optString("acc")
                                if (acc.isNotEmpty()) profileAccount = acc
                                val ben = json.optString("ben")
                                if (ben.isNotEmpty()) profileBeneficiary = ben
                                val eml = json.optString("eml")
                                if (eml.isNotEmpty()) profileEmail = eml
                                
                                val currentUrl = json.optString("url")
                                val sessionTimeoutDetected = json.optBoolean("isLogin")
                                
                                val isLogin = sessionTimeoutDetected || currentUrl.contains("#p_login") || currentUrl.endsWith("homecar.ro/") || currentUrl.endsWith("homecar.ro/#")
                                val isDashboard = currentUrl.contains("#p_lista")
                                val isProfile = currentUrl.contains("#p_profile_user")
                                val isLoans = currentUrl.contains("#p_lista")

                                if (isDashboard && isLoggingIn) {
                                    if (username.isNotEmpty() && password.isNotEmpty()) {
                                        credentialStorage.saveCredentials(username, password)
                                    }
                                    isLoggingIn = false
                                }

                                showNativeLogin = isLogin
                                showNativeDashboard = isDashboard && selectedTab == 0
                                showNativeLoans = isLoans && selectedTab == 1
                                showNativePortal = selectedTab == 3
                                showNativeProfile = isProfile && selectedTab == 2
                                
                                if (isDashboard) {
                                    val dash = json.optJSONObject("dash")
                                    associationName = dash?.optString("assoc") ?: ""
                                    lastUpdate = dash?.optString("update") ?: ""
                                    val accountsArray = dash?.optJSONArray("accounts")
                                    dashboardAccounts = jsonToAccounts(accountsArray)

                                    val loansArray = json.optJSONArray("loans")
                                    imprumuturi = jsonToImprumuturi(loansArray)

                                    pageTitle = when(selectedTab) {
                                        0 -> "Fonduri sociale"
                                        1 -> "Împrumuturi"
                                        3 -> "Portal Web"
                                        else -> pageTitle
                                    }
                                } else if (isProfile) {
                                    val t = json.optString("title")
                                    if (t.isNotEmpty()) pageTitle = t
                                }

                                if (isLogin || isDashboard || isProfile) {
                                    if (!isSynchronized) {
                                        isSynchronized = true
                                        isInitialLoad = false
                                    }
                                }
                            } catch (e: Exception) { Log.e("HomeCarSync", e.toString()) }
                        }
                    }
                )
            }
            delay(500)
        }
    }

    LaunchedEffect(isLoggingIn) {
        if (isLoggingIn) {
            var retryCount = 0
            while (isLoggingIn && retryCount < 30) {
                delay(500)
                webView?.evaluateJavascript(
                    "(function() { " +
                    "   var err = document.querySelector('.warn.z-label'); " +
                    "   return (err && err.innerText.trim().length > 0) ? err.innerText : null; " +
                    "})()", { error ->
                        if (error != "null" && error != null) {
                            val errorText = error.replace("\"", "").trim()
                            if (errorText.isNotEmpty()) {
                                loginError = errorText
                                isLoggingIn = false
                            }
                        }
                    }
                )
                retryCount++
            }
            if (isLoggingIn) isLoggingIn = false
        }
    }

    BackHandler(enabled = canGoBack && !showNativeLogin && !showNativeProfile && !showNativeDashboard && !showNativeLoans && !showNativePortal) {
        webView?.goBack()
    }

    val performLogin: (String, String) -> Unit = { u, p ->
        isLoggingIn = true; loginError = null
        val escapedUser = u.replace("'", "\\'")
        val escapedPass = p.replace("'", "\\'")
        webView?.evaluateJavascript(
            "(function() { " +
            "   function fill(el, val) { " +
            "       if (!el) return; " +
            "       el.focus(); el.value = val; " +
            "       if (window.zk && zk.Widget) { " +
            "           var w = zk.Widget.\$(el); " +
            "           if (w) { w.setValue(val); w.fire('onChange', {value: val}, {toServer: true}); } " +
            "       } " +
            "       el.dispatchEvent(new Event('input', { bubbles: true })); el.blur(); " +
            "   } " +
            "   var u, p; var ls = document.querySelectorAll('.z-label'); " +
            "   for (var i=0; i<ls.length; i++) { " +
            "       var r = ls[i].closest('.z-row'); " +
            "       if (r) { " +
            "           if (ls[i].innerText.toLowerCase().includes('utilizator')) u = r.querySelector('input'); " +
            "           if (ls[i].innerText.toLowerCase().includes('parola')) p = r.querySelector('input'); " +
            "       } " +
            "   } " +
            "   fill(u, '$escapedUser'); fill(p, '$escapedPass'); " +
            "   setTimeout(function() { " +
            "       var bs = document.querySelectorAll('.z-button'); " +
            "       for (var i=0; i<bs.length; i++) { if (bs[i].innerText.toLowerCase().includes('logare')) { bs[i].click(); break; } } " +
            "   }, 800); " +
            "})()", null
        )
    }

    HomeCarContent(
        isLoading = isLoading,
        isInitialLoad = isInitialLoad,
        isSynchronized = isSynchronized,
        showNativeLogin = showNativeLogin,
        showNativeProfile = showNativeProfile,
        showNativeDashboard = showNativeDashboard,
        showNativeLoans = showNativeLoans,
        showNativePortal = showNativePortal,
        portalUrl = portalUrl,
        pageTitle = pageTitle,
        selectedTab = selectedTab,
        username = username,
        password = password,
        loginError = loginError,
        isLoggingIn = isLoggingIn,
        showFingerprint = showFingerprint,
        profileAccount = profileAccount,
        profileBeneficiary = profileBeneficiary,
        profileEmail = profileEmail,
        isChangingPassword = isChangingPassword,
        associationName = associationName,
        lastUpdate = lastUpdate,
        accounts = dashboardAccounts,
        imprumuturi = imprumuturi,
        onUsernameChange = { username = it; loginError = null },
        onPasswordChange = { password = it; loginError = null },
        onEmailChange = { profileEmail = it },
        onToggleChangePassword = { isChangingPassword = !isChangingPassword },
        onLoginClick = { performLogin(username, password) },
        onFingerprintClick = {
            biometricManager.promptForBiometricAuth(
                activity,
                onSuccess = {
                    val storedUser = credentialStorage.getUsername()
                    val storedPass = credentialStorage.getPassword()
                    if (storedUser != null && storedPass != null) {
                        performLogin(storedUser, storedPass)
                    }
                },
                onError = { _, err -> Log.e("Biometric", err.toString()) }
            )
        },
        onTabClick = { tabIndex ->
            selectedTab = tabIndex
            when (tabIndex) {
                0 -> webView?.loadUrl(dashboardUrl)
                1 -> webView?.loadUrl(loansUrl)
                2 -> webView?.loadUrl(profileUrl)
                3 -> { pageTitle = "Portal Web" }
            }
        },
        onLogoutClick = {
            credentialStorage.clearCredentials()
            webView?.evaluateJavascript(
                "(function() { " +
                "   var logout = document.querySelector('.logout'); " +
                "   if (logout) logout.click(); " +
                "   else { window.location.href = '/logout'; } " +
                "})()", null
            )
        },
        onProfileSave = {
            val escapedEmail = profileEmail.replace("'", "\\'")
            webView?.evaluateJavascript(
                "(function() { " +
                "   if (window.zk && zk.Widget) { " +
                "       var wE = zk.Widget.\$('\$email'); " +
                "       if (wE) { wE.setValue('$escapedEmail'); wE.fire('onChange', {value: '$escapedEmail'}, {toServer: true}); } " +
                "       var wS = zk.Widget.\$('\$saveProfile'); " +
                "       if (wS) wS.fire('onClick', null, {toServer: true}); " +
                "   } " +
                "})()", null
            )
        },
        onProfileCancel = {
            webView?.evaluateJavascript(
                "(function() { " +
                "   if (window.zk && zk.Widget) { " +
                "       var wC = zk.Widget.\$('\$renunta'); " +
                "       if (wC) wC.fire('onClick', null, {toServer: true}); " +
                "   } " +
                "})()", null
            )
        },
        webViewContent = {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        CookieManager.getInstance().setAcceptCookie(true)
                        CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                        webChromeClient = object : WebChromeClient() {
                            override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                                Log.d("HomeCarJS", "${consoleMessage?.message()}")
                                return true
                            }
                        }
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                isLoading = true
                                super.onPageStarted(view, url, favicon)
                            }
                            override fun onPageFinished(view: WebView?, url: String?) {
                                isLoading = false
                                canGoBack = view?.canGoBack() ?: false
                                
                                val css = """
                                    ${WebStyles.BASE_CSS}
                                    ${DashboardConstants.CSS}
                                    ${ProfileConstants.CSS}
                                    .z-page { opacity: 0 !important; pointer-events: none !important; }
                                """.trimIndent().replace("\n", " ")

                                view?.evaluateJavascript(
                                    "(function() { " +
                                    "   var s = document.getElementById('native-style-override');" +
                                    "   if (!s) { s = document.createElement('style'); s.id = 'native-style-override'; document.head.appendChild(s); }" +
                                    "   s.innerHTML = '$css'; " +
                                    "   return null; " +
                                    "})()", null
                                )
                                super.onPageFinished(view, url)
                            }
                            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false
                        }
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            loadWithOverviewMode = true
                            useWideViewPort = true
                            userAgentString = userAgentString.replace("; wv", "")
                        }
                        loadUrl(loginUrl)
                        webView = this
                    }
                },
                update = { webView = it },
                modifier = Modifier.fillMaxSize()
            )
        }
    )
}

fun jsonToAccounts(jsonArray: JSONArray?): List<Account> {
    val list = mutableListOf<Account>()
    if (jsonArray == null) return list
    for (i in 0 until jsonArray.length()) {
        val a = jsonArray.getJSONObject(i)
        val txsArray = a.optJSONArray("transactions")
        val txs = mutableListOf<Transaction>()
        if (txsArray != null) {
            for (j in 0 until txsArray.length()) {
                val t = txsArray.getJSONObject(j)
                txs.add(Transaction(t.getString("date"), t.getString("number"), t.getString("description"), t.getString("value")))
            }
        }
        list.add(Account(a.getString("id"), a.getString("type"), a.getString("fisa"), a.getString("balance"), txs))
    }
    return list
}

fun jsonToImprumuturi(jsonArray: JSONArray?): List<Imprumut> {
    val list = mutableListOf<Imprumut>()
    if (jsonArray == null) return list
    for (i in 0 until jsonArray.length()) {
        val imprumutJson = jsonArray.getJSONObject(i)
        val txsArray = imprumutJson.optJSONArray("transactions")
        val txs = mutableListOf<ImprumutTransaction>()
        if (txsArray != null) {
            for (j in 0 until txsArray.length()) {
                val t = txsArray.getJSONObject(j)
                txs.add(
                    ImprumutTransaction(
                        date = t.optString("date"),
                        number = t.optString("number"),
                        description = t.optString("description"),
                        value = t.optString("value"),
                        incasat = t.optString("incasat"),
                        dobanda = t.optString("dobanda"),
                        soldImprumut = t.optString("soldImprumut"),
                        soldDobanda = t.optString("soldDobanda")
                    )
                )
            }
        }
        list.add(
            Imprumut(
                id = imprumutJson.getString("id"),
                name = imprumutJson.getString("name"),
                numberAndDate = imprumutJson.getString("numberAndDate"),
                balance = imprumutJson.getString("balance"),
                transactions = txs
            )
        )
    }
    return list
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeCarContent(
    isLoading: Boolean,
    isInitialLoad: Boolean,
    isSynchronized: Boolean,
    showNativeLogin: Boolean,
    showNativeProfile: Boolean,
    showNativeDashboard: Boolean,
    showNativeLoans: Boolean,
    showNativePortal: Boolean,
    portalUrl: String,
    pageTitle: String,
    selectedTab: Int,
    username: String,
    password: String,
    loginError: String?,
    isLoggingIn: Boolean,
    showFingerprint: Boolean,
    profileAccount: String,
    profileBeneficiary: String,
    profileEmail: String,
    isChangingPassword: Boolean,
    associationName: String,
    lastUpdate: String,
    accounts: List<Account>,
    imprumuturi: List<Imprumut>,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onToggleChangePassword: () -> Unit,
    onLoginClick: () -> Unit,
    onFingerprintClick: () -> Unit,
    onTabClick: (Int) -> Unit,
    onLogoutClick: () -> Unit,
    onProfileSave: () -> Unit,
    onProfileCancel: () -> Unit,
    webViewContent: @Composable () -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.White,
        topBar = {
            if (!showNativeLogin && isSynchronized) {
                DashboardTopBar(title = pageTitle, onLogoutClick = onLogoutClick)
            }
        },
        bottomBar = {
            if (!showNativeLogin && isSynchronized) {
                NavigationBar(
                    containerColor = Color.White,
                    contentColor = Color(0xFF0088cc),
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { onTabClick(0) },
                        icon = { Icon(Icons.Filled.AccountBalanceWallet, contentDescription = "Fonduri") },
                        label = { Text("Fonduri") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF0088cc),
                            selectedTextColor = Color(0xFF0088cc),
                            indicatorColor = Color(0xFFe6f3ff)
                        )
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { onTabClick(1) },
                        icon = { Icon(Icons.Filled.Money, contentDescription = "Împrumuturi") },
                        label = { Text("Împrumuturi") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF0088cc),
                            selectedTextColor = Color(0xFF0088cc),
                            indicatorColor = Color(0xFFe6f3ff)
                        )
                    )
                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { onTabClick(3) },
                        icon = { Icon(Icons.Filled.Language, contentDescription = "Portal") },
                        label = { Text("Portal") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF0088cc),
                            selectedTextColor = Color(0xFF0088cc),
                            indicatorColor = Color(0xFFe6f3ff)
                        )
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { onTabClick(2) },
                        icon = { Icon(Icons.Filled.Person, contentDescription = "Profil") },
                        label = { Text("Profil") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF0088cc),
                            selectedTextColor = Color(0xFF0088cc),
                            indicatorColor = Color(0xFFe6f3ff)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .graphicsLayer { alpha = if (!isSynchronized || showNativeLogin || showNativeProfile || showNativeDashboard || showNativeLoans || showNativePortal) 0f else 1f }
            ) {
                webViewContent()
            }

            AnimatedVisibility(
                visible = showNativeLogin && isSynchronized,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                NativeLoginUI(
                    username = username,
                    password = password,
                    loginError = loginError,
                    isLoggingIn = isLoggingIn,
                    showFingerprint = showFingerprint,
                    onUsernameChange = onUsernameChange,
                    onPasswordChange = onPasswordChange,
                    onLoginClick = onLoginClick,
                    onFingerprintClick = onFingerprintClick
                )
            }

            AnimatedVisibility(
                visible = showNativeDashboard && isSynchronized,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    DashboardUI(
                        associationName = associationName,
                        lastUpdate = lastUpdate,
                        accounts = accounts,
                        isLoading = isLoading
                    )
                }
            }

            AnimatedVisibility(
                visible = showNativeLoans && isSynchronized,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                 Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    ImprumuturiUI(imprumuturi = imprumuturi, isLoading = isLoading)
                }
            }

            AnimatedVisibility(
                visible = showNativePortal && isSynchronized,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    PortalWebUI(url = portalUrl)
                }
            }
            
            AnimatedVisibility(
                visible = showNativeProfile && isSynchronized,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    ProfileUI(
                        account = profileAccount,
                        beneficiary = profileBeneficiary,
                        email = profileEmail,
                        onEmailChange = onEmailChange,
                        isChangingPassword = isChangingPassword,
                        onToggleChangePassword = onToggleChangePassword,
                        onSaveClick = onProfileSave,
                        onCancelClick = onProfileCancel
                    )
                }
            }

            AnimatedVisibility(visible = isInitialLoad || !isSynchronized, exit = fadeOut()) {
                Box(modifier = Modifier.fillMaxSize().background(Color.White), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "C.A.R. Solidaritatea",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0088cc),
                            modifier = Modifier.padding(bottom = 24.dp)
                        )
                        Image(painter = painterResource(id = R.drawable.car_logo), contentDescription = "Logo", modifier = Modifier.size(180.dp), contentScale = ContentScale.Fit)
                        Spacer(modifier = Modifier.height(24.dp))
                        CircularProgressIndicator(color = Color(0xFF0088cc))
                        Text(text = "Se încarcă...", modifier = Modifier.padding(top = 16.dp), style = MaterialTheme.typography.bodyMedium, color = Color(0xFF242d36))
                    }
                }
            }
            
            if (isLoading && isSynchronized && !showNativeLogin && !showNativeProfile && !showNativeDashboard && !showNativeLoans && !showNativePortal) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(top = innerPadding.calculateTopPadding()),
                    color = Color(0xFF0088cc),
                    trackColor = Color.Transparent)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeCarWrapperPreview() {
    val imprumuturi = listOf(
        Imprumut(
            id = "1",
            name = "Împrumut",
            numberAndDate = "415 din 27.11.2025",
            balance = "2,736.00",
            transactions = listOf(
                ImprumutTransaction(
                    date = "30.01.2026",
                    number = "2238504",
                    description = "NITESCU I ION 810",
                    value = "1,500.00",
                    incasat = "1,472.00",
                    dobanda = "28.00",
                    soldImprumut = "2,736.00",
                    soldDobanda = "196.00"
                )
            )
        )
    )
    CARSolidaritateaTheme(darkTheme = false) {
        HomeCarContent(
            isLoading = false,
            isInitialLoad = false,
            isSynchronized = true,
            showNativeLogin = false,
            showNativeProfile = false,
            showNativeDashboard = false,
            showNativeLoans = true,
            showNativePortal = false,
            portalUrl = "https://cargorj.ro/",
            pageTitle = "Împrumuturi",
            selectedTab = 1,
            username = "",
            password = "",
            loginError = null,
            isLoggingIn = false,
            showFingerprint = true,
            profileAccount = "nyl",
            profileBeneficiary = "NITESCU ION-LAURENTIU",
            profileEmail = "contact@nyl.ro",
            isChangingPassword = false,
            associationName = "ASOC. C.A.R. SOLIDARITATEA",
            lastUpdate = "Ultima actualizare: 17.02.2026 07:46:17",
            accounts = listOf(
                Account("1", "Fond social lunar", "1", "32,832.00", emptyList())
            ),
            imprumuturi = imprumuturi,
            onUsernameChange = {},
            onPasswordChange = {},
            onEmailChange = {},
            onToggleChangePassword = {},
            onLoginClick = {},
            onFingerprintClick = {},
            onTabClick = {},
            onLogoutClick = {},
            onProfileSave = {},
            onProfileCancel = {},
            webViewContent = {
                Box(modifier = Modifier.fillMaxSize().background(Color.LightGray), contentAlignment = Alignment.Center) {
                    Text("WebView Content Placeholder")
                }
            }
        )
    }
}
