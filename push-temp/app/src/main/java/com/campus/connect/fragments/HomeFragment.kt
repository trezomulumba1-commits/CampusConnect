package com.campus.connect.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.campus.connect.adapters.AnnouncementAdapter
import com.campus.connect.adapters.EventAdapter
import com.campus.connect.databinding.FragmentHomeBinding
import com.campus.connect.models.Announcement
import com.campus.connect.models.Event

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val eventAdapter = EventAdapter(emptyList())
    private val announcementAdapter = AnnouncementAdapter(emptyList())

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.recyclerEvents.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        binding.recyclerEvents.adapter = eventAdapter

        binding.recyclerAnnouncements.layoutManager = LinearLayoutManager(context)
        binding.recyclerAnnouncements.adapter = announcementAdapter

        loadData()
    }

    private fun loadData() {
        // TODO: Load data from Supabase
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
