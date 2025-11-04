package com.dandyrf.moodboardapp.fragment

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import com.dandyrf.moodboardapp.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeFragment : Fragment() {

    private lateinit var tvMoodInput: TextView
    private lateinit var btnSaveMood: Button
    private lateinit var tvMoodList: TextView
    private lateinit var tvMoodWallpaper: TextView
    private lateinit var database: FirebaseDatabase
    private lateinit var userId: String

    private val allowedMoods = arrayOf("😄", "😐", "😢", "😡", "😴")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        tvMoodInput = view.findViewById(R.id.tvMoodInput)
        btnSaveMood = view.findViewById(R.id.btnSaveMood)
        tvMoodList = view.findViewById(R.id.tvMoodList)
        tvMoodWallpaper = view.findViewById(R.id.tvMoodWallpaper)

        val auth = FirebaseAuth.getInstance()
        val user = auth.currentUser
        userId = user?.uid ?: "anonymous"

        database = FirebaseDatabase.getInstance("https://moodboardapp-29ca2-default-rtdb.asia-southeast1.firebasedatabase.app/")

        loadMoodHistory()

        // Klik TextView untuk pilih emoji
        tvMoodInput.setOnClickListener {
            val builder = AlertDialog.Builder(requireContext())
            builder.setTitle("Pilih Mood Hari Ini")
            builder.setItems(allowedMoods) { _, which ->
                tvMoodInput.text = allowedMoods[which]
            }
            builder.show()
        }

        btnSaveMood.setOnClickListener {
            val moodText = tvMoodInput.text.toString().trim()
            if (moodText.isEmpty() || !allowedMoods.contains(moodText)) {
                Toast.makeText(requireContext(), "Pilih emoji mood yang valid!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            saveMoodToFirebase(moodText)
            tvMoodInput.text = ""
        }

        return view
    }

    private fun saveMoodToFirebase(mood: String) {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val ref = database.getReference("moods").child(userId).child(date)

        ref.setValue(mood).addOnCompleteListener {
            if (it.isSuccessful) {
                Toast.makeText(requireContext(), "Mood hari ini disimpan!", Toast.LENGTH_SHORT).show()
                generateMoodWallpaper(mood)
                loadMoodHistory()
            } else {
                Toast.makeText(requireContext(), "Gagal menyimpan mood", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadMoodHistory() {
        val ref = database.getReference("moods").child(userId)
        ref.get().addOnSuccessListener { snapshot ->
            if (snapshot.exists()) {
                val moodList = StringBuilder()
                for (child in snapshot.children) {
                    val date = child.key
                    val mood = child.getValue(String::class.java)
                    moodList.append("$date: $mood\n")
                }
                tvMoodList.text = moodList.toString()
            } else {
                tvMoodList.text = "Belum ada data."
            }
        }
    }

    private fun generateMoodWallpaper(mood: String) {
        val color = when (mood) {
            "😄" -> "#81C784"
            "😐" -> "#FFD54F"
            "😢" -> "#64B5F6"
            "😡" -> "#E57373"
            "😴" -> "#B0BEC5"
            else -> "#B0BEC5"
        }
        tvMoodWallpaper.setBackgroundColor(Color.parseColor(color))
        tvMoodWallpaper.text = "Mood Wallpaper: $mood"
    }
}
