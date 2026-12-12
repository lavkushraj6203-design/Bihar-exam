package com.example.data.model

object QuestionBank {

    val featuredTests: List<TestSeriesDefinition> = listOf(
        TestSeriesDefinition(
            id = "daily_practice",
            title = "Daily Practice Test",
            subtitle = "Mixed Bihar Exam Essentials",
            examCategory = ExamCategory.BPSC.title,
            subjectFilter = null,
            durationMinutes = 15,
            questionCount = 15,
            badge = "Daily Live"
        ),
        TestSeriesDefinition(
            id = "daily_mock",
            title = "Daily Mock Test",
            subtitle = "Full Bihar GS + Reasoning + Hindi",
            examCategory = ExamCategory.BIHAR_DAROGA.title,
            subjectFilter = null,
            durationMinutes = 25,
            questionCount = 20,
            badge = "Mock Series"
        ),
        TestSeriesDefinition(
            id = "weekly_test",
            title = "Weekly Mega Test",
            subtitle = "All India Rank Challenge",
            examCategory = ExamCategory.BIHAR_SSC.title,
            subjectFilter = null,
            durationMinutes = 20,
            questionCount = 15,
            badge = "Weekly Rank"
        ),
        TestSeriesDefinition(
            id = "pyq_paper",
            title = "Previous Year Paper",
            subtitle = "Bihar Police & BPSC Past Questions",
            examCategory = ExamCategory.BIHAR_POLICE.title,
            subjectFilter = null,
            durationMinutes = 20,
            questionCount = 15,
            badge = "PYQ Set"
        )
    )

