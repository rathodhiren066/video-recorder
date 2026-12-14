package com.instinct.videorecorder;

/**
 * The spoken language. English is the default and is returned untouched, so the wording he
 * approved never changes. Hindi and Gujarati are complete translations of every spoken line;
 * the diagnostic report itself stays in English so it can be read by whoever is helping.
 */
public final class Lang {
    public static final int EN = 0;
    public static final int HI = 1;
    public static final int GU = 2;

    public static volatile int current = EN;

    /**
     * The language names in Latin letters on purpose: TalkBack's engine does not voice Devanagari
     * or Gujarati script on his phone, so a picker written in that script is silent to him.
     */
    public static String name(int lang) {
        if (lang == HI) {
            return "Hindi";
        }
        if (lang == GU) {
            return "Gujarati";
        }
        return "English";
    }

    private static final java.util.HashMap<String, String> HI_MAP = new java.util.HashMap<>();
    private static final java.util.HashMap<String, String> GU_MAP = new java.util.HashMap<>();

    /** Translates a whole sentence. Unknown sentences fall back to English rather than silence. */
    public static String tr(String en) {
        if (en == null || current == EN) {
            return en;
        }
        String out = (current == HI ? HI_MAP : GU_MAP).get(en);
        return out == null ? en : out;
    }

    private static void p(String en, String hi, String gu) {
        HI_MAP.put(en, hi);
        GU_MAP.put(en, gu);
    }

