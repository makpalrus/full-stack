-- Add a larger starter dictionary. The same words power review cards, the vocabulary page, and mini-games.
INSERT INTO words (kazakh, english, difficulty, cefr_level, topic, example_kazakh, example_english)
SELECT v.kz, v.en, v.difficulty, v.level, v.topic, v.example_kz, v.example_en
FROM (VALUES
('алма','apple','EASY','A1','Food and drink','Мен алма жеймін.','I eat an apple.'),
('нан','bread','EASY','A1','Food and drink','Дастарқанда нан бар.','There is bread on the table.'),
('сүт','milk','EASY','A1','Food and drink','Мен сүт ішемін.','I drink milk.'),
('шай','tea','EASY','A1','Food and drink','Әжем шай ішеді.','My grandmother drinks tea.'),
('ет','meat','EASY','A1','Food and drink','Біз ет сатып алдық.','We bought meat.'),
('тамақ','food','EASY','A1','Food and drink','Тамақ дайын.','The food is ready.'),
('көкөніс','vegetable','MEDIUM','A2','Food and drink','Мен көкөніс салатын жақсы көремін.','I like vegetable salad.'),
('дәмді','delicious','MEDIUM','A2','Food and drink','Бұл сорпа өте дәмді.','This soup is very delicious.'),
('ана','mother','EASY','A1','Family','Менің анам үйде.','My mother is at home.'),
('әке','father','EASY','A1','Family','Әкем жұмысқа барады.','My father goes to work.'),
('әпке','older sister','EASY','A1','Family','Әпкем кітап оқиды.','My older sister reads a book.'),
('аға','older brother','EASY','A1','Family','Ағам қалада тұрады.','My older brother lives in the city.'),
('отбасы','family','EASY','A1','Family','Менің отбасым үлкен.','My family is big.'),
('бала','child','EASY','A1','Family','Бала мектепке барады.','The child goes to school.'),
('қыз','girl','EASY','A1','Family','Қыз сурет салып отыр.','The girl is drawing.'),
('ұл','boy','EASY','A1','Family','Ұл доп ойнап жүр.','The boy is playing with a ball.'),
('ата','grandfather','EASY','A1','Family','Атам ауылда тұрады.','My grandfather lives in a village.'),
('әже','grandmother','EASY','A1','Family','Әжем дәмді бауырсақ пісіреді.','My grandmother makes delicious baursak.'),
('автобус','bus','EASY','A1','Travel','Мен автобуспен жұмысқа барамын.','I go to work by bus.'),
('пойыз','train','EASY','A1','Travel','Пойыз сағат сегізде келеді.','The train arrives at eight o’clock.'),
('билет','ticket','EASY','A1','Travel','Маған Алматыға билет керек.','I need a ticket to Almaty.'),
('қала','city','EASY','A1','Travel','Алматы — үлкен қала.','Almaty is a big city.'),
('көше','street','EASY','A1','Travel','Бұл көше кең.','This street is wide.'),
('әуежай','airport','MEDIUM','A2','Travel','Әуежай қалаға жақын.','The airport is near the city.'),
('такси','taxi','EASY','A1','Travel','Біз таксимен қонақүйге бардық.','We went to the hotel by taxi.'),
('аялдама','bus stop','MEDIUM','A2','Travel','Аялдама осы көшеде.','The bus stop is on this street.'),
('оңға','to the right','MEDIUM','A2','Travel','Келесі көшеден оңға бұрылыңыз.','Turn right at the next street.'),
('солға','to the left','MEDIUM','A2','Travel','Дәріханаға жету үшін солға бұрылыңыз.','Turn left to get to the pharmacy.'),
('таң','morning','EASY','A1','Daily routine','Мен таңертең ерте тұрамын.','I get up early in the morning.'),
('кеш','evening','EASY','A1','Daily routine','Кешке біз бірге тамақ ішеміз.','We eat together in the evening.'),
('бүгін','today','EASY','A1','Time','Бүгін күн жылы.','Today is warm.'),
('ертең','tomorrow','EASY','A1','Time','Ертең сабақ болады.','There is a lesson tomorrow.'),
('жұмыс','work','EASY','A1','Daily routine','Менің жұмысым қызықты.','My work is interesting.'),
('бару','to go','EASY','A1','Verbs','Мен дүкенге баруым керек.','I need to go to the shop.'),
('келу','to come','EASY','A1','Verbs','Досым бүгін қонаққа келеді.','My friend is coming over today.'),
('сөйлеу','to speak','MEDIUM','A2','Verbs','Мен қазақша сөйлеуді үйреніп жүрмін.','I am learning to speak Kazakh.'),
('жазу','to write','EASY','A1','Verbs','Ол хат жазып отыр.','They are writing a letter.'),
('оқу','to read; to study','EASY','A1','Verbs','Мен университетте оқимын.','I study at university.'),
('ұйықтау','to sleep','MEDIUM','A2','Verbs','Бала ерте ұйықтайды.','The child goes to sleep early.'),
('ояну','to wake up','MEDIUM','A2','Verbs','Мен сағат жетіде оянамын.','I wake up at seven.'),
('қызыл','red','EASY','A1','Colors','Мен қызыл алма сатып алдым.','I bought a red apple.'),
('көк','blue','EASY','A1','Colors','Аспан көк.','The sky is blue.'),
('жасыл','green','EASY','A1','Colors','Бақта жасыл ағаштар өседі.','Green trees grow in the garden.'),
('ақ','white','EASY','A1','Colors','Қыста қар ақ болады.','Snow is white in winter.'),
('қара','black','EASY','A1','Colors','Оның қара сөмкесі бар.','They have a black bag.'),
('үлкен','big','EASY','A1','Descriptions','Біздің университет үлкен.','Our university is big.'),
('кішкентай','small','EASY','A1','Descriptions','Бұл кішкентай бөлме.','This is a small room.'),
('жақсы','good; well','EASY','A1','Descriptions','Мен бүгін өзімді жақсы сезінемін.','I feel well today.'),
('мүмкіндік','opportunity','HARD','B1','Study and work','Бұл жақсы мүмкіндік.','This is a good opportunity.'),
('жауапкершілік','responsibility','HARD','B2','Study and work','Жауапкершілік маңызды қасиет.','Responsibility is an important quality.'),
('шешім','decision','HARD','B1','Study and work','Біз дұрыс шешім қабылдадық.','We made the right decision.'),
('қоршаған орта','environment','HARD','B2','Nature','Қоршаған ортаны қорғау керек.','We should protect the environment.'),
('тәжірибе','experience','HARD','B1','Study and work','Оның жұмыс тәжірибесі мол.','They have a lot of work experience.'),
('қауіпсіздік','safety','HARD','B1','Travel','Жол қауіпсіздігін сақтау керек.','Road safety must be observed.'),
('таңдау','choice; to choose','HARD','B1','Everyday life','Бұл сенің таңдауың.','This is your choice.'),
('қорытынды','conclusion','HARD','B2','Study and work','Сабақтың соңында қорытынды жасадық.','We made a conclusion at the end of the lesson.'),
('жетістік','achievement','HARD','B1','Study and work','Бұл — үлкен жетістік.','This is a great achievement.'),
('қатысу','to participate','HARD','B1','Study and work','Ол жобаға белсенді қатысты.','They actively participated in the project.'),
('ұсыну','to suggest; to offer','HARD','B1','Study and work','Мен жаңа жоспар ұсындым.','I suggested a new plan.'),
('даму','development','HARD','B2','Study and work','Тіл үйрену үшін тұрақты даму қажет.','Steady development is needed to learn a language.'),
('қоғам','society','HARD','B2','People','Білім қоғам үшін маңызды.','Education is important for society.')
) AS v(kz,en,difficulty,level,topic,example_kz,example_en)
WHERE NOT EXISTS (SELECT 1 FROM words w WHERE w.kazakh=v.kz AND w.english=v.en);

