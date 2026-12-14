ALTER TABLE grammar_lessons
    ADD COLUMN IF NOT EXISTS lecture_content TEXT NOT NULL DEFAULT '';

UPDATE grammar_lessons
SET grammar_point = 'Basic Kazakh word order: subject + object + verb (SOV)',
    lecture_content = $lecture$A basic Kazakh sentence often follows this order: subject, object, then verb. The subject tells us who is doing the action. The object tells us what receives the action. The verb usually comes at the end. English commonly places the verb before the object, so this is one of the first patterns an English speaker should practise.

For example, the sentence in this lecture means “I eat an apple.” Men is “I”, alma is “an apple”, and zheimin is “eat”. The action comes last. When you make a new sentence, first choose the person, then the thing or person involved, and place the action at the end.

Extra information usually stays close to the word it describes. An adjective normally comes before its noun. A time or place phrase can be placed before the verb to give context. The exact order can change to emphasize something, but the subject–object–verb pattern is a reliable starting point.

Kazakh verb endings often show who is doing the action. Because of this, speakers sometimes leave out a pronoun when the person is already clear. Beginners can keep the pronoun while learning the endings; it makes the sentence easier to understand.

Study the pattern as a frame, not as a word-for-word translation from English. Build several short sentences using different subjects and objects, and check that the verb is at the end. Read each sentence aloud and notice how the ending of the verb connects the action to the subject.$lecture$
WHERE lesson_order = 1;

UPDATE grammar_lessons
SET grammar_point = 'Plural endings: -lar/-ler, -dar/-der, -tar/-ter',
    lecture_content = $lecture$Kazakh nouns form the plural by adding an ending to the noun. The ending has several sound variants. The choice depends on vowel harmony and on the final sound of the noun. The main groups are -lar/-ler, -dar/-der, and -tar/-ter. These are variants of one plural idea, not separate meanings.

Vowel harmony means that the suffix usually matches the front or back quality of the last vowel in the word. A back-vowel word generally takes the back-vowel form, while a front-vowel word generally takes the front-vowel form. The final sound also matters: after many vowels and sonorant sounds the l-form is used; after voiced consonants the d-form is common; after voiceless consonants the t-form is common. Learn the pattern with examples and listen to how the sounds connect.

The example kitap-tar means “books”. The final sound of kitap is voiceless, so the plural begins with t. In the same way, choose the suffix that is easiest to pronounce after the noun while keeping vowel harmony.

An important difference from English is that a number already tells us that a noun is plural. After a number, Kazakh commonly leaves the noun in its singular form: “three book” in the structure, rather than adding another plural ending. Do not automatically add a plural suffix just because English uses one.

When learning a new noun, practise it in three forms: the singular word, the plural word, and a phrase with a number. This helps you remember both the sound changes and the number rule.$lecture$
WHERE lesson_order = 2;

UPDATE grammar_lessons
SET grammar_point = 'Dative case: direction, destination, and recipient',
    lecture_content = $lecture$The dative case marks a destination, direction, or recipient. In English, these meanings are often shown with words such as “to” or “toward”. In Kazakh, the meaning is usually attached to the noun as a suffix.

The common suffix forms include -ga/-ge and -qa/-ke. Choose the front or back vowel form by vowel harmony. The first consonant also changes to fit the final sound of the noun: after a vowel or a voiced/sonorant sound, a g-form is commonly used; after a voiceless sound such as k or q, a q-form is used. The example mektep-ke means “to school”. The suffix is attached directly to the place noun.

Use this case when saying where someone is going: “I go to school.” It can also identify the person who receives something, as in “I give a book to my friend.” The noun that names the destination or recipient carries the dative ending.

Do not confuse destination with location. A sentence meaning “I am at school” describes a place where someone is located; a sentence meaning “I am going to school” describes movement toward a destination. These meanings can require different case endings.

To build a sentence, find the destination or recipient first, attach the appropriate dative ending, and then place the phrase in the sentence. Check the last vowel and final consonant before choosing the suffix. Practise the same noun in a destination phrase and a location phrase so the difference becomes clear.$lecture$
WHERE lesson_order = 3;

