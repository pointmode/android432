package com.example.quiz;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private TextView tvQuestion;
    private TextView tvProgress;
    private Button btnOption1, btnOption2, btnOption3, btnOption4, btnNext;

    private final List<Questions> questions = new ArrayList<>();
    private int currentIndex = 0;
    private int score = 0;
    private boolean answeredThisQuestion = false;
    private int selectedIndex = -1;

    private static final String KEY_INDEX = "key_index";
    private static final String KEY_SCORE = "key_score";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvQuestion = findViewById(R.id.tvQuestion);
        tvProgress = findViewById(R.id.tvProgress);
        btnOption1 = findViewById(R.id.btnOption1);
        btnOption2 = findViewById(R.id.btnOption2);
        btnOption3 = findViewById(R.id.btnOption3);
        btnOption4 = findViewById(R.id.btnOption4);
        btnNext = findViewById(R.id.btnNext);

        initQuestions();

        if (savedInstanceState != null) {
            currentIndex = savedInstanceState.getInt(KEY_INDEX, 0);
            score = savedInstanceState.getInt(KEY_SCORE, 0);
        }

        setupOptionClick(btnOption1, 0);
        setupOptionClick(btnOption2, 1);
        setupOptionClick(btnOption3, 2);
        setupOptionClick(btnOption4, 3);

        btnNext.setOnClickListener(v -> showNextQuestion());

        bindCurrentQuestion();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_INDEX, currentIndex);
        outState.putInt(KEY_SCORE, score);
    }

    private void setupOptionClick(Button button, int optionIndex) {
        button.setOnClickListener(v -> {
            if (answeredThisQuestion) return;

            selectedIndex = optionIndex;
            answeredThisQuestion = true;
            btnNext.setEnabled(true);

            Questions q = questions.get(currentIndex);
            boolean correct = (optionIndex == q.getCorrectIndex());
            if (correct) {
                score++;
                Toast.makeText(this, "Верно!", Toast.LENGTH_SHORT).show();
            } else {
                String correctText = q.getOptions()[q.getCorrectIndex()];
                Toast.makeText(this, "Неверно. Правильный ответ: " + correctText, Toast.LENGTH_SHORT).show();
            }

            // Визуально подсветим выбор
            highlightSelection(optionIndex, q.getCorrectIndex());
            disableOptions();
        });
    }

    private void bindCurrentQuestion() {
        Questions q = questions.get(currentIndex);
        tvQuestion.setText(q.getText());
        tvProgress.setText("Вопрос " + (currentIndex + 1) + "/" + questions.size());

        btnOption1.setText(q.getOptions()[0]);
        btnOption2.setText(q.getOptions()[1]);
        btnOption3.setText(q.getOptions()[2]);
        btnOption4.setText(q.getOptions()[3]);

        resetOptionStyles();
        enableOptions();
        btnNext.setEnabled(false);
        answeredThisQuestion = false;
        selectedIndex = -1;
    }

    private void showNextQuestion() {
        if (currentIndex < questions.size() - 1) {
            currentIndex++;
            bindCurrentQuestion();
        } else {
            showResultDialog();
        }
    }

    private void showResultDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Результат")
                .setMessage("Верных ответов: " + score + " из " + questions.size())
                .setPositiveButton("OK", (d, w) -> {
                    // Сбросить для нового прохождения
                    currentIndex = 0;
                    score = 0;
                    bindCurrentQuestion();
                })
                .setCancelable(false)
                .show();
    }

    private void disableOptions() {
        btnOption1.setEnabled(false);
        btnOption2.setEnabled(false);
        btnOption3.setEnabled(false);
        btnOption4.setEnabled(false);
    }

    private void enableOptions() {
        btnOption1.setEnabled(true);
        btnOption2.setEnabled(true);
        btnOption3.setEnabled(true);
        btnOption4.setEnabled(true);
    }

    private void resetOptionStyles() {
        int defaultColor = getResources().getColor(android.R.color.transparent);
        btnOption1.setBackgroundColor(defaultColor);
        btnOption2.setBackgroundColor(defaultColor);
        btnOption3.setBackgroundColor(defaultColor);
        btnOption4.setBackgroundColor(defaultColor);
    }

    private void highlightSelection(int selected, int correct) {
        int green = 0xFF81C784; // зеленый
        int red = 0xFFE57373;   // красный

        Button[] buttons = new Button[]{btnOption1, btnOption2, btnOption3, btnOption4};
        for (int i = 0; i < buttons.length; i++) {
            if (i == correct) {
                buttons[i].setBackgroundColor(green);
            } else if (i == selected) {
                buttons[i].setBackgroundColor(red);
            }
        }
    }

    private void initQuestions() {
        questions.clear();

        // Тематика: Общие знания
        questions.add(new Questions(
                "Какой фильм стал первым, снятым в космосе?",
                new String[]{"Гравитация", "Аполлон 13", "Солярис", "Космос: Путешествие"},
                0
        ));
        questions.add(new Questions(
                "Какой фрукт считается ''королём фруктов'' в Таиланде?",
                new String[]{"Манго", "Дуриан", "Ананас", "Папайя"},
                1
        ));
        questions.add(new Questions(
                "Кто из этих персонажей не является вымышленным?",
                new String[]{"Гарри Поттер", "Доктор Ватсон", "Джеймс Бонд", "Шерлок Холмс"},
                1
        ));
        questions.add(new Questions(
                "Какой город называют ''Городом ветров''?",
                new String[]{"Чикаго", "Амстердам", "Ванкувер", "Сидней"},
                0
        ));
        questions.add(new Questions(
                "Какой элемент периодической таблицы назван в честь злой королевы из сказки?",
                new String[]{"Селен", "Теллур", "Полоний", "Астат"},
                2
        ));
        questions.add(new Questions(
                "В каком году состоялась первая Олимпиада в современную эпоху?",
                new String[]{"1900", "1896", "1912", "1924"},
                1
        ));
        questions.add(new Questions(
                "Какой напиток был изобретён случайно  качестве лекарства?",
                new String[]{"Пепси", "Спрайт", "Кока-Кола", "Фанта"},
                2
        ));
        questions.add(new Questions(
                "Кто из этих учёных был нобелевским лауреатом по литературе?",
                new String[]{"Эрнест Хемингуэй", "Габриэль Гарсия Маркес", "Эрнест Резерфорд", "Мария Кюри"},
                1
        ));
        questions.add(new Questions(
                "Какой остров считается родиной динозавров?",
                new String[]{"Мадагаскар", "Галапагосы", "Исландия", "Новая Зеландия"},
                1
        ));
        questions.add(new Questions(
                "Какой фильм основан на книге, которую автор сжёг в камине?",
                new String[]{"Властелин колец", "Гарри Поттер", "1984", "Убить пересмешника"},
                1
        ));
        questions.add(new Questions(
                "Какой цветок символизирует смерть в викторианской Англии?",
                new String[]{"Роза", "Хризантема", "Лилия", "Тюльпан"},
                1
        ));
        questions.add(new Questions(
                "Кто из этих композиторов написал музыку к ''Звёздным войнам''?",
                new String[]{"Джон Уильямс", "Ханс Циммер", "Джеймс Хорнер", "Алан Сильвестри"},
                0
        ));
        questions.add(new Questions(
                "Какой город был столицей Римской империи дольше всего?",
                new String[]{"Константинополь", "Рим", "Александрия", "Карфаген"},
                0
        ));
        questions.add(new Questions(
                "Какой элемент назван в честь планеты?",
                new String[]{"Нептун", "Уран", "Плутон", "Сатурн"},
                1
        ));
        questions.add(new Questions(
                "В каком виде спорта используется термин ''хет-трик''?",
                new String[]{"Крикет", "Футбол", "Хоккей", "Баскетбол"},
                0
        ));
        questions.add(new Questions(
                "Какой мифический зверь изображён на гербе Шотландии?",
                new String[]{"Дракон", "Единорог", "Грифон", "Феникс"},
                1
        ));
        questions.add(new Questions(
                "Кто из этих людей был пиратом, а не королём?",
                new String[]{"Чёрная Борода", "Генрих VIII", "Ричард Львиное Сердце", "Эдуард I"},
                0
        ));
        questions.add(new Questions(
                "Какой фильм стал первым, где использовали CGI для создания персонажа?",
                new String[]{"Парк Юрского периода", "Терминатор 2", "Трон", "Звёздные войны: Эпизод V"},
                1
        ));
        questions.add(new Questions(
                "Какой континент не имеет пустынь?",
                new String[]{"Австралия", "Африка", "Европа", "Азия"},
                2
        ));
        questions.add(new Questions(
                "Кто написал книгу ''Алиса в Стране чудес''?",
                new String[]{"Льюис Кэрролл", "Дж. Р. Р. Толкин", "К. С. Льюис", "А. А. Милн"},
                0
        ));
        questions.add(new Questions(
                "Какой вулкан считается самым активным в мире?",
                new String[]{"Везувий", "Этна", "Килауэа", "Фудзи"},
                2
        ));
        questions.add(new Questions(
                "В каком году изобрели интернет?",
                new String[]{"1983", "1969", "1991", "2000"},
                1
        ));
        questions.add(new Questions(
                "Какой супергерой носит плащ из кожи летучей мыши?",
                new String[]{"Бэтмен", "Супермен", "Человек-паук", "Железный человек"},
                0
        ));
        questions.add(new Questions(
                "Какой город называют ''Вечным городом''?",
                new String[]{"Афины", "Рим", "Иерусалим", "Париж"},
                1
        ));
        questions.add(new Questions(
                "Кто из этих животных может спать с открытыми глазами?",
                new String[]{"Кошка", "Собака", "Дельфин", "Лошадь"},
                2
        ));
        questions.add(new Questions(
                "Какой фильм основан на реальном кораблекрушении?",
                new String[]{"Корабль-призрак", "Титаник", "Жизнь Пи", "Водный мир"},
                1
        ));
        questions.add(new Questions(
                "Какой элемент периодической таблицы назван в честь скандинавского бога?",
                new String[]{"Ванадий", "Торий", "Тантал", "Ниобий"},
                1
        ));
        questions.add(new Questions(
                "В каком виде спорта игрок может быть ''отправлен в раздевалку''?",
                new String[]{"Гольф", "Теннис", "Футбол", "Бейсбол"},
                2
        ));
        questions.add(new Questions(
                "Какой мост в Лондоне ''падает'', когда по нему идут солдаты?",
                new String[]{"Тауэрский мост", "Вестминстерский мост", "Лондонский мост", "Мост Тысячелетия"},
                2
        ));
        questions.add(new Questions(
                "Кто из этих писателей написал ''Фауста''?",
                new String[]{"Фридрих Шиллер", "Иоганн Вольфганг Гёте", "Готфрид Лессинг", "Генрих Гейне"},
                1
        ));
    }
}