INSERT INTO lessons (title, description, content)
SELECT v.title, v.description, v.content
FROM (VALUES
('Food and ordering','Learn common food words and order politely in a cafe.','Learn words for apples, bread, milk, tea, meat, and vegetables. Practice: "Маған шай беріңізші" means "Tea, please."'),
('Family and people','Talk about relatives and introduce people in your family.','Practice family words such as ана (mother), әке (father), әпке (older sister), аға (older brother), ата (grandfather), and әже (grandmother).'),
('Travel and transport','Ask for tickets, find places, and use public transport.','Learn автобус (bus), пойыз (train), билет (ticket), әуежай (airport), and аялдама (bus stop). Use оңға (right) and солға (left) for directions.'),
('Colors and descriptions','Describe people, objects, and places with common adjectives.','Learn colors қызыл (red), көк (blue), жасыл (green), ақ (white), and қара (black). Add үлкен (big), кішкентай (small), and жақсы (good).'),
('Daily routines','Talk about your day, study, and daily activities.','Practice бүгін (today), ертең (tomorrow), таң (morning), кеш (evening), жұмыс (work), оқу (study), жазу (write), and ұйықтау (sleep).')
) AS v(title,description,content)
WHERE NOT EXISTS (SELECT 1 FROM lessons l WHERE l.title=v.title);

INSERT INTO quizzes (title, lesson_id)
SELECT v.quiz_title, l.id
FROM (VALUES
('Food and ordering - Variant 1','Food and ordering'),('Food and ordering - Variant 2','Food and ordering'),
('Family and people - Variant 1','Family and people'),('Family and people - Variant 2','Family and people'),
('Travel and transport - Variant 1','Travel and transport'),('Travel and transport - Variant 2','Travel and transport'),
('Colors and descriptions - Variant 1','Colors and descriptions'),('Colors and descriptions - Variant 2','Colors and descriptions'),
('Daily routines - Variant 1','Daily routines'),('Daily routines - Variant 2','Daily routines')
) AS v(quiz_title,lesson_title)
JOIN lessons l ON l.title=v.lesson_title
WHERE NOT EXISTS (SELECT 1 FROM quizzes q WHERE q.title=v.quiz_title);

