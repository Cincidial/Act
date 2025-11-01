package com.cincidialstudios.act

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.cincidialstudios.act.databinding.FragmentEditExerciseBinding

/**
 * [Fragment] for editing or adding an exercise
 */
class FragmentEditExercise : Fragment() {
    private lateinit var binding: FragmentEditExerciseBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        this.binding = FragmentEditExerciseBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onPause() {
        super.onPause()

        this.binding.ExerciseName.
    }
}