    static {
        p("The bright light is on your left. Turn to your left.",
          "तेज़ रोशनी आपकी बाईं ओर है। बाईं ओर मुड़िए।",
          "તેજ પ્રકાશ તમારી ડાબી બાજુ છે. ડાબી બાજુ વળો.");
        p("The bright light is on your right. Turn to your right.",
          "तेज़ रोशनी आपकी दाईं ओर है। दाईं ओर मुड़िए।",
          "તેજ પ્રકાશ તમારી જમણી બાજુ છે. જમણી બાજુ વળો.");
        p("The light is on your face now.",
          "अब रोशनी आपके चेहरे पर है।",
          "હવે પ્રકાશ તમારા ચહેરા પર છે.");
        p("The full report is ready. Where should it go? Telegram or Instinct.",
          "पूरी रिपोर्ट तैयार है। इसे कहाँ भेजें? टेलीग्राम या इंस्टिंक्ट।",
          "પૂરી રિપોર્ટ તૈયાર છે. એને ક્યાં મોકલવી? ટેલિગ્રામ કે ઇન્સ્ટિંક્ટ.");
        p("Send the full report",
          "पूरी रिपोर्ट भेजें",
          "પૂરી રિપોર્ટ મોકલો");
        p("Telegram",
          "टेलीग्राम",
          "ટેલિગ્રામ");
        p("Instinct",
          "इंस्टिंक्ट",
          "ઇન્સ્ટિંક્ટ");
        p("The full report is going to Instinct.",
          "पूरी रिपोर्ट इंस्टिंक्ट में जा रही है।",
          "પૂરી રિપોર્ટ ઇન્સ્ટિંક્ટમાં જાય છે.");
        p("Instinct could not take the report, so it is going to Telegram.",
          "इंस्टिंक्ट रिपोर्ट नहीं ले सका, इसलिए यह टेलीग्राम जा रही है।",
          "ઇન્સ્ટિંક્ટ રિપોર્ટ લઈ શક્યું નહીં, તેથી એ ટેલિગ્રામ જાય છે.");
        p("The full report is going to Telegram. Press send.",
          "पूरी रिपोर्ट टेलीग्राम में जा रही है। भेजें दबाइए।",
          "પૂરી રિપોર્ટ ટેલિગ્રામમાં જાય છે. મોકલો દબાવો.");
        p("The report file could not be written, so the report is going as text instead.",
          "रिपोर्ट फाइल नहीं बन सकी, इसलिए रिपोर्ट टेक्स्ट के रूप में जा रही है।",
          "રિપોર્ટ ફાઇલ ન બની, તેથી રિપોર્ટ ટેક્સ્ટ તરીકે જાય છે.");
        p("No face was found in the photo, so the light on your face could not be checked. Take it again with your face in the middle of the picture.",
          "फोटो में चेहरा नहीं मिला, इसलिए चेहरे की रोशनी जाँच नहीं जा सकी। फिर से फोटो लें और चेहरा तस्वीर के बीच में रखें।",
          "ફોટોમાં ચહેરો મળ્યો નહીં, તેથી ચહેરા પરનો પ્રકાશ ચકાસી શકાયો નહીં. ફરી ફોટો લો અને ચહેરો ચિત્રની વચ્ચે રાખો.");
        p("No face in the photo. ",
          "फोटो में कोई चेहरा नहीं। ",
          "ફોટોમાં કોઈ ચહેરો નથી. ");
        p("Taking the big photo. One moment.",
          "बड़ी फोटो ले रहे हैं। एक पल रुकिए।",
          "મોટો ફોટો લઈ રહ્યા છીએ. એક ક્ષણ થોભો.");
        p("The big photo did not work on this phone, so this one is at the normal size.",
          "इस फोन पर बड़ी फोटो नहीं बनी, इसलिए यह फोटो सामान्य साइज़ में है।",
          "આ ફોન પર મોટો ફોટો બન્યો નહીં, તેથી આ ફોટો સામાન્ય સાઇઝમાં છે.");
        p("The big photo did not work on this phone. Press Take a photo again and it will use the normal size.",
          "इस फोन पर बड़ी फोटो नहीं बनी। फिर से फोटो लें दबाएँ, अब सामान्य साइज़ में बनेगी।",
          "આ ફોન પર મોટો ફોટો બન્યો નહીં. ફરી ફોટો લો દબાવો, હવે સામાન્ય સાઇઝમાં બનશે.");
        p("Your earphones are on the Bluetooth call link, which carries one channel, so the tone cannot come from one side. Wired earphones will give you the side.",
          "आपके ईयरफोन ब्लूटूथ कॉल लिंक पर हैं, जो एक ही चैनल देता है, इसलिए सुर एक तरफ से नहीं आ सकती। तार वाले ईयरफोन से आपको साइड मिलेगी।",
          "તમારા ઇયરફોન બ્લૂટૂથ કૉલ લિંક પર છે, જે એક જ ચેનલ આપે છે, તેથી સૂર એક બાજુથી આવી શકતો નથી. તારવાળા ઇયરફોન સાથે તમને બાજુ મળશે.");
        p("The photo is too dark. Your face is barely lit. Turn on a light, or move near a window.",
          "फोटो बहुत अंधेरी है। आपका चेहरा मुश्किल से दिख रहा है। लाइट जलाएँ, या खिड़की के पास जाएँ।",
          "ફોટો બહુ અંધારો છે. તમારો ચહેરો ભાગ્યે જ દેખાય છે. લાઇટ ચાલુ કરો, અથવા બારી પાસે જાઓ.");
        p("Send full diagnostic report",
          "पूरी जाँच रिपोर्ट भेजें",
          "પૂરો તપાસ રિપોર્ટ મોકલો");
        p("Full report ready. Choose WhatsApp to send it.",
          "पूरी रिपोर्ट तैयार। भेजने के लिए व्हाट्सऐप चुनें।",
          "પૂરો રિપોર્ટ તૈયાર. મોકલવા માટે વોટ્સએપ પસંદ કરો.");
        p("Take another photo",
          "एक और फोटो लें",
          "બીજો ફોટો લો");
        p("Guidance back on.",
          "मार्गदर्शन फिर चालू।",
          "માર્ગદર્શન ફરી ચાલુ.");
        p("Photo result. ",
          "फोटो का नतीजा। ",
          "ફોટાનું પરિણામ. ");
        p("Photo result. No photo yet.",
          "फोटो का नतीजा। अभी कोई फोटो नहीं।",
          "ફોટાનું પરિણામ. હજી કોઈ ફોટો નથી.");
        p("Face in the centre. ",
          "चेहरा सेंटर में है। ",
          "ચહેરો સેન્ટરમાં છે. ");
        p("Face ",
          "चेहरा ",
          "ચહેરો ");
        p(" right of centre. ",
          " सेंटर से दाईं ओर। ",
          " સેન્ટરથી જમણી બાજુ. ");
        p(" left of centre. ",
          " सेंटर से बाईं ओर। ",
          " સેન્ટરથી ડાબી બાજુ. ");
        p("Head ",
          "सिर ",
          "માથું ");
        p(" below the middle. ",
          " बीच से नीचे है। ",
          " વચ્ચેથી નીચે છે. ");
        p(" above the middle. ",
          " बीच से ऊपर है। ",
          " વચ્ચેથી ઉપર છે. ");
        p("Faces ",
          "चेहरे ",
          "ચહેરા ");
        p("No problem found.",
          "कोई दिक्कत नहीं मिली।",
          "કોઈ તકલીફ મળી નથી.");
        p("The light is above you, on your forehead.",
          "रोशनी आपके ऊपर से आ रही है, माथे पर पड़ रही है।",
          "પ્રકાશ તમારી ઉપરથી આવે છે, કપાળ પર પડે છે.");
        p("Tilt the phone down a little, or step back.",
          "फोन थोड़ा नीचे की ओर झुकाएँ, या एक कदम पीछे जाएँ।",
          "ફોન થોડો નીચે તરફ ઝુકાવો, અથવા એક ડગલું પાછળ જાઓ.");
        p("The light is below you, under your chin.",
          "रोशनी नीचे से आ रही है, ठुड्डी के नीचे से।",
          "પ્રકાશ નીચેથી આવે છે, ઠોડી નીચેથી.");
        p("Raise the phone a little.",
          "फोन थोड़ा ऊपर उठाएँ।",
          "ફોન થોડો ઉપર ઉપાડો.");
        p("The light is coming from your left.",
          "रोशनी आपकी बाईं ओर से आ रही है।",
          "પ્રકાશ તમારી ડાબી બાજુથી આવે છે.");
        p("The light is coming from your right.",
          "रोशनी आपकी दाईं ओर से आ रही है।",
          "પ્રકાશ તમારી જમણી બાજુથી આવે છે.");
        p("Turn a little to your left.",
          "थोड़ा बाईं ओर घूम जाएँ।",
          "થોડા ડાબી બાજુ ફરી જાઓ.");
        p("Turn a little to your right.",
          "थोड़ा दाईं ओर घूम जाएँ.",
          "થોડા જમણી બાજુ ફરી જાઓ.");
        p("Turn around so the light is in front of you.",
          "घूम जाएँ ताकि रोशनी आपके सामने से आए।",
          "ફરી જાઓ જેથી પ્રકાશ તમારી સામેથી આવે.");
        p("The phone is tilted. Hold it level.",
          "फोन तिरछा है। उसे सीधा रखें।",
          "ફોન તિરછો છે. તેને સીધો રાખો.");
        p("You were in frame the whole time.",
          "आप पूरी रिकॉर्डिंग में फ्रेम में रहे।",
          "તમે આખા રેકોર્ડિંગમાં ફ્રેમમાં રહ્યા.");
        p("You were out of frame for ",
          "आप फ्रेम से बाहर रहे ",
          "તમે ફ્રેમની બહાર રહ્યા ");
        p(" seconds.",
          " सेकंड।",
          " સેકન્ડ.");
        p("Loud mode",
          "तेज़ आवाज़ मोड",
          "મોટા અવાજનો મોડ");
        p("Loud mode on. Guidance and tones will be as loud as the phone allows.",
          "तेज़ आवाज़ मोड चालू। मार्गदर्शन और सुर फोन की पूरी आवाज़ में सुनाई देंगे।",
          "મોટા અવાજનો મોડ ચાલુ. માર્ગદર્શન અને સૂર ફોનના પૂરા અવાજમાં સંભળાશે.");
        p("Loud mode off.",
          "तेज़ आवाज़ मोड बंद।",
          "મોટા અવાજનો મોડ બંધ.");
        p("Name this photo",
          "इस फोटो का नाम रखें",
          "આ ફોટાનું નામ રાખો");
        p("What is this photo of?",
          "यह फोटो किसकी है?",
          "આ ફોટો કોનો છે?");
        p("Save the name",
          "नाम सेव करें",
          "નામ સેવ કરો");
        p("Cancel",
          "रद्द करें",
          "રદ કરો");
        p("Type a name for the photo, then press Save the name.",
          "फोटो का नाम लिखें, फिर नाम सेव करें दबाएँ।",
          "ફોટાનું નામ લખો, પછી નામ સેવ કરો દબાવો.");
        p("There is no photo to name.",
          "नाम रखने के लिए कोई फोटो नहीं है।",
          "નામ રાખવા માટે કોઈ ફોટો નથી.");
        p("The name was empty, so the photo keeps its number.",
          "नाम खाली था, इसलिए फोटो अपना नंबर ही रखेगी।",
          "નામ ખાલી હતું, તેથી ફોટો પોતાનો નંબર રાખશે.");
        p("The photo is already called ",
          "फोटो का नाम पहले से ",
          "ફોટાનું નામ પહેલેથી ");
        p("Photo named ",
          "फोटो का नाम रख दिया: ",
          "ફોટાનું નામ રાખ્યું: ");
        p("The photo could not be renamed.",
          "फोटो का नाम नहीं बदल सका।",
          "ફોટાનું નામ બદલી શકાયું નહીં.");
        p("The name box could not open.",
          "नाम का बक्सा नहीं खुल सका।",
          "નામનું બક્સ ખૂલી શક્યું નહીં.");
        p("The photo is almost black. Something may be covering the camera, or it is too dark.",
          "फोटो लगभग काली आई है। कुछ कैमरे को ढक रहा हो सकता है, या बहुत अंधेरा है।",
          "ફોટો લગભગ કાળો આવ્યો છે. કંઈક કૅમેરાને ઢાંકતું હોઈ શકે, અથવા બહુ અંધારું છે.");
        p("The photo is washed out. The light is too strong.",
          "फोटो धुली हुई आई है। रोशनी बहुत तेज़ है।",
          "ફોટો ધોઈ નાખ્યો જેવો આવ્યો છે. પ્રકાશ બહુ તેજ છે.");
        p("The light is above you, on your forehead. Tilt the phone down a little, or step back.",
          "रोशनी आपके ऊपर से आ रही है, माथे पर पड़ रही है। फोन थोड़ा नीचे की ओर झुकाएँ, या एक कदम पीछे जाएँ।",
          "પ્રકાશ તમારી ઉપરથી આવે છે, કપાળ પર પડે છે. ફોન થોડો નીચે તરફ ઝુકાવો, અથવા એક ડગલું પાછળ જાઓ.");
        p("The light is coming from the side.",
          "रोशनी बगल से आ रही है।",
          "પ્રકાશ બાજુમાંથી આવે છે.");
        p("Your head was turned at the shot.",
          "तस्वीर लेते समय सिर घुमा हुआ था।",
          "ફોટો લેતી વખતે માથું ફરેલું હતું.");
        p("Your head was tilted at the shot.",
          "तस्वीर लेते समय सिर तिरछा था।",
          "ફોટો લેતી વખતે માથું તિરછું હતું.");
        p("There was more than one person in the picture.",
          "तस्वीर में एक से ज़्यादा लोग थे।",
          "ફોટોમાં એકથી વધુ વ્યક્તિ હતા.");
        p("The camera is running.",
          "कैमरा चल रहा है।",
          "કૅમેરો ચાલી રહ્યો છે.");
        p("The camera is not sending pictures.",
          "कैमरा तस्वीरें नहीं भेज रहा है।",
          "કૅમેરો ચિત્રો મોકલતો નથી.");
        p("Faces in view: ",
          "चेहरे दिख रहे हैं: ",
          "ચહેરા દેખાય છે: ");
        p("Face distance ",
          "चेहरे की दूरी ",
          "ચહેરાનું અંતર ");
        p(" centimetres.",
          " सेंटीमीटर।",
          " સેન્ટીમીટર.");
        p("Brightness ",
          "रोशनी ",
          "પ્રકાશ ");
        p("The light on your face is good.",
          "आपके चेहरे पर रोशनी ठीक है।",
          "તમારા ચહેરા પર પ્રકાશ સારો છે.");
        p("The light is behind you.",
          "रोशनी आपके पीछे से आ रही है।",
          "પ્રકાશ તમારી પાછળથી આવે છે.");
        p("No face in view.",
          "चेहरा नहीं दिख रहा।",
          "ચહેરો દેખાતો નથી.");
        p("Share photo",
          "फोटो शेयर करें",
          "ફોટો શેર કરો");
        p("Share the last recording",
          "आखिरी रिकॉर्डिंग शेयर करें",
          "છેલ્લું રેકોર્ડિંગ શેર કરો");
        p("There is no photo to share.",
          "शेयर करने के लिए कोई फोटो नहीं है।",
          "શેર કરવા માટે કોઈ ફોટો નથી.");
        p("There is no recording to share.",
          "शेयर करने के लिए कोई रिकॉर्डिंग नहीं है।",
          "શેર કરવા માટે કોઈ રેકોર્ડિંગ નથી.");
        p("Choose where to share it.",
          "चुनें कि कहाँ शेयर करना है।",
          "પસંદ કરો કે ક્યાં શેર કરવું છે.");
        p("Save photo to phone",
          "फोटो फोन में सेव करें",
          "ફોટો ફોનમાં સેવ કરો");
        p("Delete the last photo",
          "आखिरी फोटो मिटाएँ",
          "છેલ્લો ફોટો ભૂંસો");
        p("Photo saved to your phone.",
          "फोटो आपके फोन में सेव हो गई।",
          "ફોટો તમારા ફોનમાં સેવ થઈ ગયો.");
        p("There is no photo to save.",
          "सेव करने के लिए कोई फोटो नहीं है।",
          "સેવ કરવા માટે કોઈ ફોટો નથી.");
        p("There is no photo to delete.",
          "मिटाने के लिए कोई फोटो नहीं है।",
          "ભૂંસવા માટે કોઈ ફોટો નથી.");
        p("Photo deleted.",
          "फोटो मिट गई।",
          "ફોટો ભૂંસાઈ ગયો.");
        p("The photo could not be deleted.",
          "फोटो मिट नहीं सकी।",
          "ફોટો ભૂંસાઈ શકાયો નહીં.");
        // ---- photo mode (7.0)
        p("Photo mode",
          "फोटो मोड",
          "ફોટો મોડ");
        p("Video mode",
          "वीडियो मोड",
          "વિડિયો મોડ");
        p("Photo mode on.",
          "फोटो मोड चालू।",
          "ફોટો મોડ ચાલુ.");
        p("Video mode on.",
          "वीडियो मोड चालू।",
          "વિડિયો મોડ ચાલુ.");
        p("Auto photo on",
          "ऑटो फोटो चालू",
          "ઓટો ફોટો ચાલુ");
        p("Auto photo off",
          "ऑटो फोटो बंद",
          "ઓટો ફોટો બંધ");
        p("Auto photo on. A photo is taken each time your face comes to the centre.",
          "ऑटो फोटो चालू। जैसे ही चेहरा सेंटर में आएगा, फोटो खींच ली जाएगी।",
          "ઓટો ફોટો ચાલુ. જેવો ચહેરો સેન્ટરમાં આવશે, ફોટો લઈ લેવાશે.");
        p("Auto photo off. Use the Take a photo button.",
          "ऑटो फोटो बंद। फोटो लें बटन दबाएँ।",
          "ઓટો ફોટો બંધ. ફોટો લો બટન દબાવો.");
        p("Take a photo",
          "फोटो लें",
          "ફોટો લો");
        p("Photo taken.",
          "फोटो खींच ली।",
          "ફોટો લઈ લીધો.");
        p("Photo taken. It is saved inside the app.",
          "फोटो खींच ली। वह ऐप के अंदर सेव है।",
          "ફોટો લઈ લીધો. એ ઍપની અંદર સેવ છે.");
        p("Photo mode is still starting. One moment.",
          "फोटो मोड अभी तैयार हो रहा है। एक पल रुकिए।",
          "ફોટો મોડ હજી તૈયાર થાય છે. એક ક્ષણ થોભો.");
        p("The photo could not be taken.",
          "फोटो नहीं खिंच सकी।",
          "ફોટો લઈ શકાયો નહીં.");
        p("The photo could not be saved.",
          "फोटो सेव नहीं हो सकी।",
          "ફોટો સેવ થઈ શકાયો નહીં.");
        p("Stop the recording first.",
          "पहले रिकॉर्डिंग बंद करें।",
          "પહેલાં રેકોર્ડિંગ બંધ કરો.");
        // ---- guidance that comes from the state machine
        p("Getting the camera ready. One moment.",
          "कैमरा तैयार हो रहा है। एक पल रुकिए।",
          "કૅમેરો તૈયાર થાય છે. એક ક્ષણ થોભો.");
        p("It is too dark to see your face. Move to a brighter place, or turn on a light.",
          "इतना अंधेरा है कि आपका चेहरा दिख नहीं रहा। किसी उजली जगह जाएँ, या लाइट जलाएँ।",
          "એટલો અંધારો છે કે તમારો ચહેરો દેખાતો નથી. ઉજ્જવળ જગ્યાએ જાઓ, અથવા લાઇટ ચાલુ કરો.");
        p("No face in view. Point the camera at your face, and check that the light is on your face.",
          "चेहरा नहीं दिख रहा। कैमरा अपने चेहरे की ओर करें, और देखें कि रोशनी चेहरे पर पड़ रही है।",
          "ચહેરો દેખાતો નથી. કૅમેરો તમારા ચહેરા તરફ રાખો, અને જુઓ કે પ્રકાશ ચહેરા પર પડે છે.");
        p("Still too dark. Turn on a light, or move near a window.",
          "अब भी अंधेरा है। लाइट जलाएँ, या खिड़की के पास जाएँ।",
          "હજી પણ અંધારું છે. લાઇટ ચાલુ કરો, અથવા બારી પાસે જાઓ.");
        p("Still no face in view. Try moving closer, and check that the light is on your face.",
          "अब भी चेहरा नहीं दिख रहा। थोड़ा पास आएँ, और देखें कि रोशनी चेहरे पर पड़ रही है।",
          "હજી પણ ચહેરો દેખાતો નથી. થોડા નજીક આવો, અને જુઓ કે પ્રકાશ ચહેરા પર પડે છે.");
        p(" Turn your head right.", " सिर दाईं ओर घुमाएँ।", " માથું જમણી બાજુ ફેરવો.");
        p(" Turn your head left.", " सिर बाईं ओर घुमाएँ।", " માથું ડાબી બાજુ ફેરવો.");
        p(" Chin up a little.", " ठुड्डी थोड़ी ऊपर करें।", " ઠોડી થોડી ઉપર કરો.");
        p(" Chin down a little.", " ठुड्डी थोड़ी नीचे करें।", " ઠોડી થોડી નીચે કરો.");
        p(" Keep your head straight.", " सिर सीधा रखें।", " માથું સીધું રાખો.");
        p(" The light is behind you. Turn around.",
          " रोशनी आपके पीछे से आ रही है। घूम जाएँ।",
          " પ્રકાશ તમારી પાછળથી આવે છે. ફરી જાઓ.");
        p(" Everything is right, hold steady.", " सब कुछ सही है, स्थिर रहें।", " બધું બરાબર છે, સ્થિર રહો.");
        p(" Come a little closer.", " थोड़ा पास आएँ।", " થોડું નજીક આવો.");
        p(" A little further back.", " थोड़ा पीछे जाएँ।", " થોડું પાછળ જાઓ.");
        p("Move a little further back.", "थोड़ा और पीछे जाएँ।", "થોડું વધુ પાછળ જાઓ.");
        p("Come a little closer.", "थोड़ा पास आएँ।", "થોડું નજીક આવો.");
        p("Come much closer.", "और पास आएँ।", "વધુ નજીક આવો.");
        p("A little further back.", "थोड़ा पीछे जाएँ।", "થોડું પાછળ જાઓ.");
        p(" The light on your face is low. Move somewhere brighter.",
          " आपके चेहरे पर रोशनी कम है। किसी उजली जगह पर जाएँ।",
          " તમારા ચહેરા પર પ્રકાશ ઓછો છે. વધુ ઉજ્જવળ જગ્યાએ જાઓ.");
        p("too close", "बहुत पास", "બહુ નજીક");
        p("too far away", "बहुत दूर", "બહુ દૂર");
        p("Guidance language. English is the default", "मार्गदर्शन की भाषा। डिफ़ॉल्ट अंग्रेज़ी है।", "માર્ગદર્શનની ભાષા. ડિફૉલ્ટ અંગ્રેજી છે.");
        p("Guidance will now be spoken in English.", "अब मार्गदर्शन अंग्रेज़ी में सुनाई देगा।", "હવે માર્ગદર્શન અંગ્રેજીમાં સંભળાશે.");
        p("The face detector has stopped working. Guidance is slower and less accurate now. Please send the diagnostic report.",
          "चेहरा पकड़ने वाला हिस्सा बंद हो गया है। अब मार्गदर्शन धीमा और कम सही है। कृपया जाँच रिपोर्ट भेजें।",
          "ચહેરો પકડતો ભાગ બંધ થઈ ગયો છે. હવે માર્ગદર્શન ધીમું અને ઓછું સચોટ છે. કૃપા કરીને તપાસ રિપોર્ટ મોકલો.");
        p("Guidance will now be spoken in Hindi.", "अब मार्गदर्शन हिंदी में सुनाई देगा।", "હવે માર્ગદર્શન હિન્દીમાં સંભળાશે.");
        p("Guidance will now be spoken in Gujarati.", "अब मार्गदर्शन गुजराती में सुनाई देगा।", "હવે માર્ગદર્શન ગુજરાતીમાં સંભળાશે.");
        p("Guidance will keep speaking with no gap.", "मार्गदर्शन बिना रुके चलता रहेगा।", "માર્ગદર્શન વગર અટકે ચાલુ રહેશે.");
        p("Guidance will repeat every 1 second.", "मार्गदर्शन हर एक सेकंड दोहराया जाएगा।", "માર્ગદર્શન દર એક સેકન્ડે પુનરાવર્તન થશે.");
        p("Guidance will repeat every 2 seconds.", "मार्गदर्शन हर दो सेकंड दोहराया जाएगा।", "માર્ગદર્શન દર બે સેકંડે પુનરાવર્તન થશે.");
        p("Guidance will repeat every 4 seconds.", "मार्गदर्शन हर चार सेकंड दोहराया जाएगा.", "માર્ગદર્શન દર ચાર સેકંડે પુનરાવર્તન થશે.");

        // ---- the status sentence pieces
        p("Centred", "बीच में", "વચ્ચે");
        p("Not centred, ", "बीच में नहीं, ", "વચ્ચે નથી, ");
        p(" and ", " और ", " અને ");
        p(", light is good", ", रोशनी ठीक है", ", પ્રકાશ બરાબર છે");
        p(", the light is behind you", ", रोशनी पीछे से आ रही है", ", પ્રકાશ પાછળથી આવે છે");
        p(", a little dark", ", थोड़ा अंधेरा है", ", થોડું અંધારું છે");
        p(", light not measured yet", ", रोशनी अभी नापी नहीं गई", ", પ્રકાશ હજી માપ્યો નથી");
        p(", head straight", ", सिर सीधा है", ", માથું સીધું છે");
        p(", head turned to your left", ", सिर बाईं ओर मुड़ा है", ", માથું ડાબી બાજુ ફરેલું છે");
        p(", head turned to your right", ", सिर दाईं ओर मुड़ा है", ", માથું જમણી બાજુ ફરેલું છે");
        p(", chin down a little", ", ठुड्डी थोड़ी नीचे है", ", ઠોડી થોડી નીચે છે");
        p(", chin up a little", ", ठुड्डी थोड़ी ऊपर है", ", ઠોડી થોડી ઉપર છે");
        p(", head tilted", ", सिर तिरछा है", ", માથું તિરછું છે");
        p(", a bit far, ", ", थोड़ा दूर, ", ", થોડું દૂર, ");
        p(", quite close, ", ", काफ़ी पास, ", ", એકદમ નજીક, ");
        p(", too far away", ", बहुत दूर है", ", બહુ દૂર છે");
        p(", too close", ", बहुत पास है", ", બહુ નજીક છે");

        // ---- distance in words
        p("very close, about a quarter of a metre away", "बहुत पास, लगभग चौथाई मीटर दूर", "બહુ નજીક, લગભગ ચોથા ભાગનું મીટર દૂર");
        p("about a third of a metre away", "लगभग एक तिहाई मीटर दूर", "લગભગ ત્રીજા ભાગનું મીટર દૂર");
        p("about half a metre away", "लगभग आधा मीटर दूर", "લગભગ અડધો મીટર દૂર");
        p("about three quarters of a metre away", "लगभग पौना मीटर दूर", "લગભગ પોણો મીટર દૂર");
        p("about a metre away", "लगभग एक मीटर दूर", "લગભગ એક મીટર દૂર");
        p("more than a metre away", "एक मीटर से ज़्यादा दूर", "એક મીટરથી વધુ દૂર");
        p("a bit far, ", "थोड़ा दूर, ", "થોડું દૂર, ");
        p("quite close, ", "काफ़ी पास, ", "એકદમ નજીક, ");

        // ---- faces in the frame
        p("Two faces in the frame.", "फ्रेम में दो चेहरे हैं।", "ફ્રેમમાં બે ચહેરા છે.");
        p("Three faces in the frame.", "फ्रेम में तीन चेहरे हैं।", "ફ્રેમમાં ત્રણ ચહેરા છે.");
        p("Four faces in the frame.", "फ्रेम में चार चेहरे हैं।", "ફ્રેમમાં ચાર ચહેરા છે.");
        p("Five faces in the frame.", "फ्रेम में पाँच चेहरे हैं।", "ફ્રેમમાં પાંચ ચહેરા છે.");
        p("More than five faces in the frame.", "फ्रेम में पाँच से ज़्यादा चेहरे हैं।", "ફ્રેમમાં પાંચથી વધુ ચહેરા છે.");

        // ---- the saved spot
        p("across the middle", "बीच में", "વચ્ચે");
        p("slightly left of centre", "बीच से थोड़ा बाईं ओर", "વચ્ચેથી થોડું ડાબી બાજુ");
        p("slightly right of centre", "बीच से थोड़ा दाईं ओर", "વચ્ચેથી થોડું જમણી બાજુ");
        p(", a little high", ", थोड़ा ऊपर", ", થોડું ઉપર");
        p(", a little low", ", थोड़ा नीचे", ", થોડું નીચે");
        p("Spot saved. ", "जगह याद रख ली गई। ", "જગ્યા યાદ રાખી લીધી. ");
        p("No face to save yet. Point the camera at your face, wait for the tone, then press Save my good spot again.",
          "याद रखने के लिए चेहरा नहीं दिख रहा। कैमरा अपने चेहरे की ओर करें, टोन का इंतज़ार करें, फिर मेरी अच्छी जगह याद रखें, दोबारा दबाएँ।",
          "યાદ રાખવા માટે ચહેરો દેખાતો નથી. કૅમેરો તમારા ચહેરા તરફ રાખો, ટોનની રાહ જુઓ, પછી મારી સારી જગ્યા યાદ રાખો, ફરી દબાવો.");
        p("No spot saved yet. Press Save my good spot when the framing is good.",
          "अभी कोई जगह याद नहीं रखी गई। जब फ्रेम अच्छा हो तब मेरी अच्छी जगह याद रखें, दबाएँ।",
          "હજી કોઈ જગ્યા યાદ રાખી નથી. જ્યારે ફ્રેમ સારી હોય ત્યારે મારી સારી જગ્યા યાદ રાખો, દબાવો.");
        p("Following your saved spot for 30 seconds.",
          "तीस सेकंड तक आपकी याद रखी हुई जगह पर वापस आने में मदद करूँगा।",
          "ત્રીસ સેકન્ડ સુધી તમારી યાદ રાખેલી જગ્યાએ પાછા આવવામાં મદદ કરીશ.");
        p(" It was saved on the front camera.", " यह फ्रंट कैमरा पर याद रखी गई थी।", " તે ફ્રન્ટ કૅમેરા પર યાદ રાખેલી હતી.");
        p(" It was saved on the back camera.", " यह बैक कैमरा पर याद रखी गई थी।", " તે બૅક કૅમેરા પર યાદ રાખેલી હતી.");
        p("You are back at your saved spot.", "आप अपनी याद रखी हुई जगह पर आ गए हैं।", "તમે તમારી યાદ રાખેલી જગ્યાએ પાછા આવી ગયા છો.");
        p("Stopped following your saved spot.", "याद रखी हुई जगह तक ले जाना बंद कर दिया।", "યાદ રાખેલી જગ્યા સુધી લઈ જવાનું બંધ કર્યું.");

        // ---- the app's own messages
        p("Recording.", "रिकॉर्डिंग चालू है।", "રેકોર્ડિંગ ચાલુ છે.");
        p("Paused.", "रोका गया है।", "થોભાવેલું છે.");
        p("Playing.", "चल रहा है।", "ચાલી રહ્યું છે.");
        p("Playback paused.", "वीडियो रोका गया है।", "વિડિયો થોભાવ્યો છે.");
        p("Playback finished.", "वीडियो पूरा हो गया।", "વિડિયો પૂરો થઈ ગયો.");
        p("Camera ready. ", "कैमरा तैयार है। ", "કૅમેરો તૈયાર છે. ");
        p("Front camera. ", "फ्रंट कैमरा। ", "ફ્રન્ટ કૅમેરો. ");
        p("Back camera. ", "बैक कैमरा। ", "બૅક કૅમેરો. ");
        p("No camera was found on this phone.", "इस फ़ोन में कोई कैमरा नहीं मिला।", "આ ફોનમાં કોઈ કૅમેરો મળ્યો નથી.");
        p("The camera needs permission. Allow camera and microphone, then try again.",
          "कैमरा की अनुमति चाहिए। कैमरा और माइक्रोफ़ोन की अनुमति दें, फिर दोबारा कोशिश करें।",
          "કૅમેરાની પરવાનગી જોઈએ. કૅમેરો અને માઇક્રોફોનની પરવાનગી આપો, પછી ફરી પ્રયત્ન કરો.");
        p("Camera or microphone permission is blocked. Open Android settings, apps, Accessible Video Recorder, permissions, and allow camera and microphone.",
          "कैमरा या माइक्रोफ़ोन की अनुमति बंद है। Android सेटिंग खोलें, ऐप्स, Accessible Video Recorder, अनुमतियाँ, और कैमरा तथा माइक्रोफ़ोन चालू करें।",
          "કૅમેરો કે માઇક્રોફોનની પરવાનગી બંધ છે. Android સેટિંગ્સ ખોલો, એપ્સ, Accessible Video Recorder, પરવાનગીઓ, અને કૅમેરો તથા માઇક્રોફોન ચાલુ કરો.");
        p("The camera could not start. Double tap Switch camera to try again.",
          "कैमरा शुरू नहीं हो सका। दोबारा कोशिश के लिए कैमरा बदलने वाला बटन डबल टैप करें।",
          "કૅમેરો શરૂ ન થઈ શક્યો. ફરી પ્રયત્ન માટે કૅમેરો બદલવાનું બટન ડબલ ટૅપ કરો.");
        p("The camera was taken by another app. Double tap Switch camera to start it again.",
          "कैमरा किसी दूसरे ऐप ने ले लिया है। दोबारा शुरू करने के लिए कैमरा बदलने वाला बटन डबल टैप करें।",
          "કૅમેરો બીજી એપ લઈ લીધો છે. ફરી શરૂ કરવા કૅમેરો બદલવાનું બટન ડબલ ટૅપ કરો.");
        p("The camera is not on yet.", "कैमरा अभी चालू नहीं है।", "કૅમેરો હજી ચાલુ નથી.");
        p("Recording could not start. Double tap Start recording to try again.",
          "रिकॉर्डिंग शुरू नहीं हो सकी। दोबारा कोशिश के लिए रिकॉर्डिंग शुरू करें, डबल टैप करें।",
          "રેકોર્ડિંગ શરૂ ન થઈ શક્યું. ફરી પ્રયત્ન માટે રેકોર્ડિંગ શરૂ કરો, ડબલ ટૅપ કરો.");
        p("Nothing was recorded. Double tap Start recording to try again.",
          "कुछ रिकॉर्ड नहीं हुआ। दोबारा कोशिश के लिए रिकॉर्डिंग शुरू करें, डबल टैप करें।",
          "કંઈ રેકોર્ડ થયું નથી. ફરી પ્રયત્ન માટે રેકોર્ડિંગ શરૂ કરો, ડબલ ટૅપ કરો.");
        p("Pause is not supported on this phone.", "इस फ़ोन पर पॉज़ समर्थित नहीं है।", "આ ફોનમાં પૉઝ ટેકો આપતું નથી.");
        p("Recording saved in the app. Choose Save video to phone, or Share video.",
          "रिकॉर्डिंग ऐप में सेव हो गई। वीडियो फ़ोन में सेव करें, चुनें, या वीडियो शेयर करें।",
          "રેકોર્ડિંગ એપમાં સેવ થઈ ગયું. વિડિયો ફોનમાં સેવ કરો, પસંદ કરો, અથવા વિડિયો શેર કરો.");
        p("Saved. The video is in Movies, Video Recorder.",
          "सेव हो गया। वीडियो Movies, Video Recorder में है।",
          "સેવ થઈ ગયું. વિડિયો Movies, Video Recorder માં છે.");
        p("The video is already saved in Movies, Video Recorder.",
          "वीडियो पहले ही Movies, Video Recorder में सेव है।",
          "વિડિયો પહેલેથી Movies, Video Recorder માં સેવ છે.");
        p("The video could not be saved.", "वीडियो सेव नहीं हो सका।", "વિડિયો સેવ ન થઈ શક્યો.");
        p("There is not enough free space to record. Free some space, then try again.",
          "रिकॉर्डिंग के लिए जगह कम है। थोड़ी जगह खाली करें, फिर दोबारा कोशिश करें।",
          "રેકોર્ડિંગ માટે જગ્યા ઓછી છે. થોડી જગ્યા ખાલી કરો, પછી ફરી પ્રયત્ન કરો.");
        p("The video file is damaged and will not play. Record again.",
          "वीडियो फ़ाइल खराब है और नहीं चलेगी। दोबारा रिकॉर्ड करें।",
          "વિડિયો ફાઇલ બગડેલી છે અને ચાલશે નહીં. ફરી રેકોર્ડ કરો.");
        p("There is no video to save.", "सेव करने के लिए कोई वीडियो नहीं है।", "સેવ કરવા માટે કોઈ વિડિયો નથી.");
        p("The recording could not be played.", "रिकॉर्डिंग चलाई नहीं जा सकी।", "રેકોર્ડિંગ ચલાવી શકાયું નહીં.");
        p("Choose where to share the video.", "चुनें कि वीडियो कहाँ भेजना है।", "પસંદ કરો કે વિડિયો ક્યાં મોકલવો છે.");
        p("Sharing did not open.", "शेयर नहीं खुल सका।", "શેર ખૂલી શક્યું નહીં.");
        p("The share sheet could not open.", "शेयर सूची नहीं खुल सकी।", "શેર યાદી ખૂલી શકી નહીં.");
        p("Report ready. Choose WhatsApp to send it.",
          "रिपोर्ट तैयार है। भेजने के लिए WhatsApp चुनें।",
          "રિપોર્ટ તૈયાર છે. મોકલવા માટે WhatsApp પસંદ કરો.");
        p("The camera report could not be read.", "कैमरे की रिपोर्ट नहीं पढ़ी जा सकी।", "કૅમેરાનો રિપોર્ટ વાંચી શકાયો નહીં.");
        p("Recording. The camera has stopped sending pictures, so guidance is paused.",
          "रिकॉर्डिंग चालू है। कैमरा तस्वीरें भेजना बंद कर चुका है, इसलिए मार्गदर्शन रुका हुआ है।",
          "રેકોર્ડિંગ ચાલુ છે. કૅમેરોએ ચિત્રો મોકલવાનું બંધ કર્યું છે, તેથી માર્ગદર્શન થોભાવેલું છે.");
        p("Vibration on.", "कंपन चालू है।", "કંપન ચાલુ છે.");
        p("Vibration off.", "कंपन बंद है।", "કંપન બંધ છે.");
        p("Guidance language changed.", "मार्गदर्शन की भाषा बदल गई।", "માર્ગદર્શનની ભાષા બદલાઈ ગઈ.");

        // ---- the controls, which the screen reader reads out
        p("Where is my face now?", "मेरा चेहरा अभी कहाँ है?", "મારો ચહેરો અત્યારે ક્યાં છે?");
        p("Save my good spot", "मेरी अच्छी जगह याद रखें", "મારી સારી જગ્યા યાદ રાખો");
        p("Go back to my spot", "मेरी जगह पर वापस ले चलें", "મારી જગ્યાએ પાછા લઈ જાઓ");
        p("What does the camera see?", "कैमरा क्या देख रहा है?", "કૅમેરો શું જુએ છે?");
        p("Send diagnostic report", "जाँच रिपोर्ट भेजें", "તપાસ રિપોર્ટ મોકલો");
        p("Start recording", "रिकॉर्डिंग शुरू करें", "રેકોર્ડિંગ શરૂ કરો");
        p("Pause recording", "रिकॉर्डिंग थोड़ी देर रोकें", "રેકોર્ડિંગ થોડી વાર થોભાવો");
        p("Stop recording", "रिकॉर्डिंग बंद करें", "રેકોર્ડિંગ બંધ કરો");
        p("Switch to back camera", "बैक कैमरा करें", "બૅક કૅમેરો કરો");
        p("Switch to front camera", "फ्रंट कैमरा करें", "ફ્રન્ટ કૅમેરો કરો");
        p("Resume recording", "रिकॉर्डिंग फिर शुरू करें", "રેકોર્ડિંગ ફરી ચાલુ કરો");
        p("Play the recording", "वीडियो चलाएँ", "વિડિયો ચલાવો");
        p("Pause the recording", "वीडियो रोकें", "વિડિયો થોભાવો");
        p("Save video to phone", "वीडियो फ़ोन में सेव करें", "વિડિયો ફોનમાં સેવ કરો");
        p("Share video", "वीडियो शेयर करें", "વિડિયો શેર કરો");
        p("Record another video", "एक और वीडियो रिकॉर्ड करें", "બીજો વિડિયો રેકોર્ડ કરો");
        p("Record sound", "आवाज़ भी रिकॉर्ड करें", "અવાજ પણ રેકોર્ડ કરો");
        p("Vibrate once when the face comes to the centre", "चेहरा बीच में आने पर एक बार कंपन करें", "ચહેરો વચ્ચે આવે ત્યારે એક વાર કંપન કરો");
        p("Swap left and right", "बाएँ-दाएँ बदलें", "ડાબું-જમણું બદલો");
        p("Guidance repeat speed", "मार्गदर्शन दोहराने की गति", "માર્ગદર્શન પુનરાવર્તનની ઝડપ");
        p("Quality", "क्वालिटी", "ક્વૉલિટી");
        p("Guidance language", "मार्गदर्शन की भाषा", "માર્ગદર્શનની ભાષા");
        p("As fast as possible", "जितनी जल्दी हो सके", "બની શકે તેટલું ઝડપથી");
        p("Every 1 second", "हर एक सेकंड", "દર એક સેકન્ડ");
        p("Every 2 seconds", "हर दो सेकंड", "દર બે સેકન્ડ");
        p("Every 4 seconds", "हर चार सेकंड", "દર ચાર સેકન્ડ");
        p("High, 1080p", "हाई, 1080p", "હાઈ, 1080p");
        p("Medium, 720p", "मीडियम, 720p", "મીડિયમ, 720p");
        p("Low, 480p", "लो, 480p", "લો, 480p");
    }

