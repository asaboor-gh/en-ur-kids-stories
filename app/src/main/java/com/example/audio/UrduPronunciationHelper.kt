package com.example.audio

/**
 * Ensures Urdu words and sentences use clean, natural diacritics when sent to Android's Urdu TTS
 * without inserting Arabic sukun (\u0652) inside consonant clusters (which causes Google's Urdu TTS
 * to insert extra vowels like "chaanad" instead of "chaand") or breaking aspirated digraphs (بھ، پھ، گھ، چھ، کھ),
 * and maps irregular spellings like منہ -> مُوں ("moonh"). Also provides phonetic English fallbacks.
 */
object UrduPronunciationHelper {

    private val vocalizedWordMap: Map<String, String> = mapOf(
        // Alif & Alif Madd
        "انار" to "اَنار",
        "انگور" to "اَنگور",
        "اللہ" to "اللہ",
        "آسمان" to "آسمان",
        "آلو" to "آلو",
        "آئینہ" to "آئینہ",
        "آیا" to "آیا",
        "آج" to "آج",
        "اچھی" to "اَچّھی",
        "اچھے" to "اَچّھے",
        "احمد" to "اَحمَد",
        "اسکول" to "اِسکول",
        "اٹھ" to "اُٹھ",
        "اڑتا" to "اُڑتا",
        "اڑ" to "اُڑ",
        "انڈے" to "اَنڈے",
        "انڈا" to "اَنڈا",
        "ایک" to "ایک",
        "امی" to "اَمّی",
        "ابو" to "اَبّو",
        "ایمان" to "اِیمان",
        "اپنے" to "اَپنے",
        "اپنی" to "اَپنی",
        "اپنا" to "اَپنا",
        "اور" to "اَور",
        "اونچا" to "اُونچا",
        "اول" to "اَوَّل",

        // Bay family
        "بکری" to "بَکری",
        "بطخ" to "بَطَخ",
        "بستہ" to "بَستہ",
        "بلی" to "بِلّی",
        "بھالو" to "بھالو",
        "باغ" to "باغ",
        "بادلوں" to "بادَلوں",
        "بادشاہ" to "بادشاہ",
        "بڑے" to "بَڑے",
        "بڑوں" to "بَڑوں",
        "بچے" to "بَچّے",
        "بہت" to "بَہُت",
        "بنایا" to "بَنایا",
        "بیٹھی" to "بیٹھی",
        "بیٹھا" to "بیٹھا",
        "باتیں" to "باتیں",
        "بند" to "بند",
        "بچائیں" to "بَچائیں",
        "بادل" to "بادَل",
        "بادام" to "بادام",
        "برابر" to "بَرابَر",
        "بیضوی" to "بَیضَوی",
        "پتہ" to "پَتّہ",
        "پتے" to "پَتّے",
        "پانی" to "پانی",
        "پنسل" to "پِنسِل",
        "پھول" to "پھول",
        "پہاڑ" to "پَہاڑ",
        "پہاڑوں" to "پَہاڑوں",
        "پٹری" to "پَٹری",
        "پڑھتا" to "پَڑھتا",
        "پڑھنا" to "پَڑھنا",
        "پیا" to "پِیا",
        "پیارا" to "پیارا",
        "پیاری" to "پیاری",
        "پیار" to "پیار",
        "پینا" to "پینا",
        "پیو" to "پِیو",
        "پتنگ" to "پَتَنگ",
        "تتلی" to "تِتلی",
        "تربوز" to "تَربوز",
        "تارا" to "تارا",
        "تارے" to "تارے",
        "تازہ" to "تازہ",
        "تھیلی" to "تھیلی",
        "تمھارا" to "تُمھارا",
        "تیار" to "تَیّار",
        "طوطا" to "طوطا",
        "ٹماٹر" to "ٹَماٹَر",
        "ٹوپی" to "ٹوپی",
        "ٹوکری" to "ٹوکری",
        "ٹھیلا" to "ٹھیلا",
        "ٹھنڈا" to "ٹھَنڈا",
        "ثمر" to "ثَمَر",
        "ثابت" to "ثابِت",
        "ثواب" to "ثَواب",

        // Jeem family
        "جوتا" to "جُوتا",
        "جہاز" to "جَہاز",
        "جال" to "جال",
        "جنگل" to "جَنگَل",
        "جانور" to "جانوَر",
        "جھنڈا" to "جھَنڈا",
        "جلال" to "جَلال",
        "چاند" to "چاند",
        "چڑیا" to "چِڑِیا",
        "چابی" to "چابی",
        "چمکتا" to "چَمَکتا",
        "چمکتے" to "چَمَکتے",
        "چلتا" to "چَلتا",
        "چلتی" to "چَلتی",
        "چاہیے" to "چاہیے",
        "چائے" to "چائے",
        "چوکور" to "چَوکور",
        "چھتری" to "چھَتری",
        "حلوہ" to "حَلوہ",
        "حج" to "حَج",
        "حوض" to "حوض",
        "حاصل" to "حاصِل",
        "خرگوش" to "خَرگوش",
        "خوبانی" to "خُوبانی",
        "خط" to "خَط",
        "خطرہ" to "خَطرہ",
        "خوبصورت" to "خوبصورت",

        // Daal & Ray families
        "درخت" to "دَرَخت",
        "دعا" to "دُعا",
        "دودھ" to "دودھ",
        "دھوپ" to "دھوپ",
        "دلہن" to "دُلہَن",
        "دیتی" to "دیتی",
        "دیتے" to "دیتے",
        "دکھایا" to "دِکھایا",
        "دھوئیں" to "دھوئیں",
        "دائرہ" to "دائرہ",
        "دل" to "دِل",
        "ڈبہ" to "ڈَبّہ",
        "ڈبے" to "ڈَبّے",
        "ڈول" to "ڈول",
        "ڈرم" to "ڈرَم",
        "ڈھول" to "ڈھول",
        "ذرہ" to "ذَرّہ",
        "ذہین" to "ذَہین",
        "ذائقہ" to "ذائِقہ",
        "ریل" to "ریل",
        "گاڑی" to "گاڑی",
        "رسی" to "رَسّی",
        "روٹی" to "روٹی",
        "رات" to "رات",
        "روزانہ" to "روزانہ",
        "رہتی" to "رَہتی",
        "زرافہ" to "زَرافہ",
        "زمین" to "زَمین",
        "زیور" to "زیوَر",
        "ضروری" to "ضَروری",
        "ژالہ" to "ژالہ",
        "باری" to "باری",
        "ویژن" to "ویژَن",

        // Seen, Sheen, Swaad, Toay, Ain
        "سیب" to "سیب",
        "سورج" to "سُورَج",
        "سائیکل" to "سائیکَل",
        "سب" to "سَب",
        "سفید" to "سَفید",
        "سرسبز" to "سَرسَبز",
        "سرخ" to "سُرخ",
        "ستھرا" to "سُتھرا",
        "ستارہ" to "سِتارہ",
        "سایہ" to "سایہ",
        "سلام" to "سَلام",
        "شیر" to "شیر",
        "شلجم" to "شَلجَم",
        "شہد" to "شَہَد",
        "شوق" to "شوق",
        "شربت" to "شَربَت",
        "شکل" to "شَکل",
        "صابن" to "صابُن",
        "صبح" to "صُبح",
        "صندوق" to "صَندوق",
        "صاف" to "صاف",
        "صفائی" to "صَفائی",
        "ضیافت" to "ضِیافَت",
        "ضلع" to "ضِلَع",
        "طبلہ" to "طَبلہ",
        "طیارہ" to "طَیّارہ",
        "طاقتور" to "طاقَتوَر",
        "طرح" to "طَرَح",
        "ظروف" to "ظُروف",
        "ظہر" to "ظُہر",
        "ظرف" to "ظَرف",
        "عینک" to "عَینَک",
        "عمارت" to "عِمارَت",
        "علم" to "عِلم",
        "عالم" to "عالِم",
        "عید" to "عید",
        "غبارہ" to "غُبارہ",
        "غار" to "غار",
        "غالیچہ" to "غالیچہ",
        "غسل" to "غُسل",

        // Fay, Qaaf, Kaaf, Gaaf
        "فوارہ" to "فَوّارہ",
        "فوارے" to "فَوّارے",
        "فٹبال" to "فُٹبال",
        "فوجی" to "فوجی",
        "قلم" to "قَلَم",
        "قینچی" to "قینچی",
        "قرآن" to "قُرآن",
        "کتاب" to "کِتاب",
        "کتابیں" to "کِتابیں",
        "کبوتر" to "کَبوتَر",
        "کیلا" to "کیلا",
        "کھانا" to "کھانا",
        "کھایا" to "کھایا",
        "کھاتی" to "کھاتی",
        "کھاتا" to "کھاتا",
        "کھلونا" to "کھِلونا",
        "کھلونے" to "کھِلونے",
        "کھیلتے" to "کھیلتے",
        "کھیلتی" to "کھیلتی",
        "کھلے" to "کھِلے",
        "کرتا" to "کَرتا",
        "کرتی" to "کَرتی",
        "کرنا" to "کَرنا",
        "کریں" to "کَریں",
        "کنارہ" to "کِنارہ",
        "کنارے" to "کِنارے",
        "کونا" to "کونا",
        "کونے" to "کونے",
        "گائے" to "گائے",
        "گاجر" to "گاجَر",
        "گلاب" to "گُلاب",
        "گھر" to "گھَر",
        "گھاس" to "گھاس",
        "گھڑی" to "گھَڑی",
        "گیند" to "گیند",
        "گرمی" to "گَرمی",
        "گرمیوں" to "گَرمِیوں",
        "گرم" to "گَرم",
        "گرتا" to "گِرتا",
        "گیا" to "گَیا",
        "گول" to "گول",

        // Laam, Meem, Noon, Waw, Hay, Yay
        "لیموں" to "لیموں",
        "لٹو" to "لَٹّو",
        "لکڑی" to "لَکڑی",
        "لڑکا" to "لَڑکا",
        "لال" to "لال",
        "لکھائی" to "لِکھائی",
        "لگے" to "لَگے",
        "لیے" to "لِیے",
        "لمبی" to "لَمبی",
        "مچھلی" to "مَچھلی",
        "مور" to "مور",
        "مسجد" to "مَسجِد",
        "مثلث" to "مُثَلَّث",
        "مربع" to "مُرَبَّع",
        "مستطیل" to "مُستَطیل",
        "ماں" to "ماں",
        "مانو" to "مانو",
        "منہ" to "مُوں",
        "مُنہ" to "مُوں",
        "میٹھا" to "میٹھا",
        "میٹھے" to "میٹھے",
        "میٹھی" to "میٹھی",
        "مزیدار" to "مَزیدار",
        "میرا" to "میرا",
        "میری" to "میری",
        "میرے" to "میرے",
        "مجھے" to "مُجھے",
        "مل" to "مِل",
        "میز" to "میز",
        "مانگنی" to "مانگنی",
        "نل" to "نَل",
        "ناشپاتی" to "ناشپاتی",
        "نارنجی" to "نارَنجی",
        "ننھا" to "نَنھا",
        "نکل" to "نِکَل",
        "ناچ" to "ناچ",
        "ناشتہ" to "ناشتہ",
        "نیلا" to "نیلا",
        "نیلے" to "نیلے",
        "نصف" to "نِصف",
        "نام" to "نام",
        "ورزش" to "وَرزِش",
        "ورق" to "وَرَق",
        "وقت" to "وَقت",
        "وطن" to "وَطَن",
        "پاکستان" to "پاکستان",
        "ہاتھی" to "ہاتھی",
        "ہوائی" to "ہَوائی",
        "ہرن" to "ہِرَن",
        "ہری" to "ہَری",
        "ہلال" to "ہِلال",
        "ہمارا" to "ہَمارا",
        "ہماری" to "ہَماری",
        "ہمیں" to "ہَمیں",
        "ہمیشہ" to "ہَمیشہ",
        "ہاتھ" to "ہاتھ",
        "ہوں" to "ہُوں",
        "ہوئی" to "ہُوئی",
        "یکہ" to "یَکّہ",
        "یاد" to "یاد",

        // Numbers, Colors, Days & Story Words
        "دو" to "دو",
        "تین" to "تین",
        "چار" to "چار",
        "پانچ" to "پانچ",
        "چھ" to "چھ",
        "سات" to "سات",
        "آٹھ" to "آٹھ",
        "نو" to "نَو",
        "دس" to "دَس",
        "پیلا" to "پیلا",
        "ہرا" to "ہَرا",
        "سبز" to "سَبز",
        "کالا" to "کالا",
        "گلابی" to "گُلابی",
        "جامنی" to "جامنی",
        "بھورا" to "بھورا",
        "سانپ" to "سانپ",
        "ٹھنڈ" to "ٹھَنڈ",
        "لوہا" to "لوہا",
        "کوئل" to "کوئل",
        "چین" to "چین",
        "بیر" to "بیر",
        "پودا" to "پودا",
        "پودے" to "پودے",
        "اژدہا" to "اَژدَہا",
        "استاد" to "اُستاد",
        "پڑھاتے" to "پَڑھاتے",
        "کاپی" to "کاپی",
        "خوش" to "خوش",
        "لکھتے" to "لِکھتے",
        "بارش" to "بارِش",
        "ہرے" to "ہَرے",
        "جاتے" to "جاتے",
        "سونے" to "سونے",
        "پہلے" to "پَہلے",
        "دانت" to "دانت",
        "ننھی" to "نَنھی",
        "گیت" to "گیت",
        "گاتی" to "گاتی",
        "کوا" to "کَوّا",
        "کوے" to "کَوّے",
        "پیاسا" to "پیاسا",
        "گھڑا" to "گھَڑا",
        "گھڑے" to "گھَڑے",
        "کنکر" to "کَنکَر",
        "کتا" to "کُتّا",
        "ہڈی" to "ہَڈّی",
        "کسان" to "کِسان",
        "گٹھا" to "گَٹّھا",
        "کچھوا" to "کَچھوا",
        "چوہا" to "چُوہا",
        "بلال" to "بِلال",
        "پیر" to "پیر",
        "منگل" to "مَنگَل",
        "بدھ" to "بُدھ",
        "جمعرات" to "جُمعَرات",
        "جمعہ" to "جُمعہ",
        "ہفتہ" to "ہَفتہ",
        "اتوار" to "اِتوار",
        "محنت" to "مِحنت",
        "عقل" to "عَقل",
        "مشکل" to "مُشکِل",
        "شروع" to "شُروع",
        "لالچ" to "لالَچ",
        "غرور" to "غُرور",
        "آہستہ" to "آہِستہ",
        "شکاری" to "شِکاری",
        "پھنس" to "پھَنس",
        "عزت" to "عِزَّت",
        "اتفاق" to "اِتِّفاق",
        "معاف" to "مُعاف",
        "گلاس" to "گِلاس",
        "اونٹ" to "اُونٹ",
        "اونچے" to "اُونچے",
        "اونچی" to "اُونچی",
        "خربوزہ" to "خَربوزہ",
        "کتھئی" to "کَتھَئی",
        "چمچ" to "چَمَّچ",
        "درختوں" to "دَرَختوں",
        "صراحی" to "صُراحی",
        "عقاب" to "عُقاب",
        "جھولا" to "جھُولا",
        "تھالی" to "تھالی",
        // Additional story & interactive practice words
        "کشتی" to "کَشتی",
        "ندی" to "نَدی",
        "دوڑ" to "دَوڑ",
        "جیتتا" to "جیتتا",
        "چھوڑ" to "چھوڑ",
        "چڑھ" to "چَڑھ",
        "بوڑھے" to "بُوڑھے",
        "توڑ" to "توڑ",
        "لکڑیاں" to "لَکڑِیاں",
        "آسانی" to "آسانی",
        "نیکی" to "نیکی",
        "ہوتا" to "ہوتا",
        "چوہے" to "چُوہے",
        "شاباش" to "شاباش",
        "بالکل" to "بِلکُل",
        "صحیح" to "صَحیح",
        "غلط" to "غَلَط",
        "پھر" to "پھِر",
        "کبھی" to "کَبھی",
        "ساتھ" to "ساتھ",
        "کون" to "کَون",
        "کیوں" to "کیوں",
        "کہاں" to "کَہاں",
        "کتنے" to "کِتنے",
        "بہن" to "بَہَن",
        "مرغا" to "مُرغا",
        "مرغی" to "مُرغی",
        "بکرا" to "بَکرا",
        "استانی" to "اُستانی",
        "اداس" to "اُداس",
        "سست" to "سُست",
        "اندر" to "اَندَر",
        "باہر" to "باہَر",
        "پیاز" to "پِیاز",
        "مٹر" to "مَٹَر",
        "امرود" to "اَمرود",
        "سردی" to "سَردی",
        "بہار" to "بَہار",
        "خزاں" to "خِزاں",
        "پندرہ" to "پَندرہ",
        "سترہ" to "سَترہ",
        "اٹھارہ" to "اَٹھارہ",
        "انیس" to "اُنّیس",
        // Unambiguous aerab for common AI-generated & chat words (zero collision with bundled manifest)
        "ببلی" to "بَبلی",
        "بلبل" to "بُلبُل",
        "بسی" to "بَسی",
        "بھیا" to "بھَیّا",
        "گڑیا" to "گُڑیا",
        "مٹھائی" to "مِٹھائی",
        "بندر" to "بَندَر",
        "موسم" to "مَوسَم",
        "برتن" to "بَرتَن",
        "تکیہ" to "تَکِیہ",
        "کمرہ" to "کَمرہ",
        "پتھر" to "پَتّھَر",
        "شکر" to "شُکَر",
        "نمک" to "نَمَک",
        "مکھن" to "مَکّھَن",
        "بجتا" to "بَجتا",
        "بجتی" to "بَجتی",
        "ہنستا" to "ہَنستا",
        "ہنستی" to "ہَنستی",
        "پھرتا" to "پھِرتا",
        "پھرتی" to "پھِرتی",
        "گھومتا" to "گھُومتا",
        "گھومتی" to "گھُومتی",
        "اٹھتا" to "اُٹھتا",
        "اٹھتی" to "اُٹھتی",
        "سمجھتا" to "سَمَجھتا",
        "سمجھتی" to "سَمَجھتی",
        "بتاتا" to "بَتاتا",
        "بتاتی" to "بَتاتی",
        "چمچم" to "چَمچَم",
        "بچو" to "بَچّو",
        "لوگو" to "لوگو",
        "دوستو" to "دوستو",
        "ساتھیو" to "ساتھیو",
        "بھائیو" to "بھائیو",
        "بہنو" to "بَہنو",
        // Missing short-vowel single words from joining & color decks
        "بھورا" to "بھُورا",
        "ربڑ" to "رَبَڑ",
        "حاضر" to "حاضِر",
        "مژگان" to "مِژگان",
        "مژہ" to "مِژہ",
        "نخلستان" to "نَخلِستان",
        "ٹکٹ" to "ٹِکَٹ"
    )

