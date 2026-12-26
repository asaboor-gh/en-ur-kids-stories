package com.example.data

/**
 * Interactive story-specific "What Would You Pick?" scenario for each story.
 * Replaces generic reflection prompts with playful, no-wrong-answer choices
 * that spark imagination and natural parent-child conversation.
 */
data class StorySparkChoice(
    val emoji: String,
    val labelEn: String,
    val labelUr: String,
    val reactionEn: String,
    val reactionUr: String
)

data class StorySpark(
    val questionEn: String,
    val questionUr: String,
    val choices: List<StorySparkChoice>
)

object StorySparks {

    private val byStoryId: Map<String, StorySpark> = mapOf(
        "story_three_homes" to StorySpark(
            questionEn = "If you could pack a magic suitcase from one of Hashir's three homes, what would you bring first?",
            questionUr = "اگر آپ حاشر کے تین گھروں میں سے کسی ایک جگہ سے تحفہ لائیں تو سب سے پہلے کیا چُنیں گے؟",
            choices = listOf(
                StorySparkChoice(
                    emoji = "🏔️",
                    labelEn = "A golden Chinar leaf & warm Kashmiri Kahwa",
                    labelUr = "چنار کا سنہرا پتا اور گرم کشمیری قہوہ",
                    reactionEn = "How cozy! Ask Abbu what the snow and red Chinar trees look like in Kashmir!",
                    reactionUr = "کتنا پیارا انتخاب ہے! ابو سے پوچھیں کہ کشمیر کی برف اور سرخ چنار کے درخت کیسے نظر آتے ہیں۔"
                ),
                StorySparkChoice(
                    emoji = "🥭",
                    labelEn = "A basket of sweet Pakistani mangoes",
                    labelUr = "پاکستان کے میٹھے آموں کی ٹوکری",
                    reactionEn = "Yum! Ask Ammi about her favorite summer treat from Pakistan!",
                    reactionUr = "واہ، مزے دار! امی سے پوچھیں کہ پاکستان میں ان کا سب سے پسندیدہ گرمیوں کا پھل کون سا ہے۔"
                ),
                StorySparkChoice(
                    emoji = "🚀",
                    labelEn = "A cool space book from America",
                    labelUr = "امریکہ کی ایک دلچسپ خلائی کتاب",
                    reactionEn = "Awesome pick! What is your favorite park or place to explore in America?",
                    reactionUr = "زبردست پسند! امریکہ میں آپ کی سب سے پسندیدہ سیر کی جگہ کون سی ہے؟"
                )
            )
        ),
        "story_thirsty_crow" to StorySpark(
            questionEn = "If you were the thirsty crow on a hot summer day, which clever idea would you try?",
            questionUr = "اگر گرمی کے دن آپ پیاسے کوے کی جگہ ہوتے تو کون سی ترکیب آزماتے؟",
            choices = listOf(
                StorySparkChoice(
                    emoji = "🪨",
                    labelEn = "Drop tiny pebbles one by one",
                    labelUr = "ایک ایک کر کے چھوٹے کنکر ڈالنا",
                    reactionEn = "Patient and clever—just like the crow! Small steps really do solve big problems.",
                    reactionUr = "صبر اور عقل مندی کی بہترین مثال! چھوٹے چھوٹے قدم بڑی مشکل آسان کر دیتے ہیں۔"
                ),
                StorySparkChoice(
                    emoji = "🌿",
                    labelEn = "Make a straw from a hollow reed",
                    labelUr = "کھوکھلی تنکی سے نلکی بنانا",
                    reactionEn = "What an inventor's mind! Using what nature gives you is super smart.",
                    reactionUr = "آپ کا ذہن تو بالکل موجد جیسا ہے! قدرت کی چیزوں سے کام لینا بڑی سمجھداری ہے۔"
                ),
                StorySparkChoice(
                    emoji = "🐦",
                    labelEn = "Call bird friends to help tip the pot",
                    labelUr = "دوسرے پرندوں کو مدد کے لیے بلانا",
                    reactionEn = "Teamwork! Asking friends for help can make hard jobs easy and fun.",
                    reactionUr = "مل جل کر کام کرنا! دوستوں کے ساتھ مل کر مشکل کام بھی آسان ہو جاتا ہے۔"
                )
            )
        ),
        "story_greedy_dog" to StorySpark(
            questionEn = "If you found a big yummy treat like the dog did, what would you do?",
            questionUr = "اگر آپ کو کتے کی طرح کوئی مزیدار چیز مل جائے تو آپ کیا کریں گے؟",
            choices = listOf(
                StorySparkChoice(
                    emoji = "😊",
                    labelEn = "Enjoy it happily and say Alhamdulillah",
                    labelUr = "خوشی سے کھائیں اور الحمد للہ کہیں",
                    reactionEn = "A thankful heart is always the happiest heart!",
                    reactionUr = "شکر گزار دل ہمیشہ سب سے زیادہ خوش رہتا ہے۔"
                ),
                StorySparkChoice(
                    emoji = "🤝",
                    labelEn = "Share half with a friend or brother",
                    labelUr = "آدھا حصہ بھائی یا دوست کے ساتھ بانٹیں",
                    reactionEn = "Sharing doubles the joy—everybody smiles together!",
                    reactionUr = "بانٹ کر کھانے سے خوشی دوگنی ہو جاتی ہے اور سب مسکراتے ہیں۔"
                ),
                StorySparkChoice(
                    emoji = "🏡",
                    labelEn = "Carry it safely home first",
                    labelUr = "پہلے اسے سنبھال کر گھر لے جائیں",
                    reactionEn = "Wise choice! Staying calm keeps what you have safe.",
                    reactionUr = "سمجھداری کا فیصلہ! اطمینان اور صبر سے اپنی چیز محفوظ رہتی ہے۔"
                )
            )
        ),
        "story_unity_strength" to StorySpark(
            questionEn = "Which fun team mission would you love to do together with your family?",
            questionUr = "آپ اپنے گھر والوں کے ساتھ مل کر کون سا مزے دار کام کرنا پسند کریں گے؟",
            choices = listOf(
                StorySparkChoice(
                    emoji = "🏰",
                    labelEn = "Build a giant fort or block tower",
                    labelUr = "مل کر ایک بڑا قلعہ یا مینار بنانا",
                    reactionEn = "With everyone helping, you can build it taller than ever!",
                    reactionUr = "جب سب مل کر ہاتھ بٹائیں تو سب سے اونچا اور مضبوط مینار بن سکتا ہے۔"
                ),
                StorySparkChoice(
                    emoji = "🍪",
                    labelEn = "Bake warm cookies in the kitchen",
                    labelUr = "باورچی خانے میں مل کر بسکٹ بنانا",
                    reactionEn = "Delicious teamwork! Everyone gets a tasty job and a warm reward.",
                    reactionUr = "مزے دار ٹیم ورک! ہر ایک کی مدد سے ذائقہ اور بھی بڑھ جاتا ہے۔"
                ),
                StorySparkChoice(
                    emoji = "🌱",
                    labelEn = "Plant flowers or herbs together",
                    labelUr = "مل کر پھول اور پودے لگانا",
                    reactionEn = "Just like the bundle of sticks, a garden grows stronger when everyone cares for it!",
                    reactionUr = "لکڑیوں کے گٹھے کی طرح، سب مل کر دیکھ بھال کریں تو باغ بھی خوب کھل اٹھتا ہے۔"
                )
            )
        ),
        "story_tortoise_hare" to StorySpark(
            questionEn = "If you were in a big forest race, which racing style fits you best?",
            questionUr = "اگر جنگل کی دوڑ میں آپ بھی شامل ہوں تو آپ کا انداز کیسا ہوگا؟",
            choices = listOf(
                StorySparkChoice(
                    emoji = "🐢",
                    labelEn = "Steady and focused like the tortoise",
                    labelUr = "کچھوے کی طرح مستقل مزاجی اور توجہ سے",
                    reactionEn = "Slow, steady, and never giving up—that is how real champions finish!",
                    reactionUr = "آہستہ مگر مسلسل چلتے رہنا—اصل کامیابی اسی عزم سے ملتی ہے۔"
                ),
                StorySparkChoice(
                    emoji = "🐇",
                    labelEn = "Fast like the hare, but humble and polite",
                    labelUr = "خرگوش کی طرح تیز مگر عاجز اور خوش اخلاق",
                    reactionEn = "Speed plus good manners is an unbeatable combination!",
                    reactionUr = "تیزی کے ساتھ اچھے اخلاق ہوں تو انسان سب کا دل جیت لیتا ہے۔"
                ),
                StorySparkChoice(
                    emoji = "📣",
                    labelEn = "Cheer loud for every runner at the finish line",
                    labelUr = "دوڑنے والے سب دوستوں کی حوصلہ افزائی کرنا",
                    reactionEn = "Every race needs a kind cheerleader who makes others feel brave!",
                    reactionUr = "دوسروں کی حوصلہ افزائی کرنا بہت خوبصورت عادت ہے۔"
                )
            )
        ),
        "story_lion_mouse" to StorySpark(
            questionEn = "Even small helpers do big things! Which kind favor could you do today?",
            questionUr = "چھوٹے مددگار بھی بڑے کام کر دکھاتے ہیں! آج آپ کون سی نیکی کرنا چاہیں گے؟",
            choices = listOf(
                StorySparkChoice(
                    emoji = "🧸",
                    labelEn = "Tidy up toys without being asked",
                    labelUr = "بغیر کہے اپنے کھلونے سمیٹ لینا",
                    reactionEn = "Whoa—that surprise will make Ammi and Abbu smile so big!",
                    reactionUr = "واہ! یہ خوشگوار حیرت امی اور ابو کے چہرے پر بڑی مسکراہٹ لے آئے گی۔"
                ),
                StorySparkChoice(
                    emoji = "💧",
                    labelEn = "Bring a cool glass of water for someone",
                    labelUr = "گھر میں کسی کو ٹھنڈا پانی لا کر دینا",
                    reactionEn = "Small acts of care feel huge to the person who receives them!",
                    reactionUr = "خدمت کا یہ چھوٹا سا عمل دوسروں کے دل کو بہت خوش کر دیتا ہے۔"
                ),
                StorySparkChoice(
                    emoji = "🤗",
                    labelEn = "Make my little brother or friend laugh",
                    labelUr = "چھوٹے بھائی یا دوست کو ہنسانا اور خوش کرنا",
                    reactionEn = "Spreading smiles is a superpower anyone can use!",
                    reactionUr = "مسکراہٹیں بانٹنا سب سے پیاری خوبی ہے۔"
                )
            )
        ),
        "story_truthful_boy" to StorySpark(
            questionEn = "If you accidentally spilled juice or broke a cup at home, what is the bravest move?",
            questionUr = "اگر گھر میں غلطی سے جوس گر جائے یا پیالی ٹوٹ جائے تو سب سے بہادری کا کام کیا ہوگا؟",
            choices = listOf(
                StorySparkChoice(
                    emoji = "💬",
                    labelEn = "Tell the truth right away",
                    labelUr = "فوراً سچ بتا دینا",
                    reactionEn = "Telling the truth even when you feel nervous takes real courage!",
                    reactionUr = "گھبراہٹ کے باوجود سچ بولنا ہی اصل بہادری ہے۔"
                ),
                StorySparkChoice(
                    emoji = "🧽",
                    labelEn = "Say sorry and help clean it up",
                    labelUr = "معذرت کرنا اور صفائی میں مدد کرانا",
                    reactionEn = "Honesty plus helping fix a mistake shows you are growing so wise!",
                    reactionUr = "سچائی کے ساتھ غلطی درست کرنے میں مدد کرنا بڑی سمجھداری کی نشانی ہے۔"
                ),
                StorySparkChoice(
                    emoji = "🤝",
                    labelEn = "Ask Mom or Dad to help safely",
                    labelUr = "احتیاط سے امی یا ابو کو مدد کے لیے بلانا",
                    reactionEn = "Smart and honest—especially if anything sharp broke!",
                    reactionUr = "سمجھداری اور سچائی دونوں—خاص طور پر جب کوئی کانچ کی چیز ٹوٹ جائے۔"
                )
            )
        ),
        "story_ant_dove" to StorySpark(
            questionEn = "Just like the dove dropped a leaf for the ant, how would you rescue a tiny garden friend?",
            questionUr = "جس طرح فاختہ نے چیونٹی کے لیے پتا گرایا، آپ باغ کے چھوٹے کیڑے یا پرندے کی مدد کیسے کریں گے؟",
            choices = listOf(
                StorySparkChoice(
                    emoji = "🍃",
                    labelEn = "Use a leaf to lift a bug out of a puddle",
                    labelUr = "پتے کے سہارے کیڑے کو پانی سے باہر نکالنا",
                    reactionEn = "Gentle hands save tiny lives—just like the kind dove!",
                    reactionUr = "نرم ہاتھ اور رحم دل—بالکل اسی مہربان فاختہ کی طرح۔"
                ),
                StorySparkChoice(
                    emoji = "🥣",
                    labelEn = "Leave a little bowl of water for birds",
                    labelUr = "پرندوں کے لیے پانی کا چھوٹا پیالہ رکھنا",
                    reactionEn = "Birds love a fresh water bowl on sunny days—what a kind gift!",
                    reactionUr = "دھوپ کے دنوں میں پرندوں کے لیے پانی رکھنا بہت بڑی نیکی ہے۔"
                ),
                StorySparkChoice(
                    emoji = "🚶",
                    labelEn = "Step carefully around ants on the sidewalk",
                    labelUr = "راستے میں چیونٹیوں سے بچ کر قدم رکھنا",
                    reactionEn = "Watching out for Allah's smallest creatures shows a truly gentle heart!",
                    reactionUr = "اللہ کی چھوٹی سی مخلوق کا خیال رکھنا نرم دلی کی علامت ہے۔"
                )
            )
        ),
        "story_honest_woodcutter" to StorySpark(
            questionEn = "If a sparkling golden toy appeared instead of your old favorite one, what would you say?",
            questionUr = "اگر آپ کے پرانے کھلونے کے بدلے کوئی سنہرا کھلونا پیش کیا جائے تو آپ کیا کہیں گے؟",
            choices = listOf(
                StorySparkChoice(
                    emoji = "✨",
                    labelEn = "\"No thank you, I only want mine!\"",
                    labelUr = "\"جی نہیں، مجھے صرف اپنا کھلونا چاہیے!\"",
                    reactionEn = "Honesty shines brighter than gold—just like the woodcutter!",
                    reactionUr = "ایمانداری کی چمک سونے سے بھی زیادہ قیمتی ہے، بالکل لکڑہارے کی طرح!"
                ),
                StorySparkChoice(
                    emoji = "🔍",
                    labelEn = "\"Let's help find who owns the golden one!\"",
                    labelUr = "\"آئیں اس سنہرے کھلونے کے مالک کو تلاش کریں!\"",
                    reactionEn = "Not only honest, but helpful too—what a golden heart!",
                    reactionUr = "ایمانداری کے ساتھ دوسروں کی مدد کا جذبہ—یہی تو سونے جیسا دل ہے۔"
                ),
                StorySparkChoice(
                    emoji = "❤️",
                    labelEn = "\"My own favorite one is special to me!\"",
                    labelUr = "\"میرا اپنا کھلونا ہی میرے لیے سب سے خاص ہے!\"",
                    reactionEn = "Loving what is truly yours makes honesty feel easy and proud!",
                    reactionUr = "اپنی چیز کی قدر کرنے سے دل مطمئن اور خوش رہتا ہے۔"
                )
            )
        ),
        "story_beach_starfish" to StorySpark(
            questionEn = "One small kindness still matters! Which earth-helper mission sounds most fun to you?",
            questionUr = "ایک چھوٹی سی نیکی بھی بہت فرق ڈالتی ہے! آپ زمین کی حفاظت کے لیے کون سا کام چُنیں گے؟",
            choices = listOf(
                StorySparkChoice(
                    emoji = "🏖️",
                    labelEn = "Pick up litter at the park or beach",
                    labelUr = "پارک یا ساحل سے کوڑا اٹھا کر ڈبے میں ڈالنا",
                    reactionEn = "Every wrapper picked up makes our parks cleaner for kids and animals!",
                    reactionUr = "ہر چھوٹا سا کاغذ اٹھانے سے پارک اور زمین سب کے لیے صاف ہو جاتے ہیں۔"
                ),
                StorySparkChoice(
                    emoji = "💧",
                    labelEn = "Turn off the tap while brushing teeth",
                    labelUr = "دانت صاف کرتے وقت نل بند رکھنا",
                    reactionEn = "Water Hero! Saving drops every day adds up to whole buckets!",
                    reactionUr = "پانی کے محافظ! روزانہ چند قطرے بچانے سے بہت سا پانی محفوظ رہتا ہے۔"
                ),
                StorySparkChoice(
                    emoji = "🌳",
                    labelEn = "Water a thirsty plant outside",
                    labelUr = "باہر کسی پیاسے پودے کو پانی دینا",
                    reactionEn = "It matters to that plant—just like it mattered to that one starfish!",
                    reactionUr = "اس پودے کے لیے یہ بہت بڑی بات ہے، بالکل اس ایک ستارہ مچھلی کی طرح۔"
                )
            )
        ),
        "islamic_bismillah" to StorySpark(
            questionEn = "Which moment today will you try to be the FIRST to say \"Bismillah\"?",
            questionUr = "آج آپ سب سے پہلے کس موقع پر \"بسم اللہ\" کہنا یاد رکھیں گے؟",
            choices = listOf(
                StorySparkChoice(
                    emoji = "🍽️",
                    labelEn = "Before taking the first bite of dinner",
                    labelUr = "کھانے کا پہلا نوالہ لینے سے پہلے",
                    reactionEn = "Saying Bismillah before eating brings barakah to the whole table!",
                    reactionUr = "کھانے سے پہلے بسم اللہ پڑھنے سے پورے دسترخوان میں برکت آتی ہے۔"
                ),
                StorySparkChoice(
                    emoji = "👟",
                    labelEn = "Before stepping outside the front door",
                    labelUr = "گھر سے باہر قدم رکھنے سے پہلے",
                    reactionEn = "What a wonderful way to start every outdoor adventure with Allah's name!",
                    reactionUr = "اللہ کے نام سے باہر نکلنا ہر سفر اور سیر کو بابرکت بنا دیتا ہے۔"
                ),
                StorySparkChoice(
                    emoji = "📚",
                    labelEn = "Before opening a storybook or drawing",
                    labelUr = "کتاب کھولنے یا تصویر بنانے سے پہلے",
                    reactionEn = "Starting learning with Bismillah makes your mind bright and calm!",
                    reactionUr = "پڑھائی اور سیکھنے کی شروعات بسم اللہ سے کرنے سے ذہن روشن ہوتا ہے۔"
                )
            )
        ),
        "islamic_kindness_animal" to StorySpark(
            questionEn = "If you could care for one gentle animal today, which one would you help?",
            questionUr = "اگر آج آپ کسی ایک بے زبان جانور کی خدمت کر سکیں تو کس کا انتخاب کریں گے؟",
            choices = listOf(
                StorySparkChoice(
                    emoji = "🐱",
                    labelEn = "Give fresh water to a friendly cat",
                    labelUr = "کسی بلی کو صاف پانی پلانا",
                    reactionEn = "So sweet! Being gentle to cats and pets brings Allah's mercy.",
                    reactionUr = "کتنا پیارا خیال! جانوروں پر رحم کرنے سے اللہ تعالیٰ خوش ہوتے ہیں۔"
                ),
                StorySparkChoice(
                    emoji = "🐦",
                    labelEn = "Sprinkle seeds for little backyard birds",
                    labelUr = "صحن کے چھوٹے پرندوں کو دانہ ڈالنا",
                    reactionEn = "Watch out the window—you might see happy little birds come visit!",
                    reactionUr = "کھڑکی سے دیکھیے گا، خوش ہو کر کتنے پیارے پرندے دانہ چگنے آتے ہیں۔"
                ),
                StorySparkChoice(
                    emoji = "🐶",
                    labelEn = "Put out cool water for a thirsty puppy",
                    labelUr = "پیاسے کتے کے لیے ٹھنڈا پانی رکھنا",
                    reactionEn = "Just like the kind traveler in the story—every living creature feels mercy!",
                    reactionUr = "بالکل کہانی کے مہربان مسافر کی طرح! ہر جاندار پر رحم کرنا بڑی نیکی ہے۔"
                )
            )
        ),
        "islamic_prophet_yunus" to StorySpark(
            questionEn = "When something feels dark, scary, or hard, what helps your heart feel calm again?",
            questionUr = "جب کبھی اندھیرا ہو یا دل گھبرائے تو کس چیز سے آپ کو سب سے زیادہ سکون ملتا ہے؟",
            choices = listOf(
                StorySparkChoice(
                    emoji = "🤲",
                    labelEn = "Whispering a short dua to Allah",
                    labelUr = "اللہ تعالیٰ سے مختصر سی دعا مانگنا",
                    reactionEn = "Allah hears even the quietest whisper—just like He heard Prophet Yunus!",
                    reactionUr = "اللہ تعالیٰ دل کی ہلکی سی پکار بھی سن لیتے ہیں، جیسے حضرت یونسؑ کی دعا سنی۔"
                ),
                StorySparkChoice(
                    emoji = "🤗",
                    labelEn = "A big hug from Ammi or Abbu",
                    labelUr = "امی یا ابو سے پیار بھری جھپی لینا",
                    reactionEn = "Family hugs and duas together make any worry melt away!",
                    reactionUr = "امی ابو کا پیار اور دعا مل کر ہر گھبراہٹ دور کر دیتے ہیں۔"
                ),
                StorySparkChoice(
                    emoji = "🌬️",
                    labelEn = "Taking three slow, deep breaths",
                    labelUr = "تین لمبے اور پرسکون سانس لینا",
                    reactionEn = "Slow breaths plus remembering Allah helps you stay brave and steady!",
                    reactionUr = "پرسکون سانس اور اللہ کی یاد دل کو مضبوط اور بہادر بنا دیتی ہے۔"
                )
            )
        ),
        "islamic_prophet_nuh" to StorySpark(
            questionEn = "If you got to help Prophet Nuh (AS) on the big wooden Ark, which job would you pick?",
            questionUr = "اگر آپ حضرت نوحؑ کی بڑی کشتی میں مدد کر رہے ہوتے تو کون سا کام چُنتے؟",
            choices = listOf(
                StorySparkChoice(
                    emoji = "🦒",
                    labelEn = "Welcome the animal pairs aboard",
                    labelUr = "جانوروں کے جوڑوں کو کشتی میں خوش آمدید کہنا",
                    reactionEn = "Imagine saying Salaam to giraffes, elephants, and tiny bunnies walking on!",
                    reactionUr = "سوچیں، زرافوں، ہاتھیوں اور ننھے خرگوشوں کو کشتی میں بٹھانا کتنا دلچسپ ہوگا!"
                ),
                StorySparkChoice(
                    emoji = "🔨",
                    labelEn = "Help hammer the sturdy wooden planks",
                    labelUr = "کشتی کے مضبوط تختے جوڑنے میں مدد کرنا",
                    reactionEn = "Patient builders finish amazing things—even when it takes a long time!",
                    reactionUr = "صبر اور محنت سے کام کرنے والے ہمیشہ شاندار کارنامے انجام دیتے ہیں۔"
                ),
                StorySparkChoice(
                    emoji = "🕊️",
                    labelEn = "Look out for the dove bringing a green leaf",
                    labelUr = "سبز پتا لانے والی فاختہ کا انتظار کرنا",
                    reactionEn = "What a hopeful moment—spotting the very first sign of sunny dry land!",
                    reactionUr = "کتنا حسین لمحہ—خشک زمین اور نئی صبح کی پہلی خوشخبری نظر آنا!"
                )
            )
        ),
        "islamic_sharing_dates" to StorySpark(
            questionEn = "If you had a shiny box of sweet treats to share, who would you surprise first?",
            questionUr = "اگر آپ کے پاس میٹھی کھجوروں یا مٹھائی کا ڈبہ ہو تو سب سے پہلے کس کو خوش کریں گے؟",
            choices = listOf(
                StorySparkChoice(
                    emoji = "👨‍👩‍👦‍👦",
                    labelEn = "My family right after dinner",
                    labelUr = "رات کے کھانے کے بعد اپنے گھر والوں کو",
                    reactionEn = "Sharing with your family brings so much love and laughter to the home!",
                    reactionUr = "گھر والوں کے ساتھ بانٹنے سے گھر میں محبت اور برکت بڑھتی ہے۔"
                ),
                StorySparkChoice(
                    emoji = "🏘️",
                    labelEn = "A neighbor next door",
                    labelUr = "اپنے پڑوسی کو تحفہ دینا",
                    reactionEn = "Our Prophet (SAW) loved sending treats to neighbors—what a beautiful sunnah!",
                    reactionUr = "پڑوسیوں کو تحفہ بھیجنا ہمارے پیارے نبیؐ کی بہت خوبصورت سنت ہے۔"
                ),
                StorySparkChoice(
                    emoji = "🎒",
                    labelEn = "A friend at school or the masjid",
                    labelUr = "اسکول یا مسجد میں کسی دوست کو",
                    reactionEn = "Sharing with friends turns a simple snack into a happy memory!",
                    reactionUr = "دوست کے ساتھ بانٹنے سے معمولی چیز بھی یادگار خوشی بن جاتی ہے۔"
                )
            )
        ),
        "islamic_alhamdulillah" to StorySpark(
            questionEn = "Let's name a blessing! Which gift from Allah makes you want to say \"Alhamdulillah\" right now?",
            questionUr = "آج اللہ کی کس نعمت پر آپ دل سے \"الحمد للہ\" کہنا چاہیں گے؟",
            choices = listOf(
                StorySparkChoice(
                    emoji = "❤️",
                    labelEn = "My loving family",
                    labelUr = "میرا پیارا خاندان",
                    reactionEn = "Alhamdulillah! Give someone in your family a big smile right now!",
                    reactionUr = "الحمد للہ! ابھی اپنے گھر میں کسی کو پیاری سی مسکراہٹ دیں!"
                ),
                StorySparkChoice(
                    emoji = "🌈",
                    labelEn = "Sunshine, trees, and cool rain",
                    labelUr = "دھوپ، ہرے بھرے درخت اور ٹھنڈی بارش",
                    reactionEn = "Alhamdulillah for the beautiful world Allah created for us to explore!",
                    reactionUr = "اللہ نے ہمارے لیے اتنی خوبصورت دنیا بنائی ہے، اس پر الحمد للہ!"
                ),
                StorySparkChoice(
                    emoji = "🍓",
                    labelEn = "Yummy food and cool water",
                    labelUr = "مزے دار کھانا اور ٹھنڈا پانی",
                    reactionEn = "Alhamdulillah! Thanking Allah for every meal makes it taste even sweeter!",
                    reactionUr = "الحمد للہ! ہر کھانے پر شکر ادا کرنے سے نعمت میں برکت پڑتی ہے۔"
                )
            )
        ),
        "islamic_cave_spider" to StorySpark(
            questionEn = "Allah used two tiny creatures at the cave! Which one amazes you more?",
            questionUr = "غار کے دروازے پر اللہ کی دو چھوٹی مخلوقات موجود تھیں! آپ کو کون سی زیادہ حیران کن لگی؟",
            choices = listOf(
                StorySparkChoice(
                    emoji = "🕷️",
                    labelEn = "The little spider spinning its web",
                    labelUr = "جالا بُننے والی ننھی مکڑی",
                    reactionEn = "Such a tiny silk web became a giant shield by Allah's command!",
                    reactionUr = "اللہ کے حکم سے مکڑی کا باریک جالا بھی مضبوط حفاظت بن گیا!"
                ),
                StorySparkChoice(
                    emoji = "🕊️",
                    labelEn = "The peaceful dove building its nest",
                    labelUr = "گھونسلا بنانے والی کبوتری",
                    reactionEn = "SubhanAllah! A gentle bird resting calmly protected the cave!",
                    reactionUr = "سبحان اللہ! ایک معصوم پرندے کا آرام سے بیٹھے رہنا غار کی حفاظت بن گیا۔"
                ),
                StorySparkChoice(
                    emoji = "🤝",
                    labelEn = "True friendship like Abu Bakr (RA)",
                    labelUr = "حضرت ابوبکرؓ جیسی سچی دوستی",
                    reactionEn = "Being a loyal, caring friend is one of the greatest gifts in life!",
                    reactionUr = "وفادار اور خیر خواہ دوست بننا زندگی کی بڑی خوبیوں میں سے ایک ہے۔"
                )
            )
        ),
        "islamic_respect_parents" to StorySpark(
            questionEn = "Let's plan a secret kindness mission! How will you surprise Ammi or Abbu today?",
            questionUr = "آج امی یا ابو کو خوش کرنے کے لیے کون سا پیارا کام کریں گے؟",
            choices = listOf(
                StorySparkChoice(
                    emoji = "👟",
                    labelEn = "Line up the shoes neatly by the door",
                    labelUr = "دروازے پر جوتے سلیقے سے ترتیب دینا",
                    reactionEn = "Neat and thoughtful—Ammi and Abbu will notice right away!",
                    reactionUr = "کتنی عمدہ عادت! امی اور ابو دیکھ کر فوراً خوش ہو جائیں گے۔"
                ),
                StorySparkChoice(
                    emoji = "🎨",
                    labelEn = "Draw them a thank-you picture or card",
                    labelUr = "ان کے لیے شکریہ کا پیارا کارڈ یا تصویر بنانا",
                    reactionEn = "A handmade drawing from you is their favorite treasure in the world!",
                    reactionUr = "آپ کے ہاتھ سے بنائی ہوئی تصویر ان کے لیے دنیا کا سب سے قیمتی تحفہ ہے۔"
                ),
                StorySparkChoice(
                    emoji = "👂",
                    labelEn = "Listen with a smile the very first time",
                    labelUr = "پہلی ہی آواز پر مسکرا کر بات مان لینا",
                    reactionEn = "Speaking softly and listening right away makes parents' hearts glow!",
                    reactionUr = "نرمی سے بولنا اور فوراً بات مان لینا والدین کے دل کو بہت خوشی دیتا ہے۔"
                )
            )
        ),
        "islamic_zamzam_well" to StorySpark(
            questionEn = "If you ever visit Makkah and drink cool Zamzam water, what special dua would you make?",
            questionUr = "اگر آپ مکہ مکرمہ جا کر ٹھنڈا آبِ زمزم پئیں تو کون سی خاص دعا مانگیں گے؟",
            choices = listOf(
                StorySparkChoice(
                    emoji = "🧠",
                    labelEn = "To grow wise and learn lots of good things",
                    labelUr = "علم، سمجھداری اور اچھی باتیں سیکھنے کی دعا",
                    reactionEn = "Ameen! Asking Allah for useful knowledge is a beloved dua!",
                    reactionUr = "آمین! نفع بخش علم کی دعا اللہ تعالیٰ کو بہت پسند ہے۔"
                ),
                StorySparkChoice(
                    emoji = "💚",
                    labelEn = "Health and happiness for my whole family",
                    labelUr = "اپنے پورے خاندان کی صحت اور خوشی کی دعا",
                    reactionEn = "Ameen! Praying for your parents, brother, and grandparents is so noble!",
                    reactionUr = "آمین! والدین، بھائی اور دادا دادی کے لیے دعا مانگنا بہت نیک عمل ہے۔"
                ),
                StorySparkChoice(
                    emoji = "🌍",
                    labelEn = "Peace and kindness for kids everywhere",
                    labelUr = "دنیا کے تمام بچوں کے لیے امن اور خوشحالی کی دعا",
                    reactionEn = "Ameen! What a big, generous heart you have!",
                    reactionUr = "آمین! آپ کا دل کتنا وسیع اور مہربان ہے۔"
                )
            )
        )
    )