    val allQuestions: List<QuizQuestion> = listOf(
        // सामान्य ज्ञान (GK / Bihar Special)
        QuizQuestion(
            id = "gk_1",
            examCategory = "BPSC",
            subject = "सामान्य ज्ञान",
            prompt = "बिहार दिवस प्रतिवर्ष किस तिथि को मनाया जाता है?",
            options = listOf("22 मार्च", "15 अगस्त", "1 मई", "2 अक्टूबर"),
            correctIndex = 0,
            explanation = "22 मार्च 1912 को बिहार को बंगाल प्रेसीडेंसी से अलग कर नया प्रांत बनाया गया था।"
        ),
        QuizQuestion(
            id = "gk_2",
            examCategory = "Bihar Police",
            subject = "सामान्य ज्ञान",
            prompt = "बिहार का राजकीय वृक्ष क्या है?",
            options = listOf("बरगद", "पीपल", "आम", "नीम"),
            correctIndex = 1,
            explanation = "पीपल (Ficus religiosa) बिहार का राजकीय वृक्ष है।"
        ),
        QuizQuestion(
            id = "gk_3",
            examCategory = "Bihar SSC",
            subject = "सामान्य ज्ञान",
            prompt = "वाल्मीकि राष्ट्रीय उद्यान बिहार के किस जिले में स्थित है?",
            options = listOf("गया", "पश्चिमी चंपारण", "मुंगेर", "नालंदा"),
            correctIndex = 1,
            explanation = "वाल्मीकि टाइगर रिजर्व एवं राष्ट्रीय उद्यान पश्चिमी चंपारण जिले में स्थित है।"
        ),
        QuizQuestion(
            id = "gk_4",
            examCategory = "Bihar Daroga",
            subject = "सामान्य ज्ञान",
            prompt = "पटना उच्च न्यायालय की स्थापना किस वर्ष हुई थी?",
            options = listOf("1912", "1916", "1920", "1935"),
            correctIndex = 1,
            explanation = "पटना उच्च न्यायालय की स्थापना 3 फरवरी 1916 को हुई थी।"
        ),

        // इतिहास (History)
        QuizQuestion(
            id = "hist_1",
            examCategory = "BPSC",
            subject = "इतिहास",
            prompt = "प्राचीन नालंदा विश्वविद्यालय की स्थापना किस गुप्त शासक ने की थी?",
            options = listOf("समुद्रगुप्त", "कुमारगुप्त प्रथम", "चन्द्रगुप्त द्वितीय", "स्कंदगुप्त"),
            correctIndex = 1,
            explanation = "नालंदा महाविहार की स्थापना 5वीं शताब्दी में गुप्त शासक कुमारगुप्त प्रथम ने की थी।"
        ),
        QuizQuestion(
            id = "hist_2",
            examCategory = "Bihar Daroga",
            subject = "इतिहास",
            prompt = "1857 के विद्रोह का बिहार में नेतृत्व किसने किया था?",
            options = listOf("बाबू कुँवर सिंह", "तात्या टोपे", "बिरसा मुंडा", "जयप्रकाश नारायण"),
            correctIndex = 0,
            explanation = "जगदीशपुर के जमींदार बाबू कुँवर सिंह ने 1857 की क्रांति में बिहार का नेतृत्व किया था।"
        ),
        QuizQuestion(
            id = "hist_3",
            examCategory = "BPSC",
            subject = "इतिहास",
            prompt = "चंपारण सत्याग्रह (1917) में महात्मा गांधी को किसने आमंत्रित किया था?",
            options = listOf("डॉ. राजेन्द्र प्रसाद", "राजकुमार शुक्ल", "अनुग्रह नारायण सिन्हा", "मजहरुल हक"),
            correctIndex = 1,
            explanation = "नील किसानों की समस्या को लेकर राजकुमार शुक्ल ने गांधीजी को चंपारण आने का निमंत्रण दिया था।"
        ),
        QuizQuestion(
            id = "hist_4",
            examCategory = "Bihar Police",
            subject = "इतिहास",
            prompt = "पाटलिपुत्र नगर की स्थापना किस शासक ने की थी?",
            options = listOf("बिम्बिसार", "अजातशत्रु", "उदायिन", "अशोक"),
            correctIndex = 2,
            explanation = "हर्यक वंश के शासक उदायिन ने गंगा और सोन नदियों के संगम पर पाटलिपुत्र नगर बसाया था।"
        ),

        // भूगोल (Geography)
        QuizQuestion(
            id = "geo_1",
            examCategory = "Bihar Daroga",
            subject = "भूगोल",
            prompt = "निम्नलिखित में से किस नदी को 'बिहार का शोक' कहा जाता है?",
            options = listOf("सोन", "गंडक", "कोसी", "पुनपुन"),
            correctIndex = 2,
            explanation = "कोसी नदी अपने मार्ग परिवर्तन और विनाशकारी बाढ़ के कारण बिहार का शोक कहलाती है।"
        ),
        QuizQuestion(
            id = "geo_2",
            examCategory = "BPSC",
            subject = "भूगोल",
            prompt = "बिहार का कौन-सा जिला नेपाल के साथ सबसे लंबी अंतरराष्ट्रीय सीमा साझा करता है?",
            options = listOf("किशनगंज", "अररिया", "पश्चिमी चंपारण", "मधुबनी"),
            correctIndex = 2,
            explanation = "पश्चिमी चंपारण बिहार का क्षेत्रफल में सबसे बड़ा जिला है और नेपाल से सबसे लंबी सीमा बनाता है।"
        ),
        QuizQuestion(
            id = "geo_3",
            examCategory = "Bihar SSC",
            subject = "भूगोल",
            prompt = "ककोलत जलप्रपात बिहार के किस जिले में स्थित है?",
            options = listOf("नवादा", "रोहतास", "कैमूर", "जमुई"),
            correctIndex = 0,
            explanation = "ककोलत जलप्रपात नवादा जिले में स्थित एक प्रसिद्ध प्राकृतिक जलप्रपात है।"
        ),
        QuizQuestion(
            id = "geo_4",
            examCategory = "Railway",
            subject = "भूगोल",
            prompt = "भारत की सबसे लंबी प्रायद्वीपीय नदी कौन-सी है?",
            options = listOf("कृष्णा", "कावेरी", "गोदावरी", "महानदी"),
            correctIndex = 2,
            explanation = "गोदावरी (1,465 किमी) प्रायद्वीपीय भारत की सबसे लंबी नदी है, जिसे दक्षिण गंगा भी कहा जाता है।"
        ),

        // राजव्यवस्था (Polity)
        QuizQuestion(
            id = "pol_1",
            examCategory = "Bihar Daroga",
            subject = "राजव्यवस्था",
            prompt = "भारतीय संविधान के किस अनुच्छेद के अंतर्गत पंचायतों के गठन का प्रावधान है?",
            options = listOf("अनुच्छेद 32", "अनुच्छेद 40", "अनुच्छेद 44", "अनुच्छेद 51"),
            correctIndex = 1,
            explanation = "नीति निदेशक तत्वों के अंतर्गत अनुच्छेद 40 ग्राम पंचायतों के संगठन का निर्देश देता है।"
        ),
        QuizQuestion(
            id = "pol_2",
            examCategory = "BPSC",
            subject = "राजव्यवस्था",
            prompt = "संविधान की किस अनुसूची में दलबदल विरोधी कानून का उल्लेख है?",
            options = listOf("आठवीं अनुसूची", "नौवीं अनुसूची", "दसवीं अनुसूची", "ग्यारहवीं अनुसूची"),
            correctIndex = 2,
            explanation = "52वें संविधान संशोधन अधिनियम (1985) द्वारा दसवीं अनुसूची जोड़ी गई थी।"
        ),
        QuizQuestion(
            id = "pol_3",
            examCategory = "Bihar Police",
            subject = "राजव्यवस्था",
            prompt = "भारत के राष्ट्रपति को पद की शपथ कौन दिलाता है?",
            options = listOf("प्रधानमंत्री", "उपराष्ट्रपति", "भारत के मुख्य न्यायाधीश", "लोकसभा अध्यक्ष"),
            correctIndex = 2,
            explanation = "अनुच्छेद 60 के अनुसार भारत के मुख्य न्यायाधीश राष्ट्रपति को शपथ दिलाते हैं।"
        ),
        QuizQuestion(
            id = "pol_4",
            examCategory = "Bihar SSC",
            subject = "राजव्यवस्था",
            prompt = "बिहार में लोकसभा सीटों की कुल संख्या कितनी है?",
            options = listOf("38", "40", "42", "45"),
            correctIndex = 1,
            explanation = "बिहार से लोकसभा की 40 सीटें और राज्यसभा की 16 सीटें हैं।"
        ),

        // विज्ञान (Science)
        QuizQuestion(
            id = "sci_1",
            examCategory = "Railway",
            subject = "विज्ञान",
            prompt = "विद्युत धारा का SI मात्रक क्या होता है?",
            options = listOf("वोल्ट", "ओम", "एम्पियर", "वाट"),
            correctIndex = 2,
            explanation = "विद्युत धारा (Electric Current) का SI मात्रक एम्पियर (Ampere) है।"
        ),
        QuizQuestion(
            id = "sci_2",
            examCategory = "Bihar Police",
            subject = "विज्ञान",
            prompt = "मानव शरीर की सबसे बड़ी ग्रंथि कौन-सी है?",
            options = listOf("अग्न्याशय", "यकृत (Liver)", "पीयूष ग्रंथि", "थायरॉयड"),
            correctIndex = 1,
            explanation = "यकृत (Liver) मानव शरीर की सबसे बड़ी आंतरिक ग्रंथि है।"
        ),
        QuizQuestion(
            id = "sci_3",
            examCategory = "Bihar SSC",
            subject = "विज्ञान",
            prompt = "खाने के सोडा (Baking Soda) का रासायनिक नाम क्या है?",
            options = listOf("सोडियम कार्बोनेट", "सोडियम बाइकार्बोनेट", "कैल्शियम कार्बोनेट", "सोडियम क्लोराइड"),
            correctIndex = 1,
            explanation = "बेकिंग सोडा का रासायनिक नाम सोडियम बाइकार्बोनेट (NaHCO₃) है।"
        ),
        QuizQuestion(
            id = "sci_4",
            examCategory = "Railway",
            subject = "विज्ञान",
            prompt = "प्रकाश वर्ष किसकी इकाई है?",
            options = listOf("समय", "दूरी", "वेग", "प्रकाश की तीव्रता"),
            correctIndex = 1,
            explanation = "प्रकाश द्वारा एक वर्ष में तय की गई दूरी को प्रकाश वर्ष कहते हैं, यह खगोलीय दूरी की इकाई है।"
        ),

        // गणित (Mathematics)
        QuizQuestion(
            id = "math_1",
            examCategory = "Railway",
            subject = "गणित",
            prompt = "यदि किसी वस्तु को ₹720 में बेचने पर 20% का लाभ होता है, तो वस्तु का क्रय मूल्य क्या होगा?",
            options = listOf("₹580", "₹600", "₹620", "₹640"),
            correctIndex = 1,
            explanation = "क्रय मूल्य = (720 × 100) / 120 = ₹600।"
        ),
        QuizQuestion(
            id = "math_2",
            examCategory = "Bihar SSC",
            subject = "गणित",
            prompt = "प्रथम 10 प्राकृतिक संख्याओं का औसत कितना होता है?",
            options = listOf("5.0", "5.5", "6.0", "4.5"),
            correctIndex = 1,
            explanation = "औसत = (n + 1) / 2 = (10 + 1) / 2 = 5.5।"
        ),
        QuizQuestion(
            id = "math_3",
            examCategory = "Bihar Police",
            subject = "गणित",
            prompt = "एक रेलगाड़ी 72 किमी/घंटा की चाल से चल रही है। उसकी चाल मीटर/सेकंड में क्या होगी?",
            options = listOf("15 मी/से", "20 मी/से", "25 मी/से", "18 मी/से"),
            correctIndex = 1,
            explanation = "72 × (5 / 18) = 20 मीटर/सेकंड।"
        ),
        QuizQuestion(
            id = "math_4",
            examCategory = "Railway",
            subject = "गणित",
            prompt = "₹5000 पर 8% वार्षिक साधारण ब्याज की दर से 3 वर्ष का ब्याज कितना होगा?",
            options = listOf("₹1000", "₹1200", "₹1400", "₹1500"),
            correctIndex = 1,
            explanation = "साधारण ब्याज = (5000 × 8 × 3) / 100 = ₹1200।"
        ),

        // हिंदी (Hindi)
        QuizQuestion(
            id = "hin_1",
            examCategory = "Bihar Police",
            subject = "हिंदी",
            prompt = "'विद्यालय' शब्द में कौन-सी संधि है?",
            options = listOf("गुण संधि", "दीर्घ स्वर संधि", "यण संधि", "व्यंजन संधि"),
            correctIndex = 1,
            explanation = "विद्या + आलय = विद्यालय (आ + आ = आ), अतः यहाँ दीर्घ स्वर संधि है।"
        ),
        QuizQuestion(
            id = "hin_2",
            examCategory = "Bihar Daroga",
            subject = "हिंदी",
            prompt = "'आँख का तारा होना' मुहावरे का सही अर्थ क्या है?",
            options = listOf("बहुत क्रोधित होना", "अत्यंत प्रिय होना", "नींद आना", "धोखा देना"),
            correctIndex = 1,
            explanation = "'आँख का तारा होना' का अर्थ अत्यंत प्रिय या प्यारा होना होता है।"
        ),
        QuizQuestion(
            id = "hin_3",
            examCategory = "Bihar Police",
            subject = "हिंदी",
            prompt = "'कमल' शब्द का सही पर्यायवाची शब्द कौन-सा है?",
            options = listOf("जलद", "सरोज", "वारिद", "नीरद"),
            correctIndex = 1,
            explanation = "सरोज, पंकज, नीरज, जलज कमल के पर्यायवाची हैं; जलद और नीरद बादल के पर्यायवाची हैं।"
        ),

        // English
        QuizQuestion(
            id = "eng_1",
            examCategory = "Bihar Police",
            subject = "English",
            prompt = "Choose the correct synonym of 'BENEVOLENT':",
            options = listOf("Cruel", "Kind-hearted", "Greedy", "Arrogant"),
            correctIndex = 1,
            explanation = "'Benevolent' means well-meaning and kind-hearted."
        ),
        QuizQuestion(
            id = "eng_2",
            examCategory = "Bihar SSC",
            subject = "English",
            prompt = "Fill in the blank: He has been living in Patna ______ 2018.",
            options = listOf("for", "since", "from", "by"),
            correctIndex = 1,
            explanation = "'Since' is used before a specific point in time (2018) with present perfect continuous tense."
        ),
        QuizQuestion(
            id = "eng_3",
            examCategory = "Bihar Police",
            subject = "English",
            prompt = "Choose the correctly spelt word:",
            options = listOf("Accomodation", "Accommodation", "Acommodation", "Accommadation"),
            correctIndex = 1,
            explanation = "'Accommodation' contains double 'c' and double 'm'."
        ),

        // Reasoning
        QuizQuestion(
            id = "reas_1",
            examCategory = "Bihar SSC",
            subject = "Reasoning",
            prompt = "Find the missing number in the series: 3, 7, 15, 31, 63, ?",
            options = listOf("95", "125", "127", "131"),
            correctIndex = 2,
            explanation = "Each term follows (previous × 2) + 1: 63 × 2 + 1 = 127."
        ),
        QuizQuestion(
            id = "reas_2",
            examCategory = "Railway",
            subject = "Reasoning",
            prompt = "If CAT = 24 and DOG = 26, then BAT = ?",
            options = listOf("21", "23", "25", "27"),
            correctIndex = 1,
            explanation = "Alphabetical positions sum: B(2) + A(1) + T(20) = 23."
        ),
        QuizQuestion(
            id = "reas_3",
            examCategory = "Bihar SSC",
            subject = "Reasoning",
            prompt = "Pointing to a photograph, Ravi said, 'She is the daughter of my grandfather's only son.' How is the girl related to Ravi?",
            options = listOf("Mother", "Sister", "Aunt", "Cousin"),
            correctIndex = 1,
            explanation = "Grandfather's only son is Ravi's father; father's daughter is Ravi's sister."
        ),

        // Current Affairs
        QuizQuestion(
            id = "ca_1",
            examCategory = "BPSC",
            subject = "Current Affairs",
            prompt = "बिहार में भारत का पहला डॉल्फिन अनुसंधान केंद्र (National Dolphin Research Centre) कहाँ स्थापित किया गया है?",
            options = listOf("भागलपुर", "पटना", "मुजफ्फरपुर", "दरभंगा"),
            correctIndex = 1,
            explanation = "राष्ट्रीय डॉल्फिन अनुसंधान केंद्र पटना विश्वविद्यालय परिसर (गंगा तट) में स्थापित किया गया है।"
        ),
        QuizQuestion(
            id = "ca_2",
            examCategory = "Bihar Daroga",
            subject = "Current Affairs",
            prompt = "बिहार का दूसरा टाइगर रिजर्व किस जिले में विकसित किया जा रहा है?",
            options = listOf("रोहतास", "कैमूर", "गया", "बांका"),
            correctIndex = 1,
            explanation = "पश्चिमी चंपारण (वाल्मीकि) के बाद कैमूर वन्यजीव अभयारण्य को बिहार का दूसरा टाइगर रिजर्व विकसित किया जा रहा है।"
        ),
        QuizQuestion(
            id = "ca_3",
            examCategory = "Railway",
            subject = "Current Affairs",
            prompt = "भारत में पहली वंदे भारत स्लीपर ट्रेन किस परियोजना के अंतर्गत तैयार की गई है?",
            options = listOf("मेक इन इंडिया", "अमृत भारत", "गति शक्ति", "उड़ान"),
            correctIndex = 0,
            explanation = "वंदे भारत एक्सप्रेस और स्लीपर ट्रेनें स्वदेशी 'मेक इन इंडिया' पहल के तहत निर्मित की जाती हैं।"
        )
    )

