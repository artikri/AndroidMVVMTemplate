package com.example.userdirectory.views.userList

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.userdirectory.databinding.ItemUsersListBinding
import com.example.userdirectory.domain.UserListItem

class UsersListAdapter(private val onClick: (UserListItem) -> Unit) :
    ListAdapter<UserListItem, UsersListAdapter.ViewHolder>(UsersListDiffCallback()) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemUsersListBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position), onClick)
    }

    class ViewHolder(private val binding: ItemUsersListBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(user: UserListItem, onClick: (UserListItem) -> Unit) {
            binding.name.text = user.name
            binding.email.text = user.email
            binding.avatar.text = user.name.split(" ").filter { it.isNotBlank() }
                .take(2).joinToString("") { it.take(1).uppercase(java.util.Locale.ROOT) }
            binding.root.setOnClickListener { onClick(user) }
        }
    }
}

class UsersListDiffCallback : DiffUtil.ItemCallback<UserListItem>() {
    override fun areItemsTheSame(oldItem: UserListItem, newItem: UserListItem) = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: UserListItem, newItem: UserListItem) = oldItem == newItem
}