UPDATE grammar_lessons
SET grammar_point = 'Accusative case: marking a specific direct object',
    lecture_content = $lecture$The accusative case marks a specific direct object: the person or thing that receives the action. English usually signals this relationship through word order. Kazakh can mark it with a suffix on the object, while keeping the verb at the end of the sentence.

Common accusative suffixes are -ny/-ni, -dy/-di, and -ty/-ti. The vowel follows vowel harmony, and the initial consonant changes according to the final sound of the noun. After a vowel, an n-form is common; after voiced sounds, a d-form is common; after voiceless sounds, a t-form is common. In the example kitap-ty, the word for book takes the t-form before the verb “read”.

The key idea is specificity. A marked object often refers to a particular or already known thing: “I am reading the book.” A general, indefinite object may appear without the accusative ending, depending on the sentence and context. This distinction is not always identical to English articles, so learn it through full examples.

The accusative does not mean “to”. Compare the roles: a destination or recipient uses the dative case, while the specific thing acted upon uses the accusative. Ask yourself whether the noun answers “to whom/where?” or “what/who is being acted on?”

When checking a sentence, locate the verb, ask what receives that action, and decide whether the object is specific. Then select the ending that matches the noun’s vowel harmony and final sound. Keep the object before the verb in the basic sentence pattern.$lecture$
WHERE lesson_order = 4;

UPDATE grammar_lessons
SET grammar_point = 'Possessive endings: showing who owns a noun',
    lecture_content = $lecture$Kazakh can show possession by attaching an ending to the thing that is owned. English often uses a separate word such as “my”, but Kazakh commonly marks the noun itself. A possessor can also be named before it, so both the owner and the ownership ending may appear in one phrase.

The example menin uyim means “my house”. Menin identifies the owner as “my”, and the ending on uy shows that the house belongs to the speaker. The exact possessive ending changes with vowel harmony and with the final sound of the noun. For a first-person singular owner, a consonant-final noun commonly takes a form such as -ym/-im; a vowel-final noun commonly takes -m.

The same principle applies to other owners: the noun ending changes to match whether the owner is “you”, “he/she”, “we”, or “they”. Learn each person together with a complete noun phrase rather than memorizing a suffix on its own. The owner can be omitted when the context already makes it clear, but the possessive ending remains useful information.

Do not mistake a possessive ending for a plural ending. A plural ending tells us there is more than one noun; a possessive ending tells us who the noun belongs to. A noun can sometimes carry more than one ending, and the order of endings follows Kazakh word-building rules.

To practise, start with one noun such as “house” or “book”. Say “my house”, “your house”, and “their house”. Notice which part names the owner and which part changes on the noun. Always check vowel harmony before selecting the ending.$lecture$
WHERE lesson_order = 5;

UPDATE grammar_lessons
SET grammar_point = 'Present habitual: routines, habits, and general facts',
    lecture_content = $lecture$Kazakh present-habitual verb forms describe routines, repeated actions, and general facts. They can also refer to an action expected in the near future, so the surrounding context helps determine the English translation.

The example men qazaqsha soileimin means “I speak Kazakh.” The subject is men (“I”), and the verb ending identifies the speaker. Kazakh verbs change their endings according to the subject. A common way to build this form is to attach a present-habitual marker to the verb stem and then add the personal ending. The marker and ending vary with vowel harmony and with the final sound of the stem.

Do not try to translate each suffix as a separate English word. Learn the whole form with its subject and meaning. For example, practise “I speak”, “you speak”, and “we speak” as complete patterns. Compare the endings and notice how they change with the person.

This form differs from a simple past form, which describes an action that happened before now. It also differs from a progressive expression that emphasizes an action happening at this very moment. The same Kazakh form may have more than one natural English translation, so pay attention to time words and the situation.

To make a sentence, choose the verb stem, form the habitual present, and place the verb at the end of the sentence. Add a time phrase such as “every day” when you want to make the routine explicit. Read the complete sentence aloud and practise changing only the subject to hear the personal endings.$lecture$
WHERE lesson_order = 6;

