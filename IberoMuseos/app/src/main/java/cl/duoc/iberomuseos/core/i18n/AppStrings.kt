// @pca:start
// @id(core.i18n.strings)
// @kind(model)
// @limit(lines: 160)
// @contract(models: AppStrings, ShellStrings, HomeStrings, CatalogStrings, MapStrings, CartStrings, ShippingStrings, CheckoutStrings, OrdersStrings, SettingsStrings, A11yStrings, LocalAppStrings, appStrings)
// @relates(core.i18n.translations)
// @desc(Contratos de textos centralizados por página/módulo para internacionalización y lectura asistida TalkBack)
// @pca:end
package cl.duoc.iberomuseos.core.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

@Immutable
data class ShellStrings(
    val navHome: String,
    val navCatalog: String,
    val navMap: String,
    val navShipping: String,
    val navOrders: String,
    val titleCart: String,
    val titleFavorites: String,
    val titleCheckout: String,
    val titleSettings: String,
    val navBack: String,
    val viewCartFab: (Int) -> String,
    val offlineBanner: String,
    val offlineSnackbar: String,
)

@Immutable
data class HomeStrings(
    val brandName: String,
    val recentlyViewedTitle: String,
    val activeOrderAction: String,
    val featuredEyebrow: String,
    val featuredCta: String,
    val emptyMessage: String,
    val retryButton: String,
)

@Immutable
data class CatalogStrings(
    val searchPlaceholder: String,
    val exploreByCategoryTitle: String,
    val exploreByCategorySubtitle: String,
    val viewAllProductsButton: (Int) -> String,
    val filterButtonDesc: String,
    val activeFilterButtonDesc: String,
    val favoritesButtonDesc: String,
    val scannerButtonDesc: String,
    val addToCartButton: String,
)

@Immutable
data class MapStrings(
    val searchPlaceholder: String,
    val filterAll: String,
    val activeMuseumsBadge: (Int) -> String,
    val viewFullSheet: String,
    val visitVirtualMuseum: String,
    val shareAction: String,
    val closeAction: String,
    val coordinatesLabel: String,
    val virtualProjectTitle: String,
    val specialtiesTitle: String,
)

@Immutable
data class CartStrings(
    val listHeader: String,
    val clearAction: String,
    val summaryTitle: String,
    val continueToQuote: String,
    val keepShopping: String,
    val emptyTitle: String,
    val emptyMessage: String,
    val emptyCta: String,
)

@Immutable
data class ShippingStrings(
    val destinationLabel: String,
    val weightInputLabel: String,
    val capa8RuleBanner: (Double) -> String,
    val virtualExemptTitle: String,
    val virtualExemptBody: String,
    val proceedVirtualButton: String,
    val proceedWithCourier: (String) -> String,
    val shareQuoteButton: String,
)

@Immutable
data class CheckoutStrings(
    val headerTitle: String,
    val step1SelectMethod: String,
    val step2FinancialSummary: String,
    val subtotalItemsLabel: String,
    val totalFinalLabel: String,
    val confirmAndPayButton: String,
    val orderConfirmedTitle: String,
    val viewInMyOrdersButton: String,
)

@Immutable
data class OrdersStrings(
    val orderPrefix: String,
    val tapToViewTracking: String,
    val loadingOrders: String,
    val emptyOrdersTitle: String,
    val emptyOrdersSubtitle: String,
    val goToCatalogButton: String,
    val offlineFallbackBanner: String,
)

@Immutable
data class SettingsStrings(
    val screenTitle: String,
    val languageSectionTitle: String,
    val languageSectionSubtitle: String,
    val adaptiveFontNote: String,
    val screenReaderSectionTitle: String,
    val screenReaderSectionSubtitle: String,
)

@Immutable
data class A11yStrings(
    val selectedState: String,
    val notSelectedState: String,
    val filterCountrySpoken: (String, Int) -> String,
    val cartButtonSpoken: (Int) -> String,
    val offlineActiveSpoken: String,
)

@Immutable
data class AppStrings(
    val shell: ShellStrings,
    val home: HomeStrings,
    val catalog: CatalogStrings,
    val map: MapStrings,
    val cart: CartStrings,
    val shipping: ShippingStrings,
    val checkout: CheckoutStrings,
    val orders: OrdersStrings,
    val settings: SettingsStrings,
    val a11y: A11yStrings,
)

val LocalAppStrings = staticCompositionLocalOf { AppTranslations.es }

val appStrings: AppStrings
    @Composable
    @ReadOnlyComposable
    get() = LocalAppStrings.current
