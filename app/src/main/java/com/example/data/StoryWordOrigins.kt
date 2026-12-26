package com.example.data

/**
 * Simple, accurate, kid-friendly word descriptions and etymologies ("Word Story / لفظ کی کہانی")
 * designed for a curious 6-year-old learning both English and Urdu vocabulary.
 */
data class WordMiniGuide(
    val meaningEnglish: String,
    val meaningUrdu: String,
    val originEnglish: String,
    val originUrdu: String
)

object StoryWordOrigins {

    private val byVocabId: Map<String, WordMiniGuide> = mapOf(
        // The Thirsty Crow
        "crow_v1" to WordMiniGuide(
            "A smart black bird that says 'caw caw'!",
            "ایک ہوشیار سیاہ پرندہ جو 'کائیں کائیں' کرتا ہے!",
            "The English word 'crow' copies the bird's calling sound, just like 'kawwa' in Urdu!",
            "انگریزی لفظ 'Crow' اور اُردو 'کوا' دونوں اس پرندے کی آواز کی نقل سے بنے ہیں۔"
        ),
        "crow_v2" to WordMiniGuide(
            "Wanting a cool drink of water.",
            "جب پیاس لگے اور پانی پینے کا دل چاہے۔",
            "Old English 'thirst' means feeling dry. Urdu 'pyasa' comes from an old word meaning 'to drink'.",
            "اُردو کا لفظ 'پیاسا' قدیم لفظ 'پینے' سے جڑا ہے، یعنی پانی کی طلب ہونا۔"
        ),
        "crow_v3" to WordMiniGuide(
            "A round clay jar that keeps water cool.",
            "مٹی کا گول برتن جو پانی کو ٹھنڈا رکھتا ہے۔",
            "'Ghara' is a traditional South Asian clay pot shaped to hold fresh drinking water.",
            "'گھڑا' مٹی سے بنا روایتی برتن ہے جو قدرتی طور پر پانی کو ٹھنڈا رکھتا ہے۔"
        ),
        "crow_v4" to WordMiniGuide(
            "The clear liquid we drink to stay alive and fresh.",
            "صاف شفاف سیال جو پینے اور پودوں کے لیے ضروری ہے۔",
            "Urdu 'paani' comes from an ancient word for 'drink'. English 'water' comes from old words meaning 'wet'.",
            "اُردو 'پانی' پینے کے پرانے لفظ سے آیا ہے اور انگریزی 'Water' کا مطلب 'گیلا' سے جڑا ہے۔"
        ),
        "crow_v5" to WordMiniGuide(
            "A very small smooth stone.",
            "چھوٹا سا گول پتھر جو زمین یا دریا کے کنارے ملتا ہے۔",
            "Urdu 'kankar' sounds like small stones rattling together. 'Pebble' meant a small rounded river stone.",
            "'کنکر' کی آواز چھوٹے پتھروں کی کھنکھناہٹ جیسی لگتی ہے۔"
        ),

        // The Greedy Dog
        "dog_v1" to WordMiniGuide(
            "A friendly, loyal four-legged animal.",
            "چار پاؤں والا ایک وفادار اور مانوس جانور۔",
            "'Kutta' is a native South Asian word; English 'dog' was first used hundreds of years ago for a pet companion.",
            "اُردو میں 'کتا' وفاداری کی علامت سمجھا جاتا ہے اور صدیوں سے استعمال ہوتا ہے۔"
        ),
        "dog_v2" to WordMiniGuide(
            "The strong hard white part inside our body.",
            "ہمارے جسم کے اندر کا مضبوط حصہ جو سہارا دیتا ہے۔",
            "English 'bone' comes from very old words meaning 'leg' or 'strong stick inside'.",
            "'ہڈی' جسم کو مضبوط رکھتی ہے۔ یہ لفظ قدیم زبان سے اُردو میں آیا ہے۔"
        ),
        "dog_v3" to WordMiniGuide(
            "A road built over water so we can walk across safely.",
            "پانی کے اوپر بنا ہوا راستہ جس کے ذریعے دوسری طرف جایا جا سکے۔",
            "Urdu 'pul' comes from Persian 'pul', meaning an arch or pathway over a stream.",
            "اُردو لفظ 'پل' فارسی زبان سے آیا ہے جس کا مطلب ندی کے اوپر کا راستہ ہے۔"
        ),
        "dog_v4" to WordMiniGuide(
            "A flowing stream of fresh water.",
            "بہتے ہوئے صاف پانی کی چھوٹی نہر یا دھارا۔",
            "Urdu 'nadi' means 'flowing water'. English 'river' comes from an old word meaning 'bank or shore'.",
            "اُردو 'ندی' کا مطلب ہے بہتا ہوا پانی۔"
        ),
        "dog_v5" to WordMiniGuide(
            "What you see when you look in a mirror or still water.",
            "آئینے یا صاف پانی میں نظر آنے والی تصویر۔",
            "Urdu 'aks' comes from Arabic and means a picture reflected back like light in a mirror.",
            "اُردو لفظ 'عکس' عربی زبان سے آیا ہے، یعنی روشنی کا لوٹ کر تصویر بننا۔"
        ),

        // Unity is Strength
        "unity_v1" to WordMiniGuide(
            "A hard-working person who grows food and crops.",
            "محنتی انسان جو کھیتوں میں اناج اور سبزیاں اگاتا ہے۔",
            "English 'farmer' comes from an old word meaning 'someone who cares for a field'.",
            "اُردو 'کسان' کھیتوں میں کاشت اور محنت کرنے والے کو کہتے ہیں۔"
        ),
        "unity_v2" to WordMiniGuide(
            "A thin piece of wood from a tree.",
            "درخت کی پتلی ٹہنی یا لکڑی کا ٹکڑا۔",
            "English 'stick' comes from an old word meaning 'to stay fixed or poke'.",
            "'لکڑی' درخت سے ملتی ہے اور چیزیں بنانے کے کام آتی ہے۔"
        ),
        "unity_v3" to WordMiniGuide(
            "Many things tied tightly together in one group.",
            "بہت سی چیزوں کو ایک ساتھ باندھ دینا۔",
            "English 'bundle' comes from an old word meaning 'to bind together'.",
            "'گٹھا' یعنی کئی لکڑیوں یا چیزوں کو رسی سے ایک ساتھ باندھنا۔"
        ),
        "unity_v4" to WordMiniGuide(
            "Standing together happily as one team.",
            "سب کا آپس میں مل جل کر اور پیار سے رہنا۔",
            "Urdu 'ittifaq' comes from Arabic meaning 'agreeing together'. English 'unity' comes from 'unus', meaning 'ONE'!",
            "اُردو لفظ 'اتفاق' عربی زبان سے آیا ہے، جس کا مطلب سب کا ایک بات پر متفق ہونا ہے۔ انگریزی 'Unity' کا مطلب بھی 'ایک ہونا' ہے!"
        ),
        "unity_v5" to WordMiniGuide(
            "Being strong and able to lift or do big things.",
            "مضبوطی اور ہمت جس سے بڑے کام آسان ہوں۔",
            "Urdu 'taaqat' comes from Arabic meaning 'power to do something well'.",
            "'طاقت' عربی زبان سے آیا ہے جس کا مطلب کام کرنے کی قوت اور ہمت ہے۔"
        ),

        // Tortoise and Hare
        "race_v1" to WordMiniGuide(
            "A gentle animal that carries a hard shell home on its back.",
            "ایک پیارا جانور جس کی پیٹھ پر سخت خول ہوتا ہے۔",
            "Urdu 'kachhuwa' is from an old word meaning 'one with a shell'. English 'tortoise' comes from a word meaning 'twisted shell'.",
            "'کچھوا' کی پیٹھ کا خول اسے خطرے سے بچاتا ہے۔ انگریزی 'Tortoise' بھی اس کے خول سے جڑا لفظ ہے۔"
        ),
        "race_v2" to WordMiniGuide(
            "A fast long-eared rabbit-like runner.",
            "لمبے کانوں والا تیز دوڑنے والا جانور۔",
            "Urdu 'khargosh' comes from Persian: 'khar' (big) + 'gosh' (ear) = big ears!",
            "دلچسپ بات! 'خرگوش' فارسی کے دو لفظوں 'خر' (بڑا) اور 'گوش' (کان) سے بنا ہے، یعنی بڑے کانوں والا!"
        ),
        "race_v3" to WordMiniGuide(
            "A fun game to see who reaches the finish line first.",
            "یہ دیکھنے کا کھیل کہ کون پہلے منزل تک پہنچتا ہے۔",
            "English 'race' comes from an old Norse word meaning 'running quickly'.",
            "'دوڑ' کا مطلب تیز بھاگنا اور مقابلہ کرنا ہے۔"
        ),
        "race_v4" to WordMiniGuide(
            "A tall plant with a trunk, branches, and leaves.",
            "مضبوط تنے، شاخوں اور ہرے پتوں والا بڑا پودا۔",
            "Urdu 'darakht' comes from Persian meaning 'standing tall and rooted'.",
            "اُردو لفظ 'درخت' فارسی سے آیا ہے جس کا مطلب مضبوط کھڑا پودا ہے۔"
        ),
        "race_v5" to WordMiniGuide(
            "Finishing first or succeeding after trying hard.",
            "کوشش اور محنت کے بعد کامیاب ہو جانا۔",
            "English 'win' comes from an old word meaning 'to work hard and succeed'.",
            "'جیت' محنت اور ہمت سے ملنے والی کامیابی کو کہتے ہیں۔"
        ),

        // Lion and Mouse
        "lion_v1" to WordMiniGuide(
            "A big, brave wild cat often called the king of the forest.",
            "جنگل کا بڑا اور بہادر جانور جسے جنگل کا بادشاہ کہتے ہیں۔",
            "Urdu 'sher' comes from Persian! English 'lion' comes from ancient Greek 'leon'.",
            "اُردو لفظ 'شیر' فارسی سے آیا ہے اور انگریزی 'Lion' پرانی یونانی زبان سے۔"
        ),
        "lion_v2" to WordMiniGuide(
            "A very tiny furry animal with a long tail.",
            "چھوٹا سا جانور جس کی لمبی دم ہوتی ہے۔",
            "English 'mouse' is one of the oldest words in English! It even sounds tiny and quick.",
            "'چوہا' اُردو کا پرانا لفظ ہے جو اس چھوٹے اور پھرتیلے جانور کے لیے استعمال ہوتا ہے۔"
        ),
        "lion_v3" to WordMiniGuide(
            "A wide land full of trees, plants, and wild animals.",
            "ایسی جگہ جہاں بہت سے درخت اور جانور رہتے ہیں۔",
            "Did you know? English actually borrowed the word 'jungle' from Urdu/South Asian 'jangal'!",
            "حیران کن بات! انگریزی لفظ 'Jungle' اصل میں ہمارے اُردو لفظ 'جنگل' سے ہی لیا گیا ہے!"
        ),
        "lion_v4" to WordMiniGuide(
            "Ropes or strings woven together with holes to catch things.",
            "ڈوریوں کا بنا ہوا جال جو چیزوں کو روکنے کے لیے ہوتا ہے۔",
            "Urdu 'jaal' means a woven web or pattern, just like a spider's web!",
            "'جال' کا مطلب ڈوریوں یا دھاگوں کی بناوٹ ہے۔ مکڑی کے گھر کو بھی جالا کہتے ہیں۔"
        ),
        "lion_v5" to WordMiniGuide(
            "Letting go of anger when someone says sorry.",
            "کسی کی غلطی بھلا دینا اور غصہ چھوڑ دینا۔",
            "Urdu 'maaf' comes from Arabic meaning 'to erase a mistake kindly'.",
            "اُردو لفظ 'معاف' عربی سے آیا ہے جس کا مطلب کسی کی غلطی کو پیار سے مٹا دینا ہے۔"
        ),

        // Truthful Boy
        "truth_v1" to WordMiniGuide(
            "Saying only what really happened.",
            "ہمیشہ وہی بات کہنا جو بالکل درست اور سچی ہو۔",
            "English 'truth' shares the same root as 'tree' — strong, steady, and upright!",
            "'سچ' ایک مضبوط درخت کی طرح ہوتا ہے جو کبھی نہیں جھکتا۔"
        ),
        "truth_v2" to WordMiniGuide(
            "A clear cup we use for drinking water or milk.",
            "پانی یا دودھ پینے کا صاف برتن۔",
            "Both English and Urdu use 'glass' / 'گلاس' — originally named after shiny clear glass material!",
            "انگریزی اور اُردو دونوں میں 'گلاس' لفظ ایک ہی اصل سے استعمال ہوتا ہے!"
        ),
        "truth_v3" to WordMiniGuide(
            "The cozy place where your family lives.",
            "وہ پیاری جگہ جہاں ہم اپنے امی ابو اور خاندان کے ساتھ رہتے ہیں۔",
            "Urdu 'ghar' is a warm old South Asian word meaning 'place of shelter and family'.",
            "'گھر' کا مطلب وہ محفوظ جگہ جہاں پورا خاندان پیار سے رہتا ہے۔"
        ),
        "truth_v4" to WordMiniGuide(
            "Feeling bright, smiling, and glad in your heart.",
            "دل میں خوشی اور مسکراہٹ محسوس کرنا۔",
            "Urdu 'khush' comes from Persian meaning 'sweet, pleasant, and cheerful'.",
            "اُردو لفظ 'خوش' فارسی سے آیا ہے جس کا مطلب اچھا، پیارا اور شادمان ہونا ہے۔"
        ),
        "truth_v5" to WordMiniGuide(
            "Warm caring feelings we have for family and friends.",
            "امی ابو، دوستوں اور سب سے محبت اور اپنائیت رکھنا۔",
            "Urdu 'pyaar' means tender affection and caring deeply for someone.",
            "'پیار' دل کی اس خوبصورت کیفیت کا نام ہے جس میں ہم دوسروں کی خوشی چاہتے ہیں۔"
        ),

        // Islamic: Bismillah
        "bis_v1" to WordMiniGuide(
            "A special growing gift and goodness from Allah.",
            "اللہ کی طرف سے ملنے والی ایسی خیر جو بڑھتی رہتی ہے۔",
            "Urdu 'barakah/barkat' comes from Arabic, meaning steady good growth — like rain helping a garden bloom!",
            "'برکت' عربی لفظ ہے جس کا مطلب خیر و بھلائی کا ہمیشہ بڑھتے رہنا ہے۔"
        ),
        "bis_v2" to WordMiniGuide(
            "The yummy meals Allah gives us to stay strong.",
            "مزیدار رزق جو ہمیں طاقت اور صحت دیتا ہے۔",
            "In Urdu, 'khaana' means both the food on your plate and the action of eating!",
            "اُردو میں 'کھانا' غذا کے لیے بھی بولا جاتا ہے اور کھانے کے عمل کے لیے بھی۔"
        ),
        "bis_v3" to WordMiniGuide(
            "Learning new words, stories, and helpful skills.",
            "نئی باتیں، حروف، کہانیاں اور اچھا علم سیکھنا۔",
            "Urdu 'parhai' comes from 'parhna', meaning to read aloud and learn!",
            "'پڑھائی' لفظ 'پڑھنے' سے بنا ہے، یعنی کتابوں سے علم حاصل کرنا۔"
        ),
        "bis_v4" to WordMiniGuide(
            "What someone or something is called.",
            "کسی انسان، چیز یا جگہ کی پہچان۔",
            "Fun fact! English 'name' and Urdu 'naam' sound almost alike because they share very ancient roots!",
            "دلچسپ بات! اُردو لفظ 'نام' اور انگریزی 'Name' بہت قدیم رشتے کی وجہ سے ملتے جلتے ہیں۔"
        ),
        "bis_v5" to WordMiniGuide(
            "Saying thank you to Allah from your heart.",
            "اللہ کی نعمتوں کو یاد کر کے دل سے شکریہ ادا کرنا۔",
            "Urdu 'shukr' comes from Arabic meaning 'appreciating a kindness with joy'.",
            "'شکر' عربی زبان کا لفظ ہے، یعنی کسی نعمت کی قدر اور تعریف کرنا۔"
        ),

        // Islamic: Kindness to Dog
        "kind_v1" to WordMiniGuide(
            "A person going on a journey from one place to another.",
            "وہ انسان جو ایک جگہ سے دوسری جگہ سفر کر رہا ہو۔",
            "Urdu 'musafir' comes from Arabic 'safar' (journey) — someone on a trip!",
            "اُردو 'مسافر' عربی لفظ 'سفر' سے بنا ہے، یعنی سفر کرنے والا۔"
        ),
        "kind_v2" to WordMiniGuide(
            "Being gentle, soft, and caring toward someone who needs help.",
            "کسی کمزور یا پریشان جاندار کے لیے دل میں نرمی اور پیار۔",
            "Urdu 'rehm' comes from Arabic and shares a root with 'rahmah' — tender love and mercy.",
            "'رحم' عربی زبان کا پیارا لفظ ہے جو نرمی، محبت اور ہمدردی کے معنی دیتا ہے۔"
        ),
        "kind_v3" to WordMiniGuide(
            "A deep hole in the ground where clean water is drawn up.",
            "زمین میں گہرا گڑھا جہاں سے صاف پانی نکالا جاتا ہے۔",
            "English 'well' comes from an old word meaning 'spring or bubbling water'.",
            "'کنواں' قدیم زمانے سے پینے کے صاف پانی کا اہم ذریعہ رہا ہے۔"
        ),
        "kind_v4" to WordMiniGuide(
            "A good, helpful deed done to make someone smile.",
            "کوئی بھی اچھا کام جو کسی کی مدد یا خوشی کے لیے ہو۔",
            "Urdu 'neki' comes from Persian 'nek', meaning 'good, pure, and kind'!",
            "'نیکی' فارسی لفظ 'نیک' (اچھا) سے بنا ہے، یعنی ہر بھلا اور پیارا کام۔"
        ),
        "kind_v5" to WordMiniGuide(
            "Pleasantly chilly and refreshing, not hot.",
            "ہلکا ٹھنڈا اور آرام دہ، جیسے گرمی میں تازہ پانی۔",
            "Urdu 'thanda' describes crisp coolness that refreshes us on sunny days.",
            "'ٹھنڈا' وہ خوشگوار ٹھنڈک ہے جو گرمی میں تازگی دیتی ہے۔"
        ),

        // Islamic: Prophet Yunus
        "yunus_v1" to WordMiniGuide(
            "A water creature that swims with fins.",
            "پانی میں تیرنے والی خوبصورت مخلوق۔",
            "Urdu 'machhli' means a swimming water creature. English 'fish' comes from ancient words for swimming!",
            "اُردو 'مچھلی' پانی میں تیرنے والی مخلوق کے لیے پیارا لفظ ہے۔"
        ),
        "yunus_v2" to WordMiniGuide(
            "A giant body of blue salty water.",
            "نیلے پانی کا بہت بڑا اور گہرا ذخیرہ۔",
            "Urdu 'samundar' comes from ancient words meaning 'a gathering of many waters'!",
            "اُردو لفظ 'سمندر' بہت بڑے اور گہرے پانی کے ذخیرے کو کہتے ہیں۔"
        ),
        "yunus_v3" to WordMiniGuide(
            "A wooden or metal craft that floats across water.",
            "لکڑی کی سواری جو پانی کے اوپر تیرتی ہے۔",
            "Urdu 'kashti' comes from Persian meaning 'a hollow vessel that floats safely'.",
            "'کشتی' فارسی زبان کا لفظ ہے، جو پانی پر تیرنے والی سواری کو کہتے ہیں۔"
        ),
        "yunus_v4" to WordMiniGuide(
            "Talking to Allah and asking Him for good things.",
            "اللہ کو پکارنا اور اس سے خیر و مدد مانگنا۔",
            "Urdu 'dua' comes from Arabic meaning 'calling out lovingly to Allah'.",
            "'دعا' عربی زبان کا لفظ ہے جس کا مطلب اللہ کو پیار سے پکارنا ہے۔"
        ),
        "yunus_v5" to WordMiniGuide(
            "Protected and kept out of harm's way.",
            "ہر خطرے اور مشکل سے بچا ہوا۔",
            "Urdu 'mehfooz' comes from Arabic 'hifz' (to guard and protect)!",
            "اُردو 'محفوظ' عربی لفظ 'حفظ' سے بنا ہے، جس کا مطلب حفاظت میں ہونا ہے۔"
        ),

        // Islamic: Prophet Nuh
        "nuh_v1" to WordMiniGuide(
            "Water drops falling gently from clouds in the sky.",
            "آسمان کے بادلوں سے گرنے والی رحمت کی بوندیں۔",
            "Urdu 'baarish' comes from Persian meaning 'falling drops of water from the sky'.",
            "'بارش' فارسی زبان سے آیا ہے اور آسمان سے برسنے والی پانی کی بوندوں کو کہتے ہیں۔"
        ),
        "nuh_v2" to WordMiniGuide(
            "Staying calm and brave while waiting for good news.",
            "مشکل وقت میں ہمت رکھنا اور پرسکون رہنا۔",
            "Urdu 'sabr' comes from Arabic meaning 'staying steady and strong inside'.",
            "'صبر' عربی لفظ ہے، یعنی مشکل میں دل کو مضبوط اور پرسکون رکھنا۔"
        ),
        "nuh_v3" to WordMiniGuide(
            "Any living creature that walks, hops, or runs on Earth.",
            "زمین پر چلنے اور جینے والی مخلوق۔",
            "Urdu 'jaanwar' means 'one that has jaan (life)'! English 'animal' also means 'has breath/life'!",
            "کتنی پیاری بات! اُردو 'جانور' (جان رکھنے والا) اور انگریزی 'Animal' دونوں کا مطلب 'جان دار' ہے!"
        ),
        "nuh_v4" to WordMiniGuide(
            "A feathered creature with wings that flies in the sky.",
            "پروں والی مخلوق جو آسمان میں اڑتی ہے۔",
            "Urdu 'parinda' comes from Persian 'par' (feather/wing) — 'one that flies with wings'!",
            "'پرندہ' فارسی لفظ 'پر' سے بنا ہے، یعنی پروں کی مدد سے اڑنے والا!"
        ),
        "nuh_v5" to WordMiniGuide(
            "The ground and green planet we live on.",
            "ہماری خوبصورت زمین جہاں درخت، پھول اور ہم رہتے ہیں۔",
            "Urdu 'zameen' comes from Persian meaning 'the solid earth beneath our feet'.",
            "'زمین' فارسی زبان سے آیا ہے، یعنی وہ جگہ جس پر ہم چلتے پھرتے ہیں۔"
        ),

        // Islamic: Sharing Dates
        "date_v1" to WordMiniGuide(
            "A sweet brown fruit that grows on tall palm trees.",
            "میٹھا اور طاقتور پھل جو کھجور کے درخت پر لگتا ہے۔",
            "English 'date' comes from Greek 'daktylos' (finger) because of its cute finger-like shape!",
            "انگریزی لفظ 'Date' یونانی لفظ 'انگلی' سے آیا ہے کیونکہ کھجور کی شکل لمبی اور پیاری ہوتی ہے۔"
        ),
        "date_v2" to WordMiniGuide(
            "A woven container used to carry fruit or toys.",
            "پھل یا چیزیں رکھنے کا ہلکا برتن۔",
            "Urdu 'tokri' is a cheerful everyday word for a hand-woven basket.",
            "'ٹوکری' ہاتھ سے بُنی ہوئی ڈلیا کو کہتے ہیں جس میں پھل یا سامان رکھتے ہیں۔"
        ),
        "date_v3" to WordMiniGuide(
            "A family living right next door to your home.",
            "ہمارے گھر کے پاس رہنے والے لوگ۔",
            "English 'neighbor' comes from old words meaning 'near' + 'dweller' (lives nearby)!",
            "انگریزی 'Neighbor' کا مطلب ہے 'قریب رہنے والا' — بالکل اُردو 'پڑوسی' کی طرح!"
        ),
        "date_v4" to WordMiniGuide(
            "Someone you love to play, laugh, and share with.",
            "وہ پیارا ساتھی جس کے ساتھ آپ کھیلتے اور سیکھتے ہیں۔",
            "Urdu 'dost' comes from Persian meaning 'beloved companion'.",
            "اُردو لفظ 'دوست' فارسی سے آیا ہے جس کا مطلب پیارا اور سچا ساتھی ہے۔"
        ),
        "date_v5" to WordMiniGuide(
            "Giving something kind or sharing to help others for Allah.",
            "اللہ کی خوشی کے لیے کسی کی مدد کرنا یا کچھ بانٹنا۔",
            "Urdu 'sadaqah' comes from Arabic 'sidq' (truth) — giving shows a true, loving heart!",
            "'صدقہ' عربی لفظ 'صدق' (سچائی) سے بنا ہے، کیونکہ مدد کرنا سچے دل کی نشانی ہے۔"
        ),

        // Islamic: Alhamdulillah
        "alham_v1" to WordMiniGuide(
            "The fresh early part of the day when the sun rises.",
            "دن کا تازہ آغاز جب سورج نکلتا ہے۔",
            "Urdu 'subah' comes from Arabic meaning 'bright morning light'!",
            "'صبح' عربی زبان کا لفظ ہے، جس کا مطلب دن کی پہلی خوبصورت روشنی ہے۔"
        ),
        "alham_v2" to WordMiniGuide(
            "The big bright star that gives our Earth light and warmth.",
            "آسمان کا روشن ستارہ جو ہمیں روشنی اور گرمی دیتا ہے۔",
            "Urdu 'sooraj' comes from ancient words meaning 'shining bright one'!",
            "'سورج' قدیم لفظ ہے جس کا مطلب چمکتا ہوا روشنی دینے والا ہے۔"
        ),
        "alham_v3" to WordMiniGuide(
            "The colorful, sweet-smelling part of a plant.",
            "پودے کا رنگ برنگا اور خوشبودار حصہ۔",
            "Urdu 'phool' comes from an old word meaning 'to blossom and open wide'.",
            "'پھول' کی پہچان اس کا کھِلنا اور ہر طرف خوشبو پھیلانا ہے۔"
        ),
        "alham_v4" to WordMiniGuide(
            "The first yummy meal you eat in the morning.",
            "صبح کی پہلی مزیدار غذا۔",
            "English 'breakfast' literally means 'to break your fast' after sleeping all night!",
            "دلچسپ بات! انگریزی لفظ 'Breakfast' کا مطلب رات بھر کے بعد صبح کا پہلا کھانا ہے۔"
        ),
        "alham_v5" to WordMiniGuide(
            "Any wonderful gift Allah gives us, like eyes, health, or family.",
            "اللہ کا دیا ہوا ہر تحفہ، جیسے صحت، آنکھیں اور پیارا خاندان۔",
            "Urdu 'nemat' comes from Arabic meaning 'a gentle favor and wonderful blessing'.",
            "'نعمت' عربی لفظ ہے جس کا مطلب اللہ کا خوبصورت تحفہ اور بھلائی ہے۔"
        ),

        // The Ant and the Dove
        "ant_v1" to WordMiniGuide(
            "A tiny hardworking insect that walks in neat lines.",
            "چھوٹا سا محنتی کیڑا جو قطار میں چلتا ہے۔",
            "Urdu 'chyunti' describes this small busy helper; English 'ant' comes from an old word meaning 'the biter or cutter'.",
            "'چیونٹی' کی محنت اور مل جل کر کام کرنے کی عادت مشہور ہے۔"
        ),
        "ant_v2" to WordMiniGuide(
            "A gentle white bird known for peace and kindness.",
            "نرم دل اور سفید پرندہ جو امن کی نشانی ہے۔",
            "Urdu 'faakhta' comes from Persian/Arabic tradition for this calm cooing bird.",
            "'فاختہ' اپنی میٹھی آواز اور امن کی علامت کے لیے جانی جاتی ہے۔"
        ),
        "ant_v3" to WordMiniGuide(
            "The flat green part that grows on tree branches.",
            "درخت کی ٹہنی پر لگنے والا سبز حصہ۔",
            "Urdu 'patta' comes from old South Asian words meaning 'spread flat like a feather'.",
            "'پتا' درختوں کا وہ سبز حصہ ہے جو ہوا اور سایہ دیتا ہے۔"
        ),
        "ant_v4" to WordMiniGuide(
            "A person who looks for wild birds or animals.",
            "وہ شخص جو جنگل میں شکار کی تلاش کرتا ہے۔",
            "Urdu 'shikaari' comes from Persian 'shikaar' (to chase or hunt).",
            "اُردو لفظ 'شکاری' فارسی لفظ 'شکار' سے بنا ہے۔"
        ),
        "ant_v5" to WordMiniGuide(
            "Lending a hand so someone’s problem becomes easier.",
            "کسی کی مشکل آسان کرنے کے لیے اس کا ساتھ دینا۔",
            "Urdu 'madad' comes from Arabic meaning 'supporting and strengthening someone'.",
            "اُردو 'مدد' عربی لفظ ہے جس کا مطلب سہارا اور تقویت دینا ہے۔"
        ),

        // The Honest Woodcutter
        "wood_v1" to WordMiniGuide(
            "A person who chops firewood in the forest for a living.",
            "وہ محنتی شخص جو جنگل سے لکڑیاں کاٹ کر گھر چلاتا ہے۔",
            "English 'woodcutter' literally combines 'wood' + 'cutter'! Urdu 'lakarhaara' combines 'lakri' (wood) + 'haara' (worker).",
            "اُردو لفظ 'لکڑہارا' لفظ 'لکڑی' سے بنا ہے، یعنی لکڑی کاٹنے والا!"
        ),
        "wood_v2" to WordMiniGuide(
            "A tool with a wooden handle used for chopping wood.",
            "لکڑی کے دستے والا اوزار جو لکڑیاں کاٹنے کے کام آتا ہے۔",
            "English 'axe' is one of the oldest tool words in English, used for thousands of years!",
            "'کلہاڑی' ایک قدیم اوزار ہے جس سے لکڑی کاٹی جاتی ہے۔"
        ),
        "wood_v3" to WordMiniGuide(
            "A bright, shiny yellow metal that is very precious.",
            "چمکدار پیلی اور قیمتی دھات۔",
            "English 'gold' comes from an old word meaning 'yellow shining metal'.",
            "'سونا' اپنی سنہری چمک کی وجہ سے قیمتی سمجھا جاتا ہے۔"
        ),
        "wood_v4" to WordMiniGuide(
            "A smooth shiny white-gray precious metal.",
            "چمکدار سفید رنگ کی قیمتی دھات۔",
            "Urdu 'chaandi' comes from 'chaand' (moon) because it glows softly like moonlight!",
            "دلچسپ بات! اُردو لفظ 'چاندی' کا نام 'چاند' کی سفید چمک کی وجہ سے پڑا ہے!"
        ),
        "wood_v5" to WordMiniGuide(
            "Always telling the truth and never keeping what is not yours.",
            "ہمیشہ سچ بولنا اور دوسروں کا حق واپس کرنا۔",
            "Urdu 'imaandaari' comes from 'imaan' (faith and trust) — keeping your promise truly!",
            "'ایمانداری' لفظ 'ایمان' سے جڑا ہے، جس کا مطلب سچائی اور دیانت داری ہے۔"
        ),

        // The Little Beach Helper
        "beach_v1" to WordMiniGuide(
            "The sunny sandy shore right where the ocean waves meet land.",
            "سمندر کے کنارے کی ریتلی اور خوبصورت جگہ۔",
            "Urdu 'sahil' comes from Arabic meaning 'edge of the sea or shoreline'.",
            "اُردو 'ساحل' عربی زبان کا لفظ ہے، یعنی سمندر کا خوبصورت کنارہ۔"
        ),
        "beach_v2" to WordMiniGuide(
            "A twinkling light in the night sky — and also the shape of a starfish!",
            "آسمان کا چمکتا تارا، اور سمندر میں تارے جیسی مچھلی!",
            "Fun fact! Urdu 'sitara' and English 'star' come from the very same ancient root word!",
            "حیران کن بات! اُردو 'ستارہ' اور انگریزی 'Star' ایک ہی قدیم لفظ سے نکلے ہیں!"
        ),
        "beach_v3" to WordMiniGuide(
            "Rolling moving water that splashes gently up the shore.",
            "پانی کی اونچی نیچی حرکت جو کنارے تک آتی ہے۔",
            "Urdu 'lehar' describes the rippling curl of water dancing on a sea or river.",
            "'لہر' کا مطلب پانی کا اٹھنا اور نرم آواز سے کنارے کو چھونا ہے۔"
        ),
        "beach_v4" to WordMiniGuide(
            "Tiny soft grains of golden rock found on beaches and deserts.",
            "سمندر کے کنارے یا صحرا میں پائی جانے والی باریک مٹی۔",
            "English 'sand' comes from old European words meaning 'tiny ground stone'.",
            "'ریت' کے چھوٹے چھوٹے ذرے دھوپ میں چمکتے ہیں۔"
        ),
        "beach_v5" to WordMiniGuide(
            "Trying hard with energy and heart to do something good.",
            "دل لگا کر اور ہمت سے اچھا کام کرنے کی سعی کرنا۔",
            "Urdu 'koshish' comes from Persian meaning 'striving with joy and determination'.",
            "اُردو لفظ 'کوشش' فارسی سے آیا ہے، یعنی لگن کے ساتھ آگے بڑھنا۔"
        ),

        // The Cave of Protection
        "cave_v1" to WordMiniGuide(
            "A quiet rocky hollow inside a mountain or hill.",
            "پہاڑ کے اندر بنی ہوئی محفوظ اور پرسکون جگہ۔",
            "Urdu 'ghaar' comes from Arabic meaning 'a sheltered hollow in the mountain'.",
            "اُردو 'غار' عربی زبان کا لفظ ہے جو پہاڑ کے محفوظ ٹھکانے کو کہتے ہیں۔"
        ),
        "cave_v2" to WordMiniGuide(
            "A tiny eight-legged creature that spins silky webs.",
            "چھوٹا سا جاندار جو باریک ریشمی جالا بُنتا ہے۔",
            "Urdu 'makri' is an old South Asian word for this clever little spinner!",
            "'مکڑی' اپنی محنت اور ہنر سے بے حد خوبصورت جالا بُنتی ہے۔"
        ),
        "cave_v3" to WordMiniGuide(
            "Fine silky threads woven like lace by a spider.",
            "مکڑی کا بُنا ہوا باریک دھاگوں کا خوبصورت جال۔",
            "Urdu 'jaala' shares the same root as 'jaal' (net) — soft woven threads!",
            "'جالا' اور 'جال' ایک ہی خاندان کے لفظ ہیں جن کا مطلب دھاگوں کی بناوٹ ہے۔"
        ),
        "cave_v4" to WordMiniGuide(
            "Keeping someone safe from all danger and harm.",
            "ہر خطرے اور تکلیف سے محفوظ رکھنا۔",
            "Urdu 'hifaazat' comes from Arabic 'hifz' (guarding safely) — just like 'mehfooz'!",
            "'حفاظت' عربی لفظ 'حفظ' سے ہے، جس کا مطلب نگہبانی اور بچاؤ ہے۔"
        ),
        "cave_v5" to WordMiniGuide(
            "Believing deeply in your heart that Allah will take care of you.",
            "دل سے یقین رکھنا کہ اللہ ضرور بہتر کرے گا۔",
            "Urdu 'bharosa' means warm, calm confidence and steady trust!",
            "'بھروسہ' وہ اطمینان ہے جو دل کو ہمت اور سکون دیتا ہے۔"
        ),

        // Helping Ammi and Abbu
        "par_v1" to WordMiniGuide(
            "Your loving mother and father who care for you every day.",
            "ہمارے پیارے امی اور ابو جو ہمارا خیال رکھتے ہیں۔",
            "Urdu 'waalidain' comes from Arabic meaning 'both mother and father together'.",
            "'والدین' عربی کا پیارا لفظ ہے جو امی اور ابو دونوں کے لیے بولا جاتا ہے۔"
        ),
        "par_v2" to WordMiniGuide(
            "Helping and caring for elders politely with a cheerful heart.",
            "خوشی اور ادب سے امی ابو اور بڑوں کی مدد کرنا۔",
            "Urdu 'khidmat' comes from Arabic meaning 'loving care and helpfulness'.",
            "'خدمت' عربی زبان کا لفظ ہے جس کا مطلب پیار سے کسی کے کام آنا ہے۔"
        ),
        "par_v3" to WordMiniGuide(
            "Something fun we play with and tidy up when we finish.",
            "وہ پیاری چیز جس سے بچے کھیلتے اور سیکھتے ہیں۔",
            "Urdu 'khilona' comes straight from 'khel' (play) — a thing made for play!",
            "'کھلونا' لفظ 'کھیل' سے بنا ہے، یعنی کھیلنے کی دلچسپ چیز۔"
        ),
        "par_v4" to WordMiniGuide(
            "Our peaceful Islamic greeting meaning 'May peace be upon you'.",
            "پیاری اسلامی دعا جس کا مطلب 'آپ پر سلامتی ہو'۔",
            "Urdu 'salaam' comes from Arabic meaning 'peace, safety, and warmth'!",
            "'سلام' عربی لفظ ہے جس کا مطلب امن، سلامتی اور پیار بانٹنا ہے۔"
        ),
        "par_v5" to WordMiniGuide(
            "The happy gentle curve on your face when you feel glad.",
            "خوشی کے وقت چہرے پر کھِلنے والی پیاری ہنسی۔",
            "Urdu 'muskurahat' means a soft, kind smile — and in Islam, even a smile is charity!",
            "'مسکراہٹ' دل کی خوشی کا خوبصورت اظہار ہے اور مسکرانا بھی صدقہ ہے!"
        ),

        // The Spring of Zamzam
        "zam_v1" to WordMiniGuide(
            "Fresh, cool water bubbling straight up from beneath the ground.",
            "زمین کے اندر سے قدرتی طور پر پھوٹنے والا صاف پانی۔",
            "Urdu 'chashma' comes from Persian meaning 'source of clear flowing water'.",
            "اُردو لفظ 'چشمہ' فارسی زبان سے آیا ہے، یعنی زمین سے پھوٹنے والا قدرتی صاف پانی۔"
        ),
        "zam_v2" to WordMiniGuide(
            "A gentle high mound of earth or stone, smaller than a mountain.",
            "پہاڑ سے چھوٹا اونچا ٹیلہ یا چٹان۔",
            "Urdu 'pahaari' is the smaller cousin of 'pahaar' (mountain)!",
            "'پہاڑی' لفظ 'پہاڑ' سے بنا ہے اور نسبتاً چھوٹی اونچائی کو کہتے ہیں۔"
        ),
        "zam_v3" to WordMiniGuide(
            "Trusting that something wonderful and good is on its way.",
            "اچھے وقت اور اللہ کی رحمت کا دل میں یقین رکھنا۔",
            "Urdu 'ummeed' comes from Persian meaning 'bright expectation of goodness'.",
            "'امید' فارسی زبان کا خوبصورت لفظ ہے جو دل کو روشنی اور حوصلہ دیتا ہے۔"
        ),
        "zam_v4" to WordMiniGuide(
            "Fresh, pleasant, and gently sweet to taste — like cool honey or spring water.",
            "خوش ذائقہ اور پینے میں فرحت بخش۔",
            "Urdu 'meetha' describes yummy sweetness as well as a kind gentle voice!",
            "اُردو میں 'میٹھا' اچھی خوراک اور پیاری، نرم آواز دونوں کے لیے استعمال ہوتا ہے۔"
        ),
        "zam_v5" to WordMiniGuide(
            "A thankful gift or heartfelt prayer showing gratitude to Allah.",
            "نعمت ملنے پر دل سے اللہ کا شکر اور خوشی کا اظہار۔",
            "Urdu 'shukraana' comes from Arabic 'shukr' (thankfulness) — saying thanks with joy!",
            "'شکرانہ' لفظ 'شکر' سے بنا ہے جس کا مطلب نعمت پر ممنونیت کا اظہار ہے۔"
        ),

        // Three Homes in One Heart
        "homes_v1" to WordMiniGuide(
            "A very tall, majestic peak of rock and snow rising high into the sky.",
            "زمین سے بہت بلند برف پوش یا چٹانی سلسلہ جو بادلوں کو چھوتا ہے۔",
            "Urdu 'pahaar' describes towering mountains like the snowy peaks of Kashmir!",
            "اُردو لفظ 'پہاڑ' بلند و بالا چوٹیوں کے لیے استعمال ہوتا ہے، جیسے کشمیر کے خوبصورت پہاڑ!"
        ),
        "homes_v2" to WordMiniGuide(
            "A drawing of land, rivers, and oceans that shows where countries and homes are.",
            "دنیا کے ملکوں، دریاؤں اور سمندروں کو ظاہر کرنے والی تصویر۔",
            "Urdu 'naqsha' comes from Arabic meaning a 'drawn picture or chart' of the world!",
            "'نقشہ' عربی لفظ ہے جس کا مطلب دنیا اور شہروں کی خوبصورت تصویر یا خاکہ ہے۔"
        ),
        "homes_v3" to WordMiniGuide(
            "The strong hidden part of a tree underground — and also where our family stories begin!",
            "درخت کا مضبوط حصہ جو مٹی میں گہرا ہوتا ہے، اور ہمارے خاندان کی پیاری پہچان بھی۔",
            "Urdu 'jarein' means both tree roots and the loving heritage connecting our grandparents and us!",
            "'جڑیں' درخت کو مضبوط رکھتی ہیں اور ہمارے دادا دادی، نانا نانی اور وطن سے جڑے ہونے کی علامت بھی ہیں۔"
        ),
        "homes_v4" to WordMiniGuide(
            "A juicy, golden, sweet summer fruit often called the 'King of Fruits'!",
            "گرمیوں کا رسیلا، سنہری اور میٹھا پھل جسے پھلوں کا بادشاہ کہا جاتا ہے۔",
            "Urdu 'aam' is famous across Pakistan and South Asia as summer's happiest family treat!",
            "اُردو لفظ 'آم' پاکستان کے مشہور اور سب سے میٹھے گرمیوں کے پھل کا نام ہے۔"
        ),
        "homes_v5" to WordMiniGuide(
            "The loving people who care for us — Mom, Dad, brothers, sisters, and grandparents.",
            "امی، ابو، بہن بھائی اور دادا دادی سب مل کر ایک پیارا گھرانہ بناتے ہیں۔",
            "Urdu 'khandaan' comes from Persian meaning 'household of love, warmth, and togetherness'!",
            "'خاندان' فارسی سے آیا ہوا خوبصورت لفظ ہے جس کا مطلب محبت اور ساتھ والا پیارا گھرانہ ہے۔"
        )
    )

