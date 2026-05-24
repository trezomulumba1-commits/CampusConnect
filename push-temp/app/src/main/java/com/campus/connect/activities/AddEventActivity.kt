package com.campus.connect.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.campus.connect.databinding.ActivityAddEventBinding
import com.campus.connect.models.Event
import java.util.UUID

class AddEventActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEventBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEventBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.buttonSave.setOnClickListener {
            val title = binding.editTitle.text.toString().trim()
            val description = binding.editDescription.text.toString().trim()
            val date = binding.editDate.text.toString().trim()
            val time = binding.editTime.text.toString().trim()
            val location = binding.editLocation.text.toString().trim()
            val category = binding.editCategory.text.toString().trim()

            if (title.isEmpty() || date.isEmpty() || time.isEmpty()) {
                Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val eventId = UUID.randomUUID().toString()
            val event = Event(eventId, title, description, date, time, location, category)

            // TODO: Save to Supabase
            Toast.makeText(this, "Supabase logic coming soon", Toast.LENGTH_SHORT).show()
        }
    }
}