    private val romanWordMap: Map<String, String> = mapOf(
        "میں" to "main",
        "نے" to "nay",
        "کھانا" to "khaana",
        "کھایا" to "khaya",
        "تازہ" to "taza",
        "دودھ" to "doodh",
        "پیا" to "piya",
        "یہ" to "yeh",
        "میرا" to "mera",
        "اسکول" to "iskool",
        "کا" to "ka",
        "بستہ" to "basta",
        "ہے" to "hai",
        "پیارا" to "pyara",
        "گھر" to "ghar",
        "صبح" to "subah",
        "سورج" to "sooraj",
        "نکل" to "nikal",
        "آیا" to "aaya",
        "تتلی" to "tit-lee",
        "پھول" to "phool",
        "پر" to "par",
        "بیٹھی" to "baithi",
        "بکری" to "bak-ree",
        "ہری" to "hari",
        "گھاس" to "ghaas",
        "کھاتی" to "khaati",
        "پانی" to "paani",
        "ہمیشہ" to "hamesha",
        "صاف" to "saaf",
        "پینا" to "peena",
        "چاہیے" to "chahiye",
        "روزانہ" to "rozana",
        "کتاب" to "ki-taab",
        "پڑھتا" to "parhta",
        "ہوں" to "hoon",
        "امی" to "ammi",
        "جان" to "jaan",
        "مجھے" to "mujhe",
        "پیار" to "pyaar",
        "کیا" to "kiya",
        "کِیا" to "kiya",
        "ہم" to "hum",
        "سب" to "sab",
        "مل" to "mil",
        "کر" to "kar",
        "کھیلتے" to "kheltay",
        "ہیں" to "hain",
        "سچ" to "sach",
        "بولنا" to "bolna",
        "وطن" to "watan",
        "پاکستان" to "Pakistan",
        "بڑوں" to "baron",
        "کو" to "ko",
        "سلام" to "salam",
        "کرنا" to "karna",
        "نیلا" to "neela",
        "قلم" to "qalam",
        "باغ" to "baagh",
        "سرخ" to "surkh",
        "کھلے" to "khilay",
        "درخت" to "da-rakht",
        "ایک" to "aik",
        "طوطا" to "tota",
        "بیٹھا" to "baitha",
        "بلی" to "bil-li",
        "مچھلی" to "machhli",
        "شوق" to "shouq",
        "سے" to "say",
        "رات" to "raat",
        "آسمان" to "aasman",
        "چاند" to "chahnd",
        "چمکتا" to "chamakta",
        "میز" to "mez",
        "بہت" to "bohat",
        "اچھی" to "achi",
        "کتابیں" to "kitaabein",
        "گرمی" to "garmi",
        "ٹھنڈا" to "thanda",
        "پیو" to "piyo",
        "ہماری" to "hamari",
        "نام" to "naam",
        "مانو" to "Maano",
        "منہ" to "moonh",
        "مُنہ" to "moonh",
        "صفائی" to "safai",
        "نصف" to "nisf",
        "ایمان" to "iman",
        "اٹھ" to "uth",
        "دعا" to "dua",
        "مانگنی" to "mangni",
        "آم" to "aam",
        "انار" to "uh-naar",
        "ستھرا" to "suthra",
        "استاد" to "ustaad",
        "ہمیں" to "hamein",
        "پڑھاتے" to "parhatay",
        "کاپی" to "kaapi",
        "خوش" to "khush",
        "خط" to "khat",
        "لکھتے" to "likhtay",
        "بارش" to "baarish",
        "پودے" to "pauday",
        "ہرے" to "haray",
        "ہو" to "ho",
        "جاتے" to "jaatay",
        "سونے" to "sonay",
        "پہلے" to "pehle",
        "دانت" to "dahnt",
        "پانچ" to "pahnch",
        "ننھی" to "nanhi",
        "چڑیا" to "chiriya",
        "گیت" to "geet",
        "گاتی" to "gaati",
        "گائے" to "gaaye",
        "تارا" to "taara",
        "سانپ" to "sahmp",
        "ٹھنڈ" to "thand",
        "ربڑ" to "rabar",
        "ورزش" to "warzish",
        "آلو" to "aaloo",
        "دائرہ" to "daa-ira",
        "مثلث" to "mu-sal-las",
        "مربع" to "mu-rab-ba",
        "مستطیل" to "mus-ta-teel",
        "بیضوی" to "bai-za-wi",
        "ستارہ" to "si-taa-ra",
        "ہلال" to "hi-laal",
        "دل" to "dil",
        "سیب" to "saib",
        "ستارے" to "sitaaray",
        "تتلیاں" to "titliyaan",
        "غبارے" to "ghubaaray",
        "اسٹرابیری" to "strawberry",
        "چوزے" to "choozay",
        "پیاز" to "piyaaz",
        "مٹر" to "matar",
        "ٹماٹر" to "tamaatar",
        "گاجر" to "gaajar",
        "پالک" to "paalak",
        "کھیرا" to "kheera",
        "گوبھی" to "gobhi",
        "کیلا" to "kela",
        "مالٹا" to "malta",
        "انگور" to "angoor",
        "تربوز" to "tarbooz",
        "امرود" to "amrood",
        "آنکھ" to "aankh",
        "کان" to "kaan",
        "ناک" to "naak",
        "ہاتھ" to "haath",
        "پاؤں" to "paon",
        "سر" to "sar",
        "گھوڑا" to "ghora",
        "شیر" to "shair",
        "شیرنی" to "shairni",
        "ہاتھی" to "haathi",
        "مور" to "mor",
        "کبوتر" to "kabootar",
        "سردی" to "sardi",
        "بہار" to "bahaar",
        "خزاں" to "khizaan",
        "ریچھ" to "reechh",
        "سیٹی" to "seeti",
        "کیل" to "keel",
        "ہونٹ" to "hont",
        "اسٹرابیریز" to "strawberries"
    )

