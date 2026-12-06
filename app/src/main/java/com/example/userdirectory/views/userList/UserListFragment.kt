package com.example.userdirectory.views.userList

import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.userdirectory.R
import com.example.userdirectory.databinding.FragmentUserListBinding
import com.example.userdirectory.views.userDetails.UserDetailsFragment
import com.google.gson.JsonParseException
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException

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
        viewModel.data.observe(viewLifecycleOwner) { result ->
            adapter.submitList(result.users)
            binding.status.text = getString(R.string.status_completed, result.id)
        }
        binding.refresh.setOnClickListener { refresh() }
        if (!viewModel.initialLoadRequested && viewModel.data.value == null) {
            viewModel.markInitialLoadRequested()
            refresh()
        }
    }

    private fun refresh() {
        binding.refresh.isEnabled = false
        binding.status.text = getString(R.string.status_loading, lastCompletedId())
        lifecycleScope.launch {
            val result = try {
                viewModel.fetchUsers()
            } catch (error: CancellationException) {
                throw error
            } catch (error: IOException) {
                renderError(error)
                return@launch
            } catch (error: HttpException) {
                renderError(error)
                return@launch
            } catch (error: JsonParseException) {
                renderError(error)
                return@launch
            }
            val currentBinding = _binding ?: run {
                return@launch
            }
            currentBinding.status.text = getString(R.string.status_completed, result.id)
            currentBinding.refresh.isEnabled = true
            viewModel.publish(result)
        }
    }

    private fun lastCompletedId() = viewModel.data.value?.id?.toString() ?: getString(R.string.none)

    private fun renderError(error: Exception) {
        log("network error ${error.javaClass.simpleName}: ${error.message}")
        val currentBinding = _binding ?: return
        currentBinding.status.text = getString(R.string.status_error, error.message ?: error.javaClass.simpleName, lastCompletedId())
        currentBinding.refresh.isEnabled = true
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
