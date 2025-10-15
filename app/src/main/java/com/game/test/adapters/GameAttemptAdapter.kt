package com.game.test.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.game.test.R
import com.game.test.data.GameAttemptDBO
import java.util.Locale

class GameAttemptsAdapter : ListAdapter<GameAttemptDBO, GameAttemptsAdapter.AttemptViewHolder>(AttemptDiffCallback()) {

    class AttemptViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val positionTextView: TextView = view.findViewById(R.id.positionTextView)
        private val timeTextView: TextView = view.findViewById(R.id.timeTextView)

        fun bind(attempt: GameAttemptDBO, position: Int) {
            positionTextView.text = "${position + 1}st"

            val totalSeconds = attempt.completionTime / 1000.0
            val formattedTime = String.format(Locale.US, "%05.2f", totalSeconds)

            timeTextView.text = formattedTime
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AttemptViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.attempt_item, parent, false)
        return AttemptViewHolder(view)
    }

    override fun onBindViewHolder(holder: AttemptViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }
}


class AttemptDiffCallback : DiffUtil.ItemCallback<GameAttemptDBO>() {
    override fun areItemsTheSame(oldItem: GameAttemptDBO, newItem: GameAttemptDBO): Boolean {
        return oldItem.completionTime == newItem.completionTime
    }

    override fun areContentsTheSame(oldItem: GameAttemptDBO, newItem: GameAttemptDBO): Boolean {
        return oldItem == newItem
    }
}