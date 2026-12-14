INSERT INTO lessons (title, description, content)
SELECT 'Greetings and introductions', 'Learn basic greetings and introduce yourself.',
       U&'Hello = \0421\04d9\043b\0435\043c. Good morning = \049b\0430\0439\044b\0440\043b\044b \0442\0430\04a3. My name is... = \041c\0435\043d\0456\04a3 \0430\0442\044b\043c...'
WHERE NOT EXISTS (SELECT 1 FROM lessons WHERE title = 'Greetings and introductions');
INSERT INTO lessons (title, description, content)
SELECT 'Everyday vocabulary', 'Learn and practice useful everyday words.',
       'Study each word, say it aloud, then complete the vocabulary quiz.'
WHERE NOT EXISTS (SELECT 1 FROM lessons WHERE title = 'Everyday vocabulary');
INSERT INTO lessons (title, description, content)
SELECT 'Numbers and time', 'Practice numbers and common time expressions.',
       U&'One = \0431\0456\0440, two = \0435\043a\0456, three = \04af\0448. What time is it? = \0421\0430\0493\0430\0442 \043d\0435\0448\0435?'
WHERE NOT EXISTS (SELECT 1 FROM lessons WHERE title = 'Numbers and time');

INSERT INTO quizzes (title, lesson_id)
SELECT 'Greetings - Variant 1', id FROM lessons WHERE title = 'Greetings and introductions'
AND NOT EXISTS (SELECT 1 FROM quizzes WHERE title = 'Greetings - Variant 1');
INSERT INTO quizzes (title, lesson_id)
SELECT 'Everyday vocabulary - Variant 1', id FROM lessons WHERE title = 'Everyday vocabulary'
AND NOT EXISTS (SELECT 1 FROM quizzes WHERE title = 'Everyday vocabulary - Variant 1');
INSERT INTO quizzes (title, lesson_id)
SELECT 'Numbers and time - Variant 1', id FROM lessons WHERE title = 'Numbers and time'
AND NOT EXISTS (SELECT 1 FROM quizzes WHERE title = 'Numbers and time - Variant 1');

INSERT INTO questions (text, option1, option2, option3, option4, correct_option, quiz_id)
SELECT 'Which English word means a greeting?', 'Hello', 'Book', 'Water', 'School', 1, q.id FROM quizzes q
WHERE q.title = 'Greetings - Variant 1' AND NOT EXISTS (SELECT 1 FROM questions x WHERE x.quiz_id=q.id);
INSERT INTO questions (text, option1, option2, option3, option4, correct_option, quiz_id)
SELECT 'How do you say “My name is Aidana”?', 'I am fine', 'My name is Aidana', 'Good morning', 'See you later', 2, q.id FROM quizzes q
WHERE q.title = 'Greetings - Variant 1' AND (SELECT COUNT(*) FROM questions x WHERE x.quiz_id=q.id)<2;
INSERT INTO questions (text, option1, option2, option3, option4, correct_option, quiz_id)
SELECT 'Choose the word used to say thanks.', 'Please', 'Good night', 'Thank you', 'Goodbye', 3, q.id FROM quizzes q
WHERE q.title = 'Greetings - Variant 1' AND (SELECT COUNT(*) FROM questions x WHERE x.quiz_id=q.id)<3;
INSERT INTO questions (text, option1, option2, option3, option4, correct_option, quiz_id)
SELECT 'Choose the English word for “kitap”.', 'Window', 'Book', 'Chair', 'Door', 2, q.id FROM quizzes q
WHERE q.title = 'Everyday vocabulary - Variant 1' AND NOT EXISTS (SELECT 1 FROM questions x WHERE x.quiz_id=q.id);
INSERT INTO questions (text, option1, option2, option3, option4, correct_option, quiz_id)
SELECT 'Choose the English word for “su”.', 'Food', 'Water', 'House', 'Road', 2, q.id FROM quizzes q
WHERE q.title = 'Everyday vocabulary - Variant 1' AND (SELECT COUNT(*) FROM questions x WHERE x.quiz_id=q.id)<2;
INSERT INTO questions (text, option1, option2, option3, option4, correct_option, quiz_id)
SELECT 'What does “three” mean?', 'bir', 'eki', 'ush', 'tort', 3, q.id FROM quizzes q
WHERE q.title = 'Numbers and time - Variant 1' AND NOT EXISTS (SELECT 1 FROM questions x WHERE x.quiz_id=q.id);
INSERT INTO questions (text, option1, option2, option3, option4, correct_option, quiz_id)
SELECT 'How do you ask the time?', 'Where are you?', 'What time is it?', 'How old are you?', 'What is your name?', 2, q.id FROM quizzes q
WHERE q.title = 'Numbers and time - Variant 1' AND (SELECT COUNT(*) FROM questions x WHERE x.quiz_id=q.id)<2;

INSERT INTO words (kazakh, english, difficulty)
SELECT v.kz, v.en, v.level FROM (VALUES
(U&'\043c\044b\0441\044b\049b','cat','EASY'),(U&'\0438\0442','dog','EASY'),(U&'\04af\0439','house','EASY'),
(U&'\043a\0456\0442\0430\043f','book','EASY'),(U&'\0441\0443','water','EASY'),(U&'\043c\0435\043a\0442\0435\043f','school','EASY'),
(U&'\0434\043e\0441','friend','EASY'),(U&'\043a\04af\043d','day','EASY'),(U&'\0442\0435\0440\0435\0437\0435','window','MEDIUM'),
(U&'\0441\0430\044f\0445\0430\0442','journey','MEDIUM'),(U&'\0442\0430\04a3\0493\044b \0430\0441','breakfast','MEDIUM'),
(U&'\0434\0435\043d\0441\0430\0443\043b\044b\049b','health','MEDIUM')
) AS v(kz,en,level)
WHERE NOT EXISTS (SELECT 1 FROM words w WHERE w.kazakh=v.kz AND w.english=v.en);