    // Match Urdu/Arabic word tokens only (exclude punctuation like ، \u060C, ؛ \u061B, ؟ \u061F, ۔ \u06D4)
    private val wordRegex = Regex("[\\u0620-\\u065F\\u066E-\\u06D3\\u06D5-\\u06FF\\u0750-\\u077F]+")

    // Display-safe orthography overrides where TTS uses a phonetic respelling (e.g., منہ -> مُوں).
    private val displayAerabOverrides: Map<String, String> = mapOf(
        "منہ" to "مُنہ",
        "مُنہ" to "مُنہ",
        "مُوں" to "مُنہ",
        "بادل" to "بادَل",
        "بادلوں" to "بادَلوں",
        "چڑیا" to "چِڑِیا",
        "اسکول" to "اِسکول",
        "درخت" to "دَرَخت",
        "درختوں" to "دَرَختوں",
        "مثلث" to "مُثَلَّث",
        "مربع" to "مُرَبَّع",
        "مستطیل" to "مُستَطیل",
        "بیضوی" to "بَیضَوی",
        "ستارہ" to "سِتارہ",
        "ہلال" to "ہِلال",
        "دل" to "دِل",
        "برف" to "بَرف",
        "پھل" to "پھَل",
        "سبزی" to "سَبزی",
        "قمیص" to "قَمیص",
        "مزدور" to "مَزدور",
        "تعمیر" to "تَعمیر",
        "مشرق" to "مَشرِق",
        "شمع" to "شَمع",
        "فصل" to "فَصل",
        "مثال" to "مِثال",
        "بحث" to "بَحث",
        "محل" to "مَحَل",
        "سفر" to "سَفَر",
        "نظم" to "نَظم",
        "حفظ" to "حِفظ",
        "شغل" to "شُغل",
        "کاغذ" to "کاغَذ",
        "مذہب" to "مَذہَب",
        "سچ" to "سَچ",
        "بس" to "بَس",
        // Added KG/Grade 1 syllabus vocabulary
        "کتابیں" to "کِتابیں",
        "دروازہ" to "دَروازہ",
        "دروازے" to "دَروازے",
        "مرغا" to "مُرغا",
        "مرغی" to "مُرغی",
        "بکرا" to "بَکرا",
        "بکری" to "بَکری",
        "استاد" to "اُستاد",
        "استانی" to "اُستانی",
        "لڑکا" to "لَڑکا",
        "لڑکی" to "لَڑکی",
        "بہن" to "بَہَن",
        "خوش" to "خوش",
        "اداس" to "اُداس",
        "سست" to "سُست",
        "اندر" to "اَندَر",
        "باہر" to "باہَر",
        "پیاز" to "پِیاز",
        "امرود" to "اَمرود",
        "کبوتر" to "کَبوتَر",
        "گرمی" to "گَرمی",
        "سردی" to "سَردی",
        "بہار" to "بَہار",
        "خزاں" to "خِزاں",
        "پندرہ" to "پَندرہ",
        "سترہ" to "سَترہ",
        "اٹھارہ" to "اَٹھارہ",
        "انیس" to "اُنّیس",
        "ہلکا" to "ہَلکا",
        "گرم" to "گَرم",
        "پرانا" to "پُرانا",
        "نیا" to "نَیا",
        "برا" to "بُرا",
        "مٹر" to "مَٹَر",
        "سر" to "سَر",
        "ابا" to "اَبّا",
        "امی" to "اَمّی",
        "پر" to "پَر",
        "کر" to "کَر",
        "دن" to "دِن",
        "بھی" to "بھی",
        "کمزور" to "کَمزور",
        "سمجھیں" to "سَمجھیں",
        "بدلہ" to "بَدلہ",
        "برکت" to "بَرکَت",
        "انعام" to "اِنعام",
        "سچائی" to "سَچائی",
        "سبق" to "سَبَق",
        "آموز" to "آموز",
        "قناعت" to "قَناعَت",
        "لگاتار" to "لَگاتار",
        "پہنچا" to "پَہُنچا",
        "عکس" to "عَکس",
        "بھونکنا" to "بھونکنا",
        "حصے" to "حِصّے",
        "رہنا" to "رَہنا",
        "باندھ" to "باندھ",
        "طاقت" to "طاقَت",
        "بڑی" to "بَڑی",
        "آپس" to "آپَس",
        "لڑتے" to "لَڑتے",
        "الگ" to "اَلَگ",
        "کھیلنے" to "کھیلنے",
        "پکڑا" to "پَکڑا",
        "مگر" to "مَگَر",
        "آزاد" to "آزاد",
        "کتر" to "کُتَر",
        "جھوٹ" to "جھوٹ",
        "بولا" to "بولا",
        "بتا" to "بَتا",
        "سُن" to "سُن",
        "سن" to "سُن",
        "انہوں" to "اُنہوں",
        "اسے" to "اُسے",
        "بخیر" to "بَخیر",
        "حافظ" to "حافِظ",
        "شکریہ" to "شُکرِیہ",
        "استقبال" to "اِستِقبال",
        "محبت" to "مُحَبَّت",
        "اخلاق" to "اَخلاق",
        "والدین" to "والِدَین",
        "اساتذہ" to "اَساتِذہ",
        "طالب" to "طالِب",
        "سادہ" to "سادہ",
        "حروف" to "حُروف",
        "علت" to "عِلَّت",
        "حرکات" to "حَرَکات",
        "نصاب" to "نِصاب",
        "بوتل" to "بوتَل",
        "دیوار" to "دِیوار",
        "چوزہ" to "چُوزہ",
        "چینی" to "چِینی",
        "ہوا" to "ہوا",
        "ملا" to "مِلا",
        "لیا" to "لِیا",
        "دیا" to "دِیا",
        "گئی" to "گَئی",
        "گر" to "گِر",
        "کھلا" to "کھُلا",
        "پڑھا" to "پَڑھا",
        "پڑھی" to "پَڑھی",
        "بچوں" to "بَچّوں",
        "بچو" to "بَچّو",
        "بہنو" to "بَہنو",
        "کتابوں" to "کِتابوں",
        "شرارتی" to "شَرارَتی",
        "نہیں" to "نَہیں",
        "بھورا" to "بھُورا",
        "ربڑ" to "رَبَڑ",
        "خطرہ" to "خَطرہ",
        "حاضر" to "حاضِر",
        "مژگان" to "مِژگان",
        "مژہ" to "مِژہ",
        "نخلستان" to "نَخلِستان",
        "ٹکٹ" to "ٹِکَٹ"
    )

