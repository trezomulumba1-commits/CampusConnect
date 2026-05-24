package com.campus.connect.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.campus.connect.adapters.EventAdapter
import com.campus.connect.databinding.FragmentCalendarBinding
import com.campus.connect.models.Event

class CalendarFragment : Fragment() {

    private var _binding: FragmentCalendarBinding? = null
    private val binding get() = _binding!!
    private val eventAdapter = EventAdapter(emptyList())

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCalendarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.recyclerCalendarEvents.layoutManager = LinearLayoutManager(context)
        binding.recyclerCalendarEvents.adapter = eventAdapter

        binding.calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val dateStr = "$dayOfMonth/${month + 1}/$year" // Simple date matching
            loadEventsForDate(dateStr)
            binding.textSelectedDate.text = "Events on $dateStr"
        }
    }
    
    private fun loadEventsForDate(date: String) {
        // TODO: Load filtered events from Supabase
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