CREATE TABLE IF NOT EXISTS grammar_quiz_questions (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    lesson_id BIGINT NOT NULL REFERENCES grammar_lessons(id) ON DELETE CASCADE,
    question_order INTEGER NOT NULL,
    prompt VARCHAR(500) NOT NULL,
    option1 VARCHAR(300) NOT NULL,
    option2 VARCHAR(300) NOT NULL,
    option3 VARCHAR(300) NOT NULL,
    option4 VARCHAR(300) NOT NULL,
    correct_option INTEGER NOT NULL CHECK (correct_option BETWEEN 1 AND 4),
    explanation VARCHAR(1000) NOT NULL,
    UNIQUE (lesson_id, question_order)
);

CREATE TABLE IF NOT EXISTS grammar_lesson_progress (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    lesson_id BIGINT NOT NULL REFERENCES grammar_lessons(id) ON DELETE CASCADE,
    attempt_count INTEGER NOT NULL DEFAULT 0,
    best_score INTEGER NOT NULL DEFAULT 0 CHECK (best_score BETWEEN 0 AND 5),
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    last_attempt_at TIMESTAMP NOT NULL,
    CONSTRAINT ux_grammar_progress_user_lesson UNIQUE (user_id, lesson_id)
);

CREATE INDEX IF NOT EXISTS ix_grammar_quiz_lesson_order
    ON grammar_quiz_questions(lesson_id, question_order);

INSERT INTO grammar_quiz_questions
    (lesson_id, question_order, prompt, option1, option2, option3, option4, correct_option, explanation)