    fun sparkFor(story: StoryLesson): StorySpark {
        val pre = byStoryId[story.id]
        if (pre != null) return pre
        return if (story.category == StoryCategory.ISLAMIC) {
            StorySpark(
                questionEn = "After reading \"${story.englishTitle}\", which good habit would you like to try today?",
                questionUr = "\"${story.titleUrdu}\" پڑھنے کے بعد آج آپ کون سی اچھی عادت اپنانا چاہیں گے؟",
                choices = listOf(
                    StorySparkChoice(
                        emoji = "🤲",
                        labelEn = "Say a thankful dua with Ammi & Abbu",
                        labelUr = "امی اور ابو کے ساتھ شکر کی دعا مانگنا",
                        reactionEn = "Ameen! Remembering Allah together makes the whole day peaceful.",
                        reactionUr = "آمین! مل کر اللہ کو یاد کرنے سے پورے دن میں برکت اور سکون رہتا ہے۔"
                    ),
                    StorySparkChoice(
                        emoji = "💛",
                        labelEn = "Do one kind surprise for someone at home",
                        labelUr = "گھر میں کسی کے لیے کوئی پیاری نیکی کرنا",
                        reactionEn = "Small kind acts shine so bright and make Allah happy!",
                        reactionUr = "چھوٹی چھوٹی نیکیاں دلوں کو خوش اور اللہ کو راضی کرتی ہیں۔"
                    ),
                    StorySparkChoice(
                        emoji = "📖",
                        labelEn = "Retell this story in my own words",
                        labelUr = "یہ کہانی اپنے الفاظ میں گھر والوں کو سنانا",
                        reactionEn = "Great idea! Sharing a good story helps everyone remember its lesson!",
                        reactionUr = "بہترین خیال! اچھی کہانی سنانے سے سب کو اس کا سبق یاد رہتا ہے۔"
                    )
                )
            )
        } else {
            StorySpark(
                questionEn = "If you stepped right inside \"${story.englishTitle}\", what would you love to do?",
                questionUr = "اگر آپ خود \"${story.titleUrdu}\" کی کہانی میں چلے جائیں تو کیا کرنا پسند کریں گے؟",
                choices = listOf(
                    StorySparkChoice(
                        emoji = "🌟",
                        labelEn = "Help the main character solve the problem",
                        labelUr = "کہانی کے مرکزی کردار کی مدد کرنا",
                        reactionEn = "What a brave sidekick! Every story hero loves a kind helper.",
                        reactionUr = "کتنے بہادر مددگار! ہر کہانی میں ایک اچھے ساتھی کی ضرورت ہوتی ہے۔"
                    ),
                    StorySparkChoice(
                        emoji = "🎨",
                        labelEn = "Imagine a brand-new fun ending",
                        labelUr = "کہانی کا ایک نیا اور دلچسپ اختتام سوچنا",
                        reactionEn = "Ooh! Tell Ammi or Abbu how your new ending would go!",
                        reactionUr = "واہ! امی یا ابو کو بتائیں کہ آپ کے خیال میں نیا اختتام کیسا ہوگا۔"
                    ),
                    StorySparkChoice(
                        emoji = "🗣️",
                        labelEn = "Act out the funniest or best scene",
                        labelUr = "سب سے مزے دار منظر کی اداکاری کرنا",
                        reactionEn = "Action! Acting out a scene brings the whole story to life!",
                        reactionUr = "زبردست! کسی منظر کی اداکاری کرنے سے پوری کہانی زندہ ہو اٹھتی ہے۔"
                    )
                )
            )
        }
    }
}
