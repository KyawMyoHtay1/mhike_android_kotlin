package uk.ac.greenwich.kyawmyohtay.hike_app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ObservationAdapter(
    private val observationList: MutableList<Observation>,
    private val listener: OnItemClickListener
) : RecyclerView.Adapter<ObservationAdapter.ObservationViewHolder>() {

    interface OnItemClickListener {
        fun onDelete(observation: Observation, position: Int)
        fun onEdit(observation: Observation, position: Int)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ObservationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_observation, parent, false)
        return ObservationViewHolder(view)
    }

    override fun onBindViewHolder(holder: ObservationViewHolder, position: Int) {
        val obs = observationList[position]
        val context = holder.itemView.context

        // Set observation text
        holder.tvObservation.text = obs.observation

        // Set time with optional category using string resources
        holder.tvTime.text = if (!obs.category.isNullOrEmpty()) {
            context.getString(R.string.observation_time_category, obs.time, obs.category)
        } else {
            context.getString(R.string.observation_time_only, obs.time)
        }

        // Set comments with fallback string resource
        holder.tvComment.text = obs.comments ?: context.getString(R.string.no_comments)

        // Button click listeners
        holder.btnDelete.setOnClickListener { listener.onDelete(obs, position) }
        holder.btnEdit.setOnClickListener { listener.onEdit(obs, position) }
    }

    override fun getItemCount(): Int = observationList.size

    class ObservationViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvObservation: TextView = view.findViewById(R.id.tvObservation)
        val tvTime: TextView = view.findViewById(R.id.tvTime)
        val tvComment: TextView = view.findViewById(R.id.tvComment)
        val btnDelete: Button = view.findViewById(R.id.btnDeleteObservation)
        val btnEdit: Button = view.findViewById(R.id.btnEditObservation)
    }
}
