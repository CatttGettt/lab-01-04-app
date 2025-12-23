package kol.g334.getmanseva.lab7;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Log;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.scalars.ScalarsConverterFactory;

public class MainActivity extends AppCompatActivity {

    // Объявляем переменные для элементов интерфейса
    private EditText txtA, txtB;
    private TextView txtRes;

    // Переменные для кнопок
    private Button btnAdd, btnSub, btnMul, btnDiv, btnSin, btnCos, btnTan, btnSqrt;

    // Переменная для работы с API
    private CalculatorServise calculatorService;

    // URL API
    private static final String TAG = "MainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Инициализация всех View-элементов
        initViews();

        // Настройка Retrofit для работы с API
        setupRetrofit();

        // Установка обработчиков кнопок
        setupButtonListeners();
    }

    // Метод для инициализации всех View-элементов
    private void initViews() {
        // Текстовые поля
        txtA = findViewById(R.id.txt_a);
        txtB = findViewById(R.id.txt_b);
        txtRes = findViewById(R.id.txt_res);

        // Основные кнопки операций
        btnAdd = findViewById(R.id.btn_add);
        btnSub = findViewById(R.id.btn_sub);
        btnMul = findViewById(R.id.btn_mul);
        btnDiv = findViewById(R.id.btn_div);

        // Дополнительные функции
        btnSin = findViewById(R.id.btn_sin);
        btnCos = findViewById(R.id.btn_cos);
        btnTan = findViewById(R.id.btn_tan);
        btnSqrt = findViewById(R.id.btn_sqrt);
    }

    // Метод для настройки обработчиков кнопок
    private void setupButtonListeners() {
        // Вы уже используете android:onClick в XML, но можно добавить и программно
        // Для примера, оставляем как есть
    }

    // Метод для настройки Retrofit
    private void setupRetrofit() {
        // ВАЖНО: Укажите правильный URL вашего API

        // Для эмулятора Android:
         String BASE_URL = "http://10.0.2.2:1880/calculator/";

        // Для реального устройства (замените на IP вашего компьютера):
        //String BASE_URL = "http://192.168.1.100:1880/calculator/"; // ЗАМЕНИТЕ НА СВОЙ IP!

        Log.d(TAG, "Настраиваем Retrofit с URL: " + BASE_URL);

        try {
            // Создаем Retrofit объект
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)  // Базовый URL API
                    .addConverterFactory(ScalarsConverterFactory.create()) // Конвертер для строк
                    .build();

            // Создаем экземпляр нашего API интерфейса
            calculatorService = retrofit.create(CalculatorServise.class);
            Log.d(TAG, "Retrofit успешно настроен");

        } catch (Exception e) {
            Log.e(TAG, "Ошибка настройки Retrofit: " + e.getMessage());
            Toast.makeText(this, "Ошибка настройки API: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    // Этот метод вызывается при нажатии на любую кнопку
    public void on_button_click(View view) {
        Log.d(TAG, "Нажата кнопка: " + view.getId());

        // Получаем ID нажатой кнопки
        int buttonId = view.getId();

        // Обработка основных операций (+, -, ×, ÷)
        if (buttonId == R.id.btn_add || buttonId == R.id.btn_sub ||
                buttonId == R.id.btn_mul || buttonId == R.id.btn_div) {
            handleBasicOperation(view);
        }
        // Обработка дополнительных операций (sin, cos, tan, sqrt)
        else if (buttonId == R.id.btn_sin || buttonId == R.id.btn_cos ||
                buttonId == R.id.btn_tan || buttonId == R.id.btn_sqrt) {
            handleAdvancedOperation(view);
        }
    }

    // Метод для обработки основных операций (работают через API)
    private void handleBasicOperation(View view) {
        // Получаем введенные числа
        String strA = txtA.getText().toString();
        String strB = txtB.getText().toString();

        // Проверяем, что оба поля заполнены
        if (strA.isEmpty() || strB.isEmpty()) {
            Toast.makeText(this, "Введите оба числа!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Определяем, какая кнопка нажата
        int buttonId = view.getId();
        Call<String> apiCall = null;

        if (buttonId == R.id.btn_add) {
            apiCall = calculatorService.add(strA, strB);
            Log.d(TAG, "Отправка запроса на сложение: " + strA + " + " + strB);
        }
        else if (buttonId == R.id.btn_sub) {
            apiCall = calculatorService.subtract(strA, strB);
            Log.d(TAG, "Отправка запроса на вычитание: " + strA + " - " + strB);
        }
        else if (buttonId == R.id.btn_mul) {
            apiCall = calculatorService.multiply(strA, strB);
            Log.d(TAG, "Отправка запроса на умножение: " + strA + " × " + strB);
        }
        else if (buttonId == R.id.btn_div) {
            // Проверка деления на ноль
            try {
                double b = Double.parseDouble(strB);
                if (b == 0) {
                    txtRes.setText("Ошибка: деление на ноль!");
                    Toast.makeText(this, "Нельзя делить на ноль!", Toast.LENGTH_SHORT).show();
                    return;
                }
            } catch (NumberFormatException e) {
                txtRes.setText("Ошибка в числе B!");
                return;
            }
            apiCall = calculatorService.divide(strA, strB);
            Log.d(TAG, "Отправка запроса на деление: " + strA + " ÷ " + strB);
        }

        // Выполняем запрос к API
        if (apiCall != null) {
            executeApiCall(apiCall);
        }
    }

    // Метод для выполнения запроса к API
    private void executeApiCall(Call<String> apiCall) {
        // Показываем сообщение о загрузке
        txtRes.setText("Вычисляем...");

        apiCall.enqueue(new Callback<String>() {
            @Override
            public void onResponse(Call<String> call, Response<String> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String result = response.body();
                    txtRes.setText(result);
                    Log.d(TAG, "Получен ответ от сервера: " + result);
                } else {
                    String errorMsg = "Ошибка сервера: " + response.code();
                    txtRes.setText(errorMsg);
                    Log.e(TAG, errorMsg);
                    Toast.makeText(MainActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<String> call, Throwable t) {
                String errorMsg = "Ошибка сети: " + t.getMessage();
                txtRes.setText(errorMsg);
                Log.e(TAG, errorMsg);
                Toast.makeText(MainActivity.this, "Ошибка соединения с сервером", Toast.LENGTH_LONG).show();
            }
        });
    }

    // Метод для обработки дополнительных операций (работают локально)
    private void handleAdvancedOperation(View view) {
        // Для тригонометрии и корня нужно только одно число
        String strA = txtA.getText().toString();

        if (strA.isEmpty()) {
            Toast.makeText(this, "Введите число A!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double value = Double.parseDouble(strA);
            double result = 0;

            int buttonId = view.getId();

            if (buttonId == R.id.btn_sin) {
                // sin: преобразуем градусы в радианы
                result = Math.sin(Math.toRadians(value));
                txtRes.setText(String.format("sin(%.2f) = %.4f", value, result));
                Log.d(TAG, "Вычислен sin: " + value + " → " + result);
            }
            else if (buttonId == R.id.btn_cos) {
                // cos: преобразуем градусы в радианы
                result = Math.cos(Math.toRadians(value));
                txtRes.setText(String.format("cos(%.2f) = %.4f", value, result));
                Log.d(TAG, "Вычислен cos: " + value + " → " + result);
            }
            else if (buttonId == R.id.btn_tan) {
                // tan: преобразуем градусы в радианы
                // Проверка на 90°, 270° и т.д.
                if (Math.abs(Math.cos(Math.toRadians(value))) < 1e-10) {
                    txtRes.setText("Ошибка: tan не определён!");
                    Toast.makeText(this, "tan не определён для этого угла", Toast.LENGTH_SHORT).show();
                    return;
                }
                result = Math.tan(Math.toRadians(value));
                txtRes.setText(String.format("tan(%.2f) = %.4f", value, result));
                Log.d(TAG, "Вычислен tan: " + value + " → " + result);
            }
            else if (buttonId == R.id.btn_sqrt) {
                // sqrt: квадратный корень
                if (value < 0) {
                    txtRes.setText("Ошибка: корень из отрицательного числа!");
                    Toast.makeText(this, "Нельзя извлечь корень из отрицательного числа", Toast.LENGTH_SHORT).show();
                    return;
                }
                result = Math.sqrt(value);
                txtRes.setText(String.format("√%.2f = %.4f", value, result));
                Log.d(TAG, "Вычислен sqrt: " + value + " → " + result);
            }

        } catch (NumberFormatException e) {
            txtRes.setText("Ошибка в числе!");
            Toast.makeText(this, "Некорректное число", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Ошибка преобразования числа: " + e.getMessage());
        }
    }
}