    fun questionsForTest(test: TestSeriesDefinition, customQuestions: List<CustomQuestion> = emptyList()): List<QuizQuestion> {
        val customMapped = customQuestions.map { cq ->
            QuizQuestion(
                id = "custom_${cq.id}",
                examCategory = cq.examCategory,
                subject = cq.subject,
                prompt = cq.questionText,
                options = cq.options,
                correctIndex = cq.correctIndex.toInt().coerceIn(0, 3),
                explanation = cq.explanation ?: "Custom practice question added by you."
            )
        }

        if (test.id == "custom_bank") {
            return customMapped
        }

        val matching = when {
            test.subjectFilter != null -> allQuestions.filter { it.subject == test.subjectFilter }
            test.id.startsWith("exam_") -> {
                val primary = allQuestions.filter { it.examCategory == test.examCategory }
                val remainder = allQuestions.filter { it.examCategory != test.examCategory }
                primary + remainder
            }
            else -> allQuestions
        }

        val combined = (customMapped.filter {
            test.subjectFilter == null || it.subject == test.subjectFilter
        } + matching).distinctBy { it.id }

        val targetCount = test.questionCount.coerceAtMost(combined.size).coerceAtLeast(1)
        return combined.take(targetCount)
    }

    fun buildExamSeriesTest(category: ExamCategory): TestSeriesDefinition {
        return TestSeriesDefinition(
            id = "exam_${category.name.lowercase()}",
            title = "${category.title} Mock Test",
            subtitle = category.subtitle,
            examCategory = category.title,
            subjectFilter = null,
            durationMinutes = 15,
            questionCount = 12,
            badge = "Full Practice"
        )
    }

    fun buildSubjectTest(subject: String): TestSeriesDefinition {
        val count = allQuestions.count { it.subject == subject }.coerceAtLeast(3)
        return TestSeriesDefinition(
            id = "subj_${subject.hashCode()}",
            title = "$subject Practice Set",
            subtitle = "Focused Topic Drill",
            examCategory = ExamCategory.BPSC.title,
            subjectFilter = subject,
            durationMinutes = 10,
            questionCount = count,
            badge = "Subject Test"
        )
    }
}