    // ------------------------------------------------------------------ fragments

    private static String horiz(String h) {
        if (current == HI) {
            if (h.equals("left")) {
                return "बाईं ओर";
            }
            if (h.equals("slightly left")) {
                return "थोड़ा बाईं ओर";
            }
            if (h.equals("right")) {
                return "दाईं ओर";
            }
            if (h.equals("slightly right")) {
                return "थोड़ा दाईं ओर";
            }
            return "";
        }
        if (h.equals("left")) {
            return "ડાબી બાજુ";
        }
        if (h.equals("slightly left")) {
            return "થોડું ડાબી બાજુ";
        }
        if (h.equals("right")) {
            return "જમણી બાજુ";
        }
        if (h.equals("slightly right")) {
            return "થોડું જમણી બાજુ";
        }
        return "";
    }

    private static String vert(String v) {
        if (current == HI) {
            if (v.equals("up")) {
                return "ऊपर";
            }
            if (v.equals("slightly up")) {
                return "थोड़ा ऊपर";
            }
            if (v.equals("down")) {
                return "नीचे";
            }
            if (v.equals("slightly down")) {
                return "थोड़ा नीचे";
            }
            return "";
        }
        if (v.equals("up")) {
            return "ઉપર";
        }
        if (v.equals("slightly up")) {
            return "થોડું ઉપર";
        }
        if (v.equals("down")) {
            return "નીચે";
        }
        if (v.equals("slightly down")) {
            return "થોડું નીચે";
        }
        return "";
    }