SELECT l.id, q.question_order, q.prompt, q.option1, q.option2, q.option3, q.option4, q.correct_option, q.explanation
FROM grammar_lessons l
JOIN (VALUES
    (1,1,'Where does the verb usually appear in a basic Kazakh sentence?','At the beginning','After the subject and object, at the end','Before the object','It is always omitted',2,'The usual basic pattern is subject + object + verb.'),
    (1,2,'Which pattern is the basic Kazakh word order?','SVO: subject + verb + object','VSO: verb + subject + object','SOV: subject + object + verb','OVS: object + verb + subject',3,'SOV is the reliable basic pattern for beginners.'),
    (1,3,'In “Men alma zheimin” (I eat an apple), what does “alma” name?','The subject','The object','The verb ending','The time',2,'Alma is the object: the thing being eaten.'),
    (1,4,'Why can a Kazakh speaker sometimes leave out a pronoun?','The verb ending can show the subject','Pronouns are not allowed','The object replaces every pronoun','Only questions have pronouns',1,'Personal endings often make the subject clear from context.'),
    (1,5,'Where does an adjective usually appear in relation to its noun?','After the verb','After the noun','Before the noun','At the end of every sentence',3,'A descriptive adjective normally comes before the noun it describes.'),

    (2,1,'What helps you choose the front-vowel or back-vowel plural form?','Word length','Vowel harmony','Sentence tense','The subject pronoun',2,'Plural suffix vowels usually follow vowel harmony.'),
    (2,2,'Which plural group is commonly used after a voiceless consonant?','-lar / -ler','-dar / -der','-tar / -ter','-ym / -im',3,'The t-form commonly follows a voiceless final sound.'),
    (2,3,'What does the example “kitap-tar” mean?','A book','To the book','Books','My book',3,'The plural ending makes the noun mean “books”.'),
    (2,4,'How is a noun commonly used after a number in Kazakh?','It always takes a plural ending','It commonly stays singular','It changes into a verb','It takes the dative ending',2,'The number already expresses quantity, so the noun commonly stays singular.'),
    (2,5,'Why are there several plural suffix forms?','They express different tenses','They depend on harmony and the final sound','They are chosen randomly','They show who owns the noun',2,'The suffix changes its sounds to fit the noun.'),

    (3,1,'What does the dative case commonly express?','A specific direct object','A past action','A destination, direction, or recipient','A plural noun',3,'Use the dative for “to” meanings such as destinations and recipients.'),
    (3,2,'In “mektep-ke” (to school), what role does the ending show?','Destination','Possession','Plural','Past tense',1,'The ending marks school as the destination.'),
    (3,3,'Which choice should you check when selecting a dative ending?','Vowel harmony and the final sound','Only the sentence length','The English article','The speaker’s age',1,'Both vowel harmony and the noun’s last sound influence the suffix.'),
    (3,4,'Which meaning is a destination rather than a location?','I am at school','I go to school','The school is large','I study every day',2,'“I go to school” expresses movement toward a destination.'),
    (3,5,'In “I give a book to my friend”, which noun takes the dative meaning?','The book','The friend','The action “give”','The speaker',2,'The friend is the recipient of the book.'),

    (4,1,'What does the accusative case mark?','A destination','The owner of a noun','A specific direct object','A habitual action',3,'The accusative marks the specific thing or person receiving an action.'),
    (4,2,'In “kitap-ty” (the book, as the object), what does the ending mark?','A specific object','A plural','A destination','A speaker',1,'The noun is the specific object of the reading action.'),
    (4,3,'Which English sentence is more likely to refer to a specific book?','I read books often','I read a book sometimes','I am reading the book','I go to the book',3,'The marked object often corresponds to a particular, known object.'),
    (4,4,'How is the accusative different from the dative?','Accusative marks the acted-on object; dative marks destination or recipient','They always mean the same thing','Dative marks the subject','Accusative marks only plural nouns',1,'Ask whether the noun is acted on or is a destination/recipient.'),
    (4,5,'What should you identify before choosing an accusative ending?','The direct object and whether it is specific','Only the adjective','The future tense','The number of syllables in English',1,'Find what receives the action, then decide whether it is specific.'),

    (5,1,'How can Kazakh commonly show possession?','By changing the verb tense','By attaching an ending to the owned noun','By adding a plural marker to the owner','By placing the noun after the verb',2,'Possessive endings attach directly to the noun that is owned.'),
    (5,2,'In “menin uyim” (my house), which word carries the possessive ending?','menin','uyim','my','Neither word',2,'The ending on the noun marks the house as belonging to the speaker.'),
    (5,3,'What does a plural ending show?','Who owns the noun','That the noun is specific','That there is more than one noun','That the action is in the past',3,'Plural endings express number; possessive endings express ownership.'),
    (5,4,'What helps determine the form of a possessive ending?','Vowel harmony and the noun ending','The sentence punctuation','The English subject','The number of verbs',1,'The suffix form fits the sound pattern of the noun.'),
    (5,5,'Which is the best way to learn possessive endings?','Memorize one suffix without a noun','Practise complete phrases for different owners','Replace all endings with English words','Use them only in questions',2,'Complete noun phrases make the owner and ending easier to understand.'),

    (6,1,'What does the present-habitual form commonly describe?','Only an action completed yesterday','Routines, repeated actions, and general facts','Only a command','A noun destination',2,'This form commonly describes habits and general facts.'),
    (6,2,'What does the ending on a Kazakh verb often tell you?','Who is doing the action','The color of the object','The plural of a noun','The location of the speaker',1,'Verb endings change according to the subject.'),
    (6,3,'Why should you learn a full verb form with its subject?','The form and personal ending work together','Kazakh has no verb stems','The subject must always be plural','It removes the need for meaning',1,'The whole conjugated form expresses the action and its subject.'),
    (6,4,'What can help distinguish a routine from another time meaning?','Time words and context','The noun plural suffix','The sentence length','The alphabet',1,'Context and time expressions clarify how to translate the form.'),
    (6,5,'Where does the verb usually go in the basic sentence pattern?','Before the subject','Between the object and adjective','At the end','At the beginning',3,'Keep the verb at the end as a beginner-friendly pattern.')
) AS q(lesson_order, question_order, prompt, option1, option2, option3, option4, correct_option, explanation)
    ON q.lesson_order = l.lesson_order
ON CONFLICT (lesson_id, question_order) DO NOTHING;
