package com.nyl.carsolidaritatea.ui.screens

object WebStyles {
    val BASE_CSS = """
        /* 1. Universal Web Removal */
        * { font-family: sans-serif !important; }
        div[id*='-chdex'][style*='background-color: #242d36'],
        div[class='z-div'][style*='background-color: #242d36'],
        #yCKQq0, #lFCPy, #hJsPq0, #hHGPq0, #hHGPo-head, .z-grid-header,
        a[href*='play.google.com'], a[href*='apps.apple.com'],
        tr[id*='Pa0-chdex'], tr[id*='Pb0-chdex'], tr[id*='Pd0-chdex'],
        tr[id*='HGPk-chdex'], tr[id*='HGPn-chdex2'] { 
            display: none !important; 
        }

        /* 2. Responsive Core and Reset */
        body, .z-page, .z-vlayout, table, tr, td, .z-grid, .z-grid-body, .z-window-content {
            width: 100% !important;
            max-width: 100vw !important;
            box-sizing: border-box !important;
            background: #ffffff !important;
            border: none !important;
            margin: 0 !important;
            padding: 0 !important;
            position: static !important;
        }
    """.trimIndent()
}
