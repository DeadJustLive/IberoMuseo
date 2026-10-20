// @pca:start
// @id(core.i18n.translations)
// @kind(util)
// @limit(lines: 185)
// @contract(translations: es, pt, en, zh, forLanguage(lang))
// @relates(core.i18n.language)
// @relates(core.i18n.strings)
// @desc(Diccionario centralizado de textos por página en Español, Portugués, Inglés y Chino Simplificado)
// @pca:end
package cl.duoc.iberomuseos.core.i18n

object AppTranslations {

    val es = AppStrings(
        shell = ShellStrings(
            navHome = "Inicio", navCatalog = "Catálogo", navMap = "Mapa", navShipping = "Envíos", navOrders = "Pedidos",
            titleCart = "Carrito", titleFavorites = "Mis Favoritos", titleCheckout = "Pasarela de Pago", titleSettings = "Ajustes",
            navBack = "Volver", viewCartFab = { n -> "Ver carrito ($n)" },
            offlineBanner = "Modo sin conexión activo · Operando con base de datos Room local",
            offlineSnackbar = "Modo Offline activo · Datos resguardados en Room",
        ),
        home = HomeStrings(
            brandName = "Museo de los Museos", recentlyViewedTitle = "Vistos recientemente",
            activeOrderAction = "Ver el seguimiento del pedido", featuredEyebrow = "Próximo inicio",
            featuredCta = "Ver programa", emptyMessage = "No hay contenido disponible por ahora.", retryButton = "Reintentar",
        ),
        catalog = CatalogStrings(
            searchPlaceholder = "Buscar cursos y productos...",
            exploreByCategoryTitle = "Explorar por categoría",
            exploreByCategorySubtitle = "Selecciona una línea curatorial o usa el buscador superior.",
            viewAllProductsButton = { total -> "Ver todos los productos y cursos ($total)" },
            filterButtonDesc = "Filtros del catálogo, sin filtros activos",
            activeFilterButtonDesc = "Filtros del catálogo, filtros activos aplicados",
            favoritesButtonDesc = "Abrir Mis Favoritos",
            scannerButtonDesc = "Abrir escáner de código de barras EAN-13 y QR",
            addToCartButton = "Agregar al carrito",
        ),
        map = MapStrings(
            searchPlaceholder = "Buscar museo o ciudad...", filterAll = "Todos",
            activeMuseumsBadge = { n -> "$n museos" }, viewFullSheet = "Ver ficha completa",
            visitVirtualMuseum = "Visitar Museo Virtual", shareAction = "Compartir", closeAction = "Cerrar",
            coordinatesLabel = "Coordenadas:", virtualProjectTitle = "Investigación y Proyecto Virtual",
            specialtiesTitle = "Áreas de Especialización",
        ),
        cart = CartStrings(
            listHeader = "Productos en el carrito", clearAction = "Vaciar", summaryTitle = "Resumen del pedido",
            continueToQuote = "Continuar a cotización", keepShopping = "Seguir comprando",
            emptyTitle = "Tu carrito está vacío",
            emptyMessage = "Aún no has añadido ítems. Explora el catálogo de cursos, publicaciones y materiales.",
            emptyCta = "Explorar catálogo",
        ),
        shipping = ShippingStrings(
            destinationLabel = "Destino (Iberoamérica)", weightInputLabel = "Peso físico total (kg)",
            capa8RuleBanner = { kg -> "Regla Capa 8: Solo los libros y materiales físicos suman peso ($kg kg). Los cursos virtuales pesan 0.0 kg y están exentos de flete." },
            virtualExemptTitle = "Exento de Envío (EC-SHIP-01 · 0.0 kg)",
            virtualExemptBody = "Tu pedido contiene únicamente Cursos Virtuales (0.0 kg). No requiere courier ni genera cobro ($0 CLP).",
            proceedVirtualButton = "Pasar directo al pago ($0 Envío)",
            proceedWithCourier = { clp -> "Continuar a pasarela de pago ($clp CLP)" },
            shareQuoteButton = "Compartir cotización",
        ),
        checkout = CheckoutStrings(
            headerTitle = "Pasarela de Pago", step1SelectMethod = "1. Selecciona Medio de Pago",
            step2FinancialSummary = "2. Resumen Financiero", subtotalItemsLabel = "Subtotal ítems",
            totalFinalLabel = "Total Final a Pagar", confirmAndPayButton = "Pagar y Confirmar Pedido",
            orderConfirmedTitle = "Pedido Confirmado", viewInMyOrdersButton = "Ver en Mis Pedidos",
        ),
        orders = OrdersStrings(
            orderPrefix = "Pedido", tapToViewTracking = "Toca para ver trazabilidad",
            loadingOrders = "Sincronizando historial de pedidos desde Room...",
            emptyOrdersTitle = "Aún no tienes pedidos registrados",
            emptyOrdersSubtitle = "Cuando adquieras cursos virtuales o materiales de conservación, podrás seguir su trazabilidad aquí.",
            goToCatalogButton = "Ir al Catálogo",
            offlineFallbackBanner = "Sin conexión con API · Mostrando respaldo local (Room SQLite)",
        ),
        settings = SettingsStrings(
            screenTitle = "Configuración y Perfil",
            languageSectionTitle = "Idioma y Escritura Tipográfica",
            languageSectionSubtitle = "Cambia el idioma centralizado (ES / PT / EN / ZH) y adapta la fuente automáticamente",
            adaptiveFontNote = "Fuente activa adaptada al sistema de escritura seleccionado",
            screenReaderSectionTitle = "Accesibilidad TalkBack (Lectura de Pantalla)",
            screenReaderSectionSubtitle = "Etiquetas semánticas, encabezados navegables y montos hablados activados para personas ciegas",
        ),
        a11y = A11yStrings(
            selectedState = "Seleccionado", notSelectedState = "No seleccionado",
            filterCountrySpoken = { country, count -> "Filtrar mapa por $country, $count museos disponibles" },
            cartButtonSpoken = { count -> if (count == 0) "Carrito de compras vacío" else "Carrito de compras con $count artículos, tocar dos veces para abrir" },
            offlineActiveSpoken = "Aviso importante: Modo sin conexión activo, operando con base de datos Room local",
        ),
    )

