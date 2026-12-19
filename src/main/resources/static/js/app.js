/* Way2News - shared helpers (API wrapper, cards, bookmarks, modal, toast) */
(function () {
  'use strict';

  var CITY_LABELS = {
    English: {
      prefSubTxt: 'Update your local area, news language, and categories. Your feed updates automatically based on your selections.',
      'Hyderabad': 'Hyderabad', 'Warangal': 'Warangal', 'Karimnagar': 'Karimnagar',
      'Nizamabad': 'Nizamabad', 'Khammam': 'Khammam', 'Nalgonda': 'Nalgonda',
      'Rangareddy': 'Rangareddy', 'Vijayawada': 'Vijayawada', 'Visakhapatnam': 'Visakhapatnam',
      'Bengaluru': 'Bengaluru', 'Chennai': 'Chennai', 'Mumbai': 'Mumbai', 'Delhi': 'Delhi'
    },
    Telugu: {
      'Hyderabad': 'హైదరాబాద్', 'Warangal': 'వరంగల్', 'Karimnagar': 'కరీంనగర్',
      'Nizamabad': 'నిజామాబాద్', 'Khammam': 'ఖమ్మం', 'Nalgonda': 'నల్గొండ',
      'Rangareddy': 'రంగారెడ్డి', 'Vijayawada': 'విజయవాడ', 'Visakhapatnam': 'విశాఖపట్నం',
      'Bengaluru': 'బెంగళూరు', 'Chennai': 'చెన్నై', 'Mumbai': 'ముంబై', 'Delhi': 'ఢిల్లీ'
    },
    Hindi: {
      'Hyderabad': 'हैदराबाद', 'Warangal': 'वारंगल', 'Karimnagar': 'करीमनगर',
      'Nizamabad': 'निज़ामाबाद', 'Khammam': 'खम्मम', 'Nalgonda': 'नलगोंडा',
      'Rangareddy': 'रंगारेड्डी', 'Vijayawada': 'विजयवाड़ा', 'Visakhapatnam': 'विशाखापत्तनम',
      'Bengaluru': 'बेंगलुरु', 'Chennai': 'चेन्नई', 'Mumbai': 'मुंबई', 'Delhi': 'दिल्ली'
    },
    Tamil: {
      'Hyderabad': 'ஹைதராபாத்', 'Warangal': 'வாரங்கல்', 'Karimnagar': 'கரீம்நகர்',
      'Nizamabad': 'நிஜாமாபாத்', 'Khammam': 'கம்மம்', 'Nalgonda': 'நல்கொண்டா',
      'Rangareddy': 'ரங்காரெட்டி', 'Vijayawada': 'விஜயவாடா', 'Visakhapatnam': 'விசாகப்பட்டினம்',
      'Bengaluru': 'பெங்களூரு', 'Chennai': 'சென்னை', 'Mumbai': 'மும்பை', 'Delhi': 'டெல்லி'
    },
    Malayalam: {
      'Hyderabad': 'ഹൈദരാബാദ്', 'Warangal': 'വാറംഗൽ', 'Karimnagar': 'കരീംനഗർ',
      'Nizamabad': 'നിസാമാബാദ്', 'Khammam': 'ഖമ്മം', 'Nalgonda': 'നൽഗൊണ്ട',
      'Rangareddy': 'രംഗറെഡ്ഡി', 'Vijayawada': 'വിജയവാഡ', 'Visakhapatnam': 'വിശാഖപട്ടണം',
      'Bengaluru': 'ബെംഗളൂരു', 'Chennai': 'ചെന്നൈ', 'Mumbai': 'മുംബൈ', 'Delhi': 'ഡൽഹി'
    },
    Marathi: {
      'Hyderabad': 'हैदराबाद', 'Warangal': 'वारंगल', 'Karimnagar': 'करीमनगर',
      'Nizamabad': 'निझामाबाद', 'Khammam': 'खम्मम', 'Nalgonda': 'नलगोंडा',
      'Rangareddy': 'रंगारेड्डी', 'Vijayawada': 'विजयवाडा', 'Visakhapatnam': 'विशाखापट्टणम',
      'Bengaluru': 'बेंगळुरू', 'Chennai': 'चेन्नई', 'Mumbai': 'मुंबई', 'Delhi': 'दिल्ली'
    }
  };

  var CATEGORY_LABELS = {
    English: {
      hiPrefix: 'Hi,', prefAreaLbl: 'My Local Area / City', prefLangLbl: 'Preferred News Language', favCatLbl: 'Favourite Categories', loginSubTxt: 'Log in to see your personalized feed.', emailLbl: 'Email', passLbl: 'Password', nameLbl: 'Full name', regAreaLbl: 'Your Local Area / City (for Local news)', whatReadLbl: 'What do you want to read? (optional)',
      'Politics': 'Politics', 'Sports': 'Sports', 'Technology': 'Technology',
      'Entertainment': 'Entertainment', 'Local': 'Local', 'Education': 'Education',
      'Health & Wellness': 'Health & Wellness', 'Finance': 'Finance',
      'Business': 'Business', 'World': 'World'
    },
    Telugu: {
      hiPrefix: 'హాయ్,', prefAreaLbl: 'నా ప్రాంతం / నగరం', prefLangLbl: 'ఇష్టమైన వార్తల భాష', favCatLbl: 'ఇష్టమైన వర్గాలు', loginSubTxt: 'మీ వ్యక్తిగత ఫీడ్ చూడటానికి లాగిన్ చేయండి.', emailLbl: 'ఈమెయిల్', passLbl: 'పాస్‌వర్డ్', nameLbl: 'పూర్తి పేరు', regAreaLbl: 'మీ ప్రాంతం / నగరం (స్థానిక వార్తల కోసం)', whatReadLbl: 'మీరు ఏమి చదవాలనుకుంటున్నారు? (ఐచ్ఛికం)',
      'Politics': 'రాజకీయాలు', 'Sports': 'క్రీడలు', 'Technology': 'టెక్నాలజీ',
      'Entertainment': 'వినోదం', 'Local': 'స్థానిక', 'Education': 'విద్య',
      'Health & Wellness': 'ఆరోగ్యం', 'Finance': 'ఫైనాన్స్',
      'Business': 'బిజినెస్', 'World': 'ప్రపంచం'
    },
    Hindi: {
      hiPrefix: 'नमस्ते,', prefAreaLbl: 'मेरा स्थानीय क्षेत्र / शहर', prefLangLbl: 'पसंदीदा समाचार भाषा', favCatLbl: 'पसंदीदा श्रेणियाँ', loginSubTxt: 'अपना व्यक्तिगत फ़ीड देखने के लिए लॉगिन करें।', emailLbl: 'ईमेल', passLbl: 'पासवर्ड', nameLbl: 'पूरा नाम', regAreaLbl: 'आपका स्थानीय क्षेत्र / शहर (स्थानीय खबरों के लिए)', whatReadLbl: 'आप क्या पढ़ना चाहते हैं? (वैकल्पिक)',
      'Politics': 'राजनीति', 'Sports': 'खेल', 'Technology': 'टेक्नोलॉजी',
      'Entertainment': 'मनोरंजन', 'Local': 'स्थानीय', 'Education': 'शिक्षा',
      'Health & Wellness': 'स्वास्थ्य', 'Finance': 'फाइनेंस',
      'Business': 'बिजनेस', 'World': 'विश्व'
    },
    Tamil: {
      hiPrefix: 'வணக்கம்,', prefAreaLbl: 'என் உள்ளூர் பகுதி / நகரம்', prefLangLbl: 'விரும்பிய செய்தி மொழி', favCatLbl: 'விருப்பமான பிரிவுகள்', loginSubTxt: 'உங்கள் தனிப்பட்ட ஊட்டத்தைக் காண உள்நுழைக.', emailLbl: 'மின்னஞ்சல்', passLbl: 'கடவுச்சொல்', nameLbl: 'முழுப் பெயர்', regAreaLbl: 'உங்கள் உள்ளூர் பகுதி / நகரம் (உள்ளூர் செய்திகளுக்கு)', whatReadLbl: 'நீங்கள் எதைப் படிக்க விரும்புகிறீர்கள்? (விருப்பத்திற்குரியது)',
      'Politics': 'அரசியல்', 'Sports': 'விளையாட்டு', 'Technology': 'தொழில்நுட்பம்',
      'Entertainment': 'பொழுதுபோக்கு', 'Local': 'உள்ளூர்', 'Education': 'கல்வி',
      'Health & Wellness': 'ஆரோக்கியம்', 'Finance': 'நிதி',
      'Business': 'வணிகம்', 'World': 'உலகம்'
    },
    Malayalam: {
      hiPrefix: 'ഹായ്,', prefAreaLbl: 'എന്റെ പ്രദേശം / നഗരം', prefLangLbl: 'ഇഷ്ടപ്പെട്ട വാർത്താ ഭാഷ', favCatLbl: 'ഇഷ്ടപ്പെട്ട വിഭാഗങ്ങൾ', loginSubTxt: 'നിങ്ങളുടെ വ്യക്തിഗത ഫീഡ് കാണാൻ ലോഗിൻ ചെയ്യുക.', emailLbl: 'ഇമെയിൽ', passLbl: 'പാസ്‌വേഡ്', nameLbl: 'പൂർണ്ണ പേര്', regAreaLbl: 'നിങ്ങളുടെ പ്രദേശം / നഗരം (പ്രാദേശിക വാർത്തകൾക്ക്)', whatReadLbl: 'നിങ്ങൾക്ക് എന്താണ് വായിക്കേണ്ടത്? (ഓപ്ഷണൽ)',
      'Politics': 'രാഷ്ട്രീയം', 'Sports': 'കായികം', 'Technology': 'സാങ്കേതികവിദ്യ',
      'Entertainment': 'വിനോദം', 'Local': 'പ്രാദേശികം', 'Education': 'വിദ്യാഭ്യാസം',
      'Health & Wellness': 'ആരോഗ്യം', 'Finance': 'സാമ്പത്തികം',
      'Business': 'ബിസിനസ്', 'World': 'ലോകം'
    },
    Marathi: {
      hiPrefix: 'नमस्कार,', prefAreaLbl: 'माझे स्थानिक क्षेत्र / शहर', prefLangLbl: 'पसंतीची बातम्यांची भाषा', favCatLbl: 'आवडत्या श्रेणी', loginSubTxt: 'तुमचा वैयक्तिक फीड पाहण्यासाठी लॉगिन करा.', emailLbl: 'ईमेल', passLbl: 'पासवर्ड', nameLbl: 'पूर्ण नाव', regAreaLbl: 'तुमचे स्थानिक क्षेत्र / शहर (स्थानिक बातम्यांसाठी)', whatReadLbl: 'तुम्हाला काय वाचायचे आहे? (पर्यायी)',
      'Politics': 'राजकारण', 'Sports': 'क्रीडा', 'Technology': 'तंत्रज्ञान',
      'Entertainment': 'मनोरंजन', 'Local': 'स्थानिक', 'Education': 'शिक्षण',
      'Health & Wellness': 'आरोग्य', 'Finance': 'फाइनेंस',
      'Business': 'बिझनेस', 'World': 'जागतिक'
    }
  };

  var UI_TEXT = {
    English: {
      home: 'Home', feed: 'My Feed', prefs: 'My Categories', saved: 'Saved', history: 'History',
      dashboard: 'Dashboard', manageNews: 'Manage News', login: 'Login', signup: 'Sign up', logout: 'Logout',
      heroTitle: 'Short news. Your interests.',
      heroSub: 'Politics, sports, technology, finance, business, education, health, world and local updates in a few lines.',
      searchPlaceholder: 'Search news...', searchBtn: 'Search', allChip: 'All', loadMore: 'Load more',
      emptyHome: 'No news found. Try another category or search word.',
      readMore: 'Read more', readDone: 'Read ✓', save: '☆ Save', savedBtn: '★ Saved',
      saveForLater: '☆ Save for later', openFullPage: 'Open full page', readAtSource: 'Read at source →',
      justNow: 'just now', minAgo: 'min ago', hrAgo: 'hr ago', dayAgo: 'day ago', daysAgo: 'days ago',
      historyTitle: 'Reading history', historySub: 'Stories you opened. This is what makes your feed smarter.',
      historyEmptyPrefix: 'You have not read anything yet.', historyEmptyLink: 'Open your feed.',
      savedTitle: 'Saved articles', savedSub: 'Your bookmarked stories for later reading.', backToFeed: 'Back to feed',
      savedEmptyPrefix: 'No saved articles yet. Tap', savedEmptyMid: 'Save', savedEmptySuffix: 'on any story card to bookmark it for later.',
      feedTitle: 'Your feed', refreshNews: 'Refresh news', changeCategories: 'Change categories',
      loadingStories: 'Fetching latest stories...', storiesSuffix: 'latest stories', localPrefix: 'Local:',
      prefsTitle: 'My preferences', savePrefs: 'Save preferences',
      loginTitle: 'Welcome back', loginSub: 'Log in to see your personalized feed.', loginBtn: 'Log in',
      registerTitle: 'Create your account', registerBtn: 'Sign up',
      adminDashTitle: 'Admin dashboard', adminDashSub: 'Overview of users, news and reading activity.',
      adminArticlesTitle: 'Manage news', adminArticlesSub: 'Add, edit, categorize and moderate short-form news.',
      newArticleBtn: '+ New article', allCategoriesOpt: 'All categories',
      statUsersLbl: 'Registered users', statArticlesLbl: 'Published articles',
      statCategoriesLbl: 'Categories', statReadsLbl: 'Total reads',
      articlesByCategoryTitle: 'Articles by category', readsByCategoryTitle: 'Reads by category',
      topArticlesTitle: 'Most read stories', noReadingYet: 'No reading activity yet.', readsWord: 'reads'
    },
    Telugu: {
      home: 'హోమ్', feed: 'నా ఫీడ్', prefs: 'నా వర్గాలు', saved: 'సేవ్ చేసినవి', history: 'చరిత్ర',
      dashboard: 'డ్యాష్‌బోర్డ్', manageNews: 'వార్తల నిర్వహణ', login: 'లాగిన్', signup: 'సైన్ అప్', logout: 'లాగ్ అవుట్',
      heroTitle: 'సంక్షిప్త వార్తలు. మీ ఆసక్తులు.',
      heroSub: 'రాజకీయాలు, క్రీడలు, టెక్నాలజీ, ఫైనాన్స్, బిజినెస్, విద్య, ఆరోగ్యం, ప్రపంచ మరియు స్థానిక వార్తలు క్లుప్తంగా.',
      searchPlaceholder: 'వార్తలు వెతకండి...', searchBtn: 'వెతకండి', allChip: 'అన్నీ', loadMore: 'మరిన్ని చూడండి',
      emptyHome: 'వార్తలు ఏవీ కనబడలేదు. వేరే వర్గం లేదా పదంతో ప్రయత్నించండి.',
      readMore: 'పూర్తిగా చదవండి', readDone: 'చదివారు ✓', save: '☆ సేవ్', savedBtn: '★ సేవ్ చేశారు',
      saveForLater: '☆ తర్వాత చదవడానికి సేవ్ చేయండి', openFullPage: 'పూర్తి పేజీ తెరవండి', readAtSource: 'మూలంలో చదవండి →',
      justNow: 'ఇప్పుడే', minAgo: 'నిమిషాల క్రితం', hrAgo: 'గంటల క్రితం', dayAgo: 'రోజు క్రితం', daysAgo: 'రోజుల క్రితం',
      historyTitle: 'చదివిన వార్తల చరిత్ర', historySub: 'మీరు తెరిచిన కథనాలు. ఇవి మీ ఫీడ్‌ను మరింత మెరుగుపరుస్తాయి.',
      historyEmptyPrefix: 'మీరు ఇంకా ఏమీ చదవలేదు.', historyEmptyLink: 'మీ ఫీడ్ తెరవండి.',
      savedTitle: 'సేవ్ చేసిన కథనాలు', savedSub: 'తర్వాత చదవడానికి మీరు బుక్‌మార్క్ చేసిన కథనాలు.', backToFeed: 'ఫీడ్‌కు వెళ్ళండి',
      savedEmptyPrefix: 'ఇంకా సేవ్ చేసిన కథనాలు లేవు. ఏదైనా కార్డ్‌పై', savedEmptyMid: 'సేవ్', savedEmptySuffix: 'నొక్కండి.',
      feedTitle: 'మీ ఫీడ్', refreshNews: 'వార్తలు రిఫ్రెష్ చేయండి', changeCategories: 'వర్గాలు మార్చండి',
      loadingStories: 'తాజా కథనాలు పొందుతోంది...', storiesSuffix: 'తాజా కథనాలు', localPrefix: 'స్థానిక:',
      prefsTitle: 'నా ప్రాధాన్యతలు', savePrefs: 'ప్రాధాన్యతలు సేవ్ చేయండి',
      loginTitle: 'తిరిగి స్వాగతం', loginSub: 'మీ వ్యక్తిగత ఫీడ్ చూడటానికి లాగిన్ చేయండి.', loginBtn: 'లాగిన్',
      registerTitle: 'మీ ఖాతాను సృష్టించండి', registerBtn: 'సైన్ అప్',
      adminDashTitle: 'అడ్మిన్ డ్యాష్‌బోర్డ్', adminDashSub: 'వినియోగదారులు, వార్తలు మరియు పఠన వివరాల సారాంశం.',
      adminArticlesTitle: 'వార్తల నిర్వహణ', adminArticlesSub: 'సంక్షిప్త వార్తలను జోడించండి, సవరించండి మరియు నిర్వహించండి.',
      newArticleBtn: '+ కొత్త కథనం', allCategoriesOpt: 'అన్ని వర్గాలు',
      statUsersLbl: 'నమోదైన వినియోగదారులు', statArticlesLbl: 'ప్రచురించిన కథనాలు',
      statCategoriesLbl: 'వర్గాలు', statReadsLbl: 'మొత్తం పఠనాలు',
      articlesByCategoryTitle: 'వర్గం వారీగా కథనాలు', readsByCategoryTitle: 'వర్గం వారీగా పఠనాలు',
      topArticlesTitle: 'ఎక్కువగా చదివిన కథనాలు', noReadingYet: 'ఇంకా పఠన వివరాలు లేవు.', readsWord: 'పఠనాలు'
    },
    Hindi: {
      home: 'होम', feed: 'मेरा फ़ीड', prefs: 'मेरी श्रेणियाँ', saved: 'सहेजे गए', history: 'इतिहास',
      dashboard: 'डैशबोर्ड', manageNews: 'समाचार प्रबंधन', login: 'लॉगिन', signup: 'साइन अप', logout: 'लॉगआउट',
      heroTitle: 'संक्षिप्त खबरें। आपकी पसंद।',
      heroSub: 'राजनीति, खेल, तकनीक, वित्त, व्यापार, शिक्षा, स्वास्थ्य, विश्व और स्थानीय अपडेट कुछ पंक्तियों में।',
      searchPlaceholder: 'खबरें खोजें...', searchBtn: 'खोजें', allChip: 'सभी', loadMore: 'और देखें',
      emptyHome: 'कोई खबर नहीं मिली। दूसरी श्रेणी या शब्द आज़माएँ।',
      readMore: 'पूरा पढ़ें', readDone: 'पढ़ा गया ✓', save: '☆ सहेजें', savedBtn: '★ सहेजा गया',
      saveForLater: '☆ बाद में पढ़ने के लिए सहेजें', openFullPage: 'पूरा पेज खोलें', readAtSource: 'स्रोत पर पढ़ें →',
      justNow: 'अभी-अभी', minAgo: 'मिनट पहले', hrAgo: 'घंटे पहले', dayAgo: 'दिन पहले', daysAgo: 'दिन पहले',
      historyTitle: 'पढ़ने का इतिहास', historySub: 'आपके द्वारा खोली गई खबरें। इससे आपका फ़ीड और बेहतर बनता है।',
      historyEmptyPrefix: 'आपने अभी तक कुछ नहीं पढ़ा है।', historyEmptyLink: 'अपना फ़ीड खोलें।',
      savedTitle: 'सहेजे गए लेख', savedSub: 'बाद में पढ़ने के लिए आपके बुकमार्क किए गए लेख।', backToFeed: 'फ़ीड पर वापस जाएँ',
      savedEmptyPrefix: 'अभी तक कोई लेख सहेजा नहीं गया है। किसी कार्ड पर', savedEmptyMid: 'सहेजें', savedEmptySuffix: 'दबाएँ।',
      feedTitle: 'आपका फ़ीड', refreshNews: 'खबरें रीफ़्रेश करें', changeCategories: 'श्रेणियाँ बदलें',
      loadingStories: 'ताज़ा खबरें लाई जा रही हैं...', storiesSuffix: 'ताज़ा खबरें', localPrefix: 'स्थानीय:',
      prefsTitle: 'मेरी प्राथमिकताएँ', savePrefs: 'प्राथमिकताएँ सहेजें',
      loginTitle: 'वापसी पर स्वागत है', loginSub: 'अपना व्यक्तिगत फ़ीड देखने के लिए लॉगिन करें।', loginBtn: 'लॉगिन',
      registerTitle: 'अपना खाता बनाएँ', registerBtn: 'साइन अप',
      adminDashTitle: 'एडमिन डैशबोर्ड', adminDashSub: 'उपयोगकर्ताओं, खबरों और पढ़ने की गतिविधियों का विवरण।',
      adminArticlesTitle: 'समाचार प्रबंधन', adminArticlesSub: 'संक्षिप्त खबरें जोड़ें, संपादित करें और प्रबंधित करें।',
      newArticleBtn: '+ नया लेख', allCategoriesOpt: 'सभी श्रेणियाँ',
      statUsersLbl: 'पंजीकृत उपयोगकर्ता', statArticlesLbl: 'प्रकाशित लेख',
      statCategoriesLbl: 'श्रेणियाँ', statReadsLbl: 'कुल पठन',
      articlesByCategoryTitle: 'श्रेणी के अनुसार लेख', readsByCategoryTitle: 'श्रेणी के अनुसार पठन',
      topArticlesTitle: 'सबसे अधिक पढ़े गए लेख', noReadingYet: 'अभी तक कोई पढ़ने की गतिविधि नहीं है।', readsWord: 'पठन'
    },
    Tamil: {
      home: 'முகப்பு', feed: 'என் ஊட்டம்', prefs: 'என் பிரிவுகள்', saved: 'சேமித்தவை', history: 'வரலாறு',
      dashboard: 'டாஷ்போர்டு', manageNews: 'செய்தி மேலாண்மை', login: 'உள்நுழை', signup: 'பதிவு செய்க', logout: 'வெளியேறு',
      heroTitle: 'சுருக்கமான செய்திகள். உங்கள் ஆர்வம்.',
      heroSub: 'அரசியல், விளையாட்டு, தொழில்நுட்பம், நிதி, வணிகம், கல்வி, ஆரோக்கியம், உலக மற்றும் உள்ளூர் செய்திகள்.',
      searchPlaceholder: 'செய்திகளைத் தேடுங்கள்...', searchBtn: 'தேடு', allChip: 'அனைத்தும்', loadMore: 'மேலும் காண்க',
      emptyHome: 'செய்திகள் ஏதும் இல்லை. வேறு பிரிவு அல்லது சொல்லை முயற்சிக்கவும்.',
      readMore: 'மேலும் படிக்க', readDone: 'படித்தாயிற்று ✓', save: '☆ சேமி', savedBtn: '★ சேமிக்கப்பட்டது',
      saveForLater: '☆ பின்னர் படிக்க சேமிக்கவும்', openFullPage: 'முழு பக்கத்தைத் திறக்கவும்', readAtSource: 'மூலத்தில் படிக்க →',
      justNow: 'இப்போது', minAgo: 'நிமிடங்களுக்கு முன்', hrAgo: 'மணி நேரத்திற்கு முன்', dayAgo: 'நாள் முன்', daysAgo: 'நாட்களுக்கு முன்',
      historyTitle: 'படிப்பு வரலாறு', historySub: 'நீங்கள் திறந்த செய்திகள் உங்கள் ஊட்டத்தை மேம்படுத்தும்.',
      historyEmptyPrefix: 'நீங்கள் இன்னும் எதையும் படிக்கவில்லை.', historyEmptyLink: 'உங்கள் ஊட்டத்தைத் திறக்கவும்.',
      savedTitle: 'சேமித்த கட்டுரைகள்', savedSub: 'பின்னர் படிக்க நீங்கள் சேமித்த செய்திகள்.', backToFeed: 'ஊட்டத்திற்குத் திரும்பவும்',
      savedEmptyPrefix: 'சேமித்த கட்டுரைகள் எதுவும் இல்லை. அட்டையில்', savedEmptyMid: 'சேமி', savedEmptySuffix: 'அழுத்தவும்.',
      feedTitle: 'உங்கள் ஊட்டம்', refreshNews: 'செய்திகளைப் புதுப்பிக்கவும்', changeCategories: 'பிரிவுகளை மாற்றவும்',
      loadingStories: 'புதிய செய்திகள் எடுக்கப்படுகின்றன...', storiesSuffix: 'புதிய செய்திகள்', localPrefix: 'உள்ளூர்:',
      prefsTitle: 'என் விருப்பங்கள்', savePrefs: 'விருப்பங்களைச் சேமி',
      loginTitle: 'மீண்டும் வருக', loginSub: 'உங்கள் தனிப்பட்ட ஊட்டத்தைக் காண உள்நுழைக.', loginBtn: 'உள்நுழை',
      registerTitle: 'உங்கள் கணக்கை உருவாக்கவும்', registerBtn: 'பதிவு செய்க',
      adminDashTitle: 'நிர்வாக டாஷ்போர்டு', adminDashSub: 'பயனர்கள், செய்திகள் மற்றும் வாசிப்பு விவரங்கள்.',
      adminArticlesTitle: 'செய்தி மேலாண்மை', adminArticlesSub: 'செய்திகளைச் சேர்க்கவும், திருத்தவும் மற்றும் நிர்வகிக்கவும்.',
      newArticleBtn: '+ புதிய செய்தி', allCategoriesOpt: 'அனைத்துப் பிரிவுகளும்',
      statUsersLbl: 'பதிவு செய்த பயனர்கள்', statArticlesLbl: 'வெளியிடப்பட்ட செய்திகள்',
      statCategoriesLbl: 'பிரிவுகள்', statReadsLbl: 'மொத்த வாசிப்புகள்',
      articlesByCategoryTitle: 'பிரிவு வாரியாக செய்திகள்', readsByCategoryTitle: 'பிரிவு வாரியாக வாசிப்புகள்',
      topArticlesTitle: 'அதிகம் படிக்கப்பட்ட செய்திகள்', noReadingYet: 'இன்னும் வாசிப்பு விவரம் இல்லை.', readsWord: 'வாசிப்புகள்'
    },
    Malayalam: {
      home: 'ഹോം', feed: 'എന്റെ ഫീഡ്', prefs: 'എന്റെ വിഭാഗങ്ങൾ', saved: 'സേവ് ചെയ്തവ', history: 'ചരിത്രം',
      dashboard: 'ഡാഷ്‌ബോർഡ്', manageNews: 'വാർത്താ മാനേജ്മെന്റ്', login: 'ലോഗിൻ', signup: 'സൈൻ അപ്പ്', logout: 'ലോഗ്ഔട്ട്',
      heroTitle: 'ചുരുക്ക വാർത്തകൾ. നിങ്ങളുടെ താൽപ്പര്യങ്ങൾ.',
      heroSub: 'രാഷ്ട്രീയം, കായികം, സാങ്കേതികവിദ്യ, ധനകാര്യം, ബിസിനസ്, വിദ്യാഭ്യാസം, ആരോഗ്യം, ലോക-പ്രാദേശിക വാർത്തകൾ.',
      searchPlaceholder: 'വാർത്തകൾ തിരയുക...', searchBtn: 'തിരയുക', allChip: 'എല്ലാം', loadMore: 'കൂടുതൽ കാണുക',
      emptyHome: 'വാർത്തകളൊന്നും കണ്ടില്ല. മറ്റൊരു വിഭാഗം അല്ലെങ്കിൽ വാക്ക് പരീക്ഷിക്കുക.',
      readMore: 'കൂടുതൽ വായിക്കുക', readDone: 'വായിച്ചു ✓', save: '☆ സേവ്', savedBtn: '★ സേവ് ചെയ്തു',
      saveForLater: '☆ പിന്നീട് വായിക്കാൻ സേവ് ചെയ്യുക', openFullPage: 'പൂർണ്ണ പേജ് തുറക്കുക', readAtSource: 'ഉറവിടത്തിൽ വായിക്കുക →',
      justNow: 'ഇപ്പോൾ', minAgo: 'മിനിറ്റ് മുമ്പ്', hrAgo: 'മണിക്കൂർ മുമ്പ്', dayAgo: 'ദിവസം മുമ്പ്', daysAgo: 'ദിവസം മുമ്പ്',
      historyTitle: 'വായന ചരിത്രം', historySub: 'നിങ്ങൾ തുറന്ന വാർത്തകൾ ഫീഡ് മെച്ചപ്പെടുത്താൻ സഹായിക്കുന്നു.',
      historyEmptyPrefix: 'നിങ്ങൾ ഇതുവരെ ഒന്നും വായിച്ചിട്ടില്ല.', historyEmptyLink: 'നിങ്ങളുടെ ഫീഡ് തുറക്കുക.',
      savedTitle: 'സേവ് ചെയ്ത ലേഖനങ്ങൾ', savedSub: 'പിന്നീട് വായിക്കാൻ ബുക്ക്മാർക്ക് ചെയ്ത ലേഖനങ്ങൾ.', backToFeed: 'ഫീഡിലേക്ക് മടങ്ങുക',
      savedEmptyPrefix: 'സേവ് ചെയ്ത ലേഖനങ്ങളൊന്നുമില്ല. കാർഡിൽ', savedEmptyMid: 'സേവ്', savedEmptySuffix: 'അമർത്തുക.',
      feedTitle: 'നിങ്ങളുടെ ഫീഡ്', refreshNews: 'വാർത്തകൾ പുതുക്കുക', changeCategories: 'വിഭാഗങ്ങൾ മാറ്റുക',
      loadingStories: 'പുതിയ വാർത്തകൾ ശേഖരിക്കുന്നു...', storiesSuffix: 'പുതിയ വാർത്തകൾ', localPrefix: 'പ്രാദേശികം:',
      prefsTitle: 'എന്റെ മുൻഗണനകൾ', savePrefs: 'മുൻഗണനകൾ സേവ് ചെയ്യുക',
      loginTitle: 'വീണ്ടും സ്വാഗതം', loginSub: 'നിങ്ങളുടെ വ്യക്തിഗത ഫീഡ് കാണാൻ ലോഗിൻ ചെയ്യുക.', loginBtn: 'ലോഗിൻ',
      registerTitle: 'നിങ്ങളുടെ അക്കൗണ്ട് സൃഷ്ടിക്കുക', registerBtn: 'സൈൻ അപ്പ്',
      adminDashTitle: 'അഡ്മിൻ ഡാഷ്‌ബോർഡ്', adminDashSub: 'ഉപയോക്താക്കൾ, വാർത്തകൾ, വായന വിവരങ്ങൾ.',
      adminArticlesTitle: 'വാർത്താ മാനേജ്മെന്റ്', adminArticlesSub: 'വാർത്തകൾ ചേർക്കുക, എഡിറ്റ് ചെയ്യുക, നിയന്ത്രിക്കുക.',
      newArticleBtn: '+ പുതിയ വാർത്ത', allCategoriesOpt: 'എല്ലാ വിഭാഗങ്ങളും',
      statUsersLbl: 'രജിസ്റ്റർ ചെയ്ത ഉപയോക്താക്കൾ', statArticlesLbl: 'പ്രസിദ്ധീകരിച്ച ലേഖനങ്ങൾ',
      statCategoriesLbl: 'വിഭാഗങ്ങൾ', statReadsLbl: 'ആകെ വായനകൾ',
      articlesByCategoryTitle: 'വിഭാഗം അനുസരിച്ചുള്ള ലേഖനങ്ങൾ', readsByCategoryTitle: 'വിഭാഗം അനുസരിച്ചുള്ള വായനകൾ',
      topArticlesTitle: 'കൂടുതൽ വായിച്ച വാർത്തകൾ', noReadingYet: 'ഇതുവരെ വായന വിവരങ്ങളൊന്നുമില്ല.', readsWord: 'വായനകൾ'
    },
    Marathi: {
      home: 'मुख्यपृष्ठ', feed: 'माझा फीड', prefs: 'माझ्या श्रेणी', saved: 'जतन केलेले', history: 'इतिहास',
      dashboard: 'डॅशबोर्ड', manageNews: 'बातम्या व्यवस्थापन', login: 'लॉगिन', signup: 'साइन अप', logout: 'लॉगआउट',
      heroTitle: 'थोडक्यात बातम्या. तुमच्या आवडी.',
      heroSub: 'राजकारण, क्रीडा, तंत्रज्ञान, वित्त, व्यवसाय, शिक्षण, आरोग्य, जागतिक आणि स्थानिक बातम्या.',
      searchPlaceholder: 'बातम्या शोधा...', searchBtn: 'शोधा', allChip: 'सर्व', loadMore: 'अधिक पहा',
      emptyHome: 'कोणत्याही बातम्या आढळल्या नाहीत. दुसरी श्रेणी किंवा शब्द वापरून पहा.',
      readMore: 'सविस्तर वाचा', readDone: 'वाचले ✓', save: '☆ जतन', savedBtn: '★ जतन केले',
      saveForLater: '☆ नंतर वाचण्यासाठी जतन करा', openFullPage: 'पूर्ण पृष्ठ उघडा', readAtSource: 'मूळ स्रोतावर वाचा →',
      justNow: 'आत्ताच', minAgo: 'मिनिटांपूर्वी', hrAgo: 'तासांपूर्वी', dayAgo: 'दिवसापूर्वी', daysAgo: 'दिवसांपूर्वी',
      historyTitle: 'वाचन इतिहास', historySub: 'तुम्ही उघडलेल्या बातम्या तुमचा फीड अधिक अचूक बनवतात.',
      historyEmptyPrefix: 'तुम्ही अद्याप काहीही वाचलेले नाही.', historyEmptyLink: 'तुमचा फीड उघडा.',
      savedTitle: 'जतन केलेले लेख', savedSub: 'नंतर वाचण्यासाठी तुम्ही जतन केलेल्या बातम्या.', backToFeed: 'फीडवर परत जा',
      savedEmptyPrefix: 'अद्याप कोणतेही लेख जतन केलेले नाहीत. कार्डवर', savedEmptyMid: 'जतन', savedEmptySuffix: 'दाबा.',
      feedTitle: 'तुमचा फीड', refreshNews: 'बातम्या रिफ्रेश करा', changeCategories: 'श्रेणी बदला',
      loadingStories: 'ताज्या बातम्या आणत आहे...', storiesSuffix: 'ताज्या बातम्या', localPrefix: 'स्थानिक:',
      prefsTitle: 'माझी प्राधान्ये', savePrefs: 'प्राधान्ये जतन करा',
      loginTitle: 'पुन्हा स्वागत आहे', loginSub: 'तुमचा वैयक्तिक फीड पाहण्यासाठी लॉगिन करा.', loginBtn: 'लॉगिन',
      registerTitle: 'तुमचे खाते तयार करा', registerBtn: 'साइन अप',
      adminDashTitle: 'अॅडमिन डॅशबोर्ड', adminDashSub: 'वापरकर्ते, बातम्या आणि वाचन माहितीचा आढावा.',
      adminArticlesTitle: 'बातम्या व्यवस्थापन', adminArticlesSub: 'बातम्या जोडा, संपादित करा आणि व्यवस्थापित करा.',
      newArticleBtn: '+ नवीन बातमी', allCategoriesOpt: 'सर्व श्रेणी',
      statUsersLbl: 'नोंदणीकृत वापरकर्ते', statArticlesLbl: 'प्रकाशित लेख',
      statCategoriesLbl: 'श्रेणी', statReadsLbl: 'एकूण वाचन',
      articlesByCategoryTitle: 'श्रेणीनुसार लेख', readsByCategoryTitle: 'श्रेणीनुसार वाचन',
      topArticlesTitle: 'सर्वाधिक वाचलेल्या बातम्या', noReadingYet: 'अद्याप वाचन नोंद नाही.', readsWord: 'वाचन'
    }
  };

  function translateCategory(catName, lang) {
    if (!catName) return '';
    var targetLang = lang || W2N.currentLang || 'English';
    var map = CATEGORY_LABELS[targetLang] || CATEGORY_LABELS.English;
    return map[catName] || catName;
  }

  function t(key) {
    var lang = W2N.currentLang || 'English';
    var pack = UI_TEXT[lang] || UI_TEXT.English;
    return pack[key] || UI_TEXT.English[key] || key;
  }

  function applyUiLanguage(lang) {
    var activeLang = lang || W2N.currentLang || 'English';
    var pack = UI_TEXT[activeLang] || UI_TEXT.English;
    var catMap = CATEGORY_LABELS[activeLang] || CATEGORY_LABELS.English;

    // Top nav links
    document.querySelectorAll('#mainNav a').forEach(function (a) {
      var href = a.getAttribute('href') || '';
      if (href.endsWith('/') || href.indexOf('/?') !== -1) a.textContent = pack.home;
      else if (href.indexOf('/feed') !== -1) a.textContent = pack.feed;
      else if (href.indexOf('/preferences') !== -1) a.textContent = pack.prefs;
      else if (href.indexOf('/bookmarks') !== -1) a.textContent = pack.saved;
      else if (href.indexOf('/history') !== -1) a.textContent = pack.history;
      else if (href.indexOf('/admin/dashboard') !== -1) a.textContent = pack.dashboard;
      else if (href.indexOf('/admin/articles') !== -1) a.textContent = pack.manageNews;
    });

    // Auth buttons
    var logoutBtn = document.getElementById('logoutBtn');
    if (logoutBtn) logoutBtn.textContent = pack.logout;
    document.querySelectorAll('.nav-right a').forEach(function (a) {
      var href = a.getAttribute('href') || '';
      if (href.indexOf('/login') !== -1) a.textContent = pack.login;
      else if (href.indexOf('/register') !== -1) a.textContent = pack.signup;
    });

    // Hero, search, category chips, load more, empty states
    var heroH1 = document.querySelector('.hero h1');
    var heroP = document.querySelector('.hero p');
    var searchInp = document.getElementById('searchInput');
    var searchBtn = document.querySelector('#searchForm button[type="submit"]');
    var allChip = document.querySelector('#categoryChips .chip[data-category=""]');
    var loadMoreBtn = document.getElementById('loadMore');
    var emptyState = document.getElementById('emptyState');
    if (heroH1) heroH1.textContent = pack.heroTitle;
    if (heroP) heroP.textContent = pack.heroSub;
    if (searchInp) { searchInp.placeholder = pack.searchPlaceholder; searchInp.setAttribute('aria-label', pack.searchPlaceholder); }
    if (searchBtn) searchBtn.textContent = pack.searchBtn;
    if (allChip) allChip.textContent = pack.allChip;
    if (loadMoreBtn) loadMoreBtn.textContent = pack.loadMore;

    // Translate all category chips on Home / Register / Preferences
    document.querySelectorAll('.chip[data-category]').forEach(function (chip) {
      var rawCat = chip.getAttribute('data-category');
      if (!rawCat) {
        chip.textContent = pack.allChip;
      } else {
        if (!chip.getAttribute('data-raw-cat')) chip.setAttribute('data-raw-cat', rawCat);
        chip.textContent = catMap[rawCat] || rawCat;
      }
    });

    // Translate admin category dropdown
    var adminCatSel = document.getElementById('adminCategory');
    if (adminCatSel) {
      Array.from(adminCatSel.options).forEach(function (opt) {
        if (!opt.value) {
          opt.textContent = pack.allCategoriesOpt;
        } else {
          if (!opt.getAttribute('data-raw-cat')) opt.setAttribute('data-raw-cat', opt.value);
          opt.textContent = catMap[opt.getAttribute('data-raw-cat')] || opt.getAttribute('data-raw-cat');
        }
      });
    }

    // Page-specific headings & buttons
    var path = window.location.pathname || '';
    var pageH1 = document.querySelector('.page-head h1');
    var pageSub = document.querySelector('.page-head p');
    if (path.indexOf('/history') !== -1) {
      if (pageH1) pageH1.textContent = pack.historyTitle;
      if (pageSub) pageSub.textContent = pack.historySub;
      if (emptyState) {
        emptyState.textContent = '';
        emptyState.appendChild(document.createTextNode(pack.historyEmptyPrefix + ' '));
        var lk = document.createElement('a');
        lk.href = (W2N.ctx || '') + '/feed';
        lk.textContent = pack.historyEmptyLink;
        emptyState.appendChild(lk);
      }
    } else if (path.indexOf('/bookmarks') !== -1) {
      if (pageH1) pageH1.textContent = pack.savedTitle;
      if (pageSub && pageSub.id !== 'savedInfo') pageSub.textContent = pack.savedSub;
      document.querySelectorAll('.page-head a.btn').forEach(function (a) { a.textContent = pack.backToFeed; });
      if (emptyState) {
        emptyState.textContent = '';
        emptyState.appendChild(document.createTextNode(pack.savedEmptyPrefix + ' '));
        var st = document.createElement('strong');
        st.textContent = pack.savedEmptyMid;
        emptyState.appendChild(st);
        emptyState.appendChild(document.createTextNode(' ' + pack.savedEmptySuffix));
      }
    } else if (path.indexOf('/feed') !== -1) {
      if (pageH1) pageH1.textContent = pack.feedTitle;
      var refBtn = document.getElementById('refreshFeedBtn');
      if (refBtn) refBtn.textContent = pack.refreshNews;
      document.querySelectorAll('.page-head a.btn').forEach(function (a) { a.textContent = pack.changeCategories; });
      if (emptyState) emptyState.textContent = pack.emptyHome;
    } else if (path.indexOf('/admin/dashboard') !== -1) {
      if (pageH1) pageH1.textContent = pack.adminDashTitle;
      if (pageSub) pageSub.textContent = pack.adminDashSub;
      var sUsers = document.querySelector('#statUsers') && document.querySelector('#statUsers').parentElement.querySelector('.lbl');
      var sArts = document.querySelector('#statArticles') && document.querySelector('#statArticles').parentElement.querySelector('.lbl');
      var sCats = document.querySelector('#statCategories') && document.querySelector('#statCategories').parentElement.querySelector('.lbl');
      var sReads = document.querySelector('#statReads') && document.querySelector('#statReads').parentElement.querySelector('.lbl');
      if (sUsers) sUsers.textContent = pack.statUsersLbl;
      if (sArts) sArts.textContent = pack.statArticlesLbl;
      if (sCats) sCats.textContent = pack.statCategoriesLbl;
      if (sReads) sReads.textContent = pack.statReadsLbl;
      var artChartH3 = document.querySelector('#articlesChart') && document.querySelector('#articlesChart').parentElement.querySelector('h3');
      var readChartH3 = document.querySelector('#readsChart') && document.querySelector('#readsChart').parentElement.querySelector('h3');
      var topH3 = document.querySelector('#topList') && document.querySelector('#topList').parentElement.querySelector('h3');
      if (artChartH3) artChartH3.textContent = pack.articlesByCategoryTitle;
      if (readChartH3) readChartH3.textContent = pack.readsByCategoryTitle;
      if (topH3) topH3.textContent = pack.topArticlesTitle;
      document.querySelectorAll('.bar-row span').forEach(function (sp) {
        if (!sp.getAttribute('data-raw-cat')) sp.setAttribute('data-raw-cat', sp.textContent.trim());
        var rc = sp.getAttribute('data-raw-cat');
        sp.textContent = catMap[rc] || rc;
      });
      document.querySelectorAll('#topList li').forEach(function (li) {
        var tag = li.querySelector('.tag');
        if (tag) {
          if (!tag.getAttribute('data-raw-text')) tag.setAttribute('data-raw-text', tag.textContent.trim());
          var parts = tag.getAttribute('data-raw-text').split('·');
          if (parts.length >= 2) {
            var cName = parts[0].trim();
            var rCount = parts[1].replace(/[^0-9]/g, '').trim();
            tag.textContent = ' ' + (catMap[cName] || cName) + ' · ' + rCount + ' ' + pack.readsWord;
          }
        } else if (li.textContent.trim() === 'No reading activity yet.' || li.getAttribute('data-empty-top') === '1') {
          li.setAttribute('data-empty-top', '1');
          li.textContent = pack.noReadingYet;
        }
      });
    } else if (path.indexOf('/admin/articles') !== -1) {
      if (pageH1) pageH1.textContent = pack.adminArticlesTitle;
      if (pageSub) pageSub.textContent = pack.adminArticlesSub;
      var newArtBtn = document.getElementById('newArticle');
      if (newArtBtn) newArtBtn.textContent = pack.newArticleBtn;
    } else if (emptyState) {
      emptyState.textContent = pack.emptyHome;
    }

    var prefH1 = document.querySelector('.panel h1');
    var savePrefsBtn = document.getElementById('savePrefs');
    if (path.indexOf('/preferences') !== -1) {
      if (prefH1 && pack.prefsTitle) prefH1.textContent = pack.prefsTitle;
      var pSubEl = document.querySelector('.panel .article-meta');
      if (pSubEl && pack.prefSubTxt) pSubEl.textContent = pack.prefSubTxt;
    }
    if (savePrefsBtn && pack.savePrefs) savePrefsBtn.textContent = pack.savePrefs;
    document.querySelectorAll('#prefChips .chip').forEach(function (chip) {
      var rc = chip.getAttribute('data-raw-cat') || chip.getAttribute('data-category') || chip.textContent.trim();
      if (rc) {
        chip.setAttribute('data-raw-cat', rc);
        chip.textContent = catMap[rc] || rc;
      }
    });

    // Modal action buttons
    var modalLink = document.getElementById('modalLink');
    var modalBookmark = document.getElementById('modalBookmark');
    var modalSource = document.getElementById('modalSource');
    if (modalLink) modalLink.textContent = pack.openFullPage;
    if (modalBookmark) {
      modalBookmark.textContent = modalBookmark.classList.contains('is-saved') ? pack.savedBtn : pack.saveForLater;
    }
    if (modalSource) modalSource.textContent = pack.readAtSource;

    var cityMap = CITY_LABELS[activeLang] || CITY_LABELS.English;

    // Translate greeting "Hi, <name>"
    var helloEl = document.querySelector('.nav-right .hello');
    if (helloEl) {
      if (!helloEl.getAttribute('data-raw-name')) {
        var rawH = (helloEl.textContent || '').trim();
        var commaIdx = rawH.indexOf(',');
        helloEl.setAttribute('data-raw-name', commaIdx !== -1 ? rawH.slice(commaIdx + 1).trim() : rawH);
      }
      helloEl.textContent = (pack.hiPrefix || 'Hi,') + ' ' + helloEl.getAttribute('data-raw-name');
    }

    // Translate labels on Preferences, Login, and Register
    document.querySelectorAll('label[for]').forEach(function (lbl) {
      var forId = lbl.getAttribute('for');
      if (forId === 'prefLocalArea' && pack.prefAreaLbl) lbl.textContent = pack.prefAreaLbl;
      else if (forId === 'prefLanguage' && pack.prefLangLbl) lbl.textContent = pack.prefLangLbl;
      else if (forId === 'email' && pack.emailLbl) lbl.textContent = pack.emailLbl;
      else if (forId === 'password' && pack.passLbl) lbl.textContent = pack.passLbl;
      else if (forId === 'name' && pack.nameLbl) lbl.textContent = pack.nameLbl;
      else if (forId === 'localArea' && pack.regAreaLbl) lbl.textContent = pack.regAreaLbl;
    });
    document.querySelectorAll('.panel label:not([for])').forEach(function (lbl) {
      var txt = (lbl.getAttribute('data-raw-lbl') || lbl.textContent || '').trim();
      if (!lbl.getAttribute('data-raw-lbl')) lbl.setAttribute('data-raw-lbl', txt);
      if (txt.indexOf('Favourite Categories') !== -1 && pack.favCatLbl) lbl.textContent = pack.favCatLbl;
      else if (txt.indexOf('What do you want to read') !== -1 && pack.whatReadLbl) lbl.textContent = pack.whatReadLbl;
    });
    if (path.indexOf('/login') !== -1) {
      if (prefH1 && pack.loginTitle) prefH1.textContent = pack.loginTitle;
      var lSub = document.querySelector('.panel .article-meta');
      if (lSub && lSub.textContent.indexOf('Log in') !== -1 && pack.loginSubTxt) lSub.textContent = pack.loginSubTxt;
      var lBtn = document.querySelector('#loginForm button[type="submit"]');
      if (lBtn && pack.loginBtn) lBtn.textContent = pack.loginBtn;
    } else if (path.indexOf('/register') !== -1) {
      if (prefH1 && pack.registerTitle) prefH1.textContent = pack.registerTitle;
      var rBtn = document.querySelector('#registerForm button[type="submit"]');
      if (rBtn && pack.registerBtn) rBtn.textContent = pack.registerBtn;
    }

    // Localize manual city/area input placeholders & current-location buttons
    var prefAreaInp = document.getElementById('prefLocalArea');
    if (prefAreaInp && prefAreaInp.tagName === 'INPUT') {
      prefAreaInp.placeholder = activeLang === 'Telugu'
        ? 'మీ నగరం లేదా ప్రాంతం నమోదు చేయండి...'
        : (activeLang === 'Hindi' ? 'अपना शहर या क्षेत्र दर्ज करें...' : 'Enter your city, town, or area...');
    }
    var regAreaInp = document.getElementById('localArea');
    if (regAreaInp && regAreaInp.tagName === 'INPUT') {
      regAreaInp.placeholder = activeLang === 'Telugu'
        ? 'స్థానిక వార్తల కోసం మీ ప్రాంతం / నగరం నమోదు చేయండి'
        : (activeLang === 'Hindi' ? 'स्थानीय खबरों के लिए अपना शहर या क्षेत्र दर्ज करें' : 'Enter your city, town, or area for Local news');
    }
    ['useCurrentLocPref', 'useCurrentLocReg', 'homeCurrentLocBtn'].forEach(function (btnId) {
      var b = document.getElementById(btnId);
      if (!b) return;
      b.textContent = activeLang === 'Telugu'
        ? 'ప్రస్తుత స్థానం'
        : (activeLang === 'Hindi' ? 'वर्तमान स्थान' : 'Use current location');
    });

    // Localize area part in card badges when it matches a known city
    document.querySelectorAll('.card .badge').forEach(function (badge) {
      var ap = badge.getAttribute('data-area-part');
      var rc = badge.getAttribute('data-raw-cat');
      if (ap) {
        var tCat = catMap[rc] || rc;
        var tArea = cityMap[ap] || ap;
        badge.textContent = tCat + ' · ' + tArea;
      }
    });

    // Update card badges, read labels, and save buttons
    document.querySelectorAll('.card').forEach(function (card) {
      var badge = card.querySelector('.badge');
      if (badge) {
        if (!badge.getAttribute('data-raw-cat')) {
          var bText = badge.textContent || '';
          var rawCatPart = bText.indexOf('·') !== -1 ? bText.split('·')[0].trim() : bText.trim();
          badge.setAttribute('data-raw-cat', rawCatPart);
          if (bText.indexOf('·') !== -1) {
            badge.setAttribute('data-area-part', bText.split('·').slice(1).join('·').trim());
          }
        }
        var rc = badge.getAttribute('data-raw-cat');
        var ap = badge.getAttribute('data-area-part');
        var tCat = catMap[rc] || rc;
        badge.textContent = ap ? (tCat + ' · ' + ap) : tCat;
      }
      var isRead = card.classList.contains('is-read');
      var linkLbl = card.querySelector('.card-meta .btn-link');
      if (linkLbl) linkLbl.textContent = isRead ? pack.readDone : pack.readMore;
    });
    document.querySelectorAll('[data-bookmark-id]').forEach(function (b) {
      var saved = b.classList.contains('is-saved');
      b.textContent = saved ? pack.savedBtn : pack.save;
    });
  }

  var W2N = window.W2N || { ctx: '', userId: '', role: '' };
  W2N.bookmarkedIds = W2N.bookmarkedIds || {};

  /** fetch() wrapper: sends/receives JSON, throws an Error with .status on failure */
  function api(method, url, body) {
    var options = { method: method, headers: {}, credentials: 'same-origin' };
    if (body !== undefined) {
      options.headers['Content-Type'] = 'application/json';
      options.body = JSON.stringify(body);
    }
    return fetch(W2N.ctx + url, options).then(function (res) {
      return res.text().then(function (text) {
        var data = null;
        if (text) {
          try { data = JSON.parse(text); } catch (e) { data = { message: text }; }
        }
        if (!res.ok) {
          var err = new Error((data && (data.message || data.error)) || 'Request failed (' + res.status + ')');
          err.status = res.status;
          err.data = data;
          throw err;
        }
        return data;
      });
    });
  }

  var toastTimer = null;
  function toast(message, type) {
    var t = document.getElementById('toast');
    if (!t) { return; }
    t.textContent = message;
    t.className = 'toast show ' + (type || '');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(function () { t.className = 'toast'; }, 3200);
  }

  function el(tag, cls, text) {
    var e = document.createElement(tag);
    if (cls) { e.className = cls; }
    if (text !== undefined && text !== null) { e.textContent = text; }
    return e;
  }

  function slug(s) {
    return String(s || '').toLowerCase().replace(/[^a-z0-9]+/g, '-');
  }

  function timeAgo(iso) {
    if (!iso) { return ''; }
    var then = new Date(iso).getTime();
    if (isNaN(then)) { return ''; }
    var sec = Math.max(0, Math.floor((Date.now() - then) / 1000));
    if (sec < 60) { return t('justNow'); }
    var min = Math.floor(sec / 60);
    if (min < 60) { return min + ' ' + t('minAgo'); }
    var hr = Math.floor(min / 60);
    if (hr < 24) { return hr + ' ' + t('hrAgo'); }
    var day = Math.floor(hr / 24);
    if (day < 30) { return day + ' ' + (day === 1 ? t('dayAgo') : t('daysAgo')); }
    return new Date(iso).toLocaleDateString();
  }

  function formatDate(iso) {
    if (!iso) { return ''; }
    var d = new Date(iso);
    return isNaN(d.getTime()) ? '' : d.toLocaleString();
  }

  /** Records that the logged-in user opened an article (used to refine the personalized feed). */
  function logRead(articleId, score) {
    if (W2N.role !== 'USER' || !W2N.userId) { return Promise.resolve(null); }
    return api('POST', '/api/history', { articleId: articleId, engagementScore: score || 1 })
      .catch(function () { return null; });
  }

  function toggleBookmark(articleId, btn) {
    if (W2N.role !== 'USER' || !W2N.userId) {
      window.location.href = W2N.ctx + '/login';
      return Promise.resolve(null);
    }
    return api('POST', '/api/bookmarks/' + encodeURIComponent(articleId)).then(function (res) {
      var saved = !!(res && res.bookmarked);
      if (saved) {
        W2N.bookmarkedIds[articleId] = true;
      } else {
        delete W2N.bookmarkedIds[articleId];
      }
      document.querySelectorAll('[data-bookmark-id="' + articleId + '"]').forEach(function (b) {
        b.textContent = saved ? '★ Saved' : '☆ Save';
        b.classList.toggle('is-saved', saved);
      });
      var modalBtn = document.getElementById('modalBookmark');
      if (modalBtn && modalBtn.getAttribute('data-article-id') === articleId) {
        modalBtn.textContent = saved ? '★ Saved' : '☆ Save for later';
        modalBtn.classList.toggle('is-saved', saved);
      }
      toast(saved ? 'Saved for later' : 'Removed from saved', 'success');
      if (W2N.onBookmarkChange) { W2N.onBookmarkChange(articleId, saved); }
      return saved;
    }).catch(function (e) {
      toast(e.message, 'error');
    });
  }

  /* ---------------------------------------------------------------- article card */
  function renderCard(article, onOpen) {
    var card = el('article', 'card cat-' + slug(article.category) + (article.read ? ' is-read' : ''));
    card.tabIndex = 0;

    var banner = el('div', 'card-banner');
    if (article.imageUrl) {
      var img = document.createElement('img');
      img.src = article.imageUrl;
      img.alt = '';
      img.loading = 'lazy';
      img.onerror = function () { img.remove(); };
      banner.appendChild(img);
    }
    var badgeText = (article.category === 'Local' && article.localArea) ? ('Local · ' + article.localArea) : article.category;
    banner.appendChild(el('span', 'badge', badgeText));

    if (W2N.role === 'USER' && W2N.userId) {
      var isSaved = !!W2N.bookmarkedIds[article.id];
      var saveBtn = el('button', 'bookmark-btn' + (isSaved ? ' is-saved' : ''), isSaved ? t('savedBtn') : t('save'));
      saveBtn.type = 'button';
      saveBtn.setAttribute('data-bookmark-id', article.id);
      saveBtn.title = 'Save for later';
      saveBtn.addEventListener('click', function (e) {
        e.stopPropagation();
        toggleBookmark(article.id, saveBtn);
      });
      banner.appendChild(saveBtn);
    }

    card.appendChild(banner);

    var body = el('div', 'card-body');
    body.appendChild(el('h3', 'card-title', article.title));
    body.appendChild(el('p', 'card-summary', article.summary));
    var meta = el('div', 'card-meta');
    meta.appendChild(el('span', null, (article.source || 'Way2News') + ' · ' + timeAgo(article.publishedAt)));
    meta.appendChild(el('span', 'btn-link', article.read ? t('readDone') : t('readMore')));
    body.appendChild(meta);
    card.appendChild(body);

    function open() { openModal(article, card, onOpen); }
    card.addEventListener('click', open);
    card.addEventListener('keydown', function (e) { if (e.key === 'Enter') { open(); } });
    return card;
  }

  /* ---------------------------------------------------------------- article popup */
  function openModal(article, card, onOpen) {
    var modal = document.getElementById('modal');
    if (!modal) { return; }
    var box = document.getElementById('modalBox');
    box.className = 'modal-box cat-' + slug(article.category);
    document.getElementById('modalTitle').textContent = article.title;
    var cat = document.getElementById('modalCategory');
    cat.textContent = article.category;
    cat.className = 'tag';
    document.getElementById('modalSummary').textContent = article.summary;
    var full = document.getElementById('modalContent');
    full.textContent = article.content || '';
    full.classList.toggle('hidden', !article.content);
    document.getElementById('modalMeta').textContent =
      (article.source || 'Way2News') + ' · ' + formatDate(article.publishedAt);
    document.getElementById('modalLink').href = W2N.ctx + '/article/' + article.id;

    var modalBookmark = document.getElementById('modalBookmark');
    if (modalBookmark) {
      if (W2N.role === 'USER' && W2N.userId) {
        var isSaved = !!W2N.bookmarkedIds[article.id];
        modalBookmark.setAttribute('data-article-id', article.id);
        modalBookmark.textContent = isSaved ? '★ Saved' : '☆ Save for later';
        modalBookmark.classList.toggle('is-saved', isSaved);
        modalBookmark.classList.remove('hidden');
      } else {
        modalBookmark.classList.add('hidden');
      }
    }

    var source = document.getElementById('modalSource');
    if (source) {
      if (article.sourceUrl && /^https?:\/\//i.test(article.sourceUrl)) {
        source.href = article.sourceUrl;
        source.classList.remove('hidden');
      } else {
        source.classList.add('hidden');
      }
    }
    modal.classList.remove('hidden');

    logRead(article.id, 1).then(function () {
      if (card) {
        card.classList.add('is-read');
        var label = card.querySelector('.card-meta .btn-link');
        if (label) { label.textContent = 'Read ✓'; }
      }
      article.read = true;
      if (onOpen) { onOpen(article); }
    });
  }

  function closeModal() {
    var modal = document.getElementById('modal');
    if (modal) { modal.classList.add('hidden'); }
  }

  function loadBookmarkedIds() {
    if (W2N.role !== 'USER' || !W2N.userId) { return Promise.resolve(); }
    return api('GET', '/api/bookmarks/' + encodeURIComponent(W2N.userId) + '/ids').then(function (ids) {
      W2N.bookmarkedIds = {};
      (ids || []).forEach(function (id) { W2N.bookmarkedIds[id] = true; });
      document.querySelectorAll('[data-bookmark-id]').forEach(function (b) {
        var id = b.getAttribute('data-bookmark-id');
        var saved = !!W2N.bookmarkedIds[id];
        b.textContent = saved ? '★ Saved' : '☆ Save';
        b.classList.toggle('is-saved', saved);
      });
    }).catch(function () { return null; });
  }

  /* ---------------------------------------------------------------- page wiring */
  function init() {
    var langSelect = document.getElementById('langSelect');
    var initialLang = (W2N.role === 'USER' && W2N.preferredLanguage)
      ? W2N.preferredLanguage
      : (function () { try { return localStorage.getItem('w2n_lang') || 'English'; } catch (e) { return 'English'; } })();
    W2N.currentLang = initialLang;
    applyUiLanguage(initialLang);
    if (langSelect) {
      if (!Array.from(langSelect.options).some(function(o){ return o.value === initialLang; })) {
        initialLang = 'English';
        W2N.currentLang = 'English';
      }
      langSelect.value = initialLang;
      langSelect.addEventListener('change', function () {
        var chosen = langSelect.value || 'English';
        W2N.currentLang = chosen;
        applyUiLanguage(chosen);
        try { localStorage.setItem('w2n_lang', chosen); } catch (e) {}
        if (W2N.role === 'USER' && W2N.userId) {
          api('PUT', '/api/users/' + encodeURIComponent(W2N.userId) + '/language', { language: chosen })
            .catch(function () { return null; })
            .then(function () {
              toast('Language switched to ' + chosen, 'success');
              if (W2N.onLanguageChange) { W2N.onLanguageChange(chosen); }
            });
        } else {
          toast('Language switched to ' + chosen, 'success');
          if (W2N.onLanguageChange) { W2N.onLanguageChange(chosen); }
        }
      });
    }

    loadBookmarkedIds();

    var modalBookmark = document.getElementById('modalBookmark');
    if (modalBookmark) {
      modalBookmark.addEventListener('click', function () {
        var id = modalBookmark.getAttribute('data-article-id');
        if (id) { toggleBookmark(id, modalBookmark); }
      });
    }

    var logout = document.getElementById('logoutBtn');
    if (logout) {
      logout.addEventListener('click', function () {
        api('POST', '/api/auth/logout').catch(function () { return null; }).then(function () {
          window.location.href = W2N.ctx + '/';
        });
      });
    }
    var toggle = document.getElementById('navToggle');
    var nav = document.getElementById('mainNav');
    if (toggle && nav) {
      toggle.addEventListener('click', function () { nav.classList.toggle('open'); });
    }
    var modal = document.getElementById('modal');
    if (modal) {
      modal.addEventListener('click', function (e) { if (e.target === modal) { closeModal(); } });
      var closeBtn = document.getElementById('modalClose');
      if (closeBtn) { closeBtn.addEventListener('click', closeModal); }
    }
    document.addEventListener('keydown', function (e) {
      if (e.key === 'Escape') {
        closeModal();
        var form = document.getElementById('formModal');
        if (form) { form.classList.add('hidden'); }
      }
    });
  }

  W2N.api = api;
  W2N.toast = toast;
  W2N.el = el;
  W2N.slug = slug;
  W2N.timeAgo = timeAgo;
  W2N.formatDate = formatDate;
  W2N.logRead = logRead;
  W2N.toggleBookmark = toggleBookmark;
  W2N.renderCard = renderCard;
  W2N.closeModal = closeModal;
  W2N.applyUiLanguage = applyUiLanguage;
  W2N.t = t;
  W2N.translateCategory = translateCategory;
  function detectCurrentLocation(inputEl, btnEl, onDetected) {
    if (!navigator.geolocation) {
      toast('Geolocation is not supported in this browser; please enter your area manually.', 'error');
      return;
    }
    var origText = btnEl ? btnEl.textContent : '';
    if (btnEl) { btnEl.disabled = true; btnEl.textContent = '...'; }
    navigator.geolocation.getCurrentPosition(function (pos) {
      var lat = pos.coords.latitude;
      var lon = pos.coords.longitude;
      var url = 'https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=' +
        encodeURIComponent(lat) + '&lon=' + encodeURIComponent(lon);
      fetch(url, { headers: { 'Accept': 'application/json' } })
        .then(function (r) { return r.json(); })
        .then(function (data) {
          var addr = (data && data.address) || {};
          var place = addr.city || addr.town || addr.village || addr.suburb || addr.county || addr.state_district || '';
          if (place && inputEl) {
            inputEl.value = place;
            toast('Location set to ' + place, 'success');
            if (typeof onDetected === 'function') { onDetected(place); }
          } else {
            toast('Could not resolve city name; please enter it manually.', 'error');
          }
        })
        .catch(function () {
          toast('Could not fetch location name; please enter it manually.', 'error');
        })
        .then(function () {
          if (btnEl) { btnEl.disabled = false; btnEl.textContent = origText; }
        });
    }, function () {
      toast('Location permission denied; please enter your area manually.', 'error');
      if (btnEl) { btnEl.disabled = false; btnEl.textContent = origText; }
    }, { timeout: 8000 });
  }

  W2N.detectCurrentLocation = detectCurrentLocation;
  window.W2N = W2N;

  init();
})();