    // Universal TTS-only phonetic overrides (applied in all contexts, never shown on screen).
    private val ttsOnlyOverrides: Map<String, String> = mapOf(
        "منہ" to "مُوں",
        "مُنہ" to "مُوں",
        "مُوں" to "مُوں",
        "اللہ" to "اَللّٰہ",
        // Prevent Arabic emphatic-d pronunciation ("hawd", "dila") on Urdu ض words
        "حوض" to "حَوز",
        "ضلع" to "زِلَع",
        "ضِلَع" to "زِلَع",
        // Prevent "sheerni" misread on lioness
        "شیرنی" to "شَیرنی"
    )

    // Applied ONLY in short utterances (<= 2 words, e.g., letter/word/joining/pair cards) where
    // Gemini TTS lacks sentence context and otherwise guesses Persian/Arabic -ee- (sheer, seep, theez, meez).
    // Full sentences keep natural orthography so words like کیلا/کیلے, ریل, کھیل, and sentence context stay pure.
    private val shortPhraseTtsOverrides: Map<String, String> = mapOf(
        "سیب" to "سَیب",
        "شیر" to "شَیر",
        "تیز" to "تَیز",
        "میز" to "مَیز",
        "تیغ" to "تَیغ"
    )

    // Applied ONLY when spoken as a completely isolated single word (wordCount == 1) where bare
    // Arabic-script tokens were verified to be misread as -ee- or -oo- (beer, deer, jeeb, neek, safeed, phooda).
    private val singleWordTtsOverrides: Map<String, String> = mapOf(
        "سفید" to "سَفَید",
        "سَفید" to "سَفَید",
        "بیر" to "بَیر",
        "دیر" to "دَیر",
        "جیب" to "جَیب",
        "ریت" to "رَیت",
        "نیک" to "نَیک",
        "تیل" to "تَیل",
        "پودا" to "پَودا"
    )