INSERT INTO questions (text, option1, option2, option3, option4, correct_option, quiz_id)
SELECT v.prompt,v.option1,v.option2,v.option3,v.option4,v.correct,q.id
FROM (VALUES
('Food and ordering - Variant 1','How do you say "apple" in Kazakh?','алма','нан','сүт','ет',1),
('Food and ordering - Variant 1','Choose the Kazakh word for "bread".','шай','нан','тамақ','көкөніс',2),
('Food and ordering - Variant 1','Which word means "milk"?','ет','алма','сүт','шай',3),
('Food and ordering - Variant 1','How do you say "delicious"?','үлкен','дәмді','жақсы','кішкентай',2),
('Food and ordering - Variant 2','Choose the Kazakh word for "tea".','сүт','шай','нан','ет',2),
('Food and ordering - Variant 2','Which word means "food"?','тамақ','алма','сүт','билет',1),
('Food and ordering - Variant 2','How do you say "vegetable"?','көкөніс','қызыл','жұмыс','көше',1),
('Food and ordering - Variant 2','Choose the word for "meat".','нан','ет','шай','су',2),
('Family and people - Variant 1','How do you say "mother" in Kazakh?','әке','ана','әже','қыз',2),
('Family and people - Variant 1','Which word means "father"?','ата','аға','әке','ұл',3),
('Family and people - Variant 1','Choose the Kazakh word for "older sister".','әпке','ана','әже','қыз',1),
('Family and people - Variant 1','Which word means "family"?','бала','отбасы','дос','қала',2),
('Family and people - Variant 2','How do you say "grandmother"?','әже','ата','әпке','ана',1),
('Family and people - Variant 2','Choose the word for "older brother".','әке','аға','ұл','бала',2),
('Family and people - Variant 2','Which word means "child"?','қыз','ұл','бала','отбасы',3),
('Family and people - Variant 2','How do you say "grandfather"?','ата','аға','әке','әпке',1),
('Travel and transport - Variant 1','How do you say "bus" in Kazakh?','пойыз','автобус','такси','билет',2),
('Travel and transport - Variant 1','Which word means "train"?','әуежай','көше','пойыз','аялдама',3),
('Travel and transport - Variant 1','Choose the Kazakh word for "ticket".','билет','қала','автобус','жұмыс',1),
('Travel and transport - Variant 1','How do you say "airport"?','аялдама','әуежай','көше','қала',2),
('Travel and transport - Variant 2','Which word means "city"?','ауыл','көше','қала','үй',3),
('Travel and transport - Variant 2','How do you say "bus stop"?','аялдама','әуежай','билет','пойыз',1),
('Travel and transport - Variant 2','Choose the word for "to the right".','солға','оңға','жақсы','ертең',2),
('Travel and transport - Variant 2','Which word means "taxi"?','автобус','такси','пойыз','көше',2),
('Colors and descriptions - Variant 1','How do you say "red" in Kazakh?','көк','ақ','қызыл','жасыл',3),
('Colors and descriptions - Variant 1','Which word means "blue"?','қара','көк','қызыл','ақ',2),
('Colors and descriptions - Variant 1','Choose the Kazakh word for "green".','жасыл','жақсы','үлкен','қара',1),
('Colors and descriptions - Variant 1','How do you say "white"?','ақ','көк','қызыл','қара',1),
('Colors and descriptions - Variant 2','Which word means "black"?','жасыл','ақ','қара','көк',3),
('Colors and descriptions - Variant 2','How do you say "big" in Kazakh?','кішкентай','үлкен','жақсы','қызыл',2),
('Colors and descriptions - Variant 2','Choose the word for "small".','үлкен','жақсы','кішкентай','қара',3),
('Colors and descriptions - Variant 2','Which word means "good"?','жақсы','жасыл','үлкен','ақ',1),
('Daily routines - Variant 1','How do you say "today" in Kazakh?','ертең','бүгін','таң','кеш',2),
('Daily routines - Variant 1','Which word means "tomorrow"?','бүгін','кеш','ертең','жұмыс',3),
('Daily routines - Variant 1','Choose the Kazakh word for "morning".','кеш','таң','бүгін','ертең',2),
('Daily routines - Variant 1','How do you say "to study"?','жазу','оқу','келу','бару',2),
('Daily routines - Variant 2','Which word means "evening"?','таң','кеш','бүгін','ертең',2),
('Daily routines - Variant 2','How do you say "to write" in Kazakh?','сөйлеу','ұйықтау','жазу','ояну',3),
('Daily routines - Variant 2','Choose the word for "to sleep".','бару','оқу','ұйықтау','келу',3),
('Daily routines - Variant 2','Which word means "to wake up"?','ояну','сөйлеу','жазу','жұмыс',1)
) AS v(quiz_title,prompt,option1,option2,option3,option4,correct)
JOIN quizzes q ON q.title=v.quiz_title
WHERE NOT EXISTS (SELECT 1 FROM questions existing WHERE existing.quiz_id=q.id AND existing.text=v.prompt);
