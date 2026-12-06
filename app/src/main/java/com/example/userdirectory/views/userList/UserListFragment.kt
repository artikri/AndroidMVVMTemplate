package com.example.userdirectory.views.userList

import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.userdirectory.R
import com.example.userdirectory.databinding.FragmentUserListBinding
import com.example.userdirectory.views.userDetails.UserDetailsFragment

class UserListFragment : Fragment() {
    private val viewModel: UserListViewModel by viewModels()
    private var _binding: FragmentUserListBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        log("onCreate")
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentUserListBinding.inflate(inflater, container, false)
        log("onCreateView")
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        log("onViewCreated")
        val adapter = UsersListAdapter { user ->
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, UserDetailsFragment.newInstance(user))
                .addToBackStack("user_details")
                .commit()
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
        viewModel.state.observe(viewLifecycleOwner) { state ->
            adapter.submitList(state.result?.users.orEmpty())
            binding.refresh.isEnabled = !state.isLoading
            val lastId = state.result?.id?.toString() ?: getString(R.string.none)
            binding.status.text = when {
                state.isLoading -> getString(R.string.status_loading, lastId)
                state.error != null -> getString(R.string.status_error, state.error, lastId)
                state.result != null -> getString(R.string.status_completed, state.result.id)
                else -> getString(R.string.status_idle)
            }
        }
        binding.refresh.setOnClickListener { viewModel.refresh() }
    }

    override fun onDestroyView() {
        log("onDestroyView")
        binding.recyclerView.adapter = null
        _binding = null
        super.onDestroyView()
    }

    override fun onDestroy() {
        log("onDestroy")
        super.onDestroy()
    }

    private fun log(event: String) {
        Log.d("UserDirectory", "UserListFragment@${System.identityHashCode(this)} $event elapsedRealtimeMs=${SystemClock.elapsedRealtime()}")
    }
}
