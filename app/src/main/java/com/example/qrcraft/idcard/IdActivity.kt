//package com.example.qrcraft.idcard
//
//import android.content.Intent
//import android.graphics.Bitmap
//import android.graphics.Canvas
//import android.graphics.Color
//import android.os.Bundle
//import android.widget.ImageButton
//import android.widget.ImageView
//import android.widget.LinearLayout
//import android.widget.TextView
//import androidx.appcompat.app.AppCompatActivity
//import androidx.print.PrintHelper
//import com.example.qrcraft.R
//import com.google.zxing.BarcodeFormat
//import com.google.zxing.WriterException
//import com.google.zxing.qrcode.QRCodeWriter
//import java.io.File
//import java.io.FileOutputStream
//
//class IdActivity : AppCompatActivity() {
//
//    private lateinit var idCardLayout: LinearLayout
//    private lateinit var qrCodeImage: ImageView
//    private var colorIndex = 0
//
//    // Background color options
//    private val colors = listOf(
//        Color.parseColor("#FFFFFF"), // white
//        Color.parseColor("#FFEBEE"), // light red
//        Color.parseColor("#E8F5E9"), // light green
//        Color.parseColor("#E3F2FD"), // light blue
//        Color.parseColor("#FFF8E1")  // light yellow
//    )
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_id)
//        supportActionBar?.hide()
//
//        // Initialize views
//        idCardLayout = findViewById(R.id.idCardLayout)
//        qrCodeImage = findViewById(R.id.ivQrCode)
//
//        // Retrieve data from intent safely
//        val id = intent.getStringExtra("id") ?: ""
//        val name = intent.getStringExtra("name") ?: ""
//        val profession = intent.getStringExtra("profession") ?: ""
//        val qualification = intent.getStringExtra("qualification") ?: ""
//        val address = intent.getStringExtra("address") ?: ""
//        val contact = intent.getStringExtra("contact") ?: ""
//        val gender = intent.getStringExtra("gender") ?: ""
//        val dob = intent.getStringExtra("dob") ?: ""
//
//        // Bind data to TextViews
//        findViewById<TextView>(R.id.tvId).text = id
//        findViewById<TextView>(R.id.tvName).text = name
//        findViewById<TextView>(R.id.tvProfession).text = profession
//        findViewById<TextView>(R.id.tvQualification).text = qualification
//        findViewById<TextView>(R.id.tvAddress).text = address
//        findViewById<TextView>(R.id.tvContact).text = contact
//        findViewById<TextView>(R.id.tvGender).text = gender
//        findViewById<TextView>(R.id.tvDob).text = dob
//
//        // Generate QR code with all details
//        val qrData = """
//            ID: $id
//            Name: $name
//            Profession: $profession
//            Qualification: $qualification
//            Address: $address
//            Contact: $contact
//            Gender: $gender
//            DOB: $dob
//        """.trimIndent()
//        generateQRCode(qrData)
//
//        // Initialize buttons
//        val btnSave = findViewById<ImageButton>(R.id.btnSave)
//        val btnPrint = findViewById<ImageButton>(R.id.btnPrint)
//        val btnColor = findViewById<ImageButton>(R.id.btnColor)
//        val btnShare = findViewById<ImageButton>(R.id.btnShare)
//        val btnEdit = findViewById<ImageButton>(R.id.btnEdit)
//
//        // Set click listeners
//        btnSave.setOnClickListener { saveIdCard() }
//        btnPrint.setOnClickListener { printIdCard() }
//        btnColor.setOnClickListener { changeCardColor() }
//        btnShare.setOnClickListener { shareApp() }
//        btnEdit.setOnClickListener { goToEdit() }
//    }
//
//    /** ✅ Generate QR Code **/
//    private fun generateQRCode(data: String) {
//        val writer = QRCodeWriter()
//        try {
//            val bitMatrix = writer.encode(data, BarcodeFormat.QR_CODE, 300, 300)
//            val bitmap = Bitmap.createBitmap(300, 300, Bitmap.Config.RGB_565)
//            for (x in 0 until 300) {
//                for (y in 0 until 300) {
//                    bitmap.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
//                }
//            }
//            qrCodeImage.setImageBitmap(bitmap)
//        } catch (e: WriterException) {
//            e.printStackTrace()
//        }
//    }
//
//    /** ✅ Save ID Card to app storage **/
//    private fun saveIdCard() {
//        try {
//            val bitmap = getBitmapFromView(idCardLayout)
//            val file = File(getExternalFilesDir(null), "id_card.png")
//            FileOutputStream(file).use {
//                bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
//            }
//            // Optional: You can show a toast confirming save success
//            // Toast.makeText(this, "ID Card saved successfully!", Toast.LENGTH_SHORT).show()
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//
//    /** ✅ Print ID Card using PrintHelper **/
//    private fun printIdCard() {
//        val bitmap = getBitmapFromView(idCardLayout)
//        val photoPrinter = PrintHelper(this)
//        photoPrinter.scaleMode = PrintHelper.SCALE_MODE_FIT
//        photoPrinter.printBitmap("ID_Card_Print", bitmap)
//    }
//
//    /** ✅ Change background color **/
//    private fun changeCardColor() {
//        colorIndex = (colorIndex + 1) % colors.size
//        idCardLayout.setBackgroundColor(colors[colorIndex])
//    }
//
//    /** ✅ Share app link **/
//    private fun shareApp() {
//        val sendIntent = Intent(Intent.ACTION_SEND).apply {
//            putExtra(
//                Intent.EXTRA_TEXT,
//                "Check out this app: https://play.google.com/store/apps/details?id=$packageName"
//            )
//            type = "text/plain"
//        }
//        startActivity(Intent.createChooser(sendIntent, "Share App"))
//    }
//
//    /** ✅ Go to GenerateActivity for editing **/
//    private fun goToEdit() {
//        val intent = Intent(this, GenerateActivity::class.java)
//        startActivity(intent)
//        finish()
//    }
//
//    /** ✅ Safely capture view as Bitmap **/
//    private fun getBitmapFromView(view: LinearLayout): Bitmap {
//        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
//        val canvas = Canvas(bitmap)
//        view.draw(canvas)
//        return bitmap
//    }
//}
