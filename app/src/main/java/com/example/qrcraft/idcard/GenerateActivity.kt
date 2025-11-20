//package com.example.qrcraft.idcard
//
//import android.content.Intent
//import android.graphics.Color
//import android.os.Bundle
//import android.text.Editable
//import android.text.TextWatcher
//import android.widget.*
//import androidx.appcompat.app.AppCompatActivity
//import com.example.qrcraft.MainActivity
//import com.example.qrcraft.R
//
//class GenerateActivity : AppCompatActivity() {
//
//    private lateinit var tvCaptcha: TextView
//    private lateinit var etCaptchaInput: EditText
//    private lateinit var btnRefreshCaptcha: ImageView
//    private lateinit var btnGenerate: Button
//    private lateinit var tvCaptchaError: TextView
//
//    private var generatedCaptcha: String = ""
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_generate)
//        supportActionBar?.hide()
//
//        // Spinner for Profession
//        val spinnerProfession = findViewById<Spinner>(R.id.spinnerProfession)
//        val professions = resources.getStringArray(R.array.professions_array)
//
//        val adapter = ArrayAdapter(
//            this,
//            android.R.layout.simple_spinner_dropdown_item,
//            professions
//        )
//        spinnerProfession.adapter = adapter
//
//        // Gender RadioGroup
//        val radioGroupGender = findViewById<RadioGroup>(R.id.radioGroupGender)
//
//        // Captcha Section
//        tvCaptcha = findViewById(R.id.tvCaptcha)
//        etCaptchaInput = findViewById(R.id.etCaptchaInput)
//        btnRefreshCaptcha = findViewById(R.id.btnRefreshCaptcha)
//        tvCaptchaError = findViewById(R.id.tvCaptchaError)
//        btnGenerate = findViewById(R.id.btnGen)
//
//        // Toolbar buttons
//        val btnBack = findViewById<ImageView>(R.id.btnBack)
//        val btnHome = findViewById<ImageView>(R.id.btnHome)
//
//        // Back Navigation
//        btnBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
//
//        // Home Navigation
//        btnHome.setOnClickListener {
//            val intent = Intent(this, MainActivity::class.java)
//            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
//            startActivity(intent)
//            finish()
//        }
//
//        // ID Field Validation
//        val etId = findViewById<EditText>(R.id.etId)
//
//        // Disable generate button initially
//        disableGenerateButton()
//
//        // Validate ID on button click
//        btnGenerate.setOnClickListener {
//            val userId = etId.text.toString().trim()
//
//            if (userId.length < 4 || userId.length > 10) {
//                etId.error = "ID must be 4–10 characters"
//                return@setOnClickListener
//            }
//
//            val selectedProfession = spinnerProfession.selectedItem.toString()
//            val selectedGenderId = radioGroupGender.checkedRadioButtonId
//            val selectedGender = if (selectedGenderId != -1) {
//                findViewById<RadioButton>(selectedGenderId).text.toString()
//            } else {
//                getString(R.string.not_selected)
//            }
//
//            Toast.makeText(
//                this,
//                "Valid ID: $userId\nGender: $selectedGender\nProfession: $selectedProfession",
//                Toast.LENGTH_SHORT
//            ).show()
//
//            val intent = Intent(this, IdActivity::class.java)
//            intent.putExtra("profession", selectedProfession)
//            intent.putExtra("gender", selectedGender)
//            intent.putExtra("userId", userId)
//            startActivity(intent)
//        }
//
//        // Generate and refresh captcha
//        refreshCaptcha()
//
//        btnRefreshCaptcha.setOnClickListener {
//            refreshCaptcha()
//            etCaptchaInput.text.clear()
//            disableGenerateButton()
//            tvCaptchaError.text = ""
//        }
//
//        // Validate captcha dynamically using TextWatcher
//        etCaptchaInput.addTextChangedListener(object : TextWatcher {
//            override fun afterTextChanged(s: Editable?) {
//                val input = etCaptchaInput.text.toString().trim()
//                if (input == generatedCaptcha) {
//                    enableGenerateButton()
//                    tvCaptchaError.text = getString(R.string.captcha_matched)
//                    tvCaptchaError.setTextColor(Color.GREEN)
//                } else {
//                    disableGenerateButton()
//                    if (input.isNotEmpty()) {
//                        tvCaptchaError.text = getString(R.string.invalid_captcha)
//                        tvCaptchaError.setTextColor(Color.RED)
//                    } else {
//                        tvCaptchaError.text = ""
//                    }
//                }
//            }
//
//            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
//            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
//        })
//    }
//
//    // Generate random captcha
//    private fun generateCaptcha(): String {
//        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789@#\$%&*!"
//        return (1..6).map { chars.random() }.joinToString("")
//    }
//
//    // Refresh captcha text
//    private fun refreshCaptcha() {
//        generatedCaptcha = generateCaptcha()
//        tvCaptcha.text = generatedCaptcha
//    }
//
//    // Disable Generate button
//    private fun disableGenerateButton() {
//        btnGenerate.isEnabled = false
//        btnGenerate.alpha = 0.5f
//    }
//
//    // Enable Generate button
//    private fun enableGenerateButton() {
//        btnGenerate.isEnabled = true
//        btnGenerate.alpha = 1.0f
//    }
//}
