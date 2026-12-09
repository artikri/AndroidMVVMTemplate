package com.example.userdirectory.views.userDetails

import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.userdirectory.databinding.FragmentUserDetailsBinding
import com.example.userdirectory.domain.UserListItem

class UserDetailsFragment : Fragment() {
    private var _binding: FragmentUserDetailsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentUserDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(TAG, "UserDetailsFragment onViewCreated elapsedRealtimeMs=${SystemClock.elapsedRealtime()}")
        binding.name.text = requireArguments().getString("name")
        binding.email.text = requireArguments().getString("email")
        binding.avatar.text = binding.name.text.toString().split(" ").filter { it.isNotBlank() }
            .take(2).joinToString("") { it.take(1).uppercase(java.util.Locale.ROOT) }
        binding.back.setOnClickListener { parentFragmentManager.popBackStack() }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    companion object {
        const val TAG = "UserDetailsFragment"
        fun newInstance(user: UserListItem) = UserDetailsFragment().apply {
            arguments = Bundle().apply {
                putString("name", user.name)
                putString("email", user.email)
            }
        }
    }
}