    private val vocativeTargets = mapOf(
        "بچوں" to "بچو",
        "بَچّوں" to "بَچّو",
        "لوگوں" to "لوگو",
        "لُوگوں" to "لُوگو",
        "دوستوں" to "دوستو",
        "ساتھیوں" to "ساتھیو",
        "بھائیوں" to "بھائیو",
        "بہنوں" to "بہنو",
        "بَہنوں" to "بَہنو"
    )
    private val vocativeWordRegex = Regex(
        "(?<![\\p{L}\\p{M}])(?:بَچّوں|بچوں|لُوگوں|لوگوں|دوستوں|ساتھیوں|بھائیوں|بَہنوں|بہنوں)(?![\\p{L}\\p{M}])"
    )
    private val obliqueFollowerRegex = Regex(
        "^[ \\t]*(?:کا|کی|کے|کو|سے|میں|پر|پَر|نے|تک|تَک|اور|اَور|یا|والا|والے|والی|سمیت|بغیر)(?=$|[\\s،۔!؟,.])"
    )
    private val vocativePunctRegex = Regex("^[ \\t]*[,،!]")
    private val vocativeCueRegex = Regex(
        "(?:^|[\\s،۔!؟])(?:پیارے|ننھے|نَنھے|عزیز|میرے|اے|ارے|او|ہیلو|سلام|شاباش|آداب|اچھے)[ \\t]*$"
    )
    private val clauseStartRegex = Regex("(?:^|[۔!؟،\\n])[ \\t]*$")
    private val vocativeContinuationRegex = Regex(
        "^[ \\t]+(?:آپ|تم|آؤ|آئیں|سنو|سنیں|چلو|چلیں|دیکھو|دیکھیں|بولو|بولیں|پڑھو|پڑھیں|لکھو|لکھیں|آج|کیا|کیسے|شاباش|السلام)(?=$|[\\s،۔!؟,.])"
    )

