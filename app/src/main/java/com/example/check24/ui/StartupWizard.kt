package com.example.check24.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.check24.R
import com.example.check24.databinding.FragmentStartupWizardBinding

class StartupWizard : Fragment() {
    private lateinit var binding: FragmentStartupWizardBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = FragmentStartupWizardBinding.inflate(layoutInflater, container, false)
        initClickListeners()
        return binding.root
    }

    private fun initClickListeners() {
        binding.start.setOnClickListener {
            MainActivity.navController.navigate(R.id.list)
        }
    }

}