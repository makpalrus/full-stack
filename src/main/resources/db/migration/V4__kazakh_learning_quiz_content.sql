-- Keep the learner-facing quiz prompts in English and the answers in Kazakh.
UPDATE questions q
SET text = 'How do you say "Hello" in Kazakh?',
    option1 = U&'\0421\04D9\043B\0435\043C',
    option2 = U&'\0420\0430\049B\043C\0435\0442',
    option3 = U&'\0421\0430\0443 \0431\043E\043B\044B\04A3\044B\0437',
    option4 = U&'\049A\0430\0439\044B\0440\043B\044B \0442\0430\04A3',
    correct_option = 1
FROM quizzes quiz
WHERE q.quiz_id = quiz.id AND quiz.title = 'Greetings - Variant 1'
  AND q.text = 'Which English word means a greeting?';

UPDATE questions q
SET text = 'How do you say "Good morning" in Kazakh?',
    option1 = U&'\049A\0430\0439\044B\0440\043B\044B \0442\0430\04A3',
    option2 = U&'\049A\0430\0439\044B\0440\043B\044B \043A\0435\0448',
    option3 = U&'\0421\04D9\043B\0435\043C',
    option4 = U&'\041A\0435\0448\0456\0440\0456\04A3\0456\0437',
    correct_option = 1
FROM quizzes quiz
WHERE q.quiz_id = quiz.id AND quiz.title = 'Greetings - Variant 1'
  AND q.text = 'How do you say "My name is Aidana"?';

UPDATE questions q
SET text = 'Choose the Kazakh translation of "My name is Aidana."',
    option1 = U&'\041C\0435\043D\0456\04A3 \0430\0442\044B\043C \0410\0439\0434\0430\043D\0430',
    option2 = U&'\041C\0435\043D \0436\0430\049B\0441\044B\043C\044B\043D',
    option3 = U&'\049A\0430\0439\0434\0430\0441\044B\04A3',
    option4 = U&'\0420\0430\049B\043C\0435\0442',
    correct_option = 1
FROM quizzes quiz
WHERE q.quiz_id = quiz.id AND quiz.title = 'Greetings - Variant 1'
  AND q.text = 'Choose the word used to say thanks.';

UPDATE questions q
SET text = 'How do you say "book" in Kazakh?',
    option1 = U&'\041A\0456\0442\0430\043F',
    option2 = U&'\049A\0430\043B\0430\043C',
    option3 = U&'\0421\04E9\043C\043A\0435',
    option4 = U&'\04AE\0441\0442\0435\043B',
    correct_option = 1
FROM quizzes quiz
WHERE q.quiz_id = quiz.id AND quiz.title = 'Everyday vocabulary - Variant 1'
  AND q.text = 'Choose the English word for "kitap".';

UPDATE questions q
SET text = 'Choose the Kazakh translation of "water."',
    option1 = U&'\0421\0443',
    option2 = U&'\0421\04AF\0442',
    option3 = U&'\0428\0430\0439',
    option4 = U&'\041D\0430\043D',
    correct_option = 1
FROM quizzes quiz
WHERE q.quiz_id = quiz.id AND quiz.title = 'Everyday vocabulary - Variant 1'
  AND q.text = 'Choose the English word for "su".';

UPDATE questions q
SET text = 'What is the Kazakh word for "one"?',
    option1 = U&'\0411\0456\0440',
    option2 = U&'\0415\043A\0456',
    option3 = U&'\04AE\0448',
    option4 = U&'\0422\04E9\0440\0442',
    correct_option = 1
FROM quizzes quiz
WHERE q.quiz_id = quiz.id AND quiz.title = 'Numbers and time - Variant 1'
  AND q.text = 'What does "three" mean?';

UPDATE questions q
SET text = 'How do you ask "What time is it?" in Kazakh?',
    option1 = U&'\049A\0430\0439\044B\0440\043B\044B \0442\0430\04A3',
    option2 = U&'\0421\0430\0493\0430\0442 \043D\0435\0448\0435?',
    option3 = U&'\0420\0430\049B\043C\0435\0442',
    option4 = U&'\0421\0430\0443 \0431\043E\043B\044B\04A3\044B\0437',
    correct_option = 2
FROM quizzes quiz
WHERE q.quiz_id = quiz.id AND quiz.title = 'Numbers and time - Variant 1'
  AND q.text = 'How do you ask the time?';