    /**
     * Converts erroneously nasalized Urdu plural vocatives (e.g., "بچوں!" / "پیارے لوگوں،")
     * into authentic vocative forms ("بچو!" / "پیارے لوگو،"), while leaving true oblique plurals
     * followed by postpositions or conjunctions ("بچوں کے لیے", "لوگوں نے") untouched.
     */
    fun normalizeVocatives(input: String): String {
        if (input.isBlank()) return input
        return vocativeWordRegex.replace(input) { match ->
            val word = match.value
            val replacement = vocativeTargets[word] ?: return@replace word
            val before = input.substring(0, match.range.first)
            val after = input.substring(match.range.last + 1)
            if (obliqueFollowerRegex.containsMatchIn(after)) {
                return@replace word
            }
            val isDirectVocative = vocativePunctRegex.containsMatchIn(after) ||
                vocativeCueRegex.containsMatchIn(before) ||
                (clauseStartRegex.containsMatchIn(before) && vocativeContinuationRegex.containsMatchIn(after))
            if (isDirectVocative) replacement else word
        }
    }

    /**
     * Normalizes Urdu words for speech synthesis: strips stray Arabic sukun (\u0652) that breaks
     * consonant clusters and removes zero-width joiners (\u200D) so isolated forms read naturally.
     */
    fun vocalizeForTts(input: String): String {
        val cleaned = normalizeVocatives(
            input
                .replace("\u0652", "")
                .replace("\u200D", "")
                .replace("\u2066", "")
                .replace("\u2069", "")
                .replace('\u0643', '\u06A9') // Arabic Kaf -> Urdu Kaf
                .replace('\u064A', '\u06CC') // Arabic Yeh -> Urdu Choti Yay
                .replace(Regex("[«»•—–_←→|]"), " ")
                .replace(Regex("\\s+"), " ")
        )
        val wordCount = wordRegex.findAll(cleaned).count()
        return wordRegex.replace(cleaned) { match ->
            val word = match.value
            val before = cleaned.substring(0, match.range.first)
            val after = cleaned.substring(match.range.last + 1)
            when {
                word == "نو" && before.trimEnd().endsWith("واؤ") -> "نو"
                word == "ہوا" -> resolveContextualHawa(before, after, useHuaFallback = false)
                word == "کیا" -> resolveContextualKiya(before)
                else -> ttsOnlyOverrides[word]
                    ?: (if (wordCount <= 2) shortPhraseTtsOverrides[word] else null)
                    ?: (if (wordCount == 1) singleWordTtsOverrides[word] else null)
                    ?: vocalizedWordMap[word]
                    ?: displayAerabOverrides[word]
                    ?: word
            }
        }.trim()
    }