    val pt = es.copy(
        shell = es.shell.copy(
            navHome = "Início", navCatalog = "Catálogo", navMap = "Mapa", navShipping = "Envios", navOrders = "Pedidos",
            titleCart = "Carrinho", titleFavorites = "Meus Favoritos", titleCheckout = "Pagamento", titleSettings = "Ajustes",
            navBack = "Voltar", viewCartFab = { n -> "Ver carrinho ($n)" },
            offlineBanner = "Modo offline ativo · Operando com banco de dados local Room",
            offlineSnackbar = "Modo Offline ativo · Dados salvos no Room",
        ),
        home = es.home.copy(
            brandName = "Museu dos Museus", recentlyViewedTitle = "Vistos recentemente",
            activeOrderAction = "Ver rastreamento do pedido", featuredEyebrow = "Próxima turma",
            featuredCta = "Ver programa", emptyMessage = "Nenhum conteúdo disponível no momento.", retryButton = "Tentar novamente",
        ),
        catalog = es.catalog.copy(
            searchPlaceholder = "Buscar cursos e produtos...",
            exploreByCategoryTitle = "Explorar por categoria",
            exploreByCategorySubtitle = "Selecione uma linha curatorial ou use a busca acima.",
            viewAllProductsButton = { total -> "Ver todos os produtos e cursos ($total)" },
            addToCartButton = "Adicionar ao carrinho",
        ),
        map = es.map.copy(
            searchPlaceholder = "Buscar museu ou cidade...", filterAll = "Todos",
            activeMuseumsBadge = { n -> "$n museus" }, viewFullSheet = "Ver ficha completa",
            visitVirtualMuseum = "Visitar Museu Virtual", shareAction = "Compartilhar", closeAction = "Fechar",
        ),
        cart = es.cart.copy(
            listHeader = "Produtos no carrinho", clearAction = "Limpar", summaryTitle = "Resumo do pedido",
            continueToQuote = "Continuar para cotação", keepShopping = "Continuar comprando",
            emptyTitle = "Seu carrinho está vazio", emptyCta = "Explorar catálogo",
        ),
        shipping = es.shipping.copy(
            destinationLabel = "Destino (Ibero-América)", weightInputLabel = "Peso físico total (kg)",
            proceedWithCourier = { clp -> "Continuar para pagamento ($clp CLP)" },
            shareQuoteButton = "Compartilhar cotação",
        ),
        checkout = es.checkout.copy(
            headerTitle = "Gateway de Pagamento", step1SelectMethod = "1. Selecione o Meio de Pagamento",
            step2FinancialSummary = "2. Resumo Financeiro", totalFinalLabel = "Total Final a Pagar",
            confirmAndPayButton = "Pagar e Confirmar Pedido", orderConfirmedTitle = "Pedido Confirmado",
            viewInMyOrdersButton = "Ver em Meus Pedidos",
        ),
        orders = es.orders.copy(
            orderPrefix = "Pedido", tapToViewTracking = "Toque para ver rastreamento",
            emptyOrdersTitle = "Você ainda não tem pedidos registrados", goToCatalogButton = "Ir ao Catálogo",
        ),
        settings = es.settings.copy(
            screenTitle = "Configurações e Perfil",
            languageSectionTitle = "Idioma e Tipografia Adaptativa",
        ),
    )

