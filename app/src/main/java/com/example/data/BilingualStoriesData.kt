package com.example.data

/**
 * Rich bilingual English & Urdu short story library designed for a 6-year-old reader.
 *
 * Includes:
 * - 10 classic & family General moral stories (flowing 8-line story arcs with connected beginnings, middles, & endings)
 * - 9 heartwarming Islamic stories (authentic, respectful, child-friendly 8-line narratives)
 *
 * Every story includes:
 * - Smoothly connected English + Urdu lines with `ttsUrdu` diacritics (no sukun) for accurate audio
 * - 5 new vocabulary words below the story (taggable, tappable, with Urdu & English letter breakdowns)
 * - Bilingual moral & comprehension quiz question
 */
object BilingualStoriesData {

    val generalStories: List<StoryLesson> = listOf(
        StoryLesson(
            id = "story_three_homes",
            titleUrdu = "ایک دل میں تین گھر",
            subtitleUrdu = "خاندانی کہانی • کشمیر، پاکستان اور امریکہ",
            englishTitle = "Three Homes in One Heart",
            englishSubtitle = "Family Story • Kashmir, Pakistan & USA",
            emoji = "🗺️",
            colorHex = 0xFF0284C7,
            category = StoryCategory.GENERAL,
            lines = listOf(
                StoryLine(
                    urdu = "ایک روشن صبح کسی نے حاشر سے پوچھا، 'آپ کہاں سے ہیں؟' اس نے مسکرا کر کہا، 'میں امریکہ، کشمیر، پاکستان—ہر جگہ سے ہوں!'",
                    ttsUrdu = "ایک روشَن صُبح کِسی نے حاشِر سے پُوچھا، آپ کَہاں سے ہیں؟ اُس نے مُسکُرا کَر کَہا، مَیں اَمریکہ، کَشمیر، پاکِستان، ہَر جَگہ سے ہُوں!",
                    romanForTts = "Aik roshan subah kisi ne Hashir se poocha, aap kahan se hain? Us ne muskura kar kaha, mein America, Kashmir, Pakistan, har jagah se hoon!",
                    english = "One sunny morning, someone asked Hashir, “Where are you from?” He grinned wide: “I’m from the United States, Kashmir, Pakistan—everywhere!”"
                ),
                StoryLine(
                    urdu = "میں اور میرا چھوٹا بھائی یہاں امریکہ میں پیدا ہوئے، جہاں ہم سرسبز پارک میں کھیلتے اور سائیکل چلاتے ہیں۔",
                    ttsUrdu = "مَیں اَور میرا چھوٹا بھائی یَہاں اَمریکہ میں پَیدا ہُوئے، جَہاں ہَم سَرسَبز پارک میں کھیلتے اَور سائیکِل چَلاتے ہیں۔",
                    romanForTts = "Mein aur mera chhota bhai yahan America mein paida huay, jahan hum sarsabz park mein kheltay aur cycle chalatay hain.",
                    english = "“My little brother and I were born right here in the United States, where we play in green parks and ride our bikes down sunny paths.”"
                ),
                StoryLine(
                    urdu = "گھر میں ابو ہمیں کشمیر کی پیاری کہانیاں سناتے ہیں—جہاں برفیلے پہاڑ بادلوں کو چھوتے اور سرخ چنار لہراتے ہیں۔",
                    ttsUrdu = "گھَر میں اَبّو ہَمیں کَشمیر کی پیاری کَہانِیاں سُناتے ہیں، جَہاں بَرفیلے پَہاڑ بادَلوں کو چھُوتے اَور سُرخ چِنار لَہراتے ہیں۔",
                    romanForTts = "Ghar mein Abbu humein Kashmir ki pyari kahaniyan sunatay hain, jahan barfeelay pahaar baadalon ko chhootay aur surkh chinar lehratay hain.",
                    english = "At home, Dad tells us magical tales of Kashmir—where tall snowy mountains touch the clouds, red chinar leaves dance, and cool lakes shimmer."
                ),
                StoryLine(
                    urdu = "امی ہمیں پاکستان کی پیاری باتیں سناتی ہیں—میٹھے سنہری آموں، خوشبودار آنگن اور آسمان پر اڑتی رنگین پتنگوں کی۔",
                    ttsUrdu = "اَمّی ہَمیں پاکِستان کی پیاری باتیں سُناتی ہیں، میٹھے سُنَہری آموں، خُوشبُودار آنگَن اَور آسمان پَر اُڑتی رَنگین پَتَنگوں کی۔",
                    romanForTts = "Ammi humein Pakistan ki pyari baatein sunati hain, meethay sunehri aamon, khushbudaar aangan aur aasmaan par urti rangeen patangon ki.",
                    english = "Mom shares warm stories of Pakistan—of sweet golden mangoes, flower-filled courtyards, family laughter, and bright kites dancing in the sky."
                ),
                StoryLine(
                    urdu = "ایک دوپہر حاشر اور اس کے چھوٹے بھائی نے کمرے میں بڑا نقشہ بچھایا اور نیلے سمندروں کے پار امریکہ، پاکستان اور کشمیر کو دیکھا۔",
                    ttsUrdu = "ایک دوپَہر حاشِر اَور اُس کے چھوٹے بھائی نے کَمرے میں بَڑا نَقشہ بِچھایا اَور نیلے سَمُندَروں کے پار اَمریکہ، پاکِستان اَور کَشمیر کو دیکھا۔",
                    romanForTts = "Aik dopehar Hashir aur us ke chhotay bhai ne kamray mein bara naqsha bichhaya aur neelay samandaron ke paar America, Pakistan aur Kashmir ko dekha.",
                    english = "One afternoon, Hashir and his little brother spread a big map on the rug, tracing blue oceans between America, Pakistan, and Kashmir."
                ),
                StoryLine(
                    urdu = "چھوٹے بھائی نے پوچھا، 'کیا کشمیر اور پاکستان بہت دور ہیں؟' حاشر نے دل پر ہاتھ رکھ کر کہا، 'نہیں، یہ تو ہمارے دل میں بستے ہیں!'",
                    ttsUrdu = "چھوٹے بھائی نے پُوچھا، کیا کَشمیر اَور پاکِستان بَہُت دُور ہیں؟ حاشِر نے دِل پَر ہاتھ رَکھ کَر کَہا، نَہیں، یِہ تو ہَمارے دِل میں بَستے ہیں!",
                    romanForTts = "Chhotay bhai ne poocha, kya Kashmir aur Pakistan bohat door hain? Hashir ne dil par haath rakh kar kaha, nahi, yeh to hamaray dil mein bastay hain!",
                    english = "His little brother asked, “Are Kashmir and Pakistan really far away?” Hashir put his hand over his heart: “Never—we carry them right inside us!”"
                ),
                StoryLine(
                    urdu = "ابو نے گرما گرم گلابی کشمیری چائے بنائی، امی میٹھے آم لے آئیں، اور سب ہنستے مسکراتے انگریزی اور اُردو میں باتیں کرنے لگے!",
                    ttsUrdu = "اَبّو نے گَرما گَرم گُلابی کَشمیری چائے بَنائی، اَمّی میٹھے آم لے آئیں، اَور سَب ہَنستے مُسکُراتے اَنگریزی اَور اُردو میں باتیں کَرنے لَگے!",
                    romanForTts = "Abbu ne garma garam gulaabi Kashmiri chai banayi, Ammi meethay aam le aayin, aur sab hanstay muskuratay Angrezi aur Urdu mein baatein karnay lagay!",
                    english = "Dad poured warm pink Kashmiri chai, Mom brought sweet sliced mangoes, and the whole family laughed together in both English and Urdu!"
                ),
                StoryLine(
                    urdu = "مضبوط جڑوں اور سرسبز شاخوں والے درخت کی طرح، حاشر سمجھ گیا کہ ان تین پیارے گھروں نے اس کی دنیا کو تین گنا روشن کر دیا ہے!",
                    ttsUrdu = "مَضبوط جَڑوں اَور سَرسَبز شاخوں والے دَرَخت کی طَرَح، حاشِر سَمَجھ گَیا کِہ اِن تین پیارے گھَروں نے اُس کی دُنیا کو تین گُنا روشَن کَر دِیا ہے!",
                    romanForTts = "Mazboot jaron aur sarsabz shaakhon walay darakht ki tarah, Hashir samajh gaya ke in teen pyaray gharon ne us ki duniya ko teen guna roshan kar diya hai!",
                    english = "Like a tall tree with deep roots and wide green branches, Hashir knew belonging to Kashmir, Pakistan, and America made his world three times brighter!"
                )
            ),
            moralUrdu = "اپنی جڑوں اور اپنے گھر دونوں سے محبت ہمارے دل کو بڑا اور خوبصورت بناتی ہے۔",
            moralTtsUrdu = "اَپنی جَڑوں اَور اَپنے گھَر دونوں سے مُحَبَّت ہَمارے دِل کو بَڑا اَور خُوبصُورَت بَناتی ہے۔",
            moralRomanForTts = "Apni jaron aur apnay ghar dono se mohabbat hamaray dil ko bara aur khoobsurat banati hai.",
            englishMoral = "Loving both our roots and our home makes our heart bigger, kinder, and proud of who we are.",
            vocabulary = listOf(
                StoryVocabWord("homes_v1", "پہاڑ", "پَہاڑ", "Mountain", "Pahaar", "کشمیر کے پہاڑ برف سے ڈھکے ہوئے ہیں۔", "کَشمیر کے پَہاڑ بَرف سے ڈھَکے ہُوئے ہیں۔", "The mountains of Kashmir wear snowy caps.", "🏔️"),
                StoryVocabWord("homes_v2", "نقشہ", "نَقشہ", "Map", "Naqsha", "ہم نے نقشے پر تین پیاری جگہیں دیکھیں۔", "ہَم نے نَقشے پَر تین پیاری جَگہیں دیکھیں۔", "We found three special places on the map.", "🗺️"),
                StoryVocabWord("homes_v3", "جڑیں", "جَڑیں", "Roots", "Jarein", "گہری جڑیں درخت کو مضبوطی سے تھامے رکھتی ہیں۔", "گَہری جَڑیں دَرَخت کو مَضبوطی سے تھامے رَکھتی ہیں۔", "Deep roots help a tall tree stand strong.", "🌳"),
                StoryVocabWord("homes_v4", "آم", "آم", "Mango", "Aam", "پاکستان کے میٹھے آم سب کو پسند ہیں۔", "پاکِستان کے میٹھے آم سَب کو پَسَند ہیں۔", "Everyone loves sweet mangoes from Pakistan.", "🥭"),
                StoryVocabWord("homes_v5", "خاندان", "خاندان", "Family", "Khandaan", "پیارا خاندان ہر جگہ کو گھر بنا دیتا ہے۔", "پیارا خاندان ہَر جَگہ کو گھَر بَنا دیتا ہے۔", "A loving family makes any place feel like home.", "🏡")
            ),
            question = StoryQuestion(
                promptUrdu = "حاشر نے کیوں کہا کہ کشمیر اور پاکستان کبھی دور نہیں؟",
                promptEnglish = "Why did Hashir say Kashmir and Pakistan are never far away?",
                optionsUrdu = listOf("کیونکہ وہ انہیں اپنے دل میں رکھتا ہے", "کیونکہ وہ راکٹ میں بیٹھ کر گیا", "کیونکہ نقشہ چھوٹا تھا"),
                optionsEnglish = listOf("Because he carries them in his heart", "Because he took a rocket", "Because the map was tiny"),
                correctIndex = 0
            )
        ),
        StoryLesson(
            id = "story_thirsty_crow",
            titleUrdu = "پیاسا کوا",
            subtitleUrdu = "سبق آموز کہانی • عقل و محنت",
            englishTitle = "The Thirsty Crow",
            englishSubtitle = "General Story • Clever Thinking",
            emoji = "🐦",
            colorHex = 0xFF0F766E,
            category = StoryCategory.GENERAL,
            lines = listOf(
                StoryLine(
                    urdu = "گرمیوں کی ایک تپتی دوپہر میں ایک کوا بہت پیاسا تھا۔",
                    ttsUrdu = "گَرمیوں کی ایک تَپتی دوپَہر میں ایک کَوّا بَہُت پیاسا تھا۔",
                    romanForTts = "Garmiyon ki aik tapti dopehar mein aik kawwa bohat pyasa tha.",
                    english = "On a hot summer afternoon, a little crow was very thirsty."
                ),
                StoryLine(
                    urdu = "وہ پانی کی تلاش میں دیر تک اڑتا رہا، مگر کہیں پانی نظر نہ آیا۔",
                    ttsUrdu = "وہ پانی کی تَلاش میں دیر تَک اُڑتا رَہا، مَگَر کَہیں پانی نَظَر نَہ آیا۔",
                    romanForTts = "Woh paani ki talaash mein der tak urta raha, magar kahein paani nazar na aaya.",
                    english = "He flew over fields and rooftops, but every puddle had dried up."
                ),
                StoryLine(
                    urdu = "آخرکار اسے ایک پرسکون باغ میں مٹی کا ایک گھڑا نظر آیا۔",
                    ttsUrdu = "آخِرکار اُسے ایک پُرسُکون باغ میں مِٹّی کا ایک گھَڑا نَظَر آیا۔",
                    romanForTts = "Aakhirkaar usay aik pursukoon baagh mein mitti ka aik ghara nazar aaya.",
                    english = "At last, he spotted a clay water pot resting in a quiet garden."
                ),
                StoryLine(
                    urdu = "وہ خوشی سے گھڑے کے کنارے پر جا بیٹھا، مگر پانی بہت نیچے تھا۔",
                    ttsUrdu = "وہ خُوشی سے گھَڑے کے کِنارے پَر جا بیٹھا، مَگَر پانی بَہُت نیچے تھا۔",
                    romanForTts = "Woh khushi se gharay ke kinaaray par ja baitha, magar paani bohat neechay tha.",
                    english = "He happily hopped onto the rim, but the water was far too low to reach."
                ),
                StoryLine(
                    urdu = "کوے نے ہمت نہ ہاری اور آس پاس دیکھ کر ایک ترکیب سوچی۔",
                    ttsUrdu = "کَوّے نے ہِمَّت نَہ ہاری اَور آس پاس دیکھ کَر ایک تَرکیب سوچی۔",
                    romanForTts = "Kawway ne himmat na haari aur aas paas dekh kar aik tarkeeb sochi.",
                    english = "Instead of giving up, he looked around carefully and thought of a clever plan."
                ),
                StoryLine(
                    urdu = "اس نے اپنی چونچ سے ایک ایک کر کے چھوٹے کنکر گھڑے میں ڈالے۔",
                    ttsUrdu = "اُس نے اَپنی چونچ سے ایک ایک کَر کے چھوٹے کَنکَر گھَڑے میں ڈالے۔",
                    romanForTts = "Us ne apni chonch se aik aik kar ke chhotay kankar gharay mein daalay.",
                    english = "He picked up small pebbles in his beak and dropped them in, one by one."
                ),
                StoryLine(
                    urdu = "ہر کنکر کے ساتھ پانی آہستہ آہستہ اوپر آتا گیا۔",
                    ttsUrdu = "ہَر کَنکَر کے ساتھ پانی آہِستہ آہِستہ اوپَر آتا گَیا۔",
                    romanForTts = "Har kankar ke saath paani aahista aahista oopar aata gaya.",
                    english = "Plink, plink! With every pebble, the cool water rose higher and higher."
                ),
                StoryLine(
                    urdu = "جلد ہی پانی کنارے تک آ گیا، کوے نے جی بھر کر پانی پیا اور خوشی سے اڑ گیا۔",
                    ttsUrdu = "جَلد ہی پانی کِنارے تَک آ گَیا، کَوّے نے جی بھَر کَر پانی پیا اَور خُوشی سے اُڑ گَیا۔",
                    romanForTts = "Jald hi paani kinaaray tak aa gaya, kawway ne jee bhar kar paani piya aur khushi se ur gaya.",
                    english = "Soon it reached the top! The crow drank happily and flew home singing."
                )
            ),
            moralUrdu = "محنت اور عقل سے ہر مشکل آسان ہو جاتی ہے۔",
            moralTtsUrdu = "مِحنت اَور عَقل سے ہَر مُشکِل آسان ہو جاتی ہے۔",
            moralRomanForTts = "Mehnat aur aql se har mushkil aasan ho jaati hai.",
            englishMoral = "With effort and clever thinking, we can solve any problem.",
            vocabulary = listOf(
                StoryVocabWord("crow_v1", "کوا", "کَوّا", "Crow", "Kawwa", "کالا کوا درخت پر بیٹھا ہے۔", "کالا کَوّا دَرَخت پَر بیٹھا ہے۔", "The black crow sits on the tree.", "🐦"),
                StoryVocabWord("crow_v2", "پیاسا", "پیاسا", "Thirsty", "Pyasa", "گرمی میں مجھے پیاس لگتی ہے۔", "گَرمی میں مُجھے پیاس لَگتی ہے۔", "I feel thirsty on a hot day.", "💧"),
                StoryVocabWord("crow_v3", "گھڑا", "گھَڑا", "Pot", "Ghara", "گھڑے میں ٹھنڈا پانی ہے۔", "گھَڑے میں ٹھَنڈا پانی ہے۔", "There is cool water in the pot.", "🏺"),
                StoryVocabWord("crow_v4", "پانی", "پانی", "Water", "Paani", "پانی پینا صحت کے لیے اچھا ہے۔", "پانی پینا صِحّت کے لِیے اَچّھا ہے۔", "Drinking water keeps us healthy.", "🚰"),
                StoryVocabWord("crow_v5", "کنکر", "کَنکَر", "Pebble", "Kankar", "یہ چھوٹا سا کنکر ہے۔", "یِہ چھوٹا سا کَنکَر ہے۔", "This is a small pebble.", "🪨")
            ),
            question = StoryQuestion(
                promptUrdu = "کوے نے گھڑے کا پانی اوپر لانے کے لیے کیا کیا؟",
                promptEnglish = "How did the crow bring the water up?",
                optionsUrdu = listOf("چھوٹے کنکر ڈالے", "گھڑا الٹ دیا", "وہ سو گیا"),
                optionsEnglish = listOf("Dropped small pebbles", "Tipped the pot", "Went to sleep"),
                correctIndex = 0
            )
        ),
        StoryLesson(
            id = "story_greedy_dog",
            titleUrdu = "لالچی کتا",
            subtitleUrdu = "سبق آموز کہانی • قناعت کا سبق",
            englishTitle = "The Greedy Dog",
            englishSubtitle = "General Story • Be Thankful",
            emoji = "🐶",
            colorHex = 0xFFD97706,
            category = StoryCategory.GENERAL,
            lines = listOf(
                StoryLine(
                    urdu = "ایک دن ایک بھوکے کتے کو ایک بڑی اور مزیدار ہڈی ملی۔",
                    ttsUrdu = "ایک دِن ایک بھُوکے کُتّے کو ایک بَڑی اَور مَزیدار ہَڈّی مِلی۔",
                    romanForTts = "Aik din aik bhookay kuttay ko aik bari aur mazedar haddi mili.",
                    english = "One day, a hungry dog found a big, yummy bone."
                ),
                StoryLine(
                    urdu = "وہ اسے چپ چاپ کھانے کے لیے گھر کی طرف خوشی خوشی چل پڑا۔",
                    ttsUrdu = "وہ اُسے چُپ چاپ کھانے کے لِیے گھَر کی طَرَف خُوشی خُوشی چَل پَڑا۔",
                    romanForTts = "Woh usay chup chaap khaanay ke liye ghar ki taraf khushi khushi chal para.",
                    english = "He trotted happily toward home so he could enjoy it in peace."
                ),
                StoryLine(
                    urdu = "راستے میں ایک صاف اور چمکدار ندی پر لکڑی کا پل تھا۔",
                    ttsUrdu = "راستے میں ایک صاف اَور چَمَکدار نَدی پَر لَکڑی کا پُل تھا۔",
                    romanForTts = "Raastay mein aik saaf aur chamakdaar nadi par lakri ka pul tha.",
                    english = "On the way, he crossed a wooden bridge over a clear, sparkling river."
                ),
                StoryLine(
                    urdu = "جب اس نے نیچے جھانکا تو پانی میں اسے اپنا عکس نظر آیا۔",
                    ttsUrdu = "جَب اُس نے نیچے جھانکا تو پانی میں اُسے اَپنا عَکس نَظَر آیا۔",
                    romanForTts = "Jab us ne neechay jhaanka to paani mein usay apna aks nazar aaya.",
                    english = "When he peeked down, he saw his own reflection in the water."
                ),
                StoryLine(
                    urdu = "اس نے سمجھا کہ پانی میں ایک اور کتا ہے جس کے پاس بڑی ہڈی ہے۔",
                    ttsUrdu = "اُس نے سَمجھا کِہ پانی میں ایک اَور کُتّا ہے جِس کے پاس بَڑی ہَڈّی ہے۔",
                    romanForTts = "Us ne samjha ke paani mein aik aur kutta hai jis ke paas bari haddi hai.",
                    english = "He thought it was another dog carrying an even tastier bone!"
                ),
                StoryLine(
                    urdu = "لالچ میں آ کر اس نے دوسری ہڈی لینے کے لیے زور سے بھونکنا شروع کیا۔",
                    ttsUrdu = "لالَچ میں آ کَر اُس نے دُوسری ہَڈّی لینے کے لِیے زور سے بھونکنا شُروع کِیا۔",
                    romanForTts = "Lalach mein aa kar us ne doosri haddi lenay ke liye zor se bhonkna shuru kiya.",
                    english = "Feeling greedy, he barked loudly to scare the other dog away."
                ),
                StoryLine(
                    urdu = "جیسے ہی اس کا منہ کھلا، اس کی اپنی ہڈی چھپاک سے پانی میں گر گئی۔",
                    ttsUrdu = "جَیسے ہی اُس کا مُوں کھُلا، اُس کی اَپنی ہَڈّی چھَپاک سے پانی میں گِر گَئی۔",
                    romanForTts = "Jaisay hi us ka moonh khula, us ki apni haddi chhapaak se paani mein gir gayi.",
                    english = "As soon as he opened his mouth, his own bone splashed right into the river!"
                ),
                StoryLine(
                    urdu = "پانی میں لہریں بنیں اور عکس بھی غائب ہو گیا؛ کتا پچھتاتا ہوا گھر لوٹ گیا۔",
                    ttsUrdu = "پانی میں لَہریں بَنیں اَور عَکس بھی غائِب ہو گَیا؛ کُتّا پَچھتاتا ہُوا گھَر لوٹ گَیا۔",
                    romanForTts = "Paani mein lehrein banein aur aks bhi ghaaib ho gaya; kutta pachtata hua ghar laut gaya.",
                    english = "Ripples washed the reflection away, and the dog walked home wishing he had been thankful."
                )
            ),
            moralUrdu = "لالچ بری بلا ہے، اپنے حصے پر خوش رہنا چاہیے۔",
            moralTtsUrdu = "لالَچ بُری بَلا ہے، اَپنے حِصّے پَر خوش رَہنا چاہِیے۔",
            moralRomanForTts = "Lalach buri bala hai, apnay hissay par khush rehna chahiye.",
            englishMoral = "Do not be greedy; be happy with what you have.",
            vocabulary = listOf(
                StoryVocabWord("dog_v1", "کتا", "کُتّا", "Dog", "Kutta", "کتا ایک وفادار جانور ہے۔", "کُتّا ایک وَفادار جانوَر ہے۔", "A dog is a loyal animal.", "🐶"),
                StoryVocabWord("dog_v2", "ہڈی", "ہَڈّی", "Bone", "Haddi", "کتے کے پاس ایک ہڈی تھی۔", "کُتّے کے پاس ایک ہَڈّی تھی۔", "The dog had a bone.", "🦴"),
                StoryVocabWord("dog_v3", "پل", "پُل", "Bridge", "Pul", "ہم پل پر سے گزرے۔", "ہَم پُل پَر سے گُزرے۔", "We walked across the bridge.", "🌉"),
                StoryVocabWord("dog_v4", "ندی", "نَدی", "River", "Nadi", "ندی کا پانی صاف ہے۔", "نَدی کا پانی صاف ہے۔", "The river water is clear.", "🏞️"),
                StoryVocabWord("dog_v5", "عکس", "عَکس", "Shadow", "Aks", "پانی میں میرا عکس نظر آیا۔", "پانی میں میرا عَکس نَظَر آیا۔", "I saw my shadow in the water.", "🪞")
            ),
            question = StoryQuestion(
                promptUrdu = "لالچی کتے نے پانی میں کیا دیکھا؟",
                promptEnglish = "What did the dog see in the water?",
                optionsUrdu = listOf("ایک مچھلی", "اپنا عکس", "ایک پتنگ"),
                optionsEnglish = listOf("A fish", "His own reflection", "A kite"),
                correctIndex = 1
            )
        ),
        StoryLesson(
            id = "story_unity_strength",
            titleUrdu = "اتفاق میں برکت",
            subtitleUrdu = "سبق آموز کہانی • مل جل کر رہنا",
            englishTitle = "Unity is Strength",
            englishSubtitle = "General Story • Teamwork",
            emoji = "🤝",
            colorHex = 0xFF16A34A,
            category = StoryCategory.GENERAL,
            lines = listOf(
                StoryLine(
                    urdu = "ایک ہرے بھرے گاؤں میں ایک محنتی بوڑھا کسان رہتا تھا۔",
                    ttsUrdu = "ایک ہَرے بھَرے گاؤں میں ایک مِحنتی بوڑھا کِسان رَہتا تھا۔",
                    romanForTts = "Aik haray bharay gaon mein aik mehnati boorha kisan rehta tha.",
                    english = "In a green village lived a hardworking old farmer."
                ),
                StoryLine(
                    urdu = "اس کے تین بیٹے تھے، مگر وہ ہر چھوٹی بات پر آپس میں لڑتے رہتے تھے۔",
                    ttsUrdu = "اُس کے تین بیٹے تھے، مَگَر وہ ہَر چھوٹی بات پَر آپَس میں لَڑتے رَہتے تھے۔",
                    romanForTts = "Us ke teen betay thay, magar woh har chhoti baat par aapas mein lartay rehtay thay.",
                    english = "He had three sons, but they often argued over little things."
                ),
                StoryLine(
                    urdu = "کسان انہیں لڑتا دیکھ کر بہت پریشان ہوتا تھا۔",
                    ttsUrdu = "کِسان اُنہیں لَڑتا دیکھ کَر بَہُت پَریشان ہوتا تھا۔",
                    romanForTts = "Kisan unhein larta dekh kar bohat pareshan hota tha.",
                    english = "Seeing them quarrel made their father feel very worried."
                ),
                StoryLine(
                    urdu = "ایک شام اس نے تینوں بیٹوں کو بلایا اور لکڑیوں کا ایک مضبوط گٹھا دیا۔",
                    ttsUrdu = "ایک شام اُس نے تینوں بیٹوں کو بُلایا اَور لَکڑِیوں کا ایک مَضبوط گَٹّھا دِیا۔",
                    romanForTts = "Aik shaam us ne teenon beton ko bulaya aur lakriyon ka aik mazboot gattha diya.",
                    english = "One evening, he called them close and handed them a tied bundle of sticks."
                ),
                StoryLine(
                    urdu = "اس نے کہا، جو یہ پورا گٹھا توڑے گا، اسے انعام ملے گا۔",
                    ttsUrdu = "اُس نے کَہا، جو یِہ پُورا گَٹّھا توڑے گا، اُسے اِنعام مِلے گا۔",
                    romanForTts = "Us ne kaha, jo yeh poora gattha toray ga, usay inaam milay ga.",
                    english = "He smiled and asked each son to try breaking the whole bundle at once."
                ),
                StoryLine(
                    urdu = "تینوں نے پورا زور لگایا، مگر کوئی بھی گٹھا نہ توڑ سکا۔",
                    ttsUrdu = "تینوں نے پُورا زور لَگایا، مَگَر کوئی بھی گَٹّھا نَہ توڑ سَکا۔",
                    romanForTts = "Teenon ne poora zor lagaya, magar koi bhi gattha na tor saka.",
                    english = "Each brother pulled and pushed with all his might, yet the bundle held firm."
                ),
                StoryLine(
                    urdu = "پھر کسان نے رسی کھول کر سب کو ایک ایک لکڑی دی، جو آسانی سے ٹوٹ گئی۔",
                    ttsUrdu = "پھِر کِسان نے رَسّی کھول کَر سَب کو ایک ایک لَکڑی دی، جو آسانی سے ٹوٹ گَئی۔",
                    romanForTts = "Phir kisan ne rassi khol kar sab ko aik aik lakri di, jo aasaani se toot gayi.",
                    english = "Then the farmer untied the rope and gave each son one stick — snap, it broke easily!"
                ),
                StoryLine(
                    urdu = "بیٹوں نے سبق سیکھ لیا اور اس دن سے آپس میں پیار و محبت سے رہنے لگے۔",
                    ttsUrdu = "بیٹوں نے سَبَق سیکھ لِیا اَور اُس دِن سے آپَس میں پیار و مُحَبَّت سے رَہنے لَگے۔",
                    romanForTts = "Beton ne sabaq seekh liya aur us din se aapas mein pyaar-o-mohabbat se rehnay lagay.",
                    english = "The brothers understood! From that day on, they worked together as a loving team."
                )
            ),
            moralUrdu = "مل جل کر رہنے اور اتفاق میں بڑی طاقت ہے۔",
            moralTtsUrdu = "مِل جُل کَر رَہنے اَور اِتِّفاق میں بَڑی طاقَت ہے۔",
            moralRomanForTts = "Mil jul kar rehnay aur ittifaq mein bari taaqat hai.",
            englishMoral = "When we stand and work together, we are strong.",
            vocabulary = listOf(
                StoryVocabWord("unity_v1", "کسان", "کِسان", "Farmer", "Kisan", "کسان کھیت میں کام کرتا ہے۔", "کِسان کھیت میں کام کَرتا ہے۔", "The farmer works in the field.", "🧑‍🌾"),
                StoryVocabWord("unity_v2", "لکڑی", "لَکڑی", "Stick", "Lakri", "یہ ایک چھوٹی لکڑی ہے۔", "یِہ ایک چھوٹی لَکڑی ہے۔", "This is a small stick.", "🪵"),
                StoryVocabWord("unity_v3", "گٹھا", "گَٹّھا", "Bundle", "Gattha", "لکڑیوں کا گٹھا مضبوط ہے۔", "لَکڑِیوں کا گَٹّھا مَضبوط ہے۔", "The bundle of sticks is strong.", "🧺"),
                StoryVocabWord("unity_v4", "اتفاق", "اِتِّفاق", "Unity", "Ittifaq", "اتفاق میں بڑی برکت ہے۔", "اِتِّفاق میں بَڑی بَرکَت ہے۔", "There is great blessing in unity.", "🤝"),
                StoryVocabWord("unity_v5", "طاقت", "طاقَت", "Strength", "Taaqat", "مل کر کام کرنے میں طاقت ہے۔", "مِل کَر کام کَرنے میں طاقَت ہے۔", "Working together gives us strength.", "💪")
            ),
            question = StoryQuestion(
                promptUrdu = "بوڑھے کسان نے بیٹوں کو کیا باندھ کر دیا؟",
                promptEnglish = "What did the farmer tie together for his sons?",
                optionsUrdu = listOf("لکڑیوں کا گٹھا", "پھولوں کی مالا", "کاغذ کی کشتی"),
                optionsEnglish = listOf("A bundle of sticks", "A garland of flowers", "A paper boat"),
                correctIndex = 0
            )
        ),
        StoryLesson(
            id = "story_tortoise_hare",
            titleUrdu = "کچھوا اور خرگوش",
            subtitleUrdu = "سبق آموز کہانی • لگاتار محنت",
            englishTitle = "The Tortoise and the Hare",
            englishSubtitle = "General Story • Slow and Steady",
            emoji = "🐢",
            colorHex = 0xFF1E88E5,
            category = StoryCategory.GENERAL,
            lines = listOf(
                StoryLine(
                    urdu = "ایک کھلے میدان میں ایک تیز خرگوش اور ایک آہستہ چلنے والا کچھوا رہتے تھے۔",
                    ttsUrdu = "ایک کھُلے مَیدان میں ایک تیز خَرگوش اَور ایک آہِستہ چَلنے والا کَچھوا رَہتے تھے۔",
                    romanForTts = "Aik khulay maidaan mein aik tez khargosh aur aik aahista chalnay wala kachhuwa rehtay thay.",
                    english = "In a sunny meadow lived a speedy hare and a calm little tortoise."
                ),
                StoryLine(
                    urdu = "خرگوش اپنی تیزی پر فخر کرتا تھا اور ایک دن اس نے دوڑ کی شرط لگائی۔",
                    ttsUrdu = "خَرگوش اَپنی تیزی پَر فَخر کَرتا تھا اَور ایک دِن اُس نے دَوڑ کی شَرط لَگائی۔",
                    romanForTts = "Khargosh apni tezi par fakhr karta tha aur aik din us ne daur ki shart lagayi.",
                    english = "The hare loved to boast about his speed, so they agreed to have a friendly race."
                ),
                StoryLine(
                    urdu = "سیٹی بجتے ہی خرگوش ہوا کی طرح دوڑ کر بہت آگے نکل گیا۔",
                    ttsUrdu = "سیٹی بَجتے ہی خَرگوش ہَوا کی طَرَح دَوڑ کَر بَہُت آگے نِکَل گَیا۔",
                    romanForTts = "Seeti bajtay hi khargosh hawa ki tarah daur kar bohat aagay nikal gaya.",
                    english = "Ready, set, go! The hare zoomed ahead like the wind."
                ),
                StoryLine(
                    urdu = "پیچھے مڑ کر دیکھا تو کچھوا ابھی بہت دور نظر آ رہا تھا۔",
                    ttsUrdu = "پیچھے مُڑ کَر دیکھا تو کَچھوا اَبھی بَہُت دُور نَظَر آ رَہا تھا۔",
                    romanForTts = "Peechhay mur kar dekha to kachhuwa abhi bohat door nazar aa raha tha.",
                    english = "When he glanced back, the tortoise was still a tiny dot far behind."
                ),
                StoryLine(
                    urdu = "خرگوش نے سوچا، ذرا سایہ دار درخت کے نیچے آرام کر لوں، اور وہیں اس کی آنکھ لگ گئی۔",
                    ttsUrdu = "خَرگوش نے سوچا، ذَرا سایہ دار دَرَخت کے نیچے آرام کَر لُوں، اَور وَہیں اُس کی آنکھ لَگ گَئی۔",
                    romanForTts = "Khargosh ne socha, zara sayadaar darakht ke neechay aaram kar loon, aur wahein us ki aankh lag gayi.",
                    english = "“I have plenty of time for a nap!” said the hare, curling up under a shady tree."
                ),
                StoryLine(
                    urdu = "مگر کچھوے نے ہمت نہ ہاری، وہ آہستہ آہستہ چلتا رہا اور ایک لمحہ بھی نہ رکا۔",
                    ttsUrdu = "مَگَر کَچھوے نے ہِمَّت نَہ ہاری، وہ آہِستہ آہِستہ چَلتا رَہا اَور ایک لَمحہ بھی نَہ رُکا۔",
                    romanForTts = "Magar kachhuway ne himmat na haari, woh aahista aahista chalta raha aur aik lamha bhi na ruka.",
                    english = "Step by step, the tortoise kept going past the sleeping hare without ever stopping."
                ),
                StoryLine(
                    urdu = "جب خرگوش جاگا تو سورج ڈھل رہا تھا؛ وہ گھبرا کر تیزی سے دوڑا۔",
                    ttsUrdu = "جَب خَرگوش جاگا تو سُورَج ڈھَل رَہا تھا؛ وہ گھَبرا کَر تیزی سے دَوڑا۔",
                    romanForTts = "Jab khargosh jaaga to sooraj dhal raha tha; woh ghabra kar tezi se daura.",
                    english = "When the hare finally woke up, the sun was low and he sprinted as fast as he could!"
                ),
                StoryLine(
                    urdu = "مگر کچھوا پہلے ہی منزل پر پہنچ چکا تھا اور سب دوست خوشی سے تالیاں بجا رہے تھے۔",
                    ttsUrdu = "مَگَر کَچھوا پَہلے ہی مَنزِل پَر پَہُنچ چُکا تھا اَور سَب دوست خُوشی سے تالِیاں بَجا رَہے تھے۔",
                    romanForTts = "Magar kachhuwa pehlay hi manzil par pohanch chuka tha aur sab dost khushi se taaliyan baja rahay thay.",
                    english = "Too late! The tortoise had already crossed the finish line to everyone’s cheers."
                )
            ),
            moralUrdu = "لگاتار محنت کرنے والا ہمیشہ جیتتا ہے۔",
            moralTtsUrdu = "لَگاتار مِحنت کَرنے والا ہَمیشہ جیتتا ہے۔",
            moralRomanForTts = "Lagataar mehnat karnay wala hamesha jeetta hai.",
            englishMoral = "Slow and steady wins the race.",
            vocabulary = listOf(
                StoryVocabWord("race_v1", "کچھوا", "کَچھوا", "Tortoise", "Kachhuwa", "کچھوا آہستہ چلتا ہے۔", "کَچھوا آہِستہ چَلتا ہے۔", "The tortoise walks slowly.", "🐢"),
                StoryVocabWord("race_v2", "خرگوش", "خَرگوش", "Hare", "Khargosh", "خرگوش تیز دوڑتا ہے۔", "خَرگوش تیز دَوڑتا ہے۔", "The hare runs fast.", "🐇"),
                StoryVocabWord("race_v3", "دوڑ", "دَوڑ", "Race", "Daur", "بچوں نے پارک میں دوڑ لگائی۔", "بَچّوں نے پارک میں دَوڑ لَگائی۔", "The kids had a race in the park.", "🏁"),
                StoryVocabWord("race_v4", "درخت", "دَرَخت", "Tree", "Darakht", "درخت پر ہرے پتے ہیں۔", "دَرَخت پَر ہَرے پَتّے ہیں۔", "The tree has green leaves.", "🌳"),
                StoryVocabWord("race_v5", "جیت", "جیت", "Win", "Jeet", "محنت سے جیت ملتی ہے۔", "مِحنت سے جیت مِلتی ہے۔", "Hard work brings a win.", "🏆")
            ),
            question = StoryQuestion(
                promptUrdu = "کچھوا اور خرگوش کی دوڑ کون جیتا؟",
                promptEnglish = "Who won the race?",
                optionsUrdu = listOf("خرگوش", "کچھوا", "شیر"),
                optionsEnglish = listOf("The hare", "The tortoise", "The lion"),
                correctIndex = 1
            )
        ),
        StoryLesson(
            id = "story_lion_mouse",
            titleUrdu = "شیر اور چوہا",
            subtitleUrdu = "سبق آموز کہانی • نیکی اور مدد",
            englishTitle = "The Lion and the Mouse",
            englishSubtitle = "General Story • Kindness Counts",
            emoji = "🦁",
            colorHex = 0xFFE11D48,
            category = StoryCategory.GENERAL,
            lines = listOf(
                StoryLine(
                    urdu = "ایک گھنے جنگل میں بڑا شیر دوپہر کو درخت کے نیچے سو رہا تھا۔",
                    ttsUrdu = "ایک گھَنے جَنگَل میں بَڑا شیر دوپَہر کو دَرَخت کے نیچے سو رَہا تھا۔",
                    romanForTts = "Aik ghanay jungle mein bara sher dopehar ko darakht ke neechay so raha tha.",
                    english = "In a leafy forest, a mighty lion was sleeping under a cool tree."
                ),
                StoryLine(
                    urdu = "ایک ننھا چوہا اچھلتا کودتا آیا اور شیر کی پیٹھ پر کھیلنے لگا۔",
                    ttsUrdu = "ایک نَنھا چُوہا اُچھَلتا کُودتا آیا اَور شیر کی پیٹھ پَر کھیلنے لَگا۔",
                    romanForTts = "Aik nanha chooha uchhalta koodta aaya aur sher ki peeth par khelne laga.",
                    english = "A playful little mouse scampered right across the lion’s nose and back."
                ),
                StoryLine(
                    urdu = "شیر جاگ اٹھا اور غصے میں چوہے کو اپنے بڑے پنجے میں پکڑ لیا۔",
                    ttsUrdu = "شیر جاگ اُٹھا اَور غُصّے میں چُوہے کو اَپنے بَڑے پَنجے میں پَکڑ لِیا۔",
                    romanForTts = "Sher jaag utha aur ghussay mein choohay ko apnay baray panjay mein pakar liya.",
                    english = "The lion woke up with a rumble and caught the tiny mouse under his big paw."
                ),
                StoryLine(
                    urdu = "چوہے نے ڈر کر کہا، مجھے معاف کر دیجیے، ایک دن میں بھی آپ کے کام آؤں گا۔",
                    ttsUrdu = "چُوہے نے ڈَر کَر کَہا، مُجھے مُعاف کَر دیجیے، ایک دِن مَیں بھی آپ کے کام آؤں گا۔",
                    romanForTts = "Choohay ne dar kar kaha, mujhay maaf kar dijiye, aik din main bhi aap ke kaam aaoon ga.",
                    english = "“Please forgive me!” squeaked the mouse. “One day, I will help you too!”"
                ),
                StoryLine(
                    urdu = "شیر مسکرایا اور اس نے رحم کھا کر ننھے چوہے کو آزاد کر دیا۔",
                    ttsUrdu = "شیر مُسکُرایا اَور اُس نے رَحم کھا کَر نَنھے چُوہے کو آزاد کَر دِیا۔",
                    romanForTts = "Sher muskuraya aur us ne rehm kha kar nanhay choohay ko azaad kar diya.",
                    english = "The lion smiled at such a tiny friend, felt kind, and gently let him go."
                ),
                StoryLine(
                    urdu = "کچھ دن بعد شیر شکاری کے ایک مضبوط جال میں پھنس کر دھاڑنے لگا۔",
                    ttsUrdu = "کُچھ دِن بَعد شیر شِکاری کے ایک مَضبوط جال میں پھَنس کَر دھاڑنے لَگا۔",
                    romanForTts = "Kuch din baad sher shikaari ke aik mazboot jaal mein phans kar dhaarhne laga.",
                    english = "A few days later, the lion got caught in a hunter’s strong net and roared for help."
                ),
                StoryLine(
                    urdu = "چوہے نے اس کی آواز سنی تو دوڑ کر آیا اور تیز دانتوں سے جال کتر دیا۔",
                    ttsUrdu = "چُوہے نے اُس کی آواز سُنی تو دَوڑ کَر آیا اَور تیز دانتوں سے جال کُتَر دِیا۔",
                    romanForTts = "Choohay ne us ki awaaz suni to daur kar aaya aur tez daanton se jaal kutar diya.",
                    english = "The mouse heard him, rushed over, and nibbled the thick ropes with his sharp teeth."
                ),
                StoryLine(
                    urdu = "شیر آزاد ہو گیا اور دونوں سچے دوست بن کر خوشی سے رہنے لگے۔",
                    ttsUrdu = "شیر آزاد ہو گَیا اَور دونوں سَچّے دوست بَن کَر خُوشی سے رَہنے لَگے۔",
                    romanForTts = "Sher azaad ho gaya aur donon sachay dost ban kar khushi se rehnay lagay.",
                    english = "The net fell open, and from that day on the lion and mouse were the very best of friends!"
                )
            ),
            moralUrdu = "نیکی کا بدلہ نیکی ہوتا ہے، کسی کو کمزور نہ سمجھیں۔",
            moralTtsUrdu = "نیکی کا بَدلہ نیکی ہوتا ہے، کِسی کو کَمزور نَہ سَمجھیں۔",
            moralRomanForTts = "Neki ka badla neki hota hai, kisi ko kamzor na samjhein.",
            englishMoral = "Even a small friend can be a big helper.",
            vocabulary = listOf(
                StoryVocabWord("lion_v1", "شیر", "شیر", "Lion", "Sher", "شیر جنگل کا بادشاہ ہے۔", "شیر جَنگَل کا بادشاہ ہے۔", "The lion is the king of the forest.", "🦁"),
                StoryVocabWord("lion_v2", "چوہا", "چُوہا", "Mouse", "Chooha", "ننھا چوہا بہت ہوشیار تھا۔", "نَنھا چُوہا بَہُت ہوشیار تھا۔", "The tiny mouse was very clever.", "🐭"),
                StoryVocabWord("lion_v3", "جنگل", "جَنگَل", "Forest", "Jungle", "جنگل میں بہت سے درخت ہیں۔", "جَنگَل میں بَہُت سے دَرَخت ہیں۔", "There are many trees in the forest.", "🌲"),
                StoryVocabWord("lion_v4", "جال", "جال", "Net", "Jaal", "چوہے نے جال کتر دیا۔", "چُوہے نے جال کُتَر دِیا۔", "The mouse chewed through the net.", "🕸️"),
                StoryVocabWord("lion_v5", "معاف", "مُعاف", "Forgive", "Maaf", "غلطی پر معاف کر دینا اچھا ہے۔", "غَلَطی پَر مُعاف کَر دینا اَچّھا ہے۔", "It is kind to forgive mistakes.", "💛")
            ),
            question = StoryQuestion(
                promptUrdu = "شیر کو شکاری کے جال سے کس نے آزاد کیا؟",
                promptEnglish = "Who freed the lion from the net?",
                optionsUrdu = listOf("ننھے چوہے نے", "خرگوش نے", "کوے نے"),
                optionsEnglish = listOf("The little mouse", "The hare", "The crow"),
                correctIndex = 0
            )
        ),
        StoryLesson(
            id = "story_truthful_boy",
            titleUrdu = "سچائی کا انعام",
            subtitleUrdu = "سبق آموز کہانی • سچ بولنے کی برکت",
            englishTitle = "The Reward of Truth",
            englishSubtitle = "General Story • Always Be Honest",
            emoji = "🌟",
            colorHex = 0xFF8E24AA,
            category = StoryCategory.GENERAL,
            lines = listOf(
                StoryLine(
                    urdu = "بلال ایک بہت پیارا، ہنس مکھ اور سچا لڑکا تھا۔",
                    ttsUrdu = "بِلال ایک بَہُت پیارا، ہَنس مُکھ اَور سَچّا لَڑکا تھا۔",
                    romanForTts = "Bilal aik bohat pyara, hans mukh aur sacha larka tha.",
                    english = "Bilal was a cheerful boy who always tried to do the right thing."
                ),
                StoryLine(
                    urdu = "ایک دوپہر وہ باورچی خانے میں پانی لینے گیا تو اس کے ہاتھ سے گلاس پھسل گیا۔",
                    ttsUrdu = "ایک دوپَہر وہ باوَرچی خانے میں پانی لینے گَیا تو اُس کے ہاتھ سے گِلاس پھِسَل گَیا۔",
                    romanForTts = "Aik dopehar woh bawarchi khanay mein paani lenay gaya to us ke haath se glass phisal gaya.",
                    english = "One afternoon, as he poured water, a glass slipped right out of his hand."
                ),
                StoryLine(
                    urdu = "چھناک کی آواز آئی اور شیشے کا گلاس فرش پر ٹوٹ کر بکھر گیا۔",
                    ttsUrdu = "چھَناک کی آواز آئی اَور شیشے کا گِلاس فَرش پَر ٹوٹ کَر بِکھَر گَیا۔",
                    romanForTts = "Chhanaak ki awaaz aayi aur sheeshay ka glass farsh par toot kar bikhar gaya.",
                    english = "Crash! The glass shattered into shiny pieces on the kitchen floor."
                ),
                StoryLine(
                    urdu = "بلال پہلے تو ڈر گیا اور سوچنے لگا کہ کہیں امی ناراض نہ ہوں۔",
                    ttsUrdu = "بِلال پَہلے تو ڈَر گَیا اَور سوچنے لَگا کِہ کَہیں اَمّی ناراض نَہ ہوں۔",
                    romanForTts = "Bilal pehlay to dar gaya aur sochne laga ke kahein Ammi naraaz na hon.",
                    english = "At first, Bilal felt scared and wondered if Mom would be upset."
                ),
                StoryLine(
                    urdu = "مگر اسے یاد آیا کہ جھوٹ بولنا بری بات ہے اور سچ میں برکت ہے۔",
                    ttsUrdu = "مَگَر اُسے یاد آیا کِہ جھوٹ بولنا بُری بات ہے اَور سَچ میں بَرکَت ہے۔",
                    romanForTts = "Magar usay yaad aaya ke jhoot bolna buri baat hai aur sach mein barakah hai.",
                    english = "Then he remembered: hiding a mistake is wrong, and honesty is always best."
                ),
                StoryLine(
                    urdu = "وہ سیدھا امی جان کے پاس گیا اور ہمت کر کے سچ سچ بتا دیا۔",
                    ttsUrdu = "وہ سیدھا اَمّی جان کے پاس گَیا اَور ہِمَّت کَر کے سَچ سَچ بَتا دِیا۔",
                    romanForTts = "Woh seedha Ammi jaan ke paas gaya aur himmat kar ke sach sach bata diya.",
                    english = "He walked straight to his mother, took a deep breath, and told the whole truth."
                ),
                StoryLine(
                    urdu = "امی جان نے پیار سے اسے گلے لگایا اور شیشے کے ٹکڑے سمیٹ دیے۔",
                    ttsUrdu = "اَمّی جان نے پیار سے اُسے گَلے لَگایا اَور شیشے کے ٹُکڑے سَمیٹ دِیے۔",
                    romanForTts = "Ammi jaan ne pyaar se usay galay lagaya aur sheeshay ke tukray samait diye.",
                    english = "His mother gave him a warm hug and safely swept up the broken pieces."
                ),
                StoryLine(
                    urdu = "انہوں نے کہا، مجھے اپنے سچے بیٹے پر فخر ہے؛ بلال کا دل سکون سے بھر گیا۔",
                    ttsUrdu = "اُنہوں نے کَہا، مُجھے اَپنے سَچّے بیٹے پَر فَخر ہے؛ بِلال کا دِل سُکون سے بھَر گَیا۔",
                    romanForTts = "Unhon ne kaha, mujhay apnay sachay betay par fakhr hai; Bilal ka dil sukoon se bhar gaya.",
                    english = "“I am so proud of your honesty!” she said, and Bilal’s heart felt light and happy."
                )
            ),
            moralUrdu = "ہمیشہ سچ بولنا چاہیے، سچ بولنے والے کی سب عزت کرتے ہیں۔",
            moralTtsUrdu = "ہَمیشہ سَچ بولنا چاہِیے، سَچ بولنے والے کی سَب عِزَّت کَرتے ہیں۔",
            moralRomanForTts = "Hamesha sach bolna chahiye, sach bolnay walay ki sab izzat kartay hain.",
            englishMoral = "Always speak the truth; everyone trusts honest children.",
            vocabulary = listOf(
                StoryVocabWord("truth_v1", "سچ", "سَچ", "Truth", "Sach", "ہمیشہ سچ بولنا چاہیے۔", "ہَمیشہ سَچ بولنا چاہِیے۔", "We should always tell the truth.", "✨"),
                StoryVocabWord("truth_v2", "گلاس", "گِلاس", "Glass", "Glass", "براہِ کرم مجھے ایک گلاس پانی دیجیے۔", "بَراہِ کَرَم مُجھے ایک گِلاس پانی دیجیے۔", "Please give me a glass of water.", "🥛"),
                StoryVocabWord("truth_v3", "گھر", "گھَر", "Home", "Ghar", "میرا گھر صاف ستھرا ہے۔", "میرا گھَر صاف سُتھرا ہے۔", "My home is clean and neat.", "🏠"),
                StoryVocabWord("truth_v4", "خوش", "خُوش", "Happy", "Khush", "سچ سن کر سب خوش ہوتے ہیں۔", "سَچ سُن کَر سَب خُوش ہوتے ہیں۔", "Everyone feels happy with honesty.", "😊"),
                StoryVocabWord("truth_v5", "پیار", "پیار", "Love", "Pyaar", "امی جان مجھ سے بہت پیار کرتی ہیں۔", "اَمّی جان مُجھ سے بَہُت پیار کَرتی ہیں۔", "Mom loves me very much.", "❤️")
            ),
            question = StoryQuestion(
                promptUrdu = "گلاس ٹوٹنے پر بلال نے کیا کیا؟",
                promptEnglish = "What did Bilal do after the glass broke?",
                optionsUrdu = listOf("جھوٹ بولا", "سچ بتا دیا", "چھپ کر بیٹھ گیا"),
                optionsEnglish = listOf("Told a lie", "Told the truth", "Hid quietly"),
                correctIndex = 1
            )
        ),
        StoryLesson(
            id = "story_ant_dove",
            titleUrdu = "چیونٹی اور فاختہ",
            subtitleUrdu = "سبق آموز کہانی • ایک دوسرے کی مدد",
            englishTitle = "The Ant and the Dove",
            englishSubtitle = "General Story • Helping Friends",
            emoji = "🕊️",
            colorHex = 0xFF0D9488,
            category = StoryCategory.GENERAL,
            lines = listOf(
                StoryLine(
                    urdu = "ایک خوشگوار صبح ایک ننھی چیونٹی ٹھنڈے چشمے پر پانی پینے گئی۔",
                    ttsUrdu = "ایک خُوشگوار صُبح ایک نَنھی چیونٹی ٹھَنڈے چَشمے پَر پانی پینے گَئی۔",
                    romanForTts = "Aik khushgawaar subah aik nanhi chyunti thanday chashmay par paani peenay gayi.",
                    english = "One sunny morning, a tiny ant went to a clear stream for a cool drink."
                ),
                StoryLine(
                    urdu = "اچانک اس کا پاؤں پھسل گیا اور وہ بہتے پانی میں گر کر ڈوبنے لگی۔",
                    ttsUrdu = "اَچانَک اُس کا پاؤں پھِسَل گَیا اَور وہ بَہتے پانی میں گِر کَر ڈُوبنے لَگی۔",
                    romanForTts = "Achanak us ka paon phisal gaya aur woh behtay paani mein gir kar doobnay lagi.",
                    english = "Suddenly, her tiny foot slipped, and the rushing water swept her away!"
                ),
                StoryLine(
                    urdu = "اوپر درخت کی شاخ پر بیٹھی ایک سفید فاختہ نے اسے فوراً دیکھ لیا۔",
                    ttsUrdu = "اوپَر دَرَخت کی شاخ پَر بیٹھی ایک سُفید فاختہ نے اُسے فَوراً دیکھ لِیا۔",
                    romanForTts = "Oopar darakht ki shaakh par baithi aik sufaid faakhta ne usay fauran dekh liya.",
                    english = "High on a leafy willow branch, a gentle white dove spotted her right away."
                ),
                StoryLine(
                    urdu = "فاختہ نے جلدی سے اپنی چونچ سے ایک بڑا سبز پتا توڑ کر پانی میں گرا دیا۔",
                    ttsUrdu = "فاختہ نے جَلدی سے اَپنی چونچ سے ایک بَڑا سَبز پَتّا توڑ کَر پانی میں گِرا دِیا۔",
                    romanForTts = "Faakhta ne jaldi se apni chonch se aik bara sabz patta tor kar paani mein gira diya.",
                    english = "Quick as a blink, the dove dropped a wide green leaf gently into the stream."
                ),
                StoryLine(
                    urdu = "چیونٹی ہمت کر کے پتے پر چڑھ گئی اور محفوظ ہو کر کنارے پر آ نکلی۔",
                    ttsUrdu = "چیونٹی ہِمَّت کَر کے پَتّے پَر چَڑھ گَئی اَور مَحفوظ ہو کَر کِنارے پَر آ نِکلی۔",
                    romanForTts = "Chyunti himmat kar ke pattay par charh gayi aur mehfooz ho kar kinaaray par aa nikli.",
                    english = "The ant climbed onto the little leaf boat and floated safely back to dry grass."
                ),
                StoryLine(
                    urdu = "کچھ دن بعد ایک شکاری نے فاختہ کو پکڑنے کے لیے خاموشی سے نشانہ باندھا۔",
                    ttsUrdu = "کُچھ دِن بَعد ایک شِکاری نے فاختہ کو پَکڑنے کے لِیے خاموشی سے نِشانہ باندھا۔",
                    romanForTts = "Kuch din baad aik shikaari ne faakhta ko pakarnay ke liye khaamoshi se nishaana baandha.",
                    english = "A few days later, a hunter crept quietly beneath the tree aiming at the dove."
                ),
                StoryLine(
                    urdu = "چیونٹی نے جلدی سے جا کر شکاری کے پاؤں پر کاٹ لیا، جس سے اس کا نشانہ خطا ہو گیا۔",
                    ttsUrdu = "چیونٹی نے جَلدی سے جا کَر شِکاری کے پاؤں پَر کاٹ لِیا، جِس سے اُس کا نِشانہ خَطا ہو گَیا۔",
                    romanForTts = "Chyunti ne jaldi se ja kar shikaari ke paon par kaat liya, jis se us ka nishaana khata ho gaya.",
                    english = "The brave little ant hurried over and nipped the hunter’s ankle just in time!"
                ),
                StoryLine(
                    urdu = "فاختہ فوراً اڑ کر بچ گئی اور دونوں سچے دوستوں نے ایک دوسرے کا شکریہ ادا کیا۔",
                    ttsUrdu = "فاختہ فَوراً اُڑ کَر بَچ گَئی اَور دونوں سَچّے دوستوں نے ایک دُوسرے کا شُکریہ اَدا کِیا۔",
                    romanForTts = "Faakhta fauran ur kar bach gayi aur donon sachay doston ne aik doosray ka shukriya ada kiya.",
                    english = "The dove flew safely away, and both friends thanked each other with happy hearts!"
                )
            ),
            moralUrdu = "ایک نیکی کا بدلہ ہمیشہ دوسری نیکی سے ملتا ہے۔",
            moralTtsUrdu = "ایک نیکی کا بَدلہ ہَمیشہ دُوسری نیکی سے مِلتا ہے۔",
            moralRomanForTts = "Aik neki ka badla hamesha doosri neki se milta hai.",
            englishMoral = "One kind deed always brings another kind deed in return.",
            vocabulary = listOf(
                StoryVocabWord("ant_v1", "چیونٹی", "چیونٹی", "Ant", "Chyunti", "ننھی چیونٹی بڑی محنت سے کام کرتی ہے۔", "نَنھی چیونٹی بَڑی مِحنت سے کام کَرتی ہے۔", "The tiny ant works hard.", "🐜"),
                StoryVocabWord("ant_v2", "فاختہ", "فاختہ", "Dove", "Faakhta", "سفید فاختہ امن کی نشانی ہے۔", "سُفید فاختہ اَمن کی نِشانی ہے۔", "A white dove is a sign of peace.", "🕊️"),
                StoryVocabWord("ant_v3", "پتا", "پَتّا", "Leaf", "Patta", "سبز پتا پانی پر تیر رہا تھا۔", "سَبز پَتّا پانی پَر تیر رَہا تھا۔", "The green leaf floated on the water.", "🍃"),
                StoryVocabWord("ant_v4", "شکاری", "شِکاری", "Hunter", "Shikaari", "شکاری جنگل میں آیا تھا۔", "شِکاری جَنگَل میں آیا تھا۔", "The hunter walked into the forest.", "🏹"),
                StoryVocabWord("ant_v5", "مدد", "مَدَد", "Help", "Madad", "ہمیں دوستوں کی مدد کرنی چاہیے۔", "ہَمیں دوستوں کی مَدَد کَرنی چاہِیے۔", "We should help our friends.", "🤝")
            ),
            question = StoryQuestion(
                promptUrdu = "فاختہ نے چیونٹی کو بچانے کے لیے پانی میں کیا گرایا؟",
                promptEnglish = "What did the dove drop to save the ant?",
                optionsUrdu = listOf("ایک سبز پتا", "ایک پتھر", "ایک پھول"),
                optionsEnglish = listOf("A green leaf", "A stone", "A flower"),
                correctIndex = 0
            )
        ),
        StoryLesson(
            id = "story_honest_woodcutter",
            titleUrdu = "ایماندار لکڑہارا",
            subtitleUrdu = "سبق آموز کہانی • ایمانداری کا انعام",
            englishTitle = "The Honest Woodcutter",
            englishSubtitle = "General Story • Honesty Pays",
            emoji = "🪓",
            colorHex = 0xFFB45309,
            category = StoryCategory.GENERAL,
            lines = listOf(
                StoryLine(
                    urdu = "ایک غریب مگر ایماندار لکڑہارا روز جنگل سے لکڑیاں کاٹ کر گھر چلاتا تھا۔",
                    ttsUrdu = "ایک غَریب مَگَر ایماندار لَکڑہارا روز جَنگَل سے لَکڑِیاں کاٹ کَر گھَر چَلاتا تھا۔",
                    romanForTts = "Aik ghareeb magar imaandaar lakarhaara roz jungle se lakriyan kaat kar ghar chalaata tha.",
                    english = "A kind and honest woodcutter worked every day beside a peaceful forest river."
                ),
                StoryLine(
                    urdu = "ایک صبح لکڑیاں کاٹتے ہوئے اس کی لوہے کی کلہاڑی پانی میں گر گئی۔",
                    ttsUrdu = "ایک صُبح لَکڑِیاں کاٹتے ہُوئے اُس کی لوہے کی کُلہاڑی پانی میں گِر گَئی۔",
                    romanForTts = "Aik subah lakriyan kaattay huay us ki lohay ki kulhaari paani mein gir gayi.",
                    english = "One morning, his plain iron axe slipped and splashed into the deep blue stream."
                ),
                StoryLine(
                    urdu = "پانی بہت گہرا تھا؛ وہ کنارے بیٹھ کر اداسی سے دعا مانگنے لگا۔",
                    ttsUrdu = "پانی بَہُت گَہرا تھا؛ وہ کِنارے بیٹھ کَر اُداسی سے دُعا مانگنے لَگا۔",
                    romanForTts = "Paani bohat gehra tha; woh kinaaray baith kar udaasi se dua maangnay laga.",
                    english = "The water was too deep to reach, so he sat on a mossy stone feeling very sad."
                ),
                StoryLine(
                    urdu = "اچانک پانی سے چمکدار روشنی ابھری اور سونے کی ایک خوبصورت کلہاڑی نظر آئی۔",
                    ttsUrdu = "اَچانَک پانی سے چَمَکدار روشنی اُبھری اَور سونے کی ایک خُوبصورَت کُلہاڑی نَظَر آئی۔",
                    romanForTts = "Achanak paani se chamakdaar roshni ubhri aur sonay ki aik khoobsurat kulhaari nazar aayi.",
                    english = "Then a shimmering golden axe appeared beside the ripples — bright as sunshine!"
                ),
                StoryLine(
                    urdu = "لکڑہارے نے فوراً انکار کیا اور کہا، نہیں، یہ سونے کی کلہاڑی میری نہیں ہے۔",
                    ttsUrdu = "لَکڑہارے نے فَوراً اِنکار کِیا اَور کَہا، نَہیں، یِہ سونے کی کُلہاڑی میری نَہیں ہے۔",
                    romanForTts = "Lakarhaaray ne fauran inkaar kiya aur kaha, nahin, yeh sonay ki kulhaari meri nahin hai.",
                    english = "The woodcutter shook his head honestly: “No, thank you — that golden axe is not mine.”"
                ),
                StoryLine(
                    urdu = "اس کے بعد چاندی کی کلہاڑی سامنے آئی، مگر اس نے اسے بھی سچائی سے واپس کر دیا۔",
                    ttsUrdu = "اُس کے بَعد چاندی کی کُلہاڑی سامنے آئی، مَگَر اُس نے اُسے بھی سَچّائی سے واپَس کَر دِیا۔",
                    romanForTts = "Us ke baad chaandi ki kulhaari saamnay aayi, magar us ne usay bhi sachayi se waapas kar diya.",
                    english = "Next came a gleaming silver axe, yet once again he spoke the truth and declined."
                ),
                StoryLine(
                    urdu = "آخر میں اس کی اپنی پرانی لوہے کی کلہاڑی نکلی تو وہ خوشی سے کھل اٹھا۔",
                    ttsUrdu = "آخِر میں اُس کی اَپنی پُرانی لوہے کی کُلہاڑی نِکلی تو وہ خُوشی سے کھِل اُٹھا۔",
                    romanForTts = "Aakhir mein us ki apni puraani lohay ki kulhaari nikli to woh khushi se khil utha.",
                    english = "At last his simple iron axe appeared, and his face lit up with a joyful smile!"
                ),
                StoryLine(
                    urdu = "اس کی ایمانداری پر اسے تینوں کلہاڑیاں انعام میں ملیں اور وہ شکر کرتا ہوا گھر لوٹ گیا۔",
                    ttsUrdu = "اُس کی ایمانداری پَر اُسے تینوں کُلہاڑِیاں اِنعام میں مِلِیں اَور وہ شُکر کَرتا ہُوا گھَر لوٹ گَیا۔",
                    romanForTts = "Us ki imaandaari par usay teenon kulhaariyan inaam mein milein aur woh shukr karta hua ghar laut gaya.",
                    english = "For his great honesty, he was gifted all three axes and went home thanking Allah!"
                )
            ),
            moralUrdu = "ایمانداری سب سے بڑی دولت ہے، اس کا انعام ہمیشہ اچھا ملتا ہے۔",
            moralTtsUrdu = "ایمانداری سَب سے بَڑی دَولَت ہے، اِس کا اِنعام ہَمیشہ اَچّھا مِلتا ہے۔",
            moralRomanForTts = "Imaandaari sab se bari daulat hai, is ka inaam hamesha acha milta hai.",
            englishMoral = "Honesty is the greatest treasure and always brings reward.",
            vocabulary = listOf(
                StoryVocabWord("wood_v1", "لکڑہارا", "لَکڑہارا", "Woodcutter", "Lakarhaara", "لکڑہارا بہت ایماندار تھا۔", "لَکڑہارا بَہُت ایماندار تھا۔", "The woodcutter was very honest.", "🧑‍🌾"),
                StoryVocabWord("wood_v2", "کلہاڑی", "کُلہاڑی", "Axe", "Kulhaari", "کلہاڑی پانی میں گر گئی تھی۔", "کُلہاڑی پانی میں گِر گَئی تھی۔", "The axe fell into the river.", "🪓"),
                StoryVocabWord("wood_v3", "سونا", "سونا", "Gold", "Sona", "سونے کی کلہاڑی چمک رہی تھی۔", "سونے کی کُلہاڑی چَمَک رَہی تھی۔", "The golden axe shone brightly.", "🥇"),
                StoryVocabWord("wood_v4", "چاندی", "چاندی", "Silver", "Chaandi", "چاندی کی کلہاڑی خوب چمکتی ہے۔", "چاندی کی کُلہاڑی خُوب چَمَکتی ہے۔", "The silver axe sparkles cleanly.", "🥈"),
                StoryVocabWord("wood_v5", "ایمانداری", "ایمانداری", "Honesty", "Imaandaari", "ایمانداری سے دل خوش رہتا ہے۔", "ایمانداری سے دِل خُوش رَہتا ہے۔", "Honesty keeps our hearts happy.", "💎")
            ),
            question = StoryQuestion(
                promptUrdu = "لکڑہارے کو تینوں کلہاڑیاں کیوں ملیں؟",
                promptEnglish = "Why did the woodcutter receive all three axes?",
                optionsUrdu = listOf("اس کی ایمانداری پر", "وہ بہت تیز دوڑا", "وہ رو رہا تھا"),
                optionsEnglish = listOf("Because of his honesty", "He ran very fast", "He was crying"),
                correctIndex = 0
            )
        ),
        StoryLesson(
            id = "story_beach_starfish",
            titleUrdu = "ساحل کا ننھا مددگار",
            subtitleUrdu = "سبق آموز کہانی • چھوٹی کوشش بڑی نیکی",
            englishTitle = "The Little Beach Helper",
            englishSubtitle = "General Story • Every Bit Counts",
            emoji = "⭐",
            colorHex = 0xFF0284C7,
            category = StoryCategory.GENERAL,
            lines = listOf(
                StoryLine(
                    urdu = "ایک ٹھنڈی صبح سعد اپنے ابو کے ساتھ سمندر کے خوبصورت ساحل پر سیر کے لیے گیا۔",
                    ttsUrdu = "ایک ٹھَنڈی صُبح سَعد اَپنے اَبّو کے ساتھ سَمُندَر کے خُوبصورَت ساحِل پَر سَیر کے لِیے گَیا۔",
                    romanForTts = "Aik thandi subah Saad apnay Abbu ke saath samundar ke khoobsurat sahil par sair ke liye gaya.",
                    english = "One breezy morning, Saad walked along the golden beach with his dad."
                ),
                StoryLine(
                    urdu = "رات کی اونچی لہریں بہت سی ننھی ستارہ مچھلیاں گیلی ریت پر چھوڑ گئی تھیں۔",
                    ttsUrdu = "رات کی اُونچی لَہریں بَہُت سی نَنھی سِتارہ مَچھلِیاں گیلی ریت پَر چھوڑ گَئی تھیں۔",
                    romanForTts = "Raat ki oonchi lehrein bohat si nanhi sitara machhliyan geeli rait par chhor gayi thein.",
                    english = "Overnight, tall waves had left hundreds of little starfish resting on the sand."
                ),
                StoryLine(
                    urdu = "دھوپ تیز ہو رہی تھی، اور سعد کو فکر ہوئی کہ پانی کے بغیر انہیں تکلیف ہو گی۔",
                    ttsUrdu = "دھُوپ تیز ہو رَہی تھی، اَور سَعد کو فِکر ہُوئی کِہ پانی کے بَغَیر اُنہیں تَکلیف ہو گی۔",
                    romanForTts = "Dhoop tez ho rahi thi, aur Saad ko fikr hui ke paani ke baghair unhein takleef ho gi.",
                    english = "The morning sun was warming up fast, and Saad worried about the little creatures."
                ),
                StoryLine(
                    urdu = "اس نے فوراً ایک نارنجی ستارہ مچھلی پیار سے اٹھائی اور نیلی لہر میں واپس چھوڑ دی۔",
                    ttsUrdu = "اُس نے فَوراً ایک نارَنجی سِتارہ مَچھلی پیار سے اُٹھائی اَور نیلی لَہر میں واپَس چھوڑ دی۔",
                    romanForTts = "Us ne fauran aik naaranji sitara machhli pyaar se uthayi aur neeli lehar mein waapas chhor di.",
                    english = "He gently picked up an orange starfish and set it back into a cool blue wave."
                ),
                StoryLine(
                    urdu = "ابو جان نے مسکرا کر پوچھا، بیٹا ساحل بہت بڑا ہے، سب کو کیسے بچاؤ گے؟",
                    ttsUrdu = "اَبّو جان نے مُسکُرا کَر پُوچھا، بیٹا ساحِل بَہُت بَڑا ہے، سَب کو کَیسے بَچاؤ گے؟",
                    romanForTts = "Abbu jaan ne muskura kar poocha, beta sahil bohat bara hai, sab ko kaisay bachao gay?",
                    english = "Dad smiled softly and asked, “The beach is so huge — can one boy make a difference?”"
                ),
                StoryLine(
                    urdu = "سعد نے ایک اور ستارہ مچھلی پانی میں چھوڑی اور کہا، دیکھیے، اس ایک کی جان تو بچ گئی!",
                    ttsUrdu = "سَعد نے ایک اَور سِتارہ مَچھلی پانی میں چھوڑی اَور کَہا، دیکھیے، اِس ایک کی جان تو بَچ گَئی!",
                    romanForTts = "Saad ne aik aur sitara machhli paani mein chhori aur kaha, dekhiye, is aik ki jaan to bach gayi!",
                    english = "Saad placed another starfish in the water and smiled: “It mattered to this one!”"
                ),
                StoryLine(
                    urdu = "یہ پیاری بات سن کر ابو اور آس پاس کے بچے بھی اس کے ساتھ مل کر مدد کرنے لگے۔",
                    ttsUrdu = "یِہ پیاری بات سُن کَر اَبّو اَور آس پاس کے بَچّے بھی اُس کے ساتھ مِل کَر مَدَد کَرنے لَگے۔",
                    romanForTts = "Yeh pyari baat sun kar Abbu aur aas paas ke bachay bhi us ke saath mil kar madad karnay lagay.",
                    english = "Hearing him, Dad and nearby kids joined in, tossing starfish gently home together!"
                ),
                StoryLine(
                    urdu = "سب کی اس چھوٹی سی کوشش سے درجنوں مچھلیاں واپس سمندر میں پہنچ گئیں اور سعد کا دل خوشی سے بھر گیا۔",
                    ttsUrdu = "سَب کی اِس چھوٹی سی کوشِش سے دَرجَنوں مَچھلِیاں واپَس سَمُندَر میں پَہُنچ گَئیں اَور سَعد کا دِل خُوشی سے بھَر گَیا۔",
                    romanForTts = "Sab ki is chhoti si koshish se darjanon machhliyan waapas samundar mein pohanch gayein aur Saad ka dil khushi se bhar gaya.",
                    english = "Thanks to their little teamwork, dozens swam happily back out into the shining sea!"
                )
            ),
            moralUrdu = "ہر چھوٹی کوشش بڑی نیکی بن سکتی ہے، بس آغاز کریں۔",
            moralTtsUrdu = "ہَر چھوٹی کوشِش بَڑی نیکی بَن سَکتی ہے، بَس آغاز کَریں۔",
            moralRomanForTts = "Har chhoti koshish bari neki ban sakti hai, bas aghaaz karein.",
            englishMoral = "Every small effort matters when you start with kindness.",
            vocabulary = listOf(
                StoryVocabWord("beach_v1", "ساحل", "ساحِل", "Beach", "Sahil", "ساحل کی ریت نرم تھی۔", "ساحِل کی ریت نَرم تھی۔", "The sand on the beach was soft.", "🏖️"),
                StoryVocabWord("beach_v2", "ستارہ", "سِتارہ", "Star", "Sitara", "آسمان اور سمندر دونوں میں ستارے ہیں۔", "آسمان اَور سَمُندَر دونوں میں سِتارے ہیں۔", "There are stars in the sky and sea.", "⭐"),
                StoryVocabWord("beach_v3", "لہر", "لَہر", "Wave", "Lehar", "ٹھنڈی لہر کنارے تک آئی۔", "ٹھَنڈی لَہر کِنارے تَک آئی۔", "A cool wave rolled to the shore.", "🌊"),
                StoryVocabWord("beach_v4", "ریت", "ریت", "Sand", "Rait", "بچے ریت پر کھیل رہے تھے۔", "بَچّے ریت پَر کھیل رَہے تھے۔", "The children played in the sand.", "🏜️"),
                StoryVocabWord("beach_v5", "کوشش", "کوشِش", "Effort", "Koshish", "اچھی کوشش ہمیشہ رنگ لاتی ہے۔", "اَچّھی کوشِش ہَمیشہ رَنگ لاتی ہے۔", "Good effort always brings joy.", "💪")
            ),
            question = StoryQuestion(
                promptUrdu = "سعد نے گیلی ریت سے کیا اٹھا کر پانی میں چھوڑا؟",
                promptEnglish = "What did Saad gently return to the ocean water?",
                optionsUrdu = listOf("ستارہ مچھلیاں", "کاغذ کی کشتیاں", "پتے"),
                optionsEnglish = listOf("Starfish", "Paper boats", "Leaves"),
                correctIndex = 0
            )
        )
    )