    private fun resolveContextualKiya(before: String): String {
        val prevWord = before.trimEnd()
            .substringAfterLast(' ')
            .trimEnd('۔', '،', '؟', '!', '.', ',')
        return if (prevWord in setOf("پیار", "شُروع", "شروع", "آزاد")) "کِیا" else "کیا"
    }

    private fun resolveContextualHawa(before: String, after: String, useHuaFallback: Boolean): String {
        val prevWord = before.trimEnd().substringAfterLast(' ')
        val nextWord = after.trimStart().trimStart('،', '۔', '!', '؟').substringBefore(' ')
        val isWindContext = nextWord in setOf("میں", "چل", "چلی", "چلتی", "چلتا", "کی", "کا", "سے", "تھی", "بہہ") ||
            prevWord in setOf("تازہ", "ٹھنڈی", "گَرم", "گرم", "تیز", "صُبح", "صبح")
        return when {
            isWindContext -> "ہَوا"
            useHuaFallback -> "ہوا"
            else -> "ہوا"
        }
    }

    /**
     * Returns authentic Urdu text with helpful diacritics (zabar, zer, pesh, tashdeed) for young
     * learners when Aerab mode is enabled. Never applies TTS-only phonetic respellings like مُوں.
     */
    fun displayWithAerab(input: String, showAerab: Boolean): String {
        if (!showAerab || input.isEmpty()) return input
        return wordRegex.replace(input) { match ->
            val word = match.value
            val before = input.substring(0, match.range.first)
            val after = input.substring(match.range.last + 1)
            if (word == "منہ" || word == "مُنہ" || word == "مُوں") {
                "مُنہ"
            } else if (word == "اللہ") {
                "اللہ"
            } else if (word == "نو" && before.trimEnd().endsWith("واؤ")) {
                "نو"
            } else if (word == "ہوا") {
                resolveContextualHawa(before, after, useHuaFallback = true)
            } else if (containsAerab(word)) {
                word
            } else {
                displayAerabOverrides[word] ?: vocalizedWordMap[word] ?: word
            }
        }
    }

    private fun containsAerab(word: String): Boolean {
        for (ch in word) {
            if (ch == '\u064E' || ch == '\u064F' || ch == '\u0650' || ch == '\u0651' || ch == '\u0670') {
                return true
            }
        }
        return false
    }

    /**
     * Strips trailing Urdu full stop (۔) / comma (،) and looks up Roman phonetic pronunciation
     * for single Urdu words when falling back to an English TTS engine.
     */
    fun romanFallbackForWord(wordUrdu: String): String {
        val cleaned = wordUrdu.trim().trimEnd('۔', '،', '؟', '!')
        return romanWordMap[cleaned] ?: cleaned
    }
}
