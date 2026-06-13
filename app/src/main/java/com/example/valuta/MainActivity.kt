package com.example.valuta

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.valuta.R

class MainActivity : AppCompatActivity() {

    // Объявляем все переменные
    lateinit var etAmount: EditText
    lateinit var spinnerFrom: Spinner
    lateinit var spinnerTo: Spinner
    lateinit var etUsdRate: EditText
    lateinit var etEurRate: EditText
    lateinit var btnConvert: Button
    lateinit var tvError: TextView
    lateinit var tvResult: TextView
    lateinit var tvPath: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Инициализация
        etAmount = findViewById(R.id.et_amount)
        spinnerFrom = findViewById(R.id.spinner_from)
        spinnerTo = findViewById(R.id.spinner_to)
        etUsdRate = findViewById(R.id.et_usd_rate)
        etEurRate = findViewById(R.id.et_eur_rate)
        btnConvert = findViewById(R.id.btn_convert)
        tvError = findViewById(R.id.tv_error)
        tvResult = findViewById(R.id.tv_result)
        tvPath = findViewById(R.id.tv_conversion_path)

        // Заполняем списки валют
        val currencies = arrayOf("RUB", "USD", "EUR")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, currencies)
        spinnerFrom.adapter = adapter
        spinnerTo.adapter = adapter

        // Кнопка
        btnConvert.setOnClickListener {
            calculate()
        }
    }

    private fun calculate() {
        tvError.visibility = View.GONE

        // Получаем сумму
        val amountText = etAmount.text.toString()
        if (amountText.isEmpty()) {
            tvError.text = "Введите сумму"
            tvError.visibility = View.VISIBLE
            return
        }

        val amount = amountText.toDoubleOrNull()
        if (amount == null || amount < 0) {
            tvError.text = "Некорректная сумма"
            tvError.visibility = View.VISIBLE
            return
        }

        // Получаем курсы
        val usdRate = etUsdRate.text.toString().toDoubleOrNull() ?: 0.0
        val eurRate = etEurRate.text.toString().toDoubleOrNull() ?: 0.0

        if (usdRate <= 0 || eurRate <= 0) {
            tvError.text = "Введите курсы"
            tvError.visibility = View.VISIBLE
            return
        }

        // Получаем выбранные валюты
        val from = spinnerFrom.selectedItem.toString()
        val to = spinnerTo.selectedItem.toString()

        // Считаем через рубль
        var result = 0.0

        if (from == to) {
            result = amount
        } else {
            // Сначала в рубли
            var inRub = 0.0
            if (from == "RUB") inRub = amount
            else if (from == "USD") inRub = amount * usdRate
            else if (from == "EUR") inRub = amount * eurRate

            // Потом в нужную валюту
            if (to == "RUB") result = inRub
            else if (to == "USD") result = inRub / usdRate
            else if (to == "EUR") result = inRub / eurRate
        }

        // Вывод
        tvResult.text = String.format("Результат: %.2f %s", result, to)
        if (from == to) {
            tvPath.text = "Без конвертации"
        } else {
            tvPath.text = "Путь: $from → RUB → $to"
        }
    }
}