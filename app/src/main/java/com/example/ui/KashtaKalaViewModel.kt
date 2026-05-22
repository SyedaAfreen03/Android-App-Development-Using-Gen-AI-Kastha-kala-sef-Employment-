package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class KashtaKalaViewModel(
    application: Application,
    private val repository: KashtaKalaRepository
) : AndroidViewModel(application) {

    // Bottom Tab items
    enum class AppTab {
        CATALOG, ESTIMATOR, QUOTE_MAKER, PORTFOLIO
    }

    var currentTab by mutableStateOf(AppTab.CATALOG)

    // Language Settings Support
    enum class AppLanguage(val code: String, val displayName: String, val nativeName: String) {
        ENGLISH("en", "English", "English"),
        HINDI("hi", "Hindi", "हिन्दी"),
        KANNADA("kn", "Kannada", "ಕನ್ನಡ"),
        TELUGU("te", "Telugu", "తెలుగు")
    }

    var currentLanguage by mutableStateOf(AppLanguage.ENGLISH)

    private val translations = mapOf(
        AppLanguage.ENGLISH to mapOf(
            "app_title" to "Kashta-Kala",
            "app_tagline" to "Hardwood Cost Estimator & Professional Portfolio",
            "nav_catalog" to "Catalog",
            "nav_estimator" to "Estimator",
            "nav_quotes" to "Quotes",
            "nav_portfolio" to "My Works",
            "nav_cart" to "My Cart",
            "login_title" to "Artisan Sign In",
            "login_subtitle" to "Gain access to professional wood calculations & portfolio tracking",
            "email_label" to "Email or Username",
            "password_label" to "Password",
            "login_button" to "Verify & Sign In",
            "login_guest" to "Continue as Guest",
            "logout" to "Sign Out",
            "current_user" to "Active Artisan",
            "welcome" to "Welcome back",
            "select_language" to "Choose Language",
            "add_to_cart" to "Add to Cart",
            "added_to_cart_msg" to "Design added to cart!",
            "cart_title" to "Design Shopping Bag",
            "cart_empty" to "Your cart is currently empty! Add handcrafted designs from the Catalog tab.",
            "cart_item_qty" to "Quantity",
            "cart_total" to "Total Estimated Project Cost",
            "checkout_btn" to "Generate Combined Quote",
            "customer_name" to "Customer Name",
            "contact_no" to "Contact Number",
            "wood_type" to "Wood Type",
            "complexity" to "Complexity",
            "dimensions" to "Dimensions",
            "price_details" to "Pricing Breakdown",
            "wood_preset" to "Wood Presets",
            "custom_rate" to "Custom Rate (per sqft)",
            "estimator_title" to "Hardwood Cost Estimator",
            "wood_volume" to "Wood Volume / Area",
            "area_mode" to "Area Mode (Sq.Ft)",
            "volume_mode" to "Volume Mode (Cu.Ft)",
            "length" to "Length (Feet)",
            "width" to "Width (Feet)",
            "thickness" to "Thickness (Inches)",
            "quantity" to "Quantity (Pieces)",
            "estimated_cost" to "Calculated Raw Cost",
            "material_rate" to "Material Rate",
            "save_to_portfolio" to "Save to Portfolio",
            "feedback" to "Customer Feedback",
            "details" to "Product Details",
            "create_quote" to "Create & Print Quote",
            "discount" to "Discount",
            "labor" to "Labor / Crafting Cost",
            "hardware" to "Hardware & Joints Cost",
            "polishing" to "Polish & Finishing Cost",
            "quote_created" to "Quote successfully created and saved in SQLite database!",
            "cart_checkout_notes" to "Checkout of %d catalog items.",
            "bed" to "Bed Frame",
            "sofa" to "Sofa / Couch",
            "cabinet" to "Cabinet / Almirah",
            "dining" to "Dining Table Set",
            "favorites_only" to "Show Favorites Only",
            "all_categories" to "All Wooden Works",
            "quick_login" to "One-Tap Demo Login",
            "register_title" to "Create Account",
            "no_acct" to "Don't have an account?",
            "already_acct" to "Already have an account?",
            "signup_btn" to "Sign Up",
            "validation_err" to "Please enter valid details",
            "quote_list" to "Saved Estimates & Quotes",
            "checkout_header" to "Final Checkout Estimate",
            "cart_summary" to "Order Summary"
        ),
        AppLanguage.HINDI to mapOf(
            "app_title" to "काष्ठ-कला",
            "app_tagline" to "लकड़ी कला एवं अचल संपत्ति लागत गणक",
            "nav_catalog" to "कैटलॉग",
            "nav_estimator" to "लागत गणक",
            "nav_quotes" to "कोटेशन सूची",
            "nav_portfolio" to "मेरा काम",
            "nav_cart" to "मेरी कार्ट",
            "login_title" to "कारीगर लॉगिन",
            "login_subtitle" to "व्यावसायिक लकड़ी गणना और पोर्टफोलियो प्रबंधन",
            "email_label" to "ईमेल / उपयोगकर्ता का नाम",
            "password_label" to "पासवर्ड",
            "login_button" to "सत्यापित करें और प्रवेश करें",
            "login_guest" to "अतिथि के रूप में जारी रखें",
            "logout" to "लॉग आउट",
            "current_user" to "सक्रिय कारीगर",
            "welcome" to "स्वागत है",
            "select_language" to "भाषा चुनें",
            "add_to_cart" to "कार्ट में जोड़ें",
            "added_to_cart_msg" to "कैटलॉग आइटम सफलतापूर्वक कार्ट में जुड़ गया!",
            "cart_title" to "डिजाइन शॉपिंग बैग",
            "cart_empty" to "आपकी कार्ट अभी खाली है! कैटलॉग टैब से हाथ से बने डिज़ाइनों को जोड़ें।",
            "cart_item_qty" to "मात्रा",
            "cart_total" to "कुल अनुमानित परियोजना लागत",
            "checkout_btn" to "संयुक्त कोटेशन बनाएं",
            "customer_name" to "ग्राहक का नाम",
            "contact_no" to "संपर्क नंबर",
            "wood_type" to "लकड़ी का प्रकार",
            "complexity" to "जटिलता स्तर",
            "dimensions" to "आयाम/माप",
            "price_details" to "मूल्य ब्योरा",
            "wood_preset" to "लकड़ी के प्रकार",
            "custom_rate" to "अनुकूलित दर (अनुमानित)",
            "estimator_title" to "लकड़ी लागत गणक",
            "wood_volume" to "लकड़ी का आयतन / क्षेत्रफल",
            "area_mode" to "क्षेत्रफल मोड (वर्ग फीट)",
            "volume_mode" to "आयतन मोड (घन फीट)",
            "length" to "लंबाई (फीट)",
            "width" to "चौड़ाई (फीट)",
            "thickness" to "मोटाई (इंच)",
            "quantity" to "मात्रा (नग)",
            "estimated_cost" to "परिकलित कच्ची लागत",
            "material_rate" to "सामग्री दर",
            "save_to_portfolio" to "पोर्टफोलियो में सहेजें",
            "feedback" to "ग्राहक प्रतिक्रिया",
            "details" to "उत्पाद विवरण",
            "create_quote" to "कोटेशन सहेजें",
            "discount" to "छूट",
            "labor" to "नक्काशी / श्रम लागत",
            "hardware" to "हार्डवेयर और जोड़ लागत",
            "polishing" to "पॉलिश और फिनिशिंग लागत",
            "quote_created" to "कोटेशन सफलतापूर्वक बनाया गया और सहेजा गया!",
            "cart_checkout_notes" to "%d कैटलॉग आइटम का संयुक्त चेकआउट।",
            "bed" to "पलंग / बिस्तर",
            "sofa" to "सोफा / काउच",
            "cabinet" to "अलमारी / कैबिनेट",
            "dining" to "डाइनिंग टेबल",
            "favorites_only" to "केवल पसंदीदा दिखाएं",
            "all_categories" to "सभी लकड़ी के कार्य",
            "quick_login" to "डेमो लॉगिन",
            "register_title" to "खाटा बनाएं",
            "no_acct" to "खाता नहीं है?",
            "already_acct" to "पहले से खाता है?",
            "signup_btn" to "रजिस्टर करें",
            "validation_err" to "कृपया सही विवरण प्रविष्ट करें",
            "quote_list" to "सहेजे गए अनुमान और कोटेशन",
            "checkout_header" to "अंतिम चेकआउट कोटेशन",
            "cart_summary" to "ऑर्डर सारांश"
        ),
        AppLanguage.KANNADA to mapOf(
            "app_title" to "ಕಾಷ್ಠ-ಕಲಾ",
            "app_tagline" to "ಮರಗೆಲಸ ವೆಚ್ಚ ಅಂದಾಜುಗಾರ ಮತ್ತು ವೃತ್ತಿಪರ ಪೋರ್ಟ್ಫೋಲಿಯೋ",
            "nav_catalog" to "ಕ್ಯಾಟಲಾಗ್",
            "nav_estimator" to "ವೆಚ್ಚ ಅಂದಾಜುಗಾರ",
            "nav_quotes" to "ಕೋಟ್ ಲಿಸ್ಟ್",
            "nav_portfolio" to "ನನ್ನ ಕೆಲಸ",
            "nav_cart" to "ನನ್ನ ಕಾರ್ಟ್",
            "login_title" to "ಲಾಗಿನ್ ಮಾಡಿ",
            "login_subtitle" to "ವೃತ್ತಿಪರ ಮರದ ಲೆಕ್ಕಾಚಾರಗಳು ಮತ್ತು ಪೋರ್ಟ್ಫೋಲಿಯೊ ನಿರ್ವಹಣೆ",
            "email_label" to "ಇಮೇಲ್ / ಬಳಕೆದಾರ ಹೆಸರು",
            "password_label" to "ಪಾಸ್‌ವರ್ಡ್",
            "login_button" to "ಪರಿಶೀಲಿಸಿ ಲಾಗಿನ್ ಮಾಡಿ",
            "login_guest" to "ಅತಿಥಿಯಾಗಿ ಮುಂದುವರಿಯಿರಿ",
            "logout" to "ಸೈನ್ ಔಟ್",
            "current_user" to "ಸಕ್ರಿಯ ಉದ್ಯೋಗಿ",
            "welcome" to "ಸ್ವಾಗತ",
            "select_language" to "ಭಾಷೆ ಆಯ್ಕೆಮಾಡಿ",
            "add_to_cart" to "ಕಾರ್ಟ್‌ಗೆ ಸೇರಿಸಿ",
            "added_to_cart_msg" to "ವಿನ್ಯಾಸವನ್ನು ಕಾರ್ಟ್‌ಗೆ ಸೇರಿಸಲಾಗಿದೆ!",
            "cart_title" to "ವಿನ್ಯಾಸ ಶಾಪಿಂಗ್ ಬ್ಯಾಗ್",
            "cart_empty" to "ನಿಮ್ಮ ಕಾರ್ಟ್ ಖಾಲಿಯಾಗಿದೆ! ವಿನ್ಯಾಸಗಳನ್ನು ಕಾರ್ಟ್‌ಗೆ ಸೇರಿಸಿ.",
            "cart_item_qty" to "ಪ್ರಮಾಣ",
            "cart_total" to "ಒಟ್ಟು ಅಂದಾಜು ಯೋಜನಾ ವೆಚ್ಚ",
            "checkout_btn" to "ಕೋಟ್ ರಚಿಸಿ",
            "customer_name" to "ಗ್ರಾಹಕರ ಹೆಸರು",
            "contact_no" to "ಸಂಪರ್ಕ ಸಂಖ್ಯೆ",
            "wood_type" to "ಮರದ ಪ್ರಕಾರ",
            "complexity" to "ಸಂಕೀರ್ಣತೆ",
            "dimensions" to "ಆಯಾಮಗಳು",
            "price_details" to "ವೆಚ್ಚದ ಹಂಚಿಕೆ",
            "wood_preset" to "ಮರದ ಪ್ರಕಾರಗಳು",
            "custom_rate" to "ಕಸ್ಟಮ್ ದರ (ಚದರ ಅಡಿಗೆ)",
            "estimator_title" to "ಮರದ ವೆಚ್ಚ ಅಂದಾಜುಗಾರ",
            "wood_volume" to "ಮರದ ಪರಿಮಾಣ / ವಿಸ್ತೀರ್ಣ",
            "area_mode" to "ವಿಸ್ತೀರ್ಣ ಮೋಡ್ (ಚದರ ಅಡಿ)",
            "volume_mode" to "ಪರಿಮಾಣ ಮೋಡ್ (ಘನ ಅಡಿ)",
            "length" to "ಉದ್ದ (ಅಡಿ)",
            "width" to "ಅಗಲ (ಅಡಿ)",
            "thickness" to "ದಪ್ಪ (ಇಂಚು)",
            "quantity" to "ಪ್ರಮಾಣ (ನಗ)",
            "estimated_cost" to "ಲೆಕ್ಕಾಚಾರದ ಮರದ ವೆಚ್ಚ",
            "material_rate" to "ವಸ್ತು ದರ",
            "save_to_portfolio" to "ಪೋರ್ಟ್ಫೋಲಿಯೊಗೆ ಉಳಿಸಿ",
            "feedback" to "ಗ್ರಾಹಕರ ಪ್ರತಿಕ್ರಿಯೆ",
            "details" to "ಉತ್ಪನ್ನ ವಿವರ",
            "create_quote" to "ಕೋಟ್ ಉಳಿಸಿ",
            "discount" to "ರಿಯಾಯಿತಿ",
            "labor" to "ಕೂಲಿ ವೆಚ್ಚ",
            "hardware" to "ಹಾರ್ಡ್‌ವೇರ್ ವೆಚ್ಚ",
            "polishing" to "ಪಾಲಿಷ್ ಮತ್ತು ಫಿನಿಶಿಂಗ್ ವೆಚ್ಚ",
            "quote_created" to "ಕೋಟ್ ಯಶಸ್ವಿಯಾಗಿ ಡೇಟಾಬೇಸ್‌ನಲ್ಲಿ ಉಳಿಸಲಾಗಿದೆ!",
            "cart_checkout_notes" to "%d ವಿಧ್ಯಗಳ ಸಂಯೋಜಿತ ಚೆಕ್ಔಟ್.",
            "bed" to "ಹಾಸಿಗೆ / ಮಂಚ",
            "sofa" to "ಸೋಫಾ",
            "cabinet" to "ಅಲಮಾರಿ / ಕ್ಯಾಬಿನೆಟ್",
            "dining" to "ಊಟದ ಮೇಜು",
            "favorites_only" to "ಮೆಚ್ಚಿನವುಗಳನ್ನು ಮಾತ್ರ ತೋರಿಸಿ",
            "all_categories" to "ಎಲ್ಲಾ ಕೆಲಸಗಳು",
            "quick_login" to "ಡೆಮೊ ಲಾಗಿನ್",
            "register_title" to "ಖಾತೆ ತೆರೆಯಿರಿ",
            "no_acct" to "ಖಾತೆ ಇಲ್ಲವೇ?",
            "already_acct" to "ಈಗಾಗಲೇ ಖಾತೆ ಇದೆಯೇ?",
            "signup_btn" to "ಸೈನ್ ಅಪ್",
            "validation_err" to "ದಯವಿಟ್ಟು ದೃಢೀಕರಿಸಿ ನಮೂದಿಸಿ",
            "quote_list" to "ಉಳಿಸಿದ ಅಂದಾಜುಗಳು ಮತ್ತು ಕೋಟ್‌ಗಳು",
            "checkout_header" to "ಅಂತಿಮ ಚೆಕ್ಔಟ್ ಕೋಟ್",
            "cart_summary" to "ವಿವರಗಳು"
        ),
        AppLanguage.TELUGU to mapOf(
            "app_title" to "కాష్ఠ-కళ",
            "app_tagline" to "చెక్క పని ఖర్చు అంచనాదారుడు మరియు వృత్తిపరమైన పోర్ట్‌ఫోలియో",
            "nav_catalog" to "కేటలాగ్",
            "nav_estimator" to "ఖర్చు అంచనాదారు",
            "nav_quotes" to "కోట్స్",
            "nav_portfolio" to "నా పనులు",
            "nav_cart" to "నా కార్ట్",
            "login_title" to "కార్పెంటర్ సైన్ ఇన్",
            "login_subtitle" to "వృత్తిపరమైన లెక్కలు & పోర్ట్‌ఫోలియో కొరకు లాగిన్ అవ్వండి",
            "email_label" to "ఇమెయిల్ / యూజర్ నేమ్",
            "password_label" to "పాస్‌వర్డ్",
            "login_button" to "ధృవీకరించండి & లాగిన్ అవ్వండి",
            "login_guest" to "అతిథిగా కొనసాగండి",
            "logout" to "సైన్ అవుట్",
            "current_user" to "కార్యాచరణ కార్పెంటర్",
            "welcome" to "స్వాగతం",
            "select_language" to "భాష ఎంచుకోండి",
            "add_to_cart" to "కార్ట్‌కు జోడించు",
            "added_to_cart_msg" to "డిజైన్ కార్ట్‌లోకి జోడించబడింది!",
            "cart_title" to "షాపింగ్ కార్ట్",
            "cart_empty" to "మీ కార్ట్ ఖాళీగా ఉంది! డిజైన్లను కార్ట్‌లోకి జోడించండి.",
            "cart_item_qty" to "పరిమాణం",
            "cart_total" to "మొత్తం అంచనా ప్రాజెక్ట్ ఖర్చు",
            "checkout_btn" to "కోట్ సృష్టించండి",
            "customer_name" to "కస్టమర్ పేరు",
            "contact_no" to "కస్టమర్ నంబర్",
            "wood_type" to "కలప రకం",
            "complexity" to "క్లిష్టత",
            "dimensions" to "కొలతలు",
            "price_details" to "ధర వివరాలు",
            "wood_preset" to "కలప రకాలు",
            "custom_rate" to "కస్టమ్ ధర (చదరపు అడుగుకి)",
            "estimator_title" to "కలప ఖర్చు అంచనాదారు",
            "wood_volume" to "కలప వాల్యూమ్ / వైశాల్యం",
            "area_mode" to "వైశాల్యం మోడ్ (చదరపు అడుగులు)",
            "volume_mode" to "వాల్యూమ్ మోడ్ (ఘన అడుగులు)",
            "length" to "పొడవు (అడుగులు)",
            "width" to "వెడల్పు (అడుగులు)",
            "thickness" to "మందం (అంగుళాలు)",
            "quantity" to "పరిమాణము (ముక్కలు)",
            "estimated_cost" to "కలప ముడి ఖర్చు",
            "material_rate" to "సామాగ్రి రేటు",
            "save_to_portfolio" to "పోర్ట్‌ఫోలియోలో దాచు",
            "feedback" to "కస్టమర్ అభిప్రాయం",
            "details" to "ఉత్పత్తి వివరాలు",
            "create_quote" to "కోట్ దాచండి",
            "discount" to "డిస్కౌంట్",
            "labor" to "కూలి ఖర్చు",
            "hardware" to "హార్డ్‌వేర్ ఖర్చు",
            "polishing" to "పాలిష్ మరియు ఫినిషింగ్ ఖర్చు",
            "quote_created" to "కోట్ విజయవంతంగా భద్రపరచబడింది!",
            "cart_checkout_notes" to "%d వస్తువుల మిశ్రమ చెక్అవుట్.",
            "bed" to "మంచం",
            "sofa" to "సోఫా",
            "cabinet" to "అల్మారా",
            "dining" to "డైనింగ్ టೇబుల్",
            "favorites_only" to "ఇష్టమైనవి మాత్రమే చూపించు",
            "all_categories" to "అన్ని పనులు",
            "quick_login" to "డెమో లాగిన్",
            "register_title" to "ఖాతా సృಷ್ಟించండి",
            "no_acct" to "ఖాతా లేదా?",
            "already_acct" to "ఖాతా ఉందా?",
            "signup_btn" to "రిజిస్టర్ చేయండి",
            "validation_err" to "దయచేసి సరైన వివరాలు ఇవ్వండి",
            "quote_list" to "సహేజన అంచనాలు & కోట్స్",
            "checkout_header" to "అంతిమ చెక్ಔట్ కోట్",
            "cart_summary" to "సారాంశము"
        )
    )

    fun t(key: String): String {
        return translations[currentLanguage]?.get(key) ?: translations[AppLanguage.ENGLISH]?.get(key) ?: key
    }

    // User Session and Auth state
    var isLoggedIn by mutableStateOf(false)
    var loggedInUsername by mutableStateOf("")
    var loggedInUserEmail by mutableStateOf("")
    var isRegisterMode by mutableStateOf(false)

    val demoAccounts = listOf(
        Pair("ramesh@kashtakala.com", "Ramesh Carpenter"),
        Pair("shaynaz@kashtakala.com", "Shaynaz Kundan"),
        Pair("suresh@kashtakala.com", "Suresh Artisan")
    )

    // Cart State from database
    val allCartItems = repository.allCartItems.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun addToCart(design: FurnitureDesign, qty: Int, woodType: String, rate: Double) {
        viewModelScope.launch {
            val item = CartItem(
                designId = design.id,
                title = design.title,
                category = design.category,
                quantity = qty,
                woodType = woodType,
                estimatedWoodSqFt = design.estimatedWoodSqFt,
                ratePerSqFt = rate
            )
            repository.insertCartItem(item)
        }
    }

    fun incrementCartQty(item: CartItem) {
        viewModelScope.launch {
            repository.insertCartItem(item.copy(quantity = item.quantity + 1))
        }
    }

    fun decrementCartQty(item: CartItem) {
        if (item.quantity <= 1) {
            viewModelScope.launch {
                repository.deleteCartItem(item)
            }
        } else {
            viewModelScope.launch {
                repository.insertCartItem(item.copy(quantity = item.quantity - 1))
            }
        }
    }

    fun removeFromCart(item: CartItem) {
        viewModelScope.launch {
            repository.deleteCartItem(item)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    fun checkOutAndGenerateQuote(customerName: String, contactNumber: String, customNotes: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val items = allCartItems.value
            if (items.isEmpty()) return@launch

            val totalMaterialCost = items.sumOf { it.quantity * it.estimatedWoodSqFt * it.ratePerSqFt }
            val totalQty = items.sumOf { it.quantity }
            val laborCost = totalMaterialCost * 0.40 // 40% labor cost of wood
            val hardwareCost = totalQty * 40.0
            val polishCost = items.sumOf { it.quantity * it.estimatedWoodSqFt * 15.0 } // 15 per sqft
            val totalEstCost = totalMaterialCost + laborCost + hardwareCost + polishCost

            val summaryNotes = StringBuilder()
            summaryNotes.append(t("cart_summary")).append(":\n")
            items.forEach { item ->
                summaryNotes.append("- ${item.title} x${item.quantity} [${item.woodType}] (${item.estimatedWoodSqFt * item.quantity} sqft)\n")
            }
            if (customNotes.isNotEmpty()) {
                summaryNotes.append("\nNotes: $customNotes")
            }

            val priceQuote = PriceQuote(
                customerName = customerName.ifEmpty { "Unified Cart Customer" },
                contactNumber = contactNumber,
                furnitureType = "Combined Design Plan",
                woodType = "Mixed Hardwoods",
                lengthFeet = 0.0,
                widthFeet = 0.0,
                heightFeet = 0.0,
                woodThicknessInches = 0.0,
                quantity = totalQty,
                calculatedSqFt = items.sumOf { it.quantity * it.estimatedWoodSqFt },
                woodUnitRate = totalMaterialCost / items.sumOf { it.quantity * it.estimatedWoodSqFt },
                woodCost = totalMaterialCost,
                laborCost = laborCost,
                hardwareCost = hardwareCost,
                polishCost = polishCost,
                discountPercent = 0.0,
                totalCost = totalEstCost,
                notes = summaryNotes.toString()
            )

            repository.insertQuote(priceQuote)
            repository.clearCart()
            currentTab = AppTab.QUOTE_MAKER
            onSuccess()
        }
    }

    // Catalog States
    var selectedCategoryFilter by mutableStateOf("All")
    var showOnlyFavorites by mutableStateOf(false)
    val favoriteIdsSet = repository.allFavorites
        .map { list -> list.map { it.designId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    // Database states
    val allQuotes = repository.allQuotes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allPortfolio = repository.allPortfolioItems.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Pre-populate database with initial sample portfolio items if empty
    init {
        viewModelScope.launch {
            // Check if portfolio is empty, if so, insert mock records so it's not barren
            val items = repository.allPortfolioItems.first()
            if (items.isEmpty()) {
                repository.insertPortfolioItem(
                    PortfolioItem(
                        title = "Rosewood Corner Sofa Set",
                        furnitureCategory = "Sofa",
                        woodUsed = "Indian Rosewood (Shisham)",
                        overallCost = 1450.0,
                        completionDate = "2026-04-12",
                        dimensions = "7.5ft x 5.0ft x 2.8ft",
                        customerFeedback = "Excellent finishing! The lap joint details on the handles look incredibly precise and robust.",
                        designStylingIndex = 1,
                        details = "Handmade premium lap and mortise joint sofa designed for a luxury modern drawing room."
                    )
                )
                repository.insertPortfolioItem(
                    PortfolioItem(
                        title = "Dovetail Drawer Teak Cabinet",
                        furnitureCategory = "Cabinet",
                        woodUsed = "CP Golden Teakwood",
                        overallCost = 980.0,
                        completionDate = "2026-05-01",
                        dimensions = "4.0ft x 1.8ft x 3.6ft",
                        customerFeedback = "Perfect depth and smooth slides. The wood grain glows beautifully under standard living room lights.",
                        designStylingIndex = 4,
                        details = "Finished with natural bee-wax. Utilizes 100% genuine hardwood guides instead of metallic slides."
                    )
                )
            }
        }
    }

    // Material Estimator State
    var estModeByArea by mutableStateOf(true) // true = Area (Sq.Ft), false = Volume (Cu.Ft)
    var estLengthStr by mutableStateOf("6")
    var estWidthStr by mutableStateOf("3")
    var estHeightThicknessStr by mutableStateOf("1.5") // in inches for panels, or feet for heights
    var estQuantityStr by mutableStateOf("1")
    var selectedWoodType by mutableStateOf(WoodPresets.presets[0])
    var userCustomWoodRateStr by mutableStateOf("")

    // Computed Estimator Results
    val woodUnitRate: Double
        get() {
            val custom = userCustomWoodRateStr.toDoubleOrNull()
            return custom ?: selectedWoodType.averageRatePerSqFt
        }

    val calculatedWoodSqFt: Double
        get() {
            val length = estLengthStr.toDoubleOrNull() ?: 0.0
            val width = estWidthStr.toDoubleOrNull() ?: 0.0
            val qty = estQuantityStr.toIntOrNull() ?: 1
            
            return if (estModeByArea) {
                length * width * qty
            } else {
                // If volume (Cubic Feet), let's calculate board feet / standard face feet
                val thicknessInches = estHeightThicknessStr.toDoubleOrNull() ?: 1.0
                // Board foot formula = (Length_ft * Width_in * Thick_in) / 12  -> inside our inputs we have both in feet
                // Standard volume Cu.Ft = Length * Width * (Height_or_Thickness_inches / 12)
                val heightFt = estHeightThicknessStr.toDoubleOrNull() ?: 1.0
                length * width * heightFt * qty
            }
        }

    val calculatedWoodCost: Double
        get() = calculatedWoodSqFt * woodUnitRate

    // Price Quote Builder States
    var quoteCustomerName by mutableStateOf("")
    var quoteContactNumber by mutableStateOf("")
    var quoteFurnitureType by mutableStateOf("Sofa")
    var quoteLaborCostStr by mutableStateOf("250")
    var quoteHardwareCostStr by mutableStateOf("80")
    var quotePolishCostStr by mutableStateOf("120")
    var quoteDiscountPercentStr by mutableStateOf("5")
    var quoteNotes by mutableStateOf("Premium matte wax-polish finish. Delivered with customized brass accents.")

    fun loadEstimatorResultsIntoQuote() {
        quoteLaborCostStr = (calculatedWoodCost * 0.4).toInt().toString() // Rule of thumb: Labor is 40% of Wood Cost
        quoteHardwareCostStr = "120"
        quotePolishCostStr = "100"
        quoteDiscountPercentStr = "0"
        quoteNotes = "Calculated estimator specs: ${estLengthStr}ft x ${estWidthStr}ft using ${selectedWoodType.name} wood."
    }

    // Computed Quote Totals
    val finalQuoteMaterialCost: Double get() = calculatedWoodCost
    val finalQuoteLaborCost: Double get() = quoteLaborCostStr.toDoubleOrNull() ?: 0.0
    val finalQuoteHardwareCost: Double get() = quoteHardwareCostStr.toDoubleOrNull() ?: 0.0
    val finalQuotePolishCost: Double get() = quotePolishCostStr.toDoubleOrNull() ?: 0.0
    val finalQuoteDiscountPercent: Double get() = quoteDiscountPercentStr.toDoubleOrNull() ?: 0.0

    val finalQuoteSubtotal: Double
        get() = finalQuoteMaterialCost + finalQuoteLaborCost + finalQuoteHardwareCost + finalQuotePolishCost

    val finalQuoteTotal: Double
        get() = finalQuoteSubtotal * (1.0 - (finalQuoteDiscountPercent / 100.0))

    // Save current quote to Room Database
    fun saveCurrentQuote(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val q = PriceQuote(
                customerName = quoteCustomerName.ifEmpty { "Walk-in Artisan Customer" },
                contactNumber = quoteContactNumber,
                furnitureType = quoteFurnitureType,
                woodType = selectedWoodType.name,
                lengthFeet = estLengthStr.toDoubleOrNull() ?: 0.0,
                widthFeet = estWidthStr.toDoubleOrNull() ?: 0.0,
                heightFeet = if (!estModeByArea) (estHeightThicknessStr.toDoubleOrNull() ?: 0.0) else 0.0,
                woodThicknessInches = if (estModeByArea) (estHeightThicknessStr.toDoubleOrNull() ?: 1.0) else 0.0,
                quantity = estQuantityStr.toIntOrNull() ?: 1,
                calculatedSqFt = calculatedWoodSqFt,
                woodUnitRate = woodUnitRate,
                woodCost = finalQuoteMaterialCost,
                laborCost = finalQuoteLaborCost,
                hardwareCost = finalQuoteHardwareCost,
                polishCost = finalQuotePolishCost,
                discountPercent = finalQuoteDiscountPercent,
                totalCost = finalQuoteTotal,
                notes = quoteNotes
            )
            repository.insertQuote(q)
            onSuccess()
        }
    }

    // Toggle Favorite
    fun toggleFavorite(designId: Int) {
        viewModelScope.launch {
            val isCurrentlyFav = favoriteIdsSet.value.contains(designId)
            repository.setDesignFavorite(designId, !isCurrentlyFav)
        }
    }

    // Delete Quote
    fun deleteQuote(quote: PriceQuote) {
        viewModelScope.launch {
            repository.deleteQuote(quote)
        }
    }

    // Portfolio state modifiers
    var portTitle by mutableStateOf("")
    var portCategory by mutableStateOf("Sofa")
    var portWoodUsed by mutableStateOf("Teakwood")
    var portCostStr by mutableStateOf("850")
    var portDate by mutableStateOf("2026-05-22")
    var portDimensions by mutableStateOf("6.0ft x 3.0ft x 2.2ft")
    var portFeedback by mutableStateOf("")
    var portDetails by mutableStateOf("")

    fun savePortfolioItem(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val item = PortfolioItem(
                title = portTitle.ifEmpty { "Custom Furniture Order" },
                furnitureCategory = portCategory,
                woodUsed = portWoodUsed,
                overallCost = portCostStr.toDoubleOrNull() ?: 500.0,
                completionDate = portDate,
                dimensions = portDimensions,
                customerFeedback = portFeedback,
                designStylingIndex = (0..6).random(),
                details = portDetails.ifEmpty { "Bespoke handcrafted client request." }
            )
            repository.insertPortfolioItem(item)
            // Reset portfolio input fields
            portTitle = ""
            portCostStr = "750"
            portDimensions = ""
            portFeedback = ""
            portDetails = ""
            onSuccess()
        }
    }
}

// Wood Preset Data Structure
data class WoodPreset(
    val name: String,
    val localName: String,
    val averageRatePerSqFt: Double, // rate inside calculator
    val grainDescription: String,
    val density: String, // e.g. "800 kg/m³" (Dense)
    val durability: String // "Extreme", "High", "Medium", "Softwood"
)

object WoodPresets {
    val presets = listOf(
        WoodPreset("Teakwood (Sagawaan)", "Rich Golden Heartwood", 45.0, "Super robust, straight grain, weather oil rich", "720 kg/m³", "Extreme (50+ yrs)"),
        WoodPreset("Rosewood (Shisham)", "Dark Reddish Brown", 55.0, "Highly interlocked grain, premium rich stripes", "830 kg/m³", "Extreme (60+ yrs)"),
        WoodPreset("Mahogany (Rakta-chandan)", "Warm Redwood Gloss", 35.0, "Fine uniform lines, high shine, perfect for carvings", "650 kg/m³", "High (35+ yrs)"),
        WoodPreset("Salwood (Sal)", "Heavy Structural Hardwood", 25.0, "Extremely hard, light brown, ideal for sofa frames & doors", "880 kg/m³", "High (30+ yrs)"),
        WoodPreset("Pine Wood (Safeda)", "Eco Soft-Timber", 15.0, "Straight grain with dark resin knots, lightweight, modern", "510 kg/m³", "Medium (10-15 yrs)"),
        WoodPreset("Premium Marine Birch Ply", "Commercial Multi-Ply", 10.0, "Void-free layered cores, waterproof phenolic adhesive", "680 kg/m³", "High (No-warp)")
    )
}

// ViewModel Factory Class
class KashtaKalaViewModelFactory(
    private val application: Application,
    private val repository: KashtaKalaRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(KashtaKalaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return KashtaKalaViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