    fun guideFor(vocab: StoryVocabWord): WordMiniGuide {
        val pre = byVocabId[vocab.id]
        if (pre != null) return pre
        val hasCustom = vocab.meaningEnglish.isNotBlank() || vocab.originEnglish.isNotBlank()
        if (hasCustom) {
            return WordMiniGuide(
                meaningEnglish = vocab.meaningEnglish.ifBlank { "${vocab.english} (${vocab.urdu})" },
                meaningUrdu = vocab.meaningUrdu.ifBlank { "${vocab.urdu} کا مطلب '${vocab.english}' ہے۔" },
                originEnglish = vocab.originEnglish.ifBlank {
                    "This word helps us read both English and Urdu stories clearly!"
                },
                originUrdu = vocab.originUrdu.ifBlank {
                    "یہ لفظ ہمیں انگریزی اور اُردو کہانیاں سمجھنے میں مدد دیتا ہے۔"
                }
            )
        }
        return WordMiniGuide(
            meaningEnglish = "A helpful word from the story: ${vocab.english}.",
            meaningUrdu = "کہانی کا نیا لفظ: ${vocab.urdu} (${vocab.english})",
            originEnglish = "Tap every letter below to see how '${vocab.english}' is spelled!",
            originUrdu = "نیچے دیے گئے ہر حرف کو چھو کر '${vocab.urdu}' کے حروف سیکھیں!"
        )
    }
}