    val en = es.copy(
        shell = es.shell.copy(
            navHome = "Home", navCatalog = "Catalog", navMap = "Map", navShipping = "Shipping", navOrders = "Orders",
            titleCart = "Cart", titleFavorites = "My Favorites", titleCheckout = "Checkout", titleSettings = "Settings",
            navBack = "Back", viewCartFab = { n -> "View cart ($n)" },
            offlineBanner = "Offline mode active · Running on local Room database",
            offlineSnackbar = "Offline Mode active · Data safeguarded in Room",
        ),
        home = es.home.copy(
            brandName = "Museum of Museums", recentlyViewedTitle = "Recently viewed",
            activeOrderAction = "Track active order", featuredEyebrow = "Starting soon",
            featuredCta = "View syllabus", emptyMessage = "No content available right now.", retryButton = "Retry",
        ),
        catalog = es.catalog.copy(
            searchPlaceholder = "Search courses and products...",
            exploreByCategoryTitle = "Explore by category",
            exploreByCategorySubtitle = "Select a curatorial line or use the search bar above.",
            viewAllProductsButton = { total -> "View all products and courses ($total)" },
            addToCartButton = "Add to cart",
        ),
        map = es.map.copy(
            searchPlaceholder = "Search museum or city...", filterAll = "All",
            activeMuseumsBadge = { n -> "$n museums" }, viewFullSheet = "View full details",
            visitVirtualMuseum = "Visit Virtual Museum", shareAction = "Share", closeAction = "Close",
        ),
        cart = es.cart.copy(
            listHeader = "Items in cart", clearAction = "Clear", summaryTitle = "Order summary",
            continueToQuote = "Continue to shipping quote", keepShopping = "Keep shopping",
            emptyTitle = "Your cart is empty", emptyCta = "Explore catalog",
        ),
        shipping = es.shipping.copy(
            destinationLabel = "Destination (Ibero-America)", weightInputLabel = "Total physical weight (kg)",
            proceedWithCourier = { clp -> "Proceed to checkout ($clp CLP)" },
            shareQuoteButton = "Share quote",
        ),
        checkout = es.checkout.copy(
            headerTitle = "Payment Gateway", step1SelectMethod = "1. Select Payment Method",
            step2FinancialSummary = "2. Financial Summary", totalFinalLabel = "Final Total Due",
            confirmAndPayButton = "Pay & Confirm Order", orderConfirmedTitle = "Order Confirmed",
            viewInMyOrdersButton = "View in My Orders",
        ),
        orders = es.orders.copy(
            orderPrefix = "Order", tapToViewTracking = "Tap to view tracking timeline",
            emptyOrdersTitle = "No orders registered yet", goToCatalogButton = "Go to Catalog",
        ),
        settings = es.settings.copy(
            screenTitle = "Settings & Profile",
            languageSectionTitle = "Language & Adaptive Typography",
        ),
    )

