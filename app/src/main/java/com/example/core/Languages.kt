package com.example.core

import java.util.Locale

data class NuetronLanguage(
    val code: String,
    val englishName: String,
    val nativeName: String,
    val speechLocaleTag: String,
    val promptDirective: String,
    val greeting: String,
    val inputHint: String
)

object NuetronLanguages {
    // English + all 17 Indian languages + Uttara Kannada regional preference
    val all: List<NuetronLanguage> = listOf(
        NuetronLanguage(
            code = "en",
            englishName = "English",
            nativeName = "English",
            speechLocaleTag = "en-IN",
            promptDirective = "Respond in clear, natural English.",
            greeting = "NUETRON Neural Core online. How may I assist you?",
            inputHint = "Ask NUETRON anything..."
        ),
        NuetronLanguage(
            code = "kn",
            englishName = "Kannada",
            nativeName = "ಕನ್ನಡ",
            speechLocaleTag = "kn-IN",
            promptDirective = "Respond in natural, accurate Kannada (ಕನ್ನಡ script).",
            greeting = "ನ್ಯೂಟ್ರಾನ್ ನ್ಯೂರಲ್ ಕೋರ್ ಸಿದ್ಧವಾಗಿದೆ. ನಾನು ಹೇಗೆ ಸಹಾಯ ಮಾಡಲಿ?",
            inputHint = "ಕನ್ನಡದಲ್ಲಿ ಕೇಳಿ..."
        ),
        NuetronLanguage(
            code = "kn-UK",
            englishName = "Uttara Kannada",
            nativeName = "ಉತ್ತರ ಕನ್ನಡ",
            speechLocaleTag = "kn-IN",
            promptDirective = "Respond in Kannada (ಕನ್ನಡ script) with warm Uttara Kannada regional phrasing and clarity.",
            greeting = "ನಮಸ್ಕಾರ! ಉತ್ತರ ಕನ್ನಡ ಆದ್ಯತೆಯೊಂದಿಗೆ ನ್ಯೂಟ್ರಾನ್ ಸಿದ್ಧವಾಗಿದೆ.",
            inputHint = "ಉತ್ತರ ಕನ್ನಡದಲ್ಲಿ ಕೇಳಿ..."
        ),
        NuetronLanguage(
            code = "hi",
            englishName = "Hindi",
            nativeName = "हिन्दी",
            speechLocaleTag = "hi-IN",
            promptDirective = "Respond in natural Hindi (हिन्दी Devanagari script).",
            greeting = "NUETRON न्यूरल कोर तैयार है। बताइए मैं आपकी क्या सहायता करूँ?",
            inputHint = "हिन्दी में पूछें..."
        ),
        NuetronLanguage(
            code = "ta",
            englishName = "Tamil",
            nativeName = "தமிழ்",
            speechLocaleTag = "ta-IN",
            promptDirective = "Respond in natural Tamil (தமிழ் script).",
            greeting = "நியூட்ரான் தயாராக உள்ளது. நான் எப்படி உதவலாம்?",
            inputHint = "தமிழில் கேளுங்கள்..."
        ),
        NuetronLanguage(
            code = "te",
            englishName = "Telugu",
            nativeName = "తెలుగు",
            speechLocaleTag = "te-IN",
            promptDirective = "Respond in natural Telugu (తెలుగు script).",
            greeting = "న్యూట్రాన్ సిద్ధంగా ఉంది. నేను ఎలా సహాయం చేయగలను?",
            inputHint = "తెలుగులో అడగండి..."
        ),
        NuetronLanguage(
            code = "ml",
            englishName = "Malayalam",
            nativeName = "മലയാളം",
            speechLocaleTag = "ml-IN",
            promptDirective = "Respond in natural Malayalam (മലയാളം script).",
            greeting = "ന്യൂട്രോൺ തയ്യാറാണ്. ഞാൻ എങ്ങനെ സഹായിക്കണം?",
            inputHint = "മലയാളത്തിൽ ചോദിക്കൂ..."
        ),
        NuetronLanguage(
            code = "mr",
            englishName = "Marathi",
            nativeName = "मराठी",
            speechLocaleTag = "mr-IN",
            promptDirective = "Respond in natural Marathi (मराठी Devanagari script).",
            greeting = "न्यूट्रॉन तयार आहे. मी तुम्हाला कशी मदत करू?",
            inputHint = "मराठीत विचारा..."
        ),
        NuetronLanguage(
            code = "bn",
            englishName = "Bengali",
            nativeName = "বাংলা",
            speechLocaleTag = "bn-IN",
            promptDirective = "Respond in natural Bengali (বাংলা script).",
            greeting = "নিউট্রন প্রস্তুত। আমি কীভাবে সাহায্য করতে পারি?",
            inputHint = "বাংলায় জিজ্ঞাসা করুন..."
        ),
        NuetronLanguage(
            code = "gu",
            englishName = "Gujarati",
            nativeName = "ગુજરાતી",
            speechLocaleTag = "gu-IN",
            promptDirective = "Respond in natural Gujarati (ગુજરાતી script).",
            greeting = "ન્યૂટ્રોન તૈયાર છે. હું કેવી રીતે મદદ કરી શકું?",
            inputHint = "ગુજરાતીમાં પૂછો..."
        ),
        NuetronLanguage(
            code = "pa",
            englishName = "Punjabi",
            nativeName = "ਪੰਜਾਬੀ",
            speechLocaleTag = "pa-IN",
            promptDirective = "Respond in natural Punjabi (ਪੰਜਾਬੀ Gurmukhi script).",
            greeting = "ਨਿਊਟ੍ਰੋਨ ਤਿਆਰ ਹੈ। ਮੈਂ ਤੁਹਾਡੀ ਕਿਵੇਂ ਮਦਦ ਕਰ ਸਕਦਾ ਹਾਂ?",
            inputHint = "ਪੰਜਾਬੀ ਵਿੱਚ ਪੁੱਛੋ..."
        ),
        NuetronLanguage(
            code = "or",
            englishName = "Odia",
            nativeName = "ଓଡ଼ିଆ",
            speechLocaleTag = "or-IN",
            promptDirective = "Respond in natural Odia (ଓଡ଼ିଆ script).",
            greeting = "ନ୍ୟୁଟ୍ରନ୍ ପ୍ରସ୍ତୁତ ଅଛି। ମୁଁ କିପରି ସାହାଯ୍ୟ କରିପାରିବି?",
            inputHint = "ଓଡ଼ିଆରେ ପଚାରନ୍ତୁ..."
        ),
        NuetronLanguage(
            code = "as",
            englishName = "Assamese",
            nativeName = "অসমীয়া",
            speechLocaleTag = "as-IN",
            promptDirective = "Respond in natural Assamese (অসমীয়া script).",
            greeting = "নিউট্ৰন সাজু আছে। মই কেনেকৈ সহায় কৰিব পাৰোঁ?",
            inputHint = "অসমীয়াত সুধিব..."
        ),
        NuetronLanguage(
            code = "ur",
            englishName = "Urdu",
            nativeName = "اردو",
            speechLocaleTag = "ur-IN",
            promptDirective = "Respond in polite Urdu (اردو Nastaliq/Arabic script).",
            greeting = "نیوٹرون تیار ہے۔ میں آپ کی کیا مدد کر سکتا ہوں؟",
            inputHint = "اردو میں پوچھیں..."
        ),
        NuetronLanguage(
            code = "sa",
            englishName = "Sanskrit",
            nativeName = "संस्कृतम्",
            speechLocaleTag = "sa-IN",
            promptDirective = "Respond in clear Sanskrit (संस्कृतम् Devanagari script).",
            greeting = "न्यूट्रान् सज्जः अस्ति। अहं कथं साहाय्यं करोमि?",
            inputHint = "संस्कृते पृच्छतु..."
        ),
        NuetronLanguage(
            code = "kok",
            englishName = "Konkani",
            nativeName = "कोंकणी",
            speechLocaleTag = "kok-IN",
            promptDirective = "Respond in natural Konkani (कोंकणी Devanagari script).",
            greeting = "न्यूट्रॉन तयार आसा. हांव कशी मदत करूं?",
            inputHint = "कोंकणीत विचारात..."
        ),
        NuetronLanguage(
            code = "ks",
            englishName = "Kashmiri",
            nativeName = "कॉशुर / کٲشُر",
            speechLocaleTag = "ks-IN",
            promptDirective = "Respond in natural Kashmiri.",
            greeting = "نیوٹرون چھُ تَیار۔ بہٕ کِتھ کَنہِ کرٕ مَدَتھ؟",
            inputHint = "कॉशुर में पूछें..."
        ),
        NuetronLanguage(
            code = "mni",
            englishName = "Manipuri",
            nativeName = "ꯃꯩꯇꯩꯂꯣꯟ",
            speechLocaleTag = "mni-IN",
            promptDirective = "Respond in natural Manipuri (Meitei Mayek or Bengali script).",
            greeting = "ꯅ꯭ꯌꯨꯇ꯭ꯔꯣꯟ ꯁꯦꯝ ꯁꯥꯔꯦ꯫ ꯀꯔꯝꯅꯥ ꯃꯇꯦꯡ ꯄꯥꯡꯒꯅꯤ?",
            inputHint = "ꯃꯩꯇꯩꯂꯣꯟꯗꯥ ꯍꯪꯕꯤꯌꯨ..."
        ),
        NuetronLanguage(
            code = "ne",
            englishName = "Nepali",
            nativeName = "नेपाली",
            speechLocaleTag = "ne-IN",
            promptDirective = "Respond in natural Nepali (नेपाली Devanagari script).",
            greeting = "न्युट्रोन तयार छ। म कसरी सहयोग गरूँ?",
            inputHint = "नेपालीमा सोध्नुहोस्..."
        )
    )

    fun byCode(code: String): NuetronLanguage =
        all.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: all.first()

    fun toLocale(lang: NuetronLanguage): Locale =
        Locale.forLanguageTag(lang.speechLocaleTag)
}
