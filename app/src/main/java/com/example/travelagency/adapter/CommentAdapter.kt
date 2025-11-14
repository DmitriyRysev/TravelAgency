package com.example.travelagency.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.travelagency.R
import com.example.travelagency.data.entity.Comment

class CommentAdapter : ListAdapter<Comment, CommentAdapter.CommentViewHolder>(DiffCallback) {

    inner class CommentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameTextView: TextView = itemView.findViewById(R.id.tvCommentName)
        private val emailTextView: TextView = itemView.findViewById(R.id.tvCommentEmail)
        private val bodyTextView: TextView = itemView.findViewById(R.id.tvCommentBody)

        fun bind(comment: Comment) {
            nameTextView.text = comment.name
            emailTextView.text = comment.email
            bodyTextView.text = comment.body
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Comment>() {
        override fun areItemsTheSame(oldItem: Comment, newItem: Comment): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Comment, newItem: Comment): Boolean {
            return oldItem == newItem
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_comment, parent, false)
        return CommentViewHolder(view)
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        val currentComment = getItem(position)
        holder.bind(currentComment)
    }

    override fun submitList(list: List<Comment>?) {
        println("🔄 COMMENT ADAPTER: Submitting ${list?.size ?: 0} items")
        super.submitList(list)
    }

    override fun getItemCount(): Int {
        val count = super.getItemCount()
        println("📊 COMMENT ADAPTER: getItemCount = $count")
        return count
    }
}