    val zh = es.copy(
        shell = es.shell.copy(
            navHome = "首页", navCatalog = "目录", navMap = "地图", navShipping = "运费", navOrders = "订单",
            titleCart = "购物车", titleFavorites = "我的收藏", titleCheckout = "安全结账", titleSettings = "设置",
            navBack = "返回", viewCartFab = { n -> "查看购物车 ($n)" },
            offlineBanner = "离线模式已激活 · 正在使用本地 Room 数据库",
            offlineSnackbar = "离线模式 · 数据已保存在本地 Room",
        ),
        home = es.home.copy(
            brandName = "伊比利亚博物馆联盟", recentlyViewedTitle = "最近浏览",
            activeOrderAction = "查看订单物流追踪", featuredEyebrow = "即将开课",
            featuredCta = "查看课程", emptyMessage = "暂无可用内容。", retryButton = "重试",
        ),
        catalog = es.catalog.copy(
            searchPlaceholder = "搜索课程、出版物与文物修复材料...",
            exploreByCategoryTitle = "按类别浏览",
            exploreByCategorySubtitle = "选择馆藏类别或使用上方搜索栏。",
            viewAllProductsButton = { total -> "查看全部课程与商品 ($total)" },
            addToCartButton = "加入购物车",
        ),
        map = es.map.copy(
            searchPlaceholder = "搜索博物馆或城市...", filterAll = "全部",
            activeMuseumsBadge = { n -> "$n 座博物馆" }, viewFullSheet = "查看完整档案",
            visitVirtualMuseum = "访问虚拟博物馆", shareAction = "分享", closeAction = "关闭",
        ),
        cart = es.cart.copy(
            listHeader = "购物车商品", clearAction = "清空", summaryTitle = "订单摘要",
            continueToQuote = "继续计算运费", keepShopping = "继续浏览",
            emptyTitle = "您的购物车是空的", emptyCta = "浏览目录",
        ),
        shipping = es.shipping.copy(
            destinationLabel = "目的地 (伊比利亚美洲)", weightInputLabel = "实物总重量 (千克)",
            proceedWithCourier = { clp -> "前往结账 ($clp CLP)" },
            shareQuoteButton = "分享运费报价",
        ),
        checkout = es.checkout.copy(
            headerTitle = "支付网关", step1SelectMethod = "1. 选择支付方式",
            step2FinancialSummary = "2. 费用明细", totalFinalLabel = "应付总额",
            confirmAndPayButton = "确认支付订单", orderConfirmedTitle = "订单已确认",
            viewInMyOrdersButton = "在我的订单中查看",
        ),
        orders = es.orders.copy(
            orderPrefix = "订单", tapToViewTracking = "点击查看物流追踪",
            emptyOrdersTitle = "暂无历史订单", goToCatalogButton = "前往目录",
        ),
        settings = es.settings.copy(
            screenTitle = "设置与个人资料",
            languageSectionTitle = "语言与自适应字体 (CJK / 拉丁)",
        ),
    )

    fun forLanguage(language: AppLanguage): AppStrings = when (language) {
        AppLanguage.ES -> es
        AppLanguage.PT -> pt
        AppLanguage.EN -> en
        AppLanguage.ZH -> zh
    }
}