    /** The size advice as a sentence piece: closer or further, in the right words. */
    private static String size(String s) {
        if (s.equals("much closer")) {
            return tr("Come much closer.");
        }
        if (s.equals("a little closer")) {
            return tr("Come a little closer.");
        }
        if (s.equals("back")) {
            return tr("A little further back.");
        }
        if (s.equals("a little back")) {
            return tr("Move a little further back.");
        }
        return "";
    }

    private static String edgeWord(String e) {
        if (current == HI) {
            if (e.equals("left")) {
                return "बाएँ";
            }
            if (e.equals("right")) {
                return "दाएँ";
            }
            if (e.equals("top")) {
                return "ऊपर";
            }
            return "नीचे";
        }
        if (e.equals("left")) {
            return "ડાબે";
        }
        if (e.equals("right")) {
            return "જમણે";
        }
        if (e.equals("top")) {
            return "ઉપર";
        }
        return "નીચે";
    }

    private static String token(String key, String name) {
        if (key == null) {
            return "";
        }
        String[] parts = key.split("\\|");
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].startsWith(name)) {
                return parts[i].substring(name.length());
            }
        }
        return "";
    }

    private static String join(String a, String b) {
        if (a.length() == 0) {
            return b;
        }
        if (b.length() == 0) {
            return a;
        }
        return a + tr(" and ") + b;
    }

    /**
     * The whole guidance sentence for a state, in Hindi or Gujarati, rebuilt from the same key
     * the English line is built from so the two can never disagree.
     */
    public static String buildGuidance(String key) {
        if (current == EN || key == null) {
            return null;
        }
        if (key.equals("none")) {
            return tr("No face in view. Point the camera at your face, and check that the light is on your face.");
        }
        if (key.equals("dark")) {
            return tr("It is too dark to see your face. Move to a brighter place, or turn on a light.");
        }
        if (key.equals("starting")) {
            return tr("Getting the camera ready. One moment.");
        }
        String h = token(key, "h=");
        String v = token(key, "v=");
        String s = token(key, "s=");
        String e = token(key, "e=");
        StringBuilder sb = new StringBuilder();
        if (e.length() > 0) {
            sb.append(current == HI ? "चेहरा " + edgeWord(e) + " किनारे पर कट रहा है।" : "ચહેરો " + edgeWord(e) + " કિનારે કપાય છે.");
            String dirE = join(horiz(h), vert(v));
            String szE = size(s);
            if (dirE.length() > 0) {
                sb.append(" ").append(current == HI ? dirE + " जाएँ।" : dirE + " જાઓ.");
                if (szE.length() > 0) {
                    sb.append(" ").append(szE);
                }
            } else if (szE.length() > 0) {
                sb.append(" ").append(szE);
            }
        } else if (h.length() == 0 && v.length() == 0 && s.length() == 0) {
            sb.append(current == HI ? "चेहरा फ्रेम में है, बिल्कुल बीच में।" : "ચહેરો ફ્રેમમાં છે, બરાબર વચ્ચે.");
        } else {
            String dir = join(horiz(h), vert(v));
            String sz = size(s);
            if (dir.length() > 0) {
                sb.append(current == HI ? dir + " जाएँ।" : dir + " જાઓ.");
                if (sz.length() > 0) {
                    sb.append(" ").append(sz);
                }
            } else if (sz.length() > 0) {
                sb.append(sz);
            }
        }
        if (key.contains("|yaw=left")) {
            sb.append(tr(" Turn your head right."));
        } else if (key.contains("|yaw=right")) {
            sb.append(tr(" Turn your head left."));
        }
        if (key.contains("|chin=up")) {
            sb.append(tr(" Chin up a little."));
        } else if (key.contains("|chin=down")) {
            sb.append(tr(" Chin down a little."));
        }
        if (key.contains("|tilt=yes")) {
            sb.append(tr(" Keep your head straight."));
        }
        if (key.contains("|dist=far")) {
            sb.append(tr(" Come a little closer."));
        } else if (key.contains("|dist=near")) {
            sb.append(tr(" A little further back."));
        }
        if (key.contains("|backlit=yes")) {
            sb.append(tr(" The light is behind you. Turn around."));
        }
        if (key.contains("|perfect=yes")) {
            sb.append(tr(" Everything is right, hold steady."));
        }
        if (key.contains("|dark")) {
            sb.append(tr(" The light on your face is low. Move somewhere brighter."));
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------ sentences for Talk

    public static String distanceWords(double cm) {
        if (cm < 22.0d) {
            return tr("very close, about a quarter of a metre away");
        }
        if (cm < 40.0d) {
            return tr("about a third of a metre away");
        }
        if (cm < 62.0d) {
            return tr("about half a metre away");
        }
        if (cm < 85.0d) {
            return tr("about three quarters of a metre away");
        }
        if (cm < 115.0d) {
            return tr("about a metre away");
        }
        return tr("more than a metre away");
    }

    public static String distanceLine(int state) {
        if (state == 1) {
            return tr(" Come a little closer.");
        }
        if (state == 2) {
            return tr(" A little further back.");
        }
        return "";
    }

    public static String perfectLine() {
        return tr(" Everything is right, hold steady.");
    }

    public static String faceCountWords(int faces) {
        if (faces == 2) {
            return tr("Two faces in the frame.");
        }
        if (faces == 3) {
            return tr("Three faces in the frame.");
        }
        if (faces == 4) {
            return tr("Four faces in the frame.");
        }
        if (faces == 5) {
            return tr("Five faces in the frame.");
        }
        if (faces > 5) {
            return tr("More than five faces in the frame.");
        }
        return "";
    }

    public static String spotSavedWords(double cx, double cy, double distCm) {
        StringBuilder sb = new StringBuilder();
        double dx = cx - 0.5d;
        double dy = cy - 0.45d;
        if (dx < -0.045d) {
            sb.append(tr("slightly left of centre"));
        } else if (dx > 0.045d) {
            sb.append(tr("slightly right of centre"));
        } else {
            sb.append(tr("across the middle"));
        }
        if (dy < -0.05d) {
            sb.append(tr(", a little high"));
        } else if (dy > 0.05d) {
            sb.append(tr(", a little low"));
        }
        if (distCm > 0.0d) {
            sb.append(", ").append(distanceWords(distCm));
        }
        sb.append(current == HI ? "।" : ".");
        return sb.toString();
    }

    public static String spotLine(double dx, double dy, double sizeRatio, double distNow, double distSaved) {
        String h = "";
        if (dx < -0.03d) {
            h = current == HI ? "बाईं ओर" : "ડાબી બાજુ";
        } else if (dx > 0.03d) {
            h = current == HI ? "दाईं ओर" : "જમણી બાજુ";
        }
        String v = "";
        if (dy > 0.04d) {
            v = current == HI ? "ऊपर" : "ઉપર";
        } else if (dy < -0.04d) {
            v = current == HI ? "नीचे" : "નીચે";
        }
        boolean closer = false;
        boolean back = false;
        if (distNow > 0.0d && distSaved > 0.0d) {
            if (distNow > distSaved + 8.0d) {
                closer = true;
            } else if (distNow < distSaved - 8.0d) {
                back = true;
            }
        } else if (sizeRatio > 0.0d) {
            if (sizeRatio < 0.92d) {
                closer = true;
            } else if (sizeRatio > 1.08d) {
                back = true;
            }
        }
        String move = join(h, v);
        if (move.length() > 0) {
            String sentence = current == HI ? move + " जाएँ।" : move + " જાઓ.";
            if (closer) {
                sentence = sentence + " " + tr("Come a little closer.");
            } else if (back) {
                sentence = sentence + " " + tr("A little further back.");
            }
            return sentence;
        }
        if (closer) {
            return tr("Come a little closer.");
        }
        if (back) {
            return tr("Move a little further back.");
        }
        return "";
    }

    public static String summarySentence(String key, boolean haveFace, double distCm, int distState, boolean lightMeasured, boolean backlit, boolean dark, int yawState, int pitchState, int rollState) {
        StringBuilder sb = new StringBuilder();
        String h = token(key, "h=");
        String v = token(key, "v=");
        String s = token(key, "s=");
        String e = token(key, "e=");
        if (e.length() > 0) {
            sb.append(current == HI ? "चेहरा " + edgeWord(e) + " किनारे पर कट रहा है" : "ચહેરો " + edgeWord(e) + " કિનારે કપાય છે");
        } else {
            String hw = horiz(h);
            String vw = vert(v);
            if (hw.length() == 0 && vw.length() == 0) {
                sb.append(tr("Centred"));
            } else {
                sb.append(tr("Not centred, ")).append(join(hw, vw));
            }
        }
        String dist = "";
        if (haveFace && distCm > 0.0d) {
            if (distState == 1) {
                dist = tr("a bit far, ") + distanceWords(distCm);
            } else if (distState == 2) {
                dist = tr("quite close, ") + distanceWords(distCm);
            } else {
                dist = distanceWords(distCm);
            }
        } else if (s.length() > 0) {
            dist = s.indexOf("closer") >= 0 ? tr("too far away") : tr("too close");
        }
        if (dist.length() > 0) {
            sb.append(", ").append(dist);
        }
        // Same order as the English: the dark warning decides first, so the summary can never say
        // the light is good while the warning is on.
        if (dark) {
            sb.append(tr(", a little dark"));
            if (lightMeasured && backlit) {
                sb.append(tr(", the light is behind you"));
            }
        } else if (!lightMeasured) {
            sb.append(tr(", light not measured yet"));
        } else {
            sb.append(backlit ? tr(", the light is behind you") : tr(", light is good"));
        }
        if (yawState == 1) {
            sb.append(tr(", head turned to your left"));
        } else if (yawState == 2) {
            sb.append(tr(", head turned to your right"));
        } else if (pitchState == 1) {
            sb.append(tr(", chin down a little"));
        } else if (pitchState == 2) {
            sb.append(tr(", chin up a little"));
        } else if (rollState != 0) {
            sb.append(tr(", head tilted"));
        } else {
            sb.append(tr(", head straight"));
        }
        sb.append(current == HI ? "।" : ".");
        return sb.toString();
    }

    // ------------------------------------------------------------------ how long a take is

    private static final String[] WORDS_HI = {"", "\u090f\u0915", "\u0926\u094b", "\u0924\u0940\u0928", "\u091a\u093e\u0930", "\u092a\u093e\u0902\u091a", "\u091b\u0939", "\u0938\u093e\u0924", "\u0906\u0920", "\u0928\u094c", "\u0926\u0938", "\u0917\u094d\u092f\u093e\u0930\u0939", "\u092c\u093e\u0930\u0939", "\u0924\u0947\u0930\u0939", "\u091a\u094c\u0926\u0939", "\u092a\u0902\u0926\u094d\u0930\u0939", "\u0938\u094b\u0932\u0939", "\u0938\u0924\u094d\u0930\u0939", "\u0905\u0920\u093e\u0930\u0939", "\u0909\u0928\u094d\u0928\u0940\u0938", "\u092c\u0940\u0938"};
    private static final String[] WORDS_GU = {"", "\u0a8f\u0a95", "\u0aac\u0ac7", "\u0aa4\u0acd\u0ab0\u0aa3", "\u0a9a\u0abe\u0ab0", "\u0aaa\u0abe\u0a82\u0a9a", "\u0a9b", "\u0ab8\u0abe\u0aa4", "\u0a86\u0aa0", "\u0aa8\u0ab5", "\u0aa6\u0ab8", "\u0a85\u0a97\u0abf\u0aaf\u0abe\u0ab0", "\u0aac\u0abe\u0ab0", "\u0aa4\u0ac7\u0ab0", "\u0a9a\u0acc\u0aa6", "\u0aaa\u0a82\u0aa6\u0ab0", "\u0ab8\u0acb\u0ab3", "\u0ab8\u0aa4\u0acd\u0aa4\u0ab0", "\u0a85\u0aa2\u0abe\u0ab0", "\u0a93\u0a97\u0aa3\u0ac0\u0ab8", "\u0ab5\u0ac0\u0ab8"};
    private static final String[] WORDS_EN = {"", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten", "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen", "seventeen", "eighteen", "nineteen", "twenty"};
    private static final String[] TENS_EN = {"", "", "twenty", "thirty", "forty", "fifty"};
    private static final String[] TENS_HI = {"", "\u0926\u0938", "\u092c\u0940\u0938", "\u0924\u0940\u0938", "\u091a\u093e\u0932\u0940\u0938", "\u092a\u091a\u093e\u0938"};
    private static final String[] TENS_GU = {"", "\u0aa6\u0ab8", "\u0ab5\u0ac0\u0ab8", "\u0aa4\u0acd\u0ab0\u0ac0\u0ab8", "\u0a9a\u0abe\u0ab2\u0ac0\u0ab8", "\u0aaa\u0a9a\u0abe\u0ab8"};

    private static String word(int n) {
        String[] w = current == HI ? WORDS_HI : current == GU ? WORDS_GU : WORDS_EN;
        if (n >= 0 && n < w.length) {
            return w[n];
        }
        return "";
    }

    /** A whole number of seconds, only ever a multiple of ten, in words. */
    private static String secondsWord(int sec) {
        int tens = sec / 10;
        if (sec == 10) {
            return word(10);
        }
        if (sec == 20) {
            return word(20);
        }
        String[] t = current == HI ? TENS_HI : current == GU ? TENS_GU : TENS_EN;
        return (tens >= 2 && tens < t.length) ? t[tens] : word(sec);
    }

    private static int roundToTen(int sec) {
        int r = (int) (java.lang.Math.round(sec / 10.0d) * 10);
        return r < 10 ? 10 : r;
    }

    /** The elapsed time as it appears on screen, for him to swipe to, never spoken by itself. */
    public static String elapsedText(int seconds) {
        int m = seconds / 60;
        int r = seconds % 60;
        if (current == HI) {
            if (m <= 0) {
                return r + " \u0938\u0947\u0915\u0902\u0921 \u0930\u093f\u0915\u0949\u0930\u094d\u0921 \u0939\u0941\u090f";
            }
            if (r == 0) {
                return m + " \u092e\u093f\u0928\u091f \u0930\u093f\u0915\u0949\u0930\u094d\u0921 \u0939\u0941\u090f";
            }
            return m + " \u092e\u093f\u0928\u091f " + r + " \u0938\u0947\u0915\u0902\u0921 \u0930\u093f\u0915\u0949\u0930\u094d\u0921 \u0939\u0941\u090f";
        }
        if (current == GU) {
            if (m <= 0) {
                return r + " \u0ab8\u0ac7\u0a95\u0aa8\u0acd\u0aa1 \u0ab0\u0ac7\u0a95\u0acb\u0ab0\u0acd\u0aa1 \u0aa5\u0aaf\u0abe";
            }
            if (r == 0) {
                return m + " \u0aae\u0abf\u0aa8\u0abf\u0a9f \u0ab0\u0ac7\u0a95\u0acb\u0ab0\u0acd\u0aa1 \u0aa5\u0aaf\u0abe";
            }
            return m + " \u0aae\u0abf\u0aa8\u0abf\u0a9f " + r + " \u0ab8\u0ac7\u0a95\u0aa8\u0acd\u0aa1 \u0ab0\u0ac7\u0a95\u0acb\u0ab0\u0acd\u0aa1 \u0aa5\u0aaf\u0abe";
        }
        if (m <= 0) {
            return "Recorded " + r + " seconds";
        }
        if (r == 0) {
            return "Recorded " + m + (m == 1 ? " minute" : " minutes");
        }
        return "Recorded " + m + (m == 1 ? " minute " : " minutes ") + r + " seconds";
    }

    /** "That take was two minutes and twenty seconds long." when he stops. */
    public static String stopLine(int seconds) {
        int s = seconds < 5 ? 0 : seconds;
        if (s < 55) {
            int r = roundToTen(s);
            if (current == HI) {
                return "\u092f\u0939 \u0930\u093f\u0915\u0949\u0930\u094d\u0921\u093f\u0902\u0917 " + secondsWord(r) + " \u0938\u0947\u0915\u0902\u0921 \u0915\u0940 \u0939\u0948\u0964";
            }
            if (current == GU) {
                return "\u0a86 \u0ab0\u0ac7\u0a95\u0acb\u0ab0\u0acd\u0aa1\u0abf\u0a82\u0a97 " + secondsWord(r) + " \u0ab8\u0ac7\u0a95\u0aa8\u0acd\u0aa1\u0aa8\u0ac1\u0a82 \u0a9b\u0ac7.";
            }
            return "That take was " + secondsWord(r) + " seconds long.";
        }
        int m = s / 60;
        int r = s % 60;
        r = r < 5 ? 0 : roundToTen(r);
        if (r >= 60) {
            m++;
            r = 0;
        }
        if (m > 20) {
            if (current == HI) {
                return "\u092f\u0939 \u0930\u093f\u0915\u0949\u0930\u094d\u0921\u093f\u0902\u0917 \u092c\u0940\u0938 \u092e\u093f\u0928\u091f \u0938\u0947 \u091c\u093c\u094d\u092f\u093e\u0926\u093e \u0915\u0940 \u0939\u0948\u0964";
            }
            if (current == GU) {
                return "\u0a86 \u0ab0\u0ac7\u0a95\u0acb\u0ab0\u0acd\u0aa1\u0abf\u0a82\u0a97 \u0ab5\u0ac0\u0ab8 \u0aae\u0abf\u0aa8\u0abf\u0a9f\u0aa5\u0ac0 \u0ab5\u0aa7\u0ac1\u0aa8\u0ac1\u0a82 \u0a9b\u0ac7.";
            }
            return "That take was more than twenty minutes long.";
        }
        if (current == HI) {
            if (r == 0) {
                return "\u092f\u0939 \u0930\u093f\u0915\u0949\u0930\u094d\u0921\u093f\u0902\u0917 " + word(m) + " \u092e\u093f\u0928\u091f \u0915\u0940 \u0939\u0948\u0964";
            }
            if (r == 30) {
                if (m == 1) {
                    return "\u092f\u0939 \u0930\u093f\u0915\u0949\u0930\u094d\u0921\u093f\u0902\u0917 \u0921\u0947\u0922\u093c \u092e\u093f\u0928\u091f \u0915\u0940 \u0939\u0948\u0964";
                }
                if (m == 2) {
                    return "\u092f\u0939 \u0930\u093f\u0915\u0949\u0930\u094d\u0921\u093f\u0902\u0917 \u0922\u093e\u0908 \u092e\u093f\u0928\u091f \u0915\u0940 \u0939\u0948\u0964";
                }
                return "\u092f\u0939 \u0930\u093f\u0915\u0949\u0930\u094d\u0921\u093f\u0902\u0917 \u0938\u093e\u0922\u093c\u0947 " + word(m) + " \u092e\u093f\u0928\u091f \u0915\u0940 \u0939\u0948\u0964";
            }
            return "\u092f\u0939 \u0930\u093f\u0915\u0949\u0930\u094d\u0921\u093f\u0902\u0917 " + word(m) + " \u092e\u093f\u0928\u091f " + secondsWord(r) + " \u0938\u0947\u0915\u0902\u0921 \u0915\u0940 \u0939\u0948\u0964";
        }
        if (current == GU) {
            if (r == 0) {
                return "\u0a86 \u0ab0\u0ac7\u0a95\u0acb\u0ab0\u0acd\u0aa1\u0abf\u0a82\u0a97 " + word(m) + " \u0aae\u0abf\u0aa8\u0abf\u0a9f\u0aa8\u0ac1\u0a82 \u0a9b\u0ac7.";
            }
            if (r == 30) {
                if (m == 1) {
                    return "\u0a86 \u0ab0\u0ac7\u0a95\u0acb\u0ab0\u0acd\u0aa1\u0abf\u0a82\u0a97 \u0aa6\u0acb\u0aa2 \u0aae\u0abf\u0aa8\u0abf\u0a9f\u0aa8\u0ac1\u0a82 \u0a9b\u0ac7.";
                }
                if (m == 2) {
                    return "\u0a86 \u0ab0\u0ac7\u0a95\u0acb\u0ab0\u0acd\u0aa1\u0abf\u0a82\u0a97 \u0a85\u0aa2\u0ac0 \u0aae\u0abf\u0aa8\u0abf\u0a9f\u0aa8\u0ac1\u0a82 \u0a9b\u0ac7.";
                }
                return "\u0a86 \u0ab0\u0ac7\u0a95\u0acb\u0ab0\u0acd\u0aa1\u0abf\u0a82\u0a97 \u0ab8\u0abe\u0aa1\u0abe " + word(m) + " \u0aae\u0abf\u0aa8\u0abf\u0a9f\u0aa8\u0ac1\u0a82 \u0a9b\u0ac7.";
            }
            return "\u0a86 \u0ab0\u0ac7\u0a95\u0acb\u0ab0\u0acd\u0aa1\u0abf\u0a82\u0a97 " + word(m) + " \u0aae\u0abf\u0aa8\u0abf\u0a9f " + secondsWord(r) + " \u0ab8\u0ac7\u0a95\u0aa8\u0acd\u0aa1\u0aa8\u0ac1\u0a82 \u0a9b\u0ac7.";
        }
        if (r == 0) {
            return "That take was " + word(m) + (m == 1 ? " minute long." : " minutes long.");
        }
        if (r == 30) {
            return "That take was " + word(m) + " and a half minutes long.";
        }
        return "That take was " + word(m) + (m == 1 ? " minute and " : " minutes and ") + secondsWord(r) + " seconds long.";
    }

    private static String capital(String s) {
        if (s.length() == 0) {
            return s;
        }
        return s.substring(0, 1).toUpperCase(java.util.Locale.US) + s.substring(1);
    }
}