    val islamicStories: List<StoryLesson> = listOf(
        StoryLesson(
            id = "islamic_bismillah",
            titleUrdu = "بسم اللہ کی برکت",
            subtitleUrdu = "اسلامی کہانی • اچھے کام کی شروعات",
            englishTitle = "The Blessing of Bismillah",
            englishSubtitle = "Islamic Story • Good Habits",
            emoji = "🌙",
            colorHex = 0xFF0F766E,
            category = StoryCategory.ISLAMIC,
            lines = listOf(
                StoryLine(
                    urdu = "عمر بہت پیارا، فرمانبردار اور سمجھدار بچہ تھا۔",
                    ttsUrdu = "عُمَر بَہُت پیارا، فَرمانبَردار اَور سَمَجھدار بَچّہ تھا۔",
                    romanForTts = "Umar bohat pyara, farmanbardar aur samajhdar bacha tha.",
                    english = "Umar was a sweet, thoughtful boy who loved learning good habits."
                ),
                StoryLine(
                    urdu = "ایک صبح امی نے دسترخوان پر گرم روٹی اور شہد رکھا۔",
                    ttsUrdu = "ایک صُبح اَمّی نے دَستَرخوان پَر گَرم روٹی اَور شَہد رَکھا۔",
                    romanForTts = "Aik subah Ammi ne dastarkhwan par garam roti aur shehad rakha.",
                    english = "One morning, Mom placed warm bread and golden honey on the table."
                ),
                StoryLine(
                    urdu = "عمر جلدی میں کھانے لگا تو ابو جان نے نرمی سے یاد دلایا، پہلے بسم اللہ پڑھیں۔",
                    ttsUrdu = "عُمَر جَلدی میں کھانے لَگا تو اَبّو جان نے نَرمی سے یاد دِلایا، پَہلے بِسمِ اللہ پَڑھیں۔",
                    romanForTts = "Umar jaldi mein khaanay laga to Abbu jaan ne narmi se yaad dilaya, pehlay Bismillah parhein.",
                    english = "As Umar reached eagerly for his food, Dad gently reminded him to say Bismillah."
                ),
                StoryLine(
                    urdu = "عمر نے مسکرا کر ہاتھ دھوئے اور پیاری آواز میں بسم اللہ پڑھی۔",
                    ttsUrdu = "عُمَر نے مُسکُرا کَر ہاتھ دھوئے اَور پیاری آواز میں بِسمِ اللہ پَڑھی۔",
                    romanForTts = "Umar ne muskura kar haath dhoye aur pyari awaaz mein Bismillah parhi.",
                    english = "Umar smiled, washed his hands, and said Bismillah softly and clearly."
                ),
                StoryLine(
                    urdu = "ابو جان نے بتایا کہ ہر کام اللہ کے نام سے شروع کرنے سے برکت اور خیر ملتی ہے۔",
                    ttsUrdu = "اَبّو جان نے بَتایا کِہ ہَر کام اللہ کے نام سے شُروع کَرنے سے بَرکَت اَور خَیر مِلتی ہے۔",
                    romanForTts = "Abbu jaan ne bataya ke har kaam Allah ke naam se shuru karnay se barakah aur khair milti hai.",
                    english = "Dad explained that beginning in Allah’s name brings barakah and peace."
                ),
                StoryLine(
                    urdu = "اس کے بعد عمر کتاب کھولنے، جوتے پہننے اور کھیلنے سے پہلے بھی بسم اللہ پڑھنے لگا۔",
                    ttsUrdu = "اُس کے بَعد عُمَر کِتاب کھولنے، جُوتے پَہَننے اَور کھیلنے سے پَہلے بھی بِسمِ اللہ پَڑھنے لَگا۔",
                    romanForTts = "Us ke baad Umar kitaab kholnay, jootay pehnnay aur khelne se pehlay bhi Bismillah parhnay laga.",
                    english = "Soon, Umar remembered to say Bismillah before reading, tying his shoes, or playing."
                ),
                StoryLine(
                    urdu = "جب کھانا ختم ہوتا تو وہ دونوں ہاتھ اٹھا کر الحمد للہ کہتا تھا۔",
                    ttsUrdu = "جَب کھانا خَتم ہوتا تو وہ دونوں ہاتھ اُٹھا کَر اَلحَمدُ لِلّٰہ کَہتا تھا۔",
                    romanForTts = "Jab khaana khatam hota to woh donon haath utha kar Alhamdulillah kehta tha.",
                    english = "And when he finished eating, he always thanked Allah by saying Alhamdulillah."
                ),
                StoryLine(
                    urdu = "اس اچھی عادت سے عمر کے ہر کام میں سکون اور خوشی بڑھتی گئی۔",
                    ttsUrdu = "اِس اَچّھی عادَت سے عُمَر کے ہَر کام میں سُکون اَور خُوشی بَڑھتی گَئی۔",
                    romanForTts = "Is achi aadat se Umar ke har kaam mein sukoon aur khushi barhti gayi.",
                    english = "That tiny habit filled Umar’s whole day with calm, joy, and blessings."
                )
            ),
            moralUrdu = "ہر اچھا کام بسم اللہ سے شروع کریں اور اللہ کا شکر ادا کریں۔",
            moralTtsUrdu = "ہَر اَچّھا کام بِسمِ اللہ سے شُروع کَریں اَور اللہ کا شُکر اَدا کَریں۔",
            moralRomanForTts = "Har acha kaam Bismillah se shuru karein aur Allah ka shukr ada karein.",
            englishMoral = "Start every good deed with Bismillah and end with Alhamdulillah.",
            vocabulary = listOf(
                StoryVocabWord("bis_v1", "برکت", "بَرکَت", "Blessing", "Barakah", "بسم اللہ پڑھنے سے برکت ہوتی ہے۔", "بِسمِ اللہ پَڑھنے سے بَرکَت ہوتی ہے۔", "Saying Bismillah brings blessing.", "✨"),
                StoryVocabWord("bis_v2", "کھانا", "کھانا", "Food", "Khaana", "کھانا صاف ہاتھوں سے کھائیں۔", "کھانا صاف ہاتھوں سے کھائیں۔", "Eat your food with clean hands.", "🍽️"),
                StoryVocabWord("bis_v3", "پڑھائی", "پَڑھائی", "Study", "Parhai", "مجھے اپنی پڑھائی پسند ہے۔", "مُجھے اَپنی پَڑھائی پَسَند ہے۔", "I love my study time.", "📚"),
                StoryVocabWord("bis_v4", "نام", "نام", "Name", "Naam", "اللہ کے نام سے شروع کریں۔", "اللہ کے نام سے شُروع کَریں۔", "Begin in the name of Allah.", "🌟"),
                StoryVocabWord("bis_v5", "شکر", "شُکر", "Thanks", "Shukr", "نعمتوں پر اللہ کا شکر ادا کریں۔", "نِعمَتوں پَر اللہ کا شُکر اَدا کَریں۔", "Give thanks to Allah for blessings.", "🤲")
            ),
            question = StoryQuestion(
                promptUrdu = "کھانا شروع کرنے سے پہلے کیا پڑھنا چاہیے؟",
                promptEnglish = "What should we say before starting to eat?",
                optionsUrdu = listOf("بسم اللہ", "خدا حافظ", "کچھ نہیں"),
                optionsEnglish = listOf("Bismillah", "Goodbye", "Nothing"),
                correctIndex = 0
            )
        ),
        StoryLesson(
            id = "islamic_kindness_animal",
            titleUrdu = "پیاسے کتے پر رحم",
            subtitleUrdu = "اسلامی کہانی • جانوروں پر مہربانی",
            englishTitle = "Kindness to a Thirsty Dog",
            englishSubtitle = "Islamic Story • Mercy & Compassion",
            emoji = "💧",
            colorHex = 0xFF0284C7,
            category = StoryCategory.ISLAMIC,
            lines = listOf(
                StoryLine(
                    urdu = "سخت گرمی کا دن تھا اور صحرا کی ریت آگ کی طرح تپ رہی تھی۔",
                    ttsUrdu = "سَخت گَرمی کا دِن تھا اَور صَحرا کی ریت آگ کی طَرَح تَپ رَہی تھی۔",
                    romanForTts = "Sakht garmi ka din tha aur sehra ki rait aag ki tarah tap rahi thi.",
                    english = "It was a blazing hot day, and the desert sand warmed beneath the bright sun."
                ),
                StoryLine(
                    urdu = "ایک مسافر لمبے سفر کی وجہ سے پیاسا ہو گیا، اس نے کنویں میں اتر کر پانی پیا اور باہر آیا۔",
                    ttsUrdu = "ایک مُسافِر لَمبے سَفَر کی وَجہ سے پیاسا ہو گَیا، اُس نے کُنویں میں اُتَر کَر پانی پیا اَور باہَر آیا۔",
                    romanForTts = "Aik musafir lambay safar ki wajah se pyasa ho gaya, us ne kunwein mein utar kar paani piya aur bahar aaya.",
                    english = "A tired traveler drank cool water from a deep well and stepped back into the shade."
                ),
                StoryLine(
                    urdu = "باہر اس نے دیکھا کہ ایک کتا شدتِ پیاس سے گیلی مٹی چاٹ رہا ہے۔",
                    ttsUrdu = "باہَر اُس نے دیکھا کِہ ایک کُتّا شِدَّتِ پیاس سے گیلی مِٹّی چاٹ رَہا ہے۔",
                    romanForTts = "Bahar us ne dekha ke aik kutta shiddat-e-pyas se geeli mitti chaat raha hai.",
                    english = "There he saw a poor dog panting hard and licking the damp soil for water."
                ),
                StoryLine(
                    urdu = "مسافر کو فوراً خیال آیا کہ یہ جانور بھی ویسے ہی پیاسا ہے جیسے میں تھا۔",
                    ttsUrdu = "مُسافِر کو فَوراً خَیال آیا کِہ یِہ جانوَر بھی وَیسے ہی پیاسا ہے جَیسے میں تھا۔",
                    romanForTts = "Musafir ko fauran khayal aaya ke yeh jaanwar bhi waisay hi pyasa hai jaisay main tha.",
                    english = "The traveler felt deep mercy: “This little creature is just as thirsty as I was!”"
                ),
                StoryLine(
                    urdu = "اس کے پاس بالٹی نہ تھی، چنانچہ وہ دوبارہ نیچے اترا اور اپنے چمڑے کے جوتے میں پانی بھر لایا۔",
                    ttsUrdu = "اُس کے پاس بالٹی نَہ تھی، چُنانچہ وہ دوبارہ نیچے اُترا اَور اَپنے چَمڑے کے جُوتے میں پانی بھَر لایا۔",
                    romanForTts = "Us ke paas balti na thi, chunanche woh dobara neechay utra aur apnay chamray ke jootay mein paani bhar laya.",
                    english = "He had no bucket, so he climbed back down and filled his leather shoe with fresh water."
                ),
                StoryLine(
                    urdu = "اس نے احتیاط سے پانی اوپر لا کر نرمی سے پیاسے کتے کو پلا دیا۔",
                    ttsUrdu = "اُس نے اِحتِیاط سے پانی اوپَر لا کَر نَرمی سے پیاسے کُتّے کو پِلا دِیا۔",
                    romanForTts = "Us ne ehtiyaat se paani oopar la kar narmi se pyasay kuttay ko pila diya.",
                    english = "Holding it carefully, he climbed up and gently offered the cool drink to the dog."
                ),
                StoryLine(
                    urdu = "کتے نے خوب سیر ہو کر پانی پیا اور آرام سے سانس لینے لگا۔",
                    ttsUrdu = "کُتّے نے خُوب سَیر ہو کَر پانی پیا اَور آرام سے سانس لینے لَگا۔",
                    romanForTts = "Kuttay ne khoob sair ho kar paani piya aur aaram se saans lenay laga.",
                    english = "The grateful dog drank until his thirst was gone and rested peacefully in the shade."
                ),
                StoryLine(
                    urdu = "اللہ تعالیٰ نے مسافر کی اس مہربانی کو بہت پسند فرمایا اور اسے بڑا انعام عطا کیا۔",
                    ttsUrdu = "اللہ تَعالیٰ نے مُسافِر کی اِس مِہربانی کو بَہُت پَسَند فَرمایا اَور اُسے بَڑا اِنعام عَطا کِیا۔",
                    romanForTts = "Allah Ta'ala ne musafir ki is mehrbani ko bohat pasand farmaya aur usay bara inaam ata kiya.",
                    english = "Allah was deeply pleased with this mercy and gave the traveler a great reward!"
                )
            ),
            moralUrdu = "ہر جاندار پر رحم اور مہربانی کرنا اللہ کو بہت پسند ہے۔",
            moralTtsUrdu = "ہَر جاندار پَر رَحم اَور مِہربانی کَرنا اللہ کو بَہُت پَسَند ہے۔",
            moralRomanForTts = "Har jaandaar par rehm aur mehrbani karna Allah ko bohat pasand hai.",
            englishMoral = "Allah loves those who show kindness to all living creatures.",
            vocabulary = listOf(
                StoryVocabWord("kind_v1", "مسافر", "مُسافِر", "Traveler", "Musafir", "مسافر لمبے راستے پر تھا۔", "مُسافِر لَمبے راستے پَر تھا۔", "The traveler walked a long road.", "🚶"),
                StoryVocabWord("kind_v2", "رحم", "رَحم", "Mercy", "Rehm", "جانوروں پر رحم کرنا چاہیے۔", "جانوَروں پَر رَحم کَرنا چاہِیے۔", "We should show mercy to animals.", "💗"),
                StoryVocabWord("kind_v3", "کنواں", "کُنواں", "Well", "Kunwan", "کنویں میں صاف پانی تھا۔", "کُنویں میں صاف پانی تھا۔", "The well had clean water.", "🪣"),
                StoryVocabWord("kind_v4", "نیکی", "نیکی", "Kindness", "Neki", "چھوٹی سی نیکی بھی بڑی ہے۔", "چھوٹی سی نیکی بھی بَڑی ہے۔", "Even a small kindness is great.", "🌟"),
                StoryVocabWord("kind_v5", "ٹھنڈا", "ٹھَنڈا", "Cool", "Thanda", "گرمی میں ٹھنڈا پانی اچھا لگا۔", "گَرمی میں ٹھَنڈا پانی اَچّھا لَگا۔", "The cool water felt nice in the heat.", "🧊")
            ),
            question = StoryQuestion(
                promptUrdu = "مسافر نے پیاسے کتے کے لیے کیا کیا؟",
                promptEnglish = "What did the traveler do for the thirsty dog?",
                optionsUrdu = listOf("پانی پلایا", "چلا گیا", "کچھ نہیں کیا"),
                optionsEnglish = listOf("Gave him water", "Walked away", "Did nothing"),
                correctIndex = 0
            )
        ),
        StoryLesson(
            id = "islamic_prophet_yunus",
            titleUrdu = "حضرت یونس اور مچھلی",
            subtitleUrdu = "اسلامی کہانی • دعا اور صبر",
            englishTitle = "Prophet Yunus and the Whale",
            englishSubtitle = "Islamic Story • Prayer & Patience",
            emoji = "🐋",
            colorHex = 0xFF1D4ED8,
            category = StoryCategory.ISLAMIC,
            lines = listOf(
                StoryLine(
                    urdu = "حضرت یونس علیہ السلام اللہ کے بہت پیارے اور سچے نبی تھے۔",
                    ttsUrdu = "حَضرَت یُونُس عَلیہِ السَّلام اللہ کے بَہُت پیارے اَور سَچّے نَبی تھے۔",
                    romanForTts = "Hazrat Yunus alayhis salam Allah ke bohat pyaray aur sachay nabi thay.",
                    english = "Prophet Yunus was a beloved and gentle prophet of Allah."
                ),
                StoryLine(
                    urdu = "ایک دن وہ لوگوں کو چھوڑ کر کشتی میں سوار ہو کر سمندر پار نکلے۔",
                    ttsUrdu = "ایک دِن وہ لوگوں کو چھوڑ کَر کَشتی میں سَوار ہو کَر سَمُندَر پار نِکلے۔",
                    romanForTts = "Aik din woh logon ko chhor kar kashti mein sawaar ho kar samundar paar niklay.",
                    english = "One day, he boarded a wooden ship sailing across the wide blue sea."
                ),
                StoryLine(
                    urdu = "سمندر کے بیچ تیز ہوا چلی، اونچی لہریں اٹھیں اور طوفان آ گیا۔",
                    ttsUrdu = "سَمُندَر کے بیچ تیز ہَوا چَلی، اُونچی لَہریں اُٹھیں اَور طوفان آ گَیا۔",
                    romanForTts = "Samundar ke beech tez hawa chali, oonchi lehrein uthein aur toofan aa gaya.",
                    english = "Far from shore, fierce winds blew and tall waves tossed the ship."
                ),
                StoryLine(
                    urdu = "کشتی بچانے کے لیے حضرت یونس علیہ السلام کو گہرے سمندر میں اترنا پڑا۔",
                    ttsUrdu = "کَشتی بَچانے کے لِیے حَضرَت یُونُس عَلیہِ السَّلام کو گَہرے سَمُندَر میں اُتَرنا پَڑا۔",
                    romanForTts = "Kashti bachanay ke liye Hazrat Yunus alayhis salam ko gehray samundar mein utarna para.",
                    english = "To help keep the ship safe, Prophet Yunus stepped into the deep sea."
                ),
                StoryLine(
                    urdu = "اللہ کے حکم سے ایک بہت بڑی مچھلی آئی اور انہیں بغیر نقصان پہنچائے نگل گئی۔",
                    ttsUrdu = "اللہ کے حُکم سے ایک بَہُت بَڑی مَچھلی آئی اَور اُنہیں بَغَیر نُقصان پَہُنچائے نِگَل گَئی۔",
                    romanForTts = "Allah ke hukm se aik bohat bari machhli aayi aur unhein baghair nuqsaan pohanchaye nigal gayi.",
                    english = "By Allah’s command, a giant whale swallowed him gently without hurting him."
                ),
                StoryLine(
                    urdu = "اندھیرے میں بھی وہ گھبرائے نہیں، بلکہ انہوں نے سچے دل سے اللہ کو یاد کر کے دعا مانگی۔",
                    ttsUrdu = "اَندھیرے میں بھی وہ گھَبرائے نَہیں، بَلکِہ اُنہوں نے سَچّے دِل سے اللہ کو یاد کَر کے دُعا مانگی۔",
                    romanForTts = "Andheray mein bhi woh ghabraye nahin, balkeh unhon ne sachay dil se Allah ko yaad kar ke dua maangi.",
                    english = "Even inside the dark belly, he stayed calm and prayed sincerely to Allah."
                ),
                StoryLine(
                    urdu = "اللہ نے ان کی دعا سن لی اور مچھلی کو کنارے پر پہنچنے کا حکم دیا۔",
                    ttsUrdu = "اللہ نے اُن کی دُعا سُن لی اَور مَچھلی کو کِنارے پَر پَہُنچنے کا حُکم دِیا۔",
                    romanForTts = "Allah ne un ki dua sun li aur machhli ko kinaaray par pohanchnay ka hukm diya.",
                    english = "Allah heard his heartfelt prayer and guided the great whale straight to shore."
                ),
                StoryLine(
                    urdu = "وہ بحفاظت ساحل پر پہنچ گئے اور انہوں نے دل سے اللہ کا شکر ادا کیا۔",
                    ttsUrdu = "وہ بِحِفاظَت ساحِل پَر پَہُنچ گَئے اَور اُنہوں نے دِل سے اللہ کا شُکر اَدا کِیا۔",
                    romanForTts = "Woh bahifaazat sahil par pohanch gaye aur unhon ne dil se Allah ka shukr ada kiya.",
                    english = "Safely on warm dry sand, Prophet Yunus thanked Allah with all his heart!"
                )
            ),
            moralUrdu = "ہر مشکل میں اللہ کو یاد کریں اور دل سے دعا مانگیں۔",
            moralTtsUrdu = "ہَر مُشکِل میں اللہ کو یاد کَریں اَور دِل سے دُعا مانگیں۔",
            moralRomanForTts = "Har mushkil mein Allah ko yaad karein aur dil se dua maangein.",
            englishMoral = "Remember Allah in hard times and always ask Him for help.",
            vocabulary = listOf(
                StoryVocabWord("yunus_v1", "مچھلی", "مَچھلی", "Fish", "Machhli", "مچھلی پانی میں تیرتی ہے۔", "مَچھلی پانی میں تیرتی ہے۔", "The fish swims in the water.", "🐋"),
                StoryVocabWord("yunus_v2", "سمندر", "سَمُندَر", "Sea", "Samundar", "سمندر بہت بڑا اور نیلا ہے۔", "سَمُندَر بَہُت بَڑا اَور نیلا ہے۔", "The sea is huge and blue.", "🌊"),
                StoryVocabWord("yunus_v3", "کشتی", "کَشتی", "Boat", "Kashti", "کشتی پانی پر چلتی ہے۔", "کَشتی پانی پَر چَلتی ہے۔", "The boat sails on the water.", "⛵"),
                StoryVocabWord("yunus_v4", "دعا", "دُعا", "Prayer", "Dua", "ہم روز اللہ سے دعا مانگتے ہیں۔", "ہَم روز اللہ سے دُعا مانگتے ہیں۔", "We make prayer to Allah every day.", "🤲"),
                StoryVocabWord("yunus_v5", "محفوظ", "مَحفوظ", "Safe", "Mehfooz", "اللہ ہمیں محفوظ رکھتا ہے۔", "اللہ ہَمیں مَحفوظ رَکھتا ہے۔", "Allah keeps us safe.", "🛡️")
            ),
            question = StoryQuestion(
                promptUrdu = "حضرت یونس علیہ السلام نے مچھلی کے پیٹ میں کیا کیا؟",
                promptEnglish = "What did Prophet Yunus do inside the big fish?",
                optionsUrdu = listOf("اللہ سے دعا مانگی", "سو گئے", "ناراض ہو گئے"),
                optionsEnglish = listOf("Prayed to Allah", "Fell asleep", "Got upset"),
                correctIndex = 0
            )
        ),
        StoryLesson(
            id = "islamic_prophet_nuh",
            titleUrdu = "حضرت نوح اور کشتی",
            subtitleUrdu = "اسلامی کہانی • اللہ پر بھروسہ",
            englishTitle = "Prophet Nuh and the Ark",
            englishSubtitle = "Islamic Story • Trust in Allah",
            emoji = "⛵",
            colorHex = 0xFF7C3AED,
            category = StoryCategory.ISLAMIC,
            lines = listOf(
                StoryLine(
                    urdu = "بہت پرانے زمانے میں حضرت نوح علیہ السلام لوگوں کو نیکی کی باتیں سکھاتے تھے۔",
                    ttsUrdu = "بَہُت پُرانے زَمانے میں حَضرَت نُوح عَلیہِ السَّلام لوگوں کو نیکی کی باتیں سِکھاتے تھے۔",
                    romanForTts = "Bohat puranay zamaanay mein Hazrat Nuh alayhis salam logon ko neki ki baatein sikhaatay thay.",
                    english = "Long ago, Prophet Nuh gently taught his people to be kind and worship Allah."
                ),
                StoryLine(
                    urdu = "ایک دن اللہ تعالیٰ نے انہیں لکڑی کی ایک بہت بڑی کشتی بنانے کا حکم دیا۔",
                    ttsUrdu = "ایک دِن اللہ تَعالیٰ نے اُنہیں لَکڑی کی ایک بَہُت بَڑی کَشتی بَنانے کا حُکم دِیا۔",
                    romanForTts = "Aik din Allah Ta'ala ne unhein lakri ki aik bohat bari kashti bananay ka hukm diya.",
                    english = "One day, Allah asked him to build a huge, sturdy wooden ark on dry land."
                ),
                StoryLine(
                    urdu = "انہوں نے صبر، لگن اور محنت سے دن رات مضبوط کشتی تیار کی۔",
                    ttsUrdu = "اُنہوں نے صَبر، لَگَن اَور مِحنت سے دِن رات مَضبوط کَشتی تَیّار کی۔",
                    romanForTts = "Unhon ne sabr, lagan aur mehnat se din raat mazboot kashti tayyar ki.",
                    english = "With patience and steady teamwork, he fitted every wooden plank with care."
                ),
                StoryLine(
                    urdu = "جب کشتی تیار ہو گئی تو آسمان پر گھنے بادل چھا گئے اور تیز بارش برسی۔",
                    ttsUrdu = "جَب کَشتی تَیّار ہو گَئی تو آسمان پَر گھَنے بادَل چھا گَئے اَور تیز بارِش بَرسی۔",
                    romanForTts = "Jab kashti tayyar ho gayi to aasmaan par ghanay baadal chha gaye aur tez baarish barsi.",
                    english = "As soon as it was finished, dark clouds gathered and heavy rain poured down."
                ),
                StoryLine(
                    urdu = "تمام ایمان والے خوشی سے بسم اللہ پڑھتے ہوئے کشتی میں سوار ہو گئے۔",
                    ttsUrdu = "تَمام ایمان والے خُوشی سے بِسمِ اللہ پَڑھتے ہُوئے کَشتی میں سَوار ہو گَئے۔",
                    romanForTts = "Tamaam imaan walay khushi se Bismillah parhtay huay kashti mein sawaar ho gaye.",
                    english = "Saying Bismillah, all the believers stepped safely aboard the warm ark."
                ),
                StoryLine(
                    urdu = "ہر جانور اور رنگ برنگے پرندے کا ایک ایک جوڑا بھی کشتی میں سوار ہو گیا۔",
                    ttsUrdu = "ہَر جانوَر اَور رَنگ بَرَنگے پَرِندے کا ایک ایک جوڑا بھی کَشتی میں سَوار ہو گَیا۔",
                    romanForTts = "Har jaanwar aur rang barangay parinday ka aik aik jora bhi kashti mein sawaar ho gaya.",
                    english = "Pairs of gentle animals and colorful birds found cozy shelter inside too."
                ),
                StoryLine(
                    urdu = "کئی دنوں تک کشتی لہروں پر محفوظ تیرتی رہی اور آخرکار بارش رک گئی۔",
                    ttsUrdu = "کَئی دِنوں تَک کَشتی لَہروں پَر مَحفوظ تیرتی رَہی اَور آخِرکار بارِش رُک گَئی۔",
                    romanForTts = "Kayi dinon tak kashti lehron par mehfooz teerti rahi aur aakhirkaar baarish ruk gayi.",
                    english = "The ark floated safely over the calm waters until at last the rain stopped."
                ),
                StoryLine(
                    urdu = "جب سورج نکلا تو سب اللہ کا شکر ادا کرتے ہوئے خشک زمین پر اتر آئے۔",
                    ttsUrdu = "جَب سُورَج نِکَلا تو سَب اللہ کا شُکر اَدا کَرتے ہُوئے خُشک زَمین پَر اُتَر آئے۔",
                    romanForTts = "Jab sooraj nikla to sab Allah ka shukr ada kartay huay khushk zameen par utar aaye.",
                    english = "Beneath a bright rainbow sky, everyone stepped onto dry land thanking Allah!"
                )
            ),
            moralUrdu = "صبر، محنت اور اللہ پر بھروسے سے ہمیشہ خیر ملتی ہے۔",
            moralTtsUrdu = "صَبر، مِحنت اَور اللہ پَر بھَروسے سے ہَمیشہ خَیر مِلتی ہے۔",
            moralRomanForTts = "Sabr, mehnat aur Allah par bharosay se hamesha khair milti hai.",
            englishMoral = "Patience, effort, and trust in Allah always lead to safety.",
            vocabulary = listOf(
                StoryVocabWord("nuh_v1", "بارش", "بارِش", "Rain", "Baarish", "بارش اللہ کی رحمت ہے۔", "بارِش اللہ کی رَحمَت ہے۔", "Rain is a blessing from Allah.", "🌧️"),
                StoryVocabWord("nuh_v2", "صبر", "صَبر", "Patience", "Sabr", "صبر کرنے والے کو انعام ملتا ہے۔", "صَبر کَرنے والے کو اِنعام مِلتا ہے۔", "Patient people receive great reward.", "🕊️"),
                StoryVocabWord("nuh_v3", "جانور", "جانوَر", "Animal", "Jaanwar", "کشتی میں بہت سے جانور تھے۔", "کَشتی میں بَہُت سے جانوَر تھے۔", "There were many animals on the ark.", "🦒"),
                StoryVocabWord("nuh_v4", "پرندہ", "پَرِندہ", "Bird", "Parinda", "پرندہ آسمان میں اڑتا ہے۔", "پَرِندہ آسمان میں اُڑتا ہے۔", "The bird flies high in the sky.", "🕊️"),
                StoryVocabWord("nuh_v5", "زمین", "زَمین", "Earth", "Zameen", "بارش کے بعد زمین سرسبز ہو گئی۔", "بارِش کے بَعد زَمین سَرسَبز ہو گَئی۔", "The earth turned green after the rain.", "🌍")
            ),
            question = StoryQuestion(
                promptUrdu = "حضرت نوح علیہ السلام نے کیا بنایا؟",
                promptEnglish = "What did Prophet Nuh build?",
                optionsUrdu = listOf("ایک بڑی کشتی", "ایک بڑا پل", "ایک محل"),
                optionsEnglish = listOf("A big boat", "A long bridge", "A castle"),
                correctIndex = 0
            )
        ),
        StoryLesson(
            id = "islamic_sharing_dates",
            titleUrdu = "کھجوریں بانٹنے کا انعام",
            subtitleUrdu = "اسلامی کہانی • صدقہ اور سخاوت",
            englishTitle = "Sharing Dates with Joy",
            englishSubtitle = "Islamic Story • Sadaqah & Generosity",
            emoji = "🌴",
            colorHex = 0xFFEA580C,
            category = StoryCategory.ISLAMIC,
            lines = listOf(
                StoryLine(
                    urdu = "ایک خوبصورت شام عائشہ کے ابو بازار سے میٹھی کھجوروں کی ٹوکری لائے۔",
                    ttsUrdu = "ایک خُوبصورَت شام عائِشہ کے اَبّو بازار سے میٹھی کھَجوروں کی ٹوکری لائے۔",
                    romanForTts = "Aik khoobsurat shaam Ayesha ke Abbu bazaar se meethi khajooron ki tokri laye.",
                    english = "One sunny evening, Ayesha’s dad brought home a basket of sweet, golden dates."
                ),
                StoryLine(
                    urdu = "عائشہ کو کھجوریں بہت پسند تھیں، اور اس کا دل بھی بہت بڑا تھا۔",
                    ttsUrdu = "عائِشہ کو کھَجوریں بَہُت پَسَند تھیں، اَور اُس کا دِل بھی بَہُت بَڑا تھا۔",
                    romanForTts = "Ayesha ko khajoorein bohat pasand thein, aur us ka dil bhi bohat bara tha.",
                    english = "Dates were Ayesha’s favorite treat, yet she also had a very generous heart."
                ),
                StoryLine(
                    urdu = "اس نے امی سے کہا، اکیلے کھانے کے بجائے کیوں نہ سب کے ساتھ بانٹیں؟",
                    ttsUrdu = "اُس نے اَمّی سے کَہا، اَکیلے کھانے کے بَجائے کیوں نَہ سَب کے ساتھ بانٹیں؟",
                    romanForTts = "Us ne Ammi se kaha, akelay khaanay ke bajaye kyun na sab ke saath baantein?",
                    english = "She asked Mom, “Instead of eating them alone, may we share them with everyone?”"
                ),
                StoryLine(
                    urdu = "امی جان نے خوش ہو کر چھوٹی چھوٹی صاف پلیٹوں میں کھجوریں سجا دیں۔",
                    ttsUrdu = "اَمّی جان نے خُوش ہو کَر چھوٹی چھوٹی صاف پَلیٹوں میں کھَجوریں سَجا دیں۔",
                    romanForTts = "Ammi jaan ne khush ho kar chhoti chhoti saaf plateon mein khajoorein saja deen.",
                    english = "Mom beamed proudly and helped her arrange little plates wrapped neatly."
                ),
                StoryLine(
                    urdu = "سب سے پہلے عائشہ نے اپنے پڑوسیوں کے دروازے پر سلام کیا اور کھجوریں دیں۔",
                    ttsUrdu = "سَب سے پَہلے عائِشہ نے اَپنے پَڑوسِیوں کے دَروازے پَر سَلام کِیا اَور کھَجوریں دیں۔",
                    romanForTts = "Sab se pehlay Ayesha ne apnay parosiyon ke darwazay par salaam kiya aur khajoorein deen.",
                    english = "First, Ayesha greeted her neighbors with Salaam and handed them a sweet plate."
                ),
                StoryLine(
                    urdu = "پھر اس نے صحن میں کھیلنے والے اپنے دوستوں میں بھی کھجوریں تقسیم کیں۔",
                    ttsUrdu = "پھِر اُس نے صَحن میں کھیلنے والے اَپنے دوستوں میں بھی کھَجوریں تَقسیم کیں۔",
                    romanForTts = "Phir us ne sehan mein khelne walay apnay doston mein bhi khajoorein taqseem keen.",
                    english = "Next, she shared shiny sweet dates with her friends playing in the courtyard."
                ),
                StoryLine(
                    urdu = "سب کے چہروں پر مسکراہٹ بکھر گئی اور سب نے شکریہ ادا کیا اور دعائیں دیں۔",
                    ttsUrdu = "سَب کے چِہروں پَر مُسکُراہَٹ بِکھَر گَئی اَور سَب نے شُکریہ اَدا کِیا اَور دُعائیں دیں۔",
                    romanForTts = "Sab ke chehron par muskurahat bikhar gayi aur sab ne shukriya ada kiya aur duaayein deen.",
                    english = "Warm smiles bloomed on every face, and everyone thanked her with kind prayers."
                ),
                StoryLine(
                    urdu = "رات کو عائشہ نے محسوس کیا کہ بانٹ کر کھانے کی خوشی سب سے میٹھی ہوتی ہے!",
                    ttsUrdu = "رات کو عائِشہ نے مَحسوس کِیا کِہ بانٹ کَر کھانے کی خُوشی سَب سے میٹھی ہوتی ہے!",
                    romanForTts = "Raat ko Ayesha ne mehsoos kiya ke baant kar khaanay ki khushi sab se meethi hoti hai!",
                    english = "That night, Ayesha knew that sharing kindness tastes even sweeter than dates!"
                )
            ),
            moralUrdu = "بانٹ کر کھانے اور صدقہ دینے سے محبت اور برکت بڑھتی ہے۔",
            moralTtsUrdu = "بانٹ کَر کھانے اَور صَدقہ دینے سے مُحَبَّت اَور بَرکَت بَڑھتی ہے۔",
            moralRomanForTts = "Baant kar khaanay aur sadaqah denay se mohabbat aur barakah barhti hai.",
            englishMoral = "Sharing brings love, smiles, and blessings from Allah.",
            vocabulary = listOf(
                StoryVocabWord("date_v1", "کھجور", "کھَجور", "Date", "Khajoor", "کھجور ایک میٹھا پھل ہے۔", "کھَجور ایک میٹھا پھَل ہے۔", "A date is a sweet fruit.", "🌴"),
                StoryVocabWord("date_v2", "ٹوکری", "ٹوکری", "Basket", "Tokri", "ٹوکری میں تازہ پھل ہیں۔", "ٹوکری میں تازہ پھَل ہیں۔", "There is fresh fruit in the basket.", "🧺"),
                StoryVocabWord("date_v3", "پڑوسی", "پَڑوسی", "Neighbor", "Parosi", "اپنے پڑوسی کا خیال رکھیں۔", "اَپنے پَڑوسی کا خَیال رَکھیں۔", "Be kind and helpful to your neighbor.", "🏘️"),
                StoryVocabWord("date_v4", "دوست", "دوست", "Friend", "Dost", "اچھا دوست نعمت ہے۔", "اَچّھا دوست نِعمَت ہے۔", "A good friend is a blessing.", "🤝"),
                StoryVocabWord("date_v5", "صدقہ", "صَدقہ", "Charity", "Sadaqah", "مسکرانا بھی صدقہ ہے۔", "مُسکُرانا بھی صَدقہ ہے۔", "Even a smile is charity.", "😊")
            ),
            question = StoryQuestion(
                promptUrdu = "عائشہ نے اپنی کھجوروں کا کیا کیا؟",
                promptEnglish = "What did Ayesha do with her sweet dates?",
                optionsUrdu = listOf("سب میں بانٹ دیں", "چھپا کر رکھ دیں", "پھینک دیں"),
                optionsEnglish = listOf("Shared them with others", "Hid them away", "Threw them out"),
                correctIndex = 0
            )
        ),
        StoryLesson(
            id = "islamic_alhamdulillah",
            titleUrdu = "الحمد للہ کہنا",
            subtitleUrdu = "اسلامی کہانی • شکر کی اچھی عادت",
            englishTitle = "Saying Alhamdulillah",
            englishSubtitle = "Islamic Story • Being Grateful",
            emoji = "☀️",
            colorHex = 0xFF16A34A,
            category = StoryCategory.ISLAMIC,
            lines = listOf(
                StoryLine(
                    urdu = "ایک ٹھنڈی اور روشن صبح زینب کی آنکھ چڑیوں کی چہچہاہٹ سے کھلی۔",
                    ttsUrdu = "ایک ٹھَنڈی اَور روشَن صُبح زَینَب کی آنکھ چِڑِیوں کی چَہچَہاہَٹ سے کھُلی۔",
                    romanForTts = "Aik thandi aur roshan subah Zainab ki aankh chiriyon ki chehchahahat se khuli.",
                    english = "One bright morning, Zainab woke up to sweet little birds chirping outside."
                ),
                StoryLine(
                    urdu = "کھڑکی کھولی تو سنہرا سورج چمک رہا تھا اور تازہ ہوا چل رہی تھی۔",
                    ttsUrdu = "کھِڑکی کھولی تو سُنَہرا سُورَج چَمَک رَہا تھا اَور تازہ ہَوا چَل رَہی تھی۔",
                    romanForTts = "Khirki kholi to sunehra sooraj chamak raha tha aur taaza hawa chal rahi thi.",
                    english = "She opened her window to see the warm sun glowing and a gentle breeze blowing."
                ),
                StoryLine(
                    urdu = "نیچے باغ میں رنگ برنگے پھول کھلے تھے جن پر شبنم چمک رہی تھی۔",
                    ttsUrdu = "نیچے باغ میں رَنگ بَرَنگے پھُول کھِلے تھے جِن پَر شَبنَم چَمَک رَہی تھی۔",
                    romanForTts = "Neechay baagh mein rang barangay phool khilay thay jin par shabnam chamak rahi thi.",
                    english = "In the garden below, colorful roses and daisies sparkled with morning dew."
                ),
                StoryLine(
                    urdu = "جب وہ باہر آئی تو امی جان نے اسے گرم پراٹھا اور مزیدار ناشتہ دیا۔",
                    ttsUrdu = "جَب وہ باہَر آئی تو اَمّی جان نے اُسے گَرم پَراٹھا اَور مَزیدار ناشتہ دِیا۔",
                    romanForTts = "Jab woh bahar aayi to Ammi jaan ne usay garam paratha aur mazedar naashta diya.",
                    english = "Downstairs, Mom served her a warm, yummy breakfast with a loving smile."
                ),
                StoryLine(
                    urdu = "ابو جان نے کہا، دیکھو زینب! اللہ نے ہمیں کتنی پیاری نعمتیں دی ہیں۔",
                    ttsUrdu = "اَبّو جان نے کَہا، دیکھو زَینَب! اللہ نے ہَمیں کِتنی پیاری نِعمَتیں دی ہیں۔",
                    romanForTts = "Abbu jaan ne kaha, dekho Zainab! Allah ne hamein kitni pyari neimatein di hain.",
                    english = "Dad smiled and said, “Look how many lovely blessings Allah has given us today!”"
                ),
                StoryLine(
                    urdu = "زینب نے فوراً دونوں ہاتھ اٹھا کر کہا، الحمد للہ یا اللہ تیرا شکر ہے!",
                    ttsUrdu = "زَینَب نے فَوراً دونوں ہاتھ اُٹھا کَر کَہا، اَلحَمدُ لِلّٰہ یا اللہ تیرا شُکر ہے!",
                    romanForTts = "Zainab ne fauran donon haath utha kar kaha, Alhamdulillah ya Allah tera shukr hai!",
                    english = "Zainab raised her hands happily and whispered, “Alhamdulillah! Thank you, Allah!”"
                ),
                StoryLine(
                    urdu = "اس نے اللہ کی پیاری نعمتوں کو یاد کیا: آنکھیں، گھر، خاندان اور اچھے دوست۔",
                    ttsUrdu = "اُس نے اللہ کی پیاری نِعمَتوں کو یاد کِیا: آنکھیں، گھَر، خاندان اَور اَچّھے دوست۔",
                    romanForTts = "Us ne Allah ki pyari neimaton ko yaad kiya: aankhein, ghar, khaandaan aur achay dost.",
                    english = "She counted her blessings one by one: bright eyes, a cozy home, and her family."
                ),
                StoryLine(
                    urdu = "شکر گزار بننے سے زینب کا سارا دن خوشگوار، روشن اور پیارا گزر گیا۔",
                    ttsUrdu = "شُکر گُزار بَننے سے زَینَب کا سارا دِن خُوشگوار، روشَن اَور پیارا گُزَر گَیا۔",
                    romanForTts = "Shukr guzaar bannay se Zainab ka saara din khushgawaar, roshan aur pyara guzar gaya.",
                    english = "With gratitude in her heart, Zainab’s whole day felt extra sunny and joyful!"
                )
            ),
            moralUrdu = "ہمیں ہر نعمت پر الحمد للہ کہنا چاہیے اور شکر گزار بننا چاہیے۔",
            moralTtsUrdu = "ہَمیں ہَر نِعمَت پَر اَلحَمدُ لِلّٰہ کَہنا چاہِیے اَور شُکر گُزار بَننا چاہِیے۔",
            moralRomanForTts = "Hamein har nemat par Alhamdulillah kehna chahiye aur shukr guzaar banna chahiye.",
            englishMoral = "Thank Allah with Alhamdulillah for every blessing every day.",
            vocabulary = listOf(
                StoryVocabWord("alham_v1", "صبح", "صُبح", "Morning", "Subah", "صبح جلدی اٹھنا اچھی عادت ہے۔", "صُبح جَلدی اُٹھنا اَچّھی عادَت ہے۔", "Waking up early in the morning is great.", "🌅"),
                StoryVocabWord("alham_v2", "سورج", "سُورَج", "Sun", "Sooraj", "سورج ہمیں روشنی دیتا ہے۔", "سُورَج ہَمیں روشنی دیتا ہے۔", "The sun gives us bright light.", "☀️"),
                StoryVocabWord("alham_v3", "پھول", "پھُول", "Flower", "Phool", "باغ میں سرخ پھول کھلا ہے۔", "باغ میں سُرخ پھُول کھِلا ہے۔", "A red flower bloomed in the garden.", "🌸"),
                StoryVocabWord("alham_v4", "ناشتہ", "ناشتہ", "Breakfast", "Naashta", "ناشتہ کر کے سکول جائیں۔", "ناشتہ کَر کے سَکول جائیں۔", "Eat breakfast before going to school.", "🍳"),
                StoryVocabWord("alham_v5", "نعمت", "نِعمَت", "Blessing", "Nemat", "صحت اللہ کی بڑی نعمت ہے۔", "صِحّت اللہ کی بَڑی نِعمَت ہے۔", "Good health is a huge blessing.", "🎁")
            ),
            question = StoryQuestion(
                promptUrdu = "اللہ کی نعمتوں کا شکر ادا کرنے کے لیے کیا کہتے ہیں؟",
                promptEnglish = "What do we say to thank Allah for His blessings?",
                optionsUrdu = listOf("الحمد للہ", "خیر مبارک", "پھر ملیں گے"),
                optionsEnglish = listOf("Alhamdulillah", "Nice to meet you", "See you later"),
                correctIndex = 0
            )
        ),
        StoryLesson(
            id = "islamic_cave_spider",
            titleUrdu = "غار میں اللہ کی حفاظت",
            subtitleUrdu = "اسلامی کہانی • اللہ پر کامل بھروسہ",
            englishTitle = "The Cave of Protection",
            englishSubtitle = "Islamic Story • Allah Protects Us",
            emoji = "🕸️",
            colorHex = 0xFF78716C,
            category = StoryCategory.ISLAMIC,
            lines = listOf(
                StoryLine(
                    urdu = "ہجرت کے سفر میں ہمارے پیارے نبی صلی اللہ علیہ وسلم نے غارِ ثور میں آرام فرمایا۔",
                    ttsUrdu = "ہِجرَت کے سَفَر میں ہَمارے پیارے نَبی صَلّی اللہ عَلیہِ وَسَلَّم نے غارِ ثَور میں آرام فَرمایا۔",
                    romanForTts = "Hijrat ke safar mein hamaray pyaray Nabi sallallahu alayhi wasallam ne Ghaar-e-Thawr mein aaram farmaya.",
                    english = "During the journey to Madinah, our beloved Prophet rested safely in Cave Thawr."
                ),
                StoryLine(
                    urdu = "ان کے ساتھ ان کے سچے دوست حضرت ابو بکر صدیق رضی اللہ عنہ بھی تھے۔",
                    ttsUrdu = "اُن کے ساتھ اُن کے سَچّے دوست حَضرَت اَبُو بَکر صِدّیق رَضی اللہ عَنہ بھی تھے۔",
                    romanForTts = "Un ke saath un ke sachay dost Hazrat Abu Bakr Siddiq razi Allahu anhu bhi thay.",
                    english = "With him was his loyal, caring friend Hazrat Abu Bakr."
                ),
                StoryLine(
                    urdu = "باہر دشمن انہیں تلاش کر رہے تھے، مگر غار کے اندر بالکل سکون تھا۔",
                    ttsUrdu = "باہَر دُشمَن اُنہیں تَلاش کَر رَہے تھے، مَگَر غار کے اَندَر بِالکُل سُکون تھا۔",
                    romanForTts = "Bahar dushman unhein talaash kar rahay thay, magar ghaar ke andar bilkul sukoon tha.",
                    english = "Outside, unfriendly people searched the hills, yet inside the cave all was calm."
                ),
                StoryLine(
                    urdu = "نبی کریم نے پیار سے فرمایا، غم نہ کرو، یقیناً اللہ ہمارے ساتھ ہے۔",
                    ttsUrdu = "نَبی کَریم نے پیار سے فَرمایا، غَم نَہ کَرو، یَقیناً اللہ ہَمارے ساتھ ہے۔",
                    romanForTts = "Nabi Kareem ne pyaar se farmaya, gham na karo, yaqeenan Allah hamaray saath hai.",
                    english = "Our Prophet comforted his friend softly: “Do not worry — Allah is surely with us!”"
                ),
                StoryLine(
                    urdu = "اللہ کے حکم سے ایک ننھی مکڑی نے غار کے دروازے پر باریک جالا بن دیا۔",
                    ttsUrdu = "اللہ کے حُکم سے ایک نَنھی مَکڑی نے غار کے دَروازے پَر باریک جالا بُن دِیا۔",
                    romanForTts = "Allah ke hukm se aik nanhi makri ne ghaar ke darwaazay par baareek jaala bun diya.",
                    english = "By Allah’s command, a tiny spider wove a delicate web right across the doorway."
                ),
                StoryLine(
                    urdu = "ایک سفید فاختہ بھی قریب آ کر بیٹھ گئی جس سے یوں معلوم ہوا کہ یہاں کوئی نہیں آیا۔",
                    ttsUrdu = "ایک سُفید فاختہ بھی قَریب آ کَر بیٹھ گَئی جِس سے یُوں مَعلوم ہُوا کِہ یَہاں کوئی نَہیں آیا۔",
                    romanForTts = "Aik sufaid faakhta bhi qareeb aa kar baith gayi jis se yun maaloom hua ke yahan koi nahin aaya.",
                    english = "A peaceful dove rested nearby too, making the cave look quiet and untouched."
                ),
                StoryLine(
                    urdu = "تلاش کرنے والے دروازے کے باہر سے ہی لوٹ گئے اور اندر جھانک نہ سکے۔",
                    ttsUrdu = "تَلاش کَرنے والے دَروازے کے باہَر سے ہی لوٹ گَئے اَور اَندَر جھانک نَہ سَکے۔",
                    romanForTts = "Talaash karnay walay darwaazay ke baahar se hi laut gaye aur andar jhaank na sakay.",
                    english = "Seeing the unbroken web, the searchers turned around and walked right past!"
                ),
                StoryLine(
                    urdu = "یوں اللہ کی خاص حفاظت سے دونوں خیر و عافیت کے ساتھ مدینہ روانہ ہوئے۔",
                    ttsUrdu = "یُوں اللہ کی خاص حِفاظَت سے دونوں خَیر و عافِیَت کے ساتھ مَدینہ رَوانہ ہُوئے۔",
                    romanForTts = "Yun Allah ki khaas hifaazat se donon khair-o-aafiyat ke saath Madinah rawaana huay.",
                    english = "Under Allah’s loving protection, they continued safely toward sunny Madinah!"
                )
            ),
            moralUrdu = "جو اللہ پر بھروسہ کرتا ہے، اللہ ہر مشکل میں اس کی حفاظت فرماتا ہے۔",
            moralTtsUrdu = "جو اللہ پَر بھَروسہ کَرتا ہے، اللہ ہَر مُشکِل میں اُس کی حِفاظَت فَرماتا ہے۔",
            moralRomanForTts = "Jo Allah par bharosa karta hai, Allah har mushkil mein us ki hifaazat farmata hai.",
            englishMoral = "When we trust Allah, He protects us in ways we cannot even imagine.",
            vocabulary = listOf(
                StoryVocabWord("cave_v1", "غار", "غار", "Cave", "Ghaar", "پہاڑ میں ایک پرسکون غار تھا۔", "پَہاڑ میں ایک پُرسُکون غار تھا۔", "There was a quiet cave in the hill.", "⛰️"),
                StoryVocabWord("cave_v2", "مکڑی", "مَکڑی", "Spider", "Makri", "ننھی مکڑی نے باریک جالا بُنا۔", "نَنھی مَکڑی نے باریک جالا بُنا۔", "The tiny spider wove a fine web.", "🕷️"),
                StoryVocabWord("cave_v3", "جالا", "جالا", "Web", "Jaala", "صبح کی شبنم سے جالا چمک رہا تھا۔", "صُبح کی شَبنَم سے جالا چَمَک رَہا تھا۔", "The web sparkled with morning dew.", "🕸️"),
                StoryVocabWord("cave_v4", "حفاظت", "حِفاظَت", "Protection", "Hifaazat", "اللہ ہماری حفاظت فرماتا ہے۔", "اللہ ہَماری حِفاظَت فَرماتا ہے۔", "Allah keeps us under His protection.", "🛡️"),
                StoryVocabWord("cave_v5", "بھروسہ", "بھَروسہ", "Trust", "Bharosa", "ہمیں ہمیشہ اللہ پر بھروسہ رکھنا چاہیے۔", "ہَمیں ہَمیشہ اللہ پَر بھَروسہ رَکھنا چاہِیے۔", "We should always trust in Allah.", "🤲")
            ),
            question = StoryQuestion(
                promptUrdu = "اللہ کے حکم سے غار کے دروازے پر جالا کس نے بُنا؟",
                promptEnglish = "Who wove a delicate web across the cave doorway?",
                optionsUrdu = listOf("ننھی مکڑی نے", "ایک بلی نے", "ایک مچھلی نے"),
                optionsEnglish = listOf("A tiny spider", "A cat", "A fish"),
                correctIndex = 0
            )
        ),
        StoryLesson(
            id = "islamic_respect_parents",
            titleUrdu = "والدین کی خدمت",
            subtitleUrdu = "اسلامی کہانی • امی ابو کا احترام",
            englishTitle = "Helping Ammi and Abbu",
            englishSubtitle = "Islamic Story • Loving Our Parents",
            emoji = "🏡",
            colorHex = 0xFFDB2777,
            category = StoryCategory.ISLAMIC,
            lines = listOf(
                StoryLine(
                    urdu = "ایک شام امی جان گھر کے سارے کاموں کے بعد بہت تھک گئی تھیں۔",
                    ttsUrdu = "ایک شام اَمّی جان گھَر کے سارے کاموں کے بَعد بَہُت تھَک گَئی تھیں۔",
                    romanForTts = "Aik shaam Ammi jaan ghar ke saaray kaamon ke baad bohat thak gayi thein.",
                    english = "One evening, Ammi felt very tired after a long, busy day at home."
                ),
                StoryLine(
                    urdu = "عائشہ اور اس کے چھوٹے بھائی بلال نے چپکے سے ایک پیارا منصوبہ بنایا۔",
                    ttsUrdu = "عائِشہ اَور اُس کے چھوٹے بھائی بِلال نے چُپکے سے ایک پیارا مَنصوبہ بَنایا۔",
                    romanForTts = "Ayesha aur us ke chhotay bhai Bilal ne chupkay se aik pyara mansooba banaya.",
                    english = "Ayesha and her little brother Bilal whispered a sweet surprise plan together."
                ),
                StoryLine(
                    urdu = "دونوں نے مل کر اپنے سارے کھلونے اور رنگین کتابیں ٹوکری میں سجا کر رکھ دیں۔",
                    ttsUrdu = "دونوں نے مِل کَر اَپنے سارے کھِلونے اَور رَنگین کِتابیں ٹوکری میں سَجا کَر رَکھ دیں۔",
                    romanForTts = "Donon ne mil kar apnay saaray khilonay aur rangeen kitaabein tokri mein saja kar rakh dein.",
                    english = "Quietly, they tidied all their wooden toys and storybooks into the woven basket."
                ),
                StoryLine(
                    urdu = "پھر عائشہ باورچی خانے سے امی کے لیے ٹھنڈے پانی کا ایک صاف گلاس لائی۔",
                    ttsUrdu = "پھِر عائِشہ باوَرچی خانے سے اَمّی کے لِیے ٹھَنڈے پانی کا ایک صاف گِلاس لائی۔",
                    romanForTts = "Phir Ayesha bawarchi khanay se Ammi ke liye thanday paani ka aik saaf glass layi.",
                    english = "Then Ayesha carried a cool, clear glass of water carefully onto the wooden table."
                ),
                StoryLine(
                    urdu = "جب امی جان کمرے میں آئیں تو دونوں نے پیار سے السلام علیکم کہا۔",
                    ttsUrdu = "جَب اَمّی جان کَمرے میں آئیں تو دونوں نے پیار سے اَلسَّلامُ عَلَیکُم کَہا۔",
                    romanForTts = "Jab Ammi jaan kamray mein aayein to donon ne pyaar se Assalamu Alaikum kaha.",
                    english = "When Ammi stepped inside, both children greeted her warmly with Assalamu Alaikum!"
                ),
                StoryLine(
                    urdu = "صاف ستھرا کمرہ دیکھ کر امی جان کے چہرے پر خوبصورت مسکراہٹ بکھر گئی۔",
                    ttsUrdu = "صاف سُتھرا کَمرہ دیکھ کَر اَمّی جان کے چِہرے پَر خُوبصورَت مُسکُراہَٹ بِکھَر گَئی۔",
                    romanForTts = "Saaf suthra kamra dekh kar Ammi jaan ke chehray par khoobsurat muskurahat bikhar gayi.",
                    english = "Seeing the neat room and kind drink, a huge glowing smile spread across Ammi’s face."
                ),
                StoryLine(
                    urdu = "ابو جان نے بتایا کہ والدین کی خدمت اور ادب کرنے سے اللہ بہت خوش ہوتا ہے۔",
                    ttsUrdu = "اَبّو جان نے بَتایا کِہ والِدَین کی خِدمَت اَور اَدَب کَرنے سے اللہ بَہُت خُوش ہوتا ہے۔",
                    romanForTts = "Abbu jaan ne bataya ke waalidain ki khidmat aur adab karnay se Allah bohat khush hota hai.",
                    english = "Abbu smiled proudly: “Serving and respecting our parents brings Allah’s greatest love.”"
                ),
                StoryLine(
                    urdu = "دونوں بچوں نے امی ابو کو گلے لگایا اور ان سے ڈھیروں پیاری دعائیں لیں۔",
                    ttsUrdu = "دونوں بَچّوں نے اَمّی اَبّو کو گَلے لَگایا اَور اُن سے ڈھیروں پیاری دُعائیں لِیں۔",
                    romanForTts = "Donon bachon ne Ammi Abbu ko galay lagaya aur un se dheron pyari duaayein lein.",
                    english = "Ayesha and Bilal hugged their parents tight and beamed at their loving prayers!"
                )
            ),
            moralUrdu = "والدین کی خدمت اور ان کی خوشی میں اللہ کی رضا شامل ہے۔",
            moralTtsUrdu = "والِدَین کی خِدمَت اَور اُن کی خُوشی میں اللہ کی رِضا شامِل ہے۔",
            moralRomanForTts = "Waalidain ki khidmat aur un ki khushi mein Allah ki riza shaamil hai.",
            englishMoral = "Helping and respecting our parents makes Allah very happy.",
            vocabulary = listOf(
                StoryVocabWord("par_v1", "والدین", "والِدَین", "Parents", "Waalidain", "ہم اپنے والدین کا ادب کرتے ہیں۔", "ہَم اَپنے والِدَین کا اَدَب کَرتے ہیں۔", "We always respect our parents.", "👨‍👩‍👧‍👦"),
                StoryVocabWord("par_v2", "خدمت", "خِدمَت", "Service", "Khidmat", "بڑوں کی خدمت بہت بڑی نیکی ہے۔", "بَڑوں کی خِدمَت بَہُت بَڑی نیکی ہے۔", "Serving elders is a great good deed.", "💗"),
                StoryVocabWord("par_v3", "کھلونا", "کھِلونا", "Toy", "Khilona", "کھیلنے کے بعد کھلونا سمیٹ دیں۔", "کھیلنے کے بَعد کھِلونا سَمیٹ دیں۔", "Put your toy away after playing.", "🚂"),
                StoryVocabWord("par_v4", "سلام", "سَلام", "Greeting", "Salaam", "گھر آ کر سب کو سلام کریں۔", "گھَر آ کَر سَب کو سَلام کَریں۔", "Greet everyone warmly with Salaam.", "👋"),
                StoryVocabWord("par_v5", "مسکراہٹ", "مُسکُراہَٹ", "Smile", "Muskurahat", "پیاری مسکراہٹ دل خوش کر دیتی ہے۔", "پیاری مُسکُراہَٹ دِل خُوش کَر دیتی ہے۔", "A sweet smile brightens every heart.", "😊")
            ),
            question = StoryQuestion(
                promptUrdu = "عائشہ اور بلال نے امی جان کو خوش کرنے کے لیے کیا کیا؟",
                promptEnglish = "How did Ayesha and Bilal surprise their tired mother?",
                optionsUrdu = listOf("کھلونے سمیٹے اور پانی دیا", "شور مچایا", "سو گئے"),
                optionsEnglish = listOf("Tidied toys and brought water", "Made loud noise", "Went to sleep"),
                correctIndex = 0
            )
        ),
        StoryLesson(
            id = "islamic_zamzam_well",
            titleUrdu = "زم زم کا چشمہ",
            subtitleUrdu = "اسلامی کہانی • اللہ کی رحمت اور امید",
            englishTitle = "The Spring of Zamzam",
            englishSubtitle = "Islamic Story • Mercy & Hope",
            emoji = "⛲",
            colorHex = 0xFF0891B2,
            category = StoryCategory.ISLAMIC,
            lines = listOf(
                StoryLine(
                    urdu = "بہت پرانے زمانے میں حضرت ہاجرہ اور ننھے اسماعیل ایک خاموش وادی میں تھے۔",
                    ttsUrdu = "بَہُت پُرانے زَمانے میں حَضرَت ہاجِرہ اَور نَنھے اِسماعیل ایک خاموش وادی میں تھے۔",
                    romanForTts = "Bohat puranay zamaanay mein Hazrat Hajrah aur nanhay Ismail aik khaamosh waadi mein thay.",
                    english = "Long ago, Hazrat Hajrah and baby Ismail stayed in a quiet desert valley."
                ),
                StoryLine(
                    urdu = "اس وادی میں نہ کوئی درخت تھا اور نہ ہی آس پاس کہیں پانی نظر آتا تھا۔",
                    ttsUrdu = "اُس وادی میں نَہ کوئی دَرَخت تھا اَور نَہ ہی آس پاس کَہیں پانی نَظَر آتا تھا۔",
                    romanForTts = "Us waadi mein na koi darakht tha aur na hi aas paas kahein paani nazar aata tha.",
                    english = "There were no leafy trees or shady rivers anywhere in the warm golden sand."
                ),
                StoryLine(
                    urdu = "پانی ختم ہونے لگا تو حضرت ہاجرہ نے مایوس ہونے کے بجائے اللہ پر بھروسہ رکھا۔",
                    ttsUrdu = "پانی خَتم ہونے لَگا تو حَضرَت ہاجِرہ نے مایوس ہونے کے بَجائے اللہ پَر بھَروسہ رَکھا۔",
                    romanForTts = "Paani khatam honay laga to Hazrat Hajrah ne mayoos honay ke bajaye Allah par bharosa rakha.",
                    english = "When their drinking water ran low, she never lost hope — she trusted Allah deeply!"
                ),
                StoryLine(
                    urdu = "وہ پانی کی تلاش میں صفا اور مروہ کی پہاڑیوں کے درمیان امید سے چلتی رہیں۔",
                    ttsUrdu = "وہ پانی کی تَلاش میں صَفا اَور مَروہ کی پَہاڑِیوں کے دَرمیان اُمّید سے چَلتی رَہیں۔",
                    romanForTts = "Woh paani ki talaash mein Safa aur Marwah ki pahariyon ke darmiyan ummeed se chalti rahein.",
                    english = "She walked peacefully between the hills of Safa and Marwah looking for water."
                ),
                StoryLine(
                    urdu = "پھر اللہ کی بڑی رحمت ہوئی اور ننھے اسماعیل کے قدموں کے پاس ریت سے پانی پھوٹ پڑا۔",
                    ttsUrdu = "پھِر اللہ کی بَڑی رَحمَت ہُوئی اَور نَنھے اِسماعیل کے قَدَموں کے پاس ریت سے پانی پھُوٹ پَڑا۔",
                    romanForTts = "Phir Allah ki bari rehmat hui aur nanhay Ismail ke qadmon ke paas rait se paani phoot para.",
                    english = "By Allah’s amazing mercy, cool clear water bubbled straight up from the desert sand!"
                ),
                StoryLine(
                    urdu = "صاف، ٹھنڈا اور میٹھا چشمہ دیکھ کر حضرت ہاجرہ نے فوراً اللہ کا شکر ادا کیا۔",
                    ttsUrdu = "صاف، ٹھَنڈا اَور میٹھا چَشمہ دیکھ کَر حَضرَت ہاجِرہ نے فَوراً اللہ کا شُکر اَدا کِیا۔",
                    romanForTts = "Saaf, thanda aur meetha chashma dekh kar Hazrat Hajrah ne fauran Allah ka shukr ada kiya.",
                    english = "Seeing the sparkling fresh spring, Hazrat Hajrah thanked Allah with tears of joy!"
                ),
                StoryLine(
                    urdu = "یہ بابرکت چشمہ دیکھ کر فضا کے پرندے بھی وہاں آ کر بس گئے۔",
                    ttsUrdu = "یِہ بابَرکَت چَشمہ دیکھ کَر فَضا کے پَرِندے بھی وَہاں آ کَر بَس گَئے۔",
                    romanForTts = "Yeh baabarkat chashma dekh kar faza ke parinday bhi wahan aa kar bas gaye.",
                    english = "Gentle white birds fluttered down to drink, and life bloomed around the blessed spring."
                ),
                StoryLine(
                    urdu = "آج بھی دنیا بھر کے مسلمان مکہ جا کر یہ مبارک آبِ زم زم شکرانے کے ساتھ پیتے ہیں۔",
                    ttsUrdu = "آج بھی دُنیا بھَر کے مُسَلمان مَکّہ جا کَر یِہ مُبارَک آبِ زَم زَم شُکرانے کے ساتھ پیتے ہیں۔",
                    romanForTts = "Aaj bhi duniya bhar ke musalman Makkah ja kar yeh mubarak Aab-e-Zamzam shukraanay ke saath peetay hain.",
                    english = "Even today, Muslims everywhere drink blessed Zamzam water and thank Allah!"
                )
            ),
            moralUrdu = "امید اور دعا کے ساتھ کوشش کریں، اللہ رحمت کے چشمے کھول دیتا ہے۔",
            moralTtsUrdu = "اُمّید اَور دُعا کے ساتھ کوشِش کَریں، اللہ رَحمَت کے چَشمے کھول دیتا ہے۔",
            moralRomanForTts = "Ummeed aur dua ke saath koshish karein, Allah rehmat ke chashmay khol deta hai.",
            englishMoral = "Keep hope, pray, and try your best — Allah always opens a way of mercy.",
            vocabulary = listOf(
                StoryVocabWord("zam_v1", "چشمہ", "چَشمہ", "Spring", "Chashma", "زم زم ایک بابرکت چشمہ ہے۔", "زَم زَم ایک بابَرکَت چَشمہ ہے۔", "Zamzam is a blessed spring.", "⛲"),
                StoryVocabWord("zam_v2", "پہاڑی", "پَہاڑی", "Hill", "Pahaari", "صفا اور مروہ دو پیاری پہاڑیاں ہیں۔", "صَفا اَور مَروہ دو پیاری پَہاڑِیاں ہیں۔", "Safa and Marwah are two special hills.", "⛰️"),
                StoryVocabWord("zam_v3", "امید", "اُمّید", "Hope", "Ummeed", "ہمیں ہمیشہ اللہ کی رحمت کی امید رکھنی چاہیے۔", "ہَمیں ہَمیشہ اللہ کی رَحمَت کی اُمّید رَکھنی چاہِیے۔", "We should keep hope in Allah’s mercy.", "🌅"),
                StoryVocabWord("zam_v4", "میٹھا", "میٹھا", "Sweet", "Meetha", "چشمے کا پانی صاف اور میٹھا تھا۔", "چَشمے کا پانی صاف اَور میٹھا تھا۔", "The spring water was clean and sweet.", "💧"),
                StoryVocabWord("zam_v5", "شکرانہ", "شُکرانہ", "Gratitude", "Shukraana", "ہر نعمت پر شکرانہ ادا کریں۔", "ہَر نِعمَت پَر شُکرانہ اَدا کَریں۔", "Give gratitude for every blessing.", "🤲")
            ),
            question = StoryQuestion(
                promptUrdu = "اللہ کی رحمت سے ریت سے کون سا مبارک پانی نکلا؟",
                promptEnglish = "Which blessed spring bubbled up from the sand by Allah’s mercy?",
                optionsUrdu = listOf("آبِ زم زم", "نمکین پانی", "برف"),
                optionsEnglish = listOf("Zamzam water", "Salty water", "Snow"),
                correctIndex = 0
            )
        )
    )

    val allStories: List<StoryLesson> = generalStories + islamicStories
}
